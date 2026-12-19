<%@page import="za.ac.tut.entities.Student"%>

<%
    if (session.getAttribute("role") == null ||
        !"Admin".equals(session.getAttribute("role"))) {
        response.sendRedirect("login.jsp");
        return;
    }

    Student s = (Student) request.getAttribute("student");
    boolean isEdit = (s != null);
    String error = (String) request.getAttribute("error");
%>

<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title><%= isEdit ? "Edit Student" : "Add Student" %></title>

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

        input,
        select {
            width: 100%;
            padding: 8px;
            margin: 8px 0;
        }

        .password-row {
            display: flex;
            gap: 8px;
            margin: 8px 0;
        }

        .password-row input {
            margin: 0;
            flex: 1;
        }

        .toggle-password {
            width: auto;
            padding: 8px 12px;
            background: #2c3e50;
            white-space: nowrap;
        }

        .toggle-password:hover {
            background: #1f2d3a;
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

        .error-message {
            color: #c0392b;
            margin-bottom: 12px;
            text-align: center;
        }
    </style>
</head>

<body>
<script>
    function togglePassword(inputId, button) {
        var input = document.getElementById(inputId);
        if (input.type === "password") {
            input.type = "text";
            button.innerHTML = "Hide";
        } else {
            input.type = "password";
            button.innerHTML = "Show";
        }
    }
</script>

<div class="header">
    <h1>Student Form</h1>
</div>

<div class="form-box">

<% if (error != null) { %>
    <div class="error-message"><%= error %></div>
<% } %>

<form action="StudentServlet.do" method="post" autocomplete="off">

    <input type="hidden" name="action" value="<%= isEdit ? "update" : "add" %>">

    <% if (isEdit) { %>
        <input type="hidden" name="id" value="<%= s.getId() %>">
    <% } %>

    Full Name:
    <input type="text" name="fullname"
           value="<%= isEdit ? s.getFullname() : "" %>" required autocomplete="off">

    ID Number (13 digits):
    <input type="text" name="idno"
           value="<%= isEdit ? s.getIdno() : "" %>"
           pattern="[0-9]{13}" maxlength="13" inputmode="numeric"
           title="ID Number must be exactly 13 digits" required autocomplete="off">

    Email:
    <input type="email" name="email"
           value="<%= isEdit ? s.getEmail() : "" %>" required autocomplete="off">

    Phone:
    <input type="text" name="phoneNumber"
           value="<%= isEdit ? s.getPhoneNumber() : "" %>" required autocomplete="off">

    Student No:
    <input type="text" name="studentNo"
           value="<%= isEdit ? s.getStudentNo() : "" %>" required autocomplete="off">

    <%= isEdit ? "New Password:" : "Password:" %>
    <div class="password-row">
        <input type="password" id="student_password" name="studentPassword" autocomplete="new-password" <%= isEdit ? "placeholder=\"Leave blank to keep current password\"" : "required" %>>
        <button type="button" class="toggle-password" onclick="togglePassword('student_password', this)">Show</button>
    </div>

    Enrolled:
    <select name="isEnrolled" required>
        <option value="" <%= isEdit ? "" : "selected" %> disabled>Select enrollment status</option>
        <option value="true" <%= isEdit && Boolean.TRUE.equals(s.getIsEnrolled()) ? "selected" : "" %>>Enrolled</option>
        <option value="false" <%= isEdit && Boolean.FALSE.equals(s.getIsEnrolled()) ? "selected" : "" %>>Not Enrolled</option>
    </select>

    <button type="submit">
        <%= isEdit ? "Update Student" : "Add Student" %>
    </button>

</form>

<a href="StudentServlet.do?action=list">Back to List</a>

</div>

    <script src="js/aqua-effects.js"></script>
</body>
</html>
