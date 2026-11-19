<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Survey</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css">
</head>
<body>
<%@ include file="/includes/header.html" %>
<header>
    <img src="${pageContext.request.contextPath}/image/Murach_image.jpg"
         width="100" alt="Murach">
    <h1>Survey</h1>
    <p>If you have a moment, we'd appreciate it if you would fill out this survey.</p>
</header>

<main>
    <h2>Your information:</h2>
    <p class="error">${message}</p>

    <form action="${pageContext.request.contextPath}/surveyList" method="post">
        <input type="hidden" name="action" value="add">

        <label>First Name</label>
        <input type="text" name="firstName" value="${firstName}"><br>

        <label>Last Name</label>
        <input type="text" name="lastName" value="${lastName}"><br>

        <label>Email</label>
        <input type="email" name="email" value="${email}"><br>

        <label>Date of Birth</label>
        <input id="date" type="date" name="dateOfBirth" value="${dateOfBirth}"><br>

        <h2>How did you hear about us?</h2>

        <div class="radio-group">
            <input type="radio" name="whereHear" value="Search Engine"> Search Engine
            <input type="radio" name="whereHear" value="Word of mouth"> Word of mouth
            <input type="radio" name="whereHear" value="Social Media"> Social Media
            <input type="radio" name="whereHear" value="Other"> Other
        </div>
        <br>

        <h2>Would you like to receive announcements<br>about new CDs and special offers?</h2>

        <p>
            <input type="checkbox" name="yes1"> YES, I'd like that.<br><br>
            <input type="checkbox" name="yes2"> YES, please send me email announcements.<br><br>
        </p>

        <div class="contact-row">
            <label for="contact">Please contact me by:</label>
            <select id="contact" name="contact">
                <option value="Email or postal mail">Email or postal mail</option>
                <option value="Email only">Email only</option>
                <option value="Postal mail only" selected>Postal mail only</option>
            </select>
        </div>
        <br>

        <input type="submit" value="Join Now"><br>
    </form>
</main>


<%@ include file="/includes/footer.jsp" %>
</body>
</html>
