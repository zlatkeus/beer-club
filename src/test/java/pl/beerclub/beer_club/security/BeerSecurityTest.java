package pl.beerclub.beer_club.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pl.beerclub.beer_club.model.Beer;
import pl.beerclub.beer_club.repository.BeerRepository;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BeerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BeerRepository beerRepository;

    @Test
    void anyoneCanReadBeerCatalog() throws Exception {
        mockMvc.perform(get("/api/beers"))
                .andExpect(status().isOk());
    }

    @Test
    void onlyAdminCanCreateUpdateAndDeleteBeer() throws Exception {
        String beerJson = """
                {"name":"Test beer","description":"Test","price":10.0,"type":"Lager","alcohol":5.0,"volumeMl":500,"available":true}
                """;

        mockMvc.perform(post("/api/beers").contentType(MediaType.APPLICATION_JSON).content(beerJson))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/beers").with(user("client").roles("CLIENT"))
                        .contentType(MediaType.APPLICATION_JSON).content(beerJson))
                .andExpect(status().isForbidden());

        Beer beer = beerRepository.save(new Beer("Test beer", "Test", 10.0, "Lager", 5.0, 500, true));
        mockMvc.perform(put("/api/beers/" + beer.getId()).contentType(MediaType.APPLICATION_JSON).content(beerJson))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/api/beers/" + beer.getId()))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(put("/api/beers/" + beer.getId()).with(user("client").roles("CLIENT"))
                        .contentType(MediaType.APPLICATION_JSON).content(beerJson))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/beers/" + beer.getId()).with(user("client").roles("CLIENT")))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/beers").with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content(beerJson))
                .andExpect(status().isCreated());
        mockMvc.perform(put("/api/beers/" + beer.getId()).with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content(beerJson))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/beers/" + beer.getId()).with(user("admin").roles("ADMIN")))
                .andExpect(status().isNoContent());
    }
}
