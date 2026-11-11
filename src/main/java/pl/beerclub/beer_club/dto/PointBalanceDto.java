package pl.beerclub.beer_club.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "User point balance details")
public record PointBalanceDto(
        @Schema(description = "User email", example = "anna@gmail.com")
        String userEmail,

        @Schema(description = "Current loyalty point balance", example = "45")
        int points
) {}
