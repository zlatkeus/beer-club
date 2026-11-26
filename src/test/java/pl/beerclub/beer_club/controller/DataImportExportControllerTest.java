package pl.beerclub.beer_club.controller;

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

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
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
    void clientCannotImportOrExportAdminData() throws Exception {
        mockMvc.perform(get("/api/admin/data/users/export").with(user("client").roles("CLIENT")))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/admin/data/beers/import").with(user("client").roles("CLIENT"))
                        .contentType(MediaType.APPLICATION_JSON).content("[]"))
                .andExpect(status().isForbidden());
    }
}
