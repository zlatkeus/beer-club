package pl.beerclub.beer_club.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.beerclub.beer_club.dto.AddPointsRequest;
import pl.beerclub.beer_club.dto.PointBalanceDto;
import pl.beerclub.beer_club.dto.PointTransactionDto;
import pl.beerclub.beer_club.exception.InsufficientPointsException;
import pl.beerclub.beer_club.exception.ResourceNotFoundException;
import pl.beerclub.beer_club.model.Order;
import pl.beerclub.beer_club.model.PointTransaction;
import pl.beerclub.beer_club.model.PointTransactionType;
import pl.beerclub.beer_club.model.User;
import pl.beerclub.beer_club.repository.PointTransactionRepository;
import pl.beerclub.beer_club.repository.UserRepository;
import pl.beerclub.beer_club.service.LoyaltyService;

import java.util.List;

@Service
@Transactional
public class LoyaltyServiceImpl implements LoyaltyService {

    private final PointTransactionRepository pointTransactionRepository;
    private final UserRepository userRepository;

    public LoyaltyServiceImpl(PointTransactionRepository pointTransactionRepository,
                              UserRepository userRepository) {
        this.pointTransactionRepository = pointTransactionRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PointBalanceDto getBalance(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));
        return new PointBalanceDto(user.getEmail(), user.getPoints());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PointTransactionDto> getHistory(String userEmail) {
        return pointTransactionRepository.findByUserEmailOrderByCreatedAtDesc(userEmail).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public PointTransactionDto awardPointsForOrder(Order order) {
        if (order.getId() != null) {
            List<PointTransaction> existing = pointTransactionRepository.findByOrderId(order.getId());
            if (!existing.isEmpty()) {
                return toDto(existing.get(0));
            }
        }

        int points = (int) (order.getTotalPrice() / 10);
        String email = (order.getUser() != null && order.getUser().getEmail() != null)
                ? order.getUser().getEmail()
                : "guest@beerclub.pl";

        String userId = order.getUser() != null ? order.getUser().getId() : null;

        if (email != null) {
            userRepository.findByEmail(email).ifPresent(user -> {
                user.addPoints(points);
                userRepository.save(user);
            });
        }

        PointTransaction tx = new PointTransaction(
                userId,
                email,
                order.getId(),
                points,
                PointTransactionType.EARNED,
                "Points earned for completed order #" + order.getId()
        );

        PointTransaction savedTx = pointTransactionRepository.save(tx);
        return toDto(savedTx);
    }

    @Override
    public PointTransactionDto deductPoints(String userEmail, int points, String reason) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        if (user.getPoints() < points) {
            throw new InsufficientPointsException("User has only " + user.getPoints() + " points, but " + points + " required.");
        }

        user.setPoints(user.getPoints() - points);
        userRepository.save(user);

        PointTransaction tx = new PointTransaction(
                user.getId(),
                user.getEmail(),
                null,
                points,
                PointTransactionType.SPENT,
                reason != null ? reason : "Points redeemed"
        );

        PointTransaction savedTx = pointTransactionRepository.save(tx);
        return toDto(savedTx);
    }

    @Override
    public PointTransactionDto addBonusPoints(AddPointsRequest request) {
        User user = userRepository.findByEmail(request.userEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + request.userEmail()));

        user.addPoints(request.points());
        userRepository.save(user);

        String desc = (request.description() != null && !request.description().isBlank())
                ? request.description()
                : "Bonus points awarded";

        PointTransaction tx = new PointTransaction(
                user.getId(),
                user.getEmail(),
                null,
                request.points(),
                PointTransactionType.BONUS,
                desc
        );

        PointTransaction savedTx = pointTransactionRepository.save(tx);
        return toDto(savedTx);
    }

    private PointTransactionDto toDto(PointTransaction tx) {
        return new PointTransactionDto(
                tx.getId(),
                tx.getUserEmail(),
                tx.getOrderId(),
                tx.getPoints(),
                tx.getType(),
                tx.getDescription(),
                tx.getCreatedAt()
        );
    }
}
