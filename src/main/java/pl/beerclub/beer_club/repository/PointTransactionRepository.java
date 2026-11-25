package pl.beerclub.beer_club.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import pl.beerclub.beer_club.model.PointTransaction;

import java.util.List;

@Repository
public interface PointTransactionRepository extends MongoRepository<PointTransaction, String> {
    List<PointTransaction> findByUserEmailOrderByCreatedAtDesc(String userEmail);
    List<PointTransaction> findByUserIdOrderByCreatedAtDesc(String userId);
    List<PointTransaction> findByOrderId(String orderId);
}
