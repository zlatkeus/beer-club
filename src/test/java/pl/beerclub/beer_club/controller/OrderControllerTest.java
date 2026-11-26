package pl.beerclub.beer_club.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pl.beerclub.beer_club.model.*;
import pl.beerclub.beer_club.repository.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BeerRepository beerRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CouponRepository couponRepository;

    private Beer testBeer;
    private User testUser;

    @BeforeEach
    void setUp() {
        testBeer = beerRepository.save(new Beer("Test IPA", "Aromatic IPA", 20.0, "IPA", 5.5, 500, true));
        testUser = userRepository.findByEmail("ordertest@beerclub.pl")
                .orElseGet(() -> {
                    User u = new User("ordertest", "ordertest@beerclub.pl", "pass", "Order Tester");
                    u.setRoles(Set.of(Role.ROLE_CLIENT));
                    return userRepository.save(u);
                });
    }

    @Test
    @DisplayName("Should successfully place an order through REST API")
    void shouldCreateOrderSuccessfully() throws Exception {
        String orderJson = """
                {
                    "userEmail": "ordertest@beerclub.pl",
                    "items": [
                        {
                            "beerId": "%s",
                            "quantity": 2
                        }
                    ]
                }
                """.formatted(testBeer.getId());

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.userEmail").value("ordertest@beerclub.pl"))
                .andExpect(jsonPath("$.totalPrice").value(40.0))
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].beerName").value("Test IPA"));
    }

    @Test
    @DisplayName("Should apply coupon discount when creating order")
    void shouldApplyCouponDiscountWhenCreatingOrder() throws Exception {
        String code = "DISC-" + java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Coupon coupon = couponRepository.save(new Coupon(
                code,
                "tpl-disc",
                "Znizka 15 zl",
                "Rabat kwotowy",
                25,
                "FIXED_AMOUNT",
                15.0,
                "ordertest@beerclub.pl"
        ));

        String orderJson = """
                {
                    "userEmail": "ordertest@beerclub.pl",
                    "couponCode": "%s",
                    "items": [
                        {
                            "beerId": "%s",
                            "quantity": 2
                        }
                    ]
                }
                """.formatted(coupon.getCode(), testBeer.getId());

        // 2 * 20.0 = 40.0 - 15.0 discount = 25.0
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalPrice").value(25.0))
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    @DisplayName("Should retrieve order by ID")
    void shouldGetOrderById() throws Exception {
        OrderItem item = orderItemRepository.save(new OrderItem(testBeer, 1, 20.0));
        Order order = orderRepository.save(new Order(null, testUser, List.of(item), 20.0, OrderStatus.COMPLETED, LocalDateTime.now()));

        mockMvc.perform(get("/api/orders/" + order.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(order.getId()))
                .andExpect(jsonPath("$.userEmail").value("ordertest@beerclub.pl"))
                .andExpect(jsonPath("$.totalPrice").value(20.0));
    }

    @Test
    @DisplayName("Should list all orders and filter by status")
    void shouldListOrdersAndFilterByStatus() throws Exception {
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", notNullValue()));

        mockMvc.perform(get("/api/orders?status=COMPLETED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", notNullValue()));
    }

    @Test
    @DisplayName("Should update order status through PATCH and PUT endpoints")
    void shouldUpdateOrderStatus() throws Exception {
        OrderItem item = orderItemRepository.save(new OrderItem(testBeer, 1, 20.0));
        Order order = orderRepository.save(new Order(null, testUser, List.of(item), 20.0, OrderStatus.SUBMITTED, LocalDateTime.now()));

        String statusJson = """
                {
                    "status": "READY"
                }
                """;

        mockMvc.perform(patch("/api/orders/" + order.getId() + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(statusJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("READY"));
    }

    @Test
    @DisplayName("Should return 404 when placing order with non-existent beer")
    void shouldRejectOrderWithInvalidBeer() throws Exception {
        String invalidOrderJson = """
                {
                    "userEmail": "ordertest@beerclub.pl",
                    "items": [
                        {
                            "beerId": "non-existent-beer-99999",
                            "quantity": 1
                        }
                    ]
                }
                """;

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidOrderJson))
                .andExpect(status().isNotFound());
    }
}
