package za.ac.tut.web;

import za.ac.tut.bl.TankFacadeLocal;
import za.ac.tut.bl.SensorFacadeLocal;
import za.ac.tut.bl.AlertFacadeLocal;
import za.ac.tut.bl.MaintenanceFacadeLocal;
import za.ac.tut.entities.Tank;
import za.ac.tut.entities.Sensor;
import za.ac.tut.entities.Alert;
import za.ac.tut.entities.Maintenance;
import java.io.IOException;
import java.util.List;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class TankDetailsServlet extends HttpServlet {

    @EJB
    private TankFacadeLocal tankFacade;
    @EJB
    private SensorFacadeLocal sensorFacade;
    @EJB
    private AlertFacadeLocal alertFacade;
    @EJB
    private MaintenanceFacadeLocal maintenanceFacade;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null) {
            resp.sendRedirect("login.jsp");
            return;
        }
        String tankIdParam = req.getParameter("tankId");
        if (tankIdParam == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        Long tankId = Long.parseLong(tankIdParam);
        Tank tank = tankFacade.find(tankId);
        if (tank == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Sensor latest = sensorFacade.findLatestWaterLevelByTank(tankId);
        List<Alert> recentAlerts = alertFacade.findByTank(tankId, 5);
        List<Maintenance> logs = maintenanceFacade.findByTank(tankId);

        req.setAttribute("tank", tank);
        req.setAttribute("reading", latest);
        req.setAttribute("latestReading", latest);
        req.setAttribute("recentAlerts", recentAlerts);
        req.setAttribute("maintenanceLogs", logs);
        req.getRequestDispatcher("tank_details.jsp").forward(req, resp);
    }
}
