package pl.beerclub.beer_club.model;

public class Order {
    private Long id;
    private User user;
    private Beer beer;
    private int quantity;
    private OrderStatus status;

    public Order(Long id, User user, Beer beer, int quantity) {
        this.id = id;
        this.user = user;
        this.beer = beer;
        this.quantity = quantity;
        this.status = OrderStatus.PLACED;
    }

    public double getTotalPrice() {
        return beer.getPrice() * quantity;
    }

    public void completeOrder() {
        this.status = OrderStatus.COMPLETED;
        int points = (int) (getTotalPrice() / 10);
        user.addPoints(points);
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public double getTotalPriceValue() {
        return getTotalPrice();
    }
}
