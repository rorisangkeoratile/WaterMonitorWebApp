<%@page import="java.util.List"%>
<%@page import="za.ac.tut.entities.Technician"%>

<%
    if (session.getAttribute("role") == null ||
        !"Admin".equals(session.getAttribute("role"))) {
        response.sendRedirect("login.jsp");
        return;
    }

    List<Technician> technicians = (List<Technician>) request.getAttribute("technicians");
%>

<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title>Manage Technicians</title>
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
    <h1>Technician Management</h1>
</div>

<div class="container">
    <a class="add" href="TechnicianServlet.do?action=add">+ Add New Technician</a>

    <table>
        <thead>
            <tr>
                <th>ID</th>
                <th>Full Name</th>
                <th>Technician ID</th>
                <th>Email</th>
                <th>Phone</th>
                <th>Actions</th>
            </tr>
        </thead>
        <tbody>
        <%
            if (technicians != null && !technicians.isEmpty()) {
                for (Technician t : technicians) {
        %>
            <tr>
                <td><%= t.getId() %></td>
                <td><%= t.getFullname() %></td>
                <td><%= t.getTechnicianId() %></td>
                <td><%= t.getEmail() %></td>
                <td><%= t.getPhoneNumber() %></td>
                <td>
                    <a class="btn edit" href="TechnicianServlet.do?action=edit&id=<%= t.getId() %>">Edit</a>
                    <form action="TechnicianServlet.do" method="post" style="display:inline;">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="<%= t.getId() %>">
                        <button type="submit" class="btn delete" onclick="return confirm('Are you sure you want to delete this technician?')">Delete</button>
                    </form>
                </td>
            </tr>
        <%
                }
            } else {
        %>
            <tr>
                <td colspan="6">No technicians found.</td>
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
