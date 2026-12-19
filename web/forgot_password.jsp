<%
    String selectedRole = (String) request.getAttribute("selectedRole");
    if (selectedRole == null) {
        selectedRole = "student";
    }
    Boolean otpSent = (Boolean) request.getAttribute("otpSent");
    String requestError = (String) request.getAttribute("requestError");
    String resetError = (String) request.getAttribute("resetError");
    String maskedEmail = (String) request.getAttribute("maskedEmail");
    String devOtp = (String) request.getAttribute("devOtp");
    String emailNotice = (String) request.getAttribute("emailNotice");
%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title>Forgot Password</title>
    <style>
        body { font-family: Arial, sans-serif; background: #f4f6f9; margin: 0; }
        .header { background: #2c3e50; color: white; padding: 20px; text-align: center; }
        .box { width: 430px; margin: 40px auto; background: white; padding: 25px; border-radius: 10px; box-shadow: 0px 0px 10px #ccc; }
        label { font-weight: bold; color: #2c3e50; }
        input, select { width: 100%; padding: 8px; margin: 8px 0 16px; box-sizing: border-box; }
        button { width: 100%; padding: 10px; background: #3498db; color: white; border: none; border-radius: 5px; font-weight: bold; cursor: pointer; }
        button:hover { background: #2980b9; }
        .password-row { display: flex; gap: 8px; margin-bottom: 16px; }
        .password-row input { margin: 0; }
        .toggle-password { width: auto; padding: 8px 10px; background: #2c3e50; font-size: 13px; white-space: nowrap; }
        .toggle-password:hover { background: #1f2d3a; }
        .message { color: #27ae60; text-align: center; font-weight: bold; margin-bottom: 15px; }
        .error { color: #e74c3c; text-align: center; font-weight: bold; margin-bottom: 15px; }
        .dev { color: #8e44ad; text-align: center; font-weight: bold; margin-bottom: 15px; }
        .back { display: block; text-align: center; margin-top: 12px; color: #3498db; text-decoration: none; font-weight: bold; }
    </style>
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
</head>
<body>
<div class="header"><h1>Forgot Password</h1></div>

<div class="box">
    <% if (requestError != null) { %><div class="error"><%= requestError %></div><% } %>
    <% if (resetError != null) { %><div class="error"><%= resetError %></div><% } %>
    <% if (maskedEmail != null) { %><div class="message">OTP sent to <%= maskedEmail %>.</div><% } %>
    <% if (emailNotice != null) { %><div class="dev"><%= emailNotice %></div><% } %>
    <% if (devOtp != null) { %><div class="dev">Development OTP: <%= devOtp %></div><% } %>

    <% if (otpSent == null || !otpSent) { %>
        <form action="ForgotPasswordServlet.do" method="post">
            <input type="hidden" name="action" value="requestOtp">

            <label>Account Type</label>
            <select name="role">
                <option value="student" <%= "student".equals(selectedRole) ? "selected" : "" %>>Student</option>
                <option value="admin" <%= "admin".equals(selectedRole) ? "selected" : "" %>>Admin</option>
                <option value="technician" <%= "technician".equals(selectedRole) ? "selected" : "" %>>Technician</option>
            </select>

            <label>Student Number / Admin Key / Technician ID</label>
            <input type="text" name="identifier" required>

            <button type="submit">Send OTP</button>
        </form>
    <% } else { %>
        <form action="ForgotPasswordServlet.do" method="post">
            <input type="hidden" name="action" value="resetPassword">

            <label>OTP</label>
            <input type="text" name="otp" required>

            <label>New Password</label>
            <div class="password-row">
                <input type="password" id="new_password" name="password" required>
                <button type="button" class="toggle-password" onclick="togglePassword('new_password', this)">Show</button>
            </div>

            <label>Confirm Password</label>
            <div class="password-row">
                <input type="password" id="confirm_password" name="confirmPassword" required>
                <button type="button" class="toggle-password" onclick="togglePassword('confirm_password', this)">Show</button>
            </div>

            <button type="submit">Reset Password</button>
        </form>
    <% } %>

    <a href="login.jsp" class="back">Back to Login</a>
</div>
    <script src="js/aqua-effects.js"></script>
</body>
</html>
