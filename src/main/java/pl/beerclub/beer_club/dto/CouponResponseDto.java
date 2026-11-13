package pl.beerclub.beer_club.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pl.beerclub.beer_club.model.CouponStatus;

import java.time.LocalDateTime;

@Schema(description = "Customer voucher code details")
public record CouponResponseDto(
        @Schema(description = "Voucher ID", example = "60c72b2f9b1d8b3a4c8e4d2b")
        String id,

        @Schema(description = "Unique promotional code", example = "BEER-7A9B-3C2D")
        String code,

        @Schema(description = "Origin template ID", example = "60c72b2f9b1d8b3a4c8e4d2a")
        String templateId,

        @Schema(description = "Coupon name", example = "Darmowe piwo")
        String name,

        @Schema(description = "Coupon description", example = "Odbierz dowolne darmowe piwo z kranu")
        String description,

        @Schema(description = "Points cost paid", example = "30")
        int pointsCost,

        @Schema(description = "Discount type", example = "FREE_BEER")
        String discountType,

        @Schema(description = "Discount value", example = "100.0")
        double discountValue,

        @Schema(description = "Owner email", example = "anna@gmail.com")
        String userEmail,

        @Schema(description = "Current status (ACTIVE, USED, EXPIRED)", example = "ACTIVE")
        CouponStatus status,

        @Schema(description = "Issue timestamp")
        LocalDateTime createdAt,

        @Schema(description = "Redemption timestamp (if used)")
        LocalDateTime usedAt,

        @Schema(description = "Expiration date")
        LocalDateTime expiresAt
) {}
