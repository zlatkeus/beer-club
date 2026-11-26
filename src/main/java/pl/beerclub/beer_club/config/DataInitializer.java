package pl.beerclub.beer_club.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import pl.beerclub.beer_club.model.Beer;
import pl.beerclub.beer_club.model.CouponTemplate;
import pl.beerclub.beer_club.model.Role;
import pl.beerclub.beer_club.model.User;
import pl.beerclub.beer_club.repository.BeerRepository;
import pl.beerclub.beer_club.repository.CouponTemplateRepository;
import pl.beerclub.beer_club.repository.UserRepository;

import java.util.List;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {
    private final BeerRepository beerRepository;
    private final UserRepository userRepository;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
    private final CouponTemplateRepository couponTemplateRepository;

    public DataInitializer(BeerRepository beerRepository,
                           UserRepository userRepository,
                           org.springframework.security.crypto.password.PasswordEncoder passwordEncoder,
                           CouponTemplateRepository couponTemplateRepository) {
        this.beerRepository = beerRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.couponTemplateRepository = couponTemplateRepository;
    }

    @Override
    public void run(String... args) {
        if (beerRepository.count() == 0) {
            beerRepository.saveAll(List.of(
                    new Beer("Pilsner Urquell", "Tradycyjny czeski jasny lager o wyrazistej chmielowej goryczce.", 14.50, "Pilsner", 4.4, 500, true, "/images/beers/pilsner.png"),
                    new Beer("Guinness Extra Stout", "Ciemne piwo znanej marki o glebokim smaku palonego slodu i nutach kawy.", 18.00, "Stout", 4.2, 500, true, "/images/beers/stout.png"),
                    new Beer("Paulaner Hefe-Weissbier", "Niemieckie niefiltrowane piwo pszeniczne o aromacie banana i gozdzikow.", 16.00, "Wheat", 5.5, 500, true, "/images/beers/wheat.png"),
                    new Beer("BrewDog Punk IPA", "Klasyczna amerykanska IPA z intensywnym aromatem owocow tropikalnych.", 19.50, "IPA", 5.4, 330, true, "/images/beers/ipa.png"),
                    new Beer("Zywiec Jasne Pelne", "Popularny polski lager o orzezwiajacym i zbalansowanym smaku.", 11.00, "Lager", 5.5, 500, true, "/images/beers/lager.png")
            ));
        }

        if (userRepository.count() == 0) {
            userRepository.saveAll(List.of(
                    new User(null, "admin", "admin@beerclub.pl", passwordEncoder.encode("admin123"), "Administrator", 0, Set.of(Role.ROLE_ADMIN, Role.ROLE_EMPLOYEE, Role.ROLE_CLIENT)),
                    new User(null, "bartender", "employee@beerclub.pl", passwordEncoder.encode("emp123"), "Barman Jan", 50, Set.of(Role.ROLE_EMPLOYEE, Role.ROLE_CLIENT)),
                    new User(null, "anna", "anna@gmail.com", passwordEncoder.encode("anna123"), "Anna Kowalska", 120, Set.of(Role.ROLE_CLIENT))
            ));
        }

        if (couponTemplateRepository.count() == 0) {
            couponTemplateRepository.saveAll(List.of(
                    new CouponTemplate("Darmowe piwo", "Odbierz dowolne darmowe piwo z kranu", 30, "FREE_BEER", 100.0),
                    new CouponTemplate("2 piwa w cenie 1", "Drugie piwo gratis przy zamowieniu dwoch", 20, "TWO_FOR_ONE", 50.0),
                    new CouponTemplate("Znizka 15 zl", "Znizka 15 zl na cale zamowienie w barze", 25, "FIXED_AMOUNT", 15.0),
                    new CouponTemplate("Znizka 20% na kraft", "Znizka 20% na wszystkie piwa kraftowe", 35, "PERCENTAGE", 20.0)
            ));
        }
    }
}
