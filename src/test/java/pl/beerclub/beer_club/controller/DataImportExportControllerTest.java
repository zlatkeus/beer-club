package pl.beerclub.beer_club.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import pl.beerclub.beer_club.model.Coupon;
import pl.beerclub.beer_club.model.CouponStatus;
import pl.beerclub.beer_club.model.PointTransaction;
import pl.beerclub.beer_club.model.PointTransactionType;
import pl.beerclub.beer_club.model.Role;
import pl.beerclub.beer_club.model.User;
import pl.beerclub.beer_club.repository.CouponRepository;
import pl.beerclub.beer_club.repository.CouponTemplateRepository;
import pl.beerclub.beer_club.repository.OrderRepository;
import pl.beerclub.beer_club.repository.PointTransactionRepository;
import pl.beerclub.beer_club.repository.UserRepository;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DataImportExportControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private CouponTemplateRepository couponTemplateRepository;

    @Autowired
    private PointTransactionRepository pointTransactionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void adminCanExportBeersAsJsonFile() throws Exception {
        mockMvc.perform(get("/api/admin/data/beers/export").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("beers.json")))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void adminCanImportBeersAndTheImportCreatesNewIds() throws Exception {
        String json = """
                [{"id":"old-id","name":"Imported beer","description":"Test","price":10.0,
                  "type":"Lager","alcohol":5.0,"volumeMl":500,"available":true}]
                """;

        mockMvc.perform(post("/api/admin/data/beers/import")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.imported").value(1));

        mockMvc.perform(get("/api/admin/data/beers/export").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Imported beer")))
                .andExpect(content().string(not(containsString("old-id"))));
    }

    @Test
    void adminCanImportUserAndPasswordIsHashed() throws Exception {
        String username = "json-user-" + UUID.randomUUID();
        String password = "json-pass-123";
        String json = """
                [{"username":"%s","email":"%s@beerclub.pl","name":"JSON User","points":5,
                  "roles":["ROLE_CLIENT"],"password":"%s"}]
                """.formatted(username, username, password);

        mockMvc.perform(post("/api/admin/data/users/import")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.created").value(1));

        User imported = userRepository.findByUsername(username).orElseThrow();
        assertTrue(passwordEncoder.matches(password, imported.getPassword()));
        assertEquals(Set.of(Role.ROLE_CLIENT), imported.getRoles());
    }

    @Test
    void exportedUserFileDoesNotContainPasswordHashes() throws Exception {
        mockMvc.perform(get("/api/admin/data/users/export").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("users.json")))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string(not(containsString("\"password\""))));
    }

    @Test
    void adminCanExportOrdersAsJsonFile() throws Exception {
        mockMvc.perform(get("/api/admin/data/orders/export").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("orders.json")))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void adminCanImportOrdersFromJson() throws Exception {
        String userEmail = "order-import-" + UUID.randomUUID() + "@beerclub.pl";
        String json = """
                [{
                    "userEmail": "%s",
                    "userName": "Order Tester",
                    "items": [
                        {"beerName": "Imported Test Beer", "quantity": 3, "unitPrice": 12.50}
                    ],
                    "totalPrice": 37.50,
                    "discountAmount": 0.0,
                    "couponCode": null,
                    "status": "COMPLETED"
                }]
                """.formatted(userEmail);

        mockMvc.perform(post("/api/admin/data/orders/import")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.imported").value(1));

        assertTrue(userRepository.findByEmail(userEmail).isPresent());
        mockMvc.perform(get("/api/admin/data/orders/export").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(userEmail)))
                .andExpect(content().string(containsString("Imported Test Beer")));
    }

    @Test
    void adminCanExportCouponsAsJsonFile() throws Exception {
        mockMvc.perform(get("/api/admin/data/coupons/export").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("coupons.json")))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void adminCanImportCouponsBackupFromJson() throws Exception {
        String testCode = "TEST-IMPORT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String json = """
                {
                    "templates": [
                        {"name": "Template Test Import", "description": "Desc", "pointsCost": 25, "discountType": "FIXED", "discountValue": 10.0, "active": true}
                    ],
                    "coupons": [
                        {"code": "%s", "name": "Voucher Test", "pointsCost": 25, "discountType": "FIXED", "discountValue": 10.0, "userEmail": "anna@gmail.com", "status": "ACTIVE"}
                    ]
                }
                """.formatted(testCode);

        mockMvc.perform(post("/api/admin/data/coupons/import")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.importedTemplates").value(1))
                .andExpect(jsonPath("$.importedCoupons").value(1));

        assertTrue(couponRepository.findByCode(testCode).isPresent());
    }

    @Test
    void adminCanExportPointsHistoryAsJsonFile() throws Exception {
        mockMvc.perform(get("/api/admin/data/points/export").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("points.json")))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void adminCanImportPointsTransactionsFromJson() throws Exception {
        String email = "points-import-" + UUID.randomUUID() + "@beerclub.pl";
        String json = """
                [{
                    "userEmail": "%s",
                    "points": 50,
                    "type": "BONUS",
                    "description": "Bonus test points"
                }]
                """.formatted(email);

        mockMvc.perform(post("/api/admin/data/points/import")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.imported").value(1));

        List<PointTransaction> txs = pointTransactionRepository.findByUserEmailOrderByCreatedAtDesc(email);
        assertFalse(txs.isEmpty());
        assertEquals(50, txs.get(0).getPoints());
        assertEquals(PointTransactionType.BONUS, txs.get(0).getType());
    }

    @Test
    void clientCannotImportOrExportAdminData() throws Exception {
        mockMvc.perform(get("/api/admin/data/users/export").with(user("client").roles("CLIENT")))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/admin/data/beers/import").with(user("client").roles("CLIENT"))
                        .contentType(MediaType.APPLICATION_JSON).content("[]"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/data/orders/export").with(user("client").roles("CLIENT")))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/admin/data/orders/import").with(user("client").roles("CLIENT"))
                        .contentType(MediaType.APPLICATION_JSON).content("[]"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/data/coupons/export").with(user("client").roles("CLIENT")))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/admin/data/coupons/import").with(user("client").roles("CLIENT"))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/data/points/export").with(user("client").roles("CLIENT")))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/admin/data/points/import").with(user("client").roles("CLIENT"))
                        .contentType(MediaType.APPLICATION_JSON).content("[]"))
                .andExpect(status().isForbidden());
    }
}
