package pl.beerclub.beer_club.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "orders")
public class Order {
    @Id
    private String id;

    private User user;

    @DBRef
    private List<OrderItem> orderItems = new ArrayList<>();

    private double totalPrice;
    private double discountAmount = 0.0;
    private String couponCode;
    private OrderStatus status;
    private LocalDateTime createdAt;

    public Order() {
        this.status = OrderStatus.SUBMITTED;
        this.createdAt = LocalDateTime.now();
        this.orderItems = new ArrayList<>();
    }

    public Order(String id, User user, List<OrderItem> orderItems, double totalPrice, OrderStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.user = user;
        this.orderItems = orderItems != null ? orderItems : new ArrayList<>();
        this.totalPrice = totalPrice;
        this.status = status != null ? status : OrderStatus.SUBMITTED;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }

    public Order(User user, List<OrderItem> orderItems) {
        this();
        this.user = user;
        this.orderItems = orderItems != null ? orderItems : new ArrayList<>();
        calculateTotalPrice();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems = orderItems != null ? orderItems : new ArrayList<>();
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(double discountAmount) {
        this.discountAmount = discountAmount;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void calculateTotalPrice() {
        if (orderItems == null || orderItems.isEmpty()) {
            this.totalPrice = 0.0;
        } else {
            this.totalPrice = orderItems.stream()
                    .mapToDouble(item -> item.getUnitPrice() * item.getQuantity())
                    .sum();
        }
    }

    public void completeOrder() {
        this.status = OrderStatus.COMPLETED;
        if (this.user != null) {
            int points = (int) (this.totalPrice / 10);
            this.user.addPoints(points);
        }
    }
}
