package pl.beerclub.beer_club.controller;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.beerclub.beer_club.model.Beer;

import java.util.List;

@RestController
@RequestMapping("/api/beers")
public class BeerController {
    @GetMapping
    public List<Beer> getBeers() {
        return List.of(
                new Beer(1L, "Warka", 10.0, "Lager"),
                new Beer(2L, "Żywiec", 12.0, "Lager"),
                new Beer(3L, "Guinness", 15.0, "Stout")
        );
    }
}
