package pl.beerclub.beer_club.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import pl.beerclub.beer_club.model.Order;
import pl.beerclub.beer_club.model.OrderStatus;

import java.util.List;

@Repository
public interface OrderRepository extends MongoRepository<Order, String> {
    List<Order> findByStatus(OrderStatus status);
    List<Order> findByOrderByCreatedAtDesc();
}
