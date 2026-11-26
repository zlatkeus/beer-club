package pl.beerclub.beer_club.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pl.beerclub.beer_club.model.Coupon;
import pl.beerclub.beer_club.model.CouponTemplate;

import java.util.List;

@Schema(description = "Coupons backup DTO containing templates and user coupons")
public record CouponsBackupDto(
        @Schema(description = "List of coupon templates")
        List<CouponTemplate> templates,

        @Schema(description = "List of issued customer coupons")
        List<Coupon> coupons
) {}
