<%@page import="java.text.SimpleDateFormat"%>
<%@page import="java.util.List"%>
<%@page import="za.ac.tut.entities.Maintenance"%>

<%
    if (session.getAttribute("role") == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    List<Maintenance> logs = (List<Maintenance>) request.getAttribute("logs");
    String role = (String) session.getAttribute("role");
    String dashboardLink = "Admin".equals(role) ? "admin_dashboard.jsp" : "technician_dashboard.jsp";
    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <title>Maintenance Records</title>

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
            width: 95%;
            margin: 30px auto;
            background: white;
            padding: 20px;
            border-radius: 10px;
            box-shadow: 0px 0px 10px #ccc;
        }

        .actions {
            margin-bottom: 15px;
        }

        .btn {
            display: inline-block;
            padding: 10px 15px;
            color: white;
            text-decoration: none;
            border-radius: 5px;
            font-weight: bold;
            margin-right: 8px;
        }

        .add {
            background: #3498db;
        }

        .add:hover {
            background: #2980b9;
        }

        .back {
            background: #2c3e50;
        }

        .back:hover {
            background: #1f2d3a;
        }

        table {
            width: 100%;
            border-collapse: collapse;
        }

        th {
            background: #34495e;
            color: white;
            padding: 10px;
        }

        td {
            padding: 10px;
            text-align: center;
            border-bottom: 1px solid #ddd;
        }

        tr:hover {
            background: #f1f1f1;
        }

        .empty {
            text-align: center;
            color: #777;
            padding: 25px;
            font-weight: bold;
        }
    </style>
</head>

<body>

<div class="header">
    <h1>Maintenance Records</h1>
</div>

<div class="container">
    <div class="actions">
        <a class="btn add" href="MaintenanceServlet.do?action=add">Add Maintenance</a>
        <a class="btn back" href="<%= dashboardLink %>">Back to Dashboard</a>
    </div>

    <table>
        <tr>
            <th>ID</th>
            <th>Tank</th>
            <th>Technician</th>
            <th>Fault</th>
            <th>Service</th>
            <th>Invoice</th>
            <th>Service Date</th>
        </tr>

        <% if (logs != null && !logs.isEmpty()) {
            for (Maintenance m : logs) {
        %>
        <tr>
            <td><%= m.getId() %></td>
            <td><%= m.getTank() != null ? m.getTank().getTankName() : "N/A" %></td>
            <td><%= m.getTechnician() != null ? m.getTechnician().getFullname() : "N/A" %></td>
            <td><%= m.getFault() %></td>
            <td><%= m.getService() %></td>
            <td><%= m.getInvoice() %></td>
            <td><%= m.getServiceDate() != null ? dateFormat.format(m.getServiceDate()) : "N/A" %></td>
        </tr>
        <%
            }
        } else {
        %>
        <tr>
            <td colspan="7" class="empty">No maintenance records found.</td>
        </tr>
        <% } %>
    </table>
</div>

    <script src="js/aqua-effects.js"></script>
</body>
</html>
