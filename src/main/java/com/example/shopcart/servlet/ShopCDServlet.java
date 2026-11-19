package com.example.shopcart.servlet;
import com.example.shopcart.business.Cart;
import com.example.shopcart.business.LineItem;
import com.example.shopcart.business.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class ShopCDServlet extends HttpServlet{
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {


        String action = request.getParameter("action");
        if (action == null) {
            action = "cart";
        }

        HttpSession session = request.getSession();

        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null) {
            cart = new Cart();
        }

        if (action.equals("add")) {
            Product product = new Product();

            String productId = request.getParameter("productId");
            product.setId(productId);
            if (productId.equals("1")) {
                product.setId(productId);
                product.setPrice(14.95);
                product.setDesc("86 (the band) - True Life Songs and Pictures");
            }
            else if (productId.equals("2")) {
                product.setPrice(12.95);
                product.setDesc("Paddlefoot - The first CD");
            }
            else if (productId.equals("3")) {
                product.setPrice(14.95);
                product.setDesc("Paddlefoot - The second CD");
            }
            else if (productId.equals("4")) {
                product.setPrice(14.95);
                product.setDesc("Joe Rut - Genuine Wood Grained Finish");
            }

            LineItem item = new LineItem();
            item.setProduct(product);
            item.setQuantity(1);

            cart.addItems(item);

        }

        if (action.equals("update")) {
            String id = request.getParameter("id");
            String quantity = request.getParameter("quantity");

            cart.updateItem(id, Integer.valueOf(quantity));
        }

        if (action.equals("remove")) {
            String id = request.getParameter("id");
            for (LineItem item : cart.getItems()) {
                if (item.getProduct().getId().equals(id)) {
                    cart.removeItem(item);
                    break;
                }
            }
        }

        session.setAttribute("cart", cart);

        response.sendRedirect(request.getContextPath() + "/cart");
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/your_cart.jsp")
                .forward(request, response);
    }
}
