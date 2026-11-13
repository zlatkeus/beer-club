package pl.beerclub.beer_club.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Request to create a promotional coupon reward template (Admin)")
public record CreateCouponTemplateRequest(
        @NotBlank(message = "Coupon template name cannot be blank")
        @Schema(description = "Coupon reward name", example = "2 piwa w cenie 1")
        String name,

        @Schema(description = "Detailed description", example = "Kup jedno piwo, drugie otrzymasz za darmo")
        String description,

        @NotNull(message = "Points cost must be specified")
        @Min(value = 1, message = "Points cost must be at least 1")
        @Schema(description = "Cost in points to redeem", example = "20")
        Integer pointsCost,

        @Schema(description = "Discount type", example = "TWO_FOR_ONE")
        String discountType,

        @Min(value = 0, message = "Discount value cannot be negative")
        @Schema(description = "Discount value (percentage or amount)", example = "50.0")
        Double discountValue
) {}
