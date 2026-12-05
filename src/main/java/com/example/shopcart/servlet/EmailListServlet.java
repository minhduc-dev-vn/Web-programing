package com.example.shopcart.servlet;

import com.example.shopcart.business.User;
import com.example.shopcart.data.UserIO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.Year;
import java.util.ArrayList;
import java.util.Date;

public class EmailListServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Ex 8-1: Lưu currentDate (Date) ở phạm vi request + year cho footer.jsp
        request.setAttribute("currentDate", new Date());
        request.setAttribute("year", Year.now().getValue());

        String action = request.getParameter("action");
        if (action == null) {
            action = "join";
        }

        String url = "/email.jsp";

        if (action.equals("add")) {
            String firstName = request.getParameter("firstName");
            String lastName = request.getParameter("lastName");
            String email = request.getParameter("email");

            User user = new User(
                    firstName == null ? "" : firstName.trim(),
                    lastName == null ? "" : lastName.trim(),
                    email == null ? "" : email.trim()
            );

            // Kiểm tra dữ liệu rỗng
            if (user.getFirstName().isEmpty() || user.getLastName().isEmpty() || user.getEmail().isEmpty()) {
                request.setAttribute("message", "Please fill out all three text boxes.");
                request.setAttribute("user", user);
                url = "/email.jsp";
            } else {
                // Ghi user mới xuống WEB-INF/EmailList.txt
                String path = getServletContext().getRealPath("/WEB-INF/EmailList.txt");
                UserIO.add(user, path);

                // Ex 8-1: Đọc toàn bộ danh sách ArrayList<User> từ file và lưu ở phạm vi session
                ArrayList<User> users = UserIO.getUsers(path);
                HttpSession session = request.getSession();
                session.setAttribute("users", users);

                request.setAttribute("user", user);
                url = "/thanks-email.jsp";
            }
        }

        getServletContext().getRequestDispatcher(url).forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }
}