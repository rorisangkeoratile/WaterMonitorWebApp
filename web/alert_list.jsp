<%@page import="java.util.List"%>
<%@page import="za.ac.tut.entities.Alert"%>
<%@page import="za.ac.tut.entities.User"%>

<%
    if (session.getAttribute("user") == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    List<Alert> alerts = (List<Alert>) request.getAttribute("alerts");
    User currentUser = (User) session.getAttribute("user");
    Boolean alertEmailsEnabledValue = (Boolean) request.getAttribute("alertEmailsEnabled");
    boolean alertEmailsEnabled = alertEmailsEnabledValue != null && alertEmailsEnabledValue;
    String preferenceMessage = (String) request.getAttribute("preferenceMessage");
%>

<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title>Alerts</title>

    <style>
        body {
            font-family: Arial, sans-serif;
            background: #f4f6f9;
            margin: 0;
            padding: 20px;
        }

        .container {
            width: 90%;
            margin: auto;
            background: white;
            padding: 20px;
            border-radius: 10px;
            box-shadow: 0px 0px 10px #ccc;
        }

        h1 {
            text-align: center;
            color: #333;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 20px;
        }

        th {
            background: #2c3e50;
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

        a.button {
            display: inline-block;
            padding: 10px 15px;
            background: #3498db;
            color: white;
            text-decoration: none;
            border-radius: 5px;
            margin-top: 15px;
        }

        a.button:hover {
            background: #2980b9;
        }

        .logout {
            background: #e74c3c;
        }

        .preference-panel {
            display: flex;
            justify-content: space-between;
            align-items: center;
            gap: 15px;
            background: #eef7fb;
            border: 1px solid #c8e4ef;
            border-radius: 8px;
            padding: 14px;
            margin-bottom: 20px;
        }

        .preference-panel p {
            margin: 4px 0 0;
            color: #58707c;
        }

        .toggle-button {
            border: none;
            color: white;
            border-radius: 5px;
            padding: 10px 14px;
            cursor: pointer;
            font-weight: bold;
            background: <%= alertEmailsEnabled ? "#e67e22" : "#1f8f78" %>;
        }

        .status-message {
            background: #eafaf4;
            border: 1px solid #7bd7b7;
            color: #12624d;
            border-radius: 8px;
            padding: 10px;
            margin-bottom: 15px;
        }
    </style>
</head>

<body>

<div class="container">

<h1>System Alerts</h1>

<% if (preferenceMessage != null) { %>
    <div class="status-message"><%= preferenceMessage %></div>
<% } %>

<div class="preference-panel">
    <div>
        <strong>Email alert notifications: <%= alertEmailsEnabled ? "On" : "Off" %></strong>
        <p>When this is on, alert notifications will also be sent to <%= currentUser != null ? currentUser.getEmail() : "your email" %>.</p>
    </div>
    <form action="AlertServlet.do" method="post">
        <input type="hidden" name="alertEmailsEnabled" value="<%= alertEmailsEnabled ? "false" : "true" %>">
        <button class="toggle-button" type="submit"><%= alertEmailsEnabled ? "Turn Off" : "Turn On" %></button>
    </form>
</div>

<table>
    <tr>
        <th>ID</th>
        <th>Type</th>
        <th>Water Quality</th>
        <th>Message</th>
        <th>Date</th>
    </tr>

<%
    if (alerts != null && !alerts.isEmpty()) {
        for (Alert a : alerts) {
            String waterQuality = a.getSensor() != null && a.getSensor().getQuality() != null
                    ? a.getSensor().getQuality()
                    : "N/A";
%>
    <tr>
        <td><%= a.getId() %></td>
        <td><%= a.getAlert_type() %></td>
        <td><%= waterQuality %></td>
        <td><%= a.getMessage() %></td>
        <td><%= a.getAlertDate() != null ? a.getAlertDate().toString() : "" %></td>
    </tr>
<%
        }
    } else {
%>
    <tr>
        <td colspan="5">No alerts found.</td>
    </tr>
<%
    }
%>

</table>

<br>

<a class="button" href="javascript:history.back()">Back</a>
<a class="button logout" href="LogoutServlet.do">Logout</a>

</div>

    <script src="js/aqua-effects.js"></script>
</body>
</html>
