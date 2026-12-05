<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Your Cart</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css">
</head>
<body>

    <h1>Your Cart</h1>

    <table class="your-cart">
        <tr>
            <th>Quantity</th>
            <th>Description</th>
            <th>Price</th>
            <th>Amount</th>
            <th>&nbsp;</th>
        </tr>

        <c:choose>
            <c:when test="${empty sessionScope.cart || sessionScope.cart.count == 0}">
                <tr>
                    <td colspan="5">Giỏ hàng đang trống!</td>
                </tr>
            </c:when>

            <c:otherwise>
                <c:forEach var="item" items="${sessionScope.cart.items}">
                    <tr>
                        <td>
                            <form action="<c:url value='/cart'/>" method="post">
                                <input type="hidden" name="action" value="cart">
                                <input type="hidden" name="productCode" value="<c:out value='${item.product.id}'/>">
                                <input type="text" name="quantity" value="<c:out value='${item.quantity}'/>">
                                <input type="submit" value="Update">
                            </form>
                        </td>
                        <td><c:out value="${item.product.desc}"/></td>
                        <td><c:out value="${item.product.priceCurrencyFormat}"/></td>
                        <td><c:out value="${item.totalCurrencyFormat}"/></td>
                        <td>
                            <%-- Ex 7-3: Dùng thẻ <a> + URL Rewriting thay cho form hidden --%>
                            <a href="<c:url value='/cart'>
                                         <c:param name='action' value='cart'/>
                                         <c:param name='productCode' value='${item.product.id}'/>
                                         <c:param name='quantity' value='0'/>
                                     </c:url>">Remove Item</a>
                        </td>
                    </tr>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </table>

    <p><strong>To change the quantity, enter the new quantity and click on the Update button.</strong></p>

    <form action="<c:url value='/cart'/>" method="post">
        <input type="hidden" name="action" value="shop">
        <button type="submit" class="button-your-cart">Continue Shopping</button>
    </form>

    <br>
    <form action="<c:url value='/cart'/>" method="post">
        <input type="hidden" name="action" value="checkout">
        <button type="submit" class="button-your-cart">Check out</button>
    </form>
</body>
</html>