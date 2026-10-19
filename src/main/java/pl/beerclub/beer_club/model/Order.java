package pl.beerclub.beer_club.model;

public class Order {
    private Long id;
    private User user;
    private Beer beer;
    private int quantity;
    private String status;
    public Order(Long id, User user, Beer beer, int quantity) {
        this.id = id;
        this.user = user;
        this.beer = beer;
        this.quantity = quantity;
        this.status = "PLACED";
    }

    public double getTotalPrice() {
        return beer.getPrice() * quantity;
    }

    public void completeOrder() {
        status = "COMPLETED";

        int points = (int) (getTotalPrice() / 10);
        user.addPoints(points);
    }

    public String getStatus() {
        return status;
    }

    public double getTotalPriceValue() {
        return getTotalPrice();
    }
}
