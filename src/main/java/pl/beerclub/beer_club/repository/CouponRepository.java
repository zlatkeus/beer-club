package pl.beerclub.beer_club.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import pl.beerclub.beer_club.model.Coupon;
import pl.beerclub.beer_club.model.CouponStatus;

import java.util.List;
import java.util.Optional;

@Repository
public interface CouponRepository extends MongoRepository<Coupon, String> {
    Optional<Coupon> findByCode(String code);
    List<Coupon> findByUserEmailOrderByCreatedAtDesc(String userEmail);
    List<Coupon> findByUserEmailAndStatus(String userEmail, CouponStatus status);
    boolean existsByCode(String code);
}
