package com.example.shopcart.data;

import com.example.shopcart.business.Product;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class ProductIO {

    // Mỗi dòng trong products.txt có dạng: code|description|price
    public static ArrayList<Product> getProducts(String filepath) throws IOException {
        ArrayList<Product> products = new ArrayList<>();
        Path path = Path.of(filepath);
        if (!Files.exists(path)) {
            return products;
        }
        try (BufferedReader in = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                products.add(parse(line));
            }
        }
        return products;
    }

    public static Product getProduct(String productCode, String filepath) throws IOException {
        if (productCode == null) {
            return null;
        }
        Path path = Path.of(filepath);
        if (!Files.exists(path)) {
            return null;
        }
        try (BufferedReader in = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                Product product = parse(line);
                if (product.getId().equals(productCode)) {
                    return product;
                }
            }
        }
        return null;
    }

    private static Product parse(String line) {
        // Phải escape "|" thành "\\|" vì "|" là ký tự đặc biệt trong Regex
        String[] parts = line.split("\\|");
        Product product = new Product();
        product.setId(parts[0].trim());
        product.setDesc(parts[1].trim());
        product.setPrice(Double.parseDouble(parts[2].trim()));
        return product;
    }
}