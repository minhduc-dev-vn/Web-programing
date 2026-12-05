<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Check Out</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css">
</head>
<body>

    <h1 class="check-out">Thank you for shopping</h1>

    <br><br><br>
    <form action="<c:url value='/loadProducts'/>" method="get">
        <button type="submit" class="button-check-out">Continue Shopping</button>
    </form>

    <br>
    <form action="<c:url value='/cart'/>" method="get">
        <button type="submit" class="button-check-out">Return to Your Cart</button>
    </form>
</body>
</html>