package model;

public class Vinyl {
    public String id;
    public String title;
    public String artist;
    public String genre;
    public int year;
    public double price;
    public int stock;

    public Vinyl(String id, String title, String artist, String genre,
                 int year, double price, int stock) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.genre = genre;
        this.year = year;
        this.price = price;
        this.stock = stock;
    }
}