package pl.beerclub.beer_club.model;

import java.util.ArrayList;
import java.util.List;

public class User {
    private Long id;
    private String name;
    private String email;
    private int points;
    private List<Coupon> coupons = new ArrayList<>();

    public User(Long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.points = 0;
    }
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public int getPoints() {
        return points;
    }

    public void addPoints(int points) {
        this.points += points;
    }

    public boolean buyCoupon(Coupon coupon) {
        if (points >= coupon.getPointsCost() && !coupon.isUsed()) {
            points -= coupon.getPointsCost();
            coupons.add(coupon);
            return true;
        }

        return false;
    }
    public List<Coupon> getCoupons() {
        return coupons;
    }
}
