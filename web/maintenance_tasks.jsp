<%
    if (session.getAttribute("role") == null) {
        response.sendRedirect("login.jsp");
        return;
    }
%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <title>Maintenance Tasks</title>

    <style>
        body {
            font-family: Arial, sans-serif;
            margin: 0;
            background: #f4f6f9;
        }

        .header {
            background: #2c3e50;
            color: white;
            padding: 20px;
            text-align: center;
        }

        .header h1 {
            margin: 0;
        }

        .container {
            width: 60%;
            margin: 40px auto;
            background: white;
            padding: 25px;
            border-radius: 10px;
            box-shadow: 0px 0px 10px #ccc;
        }

        ul {
            list-style: none;
            padding: 0;
            margin: 0;
        }

        li {
            margin: 15px 0;
            text-align: center;
        }

        a {
            display: block;
            padding: 12px;
            text-decoration: none;
            background: #3498db;
            color: white;
            border-radius: 6px;
            font-weight: bold;
            transition: 0.3s;
        }

        a:hover {
            background: #2980b9;
        }

        .back {
            background: #2c3e50;
        }

        .back:hover {
            background: #1f2d3a;
        }
    </style>
</head>

<body>

<div class="header">
    <h1>Maintenance Tasks</h1>
</div>

<div class="container">
    <ul>
        <li><a href="MaintenanceServlet.do?action=add">Add Maintenance</a></li>
        <li><a href="MaintenanceServlet.do?action=list">View Maintenance List</a></li>
        <li><a href="technician_dashboard.jsp" class="back">Back to Dashboard</a></li>
    </ul>
</div>

    <script src="js/aqua-effects.js"></script>
</body>
</html>
