package pl.beerclub.beer_club.model;

public class Coupon {
    private String name;
    private int pointsCost;
    private boolean used;
    public Coupon(String name, int pointsCost) {
        this.name = name;
        this.pointsCost = pointsCost;
        this.used = false;
    }

    public String getName() {
        return name;
    }

    public int getPointsCost() {
        return pointsCost;
    }

    public boolean isUsed() {
        return used;
    }

    public void use() {
        used = true;
    }
}
