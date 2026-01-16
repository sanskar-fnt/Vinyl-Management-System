package model;

public class User {
    public String username;
    public String password;
    public String role; // "admin" or "user"

    public User(String u, String p, String r) {
        username = u;
        password = p;
        role = r;
    }
}