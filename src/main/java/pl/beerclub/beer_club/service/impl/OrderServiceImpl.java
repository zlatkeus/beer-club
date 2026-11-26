package pl.beerclub.beer_club.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.beerclub.beer_club.dto.CreateOrderItemRequest;
import pl.beerclub.beer_club.dto.CreateOrderRequest;
import pl.beerclub.beer_club.dto.OrderItemDto;
import pl.beerclub.beer_club.dto.OrderResponseDto;
import pl.beerclub.beer_club.exception.ResourceNotFoundException;
import pl.beerclub.beer_club.model.Beer;
import pl.beerclub.beer_club.model.Coupon;
import pl.beerclub.beer_club.model.Order;
import pl.beerclub.beer_club.model.OrderItem;
import pl.beerclub.beer_club.model.OrderStatus;
import pl.beerclub.beer_club.model.User;
import pl.beerclub.beer_club.repository.BeerRepository;
import pl.beerclub.beer_club.repository.CouponRepository;
import pl.beerclub.beer_club.repository.OrderItemRepository;
import pl.beerclub.beer_club.repository.OrderRepository;
import pl.beerclub.beer_club.repository.UserRepository;
import pl.beerclub.beer_club.service.LoyaltyService;
import pl.beerclub.beer_club.service.OrderService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final BeerRepository beerRepository;
    private final UserRepository userRepository;
    private final LoyaltyService loyaltyService;
    private final CouponRepository couponRepository;

    public OrderServiceImpl(OrderRepository orderRepository,
                            OrderItemRepository orderItemRepository,
                            BeerRepository beerRepository,
                            UserRepository userRepository,
                            LoyaltyService loyaltyService,
                            CouponRepository couponRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.beerRepository = beerRepository;
        this.userRepository = userRepository;
        this.loyaltyService = loyaltyService;
        this.couponRepository = couponRepository;
    }

    @Override
    public OrderResponseDto createOrder(CreateOrderRequest request) {
        if (request.items() == null || request.items().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item.");
        }

        List<OrderItem> items = new ArrayList<>();
        for (CreateOrderItemRequest itemReq : request.items()) {
            Beer beer = beerRepository.findById(itemReq.beerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Beer not found with ID: " + itemReq.beerId()));

            if (!beer.isAvailable()) {
                throw new IllegalStateException("Beer '" + beer.getName() + "' is currently out of stock.");
            }

            OrderItem orderItem = new OrderItem(beer, itemReq.quantity(), beer.getPrice());
            items.add(orderItem);
        }

        String userEmail = (request.userEmail() != null && !request.userEmail().isBlank())
                ? request.userEmail()
                : "guest@beerclub.pl";
        User user = userRepository.findByEmail(userEmail)
                .orElseGet(() -> {
                    User newUser = new User("guest", userEmail, "", "Klient");
                    newUser.setId(null);
                    return newUser;
                });

        Order order = new Order();
        order.setUser(user);
        // Placing an order in this simple version also confirms its purchase.
        // This lets the client earn loyalty points without an employee workflow.
        order.setStatus(OrderStatus.COMPLETED);
        order.setCreatedAt(LocalDateTime.now());

        Order savedOrder = orderRepository.save(order);

        for (OrderItem item : items) {
            item.setOrder(savedOrder);
        }
        List<OrderItem> savedItems = orderItemRepository.saveAll(items);

        savedOrder.setOrderItems(savedItems);
        savedOrder.calculateTotalPrice();

        if (request.couponCode() != null && !request.couponCode().isBlank() && couponRepository != null) {
            String code = request.couponCode().trim().toUpperCase();
            var couponOpt = couponRepository.findByCode(code);
            if (couponOpt.isPresent()) {
                Coupon coupon = couponOpt.get();
                if (!coupon.isExpired() && !coupon.isUsed()) {
                    double subtotal = savedOrder.getTotalPrice();
                    double discount = calculateDiscount(coupon, subtotal, savedItems);
                    savedOrder.setCouponCode(code);
                    savedOrder.setDiscountAmount(discount);
                    savedOrder.setTotalPrice(Math.max(0.0, subtotal - discount));
                    coupon.use();
                    couponRepository.save(coupon);
                }
            }
        }

        savedOrder = orderRepository.save(savedOrder);
        loyaltyService.awardPointsForOrder(savedOrder);

        return toOrderResponseDto(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponseDto getOrderById(String id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + id));
        return toOrderResponseDto(order);
    }

    @Override
    public OrderResponseDto updateOrderStatus(String id, OrderStatus newStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + id));

        if (newStatus == OrderStatus.COMPLETED && order.getStatus() != OrderStatus.COMPLETED) {
            order.setStatus(OrderStatus.COMPLETED);
            order = orderRepository.save(order);
            loyaltyService.awardPointsForOrder(order);
        } else {
            order.setStatus(newStatus);
            order = orderRepository.save(order);
        }

        return toOrderResponseDto(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponseDto> getAllOrders() {
        return orderRepository.findByOrderByCreatedAtDesc().stream()
                .map(this::toOrderResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponseDto> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status).stream()
                .map(this::toOrderResponseDto)
                .toList();
    }

    private double calculateDiscount(Coupon coupon, double subtotal, List<OrderItem> items) {
        if (coupon == null || subtotal <= 0.0) {
            return 0.0;
        }
        String type = coupon.getDiscountType() != null ? coupon.getDiscountType().toUpperCase() : "";
        double val = coupon.getDiscountValue();
        switch (type) {
            case "FIXED_AMOUNT":
                return Math.min(subtotal, Math.max(0.0, val));
            case "PERCENTAGE":
                double pct = Math.max(0.0, Math.min(100.0, val));
                return subtotal * (pct / 100.0);
            case "FREE_BEER":
                return items.stream()
                        .mapToDouble(OrderItem::getUnitPrice)
                        .min()
                        .orElse(val > 0 ? val : 0.0);
            case "TWO_FOR_ONE":
                int totalQty = items.stream().mapToInt(OrderItem::getQuantity).sum();
                if (totalQty >= 2) {
                    return items.stream()
                            .mapToDouble(OrderItem::getUnitPrice)
                            .min()
                            .orElse(0.0);
                }
                return 0.0;
            default:
                if (val > 0) {
                    return Math.min(subtotal, val);
                }
                return 0.0;
        }
    }

    private OrderResponseDto toOrderResponseDto(Order order) {
        List<OrderItemDto> itemDtos = (order.getOrderItems() != null)
                ? order.getOrderItems().stream().map(this::toOrderItemDto).toList()
                : List.of();

        String userName = order.getUser() != null ? order.getUser().getName() : null;
        String userEmail = order.getUser() != null ? order.getUser().getEmail() : null;

        return new OrderResponseDto(
                order.getId(),
                userName,
                userEmail,
                itemDtos,
                order.getTotalPrice(),
                order.getStatus(),
                order.getCreatedAt()
        );
    }

    private OrderItemDto toOrderItemDto(OrderItem item) {
        String beerId = item.getBeer() != null ? item.getBeer().getId() : null;
        String beerName = item.getBeer() != null ? item.getBeer().getName() : "Unknown";

        return new OrderItemDto(
                item.getId(),
                beerId,
                beerName,
                item.getQuantity(),
                item.getUnitPrice(),
                item.getSubtotal()
        );
    }
}
