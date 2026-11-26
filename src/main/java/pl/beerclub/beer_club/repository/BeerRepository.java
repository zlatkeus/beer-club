package pl.beerclub.beer_club.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import pl.beerclub.beer_club.model.Beer;

import java.util.List;
import java.util.Optional;

@Repository
public interface BeerRepository extends MongoRepository<Beer, String> {
    List<Beer> findByAvailable(boolean available);
    List<Beer> findByType(String type);
    Optional<Beer> findByName(String name);
}
