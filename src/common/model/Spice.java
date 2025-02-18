package common.model;

public class Spice {
    private final String name;
    private final double price;
    private final int stock;

    public Spice(String name, double price, int stock) {
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

}