package com.example.createweb.servlet;

import com.example.createweb.business.Survey;
import com.example.createweb.business.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import java.util.GregorianCalendar;
import java.util.Calendar;

public class SurveyServlet extends HttpServlet {

    GregorianCalendar currentDate = new GregorianCalendar();

    int currentYear = currentDate.get(Calendar.YEAR);

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute(
                "currentYear",
                currentYear
        );

        String action = request.getParameter("action");
        if (action == null) {
            action = "join";
        }

        // Step 7: write the action to the Tomcat console.
        System.out.println("SurveyServlet action: " + action);

        // Step 9: write the same message to Tomcat's log file.
        getServletContext().log("SurveyServlet action: " + action);

        String url = "/index.jsp";
        if (action.equals("add")) {
            url = addSurvey(request);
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

    private String addSurvey(HttpServletRequest request) {
        String firstName = getTrimmedParameter(request, "firstName");
        String lastName = getTrimmedParameter(request, "lastName");
        String email = getTrimmedParameter(request, "email");
        String dateOfBirthValue = getTrimmedParameter(request, "dateOfBirth");
        String hearSource = getTrimmedParameter(request, "whereHear");

        request.setAttribute("firstName", firstName);
        request.setAttribute("lastName", lastName);
        request.setAttribute("email", email);
        request.setAttribute("dateOfBirth", dateOfBirthValue);

        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty()
                || dateOfBirthValue.isEmpty() || hearSource.isEmpty()) {
            request.setAttribute("message",
                    "First name, last name, email, date of birth, and survey source are required.");
            return "/index.jsp";
        }

        final LocalDate dateOfBirth;
        try {
            dateOfBirth = LocalDate.parse(dateOfBirthValue);
        } catch (DateTimeParseException exception) {
            request.setAttribute("message", "Date of birth is not valid.");
            return "/index.jsp";
        }

        User user = new User(firstName, lastName, email, dateOfBirth);
        boolean receiveAnnouncements = request.getParameter("yes1") != null;
        boolean receiveSpecialOffers = request.getParameter("yes2") != null;
        String contactMethod = getTrimmedParameter(request, "contact");

        Survey survey = new Survey(user, hearSource, receiveAnnouncements,
                receiveSpecialOffers, contactMethod);
        request.setAttribute("survey", survey);
        return "/thanks.jsp";
    }

    private String getTrimmedParameter(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }


}
