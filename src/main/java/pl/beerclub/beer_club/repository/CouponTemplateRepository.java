package pl.beerclub.beer_club.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import pl.beerclub.beer_club.model.CouponTemplate;

import java.util.List;

@Repository
public interface CouponTemplateRepository extends MongoRepository<CouponTemplate, String> {
    List<CouponTemplate> findByActive(boolean active);
}
