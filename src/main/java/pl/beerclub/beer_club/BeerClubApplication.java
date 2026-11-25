package pl.beerclub.beer_club;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.theme.Theme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import pl.beerclub.beer_club.model.Beer;
import pl.beerclub.beer_club.model.Coupon;
import pl.beerclub.beer_club.model.Order;

import pl.beerclub.beer_club.model.OrderItem;

import pl.beerclub.beer_club.model.User;

import java.util.ArrayList;
import java.util.List;

@SpringBootApplication(excludeName = {
        "com.vaadin.hilla.EndpointControllerConfiguration",
        "com.vaadin.flow.spring.SpringSecurityAutoConfiguration"
})
@Theme("beerclub")
public class BeerClubApplication implements AppShellConfigurator {

	public static void main(String[] args) {
        


        SpringApplication.run(BeerClubApplication.class, args);
    }
}
