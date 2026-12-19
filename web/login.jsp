<!DOCTYPE html>
<%
    String selectedRole = (String) request.getAttribute("selectedRole");
        if (selectedRole == null) {
                selectedRole = request.getParameter("role");
                                }
    String studentError = (String) request.getAttribute("studentError");
    String adminError = (String) request.getAttribute("adminError");
    String technicianError = (String) request.getAttribute("technicianError");
%>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title>Water Monitor System</title>

    <style>
        body {
            font-family: Arial, sans-serif;
            background: #f4f7fa;
            display: flex;
            justify-content: center;
            align-items: center;
            height: 100vh;
        }

        .container {
            background: white;
            padding: 30px;
            width: 350px;
            border-radius: 10px;
            box-shadow: 0 4px 15px rgba(0,0,0,0.1);
        }

        h1 {
            text-align: center;
            margin-bottom: 5px;
        }

        h3 {
            text-align: center;
            margin-bottom: 20px;
            color: #666;
        }

        label {
            font-weight: bold;
        }

        input[type="text"],
        input[type="password"] {
            width: 100%;
            padding: 8px;
            margin-top: 5px;
            margin-bottom: 15px;
            border-radius: 5px;
            border: 1px solid #ccc;
        }

        .password-row {
            display: flex;
            gap: 8px;
            margin-bottom: 15px;
        }

        .password-row input {
            margin-bottom: 0;
        }

        .toggle-password {
            width: auto;
            padding: 8px 10px;
            font-size: 13px;
            white-space: nowrap;
            background: #2c3e50;
        }

        .toggle-password:hover {
            background: #1f2d3a;
        }

        .login-error {
            color: #e74c3c;
            font-weight: bold;
            font-size: 13px;
            margin: -5px 0 15px;
            text-align: center;
        }

        .recovery-buttons {
            display: flex;
            gap: 8px;
            margin-top: 12px;
        }

        .recovery-buttons button {
            background: #2c3e50;
            font-size: 13px;
            padding: 9px;
        }

        .recovery-buttons button:hover {
            background: #1f2d3a;
        }

        .radio-group {
            text-align: center;
            margin-bottom: 20px;
        }

        button {
            width: 100%;
            padding: 10px;
            background: #007BFF;
            color: white;
            border: none;
            border-radius: 5px;
            font-size: 16px;
            cursor: pointer;
        }

        button:hover {
            background: #0056b3;
        }
    </style>

    <script>
        function toggleFields() {
    var selected = document.querySelector('input[name="role"]:checked');
    if (!selected) {
        return;
    }
    var role = selected.value;
     
    // Hide all first
    document.getElementById("studentFields").style.display = "none";
    document.getElementById("adminFields").style.display = "none";
    document.getElementById("techFields").style.display = "none";
    document.getElementById("student_number").required = false;
    document.getElementById("student_password").required = false;
    document.getElementById("staff_number").required = false;
    document.getElementById("admin_password").required = false;
    document.getElementById("technician_id").required = false;
    document.getElementById("tech_password").required = false;

    // Show selected and set requirements
    if (role === "student") {
        document.getElementById("studentFields").style.display = "block";
        document.getElementById("student_number").required = true;
        document.getElementById("student_password").required = true;
    } else if (role === "admin") {
        document.getElementById("adminFields").style.display = "block";
        document.getElementById("staff_number").required = true;
        document.getElementById("admin_password").required = true;
    } else if (role === "technician") {
        document.getElementById("techFields").style.display = "block";
        document.getElementById("technician_id").required = true;
        document.getElementById("tech_password").required = true;
    }
}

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

        function selectedRoleOrAlert() {
            var selected = document.querySelector('input[name="role"]:checked');
            if (!selected) {
                alert("Please select Student, Admin, or Technician first.");
                return null;
            }
            return selected.value;
        }

        function goToRecovery(type) {
            var role = selectedRoleOrAlert();
            if (!role) {
                return;
            }

            if (type === "password") {
                window.location.href = "ForgotPasswordServlet.do?role=" + role;
            } else {
                window.location.href = "ForgotIdentifierServlet.do?role=" + role;
            }
        }

        window.onload = function() {
            toggleFields();
        };
    </script>
</head>

<body>

<div class="container">

    <h1>Water Monitor</h1>
    <h3>System Login</h3>

    <form action="LoginServlet.do" method="POST">

        <!-- Update the radio-group -->
<div class="radio-group">
    <input type="radio" name="role" value="student" onclick="toggleFields()" <%= "student".equals(selectedRole) ? "checked" : "" %> required> Student
    <input type="radio" name="role" value="admin" onclick="toggleFields()" <%= "admin".equals(selectedRole) ? "checked" : "" %> required> Admin
    <input type="radio" name="role" value="technician" onclick="toggleFields()" <%= "technician".equals(selectedRole) ? "checked" : "" %> required> Technician
</div>

            <!-- Add Technician Fields -->
            <div id="techFields" style="display:none;">
                <label>Technician ID</label>
                <input type="text" id="technician_id" name="technician_id">

                <label>Password</label>
                <div class="password-row">
                    <input type="password" id="tech_password" name="tech_password">
                    <button type="button" class="toggle-password" onclick="togglePassword('tech_password', this)">Show</button>
                </div>
                <% if (technicianError != null) { %>
                    <div class="login-error"><%= technicianError %></div>
                <% } %>
            </div>

        <!-- Student Fields -->
        <div id="studentFields" style="display:none;">
            <label>Student Number</label>
            <input type="text" id="student_number" name="student_number">

            <label>Password</label>
            <div class="password-row">
                <input type="password" id="student_password" name="student_password">
                <button type="button" class="toggle-password" onclick="togglePassword('student_password', this)">Show</button>
            </div>
            <% if (studentError != null) { %>
                <div class="login-error"><%= studentError %></div>
            <% } %>
        </div>

        <!-- Admin Fields -->
        <div id="adminFields" style="display:none;">
            <label>Admin Key</label>
            <input type="text" id="staff_number" name="staff_number">

            <label>Password</label>
            <div class="password-row">
                <input type="password" id="admin_password" name="admin_password">
                <button type="button" class="toggle-password" onclick="togglePassword('admin_password', this)">Show</button>
            </div>
            <% if (adminError != null) { %>
                <div class="login-error"><%= adminError %></div>
            <% } %>
        </div>

        <button type="submit">Login</button>

        <div class="recovery-buttons">
            <button type="button" onclick="goToRecovery('password')">Forgot Password</button>
            <button type="button" onclick="goToRecovery('identifier')">Forgot ID/Key</button>
        </div>

    </form>

</div>

    <script src="js/aqua-effects.js"></script>
</body>
</html>
