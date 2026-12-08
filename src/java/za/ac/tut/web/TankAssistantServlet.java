package za.ac.tut.web;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.ejb.EJB;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import za.ac.tut.bl.AnalyticsResult;
import za.ac.tut.bl.AnalyticsServiceLocal;
import za.ac.tut.bl.SensorFacadeLocal;
import za.ac.tut.bl.TankFacadeLocal;
import za.ac.tut.entities.Sensor;
import za.ac.tut.entities.Tank;

@WebServlet(name = "TankAssistantServlet", urlPatterns = {"/TankAssistantServlet.do"})
public class TankAssistantServlet extends HttpServlet {

    private static final double EMPTY_DISTANCE_CM = 55.0;

    @PersistenceContext(unitName = "WaterMonitorWebAppV1PU")
    private EntityManager em;

    @EJB
    private TankFacadeLocal tankFacade;
    @EJB
    private SensorFacadeLocal sensorFacade;
    @EJB
    private AnalyticsServiceLocal analyticsService;

    private boolean isStudent(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && "Student".equals(session.getAttribute("role"));
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isStudent(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Only students can use the tank assistant.");
            return;
        }

        preparePage(req);
        req.getRequestDispatcher("tank_assistant.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isStudent(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Only students can use the tank assistant.");
            return;
        }

        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        String question = clean(req.getParameter("question"));
        String tankIdParam = clean(req.getParameter("tankId"));
        String answer;

        if (question.isEmpty()) {
            answer = "Ask me something about the tank, such as how full it is, whether the water is safe, or when it was last full.";
        } else if ("all".equals(tankIdParam)) {
            answer = answerAllTanks();
            session.removeAttribute("tankAssistantLastTankId");
        } else {
            Tank tank = resolveTank(session, tankIdParam, question);
            if (tank == null) {
                answer = "I could not match that question to a tank. Choose the tank from the list, then ask again.";
            } else {
                session.setAttribute("tankAssistantLastTankId", tank.getId());
                Sensor latest = sensorFacade.findLatestWaterLevelByTank(tank.getId());
                answer = answerTankQuestion(question, tank, latest);
            }
        }

        preparePage(req);
        req.setAttribute("question", question);
        req.setAttribute("answer", answer);
        req.getRequestDispatcher("tank_assistant.jsp").forward(req, resp);
    }

    private void preparePage(HttpServletRequest req) {
        HttpSession session = req.getSession();
        List<Tank> tanks = tankFacade.findAll();
        req.setAttribute("tanks", tanks);

        Object lastTankId = session.getAttribute("tankAssistantLastTankId");
        if (lastTankId != null) {
            req.setAttribute("selectedTankId", String.valueOf(lastTankId));
        } else if (tanks != null && !tanks.isEmpty()) {
            req.setAttribute("selectedTankId", String.valueOf(tanks.get(0).getId()));
        } else {
            req.setAttribute("selectedTankId", "all");
        }
    }

    private Tank resolveTank(HttpSession session, String tankIdParam, String question) {
        if (tankIdParam != null && !tankIdParam.isEmpty() && !"last".equals(tankIdParam)) {
            try {
                return tankFacade.find(Long.parseLong(tankIdParam));
            } catch (NumberFormatException ex) {
                return null;
            }
        }

        List<Tank> tanks = tankFacade.findAll();
        String q = question.toLowerCase();
        for (Tank tank : tanks) {
            if (tank.getTankName() != null && q.contains(tank.getTankName().toLowerCase())) {
                return tank;
            }
            if (tank.getLocation() != null && q.contains(tank.getLocation().toLowerCase())) {
                return tank;
            }
        }

        Object lastTankId = session.getAttribute("tankAssistantLastTankId");
        if (lastTankId != null) {
            return tankFacade.find(lastTankId);
        }
        return tanks.size() == 1 ? tanks.get(0) : null;
    }

    private String answerAllTanks() {
        List<Tank> tanks = tankFacade.findAll();
        if (tanks.isEmpty()) {
            return "There are no tanks available yet.";
        }

        StringBuilder answer = new StringBuilder("Here is the latest situation across the tanks:\n\n");
        for (Tank tank : tanks) {
            Sensor latest = sensorFacade.findLatestWaterLevelByTank(tank.getId());
            answer.append("- ").append(tank.getTankName())
                    .append(" at ").append(tank.getLocation())
                    .append(": ").append(tank.isAvailable() ? "available" : "not available");

            if (latest == null) {
                answer.append(", but there is no live reading yet.\n");
            } else {
                answer.append(". It is currently ")
                        .append(valueOrUnknown(latest.getStatus()).toLowerCase())
                        .append(", about ")
                        .append(formatPercent(calculateFillPercentage(latest.getDistance())))
                        .append(" full, with ")
                        .append(valueOrUnknown(latest.getQuality()).toLowerCase())
                        .append(" water quality. Last update: ")
                        .append(formatDate(latest.getReadingTime()))
                        .append(".\n");
            }
        }
        return answer.toString();
    }

    private String answerTankQuestion(String question, Tank tank, Sensor latest) {
        String q = question.toLowerCase();
        boolean wantsEverything = containsAny(q, "everything", "summary", "all", "overview", "report", "tell me about");
        boolean wantsLevel = wantsEverything || containsAny(q, "level", "distance", "full", "empty", "water amount", "how much water", "how full", "water left");
        boolean wantsStatus = wantsEverything || containsAny(q, "status", "state", "condition", "okay", "ok", "fine");
        boolean wantsQuality = wantsEverything || containsAny(q, "quality", "tds", "drink", "drinkable", "cook", "safe", "poor", "usable", "use it");
        boolean wantsAvailability = wantsEverything || containsAny(q, "available", "availability", "unavailable", "working", "can use");
        boolean wantsInfo = wantsEverything || containsAny(q, "where", "location", "capacity", "name", "which tank");
        boolean wantsTime = wantsEverything || containsAny(q, "time", "last", "updated", "reading", "recent");
        boolean wantsPrediction = wantsEverything || containsAny(q, "predict", "prediction", "analytics", "time left", "when empty", "run out");
        boolean wantsHistory = wantsEverything || containsAny(q, "history", "last full", "last empty", "was full", "was empty", "previous", "before");

        if (!wantsLevel && !wantsStatus && !wantsQuality && !wantsAvailability && !wantsInfo && !wantsTime && !wantsPrediction && !wantsHistory) {
            wantsEverything = true;
            wantsLevel = true;
            wantsStatus = true;
            wantsQuality = true;
            wantsAvailability = true;
            wantsInfo = true;
            wantsTime = true;
            wantsHistory = true;
        }

        StringBuilder answer = new StringBuilder();
        answer.append(tank.getTankName()).append(": ");

        if (latest == null) {
            answer.append("does not have a live reading yet. It is at ")
                    .append(valueOrUnknown(tank.getLocation()))
                    .append(" and is currently ")
                    .append(tank.isAvailable() ? "available." : "not available.");
            return answer.toString();
        }

        if (wantsEverything) {
            answer.append(buildOverallSentence(tank, latest)).append("\n\n");
        }

        if (wantsLevel || wantsStatus) {
            appendLevelAnswer(answer, latest);
        }

        if (wantsQuality) {
            appendQualityAnswer(answer, latest);
        }

        if (wantsAvailability) {
            answer.append("It is currently ")
                    .append(tank.isAvailable() ? "available" : "not available")
                    .append(" for use.\n\n");
        }

        if (wantsInfo) {
            answer.append("You are looking at the tank at ")
                    .append(valueOrUnknown(tank.getLocation()))
                    .append(". Its capacity is ")
                    .append(tank.getCapacity() != null ? String.format("%.1f L", tank.getCapacity()) : "unknown capacity")
                    .append(".\n\n");
        }

        if (wantsTime) {
            answer.append("The latest update came through at ")
                    .append(formatDate(latest.getReadingTime()))
                    .append(".\n\n");
        }

        if (wantsHistory) {
            appendHistoryAnswer(answer, tank.getId());
        }

        if (wantsPrediction) {
            answer.append(answerPrediction(tank.getId()));
        }

        return answer.toString().trim();
    }

    private String buildOverallSentence(Tank tank, Sensor latest) {
        StringBuilder text = new StringBuilder();
        text.append("It is ");
        text.append(tank.isAvailable() ? "available" : "not available");
        text.append(" right now. It is about ")
                .append(formatPercent(calculateFillPercentage(latest.getDistance())))
                .append(" full, so the level is ")
                .append(valueOrUnknown(latest.getStatus()).toLowerCase())
                .append(". The water quality is ")
                .append(valueOrUnknown(latest.getQuality()).toLowerCase())
                .append(", with a TDS reading of ")
                .append(formatPpm(latest.getTdsValue()))
                .append(".");
        return text.toString();
    }

    private void appendLevelAnswer(StringBuilder answer, Sensor latest) {
        String status = valueOrUnknown(latest.getStatus());
        String percent = formatPercent(calculateFillPercentage(latest.getDistance()));

        if ("FULL".equalsIgnoreCase(status)) {
            answer.append("The tank is in good shape right now. It is about ")
                    .append(percent)
                    .append(" full, so the current level is full.");
        } else if ("MEDIUM".equalsIgnoreCase(status)) {
            answer.append("The tank still has a fair amount of water. It is about ")
                    .append(percent)
                    .append(" full, which puts it in the medium range.");
        } else if ("LOW".equalsIgnoreCase(status)) {
            answer.append("The tank is running low. It is about ")
                    .append(percent)
                    .append(" full, so it should be watched.");
        } else if ("CRITICAL / OUT OF RANGE".equalsIgnoreCase(status)) {
            answer.append("This tank needs attention. The reading is outside the normal range and the level is about ")
                    .append(percent)
                    .append(".");
        } else {
            answer.append("The tank is about ")
                .append(formatPercent(calculateFillPercentage(latest.getDistance())))
                .append(" full.");
        }
        answer.append("\n\n");
    }

    private void appendQualityAnswer(StringBuilder answer, Sensor latest) {
        String quality = valueOrUnknown(latest.getQuality());
        if ("DRINKABLE".equalsIgnoreCase(quality)) {
            answer.append("The water looks safe to drink according to the current quality reading.");
        } else if ("COOKABLE".equalsIgnoreCase(quality)) {
            answer.append("The water is better suited for cooking than drinking right now.");
        } else if ("POOR".equalsIgnoreCase(quality) || "NON-USABLE".equalsIgnoreCase(quality)) {
            answer.append("I would not treat this water as safe for drinking right now.");
        } else if ("OUT_OF_WATER".equalsIgnoreCase(quality) || "OUT OF WATER (DRY)".equalsIgnoreCase(quality)) {
            answer.append("The quality probe appears to be dry or out of water.");
        } else {
            answer.append("The quality reading is currently ").append(quality.toLowerCase()).append(".");
        }
        answer.append(" The TDS value is ").append(formatPpm(latest.getTdsValue())).append(".");
        answer.append("\n\n");
    }

    private void appendHistoryAnswer(StringBuilder answer, Long tankId) {
        Sensor lastFull = findLastFullReading(tankId);
        Sensor lastEmpty = findLastEmptyReading(tankId);

        if (lastFull == null && lastEmpty == null) {
            answer.append("There is not enough history yet to say when the tank was last full or near empty.\n\n");
            return;
        }

        if (lastFull != null) {
            answer.append("The tank was last full on ")
                    .append(formatDate(lastFull.getReadingTime()))
                    .append(".");
        } else {
            answer.append("I cannot find a previous moment where the tank was full");
        }

        answer.append(". ");

        if (lastEmpty != null) {
            answer.append("It was last near empty on ")
                    .append(formatDate(lastEmpty.getReadingTime()))
                    .append(".");
        } else {
            answer.append("I cannot find a previous moment where it was near empty.");
        }
        answer.append("\n\n");
    }

    private Sensor findLastFullReading(Long tankId) {
        List<Sensor> results = em.createQuery(
                "SELECT s FROM Sensor s WHERE s.tank.id = :tankId "
                + "AND s.sensorDistance IS NOT NULL "
                + "AND (s.sensorStatus = :fullStatus OR s.sensorDistance <= 30) "
                + "ORDER BY s.readingTime DESC, s.id DESC",
                Sensor.class)
                .setParameter("tankId", tankId)
                .setParameter("fullStatus", "FULL")
                .setMaxResults(1)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    private Sensor findLastEmptyReading(Long tankId) {
        List<Sensor> results = em.createQuery(
                "SELECT s FROM Sensor s WHERE s.tank.id = :tankId "
                + "AND s.sensorDistance IS NOT NULL "
                + "AND (s.sensorStatus = :criticalStatus OR s.sensorDistance >= 45) "
                + "ORDER BY s.readingTime DESC, s.id DESC",
                Sensor.class)
                .setParameter("tankId", tankId)
                .setParameter("criticalStatus", "CRITICAL / OUT OF RANGE")
                .setMaxResults(1)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    private String answerPrediction(Long tankId) {
        AnalyticsResult result = analyticsService.analyzeTank(tankId);
        if (result == null || result.getHoursRemaining() == null || result.getPrediction() == null) {
            String message = result != null && result.getMessage() != null
                    ? result.getMessage()
                    : "There is not enough trend data for a prediction yet.";
            return "I cannot make a useful prediction yet. " + message + "\n";
        }

        return "At the current trend, the tank is estimated to have about "
                + String.format("%.1f hours", result.getHoursRemaining())
                + " left. It may reach empty around "
                + formatDate(result.getPrediction().getPredictedForTime())
                + ". Confidence: "
                + valueOrUnknown(result.getPrediction().getConfidenceLevel())
                + ".\n";
    }

    private boolean containsAny(String text, String... words) {
        for (String word : words) {
            if (text.contains(word)) {
                return true;
            }
        }
        return false;
    }

    private double calculateFillPercentage(Double distance) {
        if (distance == null) {
            return -1;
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
        } else if (distance <= EMPTY_DISTANCE_CM) {
            percent = 5 - ((distance - 45.0) / 10.0 * 5.0);
        } else {
            percent = 0;
        }
        if (percent < 0) {
            return 0;
        }
        if (percent > 100) {
            return 100;
        }
        return percent;
    }

    private String formatPpm(Double value) {
        return value == null ? "unknown TDS" : String.format("%.1f ppm", value);
    }

    private String formatPercent(double value) {
        return value < 0 ? "unknown percentage" : String.format("%.0f%%", value);
    }

    private String formatDate(java.util.Date date) {
        return date == null ? "unknown time" : new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(date);
    }

    private String valueOrUnknown(String value) {
        return value == null || value.trim().isEmpty() ? "unknown" : value;
    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
