package pl.beerclub.beer_club.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.beerclub.beer_club.dto.AddPointsRequest;
import pl.beerclub.beer_club.dto.PointBalanceDto;
import pl.beerclub.beer_club.dto.PointTransactionDto;
import pl.beerclub.beer_club.exception.InsufficientPointsException;
import pl.beerclub.beer_club.exception.ResourceNotFoundException;
import pl.beerclub.beer_club.model.Beer;
import pl.beerclub.beer_club.model.Order;
import pl.beerclub.beer_club.model.OrderItem;
import pl.beerclub.beer_club.model.OrderStatus;
import pl.beerclub.beer_club.model.PointTransaction;
import pl.beerclub.beer_club.model.PointTransactionType;
import pl.beerclub.beer_club.model.User;
import pl.beerclub.beer_club.repository.PointTransactionRepository;
import pl.beerclub.beer_club.repository.UserRepository;
import pl.beerclub.beer_club.service.impl.LoyaltyServiceImpl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoyaltyServiceTest {

    @Mock
    private PointTransactionRepository pointTransactionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private LoyaltyServiceImpl loyaltyService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("u1", "anna", "anna@gmail.com", "pass", "Anna", 30, null);
    }

    @Test
    @DisplayName("Should return user balance correctly")
    void shouldReturnUserBalance() {
        when(userRepository.findByEmail("anna@gmail.com")).thenReturn(Optional.of(testUser));

        PointBalanceDto balance = loyaltyService.getBalance("anna@gmail.com");

        assertNotNull(balance);
        assertEquals("anna@gmail.com", balance.userEmail());
        assertEquals(30, balance.points());
    }

    @Test
    @DisplayName("Should award 1 point for every 10 PLN spent upon order completion")
    void shouldAwardPointsForOrder() {
        Beer beer = new Beer("b1", "Urquell", "Lager", 15.0, "Pilsner", 4.4, 500, true);
        OrderItem item = new OrderItem(beer, 3, 15.0); // 3 * 15 = 45 PLN -> 4 points
        Order order = new Order("ord-55", testUser, List.of(item), 45.0, OrderStatus.COMPLETED, LocalDateTime.now());

        when(pointTransactionRepository.findByOrderId("ord-55")).thenReturn(List.of());
        when(userRepository.findByEmail("anna@gmail.com")).thenReturn(Optional.of(testUser));
        when(pointTransactionRepository.save(any(PointTransaction.class))).thenAnswer(inv -> inv.getArgument(0));

        PointTransactionDto dto = loyaltyService.awardPointsForOrder(order);

        assertNotNull(dto);
        assertEquals(4, dto.points()); // 45 / 10 = 4 points
        assertEquals(PointTransactionType.EARNED, dto.type());
        assertEquals(34, testUser.getPoints()); // 30 + 4
        verify(userRepository).save(testUser);
        verify(pointTransactionRepository).save(any(PointTransaction.class));
    }

    @Test
    @DisplayName("Should not duplicate points if order already has an award transaction")
    void shouldNotDuplicatePointsForOrder() {
        Order order = new Order("ord-99", testUser, List.of(), 50.0, OrderStatus.COMPLETED, LocalDateTime.now());
        PointTransaction existingTx = new PointTransaction("u1", "anna@gmail.com", "ord-99", 5, PointTransactionType.EARNED, "Already awarded");

        when(pointTransactionRepository.findByOrderId("ord-99")).thenReturn(List.of(existingTx));

        PointTransactionDto dto = loyaltyService.awardPointsForOrder(order);

        assertEquals(5, dto.points());
        verify(userRepository, never()).save(any(User.class));
        verify(pointTransactionRepository, never()).save(any(PointTransaction.class));
    }

    @Test
    @DisplayName("Should deduct points successfully when balance is sufficient")
    void shouldDeductPointsSuccessfully() {
        when(userRepository.findByEmail("anna@gmail.com")).thenReturn(Optional.of(testUser));
        when(pointTransactionRepository.save(any(PointTransaction.class))).thenAnswer(inv -> inv.getArgument(0));

        PointTransactionDto dto = loyaltyService.deductPoints("anna@gmail.com", 20, "Voucher exchange");

        assertEquals(20, dto.points());
        assertEquals(PointTransactionType.SPENT, dto.type());
        assertEquals(10, testUser.getPoints()); // 30 - 20 = 10
        verify(userRepository).save(testUser);
    }

    @Test
    @DisplayName("Should throw InsufficientPointsException when balance is too low")
    void shouldThrowWhenPointsInsufficient() {
        when(userRepository.findByEmail("anna@gmail.com")).thenReturn(Optional.of(testUser));

        assertThrows(InsufficientPointsException.class, () ->
                loyaltyService.deductPoints("anna@gmail.com", 50, "Voucher exchange"));

        assertEquals(30, testUser.getPoints()); // unchanged
        verify(userRepository, never()).save(testUser);
    }

    @Test
    @DisplayName("Should add bonus points")
    void shouldAddBonusPoints() {
        AddPointsRequest request = new AddPointsRequest("anna@gmail.com", 15, "Birthday gift");
        when(userRepository.findByEmail("anna@gmail.com")).thenReturn(Optional.of(testUser));
        when(pointTransactionRepository.save(any(PointTransaction.class))).thenAnswer(inv -> inv.getArgument(0));

        PointTransactionDto dto = loyaltyService.addBonusPoints(request);

        assertEquals(15, dto.points());
        assertEquals(PointTransactionType.BONUS, dto.type());
        assertEquals(45, testUser.getPoints()); // 30 + 15
        verify(userRepository).save(testUser);
    }
}
