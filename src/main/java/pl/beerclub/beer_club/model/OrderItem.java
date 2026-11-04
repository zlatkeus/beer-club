package pl.beerclub.beer_club.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "order_items")
public class OrderItem {
    @Id
    private String id;

    @DBRef(lazy = true)
    @JsonIgnore
    private Order order;

    @DBRef
    private Beer beer;

    private int quantity;
    private double unitPrice;

    public OrderItem() {
    }

    public OrderItem(String id, Order order, Beer beer, int quantity, double unitPrice) {
        this.id = id;
        this.order = order;
        this.beer = beer;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public OrderItem(Beer beer, int quantity, double unitPrice) {
        this.beer = beer;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Beer getBeer() {
        return beer;
    }

    public void setBeer(Beer beer) {
        this.beer = beer;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public double getSubtotal() {
        return unitPrice * quantity;
    }
}
