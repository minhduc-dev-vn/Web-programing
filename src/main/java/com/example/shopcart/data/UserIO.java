package com.example.shopcart.data;

import com.example.shopcart.business.User;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;

public class UserIO {

    // Mỗi dòng trong EmailList.txt có dạng: email|firstName|lastName
    public static void add(User user, String filepath) throws IOException {
        Path path = Path.of(filepath);
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        // CREATE + APPEND: tự tạo file nếu chưa có, và ghi nối thêm vào cuối file
        try (BufferedWriter out = Files.newBufferedWriter(
                path, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            out.write(user.getEmail() + "|" + user.getFirstName() + "|" + user.getLastName());
            out.newLine();
        }
    }

    public static User getUser(String email, String filepath) throws IOException {
        if (email == null || email.isBlank()) {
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
                User user = parse(line);
                if (user != null && user.getEmail().equalsIgnoreCase(email.trim())) {
                    return user;
                }
            }
        }
        return null;
    }

    public static ArrayList<User> getUsers(String filepath) throws IOException {
        ArrayList<User> users = new ArrayList<>();
        Path path = Path.of(filepath);
        if (!Files.exists(path)) {
            return users;
        }
        try (BufferedReader in = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                User user = parse(line);
                if (user != null) {
                    users.add(user);
                }
            }
        }
        return users;
    }

    private static User parse(String line) {
        // Tham số -1 giúp giữ lại chuỗi rỗng nếu trường cuối cùng bị trống
        String[] parts = line.split("\\|", -1);
        if (parts.length < 3) {
            return null;
        }
        return new User(parts[1].trim(), parts[2].trim(), parts[0].trim());
    }
}