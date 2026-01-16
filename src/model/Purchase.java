package model;

import java.time.LocalDateTime;

public class Purchase {
    public String username;
    public String vinylId;
    public String title;
    public int quantity;
    public double totalPrice;
    public LocalDateTime time;

    public Purchase(String username, String vinylId, String title, int quantity, double totalPrice) {
        this.username = username;
        this.vinylId = vinylId;
        this.title = title;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.time = LocalDateTime.now();
    }
}
