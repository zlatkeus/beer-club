package pl.beerclub.beer_club.service;

import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;
import pl.beerclub.beer_club.model.Beer;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@SessionScope
public class CartService implements Serializable {

    public static class CartItem implements Serializable {
        private String beerId;
        private String beerName;
        private double unitPrice;
        private int quantity;

        public CartItem(String beerId, String beerName, double unitPrice, int quantity) {
            this.beerId = beerId;
            this.beerName = beerName;
            this.unitPrice = unitPrice;
            this.quantity = quantity;
        }

        public String getBeerId() {
            return beerId;
        }

        public String getBeerName() {
            return beerName;
        }

        public double getUnitPrice() {
            return unitPrice;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public double getSubtotal() {
            return unitPrice * quantity;
        }
    }

    private final List<CartItem> items = new ArrayList<>();

    public void addItem(Beer beer, int quantity) {
        if (beer == null || quantity <= 0) return;

        for (CartItem item : items) {
            if (item.getBeerId().equals(beer.getId())) {
                item.setQuantity(item.getQuantity() + quantity);
                return;
            }
        }
        items.add(new CartItem(beer.getId(), beer.getName(), beer.getPrice(), quantity));
    }

    public void updateQuantity(String beerId, int quantity) {
        if (quantity <= 0) {
            removeItem(beerId);
            return;
        }
        for (CartItem item : items) {
            if (item.getBeerId().equals(beerId)) {
                item.setQuantity(quantity);
                return;
            }
        }
    }

    public void removeItem(String beerId) {
        items.removeIf(item -> item.getBeerId().equals(beerId));
    }

    public void clear() {
        items.clear();
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public double getTotalPrice() {
        return items.stream().mapToDouble(CartItem::getSubtotal).sum();
    }

    public int getTotalItemCount() {
        return items.stream().mapToInt(CartItem::getQuantity).sum();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}
