package pl.beerclub.beer_club.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.beerclub.beer_club.dto.CouponResponseDto;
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
import pl.beerclub.beer_club.service.impl.CouponServiceImpl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CouponServiceTest {

    @Mock
    private CouponTemplateRepository couponTemplateRepository;

    @Mock
    private CouponRepository couponRepository;

    @Mock
    private LoyaltyService loyaltyService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CouponServiceImpl couponService;

    private CouponTemplate testTemplate;
    private User testUser;

    @BeforeEach
    void setUp() {
        testTemplate = new CouponTemplate("tpl-1", "Darmowe piwo", "Dowolne piwo z kranu", 30, "FREE_BEER", 100.0, true);
        testUser = new User("u-1", "anna", "anna@gmail.com", "pass", "Anna", 50, null);
    }

    @Test
    @DisplayName("Should successfully redeem coupon and deduct points")
    void shouldRedeemCouponSuccessfully() {
        RedeemCouponRequest request = new RedeemCouponRequest("anna@gmail.com", "tpl-1");

        when(couponTemplateRepository.findById("tpl-1")).thenReturn(Optional.of(testTemplate));
        when(userRepository.findByEmail("anna@gmail.com")).thenReturn(Optional.of(testUser));
        when(couponRepository.existsByCode(anyString())).thenReturn(false);
        when(couponRepository.save(any(Coupon.class))).thenAnswer(inv -> {
            Coupon c = inv.getArgument(0);
            c.setId("coup-123");
            return c;
        });

        CouponResponseDto response = couponService.redeemCoupon(request);

        assertNotNull(response);
        assertEquals("coup-123", response.id());
        assertTrue(response.code().startsWith("BEER-"));
        assertEquals("Darmowe piwo", response.name());
        assertEquals(CouponStatus.ACTIVE, response.status());

        verify(loyaltyService).deductPoints(eq("anna@gmail.com"), eq(30), anyString());
        assertEquals(20, testUser.getPoints());
        verify(userRepository).save(testUser);
        verify(couponRepository).save(any(Coupon.class));
    }

    @Test
    @DisplayName("Should fail redemption when template is inactive")
    void shouldFailRedemptionWhenTemplateInactive() {
        testTemplate.setActive(false);
        RedeemCouponRequest request = new RedeemCouponRequest("anna@gmail.com", "tpl-1");

        when(couponTemplateRepository.findById("tpl-1")).thenReturn(Optional.of(testTemplate));

        assertThrows(CouponException.class, () -> couponService.redeemCoupon(request));
        verify(loyaltyService, never()).deductPoints(anyString(), anyInt(), anyString());
    }

    @Test
    @DisplayName("Should verify active coupon successfully")
    void shouldVerifyActiveCouponSuccessfully() {
        Coupon coupon = new Coupon("BEER-1234-5678", "tpl-1", "Darmowe piwo", "Opis", 30, "FREE_BEER", 100.0, "anna@gmail.com");

        when(couponRepository.findByCode("BEER-1234-5678")).thenReturn(Optional.of(coupon));

        CouponValidationResponseDto validation = couponService.verifyCoupon("beer-1234-5678");

        assertNotNull(validation);
        assertTrue(validation.valid());
        assertEquals(CouponStatus.ACTIVE, validation.status());
    }

    @Test
    @DisplayName("Should verify used coupon as invalid")
    void shouldVerifyUsedCouponAsInvalid() {
        Coupon coupon = new Coupon("BEER-USED-1234", "tpl-1", "Darmowe piwo", "Opis", 30, "FREE_BEER", 100.0, "anna@gmail.com");
        coupon.use();

        when(couponRepository.findByCode("BEER-USED-1234")).thenReturn(Optional.of(coupon));

        CouponValidationResponseDto validation = couponService.verifyCoupon("BEER-USED-1234");

        assertNotNull(validation);
        assertFalse(validation.valid());
        assertEquals(CouponStatus.USED, validation.status());
    }

    @Test
    @DisplayName("Should verify expired coupon as invalid")
    void shouldVerifyExpiredCouponAsInvalid() {
        Coupon coupon = new Coupon("BEER-EXPD-1234", "tpl-1", "Darmowe piwo", "Opis", 30, "FREE_BEER", 100.0, "anna@gmail.com");
        coupon.setExpiresAt(LocalDateTime.now().minusDays(1)); // Expired yesterday

        when(couponRepository.findByCode("BEER-EXPD-1234")).thenReturn(Optional.of(coupon));

        CouponValidationResponseDto validation = couponService.verifyCoupon("BEER-EXPD-1234");

        assertNotNull(validation);
        assertFalse(validation.valid());
        assertEquals(CouponStatus.EXPIRED, validation.status());
    }

    @Test
    @DisplayName("Should mark active coupon as USED")
    void shouldUseCouponSuccessfully() {
        Coupon coupon = new Coupon("BEER-ABCD-9999", "tpl-1", "Darmowe piwo", "Opis", 30, "FREE_BEER", 100.0, "anna@gmail.com");

        when(couponRepository.findByCode("BEER-ABCD-9999")).thenReturn(Optional.of(coupon));
        when(couponRepository.save(any(Coupon.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.findByEmail("anna@gmail.com")).thenReturn(Optional.of(testUser));

        CouponResponseDto used = couponService.useCoupon("BEER-ABCD-9999");

        assertNotNull(used);
        assertEquals(CouponStatus.USED, used.status());
        assertNotNull(used.usedAt());
        verify(couponRepository).save(coupon);
    }

    @Test
    @DisplayName("Should throw CouponException when trying to use already USED coupon")
    void shouldThrowWhenUsingAlreadyUsedCoupon() {
        Coupon coupon = new Coupon("BEER-ABCD-9999", "tpl-1", "Darmowe piwo", "Opis", 30, "FREE_BEER", 100.0, "anna@gmail.com");
        coupon.use();

        when(couponRepository.findByCode("BEER-ABCD-9999")).thenReturn(Optional.of(coupon));

        assertThrows(CouponException.class, () -> couponService.useCoupon("BEER-ABCD-9999"));
    }
}
