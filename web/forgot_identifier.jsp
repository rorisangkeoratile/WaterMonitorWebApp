<%
    String selectedRole = (String) request.getAttribute("selectedRole");
    if (selectedRole == null) {
        selectedRole = "student";
    }
    String error = (String) request.getAttribute("error");
    String message = (String) request.getAttribute("message");
    String devDetail = (String) request.getAttribute("devDetail");
%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title>Forgot Account Detail</title>
    <style>
        body { font-family: Arial, sans-serif; background: #f4f6f9; margin: 0; }
        .header { background: #2c3e50; color: white; padding: 20px; text-align: center; }
        .box { width: 430px; margin: 40px auto; background: white; padding: 25px; border-radius: 10px; box-shadow: 0px 0px 10px #ccc; }
        label { font-weight: bold; color: #2c3e50; }
        input, select { width: 100%; padding: 8px; margin: 8px 0 16px; box-sizing: border-box; }
        button { width: 100%; padding: 10px; background: #3498db; color: white; border: none; border-radius: 5px; font-weight: bold; cursor: pointer; }
        button:hover { background: #2980b9; }
        .message { color: #27ae60; text-align: center; font-weight: bold; margin-bottom: 15px; }
        .error { color: #e74c3c; text-align: center; font-weight: bold; margin-bottom: 15px; }
        .dev { color: #8e44ad; text-align: center; font-weight: bold; margin-bottom: 15px; }
        .back { display: block; text-align: center; margin-top: 12px; color: #3498db; text-decoration: none; font-weight: bold; }
    </style>
</head>
<body>
<div class="header"><h1>Forgot Student/Admin/Technician Detail</h1></div>

<div class="box">
    <% if (error != null) { %><div class="error"><%= error %></div><% } %>
    <% if (message != null) { %><div class="message"><%= message %></div><% } %>
    <% if (devDetail != null) { %><div class="dev">Development recovered detail: <%= devDetail %></div><% } %>

    <form action="ForgotIdentifierServlet.do" method="post">
        <label>Account Type</label>
        <select name="role">
            <option value="student" <%= "student".equals(selectedRole) ? "selected" : "" %>>Student Number</option>
            <option value="admin" <%= "admin".equals(selectedRole) ? "selected" : "" %>>Admin Key</option>
            <option value="technician" <%= "technician".equals(selectedRole) ? "selected" : "" %>>Technician ID</option>
        </select>

        <label>ID Number</label>
        <input type="text" name="idno" required>

        <button type="submit">Send Recovery ID/Key</button>
    </form>

    <a href="login.jsp" class="back">Back to Login</a>
</div>
    <script src="js/aqua-effects.js"></script>
</body>
</html>
