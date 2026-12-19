<%@page import="java.util.List"%>
<%@page import="za.ac.tut.entities.Admin"%>

<%
    if (session.getAttribute("role") == null ||
        !"Admin".equals(session.getAttribute("role"))) {
        response.sendRedirect("login.jsp");
        return;
    }

    List<Admin> admins = (List<Admin>) request.getAttribute("admins");
%>

<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title>Manage Administrators</title>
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
            padding: 12px;
            text-align: center;
        }

        td {
            padding: 12px;
            text-align: center;
            border-bottom: 1px solid #ddd;
        }

        tr:hover {
            background: #f1f1f1;
        }

        .btn {
            padding: 6px 12px;
            border-radius: 4px;
            color: white;
            text-decoration: none;
            font-size: 14px;
            display: inline-block;
        }

        .edit {
            background: #27ae60;
        }

        .delete {
            background: #e74c3c;
            border: none;
            cursor: pointer;
            font-family: Arial;
        }

        .add {
            display: inline-block;
            background: #3498db;
            padding: 10px 15px;
            color: white;
            text-decoration: none;
            margin-bottom: 15px;
            border-radius: 5px;
            font-weight: bold;
        }

        .back-link {
            display: inline-block;
            margin-top: 20px;
            color: #3498db;
            text-decoration: none;
        }
    </style>
</head>
<body>

<div class="header">
    <h1>Administrator Management</h1>
</div>

<div class="container">
    <a class="add" href="AdminServlet.do?action=add">+ Add New Admin</a>

    <table>
        <thead>
            <tr>
                <th>ID</th>
                <th>Full Name</th>
                <th>Staff No</th>
                <th>Email</th>
                <th>Actions</th>
            </tr>
        </thead>
        <tbody>
        <%
            if (admins != null && !admins.isEmpty()) {
                for (Admin a : admins) {
        %>
            <tr>
                <td><%= a.getId() %></td>
                <td><%= a.getFullname() %></td>
                <td><%= a.getStaffno() %></td>
                <td><%= a.getEmail() %></td>
                <td>
                    <a class="btn edit" href="AdminServlet.do?action=edit&id=<%= a.getId() %>">Edit</a>
                    <form action="AdminServlet.do" method="post" style="display:inline;">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="<%= a.getId() %>">
                        <button type="submit" class="btn delete" onclick="return confirm('Are you sure you want to delete this administrator?')">Delete</button>
                    </form>
                </td>
            </tr>
        <%
                }
            } else {
        %>
            <tr>
                <td colspan="5">No administrators found.</td>
            </tr>
        <%
            }
        %>
        </tbody>
    </table>

    <a href="admin_dashboard.jsp" class="back-link">&larr; Back to Dashboard</a>
</div>

    <script src="js/aqua-effects.js"></script>
</body>
</html>
