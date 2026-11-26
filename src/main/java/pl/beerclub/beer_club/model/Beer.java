package pl.beerclub.beer_club.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "beers")
public class Beer {
    @Id
    private String id;
    private String name;
    private String description;
    private double price;
    private String type;
    private String imageUrl;
    private double alcohol;
    private int volumeMl;
    private boolean available;

    public Beer() {
    }

    public Beer(String name, String description, double price, String type, double alcohol, int volumeMl, boolean available) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.type = type;
        this.alcohol = alcohol;
        this.volumeMl = volumeMl;
        this.available = available;
    }

    public Beer(String name, String description, double price, String type, double alcohol, int volumeMl,
                boolean available, String imageUrl) {
        this(name, description, price, type, alcohol, volumeMl, available);
        this.imageUrl = imageUrl;
    }

    public Beer(String id, String name, String description, double price, String type, double alcohol, int volumeMl, boolean available) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.type = type;
        this.alcohol = alcohol;
        this.volumeMl = volumeMl;
        this.available = available;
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

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public double getAlcohol() {
        return alcohol;
    }

    public void setAlcohol(double alcohol) {
        this.alcohol = alcohol;
    }

    public int getVolumeMl() {
        return volumeMl;
    }

    public void setVolumeMl(int volumeMl) {
        this.volumeMl = volumeMl;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
