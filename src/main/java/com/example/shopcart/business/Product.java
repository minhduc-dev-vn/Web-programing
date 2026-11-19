package com.example.shopcart.business;

public class Product {
    private String id;
    private String desc;
    private double price;

    public Product() {

    }

    public Product(String id, String desc, double price) {
        this.id = id;
        this.desc = desc;
        this.price = price;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getPrice() {
        return price;
    }
}
