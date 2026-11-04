package pl.beerclub.beer_club.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Item details in order creation request")
public record CreateOrderItemRequest(
        @NotBlank(message = "Beer ID cannot be blank")
        @Schema(description = "ID of the beer", example = "60c72b2f9b1d8b3a4c8e4d2a")
        String beerId,

        @NotNull(message = "Quantity must be specified")
        @Min(value = 1, message = "Quantity must be at least 1")
        @Schema(description = "Quantity of beer bottles/pints", example = "2")
        Integer quantity
) {}
