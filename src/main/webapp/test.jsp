<%@ page contentType="text/html;charset=UTF-8" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Project 4 Setup Test</title>
</head>
<body>
    <h1>CNT 4714 Project 4</h1>
    <h2>Web application deployed successfully!</h2>

    <p>Java Version: <%= System.getProperty("java.version") %></p>
    <p>Server: <%= application.getServerInfo() %></p>
</body>
</html>