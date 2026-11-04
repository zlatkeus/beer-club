package pl.beerclub.beer_club.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Order item details in response")
public record OrderItemDto(
        @Schema(description = "Order item ID", example = "60c72b2f9b1d8b3a4c8e4d2b")
        String id,

        @Schema(description = "Beer ID", example = "60c72b2f9b1d8b3a4c8e4d2a")
        String beerId,

        @Schema(description = "Beer name", example = "Pilsner Urquell")
        String beerName,

        @Schema(description = "Quantity", example = "2")
        int quantity,

        @Schema(description = "Unit price (PLN)", example = "14.50")
        double unitPrice,

        @Schema(description = "Subtotal price for this item (PLN)", example = "29.00")
        double subtotal
) {}
