<%@page import="java.text.SimpleDateFormat"%>
<%@page import="java.util.List"%>
<%@page import="za.ac.tut.entities.Complaint"%>

<%
    String role = (String) session.getAttribute("role");
    if (!"Admin".equals(role) && !"Student".equals(role)) {
        response.sendRedirect("login.jsp");
        return;
    }

    List<Complaint> complaints = (List<Complaint>) request.getAttribute("complaints");
    String error = (String) request.getAttribute("error");
    boolean isAdmin = "Admin".equals(role);
    boolean showSubmittedBy = "Admin".equals(role) || "Student".equals(role);
    String dashboardLink = "Admin".equals(role) ? "admin_dashboard.jsp" : "student_dashboard.jsp";
    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
%>
<%!
    private String displayStatus(String status) {
        if ("COMPLETE".equals(status)) {
            return "Complete";
        }
        if ("IN_PROGRESS".equals(status)) {
            return "In Progress";
        }
        if ("RESOLVED".equals(status)) {
            return "Resolved";
        }
        return "Incomplete";
    }
%>

<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title>Complaints</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 0; background: #f4f6f9; }
        .header { background: #2c3e50; color: white; padding: 20px; text-align: center; }
        .container { width: 95%; margin: 30px auto; background: white; padding: 20px; border-radius: 10px; box-shadow: 0 0 10px #ccc; }
        .btn { display: inline-block; padding: 10px 15px; margin: 0 8px 15px 0; color: white; text-decoration: none; border-radius: 5px; font-weight: bold; }
        .add { background: #3498db; }
        .back { background: #2c3e50; }
        table { width: 100%; border-collapse: collapse; }
        th { background: #34495e; color: white; padding: 10px; }
        td { padding: 10px; text-align: center; border-bottom: 1px solid #ddd; }
        .empty { text-align: center; color: #777; padding: 25px; font-weight: bold; }
        .error { background: #fdecea; color: #922b21; padding: 12px; border-radius: 5px; margin-bottom: 15px; font-weight: bold; text-align: center; }
    </style>
</head>
<body>
<div class="header">
    <h1>Complaints</h1>
</div>

<div class="container">
    <a class="btn add" href="ComplaintServlet.do?action=add">Lodge Complaint</a>
    <a class="btn back" href="<%= dashboardLink %>">Back to Dashboard</a>

    <% if (error != null) { %>
        <div class="error"><%= error %></div>
    <% } %>

    <table>
        <tr>
            <th>ID</th>
            <% if (showSubmittedBy) { %>
                <th>Submitted By</th>
            <% } %>
            <th>Tank</th>
            <th>Type</th>
            <th>Description</th>
            <th>Status</th>
            <th>Technician</th>
            <th>Date</th>
        </tr>

        <% if (complaints != null && !complaints.isEmpty()) {
            for (Complaint complaint : complaints) {
        %>
        <tr>
            <td><%= complaint.getId() %></td>
            <% if (showSubmittedBy) { %>
                <td><%= complaint.getSubmittedBy() != null ? complaint.getSubmittedBy().getFullname() : "N/A" %></td>
            <% } %>
            <td><%= complaint.getTank() != null ? complaint.getTank().getTankName() : "N/A" %></td>
            <td><%= complaint.getComplaintType() %></td>
            <td><%= complaint.getDescription() %></td>
            <td><%= displayStatus(complaint.getStatus()) %></td>
            <td><%= complaint.getTechnician() != null ? complaint.getTechnician().getFullname() : "Unassigned" %></td>
            <td><%= complaint.getCreatedDate() != null ? dateFormat.format(complaint.getCreatedDate()) : "N/A" %></td>
        </tr>
        <%
            }
        } else {
        %>
        <tr>
            <td colspan="<%= showSubmittedBy ? 8 : 7 %>" class="empty">No complaints found.</td>
        </tr>
        <% } %>
    </table>
</div>

<script src="js/aqua-effects.js"></script>
</body>
</html>
