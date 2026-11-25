package pl.beerclub.beer_club.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

@Schema(description = "Request body to create a new order")
public record CreateOrderRequest(
        @Schema(description = "Email of the customer placing the order (optional)", example = "anna@gmail.com")
        String userEmail,

        @NotEmpty(message = "Order must contain at least one item")
        @Valid
        @Schema(description = "List of items in the order")
        List<CreateOrderItemRequest> items,

        @Schema(description = "Optional coupon code to apply discount", example = "BEER-XXXX")
        String couponCode
) {
    public CreateOrderRequest(String userEmail, List<CreateOrderItemRequest> items) {
        this(userEmail, items, null);
    }
}
