<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Downloads</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css">
</head>
<body>
<h1>Downloads</h1>

<p>Welcome, <strong><c:out value="${sessionScope.user.firstName}"/> <c:out value="${sessionScope.user.lastName}"/></strong>
    (<c:out value="${sessionScope.user.email}"/>)</p>

<%-- Ex 7-2: Lấy thông tin trực tiếp từ đối tượng Product trong session --%>
<h2><c:out value="${sessionScope.product.desc}"/></h2>
<p>Product Code: <strong><c:out value="${sessionScope.product.id}"/></strong> |
   Price: <strong><c:out value="${sessionScope.product.priceCurrencyFormat}"/></strong></p>

<table>
    <tr>
        <th>Song title</th>
        <th>Audio Format</th>
    </tr>
    <tr>
        <td>Track 1 - <c:out value="${sessionScope.product.desc}"/></td>
        <td>
            <a href="${pageContext.request.contextPath}/sound/${sessionScope.product.id}/track1.mp3">MP3</a>
        </td>
    </tr>
    <tr>
        <td>Track 2 - <c:out value="${sessionScope.product.desc}"/></td>
        <td>
            <a href="${pageContext.request.contextPath}/sound/${sessionScope.product.id}/track2.mp3">MP3</a>
        </td>
    </tr>
</table>

<p><a href="<c:url value='/loadProducts'/>">View list of albums</a></p>
<p><a href="<c:url value='/download'><c:param name='action' value='viewCookies'/></c:url>">View all cookies</a></p>
</body>
</html>