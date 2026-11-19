<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Your Cart</title>
    <link rel="stylesheet" href="styles/main.css">
</head>
<body>

    <h1 class="check-out">Thank you for shopping</h1>

    <br><br><br>
    <form action="${pageContext.request.contextPath}/index.html" method="get">
        <button type="submit" class="button-check-out">Continue Shopping</button>
    </form>

    <br>
    <form action="${pageContext.request.contextPath}/your_cart.jsp" method="get">
        <button type="submit" class="button-check-out">Return to Your Cart</button>
    </form>
</body>
</html>
