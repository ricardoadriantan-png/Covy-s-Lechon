package com.example.coyvsplashscreen;

import java.util.ArrayList;
import java.util.List;

public class CartManager {
    private static final List<CartItem> cartItems = new ArrayList<>();

    public static List<CartItem> getItems() {
        return cartItems;
    }

    public static void addItem(String name, int price, int quantity) {
        for (CartItem item : cartItems) {
            if (item.getName().equals(name)) {
                item.setQuantity(item.getQuantity() + quantity);
                return;
            }
        }
        cartItems.add(new CartItem(name, price, quantity));
    }

    public static void removeItem(int index) {
        if (index >= 0 && index < cartItems.size()) {
            cartItems.remove(index);
        }
    }

    public static void clear() {
        cartItems.clear();
    }

    public static int getTotalPrice() {
        int total = 0;
        for (CartItem item : cartItems) {
            total += item.getPrice() * item.getQuantity();
        }
        return total;
    }
}
