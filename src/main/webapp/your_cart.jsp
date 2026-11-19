<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Your Cart</title>
    <link rel="stylesheet" href="styles/main.css">
</head>
<body>

    <h1>Your Cart</h1>

    <table class="your-cart">
        <tr>
            <th>Quantity</th>
            <th>Description</th>
            <th>Price</th>
            <th>Amount</th>
        </tr>

       <c:choose>
               <%-- Kiểm tra nếu giỏ hàng trống hoặc chưa tồn tại trong Session --%>
               <c:when test="${empty sessionScope.cart || empty sessionScope.cart.items}">
                   <tr>
                       <td colspan="5">Giỏ hàng đang trống!</td>
                   </tr>
               </c:when>

               <%-- Nếu có sản phẩm trong giỏ hàng, duyệt danh sách bằng c:forEach --%>
               <c:otherwise>
                   <c:forEach var="item" items="${sessionScope.cart.items}">
                       <tr>
                           <td>
                               <form action="cart" method="post">
                                   <input type="hidden" name="action" value="update">
                                   <input type="hidden" name="id" value="${item.product.id}">
                                   <input type="text" name="quantity" value="${item.quantity}">
                                   <input type="submit" value="Update">
                               </form>
                           </td>
                           <td>${item.product.desc}</td>
                           <td>
                               $<fmt:formatNumber value="${item.product.price}" type="currency" currencySymbol="" minFractionDigits="2"/>
                           </td>
                           <td>
                               $<fmt:formatNumber value="${item.total}" type="currency" currencySymbol="" minFractionDigits="2"/>
                           </td>
                           <td>
                               <form action="cart" method="post">
                                   <input type="hidden" name="action" value="remove">
                                   <input type="hidden" name="id" value="${item.product.id}">
                                   <input type="submit" value="Remove Item">
                               </form>
                           </td>
                       </tr>
                   </c:forEach>
               </c:otherwise>
           </c:choose>
    </table>

    <p><strong>To change the quantity, enter the new quantity and click on the Update button.</strong></p>

    <form action="${pageContext.request.contextPath}/index.html" method="get">
        <button type="submit" class="button-your-cart">Continue Shopping</button>
    </form>

    <br>
    <form action="${pageContext.request.contextPath}/check_out.jsp" method="get">
            <button type="submit" class="button-your-cart">Check out</button>
    </form>
</body>
</html>
