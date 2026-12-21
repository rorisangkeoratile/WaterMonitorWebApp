<%@page import="java.util.List"%>
<%@page import="za.ac.tut.entities.Technician"%>

<%
    if (session.getAttribute("role") == null ||
        !"Admin".equals(session.getAttribute("role"))) {
        response.sendRedirect("login.jsp");
        return;
    }

    List<Technician> techs = (List<Technician>) request.getAttribute("technicians");
%>

<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title>Technician List</title>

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
    </style>
</head>

<body>

<div class="header">
    <h1>Technician Management</h1>
</div>

<div class="container">

<a class="add" href="TechnicianServlet.do">+ Add Technician</a>

<table>
    <tr>
        <th>ID</th>
        <th>Full Name</th>
        <th>Technician ID</th>
        <th>Email</th>
        <th>Phone</th>
        <th>Actions</th>
    </tr>

<%
    if (techs != null) {
        for (Technician t : techs) {
%>
    <tr>
        <td><%= t.getId() %></td>
        <td><%= t.getFullname() %></td>
        <td><%= t.getTechnicianId() %></td>
        <td><%= t.getEmail() %></td>
        <td><%= t.getPhoneNumber() %></td>
        <td>
            <a class="btn edit"
               href="TechnicianServlet.do?action=edit&id=<%= t.getId() %>">
               Edit
            </a>

            <form action="TechnicianServlet.do" method="post" style="display:inline;">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" name="id" value="<%= t.getId() %>">
                <button class="btn delete" type="submit">Delete</button>
            </form>
        </td>
    </tr>
<%
        }
    }
%>

</table>

</div>

    <script src="js/aqua-effects.js"></script>
</body>
</html>
