package pl.beerclub.beer_club.service;

import pl.beerclub.beer_club.dto.AddPointsRequest;
import pl.beerclub.beer_club.dto.PointBalanceDto;
import pl.beerclub.beer_club.dto.PointTransactionDto;
import pl.beerclub.beer_club.model.Order;

import java.util.List;

public interface LoyaltyService {
    PointBalanceDto getBalance(String userEmail);
    List<PointTransactionDto> getHistory(String userEmail);
    PointTransactionDto awardPointsForOrder(Order order);
    PointTransactionDto deductPoints(String userEmail, int points, String reason);
    PointTransactionDto addBonusPoints(AddPointsRequest request);
}
