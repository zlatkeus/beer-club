package pl.beerclub.beer_club.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "coupons")
public class Coupon {
    @Id
    private String id;

    @Indexed(unique = true)
    private String code;

    private String templateId;
    private String name;
    private String description;
    private int pointsCost;
    private String discountType;
    private double discountValue;
    private String userEmail;
    private CouponStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime usedAt;
    private LocalDateTime expiresAt;

    public Coupon() {
        this.status = CouponStatus.ACTIVE;
        this.createdAt = LocalDateTime.now();
        this.expiresAt = LocalDateTime.now().plusDays(30);
    }

    public Coupon(String name, int pointsCost) {
        this();
        this.name = name;
        this.pointsCost = pointsCost;
    }

    public Coupon(String code, String templateId, String name, String description, int pointsCost,
                  String discountType, double discountValue, String userEmail) {
        this.code = code;
        this.templateId = templateId;
        this.name = name;
        this.description = description;
        this.pointsCost = pointsCost;
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.userEmail = userEmail;
        this.status = CouponStatus.ACTIVE;
        this.createdAt = LocalDateTime.now();
        this.expiresAt = LocalDateTime.now().plusDays(30);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTemplateId() {
        return templateId;
    }

    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getPointsCost() {
        return pointsCost;
    }

    public void setPointsCost(int pointsCost) {
        this.pointsCost = pointsCost;
    }

    public String getDiscountType() {
        return discountType;
    }

    public void setDiscountType(String discountType) {
        this.discountType = discountType;
    }

    public double getDiscountValue() {
        return discountValue;
    }

    public void setDiscountValue(double discountValue) {
        this.discountValue = discountValue;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public CouponStatus getStatus() {
        return status;
    }

    public void setStatus(CouponStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUsedAt() {
        return usedAt;
    }

    public void setUsedAt(LocalDateTime usedAt) {
        this.usedAt = usedAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean isUsed() {
        return status == CouponStatus.USED;
    }

    public boolean isExpired() {
        if (status == CouponStatus.EXPIRED) {
            return true;
        }
        if (expiresAt != null && LocalDateTime.now().isAfter(expiresAt)) {
            this.status = CouponStatus.EXPIRED;
            return true;
        }
        return false;
    }

    public void use() {
        this.status = CouponStatus.USED;
        this.usedAt = LocalDateTime.now();
    }
}
