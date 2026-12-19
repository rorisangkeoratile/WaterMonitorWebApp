<%@page import="java.util.List"%>
<%@page import="za.ac.tut.entities.Tank"%>

<%
    String role = (String) session.getAttribute("role");
    if (!"Admin".equals(role) && !"Student".equals(role)) {
        response.sendRedirect("login.jsp");
        return;
    }

    List<Tank> tanks = (List<Tank>) request.getAttribute("tanks");
    String error = (String) request.getAttribute("error");
    String dashboardLink = "Admin".equals(role) ? "admin_dashboard.jsp" : "student_dashboard.jsp";
%>

<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title>Lodge Complaint</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 0; background: #f4f6f9; }
        .header { background: #2c3e50; color: white; padding: 20px; text-align: center; }
        .form-box { width: 480px; margin: 40px auto; background: white; padding: 25px; border-radius: 10px; box-shadow: 0 0 10px #ccc; }
        label { font-weight: bold; display: block; margin-top: 12px; }
        input, select, textarea { width: 100%; padding: 8px; margin-top: 8px; box-sizing: border-box; }
        textarea { min-height: 130px; resize: vertical; }
        button { width: 100%; padding: 10px; margin-top: 15px; border: none; border-radius: 5px; background: #3498db; color: white; font-weight: bold; cursor: pointer; }
        button:hover { background: #2980b9; }
        a { display: block; text-align: center; margin-top: 12px; text-decoration: none; }
        .error { color: #c0392b; text-align: center; font-weight: bold; margin-bottom: 12px; }
    </style>
</head>
<body>
<div class="header">
    <h1>Lodge Complaint</h1>
</div>

<div class="form-box">
    <% if (error != null) { %>
        <div class="error"><%= error %></div>
    <% } %>

    <form action="ComplaintServlet.do" method="post">
        <input type="hidden" name="action" value="add">

        <label>Tank</label>
        <select name="tankId" required>
            <option value="" selected disabled>Select tank</option>
            <%
                if (tanks != null) {
                    for (Tank tank : tanks) {
            %>
                <option value="<%= tank.getId() %>"><%= tank.getTankName() %> - <%= tank.getLocation() %></option>
            <%
                    }
                }
            %>
        </select>

        <label>Complaint Type</label>
        <select name="complaintType" required>
            <option value="" selected disabled>Select type</option>
            <option value="Water Quality">Water Quality</option>
            <option value="Water Level">Water Level</option>
            <option value="Tank Leak">Tank Leak</option>
            <option value="Sensor Issue">Sensor Issue</option>
            <option value="Other">Other</option>
        </select>

        <label>Description</label>
        <textarea name="description" required></textarea>

        <button type="submit">Submit Complaint</button>
    </form>

    <a href="ComplaintServlet.do?action=list">View My Complaints</a>
    <a href="<%= dashboardLink %>">Back to Dashboard</a>
</div>

<script src="js/aqua-effects.js"></script>
</body>
</html>
