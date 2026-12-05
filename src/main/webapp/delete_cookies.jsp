<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Delete Cookies</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css">
</head>
<body>
<h1>Cookies</h1>
<p>All persistent cookies have been removed from this browser.</p>

<p><a href="<c:url value='/loadProducts'/>">View list of albums</a></p>
<p><a href="<c:url value='/download'><c:param name='action' value='viewCookies'/></c:url>">View all cookies</a></p>
</body>
</html>