<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Download Registration</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css">
</head>
<body>
<h1>Download registration</h1>
<p>To register for our downloads, enter your name and email address below. Then, click on the Register button.</p>

<c:if test="${not empty message}">
    <p><i><c:out value="${message}"/></i></p>
</c:if>

<form action="<c:url value='/download'/>" method="post">
    <input type="hidden" name="action" value="registerUser">
    <label>Email:</label><br>
    <input type="email" name="email" value="<c:out value='${user.email}'/>" required><br><br>

    <label>First Name:</label><br>
    <input type="text" name="firstName" value="<c:out value='${user.firstName}'/>" required><br><br>

    <label>Last Name:</label><br>
    <input type="text" name="lastName" value="<c:out value='${user.lastName}'/>" required><br><br>

    <input type="submit" value="Register">
</form>

<p><a href="<c:url value='/loadProducts'/>">&laquo; Back to List of Albums</a></p>
</body>
</html>