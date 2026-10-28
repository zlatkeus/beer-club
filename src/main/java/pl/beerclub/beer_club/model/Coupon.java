package pl.beerclub.beer_club.model;

public class Coupon {
    private String name;
    private int pointsCost;
    private CouponStatus status;

    public Coupon(String name, int pointsCost) {
        this.name = name;
        this.pointsCost = pointsCost;
        this.status = CouponStatus.ACTIVE;
    }

    public String getName() {
        return name;
    }

    public int getPointsCost() {
        return pointsCost;
    }

    public CouponStatus getStatus() {
        return status;
    }

    public void setStatus(CouponStatus status) {
        this.status = status;
    }

    public boolean isUsed() {
        return status == CouponStatus.USED;
    }

    public void use() {
        this.status = CouponStatus.USED;
    }
}
