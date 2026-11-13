package pl.beerclub.beer_club.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "coupon_templates")
public class CouponTemplate {
    @Id
    private String id;
    private String name;
    private String description;
    private int pointsCost;
    private String discountType;
    private double discountValue;
    private boolean active = true;

    public CouponTemplate() {
    }

    public CouponTemplate(String name, String description, int pointsCost, String discountType, double discountValue) {
        this.name = name;
        this.description = description;
        this.pointsCost = pointsCost;
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.active = true;
    }

    public CouponTemplate(String id, String name, String description, int pointsCost, String discountType, double discountValue, boolean active) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.pointsCost = pointsCost;
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.active = active;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
