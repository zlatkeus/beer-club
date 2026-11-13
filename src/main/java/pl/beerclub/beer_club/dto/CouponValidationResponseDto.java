package pl.beerclub.beer_club.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pl.beerclub.beer_club.model.CouponStatus;

@Schema(description = "Result of employee coupon code verification/scan")
public record CouponValidationResponseDto(
        @Schema(description = "Coupon code checked", example = "BEER-7A9B-3C2D")
        String code,

        @Schema(description = "Whether the coupon is valid and can be redeemed", example = "true")
        boolean valid,

        @Schema(description = "Coupon name", example = "Darmowe piwo")
        String name,

        @Schema(description = "Discount type", example = "FREE_BEER")
        String discountType,

        @Schema(description = "Discount value", example = "100.0")
        double discountValue,

        @Schema(description = "Current coupon status", example = "ACTIVE")
        CouponStatus status,

        @Schema(description = "Validation message", example = "Kupon jest aktywny i gotowy do realizacji")
        String message
) {}
