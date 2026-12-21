<%@page import="java.text.SimpleDateFormat"%>
<%@page import="java.util.List"%>
<%@page import="za.ac.tut.entities.Complaint"%>
<%@page import="za.ac.tut.entities.Technician"%>

<%
    String role = (String) session.getAttribute("role");
    if (!"Technician".equals(role)) {
        response.sendRedirect("login.jsp");
        return;
    }

    Technician tech = (Technician) session.getAttribute("user");
    List<Complaint> complaints = (List<Complaint>) request.getAttribute("complaints");
    String error = (String) request.getAttribute("error");
    String message = (String) request.getAttribute("message");
    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
%>

<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title>Complaints</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 0; background: #f4f6f9; }
        .header { background: #2c3e50; color: white; padding: 20px; text-align: center; }
        .container { width: 96%; margin: 30px auto; background: white; padding: 20px; border-radius: 10px; box-shadow: 0 0 10px #ccc; }
        .btn, button { display: inline-block; padding: 9px 12px; color: white; text-decoration: none; border: none; border-radius: 5px; font-weight: bold; cursor: pointer; }
        .back { background: #2c3e50; margin-bottom: 15px; }
        .update { background: #3498db; }
        .resolve { background: #1f8f78; }
        select { padding: 8px; min-width: 135px; }
        table { width: 100%; border-collapse: collapse; }
        th { background: #34495e; color: white; padding: 10px; }
        td { padding: 10px; text-align: center; border-bottom: 1px solid #ddd; }
        form { margin: 4px 0; }
        .empty { text-align: center; color: #777; padding: 25px; font-weight: bold; }
        .error { background: #fdecea; color: #922b21; padding: 12px; border-radius: 5px; margin-bottom: 15px; font-weight: bold; text-align: center; }
        .message { background: #eaf7ef; color: #1e6b3f; padding: 12px; border-radius: 5px; margin-bottom: 15px; font-weight: bold; text-align: center; }
    </style>
</head>
<body>
<div class="header">
    <h1>Complaints</h1>
</div>

<div class="container">
    <a class="btn back" href="technician_dashboard.jsp">Back to Dashboard</a>

    <% if (error != null) { %>
        <div class="error"><%= error %></div>
    <% } %>
    <% if (message != null) { %>
        <div class="message"><%= message %></div>
    <% } %>

    <table>
        <tr>
            <th>ID</th>
            <th>Tank</th>
            <th>Submitted By</th>
            <th>Type</th>
            <th>Description</th>
            <th>Status</th>
            <th>Date</th>
            <th>Action</th>
        </tr>

        <% if (complaints != null && !complaints.isEmpty()) {
            for (Complaint complaint : complaints) {
        %>
        <tr>
            <td><%= complaint.getId() %></td>
            <td><%= complaint.getTank() != null ? complaint.getTank().getTankName() : "N/A" %></td>
            <td><%= complaint.getSubmittedBy() != null ? complaint.getSubmittedBy().getFullname() : "N/A" %></td>
            <td><%= complaint.getComplaintType() %></td>
            <td><%= complaint.getDescription() %></td>
            <td>
                <form action="ComplaintServlet.do" method="post">
                    <input type="hidden" name="action" value="updateStatus">
                    <input type="hidden" name="id" value="<%= complaint.getId() %>">
                    <select name="status">
                        <option value="<%= Complaint.STATUS_COMPLETE %>" <%= Complaint.STATUS_COMPLETE.equals(complaint.getStatus()) ? "selected" : "" %>>Complete</option>
                        <option value="<%= Complaint.STATUS_IN_PROGRESS %>" <%= Complaint.STATUS_IN_PROGRESS.equals(complaint.getStatus()) ? "selected" : "" %>>In Progress</option>
                        <option value="<%= Complaint.STATUS_INCOMPLETE %>" <%= (Complaint.STATUS_INCOMPLETE.equals(complaint.getStatus()) || Complaint.STATUS_OPEN.equals(complaint.getStatus())) ? "selected" : "" %>>Incomplete</option>
                    </select>
                    <button class="update" type="submit">Update</button>
                </form>
            </td>
            <td><%= complaint.getCreatedDate() != null ? dateFormat.format(complaint.getCreatedDate()) : "N/A" %></td>
            <td>
                <form action="ComplaintServlet.do" method="post">
                    <input type="hidden" name="action" value="resolve">
                    <input type="hidden" name="id" value="<%= complaint.getId() %>">
                    <button class="resolve" type="submit">Resolved</button>
                </form>
            </td>
        </tr>
        <%
            }
        } else {
        %>
        <tr>
            <td colspan="8" class="empty">No open complaints found.</td>
        </tr>
        <% } %>
    </table>
</div>

<script src="js/aqua-effects.js"></script>
</body>
</html>
