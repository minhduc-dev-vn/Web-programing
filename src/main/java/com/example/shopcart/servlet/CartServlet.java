package com.example.shopcart.servlet;

import com.example.shopcart.business.Cart;
import com.example.shopcart.business.LineItem;
import com.example.shopcart.business.Product;
import com.example.shopcart.data.ProductIO;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class CartServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        ServletContext sc = getServletContext();

        String action = request.getParameter("action");
        if (action == null) {
            action = "cart";
        }

        String url = "/your_cart.jsp";

        if (action.equals("shop")) {
            url = "/loadProducts";
        } else if (action.equals("checkout")) {
            url = "/check_out.jsp";
        } else {
            HttpSession session = request.getSession();
            Cart cart = (Cart) session.getAttribute("cart");
            if (cart == null) {
                cart = new Cart();
            }

            String productCode = request.getParameter("productCode");
            String path = sc.getRealPath("/WEB-INF/products.txt");

            if (action.equals("add") && productCode != null) {
                // Bấm "Add To Cart" -> cộng dồn số lượng
                Product product = ProductIO.getProduct(productCode, path);
                if (product != null) {
                    cart.addItem(new LineItem(product, 1));
                }
            } else if (action.equals("cart") && productCode != null) {
                // Xử lý cả Update (POST) và Remove qua URL Rewriting (GET, quantity=0)
                String quantityString = request.getParameter("quantity");
                int quantity;
                try {
                    quantity = Integer.parseInt(quantityString);
                    if (quantity < 0) {
                        quantity = 1;
                    }
                } catch (NumberFormatException e) {
                    quantity = 1;
                }

                if (quantity == 0) {
                    cart.updateItem(productCode, 0); // Xóa sản phẩm
                } else {
                    boolean exists = cart.getItems().stream()
                            .anyMatch(item -> item.getProduct().getId().equals(productCode));
                    if (exists) {
                        cart.updateItem(productCode, quantity);
                    } else {
                        Product product = ProductIO.getProduct(productCode, path);
                        if (product != null) {
                            cart.addItem(new LineItem(product, quantity));
                        }
                    }
                }
            }

            session.setAttribute("cart", cart);
            url = "/your_cart.jsp";
        }

        // Dùng forward thay cho sendRedirect để tránh redirect loop khi doGet gọi doPost
        sc.getRequestDispatcher(url).forward(request, response);
    }

    // Ex 7-3: Bắt buộc gọi sang doPost để xử lý link Remove (request GET)
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }
}