package com.example.createweb.servlet;

import com.example.createweb.business.User;
import com.example.createweb.data.UserDB;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class SurveyServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("currentYear", LocalDate.now().getYear());

        String action = request.getParameter("action");
        if (action == null) {
            action = "join";
        }

        System.out.println("SurveyServlet action: " + action);
        getServletContext().log("SurveyServlet action: " + action);

        String url = "/index.jsp";
        if (action.equals("add")) {
            url = addUser(request);
        }

        getServletContext()
                .getRequestDispatcher(url)
                .forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    private String addUser(HttpServletRequest request) {
        String firstName = getTrimmedParameter(request, "firstName");
        String lastName = getTrimmedParameter(request, "lastName");
        String email = getTrimmedParameter(request, "email");
        String dateOfBirthValue = getTrimmedParameter(request, "dateOfBirth");

        request.setAttribute("dateOfBirth", dateOfBirthValue);

        LocalDate dateOfBirth = null;
        if (!dateOfBirthValue.isEmpty()) {
            try {
                dateOfBirth = LocalDate.parse(dateOfBirthValue);
            } catch (DateTimeParseException exception) {
                User user = new User(firstName, lastName, email, null);
                request.setAttribute("user", user);
                request.setAttribute("message", "Date of birth is not valid.");
                return "/index.jsp";
            }
        }

        User user = new User(firstName, lastName, email, dateOfBirth);
        request.setAttribute("user", user);

        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty()) {
            request.setAttribute("message",
                    "Please fill out Email, First Name, and Last Name.");
            return "/index.jsp";
        }

        try {
            if (UserDB.emailExists(user.getEmail())) {
                request.setAttribute("message",
                        "This email address already exists. Please enter another email address.");
                return "/index.jsp";
            }
            UserDB.insert(user);
        } catch (SQLException exception) {
            getServletContext().log("Database error in SurveyServlet", exception);
            request.setAttribute("message",
                    "Unable to save your information to the database. Please try again later.");
            return "/index.jsp";
        }

        return "/thanks.jsp";
    }

    private String getTrimmedParameter(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }
}
