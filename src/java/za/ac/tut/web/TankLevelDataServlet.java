package za.ac.tut.web;

import java.io.IOException;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import za.ac.tut.bl.SensorFacadeLocal;
import za.ac.tut.bl.TankFacadeLocal;
import za.ac.tut.entities.Sensor;
import za.ac.tut.entities.Tank;

@WebServlet(name = "TankLevelDataServlet", urlPatterns = {"/TankLevelDataServlet.do"})
public class TankLevelDataServlet extends HttpServlet {

    @EJB
    private TankFacadeLocal tankFacade;
    @EJB
    private SensorFacadeLocal sensorFacade;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        resp.setContentType("application/json");

        String tankIdParam = req.getParameter("tankId");
        if (tankIdParam == null || tankIdParam.trim().isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().print("{\"status\":\"error\",\"message\":\"Missing tankId.\"}");
            return;
        }

        try {
            Long tankId = Long.parseLong(tankIdParam);
            Tank tank = tankFacade.find(tankId);
            if (tank == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().print("{\"status\":\"error\",\"message\":\"Tank not found.\"}");
                return;
            }

            Sensor latest = sensorFacade.findLatestWaterLevelByTank(tankId);
            if (latest == null) {
                resp.getWriter().print("{\"status\":\"empty\",\"message\":\"No data available.\"}");
                return;
            }

            Double distance = latest.getDistance();
            double percent = calculatePercent(distance);
            String readingTime = latest.getReadingTime() != null ? latest.getReadingTime().toString() : "";
            String levelStatus = latest.getStatus() != null ? latest.getStatus() : "";

            resp.getWriter().print("{"
                    + "\"status\":\"ok\","
                    + "\"distance\":" + distance + ","
                    + "\"waterLevel\":" + percent + ","
                    + "\"percent\":" + percent + ","
                    + "\"levelStatus\":\"" + jsonEscape(levelStatus) + "\","
                    + "\"readingTime\":\"" + jsonEscape(readingTime) + "\""
                    + "}");
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().print("{\"status\":\"error\",\"message\":\"Invalid tankId.\"}");
        }
    }

    private double calculatePercent(Double distance) {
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
        if (percent < 0) {
            percent = 0;
        }
        if (percent > 100) {
            percent = 100;
        }
        return percent;
    }

    private String jsonEscape(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }
}
