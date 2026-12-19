<%@page import="java.util.List"%>
<%@page import="za.ac.tut.entities.Student"%>

<%
    if (session.getAttribute("role") == null ||
        !"Admin".equals(session.getAttribute("role"))) {
        response.sendRedirect("login.jsp");
        return;
    }

    List<Student> students = (List<Student>) request.getAttribute("students");
%>

<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title>Student List</title>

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
            text-decoration: none;
            color: white;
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
    <h1>Student Management</h1>
</div>

<div class="container">

<a class="add" href="StudentServlet.do">+ Add Student</a>

<table>
    <tr>
        <th>ID</th>
        <th>Full Name</th>
        <th>Student No</th>
        <th>Email</th>
        <th>Enrolled</th>
        <th>Actions</th>
    </tr>

<%
    if (students != null) {
        for (Student s : students) {
%>
    <tr>
        <td><%= s.getId() %></td>
        <td><%= s.getFullname() %></td>
        <td><%= s.getStudentNo() %></td>
        <td><%= s.getEmail() %></td>
        <td><%= s.getIsEnrolled() %></td>
        <td>
            <a class="btn edit"
               href="StudentServlet.do?action=edit&id=<%= s.getId() %>">
               Edit
            </a>

            <form action="StudentServlet.do" method="post" style="display:inline;">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" name="id" value="<%= s.getId() %>">
                <button class="btn delete" type="submit">Delete</button>
            </form>
        </td>
    </tr>
<%
        }
    }
%>

</table>

<a href="admin_dashboard.jsp" class="back-link">&larr; Back to Dashboard</a>

</div>

    <script src="js/aqua-effects.js"></script>
</body>
</html>
