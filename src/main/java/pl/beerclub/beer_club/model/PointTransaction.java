package pl.beerclub.beer_club.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "point_transactions")
public class PointTransaction {
    @Id
    private String id;
    private String userId;
    private String userEmail;
    private String orderId;
    private int points;
    private PointTransactionType type;
    private String description;
    private LocalDateTime createdAt;

    public PointTransaction() {
        this.createdAt = LocalDateTime.now();
    }

    public PointTransaction(String userId, String userEmail, String orderId, int points, PointTransactionType type, String description) {
        this.userId = userId;
        this.userEmail = userEmail;
        this.orderId = orderId;
        this.points = points;
        this.type = type;
        this.description = description;
        this.createdAt = LocalDateTime.now();
    }

    public PointTransaction(String id, String userId, String userEmail, String orderId, int points, PointTransactionType type, String description, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.userEmail = userEmail;
        this.orderId = orderId;
        this.points = points;
        this.type = type;
        this.description = description;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public PointTransactionType getType() {
        return type;
    }

    public void setType(PointTransactionType type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
