package pl.beerclub.beer_club.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.beerclub.beer_club.dto.CreateOrderItemRequest;
import pl.beerclub.beer_club.dto.CreateOrderRequest;
import pl.beerclub.beer_club.dto.OrderResponseDto;
import pl.beerclub.beer_club.exception.ResourceNotFoundException;
import pl.beerclub.beer_club.model.Beer;
import pl.beerclub.beer_club.model.Order;
import pl.beerclub.beer_club.model.OrderItem;
import pl.beerclub.beer_club.model.OrderStatus;
import pl.beerclub.beer_club.model.User;
import pl.beerclub.beer_club.repository.BeerRepository;
import pl.beerclub.beer_club.repository.OrderItemRepository;
import pl.beerclub.beer_club.repository.OrderRepository;
import pl.beerclub.beer_club.repository.UserRepository;
import pl.beerclub.beer_club.service.impl.OrderServiceImpl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private BeerRepository beerRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private LoyaltyService loyaltyService;

    @Mock
    private pl.beerclub.beer_club.repository.CouponRepository couponRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Beer beer1;
    private Beer beer2;
    private User testUser;

    @BeforeEach
    void setUp() {
        beer1 = new Beer("b1", "Pilsner Urquell", "Czech lager", 14.50, "Pilsner", 4.4, 500, true);
        beer2 = new Beer("b2", "Guinness Stout", "Irish dark stout", 18.00, "Stout", 4.2, 500, true);
        testUser = new User("u1", "anna", "anna@gmail.com", "pass", "Anna", 0, null);
    }

    @Test
    @DisplayName("Should complete a paid order and award loyalty points")
    void shouldCreateOrderSuccessfully() {
        CreateOrderRequest request = new CreateOrderRequest(
                "anna@gmail.com",
                List.of(
                        new CreateOrderItemRequest("b1", 2),
                        new CreateOrderItemRequest("b2", 1)
                )
        );

        when(beerRepository.findById("b1")).thenReturn(Optional.of(beer1));
        when(beerRepository.findById("b2")).thenReturn(Optional.of(beer2));
        when(userRepository.findByEmail("anna@gmail.com")).thenReturn(Optional.of(testUser));

        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            if (o.getId() == null) {
                o.setId("ord-123");
            }
            return o;
        });

        when(orderItemRepository.saveAll(anyList())).thenAnswer(invocation -> {
            List<OrderItem> items = invocation.getArgument(0);
            int idx = 1;
            for (OrderItem it : items) {
                it.setId("item-" + idx++);
            }
            return items;
        });

        OrderResponseDto response = orderService.createOrder(request);

        assertNotNull(response);
        assertEquals("ord-123", response.id());
        assertEquals("anna@gmail.com", response.userEmail());
        assertEquals(OrderStatus.COMPLETED, response.status());
        assertEquals(2, response.items().size());

        // 2 * 14.50 + 1 * 18.00 = 29.00 + 18.00 = 47.00
        assertEquals(47.00, response.totalPrice(), 0.001);

        verify(orderRepository, times(2)).save(any(Order.class));
        verify(orderItemRepository, times(1)).saveAll(anyList());
        verify(loyaltyService).awardPointsForOrder(any(Order.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when beer does not exist")
    void shouldThrowExceptionWhenBeerNotFound() {
        CreateOrderRequest request = new CreateOrderRequest(
                "anna@gmail.com",
                List.of(new CreateOrderItemRequest("unknown-beer", 1))
        );

        when(beerRepository.findById("unknown-beer")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> orderService.createOrder(request));
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    @DisplayName("Should update status to COMPLETED and award loyalty points to user")
    void shouldUpdateStatusToCompletedAndAwardPoints() {
        OrderItem item = new OrderItem(beer1, 2, 14.50);
        Order order = new Order("ord-100", testUser, List.of(item), 50.00, OrderStatus.SUBMITTED, LocalDateTime.now());

        when(orderRepository.findById("ord-100")).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponseDto updated = orderService.updateOrderStatus("ord-100", OrderStatus.COMPLETED);

        assertEquals(OrderStatus.COMPLETED, updated.status());
        verify(loyaltyService).awardPointsForOrder(order);
    }

    @Test
    @DisplayName("Should successfully apply fixed coupon discount when creating order")
    void shouldApplyFixedCouponDiscount() {
        CreateOrderRequest request = new CreateOrderRequest(
                "anna@gmail.com",
                List.of(new CreateOrderItemRequest("b1", 2)),
                "COUPON-FIXED-10"
        );

        pl.beerclub.beer_club.model.Coupon coupon = new pl.beerclub.beer_club.model.Coupon(
                "COUPON-FIXED-10", "tpl-1", "10 PLN off", "Discount", 10, "FIXED_AMOUNT", 10.0, "anna@gmail.com"
        );

        when(beerRepository.findById("b1")).thenReturn(Optional.of(beer1));
        when(userRepository.findByEmail("anna@gmail.com")).thenReturn(Optional.of(testUser));
        when(couponRepository.findByCode("COUPON-FIXED-10")).thenReturn(Optional.of(coupon));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            if (o.getId() == null) o.setId("ord-disc");
            return o;
        });
        when(orderItemRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        OrderResponseDto response = orderService.createOrder(request);

        assertNotNull(response);
        // 2 * 14.50 = 29.00 - 10.00 = 19.00
        assertEquals(19.00, response.totalPrice(), 0.001);
    }
}
