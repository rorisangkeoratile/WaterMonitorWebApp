<%@page import="za.ac.tut.entities.Admin"%>

<%
    if (session.getAttribute("role") == null ||
        !"Admin".equals(session.getAttribute("role"))) {
        response.sendRedirect("login.jsp");
        return;
    }

    Admin admin = (Admin) session.getAttribute("user");
%>

<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title>Admin Dashboard</title>

    <style>
        body {
            font-family: Arial, sans-serif;
            margin: 0;
            background: #f4f6f9;
        }

        h1 {
            background: #2c3e50;
            color: white;
            padding: 20px;
            text-align: center;
            margin: 0;
        }

        .welcome {
            text-align: center;
            margin-top: 20px;
            font-size: 18px;
            color: #444;
        }

        ul {
            list-style: none;
            padding: 0;
            width: 320px;
            margin: 40px auto;
        }

        li {
            margin: 12px 0;
        }

        a {
            display: block;
            text-align: center;
            padding: 12px;
            background: #3498db;
            color: white;
            text-decoration: none;
            border-radius: 6px;
            font-weight: bold;
            transition: 0.3s;
        }

        a:hover {
            background: #2980b9;
        }

        .logout {
            background: #e74c3c !important;
        }

        .logout:hover {
            background: #c0392b !important;
        }

    </style>
</head>

<body>

<h1>Admin Dashboard</h1>

<div class="welcome">
    Welcome,
    <strong><%= (admin != null ? admin.getFullname() : "Admin") %></strong>
</div>

<ul class="dashboard-grid">
    <li><a href="AdminServlet.do?action=list">Manage Admin</a></li>
    <li><a href="TankServlet.do?action=list">Manage Tanks</a></li>
    <li><a href="ComplaintServlet.do?action=list">Complaints</a></li>
    <li><a href="AlertServlet.do">View Alerts</a></li>
    <li><a href="StudentServlet.do?action=list">Manage Students</a></li>
    <li><a href="TechnicianServlet.do?action=list">Manage Technicians</a></li>
    <li><a href="LogoutServlet.do" class="logout">Logout</a></li>
</ul>

    <script src="js/aqua-effects.js"></script>
</body>
</html>
