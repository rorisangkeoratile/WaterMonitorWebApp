<%@page import="za.ac.tut.entities.Tank"%>
<%@page import="za.ac.tut.entities.Sensor"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head><link rel="icon" type="image/svg+xml" href="images/favicon.svg">
    <link rel="stylesheet" href="css/aqua-theme.css">
    <title>Tank Details</title>
    <style>
        body { font-family: 'Segoe UI', sans-serif; background: #f4f7f6; text-align: center; }
        .card { 
            background: white; width: 400px; margin: 50px auto; padding: 20px; 
            border-radius: 15px; box-shadow: 0 4px 15px rgba(0,0,0,0.1); 
        }
        /* The Tank Visual */
        .tank-wrapper {
            width: 150px; height: 250px; border: 4px solid #2c3e50;
            margin: 20px auto; border-radius: 0 0 10px 10px;
            position: relative; overflow: hidden; background: #ecf0f1;
        }
        .water {
            position: absolute; bottom: 0; width: 100%;
            background: #3498db; transition: height 1s ease-in-out;
        }
        .percentage { position: absolute; width: 100%; top: 45%; font-weight: bold; color: #2c3e50; }
        .live-status { color: #566573; font-size: 0.9rem; margin: 0; }
        .back-link { display: inline-block; margin-top: 20px; text-decoration: none; color: #3498db; }
    </style>
</head>
<body>
    <%
        Tank tank = (Tank) request.getAttribute("tank");
        Sensor reading = (Sensor) request.getAttribute("reading");
        String error = (String) request.getAttribute("error");
        String role = (String) session.getAttribute("role");
        String backLink = "Admin".equals(role) ? "TankServlet.do?action=list" : "StudentTanksServlet.do";
        
        // Match the bucket calibration: 20cm is full, 30cm is high,
        // 40cm is low, and around 45cm+ is almost empty.
        double percent = 0;
        if (reading != null && reading.getDistance() != null) {
            double distance = reading.getDistance();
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
        }
    %>

    <div class="card">
        <% if (tank != null) { %>
            <h1><%= tank.getTankName() %></h1>
            <p>Location: <%= tank.getLocation() %></p>
        <% } else { %>
            <h1>Tank Details</h1>
        <% } %>

        <div class="tank-wrapper" data-tank-id="<%= tank != null ? tank.getId() : "" %>">
            <div id="waterFill" class="water" style="height: <%= percent %>%;"></div>
            <div id="percentageText" class="percentage"><%= (int)percent %>%</div>
        </div>
        <p id="liveStatus" class="live-status">Waiting for live readings...</p>

        <% if (error != null) { %>
            <p id="errorMessage" style="color: #e74c3c;"><%= error %></p>
        <% } else if (reading != null) { %>
            <p>Current Water Level: <strong id="levelText"><%= (int) percent %>%</strong></p>
            <p>TDS Value: <strong id="tdsText"><%= reading.getTdsValue() != null ? reading.getTdsValue() + " ppm" : "N/A" %></strong></p>
            <p>Water Quality: <strong id="qualityText"><%= reading.getQuality() != null ? reading.getQuality() : "N/A" %></strong></p>
            <p>Last Updated: <span id="updatedText"><%= reading.getReadingTime() %></span></p>
            <p>Status: <strong id="statusText"><%= reading.getStatus() %></strong></p>
        <% } else { %>
            <p id="errorMessage" style="color: #e74c3c;">No data available.</p>
            <p>Current Water Level: <strong id="levelText">0%</strong></p>
            <p>TDS Value: <strong id="tdsText">N/A</strong></p>
            <p>Water Quality: <strong id="qualityText">N/A</strong></p>
            <p>Last Updated: <span id="updatedText">N/A</span></p>
            <p>Status: <strong id="statusText">N/A</strong></p>
        <% } %>

        <a href="<%= backLink %>" class="back-link">&larr; Back to Tanks</a>
    </div>
    <script>
        const tankWrapper = document.querySelector('.tank-wrapper');
        const tankId = tankWrapper ? tankWrapper.dataset.tankId : '';
        const waterFill = document.getElementById('waterFill');
        const percentageText = document.getElementById('percentageText');
        const levelText = document.getElementById('levelText');
        const tdsText = document.getElementById('tdsText');
        const qualityText = document.getElementById('qualityText');
        const updatedText = document.getElementById('updatedText');
        const statusText = document.getElementById('statusText');
        const liveStatus = document.getElementById('liveStatus');
        const errorMessage = document.getElementById('errorMessage');

        function showNoData(message) {
            waterFill.style.height = '0%';
            percentageText.textContent = '0%';
            levelText.textContent = '0%';
            tdsText.textContent = 'N/A';
            qualityText.textContent = 'N/A';
            updatedText.textContent = 'N/A';
            statusText.textContent = 'N/A';
            liveStatus.textContent = message || 'No data available.';
            if (errorMessage) {
                errorMessage.style.display = '';
                errorMessage.textContent = message || 'No data available.';
            }
        }

        function calculatePercent(distance) {
            let percent = 0;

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
            }

            return Math.max(0, Math.min(100, Math.round(percent)));
        }

        async function refreshTankLevel() {
            if (!tankId) {
                return;
            }

            try {
                const response = await fetch('ViewTankLevelServlet.do?tankId=' + encodeURIComponent(tankId) + '&format=json', {
                    cache: 'no-store'
                });
                const data = await response.json();

                if (data.status !== 'ok' || data.distance === null) {
                    showNoData(data.message || 'No data available.');
                    return;
                }

                const percent = calculatePercent(Number(data.distance));
                waterFill.style.height = percent + '%';
                percentageText.textContent = percent + '%';
                levelText.textContent = percent + '%';
                tdsText.textContent = data.tdsValue === null ? 'N/A' : Number(data.tdsValue).toFixed(1) + ' ppm';
                qualityText.textContent = data.quality || 'N/A';
                updatedText.textContent = data.readingTime || 'N/A';
                statusText.textContent = data.levelStatus || 'N/A';
                liveStatus.textContent = 'Live: latest reading #' + data.id;

                if (errorMessage) {
                    errorMessage.style.display = 'none';
                }
            } catch (error) {
                liveStatus.textContent = 'Live update paused. Waiting for server...';
            }
        }

        refreshTankLevel();
        setInterval(refreshTankLevel, 2000);
    </script>
    <script src="js/aqua-effects.js"></script>
</body>
</html>
