package pl.beerclub.beer_club.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pl.beerclub.beer_club.model.CouponTemplate;
import pl.beerclub.beer_club.model.Role;
import pl.beerclub.beer_club.model.User;
import pl.beerclub.beer_club.repository.CouponRepository;
import pl.beerclub.beer_club.repository.CouponTemplateRepository;
import pl.beerclub.beer_club.repository.UserRepository;

import java.util.Set;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CouponControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CouponTemplateRepository couponTemplateRepository;

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private UserRepository userRepository;

    private CouponTemplate testTemplate;
    private User testUser;

    @BeforeEach
    void setUp() {
        couponRepository.deleteAll(couponRepository.findByUserEmailOrderByCreatedAtDesc("coupontest@beerclub.pl"));

        testTemplate = couponTemplateRepository.save(new CouponTemplate(
                "Darmowy Stout",
                "Odbierz darmowe ciemne piwo",
                30,
                "FREE_BEER",
                100.0
        ));

        testUser = userRepository.findByEmail("coupontest@beerclub.pl")
                .orElseGet(() -> {
                    User u = new User("coupontest", "coupontest@beerclub.pl", "pass", "Coupon Tester");
                    u.setPoints(100);
                    u.setRoles(Set.of(Role.ROLE_CLIENT));
                    return userRepository.save(u);
                });
        testUser.setPoints(100);
        userRepository.save(testUser);
    }

    @Test
    @DisplayName("Should retrieve available coupon templates")
    void shouldGetAvailableCoupons() throws Exception {
        mockMvc.perform(get("/api/coupons"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(empty())));
    }

    @Test
    @DisplayName("Should successfully redeem coupon and deduct points from balance")
    void shouldRedeemCouponSuccessfully() throws Exception {
        String redeemJson = """
                {
                    "userEmail": "coupontest@beerclub.pl",
                    "couponTemplateId": "%s"
                }
                """.formatted(testTemplate.getId());

        mockMvc.perform(post("/api/coupons/redeem")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(redeemJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code", startsWith("BEER-")))
                .andExpect(jsonPath("$.name").value("Darmowy Stout"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        // Verify points were deducted in database (100 - 30 = 70)
        User refreshedUser = userRepository.findByEmail("coupontest@beerclub.pl").orElseThrow();
        assertEquals(70, refreshedUser.getPoints());
    }

    @Test
    @DisplayName("Should redeem coupon using path variable endpoint")
    void shouldRedeemCouponByPath() throws Exception {
        mockMvc.perform(post("/api/coupons/" + testTemplate.getId() + "/redeem?email=coupontest@beerclub.pl"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code", startsWith("BEER-")))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("Should retrieve user personal coupons")
    void shouldGetMyCoupons() throws Exception {
        // First redeem one coupon
        String redeemJson = """
                {
                    "userEmail": "coupontest@beerclub.pl",
                    "couponTemplateId": "%s"
                }
                """.formatted(testTemplate.getId());

        mockMvc.perform(post("/api/coupons/redeem")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(redeemJson))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/coupons/my?email=coupontest@beerclub.pl"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(empty())))
                .andExpect(jsonPath("$[0].userEmail").value("coupontest@beerclub.pl"));
    }

    @Test
    @DisplayName("Should reject redemption when user has insufficient points")
    void shouldRejectRedemptionWhenPointsInsufficient() throws Exception {
        testUser.setPoints(10); // cost is 30
        userRepository.save(testUser);

        String redeemJson = """
                {
                    "userEmail": "coupontest@beerclub.pl",
                    "couponTemplateId": "%s"
                }
                """.formatted(testTemplate.getId());

        mockMvc.perform(post("/api/coupons/redeem")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(redeemJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Admin coupon management requires ROLE_ADMIN")
    void testAdminCouponManagementSecurity() throws Exception {
        String newTemplateJson = """
                {
                    "name": "Admin Voucher",
                    "description": "50% off",
                    "pointsCost": 40,
                    "discountType": "PERCENTAGE",
                    "discountValue": 50.0
                }
                """;

        // Unauthorized when not logged in
        mockMvc.perform(post("/api/admin/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newTemplateJson))
                .andExpect(status().isUnauthorized());

        // Forbidden when role is CLIENT
        mockMvc.perform(post("/api/admin/coupons")
                        .with(user("client").roles("CLIENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newTemplateJson))
                .andExpect(status().isForbidden());

        // Allowed when role is ADMIN
        mockMvc.perform(post("/api/admin/coupons")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newTemplateJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Admin Voucher"));
    }
}
