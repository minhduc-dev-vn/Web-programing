package com.example.shopcart.business;

import java.io.Serializable;
import java.util.ArrayList;

public class Cart implements Serializable {
    private ArrayList<LineItem> items;

    public Cart() {
        this.items = new ArrayList<>();
    }

    public Cart(ArrayList<LineItem> items) {
        this.items = items;
    }

    public ArrayList<LineItem> getItems() {
        return items;
    }

    public void setItems(ArrayList<LineItem> items) {
        this.items = items;
    }

    // EL gọi bằng ${cart.count}
    public int getCount() {
        return items.size();
    }

    // Dùng khi bấm "Add To Cart": nếu đã có sản phẩm thì cộng dồn số lượng
    public void addItem(LineItem item) {
        String code = item.getProduct().getId();
        int quantity = item.getQuantity();
        for (LineItem cartItem : items) {
            if (cartItem.getProduct().getId().equals(code)) {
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

    // Dùng khi bấm "Update" hoặc xóa bằng quantity = 0
    public void updateItem(String id, int quantity) {
        if (quantity <= 0) {
            items.removeIf(item -> item.getProduct().getId().equals(id));
            return;
        }
        for (LineItem item : items) {
            if (item.getProduct().getId().equals(id)) {
                item.setQuantity(quantity);
                return;
            }
        }
    }
}