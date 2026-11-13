package pl.beerclub.beer_club.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.beerclub.beer_club.dto.AddPointsRequest;
import pl.beerclub.beer_club.dto.PointBalanceDto;
import pl.beerclub.beer_club.dto.PointTransactionDto;
import pl.beerclub.beer_club.service.LoyaltyService;

import java.util.List;

@RestController
@RequestMapping
@Tag(name = "Loyalty & Points", description = "Endpoints for checking point balance, transaction history, and bonus points")
public class LoyaltyController {

    private final LoyaltyService loyaltyService;

    public LoyaltyController(LoyaltyService loyaltyService) {
        this.loyaltyService = loyaltyService;
    }

    @GetMapping({"/api/v1/loyalty/balance", "/api/points"})
    @Operation(summary = "Get point balance", description = "Retrieve current loyalty point balance for user by email")
    public ResponseEntity<PointBalanceDto> getBalance(@RequestParam String email) {
        PointBalanceDto balance = loyaltyService.getBalance(email);
        return ResponseEntity.ok(balance);
    }

    @GetMapping({"/api/v1/loyalty/history", "/api/points/history"})
    @Operation(summary = "Get point transaction history", description = "Retrieve chronological history of earned and spent points for user")
    public ResponseEntity<List<PointTransactionDto>> getHistory(@RequestParam String email) {
        List<PointTransactionDto> history = loyaltyService.getHistory(email);
        return ResponseEntity.ok(history);
    }

    @PostMapping({"/api/v1/loyalty/bonus", "/api/points/bonus"})
    @Operation(summary = "Award bonus points", description = "Manually add promotional or bonus points to user account")
    public ResponseEntity<PointTransactionDto> addBonusPoints(@Valid @RequestBody AddPointsRequest request) {
        PointTransactionDto transaction = loyaltyService.addBonusPoints(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }
}
