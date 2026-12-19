<%@page import="java.util.List"%>
<%@page import="za.ac.tut.entities.Tank"%>
<%@page import="za.ac.tut.entities.Technician"%>

<%
    if (session.getAttribute("user") == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    List<Tank> tanks = (List<Tank>) request.getAttribute("tanks");
    List<Technician> technicians = (List<Technician>) request.getAttribute("technicians");
    String error = (String) request.getAttribute("error");
%>

<!DOCTYPE .html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title>Add Maintenance</title>

    <style>
        body {
            font-family: Arial;
            background: #f4f6f9;
            margin: 0;
        }

        .header {
            background: #2c3e50;
            color: white;
            text-align: center;
            padding: 20px;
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
        }

        input, select {
            width: 100%;
            padding: 8px;
            margin: 8px 0;
        }

        button {
            width: 100%;
            padding: 10px;
            background: #3498db;
            border: none;
            color: white;
            border-radius: 5px;
            cursor: pointer;
        }

        button:hover {
            background: #2980b9;
        }

        .error {
            color: #e74c3c;
            text-align: center;
            font-weight: bold;
            margin-bottom: 15px;
        }

        a {
            display: block;
            text-align: center;
            margin-top: 10px;
            text-decoration: none;
        }
    </style>
</head>

<body>

<div class="header">
    <h1>Add Maintenance Record</h1>
</div>

<div class="form-box">

<% if (error != null) { %>
    <div class="error"><%= error %></div>
<% } %>

<form action="MaintenanceServlet.do" method="post">

    <input type="hidden" name="action" value="add">

    <label>Tank</label>
    <select name="tankId" required>
        <%
            if (tanks != null) {
                for (Tank t : tanks) {
        %>
            <option value="<%= t.getId() %>">
                <%= t.getTankName() %>
            </option>
        <%
                }
            }
        %>
    </select>

    <label>Technician</label>
    <select name="technicianId" required>
        <%
            if (technicians != null) {
                for (Technician tech : technicians) {
        %>
            <option value="<%= tech.getId() %>">
                <%= tech.getFullname() %> - <%= tech.getTechnicianId() %>
            </option>
        <%
                }
            }
        %>
    </select>

    <label>Fault</label>
    <input type="text" name="fault" required>

    <label>Service</label>
    <input type="text" name="service" required>

    <label>Invoice</label>
    <input type="number" step="0.01" name="invoice" required>

    <button type="submit">Save</button>

</form>

<a href="MaintenanceServlet.do?action=list">Back to List</a>

</div>

    <script src="js/aqua-effects.js"></script>
</body>
</html>
