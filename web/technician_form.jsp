<%@page import="za.ac.tut.entities.Technician"%>

<%
    if (session.getAttribute("role") == null ||
        !"Admin".equals(session.getAttribute("role"))) {
        response.sendRedirect("login.jsp");
        return;
    }

    Technician t = (Technician) request.getAttribute("technician");
    boolean isEdit = (t != null);
%>

<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title><%= isEdit ? "Edit Technician" : "Add Technician" %></title>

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
    <h1>Technician Form</h1>
</div>

<div class="form-box">

<form action="TechnicianServlet.do" method="post">

    <input type="hidden" name="action" value="<%= isEdit ? "update" : "add" %>">

    <% if (isEdit) { %>
        <input type="hidden" name="id" value="<%= t.getId() %>">
    <% } %>

    Full Name:
    <input type="text" name="fullname"
           value="<%= isEdit ? t.getFullname() : "" %>">

    ID Number:
    <input type="text" name="idno"
           value="<%= isEdit ? t.getIdno() : "" %>">

    Email:
    <input type="email" name="email"
           value="<%= isEdit ? t.getEmail() : "" %>">

    Phone:
    <input type="text" name="phoneNumber"
           value="<%= isEdit ? t.getPhoneNumber() : "" %>">

    Technician ID:
    <input type="number" name="technicianId"
           value="<%= isEdit ? t.getTechnicianId() : "" %>">

    <%= isEdit ? "New Password:" : "Password:" %>
    <input type="password" name="password" <%= isEdit ? "placeholder=\"Leave blank to keep current password\"" : "required" %>>

    <button type="submit">
        <%= isEdit ? "Update Technician" : "Add Technician" %>
    </button>

</form>

<a href="TechnicianServlet.do?action=list">Back to Manage Technicians</a>

</div>

    <script src="js/aqua-effects.js"></script>
</body>
</html>
