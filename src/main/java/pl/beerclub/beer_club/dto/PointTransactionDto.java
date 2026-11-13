package pl.beerclub.beer_club.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pl.beerclub.beer_club.model.PointTransactionType;

import java.time.LocalDateTime;

@Schema(description = "Point transaction history entry")
public record PointTransactionDto(
        @Schema(description = "Transaction ID", example = "60c72b2f9b1d8b3a4c8e4d2e")
        String id,

        @Schema(description = "User email", example = "anna@gmail.com")
        String userEmail,

        @Schema(description = "Associated order ID (if earned from order)", example = "60c72b2f9b1d8b3a4c8e4d2c")
        String orderId,

        @Schema(description = "Number of points", example = "5")
        int points,

        @Schema(description = "Transaction type (EARNED, SPENT, BONUS)", example = "EARNED")
        PointTransactionType type,

        @Schema(description = "Description of the operation", example = "Points earned for order #60c72b2f9b1d8b3a4c8e4d2c")
        String description,

        @Schema(description = "Transaction timestamp")
        LocalDateTime createdAt
) {}
