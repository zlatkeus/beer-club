package pl.beerclub.beer_club.service;

import pl.beerclub.beer_club.dto.CouponResponseDto;
import pl.beerclub.beer_club.dto.CouponTemplateResponseDto;
import pl.beerclub.beer_club.dto.CouponValidationResponseDto;
import pl.beerclub.beer_club.dto.CreateCouponTemplateRequest;
import pl.beerclub.beer_club.dto.RedeemCouponRequest;

import java.util.List;

public interface CouponService {
    List<CouponTemplateResponseDto> getAvailableTemplates();
    List<CouponTemplateResponseDto> getAllTemplates();
    CouponTemplateResponseDto getTemplateById(String id);
    CouponTemplateResponseDto createTemplate(CreateCouponTemplateRequest request);
    boolean deleteTemplate(String id);

    CouponResponseDto redeemCoupon(RedeemCouponRequest request);
    List<CouponResponseDto> getUserCoupons(String userEmail, boolean activeOnly);

    CouponValidationResponseDto verifyCoupon(String code);
    CouponResponseDto useCoupon(String code);
}
