<%@page import="za.ac.tut.entities.Tank"%>

<%
    if (session.getAttribute("role") == null ||
        !"Technician".equals(session.getAttribute("role"))) {
        response.sendRedirect("login.jsp");
        return;
    }

    Tank tank = (Tank) request.getAttribute("tank");
    if (tank == null) {
        response.sendRedirect("StudentTanksServlet.do");
        return;
    }
%>

<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title>Edit Tank</title>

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

        .form-box {
            width: min(460px, calc(100vw - 32px));
            margin: 40px auto;
            background: white;
            padding: 25px;
            border-radius: 10px;
            box-shadow: 0px 0px 10px #ccc;
        }

        label {
            display: block;
            margin-top: 12px;
            font-weight: bold;
        }

        input {
            width: 100%;
            padding: 10px;
            margin-top: 6px;
        }

        button {
            width: 100%;
            padding: 12px;
            margin-top: 18px;
        }

        .back-link {
            display: inline-block;
            margin-top: 14px;
            text-decoration: none;
        }
    </style>
</head>

<body>
<div class="header">
    <h1>Edit Tank</h1>
</div>

<div class="form-box">
    <form action="UpdateTankServlet.do" method="post">
        <input type="hidden" name="tankId" value="<%= tank.getId() %>">

        <label>Tank Name</label>
        <input type="text" name="tankName" value="<%= tank.getTankName() %>" required>

        <label>Capacity</label>
        <input type="number" step="0.01" name="capacity" value="<%= tank.getCapacity() %>" required>

        <label>Location</label>
        <input type="text" name="location" value="<%= tank.getLocation() %>" required>

        <button type="submit">Save Tank</button>
    </form>

    <a href="StudentTanksServlet.do" class="back-link">&larr; Back to Tanks</a>
</div>

    <script src="js/aqua-effects.js"></script>
</body>
</html>
