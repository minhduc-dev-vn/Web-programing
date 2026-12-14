<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Murach's Java Servlets and JSP</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css" type="text/css"/>
</head>
<body>
    <h1>Join our email list</h1>
    <p>To join our email list, enter your name and email address below.</p>
    <p class="error"><i>${message}</i></p>

    <form action="${pageContext.request.contextPath}/surveyList" method="post">
        <input type="hidden" name="action" value="add">

        <label class="pad_top">Email:</label>
        <input type="email" name="email" value="${user.email}" required><br>

        <label class="pad_top">First Name:</label>
        <input type="text" name="firstName" value="${user.firstName}" required><br>

        <label class="pad_top">Last Name:</label>
        <input type="text" name="lastName" value="${user.lastName}" required><br>

        <label class="pad_top">Date of Birth:</label>
        <input id="date" type="date" name="dateOfBirth" value="${dateOfBirth}"><br>

        <label>&nbsp;</label>
        <input type="submit" value="Join Now" class="margin_left">
    </form>

    <%@ include file="/includes/footer.jsp" %>
</body>
</html>
