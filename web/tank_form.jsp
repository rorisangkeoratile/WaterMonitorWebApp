<%@page import="za.ac.tut.entities.Tank"%>

<%
    if (session.getAttribute("role") == null ||
        !"Admin".equals(session.getAttribute("role"))) {
        response.sendRedirect("login.jsp");
        return;
    }

    Tank t = (Tank) request.getAttribute("tank");
    boolean isEdit = (t != null);
%>

<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title><%= isEdit ? "Edit Tank" : "Add Tank" %></title>

    <style>
        body {
            font-family: Arial;
            background: #f4f6f9;
            margin: 0;
        }

        .header {
            background: #2c3e50;
            color: white;
            padding: 20px;
            text-align: center;
        }

        .form-box {
            width: 450px;
            margin: 40px auto;
            background: white;
            padding: 25px;
            border-radius: 10px;
            box-shadow: 0px 0px 10px #ccc;
        }

        input {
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
        }

        button:hover {
            background: #2980b9;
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
    <h1>Tank Form</h1>
</div>

<div class="form-box">

<form action="TankServlet.do" method="post">

    <input type="hidden" name="action" value="<%= isEdit ? "update" : "add" %>">

    <% if (isEdit) { %>
        <input type="hidden" name="id" value="<%= t.getId() %>">
    <% } %>

    Tank Name:
    <input type="text" name="tankName"
           value="<%= isEdit ? t.getTankName() : "" %>">

    Capacity:
    <input type="number" step="0.01" name="capacity"
           value="<%= isEdit ? t.getCapacity() : "" %>">

    Location:
    <input type="text" name="location"
           value="<%= isEdit ? t.getLocation() : "" %>">

    <button type="submit">
        <%= isEdit ? "Update Tank" : "Add Tank" %>
    </button>

</form>

<a href="TankServlet.do?action=list">Back to List</a>

</div>

    <script src="js/aqua-effects.js"></script>
</body>
</html>