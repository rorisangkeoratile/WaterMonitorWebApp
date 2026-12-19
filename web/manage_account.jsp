<%@page import="za.ac.tut.entities.Student"%>

<%
    Student student = (Student) request.getAttribute("student");
    if (student == null) {
        student = (Student) session.getAttribute("user");
    }
    if (student == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    String error = (String) request.getAttribute("error");
    String message = (String) request.getAttribute("message");
%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title>Manage Account</title>

    <style>
        body {
            font-family: Arial, sans-serif;
            background: #f4f6f9;
            margin: 0;
        }

        .header {
            background: #2c3e50;
            color: white;
            text-align: center;
            padding: 20px;
        }

        .header h1 {
            margin: 0;
        }

        .form-box {
            width: 450px;
            margin: 40px auto;
            background: white;
            padding: 25px;
            border-radius: 10px;
            box-shadow: 0px 0px 10px #ccc;
        }

        label {
            font-weight: bold;
            color: #2c3e50;
        }

        input {
            width: 100%;
            padding: 8px;
            margin: 8px 0 16px;
            box-sizing: border-box;
        }

        .password-row {
            display: flex;
            gap: 8px;
            margin: 8px 0 16px;
        }

        .password-row input {
            margin: 0;
            flex: 1;
        }

        .toggle-password {
            width: auto;
            padding: 8px 12px;
            background: #2c3e50;
            white-space: nowrap;
        }

        .toggle-password:hover {
            background: #1f2d3a;
        }

        button {
            width: 100%;
            padding: 10px;
            background: #3498db;
            border: none;
            color: white;
            border-radius: 5px;
            cursor: pointer;
            font-weight: bold;
        }

        button:hover {
            background: #2980b9;
        }

        .back-link {
            display: block;
            text-align: center;
            margin-top: 12px;
            text-decoration: none;
            color: #3498db;
            font-weight: bold;
        }

        .message {
            text-align: center;
            color: #27ae60;
            font-weight: bold;
            margin-bottom: 15px;
        }

        .error {
            text-align: center;
            color: #e74c3c;
            font-weight: bold;
            margin-bottom: 15px;
        }
    </style>
</head>

<body>
<script>
    function togglePassword(inputId, button) {
        var input = document.getElementById(inputId);
        if (input.type === "password") {
            input.type = "text";
            button.innerHTML = "Hide";
        } else {
            input.type = "password";
            button.innerHTML = "Show";
        }
    }
</script>

<div class="header">
    <h1>Manage Account</h1>
</div>

<div class="form-box">
    <% if (message != null) { %>
        <div class="message"><%= message %></div>
    <% } %>

    <% if (error != null) { %>
        <div class="error"><%= error %></div>
    <% } %>

    <form action="ManageAccountServlet.do" method="post">
        <label>Email Address</label>
        <input type="email" name="email" value="<%= student.getEmail() %>" required>

        <label>Phone Number</label>
        <input type="text" name="phoneNumber" value="<%= student.getPhoneNumber() %>" required>

        <label>New Password</label>
        <div class="password-row">
            <input type="password" id="account_password" name="password" placeholder="Leave blank to keep current password">
            <button type="button" class="toggle-password" onclick="togglePassword('account_password', this)">Show</button>
        </div>

        <button type="submit">Update Account</button>
    </form>

    <a href="student_dashboard.jsp" class="back-link">Back to Dashboard</a>
</div>

    <script src="js/aqua-effects.js"></script>
</body>
</html>
