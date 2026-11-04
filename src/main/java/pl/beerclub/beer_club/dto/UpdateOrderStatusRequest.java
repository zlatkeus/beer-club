package pl.beerclub.beer_club.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import pl.beerclub.beer_club.model.OrderStatus;

@Schema(description = "Request to update order status")
public record UpdateOrderStatusRequest(
        @NotNull(message = "Order status cannot be null")
        @Schema(description = "New order status", example = "IN_PROGRESS")
        OrderStatus status
) {}
