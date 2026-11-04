package pl.beerclub.beer_club.service;

import pl.beerclub.beer_club.dto.CreateOrderRequest;
import pl.beerclub.beer_club.dto.OrderResponseDto;
import pl.beerclub.beer_club.model.OrderStatus;

import java.util.List;

public interface OrderService {
    OrderResponseDto createOrder(CreateOrderRequest request);
    OrderResponseDto getOrderById(String id);
    OrderResponseDto updateOrderStatus(String id, OrderStatus newStatus);
    List<OrderResponseDto> getAllOrders();
    List<OrderResponseDto> getOrdersByStatus(OrderStatus status);
}
