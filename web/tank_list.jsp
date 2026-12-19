<%@page import="java.util.List"%>
<%@page import="java.util.Map"%>
<%@page import="za.ac.tut.entities.Tank"%>
<%@page import="za.ac.tut.entities.Sensor"%>

<%
    String role = (String) session.getAttribute("role");
    if (role == null ||
        (!"Admin".equals(role) && !"Technician".equals(role))) {
        response.sendRedirect("login.jsp");
        return;
    }
    boolean isAdmin = "Admin".equals(role);
    boolean isTechnician = "Technician".equals(role);
    String backDashboard = isTechnician ? "technician_dashboard.jsp" : "admin_dashboard.jsp";

    List<Tank> tanks = (List<Tank>) request.getAttribute("tanks");
    Map<Long, Sensor> latestReadings =
            (Map<Long, Sensor>) request.getAttribute("latestReadings");
%>

<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title>Tank List</title>

    <style>
        body {
            font-family: Arial;
            margin: 0;
            background: #f4f6f9;
        }

        .header {
            background: #2c3e50;
            color: white;
            padding: 20px;
            text-align: center;
        }

        .container {
            width: 95%;
            margin: 30px auto;
            background: white;
            padding: 20px;
            border-radius: 10px;
            box-shadow: 0px 0px 10px #ccc;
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

        .btn {
            padding: 6px 10px;
            border-radius: 4px;
            color: white;
            text-decoration: none;
        }

        .edit {
            background: #27ae60;
        }

        .delete {
            background: #e74c3c;
            border: none;
            cursor: pointer;
        }

        .add {
            display: inline-block;
            background: #3498db;
            padding: 10px 15px;
            color: white;
            text-decoration: none;
            margin-bottom: 15px;
            border-radius: 5px;
        }

        .add:hover {
            background: #2980b9;
        }

        .availability {
            display: inline-block;
            padding: 6px 10px;
            border-radius: 20px;
            color: white;
            font-size: 12px;
            font-weight: bold;
        }

        .available {
            background: #27ae60;
        }

        .unavailable {
            background: #e74c3c;
        }
    </style>
</head>

<body>

<div class="header">
    <h1>Tank Management</h1>
</div>

<div class="container">

<% if (isAdmin) { %>
    <a class="add" href="TankServlet.do?action=add">+ Add Tank</a>
<% } %>

<table>
    <tr>
        <th>ID</th>
        <th>Tank Name</th>
        <th>Capacity</th>
        <th>Location</th>
        <th>Live Status</th>
        <th>Water Level</th>
        <th>Last Update</th>
        <th>Tank Availability</th>
        <th>Actions</th>
    </tr>

<%
    if (tanks != null) {
        for (Tank t : tanks) {
            Sensor reading = latestReadings != null ? latestReadings.get(t.getId()) : null;
            String status = reading != null && reading.getStatus() != null ? reading.getStatus() : "No data available";
            String statusClass = "status-none";
            if ("FULL".equals(status)) {
                statusClass = "status-full";
            } else if ("MEDIUM".equals(status)) {
                statusClass = "status-medium";
            } else if ("LOW".equals(status)) {
                statusClass = "status-low";
            } else if ("CRITICAL / OUT OF RANGE".equals(status)) {
                statusClass = "status-critical";
            }
%>
    <tr>
        <td><%= t.getId() %></td>
        <td><%= t.getTankName() %></td>
        <td><%= t.getCapacity() %></td>
        <td><%= t.getLocation() %></td>
        <td><span class="level-status <%= statusClass %>"><%= status %></span></td>
        <td><%= reading != null && reading.getDistance() != null ? Math.round(waterLevelPercent(reading.getDistance())) + "%" : "No data available" %></td>
        <td><%= reading != null ? "#" + reading.getId() + " - " + reading.getReadingTime() : "No data available" %></td>
        <td>
            <span class="availability <%= t.isAvailable() ? "available" : "unavailable" %>">
                <%= t.isAvailable() ? "Available" : "Not Available" %>
            </span>
        </td>
        <td class="action-cell">
            <div class="action-buttons">
                <% if (isAdmin) { %>
                    <a class="btn edit"
                       href="TankServlet.do?action=edit&id=<%= t.getId() %>">
                       Edit
                    </a>
                <% } else if (isTechnician) { %>
                    <a class="btn edit"
                       href="UpdateTankServlet.do?tankId=<%= t.getId() %>">
                       Edit
                    </a>
                <% } %>
                <a class="btn"
                   href="ViewTankLevelServlet.do?tankId=<%= t.getId() %>">
                   View Level
                </a>
                <a class="btn"
                   href="AnalyticsServlet.do?tankId=<%= t.getId() %>">
                   Analytics
                </a>

                <% if (isAdmin) { %>
                    <form action="TankServlet.do" method="post">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="<%= t.getId() %>">
                        <button class="btn delete" type="submit">Delete</button>
                    </form>
                <% } %>
            </div>
        </td>
    </tr>
<%
        }
    }
%>

</table>

</div>

<a href="<%= backDashboard %>" class="back-btn">Back to Dashboard</a>
    <script src="js/aqua-effects.js"></script>
</body>
</html>
<%!
    private double waterLevelPercent(Double distance) {
        if (distance == null) {
            return 0;
        }
        double percent;
        if (distance <= 20.0) {
            percent = 100;
        } else if (distance <= 30.0) {
            percent = 100 - ((distance - 20.0) / 10.0 * 20.0);
        } else if (distance <= 40.0) {
            percent = 80 - ((distance - 30.0) / 10.0 * 60.0);
        } else if (distance <= 45.0) {
            percent = 20 - ((distance - 40.0) / 5.0 * 15.0);
        } else if (distance <= 55.0) {
            percent = 5 - ((distance - 45.0) / 10.0 * 5.0);
        } else {
            percent = 0;
        }
        if (percent < 0) percent = 0;
        if (percent > 100) percent = 100;
        return percent;
    }
%>
