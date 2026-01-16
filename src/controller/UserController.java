package controller;

import java.util.ArrayList;
import model.User;

// ensure view binder is available at runtime; no direct changes to generated views

public class UserController {

    // Shared across the application so multiple views/controllers operate on same data
    public static ArrayList<User> users = new ArrayList<>();
    public static User currentUser = null;

    // Global controllers for the application (simple shared context)
    public static VinylController vinylController = new VinylController();
    public static OrderController orderController = new OrderController();

    public UserController() {
        // only add default admin once
        if (users.isEmpty()) {
            users.add(new User("admin", "admin123", "admin"));
        }

        // start the UI binder once (idempotent)
        try {
            ViewBinder.startBinder();
        } catch (Throwable t) {
            // don't crash GUI if binder fails; log to stderr
            System.err.println("ViewBinder start failed: " + t);
        }
    }

    public boolean register(String u, String p) {
        for (User x : users) {
            if (x.username.equals(u)) return false;
        }
        users.add(new User(u, p, "user"));
        return true;
    }

    public User login(String u, String p) {
        for (User x : users) {
            if (x.username.equals(u) && x.password.equals(p)) {
                currentUser = x;
                return x;
            }
        }
        return null;
    }
}