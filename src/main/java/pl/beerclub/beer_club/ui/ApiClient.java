package pl.beerclub.beer_club.ui;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import pl.beerclub.beer_club.dto.AuthResponse;
import pl.beerclub.beer_club.dto.LoginRequest;
import pl.beerclub.beer_club.dto.RegisterRequest;
import pl.beerclub.beer_club.dto.CreateCouponTemplateRequest;
import pl.beerclub.beer_club.model.Beer;

import java.util.List;
import java.util.Map;

@Service
public class ApiClient {
    private final RestClient client = RestClient.builder().baseUrl("http://localhost:8080").build();

    public AuthResponse login(String username, String password) {
        return client.post().uri("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .body(new LoginRequest(username, password)).retrieve().body(AuthResponse.class);
    }

    public void register(String username, String email, String password, String name) {
        client.post().uri("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .body(new RegisterRequest(username, email, password, name)).retrieve().toBodilessEntity();
    }

    public List<Beer> beers() {
        List<Beer> result = client.get().uri("/api/beers?availableOnly=true").retrieve()
                .body(new ParameterizedTypeReference<>() { });
        return result == null ? List.of() : result;
    }

    public Map<?, ?> profile(String token) {
        return client.get().uri("/api/users/me").headers(h -> h.setBearerAuth(token)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }

    public void createBeer(String token, Beer beer) {
        client.post().uri("/api/admin/beers").headers(h -> h.setBearerAuth(token))
                .contentType(MediaType.APPLICATION_JSON).body(beer).retrieve().toBodilessEntity();
    }

    public void createCoupon(String token, CreateCouponTemplateRequest coupon) {
        client.post().uri("/api/admin/coupons").headers(h -> h.setBearerAuth(token))
                .contentType(MediaType.APPLICATION_JSON).body(coupon).retrieve().toBodilessEntity();
    }

    public String exportBeers(String token) {
        return client.get().uri("/api/admin/data/beers/export").headers(h -> h.setBearerAuth(token))
                .retrieve().body(String.class);
    }

    public void importBeers(String token, String json) {
        client.post().uri("/api/admin/data/beers/import").headers(h -> h.setBearerAuth(token))
                .contentType(MediaType.APPLICATION_JSON).body(json).retrieve().toBodilessEntity();
    }

    public String exportUsers(String token) {
        return client.get().uri("/api/admin/data/users/export").headers(h -> h.setBearerAuth(token))
                .retrieve().body(String.class);
    }

    public void importUsers(String token, String json) {
        client.post().uri("/api/admin/data/users/import").headers(h -> h.setBearerAuth(token))
                .contentType(MediaType.APPLICATION_JSON).body(json).retrieve().toBodilessEntity();
    }

    public String exportOrders(String token) {
        return client.get().uri("/api/admin/data/orders/export").headers(h -> h.setBearerAuth(token))
                .retrieve().body(String.class);
    }

    public void importOrders(String token, String json) {
        client.post().uri("/api/admin/data/orders/import").headers(h -> h.setBearerAuth(token))
                .contentType(MediaType.APPLICATION_JSON).body(json).retrieve().toBodilessEntity();
    }

    public String exportCoupons(String token) {
        return client.get().uri("/api/admin/data/coupons/export").headers(h -> h.setBearerAuth(token))
                .retrieve().body(String.class);
    }

    public void importCoupons(String token, String json) {
        client.post().uri("/api/admin/data/coupons/import").headers(h -> h.setBearerAuth(token))
                .contentType(MediaType.APPLICATION_JSON).body(json).retrieve().toBodilessEntity();
    }

    public String exportPoints(String token) {
        return client.get().uri("/api/admin/data/points/export").headers(h -> h.setBearerAuth(token))
                .retrieve().body(String.class);
    }

    public void importPoints(String token, String json) {
        client.post().uri("/api/admin/data/points/import").headers(h -> h.setBearerAuth(token))
                .contentType(MediaType.APPLICATION_JSON).body(json).retrieve().toBodilessEntity();
    }
}
