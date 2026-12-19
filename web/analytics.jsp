<%@page import="java.text.SimpleDateFormat"%>
<%@page import="java.util.List"%>
<%@page import="za.ac.tut.bl.AnalyticsResult"%>
<%@page import="za.ac.tut.entities.History"%>
<%@page import="za.ac.tut.entities.Prediction"%>
<%@page import="za.ac.tut.entities.Sensor"%>
<%@page import="za.ac.tut.entities.Tank"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    if (session.getAttribute("role") == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    String role = (String) session.getAttribute("role");
    String backLink = "Admin".equals(role) ? "TankServlet.do?action=list" : "StudentTanksServlet.do";
    AnalyticsResult analytics = (AnalyticsResult) request.getAttribute("analytics");
    String error = (String) request.getAttribute("error");
    String reportMessage = (String) request.getAttribute("reportMessage");
    String reportError = (String) request.getAttribute("reportError");

    Tank tank = analytics != null ? analytics.getTank() : null;
    Sensor reading = analytics != null ? analytics.getLatestReading() : null;
    History history = analytics != null ? analytics.getHistory() : null;
    Prediction prediction = analytics != null ? analytics.getPrediction() : null;

    SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    Double currentDistance = analytics != null && analytics.getCurrentDistance() != null ? analytics.getCurrentDistance() : 0.0;
    Double emptyDistance = analytics != null && analytics.getEmptyDistance() != null ? analytics.getEmptyDistance() : 55.0;
    Double rate = history != null && history.getHourlyDepletionRate() != null ? history.getHourlyDepletionRate() : 0.0;
    Double hoursRemaining = analytics != null && analytics.getHoursRemaining() != null ? analytics.getHoursRemaining() : null;
    String confidence = prediction != null && prediction.getConfidenceLevel() != null ? prediction.getConfidenceLevel() : "N/A";
    String calculatedAt = history != null && history.getCalcDate() != null ? fmt.format(history.getCalcDate()) : "N/A";
    String predictedAt = prediction != null && prediction.getPredictedForTime() != null ? fmt.format(prediction.getPredictedForTime()) : "N/A";
    String message = analytics != null ? analytics.getMessage() : null;
    boolean hasPrediction = prediction != null && hoursRemaining != null;
    List<Sensor> recentReadings = analytics != null ? analytics.getRecentReadings() : null;

    double currentLevel = waterLevelPercent(currentDistance);
    StringBuilder chartLabels = new StringBuilder("[");
    StringBuilder chartLevels = new StringBuilder("[");
    StringBuilder chartStatuses = new StringBuilder("[");

    if (recentReadings != null && !recentReadings.isEmpty()) {
        for (int i = 0; i < recentReadings.size(); i++) {
            Sensor point = recentReadings.get(i);
            if (i > 0) {
                chartLabels.append(",");
                chartLevels.append(",");
                chartStatuses.append(",");
            }
            String pointTime = point.getReadingTime() != null ? fmt.format(point.getReadingTime()) : "Reading " + (i + 1);
            chartLabels.append("'").append(jsEscape(pointTime)).append("'");
            chartLevels.append(String.format(java.util.Locale.US, "%.2f", waterLevelPercent(point.getDistance())));
            chartStatuses.append("'").append(jsEscape(point.getStatus() != null ? point.getStatus() : "N/A")).append("'");
        }
    } else {
        chartLabels.append("'Current'");
        chartLevels.append(String.format(java.util.Locale.US, "%.2f", currentLevel));
        chartStatuses.append("'N/A'");
    }

    if (hasPrediction) {
        chartLabels.append(",'").append(jsEscape(predictedAt)).append("'");
        chartLevels.append(",0");
        chartStatuses.append(",'Predicted empty'");
    }

    chartLabels.append("]");
    chartLevels.append("]");
    chartStatuses.append("]");
%>
<%!
    private double waterLevelPercent(Double distance) {
        if (distance == null) {
            return 0;
        }
        double percent;
        if (distance <= 20.0) {
            percent = 100;
        } else if (distance <= 30.0) {
            percent = 100 - ((distance - 20.0) / 10.0 * 20.0);
        } else if (distance <= 40.0) {
            percent = 80 - ((distance - 30.0) / 10.0 * 60.0);
        } else if (distance <= 45.0) {
            percent = 20 - ((distance - 40.0) / 5.0 * 15.0);
        } else if (distance <= 55.0) {
            percent = 5 - ((distance - 45.0) / 10.0 * 5.0);
        } else {
            percent = 0;
        }
        if (percent < 0) percent = 0;
        if (percent > 100) percent = 100;
        return percent;
    }

    private String jsEscape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("'", "\\'").replace("\r", "\\r").replace("\n", "\\n");
    }
%>
<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title>Tank Analytics</title>
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
    <style>
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            margin: 0;
            background: #f0f2f5;
            color: #2c3e50;
        }

        .header {
            background: #2980b9;
            color: white;
            padding: 15px;
            text-align: center;
            box-shadow: 0 2px 5px rgba(0,0,0,0.1);
        }

        .container {
            width: 90%;
            max-width: 1000px;
            margin: 30px auto;
            background: white;
            padding: 25px;
            border-radius: 12px;
            box-shadow: 0 4px 20px rgba(0,0,0,0.08);
        }

        .back-link {
            display: inline-block;
            margin-bottom: 20px;
            text-decoration: none;
            color: #2980b9;
            font-weight: bold;
        }

        .summary {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(190px, 1fr));
            gap: 14px;
            margin: 20px 0;
        }

        .metric {
            border: 1px solid #e5edf3;
            border-radius: 8px;
            padding: 14px;
            background: #fbfdff;
        }

        .metric span {
            display: block;
            color: #6b7c88;
            font-size: 13px;
            margin-bottom: 6px;
        }

        .metric strong {
            font-size: 20px;
        }

        .notice {
            padding: 14px;
            background: #fff8e1;
            border: 1px solid #f1d27a;
            border-radius: 8px;
            color: #7a5b00;
            margin: 16px 0;
        }

        .notice.success {
            background: #eafaf4;
            border-color: #7bd7b7;
            color: #12624d;
        }

        .actions {
            display: flex;
            gap: 10px;
            flex-wrap: wrap;
            margin: 18px 0;
        }

        .action-button {
            border: none;
            border-radius: 6px;
            background: #1f8f78;
            color: white;
            padding: 10px 14px;
            font-weight: bold;
            cursor: pointer;
        }

        .action-button:hover {
            background: #176f5d;
        }

        .chart-wrap {
            height: 380px;
            margin-top: 20px;
        }
    </style>
</head>
<body>
<div class="header">
    <h1>Tank Analytics</h1>
</div>

<div class="container">
    <a class="back-link" href="<%= backLink %>">&larr; Back to Tanks</a>

    <% if (error != null) { %>
        <div class="notice"><%= error %></div>
    <% } else if (tank != null) { %>
        <h2><%= tank.getTankName() %></h2>
        <p><%= tank.getLocation() %> | Viewed as <%= role %></p>

        <% if (message != null) { %>
            <div class="notice"><%= message %></div>
        <% } %>
        <% if (reportMessage != null) { %>
            <div class="notice success"><%= reportMessage %></div>
        <% } %>
        <% if (reportError != null) { %>
            <div class="notice"><%= reportError %></div>
        <% } %>

        <div class="actions">
            <form action="DownloadAnalyticsReportServlet.do" method="post">
                <input type="hidden" name="tankId" value="<%= tank.getId() %>">
                <button class="action-button" type="submit">Download Analytics Report</button>
            </form>
        </div>

        <div class="summary">
            <div class="metric">
                <span>Current Water Level</span>
                <strong><%= String.format("%.0f%%", currentLevel) %></strong>
            </div>
            <div class="metric">
                <span>Hourly Drop</span>
                <strong><%= String.format("%.2f cm/hr", rate) %></strong>
            </div>
            <div class="metric">
                <span>Estimated Time Left</span>
                <strong><%= hoursRemaining != null ? String.format("%.1f hrs", hoursRemaining) : "N/A" %></strong>
            </div>
            <div class="metric">
                <span>Confidence</span>
                <strong><%= confidence %></strong>
            </div>
        </div>

        <div class="summary">
            <div class="metric">
                <span>Latest Reading</span>
                <strong><%= reading != null && reading.getReadingTime() != null ? fmt.format(reading.getReadingTime()) : "0" %></strong>
            </div>
            <div class="metric">
                <span>Calculated At</span>
                <strong><%= calculatedAt %></strong>
            </div>
            <div class="metric">
                <span>Predicted Empty Time</span>
                <strong><%= predictedAt %></strong>
            </div>
            <div class="metric">
                <span>Samples Used</span>
                <strong><%= analytics != null && analytics.getSampleCount() != null ? analytics.getSampleCount() : 0 %></strong>
            </div>
        </div>

        <div class="chart-wrap">
            <canvas id="predictionChart"></canvas>
        </div>

        <script>
            var chartElement = document.getElementById('predictionChart');
            if (chartElement && window.Chart) {
                new Chart(chartElement.getContext('2d'), {
                    type: 'line',
                    data: {
                        labels: <%= chartLabels.toString() %>,
                        datasets: [{
                            label: 'Water level (%)',
                            data: <%= chartLevels.toString() %>,
                            borderColor: '#1f8f78',
                            backgroundColor: 'rgba(31, 143, 120, 0.12)',
                            borderWidth: 3,
                            pointRadius: 5,
                            fill: true,
                            tension: 0.25
                        }, {
                            label: 'Raised level',
                            data: Array(<%= chartLabels.toString() %>.length).fill(80),
                            borderColor: '#27ae60',
                            borderDash: [5, 5],
                            borderWidth: 1,
                            pointRadius: 0,
                            fill: false
                        }, {
                            label: 'Drop level',
                            data: Array(<%= chartLabels.toString() %>.length).fill(20),
                            borderColor: '#e67e22',
                            borderDash: [5, 5],
                            borderWidth: 1,
                            pointRadius: 0,
                            fill: false
                        }]
                    },
                    options: {
                        responsive: true,
                        maintainAspectRatio: false,
                        interaction: { mode: 'index', intersect: false },
                        plugins: {
                            tooltip: {
                                callbacks: {
                                    afterLabel: function(context) {
                                        var statuses = <%= chartStatuses.toString() %>;
                                        if (context.datasetIndex === 0 && statuses[context.dataIndex]) {
                                            var previous = context.dataset.data[context.dataIndex - 1];
                                            var current = context.parsed.y;
                                            var movement = '';
                                            if (typeof previous === 'number') {
                                                var change = current - previous;
                                                movement = change >= 0 ? 'Raised +' + change.toFixed(1) + '%' : 'Dropped ' + change.toFixed(1) + '%';
                                            }
                                            return [statuses[context.dataIndex], movement].filter(Boolean);
                                        }
                                        return '';
                                    }
                                }
                            }
                        },
                        scales: {
                            x: {
                                title: { display: true, text: 'Reading time' },
                                ticks: { maxRotation: 45, minRotation: 0 }
                            },
                            y: {
                                beginAtZero: true,
                                max: 100,
                                title: { display: true, text: 'Water level (%)' }
                            }
                        }
                    }
                });
            }
        </script>
    <% } else { %>
        <div class="notice">No analytics data is available yet.</div>
    <% } %>
</div>
    <script src="js/aqua-effects.js"></script>
</body>
</html>
