package za.ac.tut.web;

import za.ac.tut.bl.AlertFacadeLocal;
import za.ac.tut.bl.NotificationFacadeLocal;
import za.ac.tut.bl.TankFacadeLocal;
import za.ac.tut.entities.Alert;
import za.ac.tut.entities.Tank;
import za.ac.tut.entities.User;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class AlertServlet extends HttpServlet {

    private static final int ALERT_LIST_LIMIT = 100;

    @EJB
    private AlertFacadeLocal alertFacade;
    @EJB
    private TankFacadeLocal tankFacade;
    @EJB
    private NotificationFacadeLocal notificationFacade;

    private boolean isCurrentTankUnavailableAlert(Alert alert, Set<String> currentUnavailableMessages) {
        if (!"TANK_UNAVAILABLE".equals(alert.getAlert_type()) || alert.getMessage() == null) {
            return true;
        }

        return currentUnavailableMessages.contains(alert.getMessage());
    }

    private String alertKey(Alert alert) {
        String type = alert.getAlert_type() != null ? alert.getAlert_type() : "UNKNOWN";
        if (alert.getSensor() != null && alert.getSensor().getTank() != null) {
            return type + ":tank:" + alert.getSensor().getTank().getId();
        }
        return type + ":message:" + alert.getMessage();
    }

    private List<Alert> latestMeaningfulAlerts(List<Alert> alerts, Set<String> currentUnavailableMessages) {
        Map<String, Alert> latestByCondition = new LinkedHashMap<>();
        for (Alert alert : alerts) {
            if (!isCurrentTankUnavailableAlert(alert, currentUnavailableMessages)) {
                continue;
            }

            String key = alertKey(alert);
            if (!latestByCondition.containsKey(key)) {
                latestByCondition.put(key, alert);
            }
        }

        return new ArrayList<>(latestByCondition.values());
    }

    private Set<String> currentUnavailableMessages() {
        Set<String> messages = new HashSet<>();
        List<Tank> tanks = tankFacade.findAll();
        for (Tank tank : tanks) {
            if (!tank.isAvailable()) {
                messages.add("Tank " + tank.getTankName() + " at " + tank.getLocation() + " is not available.");
            }
        }
        return messages;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null) {
            resp.sendRedirect("login.jsp");
            return;
        }
        List<Alert> alerts = alertFacade.findLatestForList(ALERT_LIST_LIMIT);
        req.setAttribute("alerts", latestMeaningfulAlerts(alerts, currentUnavailableMessages()));
        User user = (User) session.getAttribute("user");
        req.setAttribute("alertEmailsEnabled", notificationFacade.isAlertEmailEnabled(user));
        req.getRequestDispatcher("alert_list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendRedirect("login.jsp");
            return;
        }

        User user = (User) session.getAttribute("user");
        boolean enabled = "true".equals(req.getParameter("alertEmailsEnabled"));
        notificationFacade.setAlertEmailEnabled(user, enabled);
        req.setAttribute("preferenceMessage", enabled
                ? "Alert email notifications are now turned on."
                : "Alert email notifications are now turned off.");
        doGet(req, resp);
    }
}
