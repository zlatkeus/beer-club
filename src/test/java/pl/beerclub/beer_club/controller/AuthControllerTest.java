package pl.beerclub.beer_club.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import pl.beerclub.beer_club.model.Role;
import pl.beerclub.beer_club.model.User;
import pl.beerclub.beer_club.repository.UserRepository;

import java.util.Set;
import java.util.UUID;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        if (!userRepository.existsByUsername("authtestuser")) {
            User testUser = new User("authtestuser", "authtest@beerclub.pl", passwordEncoder.encode("secret123"), "Auth User");
            testUser.setRoles(Set.of(Role.ROLE_CLIENT));
            userRepository.save(testUser);
        }
    }

    @Test
    @DisplayName("Should successfully authenticate user and return JWT")
    void shouldLoginSuccessfully() throws Exception {
        String loginJson = """
                {
                    "username": "authtestuser",
                    "password": "secret123"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.username").value("authtestuser"))
                .andExpect(jsonPath("$.type").value("Bearer"));
    }

    @Test
    @DisplayName("Should reject login with bad credentials")
    void shouldRejectBadCredentials() throws Exception {
        String badLoginJson = """
                {
                    "username": "authtestuser",
                    "password": "wrongpassword"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badLoginJson))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should reject registration if username already taken")
    void shouldRejectDuplicateUsername() throws Exception {
        String duplicateRegisterJson = """
                {
                    "username": "authtestuser",
                    "email": "different@beerclub.pl",
                    "password": "password123",
                    "name": "Duplicate User"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateRegisterJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Username is already taken"));
    }

    @Test
    @DisplayName("Public registration always creates a client, even if admin role is requested")
    void registrationCannotCreateAdmin() throws Exception {
        String username = "role-test-" + UUID.randomUUID();
        String email = username + "@beerclub.pl";
        String registerJson = """
                {
                    "username": "%s",
                    "email": "%s",
                    "password": "password123",
                    "name": "Role Test",
                    "roles": ["ROLE_ADMIN", "ROLE_EMPLOYEE"]
                }
                """.formatted(username, email);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated());

        User createdUser = userRepository.findByUsername(username).orElseThrow();
        org.junit.jupiter.api.Assertions.assertEquals(Set.of(Role.ROLE_CLIENT), createdUser.getRoles());
    }
}
