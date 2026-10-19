package pl.beerclub.beer_club.model;

public class Beer {
    private Long id;
    private String name;
    private double price;
    private String type;

    public Beer(Long id, String name, double price, String type) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.type = type;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public String getType() {
        return type;
    }
}
