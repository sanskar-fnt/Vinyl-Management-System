package controller;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import model.Purchase;
import model.Vinyl;

public class OrderController {

    public Queue<Vinyl> cartQueue = new LinkedList<>();
    public ArrayList<Purchase> purchases = new ArrayList<>();

    public void addToCart(Vinyl v) {
        cartQueue.add(v);
    }

    public Vinyl removeLast() {
        return cartQueue.poll();
    }

    public void clearCart() {
        cartQueue.clear();
    }

    /**
     * Place order for all items currently in cart. This will aggregate quantities
     * by vinyl id, reduce stock via VinylController and record purchases under username.
     */
    public void placeOrder(String username) {
        java.util.Map<String, Integer> qtyMap = new java.util.HashMap<>();
        java.util.Map<String, model.Vinyl> vinylMap = new java.util.HashMap<>();

        for (Vinyl v : cartQueue) {
            qtyMap.put(v.id, qtyMap.getOrDefault(v.id, 0) + 1);
            vinylMap.put(v.id, v);
        }

        controller.VinylController vc = controller.UserController.vinylController;

        for (java.util.Map.Entry<String, Integer> e : qtyMap.entrySet()) {
            String id = e.getKey();
            int qty = e.getValue();
            Vinyl v = vinylMap.get(id);
            double total = qty * v.price;
            // reduce stock
            vc.reduceStock(id, qty);
            // record purchase
            purchases.add(new Purchase(username, id, v.title, qty, total));
        }

        clearCart();
    }
}