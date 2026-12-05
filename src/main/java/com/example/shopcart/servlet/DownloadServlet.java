package com.example.shopcart.servlet;

import com.example.shopcart.business.Product;
import com.example.shopcart.business.User;
import com.example.shopcart.data.ProductIO;
import com.example.shopcart.data.UserIO;
import com.example.shopcart.util.CookieUtil;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class DownloadServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null) {
            action = "viewAlbums";
        }

        String url = "/loadProducts";
        switch (action) {
            case "viewAlbums" -> url = "/loadProducts";
            case "checkUser" -> url = checkUser(request);
            case "viewCookies" -> url = "/view_cookies.jsp";
            case "deleteCookies" -> url = deleteCookies(request, response);
            default -> url = "/loadProducts";
        }

        getServletContext().getRequestDispatcher(url).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        String url = "/loadProducts";

        if ("registerUser".equals(action)) {
            url = registerUser(request, response);
        }

        getServletContext().getRequestDispatcher(url).forward(request, response);
    }

    private String checkUser(HttpServletRequest request) throws IOException {
        ServletContext sc = getServletContext();
        HttpSession session = request.getSession();

        // Ex 7-2: Đọc cả đối tượng Product từ ProductIO và lưu vào session
        String productCode = request.getParameter("productCode");
        String productsPath = sc.getRealPath("/WEB-INF/products.txt");
        Product product = ProductIO.getProduct(productCode, productsPath);
        session.setAttribute("product", product);

        // Kiểm tra user đã có trong session hay cookie userEmail chưa
        User user = (User) session.getAttribute("user");
        if (user == null) {
            Cookie[] cookies = request.getCookies();
            String emailAddress = CookieUtil.getCookieValue(cookies, "userEmail");

            if (emailAddress == null || emailAddress.isEmpty()) {
                return "/register.jsp";
            }

            // Khôi phục thông tin User từ file EmailList.txt dựa trên cookie userEmail
            String emailListPath = sc.getRealPath("/WEB-INF/EmailList.txt");
            user = UserIO.getUser(emailAddress, emailListPath);
            if (user == null) {
                user = new User("", "", emailAddress);
            }
            session.setAttribute("user", user);
        }

        return "/download.jsp";
    }

    private String registerUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String email = request.getParameter("email");
        String firstName = request.getParameter("firstName");
        String lastName = request.getParameter("lastName");

        User user = new User(
                firstName == null ? "" : firstName.trim(),
                lastName == null ? "" : lastName.trim(),
                email == null ? "" : email.trim()
        );

        if (user.getEmail().isEmpty() || user.getFirstName().isEmpty() || user.getLastName().isEmpty()) {
            request.setAttribute("message", "Please fill out all three fields.");
            request.setAttribute("user", user);
            return "/register.jsp";
        }

        // Lưu User vào file EmailList.txt và vào session
        ServletContext sc = getServletContext();
        String emailListPath = sc.getRealPath("/WEB-INF/EmailList.txt");
        UserIO.add(user, emailListPath);

        HttpSession session = request.getSession();
        session.setAttribute("user", user);

        // Ex 7-1: Tạo và lưu cookie userEmail thời gian sống 3 năm
        Cookie emailCookie = new Cookie("userEmail", user.getEmail());
        emailCookie.setMaxAge(60 * 60 * 24 * 365 * 3); // 3 năm (tính bằng giây)
        emailCookie.setPath("/");
        response.addCookie(emailCookie);

        // Ex 7-2: Lấy đối tượng Product từ session để chuyển sang trang download
        Product product = (Product) session.getAttribute("product");
        if (product == null) {
            return "/loadProducts";
        }
        return "/download.jsp";
    }

    private String deleteCookies(HttpServletRequest request, HttpServletResponse response) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                // Xóa các persistent cookie (giữ JSESSIONID của Tomcat)
                if (!"JSESSIONID".equals(cookie.getName())) {
                    cookie.setMaxAge(0);
                    cookie.setPath("/");
                    response.addCookie(cookie);
                }
            }
        }
        // Xóa user khỏi session để lần tới bấm Download phải đăng ký lại
        request.getSession().removeAttribute("user");
        return "/delete_cookies.jsp";
    }
}