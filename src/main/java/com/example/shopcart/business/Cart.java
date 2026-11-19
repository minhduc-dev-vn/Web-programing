package com.example.shopcart.business;
import java.util.ArrayList;

public class Cart {
    private ArrayList<LineItem> items;

    public Cart() {
        this.items = new ArrayList<>();
    }

    public Cart(ArrayList<LineItem> items) {
        this.items = items;
    }

    public void addItems(LineItem item) {
        String id = item.getProduct().getId();
        int quantity = item.getQuantity();
        for(LineItem cartItem : items) {
            if(cartItem.getProduct().getId().equals(id)) {
                cartItem.setQuantity(cartItem.getQuantity() + quantity);
                return;
            }
        }
        items.add(item);
    }

    public void removeItem(LineItem item) {
        String id = item.getProduct().getId();
        items.removeIf(cartItem -> cartItem.getProduct().getId().equals(id));
    }

    public void updateItem(String id, int quantity) {
        if (quantity <= 0) {
            items.removeIf(
                    item -> item.getProduct().getId().equals(id)
            );
            return;
        }

        for (LineItem item : items) {
            if (item.getProduct().getId().equals(id)) {
                item.setQuantity(quantity);
                return;
            }
        }
    }

    public void setItems(ArrayList<LineItem> items) {
        this.items = items;
    }

    public ArrayList<LineItem> getItems() {
        return items;
    }
}
