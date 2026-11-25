package pl.beerclub.beer_club.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Request to manually award bonus points to user")
public record AddPointsRequest(
        @NotBlank(message = "User email cannot be blank")
        @Email(message = "Invalid email format")
        @Schema(description = "User email", example = "anna@gmail.com")
        String userEmail,

        @NotNull(message = "Points amount must be specified")
        @Min(value = 1, message = "Points to add must be at least 1")
        @Schema(description = "Points amount", example = "50")
        Integer points,

        @Schema(description = "Reason / description", example = "Promotional welcome bonus")
        String description
) {}
