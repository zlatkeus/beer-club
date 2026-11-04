package pl.beerclub.beer_club;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import pl.beerclub.beer_club.model.Beer;
import pl.beerclub.beer_club.model.Coupon;
import pl.beerclub.beer_club.model.Order;
import pl.beerclub.beer_club.model.User;

import java.util.ArrayList;
import java.util.List;

@SpringBootApplication
public class BeerClubApplication {

    public static void main(String[] args) {
        User user = new User("anna", "anna@gmail.com", "password123", "Anna");
        user.setId("1");
        Beer beer = new Beer("1", "Warka", "Ciemne piwo", 10.0, "Black", 5.0, 500, true);
        Order order = new Order(1L, user, beer, 5);
        System.out.println("Klient: " + user.getName());
        System.out.println("Piwo: " + beer.getName());
        System.out.println("Cena zamowienia: " + order.getTotalPrice());
        order.completeOrder();

        System.out.println("Status: " + order.getStatus());
        System.out.println("Punkty klienta: " + user.getPoints());

        List<Coupon> couponCatalog = new ArrayList<>();
        couponCatalog.add(new Coupon("Darmowe piwo", 10));
        couponCatalog.add(new Coupon("2 piwa w cenie 1", 20));
        System.out.println("Kupony:");
        for (Coupon coupon : couponCatalog) {
            System.out.println("Nazwa: " + coupon.getName() + " cena: " + coupon.getPointsCost() + " punktow");
        }
        Coupon selectedCoupon = couponCatalog.get(1);
        System.out.println("Klient: " + user.getName());

        System.out.println("Punkty przed zakupem: " + user.getPoints());

        if (user.buyCoupon(selectedCoupon)) {
            System.out.println("Kupiono kupon: " + selectedCoupon.getName());
        } else {
            System.out.println("Brak  punktow.");
        }

        System.out.println("AKCJA +500 PUNKTOW");
        user.addPoints(500);

        System.out.println("Punkty przed zakupem: " + user.getPoints());
        if (user.buyCoupon(selectedCoupon)) {
            System.out.println("Kupiono kupon: " + selectedCoupon.getName());
        } else {
            System.out.println("Brak  punktow.");
        }

        System.out.println("Punkty po zakupie: " + user.getPoints());
        System.out.println("Moje kupony");
        for (Coupon coupon : user.getCoupons()) {
            System.out.println(coupon.getName());
        }

        SpringApplication.run(BeerClubApplication.class, args);
    }
}
