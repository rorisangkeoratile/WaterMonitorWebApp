package za.ac.tut.web;

import za.ac.tut.bl.SensorFacadeLocal;
import za.ac.tut.bl.TankFacadeLocal;
import za.ac.tut.bl.AlertServiceLocal;
import za.ac.tut.entities.Sensor;
import za.ac.tut.entities.Tank;
import za.ac.tut.entities.WaterQualitySensor;
import java.io.IOException;
import java.util.Date;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "SensorReadingServlet", urlPatterns = {"/SensorReadingServlet.do"})
public class SensorReadingServlet extends HttpServlet {

    @EJB
    private TankFacadeLocal tankFacade;
    @EJB
    private SensorFacadeLocal sensorFacade;
    @EJB
    private AlertServiceLocal alertService;

    private String getRootErrorMessage(Exception e) {
        Throwable cause = e;
        while (cause.getCause() != null) {
            cause = cause.getCause();
        }

        String message = cause.getMessage();
        if (message == null || message.trim().isEmpty()) {
            message = cause.getClass().getSimpleName();
        }

        return message.replace("\"", "'");
    }
    
    // Add this so it handles your current Arduino GET request
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        doPost(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            String tankIdParam = req.getParameter("tankId");
            String type = req.getParameter("type");
            if (tankIdParam == null || tankIdParam.trim().isEmpty() || type == null || type.trim().isEmpty()) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing tankId or type parameter.");
                return;
            }

            Long tankId;
            try {
                tankId = Long.parseLong(tankIdParam);
            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid tankId parameter.");
                return;
            }

            Tank tank = tankFacade.find(tankId);
            if (tank == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Tank not found.");
                return;
            }

            Date now = new Date();

            if ("combined".equals(type) || "reading".equals(type)) {
                String distanceParam = req.getParameter("distance");
                if (distanceParam == null || distanceParam.trim().isEmpty()) {
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing distance parameter.");
                    return;
                }

                Double distance;
                try {
                    distance = Double.parseDouble(distanceParam);
                } catch (NumberFormatException e) {
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid distance parameter.");
                    return;
                }

                String quality = req.getParameter("quality");
                if (quality == null || quality.trim().isEmpty()) {
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing quality parameter.");
                    return;
                }

                String tdsValueParam = req.getParameter("tdsValue");
                if (tdsValueParam == null || tdsValueParam.trim().isEmpty()) {
                    tdsValueParam = req.getParameter("tds");
                }
                if (tdsValueParam == null || tdsValueParam.trim().isEmpty()) {
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing tdsValue parameter.");
                    return;
                }

                Double tdsValue;
                try {
                    tdsValue = Double.parseDouble(tdsValueParam);
                } catch (NumberFormatException e) {
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid tdsValue parameter.");
                    return;
                }

                String status = sensorFacade.determineStatus(distance);

                WaterQualitySensor sensor = new WaterQualitySensor();
                sensor.setTank(tank);
                sensor.setReadingTime(now);
                sensor.setDistance(distance);
                sensor.setStatus(status);
                sensor.setTdsValue(tdsValue);
                sensor.setQuality(quality);

                sensorFacade.create(sensor);
                sensorFacade.createWaterLevelChild(sensor.getId(), distance, status);

                try {
                    alertService.evaluateWaterLevel(sensor);
                    if ("POOR".equalsIgnoreCase(quality)) {
                        alertService.createPoorQualityAlert(sensor);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else if ("level".equals(type) || "quality".equals(type)) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "Use type=combined with distance, tdsValue, and quality so one row is saved.");
                return;
            } else {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid sensor type.");
                return;
            }
            resp.setContentType("application/json");
            resp.getWriter().print("{\"status\":\"ok\"}");
        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.setContentType("application/json");
            resp.getWriter().print("{\"status\":\"error\",\"message\":\"" + getRootErrorMessage(e) + "\"}");
        }
    }
}
