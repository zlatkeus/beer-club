package pl.beerclub.beer_club.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pl.beerclub.beer_club.model.PointTransaction;
import pl.beerclub.beer_club.model.PointTransactionType;
import pl.beerclub.beer_club.model.Role;
import pl.beerclub.beer_club.model.User;
import pl.beerclub.beer_club.repository.PointTransactionRepository;
import pl.beerclub.beer_club.repository.UserRepository;

import java.util.Set;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LoyaltyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PointTransactionRepository pointTransactionRepository;

    private User testUser;

    @BeforeEach
    void setUp() {
        pointTransactionRepository.deleteAll(pointTransactionRepository.findByUserEmailOrderByCreatedAtDesc("loyaltytest@beerclub.pl"));

        testUser = userRepository.findByEmail("loyaltytest@beerclub.pl")
                .orElseGet(() -> {
                    User u = new User("loyaltytest", "loyaltytest@beerclub.pl", "pass", "Loyalty Tester");
                    u.setPoints(85);
                    u.setRoles(Set.of(Role.ROLE_CLIENT));
                    return userRepository.save(u);
                });
        testUser.setPoints(85);
        userRepository.save(testUser);
    }

    @Test
    @DisplayName("Should retrieve loyalty point balance by email")
    void shouldGetPointBalance() throws Exception {
        mockMvc.perform(get("/api/points?email=loyaltytest@beerclub.pl"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userEmail").value("loyaltytest@beerclub.pl"))
                .andExpect(jsonPath("$.points").value(85));
    }

    @Test
    @DisplayName("Should retrieve points transaction history")
    void shouldGetPointHistory() throws Exception {
        pointTransactionRepository.save(new PointTransaction(
                testUser.getId(),
                "loyaltytest@beerclub.pl",
                "ord-hist-1",
                10,
                PointTransactionType.EARNED,
                "Order earned points"
        ));

        mockMvc.perform(get("/api/points/history?email=loyaltytest@beerclub.pl"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(empty())))
                .andExpect(jsonPath("$[0].userEmail").value("loyaltytest@beerclub.pl"))
                .andExpect(jsonPath("$[0].type").value("EARNED"));
    }

    @Test
    @DisplayName("Should award bonus points and update user balance")
    void shouldAddBonusPoints() throws Exception {
        String bonusJson = """
                {
                    "userEmail": "loyaltytest@beerclub.pl",
                    "points": 25,
                    "description": "Welcome promotion bonus"
                }
                """;

        mockMvc.perform(post("/api/points/bonus")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bonusJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.points").value(25))
                .andExpect(jsonPath("$.type").value("BONUS"))
                .andExpect(jsonPath("$.description").value("Welcome promotion bonus"));

        User refreshed = userRepository.findByEmail("loyaltytest@beerclub.pl").orElseThrow();
        assertEquals(110, refreshed.getPoints()); // 85 + 25 = 110
    }

    @Test
    @DisplayName("Should return 404 when querying balance for non-existent user")
    void shouldReturn404WhenUserNotFound() throws Exception {
        mockMvc.perform(get("/api/points?email=nonexistent-user-999@beerclub.pl"))
                .andExpect(status().isNotFound());
    }
}
