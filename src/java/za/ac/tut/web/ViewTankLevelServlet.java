/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package za.ac.tut.web;

import java.io.IOException;
import java.text.SimpleDateFormat;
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

@WebServlet(name = "ViewTankLevelServlet", urlPatterns = {"/ViewTankLevelServlet.do"})
public class ViewTankLevelServlet extends HttpServlet {

    @EJB
    private TankFacadeLocal tankFacade;

    @EJB
    private SensorFacadeLocal sensorFacade;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idStr = req.getParameter("tankId");

        if (idStr == null || idStr.trim().isEmpty()) {
            if (isJsonRequest(req)) {
                sendJsonError(resp, HttpServletResponse.SC_BAD_REQUEST, "No tank was selected.");
            } else {
                req.setAttribute("error", "No tank was selected.");
                req.getRequestDispatcher("tank_details.jsp").forward(req, resp);
            }
            return;
        }

        try {
            Long tankId = Long.parseLong(idStr);
            Tank tank = tankFacade.find(tankId);

            if (tank == null) {
                if (isJsonRequest(req)) {
                    sendJsonError(resp, HttpServletResponse.SC_NOT_FOUND, "Tank not found.");
                } else {
                    req.setAttribute("error", "Tank not found.");
                    req.getRequestDispatcher("tank_details.jsp").forward(req, resp);
                }
                return;
            }

            Sensor latest = sensorFacade.findLatestWaterLevelByTank(tankId);

            if (isJsonRequest(req)) {
                sendLatestReadingJson(resp, latest);
                return;
            }

            if (latest == null) {
                req.setAttribute("error", "No data available.");
            }

            req.setAttribute("tank", tank);
            req.setAttribute("reading", latest);
            req.getRequestDispatcher("tank_details.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            if (isJsonRequest(req)) {
                sendJsonError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid tank selected.");
            } else {
                req.setAttribute("error", "Invalid tank selected.");
                req.getRequestDispatcher("tank_details.jsp").forward(req, resp);
            }
        }
    }

    private boolean isJsonRequest(HttpServletRequest req) {
        return "json".equalsIgnoreCase(req.getParameter("format"));
    }

    private void sendLatestReadingJson(HttpServletResponse resp, Sensor reading) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        if (reading == null) {
            resp.getWriter().print("{\"status\":\"empty\",\"message\":\"No data available.\"}");
            return;
        }

        String readingTime = reading.getReadingTime() == null
                ? ""
                : new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(reading.getReadingTime());

        String json = "{"
                + "\"status\":\"ok\","
                + "\"id\":" + reading.getId() + ","
                + "\"distance\":" + numberOrNull(reading.getDistance()) + ","
                + "\"tdsValue\":" + numberOrNull(reading.getTdsValue()) + ","
                + "\"quality\":\"" + escapeJson(reading.getQuality()) + "\","
                + "\"levelStatus\":\"" + escapeJson(reading.getStatus()) + "\","
                + "\"readingTime\":\"" + escapeJson(readingTime) + "\""
                + "}";

        resp.getWriter().print(json);
    }

    private void sendJsonError(HttpServletResponse resp, int status, String message) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().print("{\"status\":\"error\",\"message\":\"" + escapeJson(message) + "\"}");
    }

    private String numberOrNull(Double value) {
        return value == null ? "null" : value.toString();
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
