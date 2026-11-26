package pl.beerclub.beer_club.service;

import org.springframework.stereotype.Service;
import pl.beerclub.beer_club.model.Beer;
import pl.beerclub.beer_club.repository.BeerRepository;

import java.util.List;
import java.util.Optional;

@Service
public class BeerService {
    private final BeerRepository beerRepository;

    public BeerService(BeerRepository beerRepository) {
        this.beerRepository = beerRepository;
    }

    public List<Beer> getAllBeers() {
        return beerRepository.findAll();
    }

    public List<Beer> getAvailableBeers() {
        return beerRepository.findByAvailable(true);
    }

    public Optional<Beer> getBeerById(String id) {
        return beerRepository.findById(id);
    }

    public Beer createBeer(Beer beer) {
        beer.setId(null);
        return beerRepository.save(beer);
    }

    public List<Beer> importBeers(List<Beer> beers) {
        if (beers == null || beers.isEmpty()) {
            throw new IllegalArgumentException("The JSON file must contain at least one beer.");
        }
        beers.forEach(this::validateImportedBeer);
        beers.forEach(beer -> beer.setId(null));
        return beerRepository.saveAll(beers);
    }

    private void validateImportedBeer(Beer beer) {
        if (beer == null || beer.getName() == null || beer.getName().isBlank()
                || beer.getType() == null || beer.getType().isBlank()) {
            throw new IllegalArgumentException("Every beer must have a name and type.");
        }
        if (!Double.isFinite(beer.getPrice()) || beer.getPrice() < 0
                || !Double.isFinite(beer.getAlcohol()) || beer.getAlcohol() < 0 || beer.getAlcohol() > 100
                || beer.getVolumeMl() <= 0) {
            throw new IllegalArgumentException("Beer price, alcohol, or volume is invalid.");
        }
    }

    public Optional<Beer> updateBeer(String id, Beer beerDetails) {
        return beerRepository.findById(id).map(existingBeer -> {
            existingBeer.setName(beerDetails.getName());
            existingBeer.setDescription(beerDetails.getDescription());
            existingBeer.setPrice(beerDetails.getPrice());
            existingBeer.setType(beerDetails.getType());
            existingBeer.setImageUrl(beerDetails.getImageUrl());
            existingBeer.setAlcohol(beerDetails.getAlcohol());
            existingBeer.setVolumeMl(beerDetails.getVolumeMl());
            existingBeer.setAvailable(beerDetails.isAvailable());
            return beerRepository.save(existingBeer);
        });
    }

    public boolean deleteBeer(String id) {
        if (beerRepository.existsById(id)) {
            beerRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
