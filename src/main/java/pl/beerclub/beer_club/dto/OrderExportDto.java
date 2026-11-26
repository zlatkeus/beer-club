package pl.beerclub.beer_club.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pl.beerclub.beer_club.model.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Order backup DTO for export/import")
public record OrderExportDto(
        @Schema(description = "Order ID", example = "60c72b2f9b1d8b3a4c8e4d2c")
        String id,

        @Schema(description = "Customer email", example = "anna@gmail.com")
        String userEmail,

        @Schema(description = "Customer name", example = "Anna")
        String userName,

        @Schema(description = "List of ordered items")
        List<OrderItemExportDto> items,

        @Schema(description = "Total order price (PLN)", example = "29.00")
        double totalPrice,

        @Schema(description = "Discount amount applied (PLN)", example = "0.0")
        double discountAmount,

        @Schema(description = "Coupon code used", example = "BEER-7A9B-3C2D")
        String couponCode,

        @Schema(description = "Order status", example = "SUBMITTED")
        OrderStatus status,

        @Schema(description = "Timestamp when order was placed")
        LocalDateTime createdAt
) {}
