<%@page import="java.util.List"%>
<%@page import="za.ac.tut.entities.Tank"%>

<%!
    private String h(Object value) {
        if (value == null) {
            return "";
        }
        return String.valueOf(value)
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
%>

<%
    if (session.getAttribute("role") == null ||
        !"Student".equals(session.getAttribute("role"))) {
        response.sendRedirect("login.jsp");
        return;
    }

    List<Tank> tanks = (List<Tank>) request.getAttribute("tanks");
    String selectedTankId = (String) request.getAttribute("selectedTankId");
    String question = (String) request.getAttribute("question");
    String answer = (String) request.getAttribute("answer");
    if (selectedTankId == null || selectedTankId.trim().isEmpty()) {
        selectedTankId = tanks != null && !tanks.isEmpty() ? String.valueOf(tanks.get(0).getId()) : "all";
    }
%>

<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title>Tank Assistant</title>

    <style>
        body {
            margin: 0;
            font-family: Arial, sans-serif;
        }

        .assistant-shell {
            width: min(920px, calc(100vw - 32px));
            margin: 34px auto;
            display: grid;
            gap: 18px;
        }

        .assistant-panel {
            background: rgba(255,255,255,0.9);
            border: 1px solid rgba(255,255,255,0.74);
            border-radius: 18px;
            box-shadow: 0 24px 70px rgba(8, 37, 60, 0.22);
            padding: 24px;
            backdrop-filter: blur(18px);
        }

        .assistant-topbar {
            display: flex;
            justify-content: space-between;
            gap: 12px;
            align-items: center;
            margin-bottom: 16px;
            flex-wrap: wrap;
        }

        .question-form {
            display: grid;
            gap: 12px;
        }

        .question-row {
            display: grid;
            grid-template-columns: minmax(180px, 250px) 1fr;
            gap: 12px;
        }

        textarea {
            min-height: 96px;
            resize: vertical;
            padding: 14px;
            font-family: inherit;
            font-size: 15px;
        }

        select {
            padding: 12px;
            min-height: 48px;
        }

        .ask-button {
            width: fit-content;
            padding: 12px 22px;
            font-weight: bold;
        }

        .answer-box {
            white-space: pre-wrap;
            line-height: 1.6;
            background: rgba(255,255,255,0.86);
            border: 1px solid rgba(77, 215, 255, 0.24);
            border-radius: 18px;
            padding: 20px;
            color: #102235;
            min-height: 170px;
            box-shadow: 0 12px 28px rgba(8, 37, 60, 0.10);
        }

        .hint-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(210px, 1fr));
            gap: 10px;
            margin-top: 14px;
        }

        .hint {
            border: 0;
            padding: 10px 12px;
            background: rgba(232, 248, 255, 0.88);
            border-radius: 12px;
            color: #25455f;
            font-size: 13px;
            text-align: left;
            cursor: pointer;
        }

        @media (max-width: 680px) {
            .question-row {
                grid-template-columns: 1fr;
            }
        }
    </style>
</head>

<body>
<div class="header">
    <h1>Tank Assistant</h1>
</div>

<div class="assistant-shell">
    <div class="assistant-panel">
        <div class="assistant-topbar">
            <a href="student_dashboard.jsp" class="back-btn">&larr; Back to Dashboard</a>
        </div>

        <h2>Ask About Your Tank</h2>

        <form class="question-form" action="TankAssistantServlet.do" method="post">
            <div class="question-row">
                <select name="tankId">
                    <option value="last">Use selected tank</option>
                    <% if (tanks != null && tanks.size() > 1) { %>
                        <option value="all" <%= "all".equals(selectedTankId) ? "selected" : "" %>>All tanks</option>
                    <% } %>
                    <% if (tanks != null) {
                        for (Tank tank : tanks) {
                            String idText = String.valueOf(tank.getId());
                    %>
                        <option value="<%= tank.getId() %>" <%= idText.equals(selectedTankId) ? "selected" : "" %>>
                            <%= h(tank.getTankName()) %> - <%= h(tank.getLocation()) %>
                        </option>
                    <%
                        }
                    } %>
                </select>

                <textarea id="question" name="question" placeholder="Ask about the level, quality, availability, or history."><%= h(question) %></textarea>
            </div>

            <button class="ask-button" type="submit">Ask Assistant</button>
        </form>

        <div class="hint-grid">
            <button class="hint" type="button" data-question="How full is the tank now?">How full is the tank now?</button>
            <button class="hint" type="button" data-question="Is the water safe to use?">Is the water safe to use?</button>
            <button class="hint" type="button" data-question="When was the tank last full or empty?">When was the tank last full or empty?</button>
        </div>
    </div>

    <div class="assistant-panel">
        <h2>Answer</h2>
        <div class="answer-box"><%= answer == null ? "Ask a question and the answer will appear here." : h(answer) %></div>
    </div>
</div>

<script>
    var questionBox = document.getElementById('question');
    var hints = document.querySelectorAll('.hint[data-question]');
    for (var i = 0; i < hints.length; i++) {
        hints[i].addEventListener('click', function () {
            questionBox.value = this.getAttribute('data-question');
            questionBox.focus();
        });
    }
</script>

    <script src="js/aqua-effects.js"></script>
</body>
</html>
