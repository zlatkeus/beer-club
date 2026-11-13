package pl.beerclub.beer_club.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request to redeem loyalty points for a coupon")
public record RedeemCouponRequest(
        @NotBlank(message = "User email is required")
        @Email(message = "Invalid email format")
        @Schema(description = "Customer email", example = "anna@gmail.com")
        String userEmail,

        @NotBlank(message = "Coupon template ID is required")
        @Schema(description = "ID of the coupon reward template to redeem", example = "60c72b2f9b1d8b3a4c8e4d2a")
        String couponTemplateId
) {}
