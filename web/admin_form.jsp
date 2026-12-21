<%@page import="za.ac.tut.entities.Admin"%>

<%
    // Security check: Only Admins allowed
    if (session.getAttribute("role") == null ||
        !"Admin".equals(session.getAttribute("role"))) {
        response.sendRedirect("login.jsp");
        return;
    }

    Admin admin = (Admin) request.getAttribute("admin");
    boolean isEdit = (admin != null);
%>

<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title><%= isEdit ? "Edit Administrator" : "Add Administrator" %></title>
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
            width: 50%; /* Narrower for the form */
            margin: 30px auto;
            background: white;
            padding: 30px;
            border-radius: 10px;
            box-shadow: 0px 0px 10px #ccc;
        }

        .form-group {
            margin-bottom: 15px;
        }

        label {
            display: block;
            font-weight: bold;
            margin-bottom: 5px;
            color: #34495e;
        }

        input[type="text"],
        input[type="email"],
        input[type="password"] {
            width: 100%;
            padding: 10px;
            border: 1px solid #ddd;
            border-radius: 5px;
            box-sizing: border-box; /* Ensures padding doesn't affect width */
        }

        input[readonly] {
            background-color: #f0f0f0;
            cursor: not-allowed;
        }

        .btn-submit {
            background: #27ae60;
            color: white;
            padding: 12px 20px;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            width: 100%;
            font-size: 16px;
            font-weight: bold;
        }

        .btn-submit:hover {
            background: #219150;
        }

        .back-link {
            display: inline-block;
            margin-top: 15px;
            color: #3498db;
            text-decoration: none;
        }

        .back-link:hover {
            text-decoration: underline;
        }
    </style>
</head>
<body>

<div class="header">
    <h1>Admin Profile Management</h1>
</div>

<div class="container">
    <h2><%= isEdit ? "Edit Administrator Details" : "Add Administrator Details" %></h2>

    <form action="AdminServlet.do" method="post">

        <input type="hidden" name="action" value="<%= isEdit ? "update" : "add" %>">
        <% if (isEdit) { %>
            <input type="hidden" name="id" value="<%= admin.getId() %>">
        <% } %>

        <div class="form-group">
            <label>Full Name</label>
            <input type="text" name="fullname" value="<%= isEdit ? admin.getFullname() : "" %>" required>
        </div>

        <div class="form-group">
            <label>ID Number</label>
            <input type="text" name="idno" value="<%= isEdit ? admin.getIdno() : "" %>" required>
        </div>

        <div class="form-group">
            <label>Email Address</label>
            <input type="email" name="email" value="<%= isEdit ? admin.getEmail() : "" %>" required>
        </div>

        <div class="form-group">
            <label>Phone Number</label>
            <input type="text" name="phoneNumber" value="<%= isEdit ? admin.getPhoneNumber() : "" %>" required>
        </div>

        <div class="form-group">
            <label>Staff Number</label>
            <input type="text" name="staffno" value="<%= isEdit ? admin.getStaffno() : "" %>" <%= isEdit ? "readonly" : "required" %>>
        </div>

        <div class="form-group">
            <label><%= isEdit ? "New Password" : "Password" %></label>
            <input type="password" name="password" <%= isEdit ? "placeholder=\"Leave blank to keep current password\"" : "required" %>>
        </div>

        <button type="submit" class="btn-submit"><%= isEdit ? "Update Administrator" : "Add Administrator" %></button>

    </form>

    <a href="AdminServlet.do?action=list" class="back-link">&larr; Back to Manage Admin</a>
</div>

    <script src="js/aqua-effects.js"></script>
</body>
</html>
