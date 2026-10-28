package pl.beerclub.beer_club.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import pl.beerclub.beer_club.model.Beer;
import pl.beerclub.beer_club.repository.BeerRepository;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    private final BeerRepository beerRepository;

    public DataInitializer(BeerRepository beerRepository) {
        this.beerRepository = beerRepository;
    }

    @Override
    public void run(String... args) {
        if (beerRepository.count() == 0) {
            beerRepository.saveAll(List.of(
                    new Beer("Pilsner Urquell", "Tradycyjny czeski jasny lager o wyrazistej chmielowej goryczce.", 14.50, "Pilsner", 4.4, 500, true),
                    new Beer("Guinness Extra Stout", "Ciemne piwo znanej marki o glebokim smaku palonego slodu i nutach kawy.", 18.00, "Stout", 4.2, 500, true),
                    new Beer("Paulaner Hefe-Weissbier", "Niemieckie niefiltrowane piwo pszeniczne o aromacie banana i gozdzikow.", 16.00, "Wheat", 5.5, 500, true),
                    new Beer("BrewDog Punk IPA", "Klasyczna amerykanska IPA z intensywnym aromatem owocow tropikalnych.", 19.50, "IPA", 5.4, 330, true),
                    new Beer("Zywiec Jasne Pelne", "Popularny polski lager o orzezwiajacym i zbalansowanym smaku.", 11.00, "Lager", 5.5, 500, true)
            ));
        }
    }
}
