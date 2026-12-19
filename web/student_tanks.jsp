<%@page import="java.util.List"%>
<%@page import="java.util.Map"%>
<%@page import="za.ac.tut.entities.Tank"%>
<%@page import="za.ac.tut.entities.Sensor"%>

<%
    // Security Check: Verify user is logged in
    if (session.getAttribute("user") == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    // Role Detection: Decide where the "Back" button goes
    String role = (String) session.getAttribute("role");
    String backDashboard = "student_dashboard.jsp"; // Default
    
    if ("Technician".equals(role)) {
        backDashboard = "technician_dashboard.jsp"; // Adjust to your actual tech JSP name
    } else if ("Admin".equals(role)) {
        backDashboard = "admin_dashboard.jsp";
    }

    // Retrieve the tanks list
    List<Tank> tanks = (List<Tank>) request.getAttribute("tanks");
    Map<Long, Sensor> latestReadings =
            (Map<Long, Sensor>) request.getAttribute("latestReadings");
    String error = (String) request.getAttribute("error");
%>

<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title>Available Water Tanks</title>
    <style>
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            margin: 0;
            background: #f0f2f5;
        }

        .header {
            background: #2980b9;
            color: white;
            padding: 15px;
            text-align: center;
            box-shadow: 0 2px 5px rgba(0,0,0,0.1);
        }

        .container {
            width: 90%;
            max-width: 1000px;
            margin: 30px auto;
            background: white;
            padding: 25px;
            border-radius: 12px;
            box-shadow: 0 4px 20px rgba(0,0,0,0.08);
        }

        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 10px;
        }

        th {
            background: #ecf0f1;
            color: #2c3e50;
            padding: 12px;
            text-align: left;
            border-bottom: 2px solid #bdc3c7;
        }

        td {
            padding: 15px 12px;
            border-bottom: 1px solid #eee;
            color: #34495e;
        }

        tr:hover {
            background: #f9f9f9;
        }

        .status-pill {
            display: inline-block;
            padding: 5px 10px;
            border-radius: 20px;
            font-size: 12px;
            background: #e1f5fe;
            color: #0288d1;
            font-weight: bold;
            text-decoration: none;
            margin-right: 6px;
        }

        .analytics-pill {
            display: inline-block;
            padding: 5px 10px;
            border-radius: 20px;
            font-size: 12px;
            background: #e8f5e9;
            color: #2e7d32;
            font-weight: bold;
            text-decoration: none;
        }

        .level-status {
            display: inline-block;
            padding: 6px 12px;
            border-radius: 20px;
            font-size: 12px;
            font-weight: bold;
            color: white;
            min-width: 86px;
            text-align: center;
        }

        .status-full {
            background: #27ae60;
        }

        .status-medium {
            background: #f39c12;
        }

        .status-low {
            background: #e74c3c;
        }

        .status-critical {
            background: #8e44ad;
        }

        .status-none {
            background: #7f8c8d;
        }

        .availability {
            display: inline-block;
            padding: 6px 12px;
            border-radius: 20px;
            font-size: 12px;
            font-weight: bold;
            color: white;
            min-width: 92px;
            text-align: center;
        }

        .available {
            background: #27ae60;
        }

        .unavailable {
            background: #e74c3c;
        }

        .toggle-form {
            display: inline-block;
            margin: 0;
        }

        .switch {
            position: relative;
            display: inline-block;
            width: 52px;
            height: 28px;
        }

        .switch input {
            opacity: 0;
            width: 0;
            height: 0;
        }

        .slider {
            position: absolute;
            cursor: pointer;
            top: 0;
            left: 0;
            right: 0;
            bottom: 0;
            background: #e74c3c;
            transition: 0.3s;
            border-radius: 28px;
        }

        .slider:before {
            position: absolute;
            content: "";
            height: 22px;
            width: 22px;
            left: 3px;
            bottom: 3px;
            background: white;
            transition: 0.3s;
            border-radius: 50%;
        }

        .switch input:checked + .slider {
            background: #27ae60;
        }

        .switch input:checked + .slider:before {
            transform: translateX(24px);
        }

        .back-btn {
            display: inline-block;
            margin-bottom: 20px;
            text-decoration: none;
            color: #2980b9;
            font-weight: bold;
        }

        .error {
            background: #fdecea;
            color: #922b21;
            padding: 12px;
            border-radius: 5px;
            margin-bottom: 15px;
            font-weight: bold;
            text-align: center;
        }
    </style>
    
</head>
<body>

<div class="header">
    <h1>Water Tank Monitoring</h1>
</div>

<div class="container">
    <%-- Dynamic Back Button --%>
    <a href="<%= backDashboard %>" class="back-btn">&larr; Back to Dashboard</a>

    <% if (error != null) { %>
        <div class="error"><%= error %></div>
    <% } %>

    <table>
        <thead>
            <tr>
                <th>Tank ID</th>
                <th>Tank Name</th>
                <th>Capacity (L)</th>
                <th>Location</th>
                <th>Live Status</th>
                <th>Water Level</th>
                <th>Last Update</th>
                <th>Tank Availability</th>
                <th>Action</th> 
            </tr>
        </thead>
        <tbody>
            <%
                if (tanks != null && !tanks.isEmpty()) {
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
                        boolean tankAvailable = t.isAvailable();
            %>
                <tr>
                    <td><strong>#<%= t.getId() %></strong></td>
                    <td><%= t.getTankName() %></td>
                    <td><%= t.getCapacity() %></td>
                    <td><%= t.getLocation() %></td>
                    <td><span class="level-status <%= statusClass %>"><%= status %></span></td>
                    <td><%= reading != null && reading.getDistance() != null ? Math.round(waterLevelPercent(reading.getDistance())) + "%" : "No data available" %></td>
                    <td><%= reading != null ? "#" + reading.getId() + " - " + reading.getReadingTime() : "No data available" %></td>
                    <td>
                        <% if ("Technician".equals(role)) { %>
                            <form class="toggle-form" action="TankAvailabilityServlet.do" method="post">
                                <input type="hidden" name="tankId" value="<%= t.getId() %>">
                                <label class="switch" title="<%= tankAvailable ? "Available" : "Not Available" %>">
                                    <input type="checkbox" name="available" value="true" <%= tankAvailable ? "checked" : "" %> onchange="this.form.submit()">
                                    <span class="slider"></span>
                                </label>
                            </form>
                        <% } else { %>
                            <span class="availability <%= tankAvailable ? "available" : "unavailable" %>">
                                <%= tankAvailable ? "Available" : "Not Available" %>
                            </span>
                        <% } %>
                    </td>
                    <td class="action-cell">
                        <div class="action-buttons">
                            <a href="ViewTankLevelServlet.do?tankId=<%= t.getId() %>" class="status-pill">View Level</a>
                            <a href="AnalyticsServlet.do?tankId=<%= t.getId() %>" class="analytics-pill">Analytics</a>

                            <%-- Extra Action for Technicians only --%>
                            <% if ("Technician".equals(role)) { %>
                                <a href="UpdateTankServlet.do?tankId=<%= t.getId() %>" class="status-pill">Edit</a>
                            <% } %>
                        </div>
                    </td>
                </tr>
            <%
                    }
                } else {
            %>
                <tr>
                    <td colspan="9" style="text-align:center; padding: 30px;">
                        No tanks currently being monitored.
                    </td>
                </tr>
            <%
                }
            %>
        </tbody>
    </table>
</div>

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
