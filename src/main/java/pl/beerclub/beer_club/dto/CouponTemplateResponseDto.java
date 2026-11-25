package pl.beerclub.beer_club.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Promotional coupon template in rewards catalog")
public record CouponTemplateResponseDto(
        @Schema(description = "Template ID", example = "60c72b2f9b1d8b3a4c8e4d2a")
        String id,

        @Schema(description = "Coupon name", example = "Darmowe piwo")
        String name,

        @Schema(description = "Coupon reward description", example = "Odbierz dowolne darmowe piwo z kranu")
        String description,

        @Schema(description = "Cost in loyalty points", example = "30")
        int pointsCost,

        @Schema(description = "Discount type (e.g. FREE_BEER, TWO_FOR_ONE, FIXED_AMOUNT)", example = "FREE_BEER")
        String discountType,

        @Schema(description = "Discount value", example = "100.0")
        double discountValue,

        @Schema(description = "Whether template is currently available for redemption", example = "true")
        boolean active
) {}
