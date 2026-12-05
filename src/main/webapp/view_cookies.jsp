<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Cookies</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css">
</head>
<body>
<h1>Cookies</h1>
<p>Here's a table with all of the cookies that this browser is sending to the current server.</p>

<table border="1" cellspacing="0">
    <tr>
        <th>Name</th>
        <th>Value</th>
    </tr>
    <%-- Ex 9-1: Duyệt đối tượng ngầm định ${cookie} bằng c:forEach + chống XSS bằng c:out --%>
    <c:forEach var="c" items="${cookie}">
        <tr>
            <td><c:out value="${c.value.name}"/></td>
            <td><c:out value="${c.value.value}"/></td>
        </tr>
    </c:forEach>
</table>

<p><a href="<c:url value='/loadProducts'/>">View list of albums</a></p>
<p><a href="<c:url value='/download'><c:param name='action' value='deleteCookies'/></c:url>">Delete all persistent cookies</a></p>
</body>
</html>