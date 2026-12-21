<%
    String title = (String) request.getAttribute("errorTitle");
    String message = (String) request.getAttribute("errorMessage");
    String path = (String) request.getAttribute("errorPath");
    String role = session != null ? (String) session.getAttribute("role") : null;
    String dashboard = "login.jsp";
    if ("Admin".equals(role)) {
        dashboard = "admin_dashboard.jsp";
    } else if ("Student".equals(role)) {
        dashboard = "student_dashboard.jsp";
    } else if ("Technician".equals(role)) {
        dashboard = "technician_dashboard.jsp";
    }
    if (title == null) {
        title = "Page could not be loaded";
    }
    if (message == null) {
        message = "Something went wrong. Please try again.";
    }
%>
<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title><%= title %></title>
    <style>
        body { font-family: Arial, sans-serif; margin: 0; background: #f4f6f9; }
        .header { background: #2c3e50; color: white; padding: 22px; text-align: center; }
        .box { width: 90%; max-width: 620px; margin: 45px auto; background: white; padding: 28px; border-radius: 8px; box-shadow: 0 0 10px #ccc; text-align: center; }
        .message { color: #34495e; line-height: 1.5; margin: 12px 0; }
        .path { color: #7f8c8d; font-size: 13px; margin-bottom: 22px; }
        .btn { display: inline-block; padding: 10px 15px; margin: 5px; color: white; text-decoration: none; border-radius: 5px; font-weight: bold; background: #3498db; }
        .back { background: #2c3e50; }
    </style>
</head>
<body>
<div class="header">
    <h1><%= title %></h1>
</div>
<div class="box">
    <p class="message"><%= message %></p>
    <% if (path != null) { %>
        <p class="path"><%= path %></p>
    <% } %>
    <a class="btn" href="javascript:location.reload()">Try Again</a>
    <a class="btn back" href="<%= dashboard %>">Back to Dashboard</a>
</div>
<script src="js/aqua-effects.js"></script>
</body>
</html>
