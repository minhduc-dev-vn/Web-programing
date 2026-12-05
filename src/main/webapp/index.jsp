<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<%-- Nếu mở trực tiếp index.jsp mà session chưa có products -> tự gọi ProductsServlet --%>
<c:if test="${empty sessionScope.products}">
    <jsp:forward page="/loadProducts"/>
</c:if>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>CD List &amp; Downloads</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css">
</head>
<body>
<h1>Shopping</h1>

<%-- Ex 7-1 & Ex 9-1: Chỉ hiển thị lời chào khi cookie userEmail tồn tại, dùng <c:out> chống XSS --%>
<c:if test="${not empty cookie.userEmail.value}">
    <p>Welcome back! Your email: <strong><c:out value="${cookie.userEmail.value}"/></strong></p>
</c:if>

<h2>List of albums</h2>

<table class="cart-table">
    <tr>
        <th><strong>Albums</strong></th>
        <th><strong>Price</strong></th>
        <th><strong>Download</strong></th>
        <th><strong>Cart</strong></th>
    </tr>

    <c:forEach var="product" items="${sessionScope.products}">
        <tr>
            <td class="col-1"><c:out value="${product.desc}"/></td>
            <td><c:out value="${product.priceCurrencyFormat}"/></td>
            <td>
                <a href="<c:url value='/download'>
                             <c:param name='action' value='checkUser'/>
                             <c:param name='productCode' value='${product.id}'/>
                         </c:url>">Download</a>
            </td>
            <td>
                <form action="<c:url value='/cart'/>" method="post">
                    <input type="hidden" name="action" value="add">
                    <input type="hidden" name="productCode" value="<c:out value='${product.id}'/>">
                    <button type="submit">Add To Cart</button>
                </form>
            </td>
        </tr>
    </c:forEach>
</table>

<br>
<p><a href="<c:url value='/cart'/>">View Cart</a></p>
<p>
    <a href="<c:url value='/download'><c:param name='action' value='viewCookies'/></c:url>">View all cookies</a> |
    <a href="<c:url value='/download'><c:param name='action' value='deleteCookies'/></c:url>">Delete all persistent cookies</a>
</p>
<p><a href="<c:url value='/emailList'/>">Email Register</a></p>
</body>
</html>