<%@page import="za.ac.tut.entities.Technician"%>

<%
    Technician tech = (Technician) session.getAttribute("user");
    if (tech == null) {
        response.sendRedirect("login.jsp");
        return;
    }
%>

<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title>Technician Dashboard</title>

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

<h1>Technician Dashboard</h1>

<div class="welcome">
    Welcome Technician : <strong><%= tech.getFullname() %></strong>
</div>

<ul class="dashboard-grid">
    <li><a href="StudentTanksServlet.do">View Tanks</a></li>
    <li><a href="ComplaintServlet.do?action=technicianList">View Complaints</a></li>
    <li><a href="maintenance_tasks.jsp">Maintenance Tasks</a></li>
    <li><a href="AlertServlet.do">View Alerts</a></li>
    <li><a href="LogoutServlet.do" class="logout">Logout</a></li>
</ul>

    <script src="js/aqua-effects.js"></script>
</body>
</html>
