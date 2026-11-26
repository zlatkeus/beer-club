package pl.beerclub.beer_club.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.beerclub.beer_club.dto.CouponResponseDto;
import pl.beerclub.beer_club.dto.CouponTemplateResponseDto;
import pl.beerclub.beer_club.dto.CouponValidationResponseDto;
import pl.beerclub.beer_club.dto.CreateCouponTemplateRequest;
import pl.beerclub.beer_club.dto.RedeemCouponRequest;
import pl.beerclub.beer_club.exception.CouponException;
import pl.beerclub.beer_club.exception.ResourceNotFoundException;
import pl.beerclub.beer_club.model.Coupon;
import pl.beerclub.beer_club.model.CouponStatus;
import pl.beerclub.beer_club.model.CouponTemplate;
import pl.beerclub.beer_club.model.User;
import pl.beerclub.beer_club.repository.CouponRepository;
import pl.beerclub.beer_club.repository.CouponTemplateRepository;
import pl.beerclub.beer_club.repository.UserRepository;
import pl.beerclub.beer_club.service.CouponService;
import pl.beerclub.beer_club.service.LoyaltyService;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
@Transactional
public class CouponServiceImpl implements CouponService {

    private static final String CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final Random RANDOM = new SecureRandom();

    private final CouponTemplateRepository couponTemplateRepository;
    private final CouponRepository couponRepository;
    private final LoyaltyService loyaltyService;
    private final UserRepository userRepository;

    public CouponServiceImpl(CouponTemplateRepository couponTemplateRepository,
                             CouponRepository couponRepository,
                             LoyaltyService loyaltyService,
                             UserRepository userRepository) {
        this.couponTemplateRepository = couponTemplateRepository;
        this.couponRepository = couponRepository;
        this.loyaltyService = loyaltyService;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CouponTemplateResponseDto> getAvailableTemplates() {
        return couponTemplateRepository.findByActive(true).stream()
                .map(this::toTemplateDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CouponTemplateResponseDto> getAllTemplates() {
        return couponTemplateRepository.findAll().stream()
                .map(this::toTemplateDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CouponTemplateResponseDto getTemplateById(String id) {
        CouponTemplate template = couponTemplateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon template not found with ID: " + id));
        return toTemplateDto(template);
    }

    @Override
    public CouponTemplateResponseDto createTemplate(CreateCouponTemplateRequest request) {
        CouponTemplate template = new CouponTemplate(
                request.name(),
                request.description(),
                request.pointsCost(),
                request.discountType() != null ? request.discountType() : "FIXED_DISCOUNT",
                request.discountValue() != null ? request.discountValue() : 0.0
        );
        CouponTemplate saved = couponTemplateRepository.save(template);
        return toTemplateDto(saved);
    }

    @Override
    public boolean deleteTemplate(String id) {
        if (couponTemplateRepository.existsById(id)) {
            couponTemplateRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    public CouponResponseDto redeemCoupon(RedeemCouponRequest request) {
        CouponTemplate template = couponTemplateRepository.findById(request.couponTemplateId())
                .orElseThrow(() -> new ResourceNotFoundException("Coupon template not found with ID: " + request.couponTemplateId()));

        if (!template.isActive()) {
            throw new CouponException("Wybrany kupon nie jest aktualnie dostępny do wymiany.");
        }

        User user = userRepository.findByEmail(request.userEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + request.userEmail()));

        // Deduct loyalty points (will throw InsufficientPointsException if not enough)
        loyaltyService.deductPoints(user.getEmail(), template.getPointsCost(), "Wymiana na kupon: " + template.getName());
        user.setPoints(user.getPoints() - template.getPointsCost());

        String uniqueCode = generateUniqueCode();

        Coupon coupon = new Coupon(
                uniqueCode,
                template.getId(),
                template.getName(),
                template.getDescription(),
                template.getPointsCost(),
                template.getDiscountType(),
                template.getDiscountValue(),
                user.getEmail()
        );

        Coupon savedCoupon = couponRepository.save(coupon);

        user.getCoupons().add(savedCoupon);
        userRepository.save(user);

        return toCouponDto(savedCoupon);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CouponResponseDto> getUserCoupons(String userEmail, boolean activeOnly) {
        List<Coupon> coupons;
        if (activeOnly) {
            coupons = couponRepository.findByUserEmailAndStatus(userEmail, CouponStatus.ACTIVE).stream()
                    .filter(c -> !c.isExpired())
                    .toList();
        } else {
            coupons = couponRepository.findByUserEmailOrderByCreatedAtDesc(userEmail);
        }
        return coupons.stream().map(this::toCouponDto).toList();
    }

    @Override
    public CouponValidationResponseDto verifyCoupon(String code) {
        if (code == null || code.isBlank()) {
            return new CouponValidationResponseDto(code, false, null, null, 0.0, null, "Nie podano kodu kuponu.");
        }

        String normalizedCode = code.trim().toUpperCase();
        return couponRepository.findByCode(normalizedCode)
                .map(coupon -> {
                    if (coupon.isExpired()) {
                        couponRepository.save(coupon);
                        return new CouponValidationResponseDto(
                                coupon.getCode(),
                                false,
                                coupon.getName(),
                                coupon.getDiscountType(),
                                coupon.getDiscountValue(),
                                CouponStatus.EXPIRED,
                                "Kupon wygasł w dniu: " + coupon.getExpiresAt()
                        );
                    }
                    if (coupon.isUsed()) {
                        return new CouponValidationResponseDto(
                                coupon.getCode(),
                                false,
                                coupon.getName(),
                                coupon.getDiscountType(),
                                coupon.getDiscountValue(),
                                CouponStatus.USED,
                                "Kupon został już wykorzystany w dniu: " + coupon.getUsedAt()
                        );
                    }
                    return new CouponValidationResponseDto(
                            coupon.getCode(),
                            true,
                            coupon.getName(),
                            coupon.getDiscountType(),
                            coupon.getDiscountValue(),
                            CouponStatus.ACTIVE,
                            "Kupon jest aktywny i gotowy do realizacji."
                    );
                })
                .orElse(new CouponValidationResponseDto(
                        normalizedCode,
                        false,
                        null,
                        null,
                        0.0,
                        null,
                        "Kupon o podanym kodzie nie istnieje."
                ));
    }

    @Override
    public CouponResponseDto useCoupon(String code) {
        if (code == null || code.isBlank()) {
            throw new CouponException("Kod kuponu nie może być pusty.");
        }

        String normalizedCode = code.trim().toUpperCase();
        Coupon coupon = couponRepository.findByCode(normalizedCode)
                .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono kuponu o kodzie: " + normalizedCode));

        if (coupon.isExpired()) {
            couponRepository.save(coupon);
            throw new CouponException("Nie można zrealizować kuponu: termin ważności upłynął.");
        }

        if (coupon.isUsed()) {
            throw new CouponException("Kupon został już wcześniej zrealizowany w dniu: " + coupon.getUsedAt());
        }

        coupon.use();
        Coupon updated = couponRepository.save(coupon);

        if (coupon.getUserEmail() != null) {
            userRepository.findByEmail(coupon.getUserEmail()).ifPresent(user -> {
                for (Coupon c : user.getCoupons()) {
                    if (normalizedCode.equals(c.getCode())) {
                        c.use();
                        break;
                    }
                }
                userRepository.save(user);
            });
        }

        return toCouponDto(updated);
    }

    private String generateUniqueCode() {
        String code;
        do {
            StringBuilder sb = new StringBuilder("BEER-");
            for (int i = 0; i < 4; i++) {
                sb.append(CODE_ALPHABET.charAt(RANDOM.nextInt(CODE_ALPHABET.length())));
            }
            sb.append("-");
            for (int i = 0; i < 4; i++) {
                sb.append(CODE_ALPHABET.charAt(RANDOM.nextInt(CODE_ALPHABET.length())));
            }
            code = sb.toString();
        } while (couponRepository.existsByCode(code));
        return code;
    }

    private CouponTemplateResponseDto toTemplateDto(CouponTemplate t) {
        return new CouponTemplateResponseDto(
                t.getId(),
                t.getName(),
                t.getDescription(),
                t.getPointsCost(),
                t.getDiscountType(),
                t.getDiscountValue(),
                t.isActive()
        );
    }

    private CouponResponseDto toCouponDto(Coupon c) {
        return new CouponResponseDto(
                c.getId(),
                c.getCode(),
                c.getTemplateId(),
                c.getName(),
                c.getDescription(),
                c.getPointsCost(),
                c.getDiscountType(),
                c.getDiscountValue(),
                c.getUserEmail(),
                c.getStatus(),
                c.getCreatedAt(),
                c.getUsedAt(),
                c.getExpiresAt()
        );
    }
}
