<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>TestServlet POST test</title>
</head>
<body>
    <h1>TestServlet POST test</h1>
    <form action="${pageContext.request.contextPath}/test" method="post">
        <input type="submit" value="Join Now">
    </form>
</body>
</html>
