package za.ac.tut.web;

import java.io.IOException;
import java.util.Date;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import za.ac.tut.bl.AlertFacadeLocal;
import za.ac.tut.bl.TankFacadeLocal;
import za.ac.tut.entities.Alert;
import za.ac.tut.entities.Tank;

@WebServlet(name = "TankAvailabilityServlet", urlPatterns = {"/TankAvailabilityServlet.do"})
public class TankAvailabilityServlet extends HttpServlet {

    @EJB
    private TankFacadeLocal tankFacade;
    @EJB
    private AlertFacadeLocal alertFacade;

    private boolean isTechnician(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && "Technician".equals(session.getAttribute("role"));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isTechnician(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String tankIdParam = req.getParameter("tankId");
        if (tankIdParam == null || tankIdParam.trim().isEmpty()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing tankId.");
            return;
        }

        Tank tank = tankFacade.find(Long.parseLong(tankIdParam));
        if (tank == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Tank not found.");
            return;
        }

        boolean wasAvailable = tank.isAvailable();
        boolean isAvailable = req.getParameter("available") != null;

        if (wasAvailable == isAvailable) {
            resp.sendRedirect("StudentTanksServlet.do");
            return;
        }

        tank.setAvailable(isAvailable);
        tankFacade.edit(tank);

        if (wasAvailable && !isAvailable) {
            Alert alert = new Alert();
            alert.setAlert_type("TANK_UNAVAILABLE");
            alert.setMessage("Tank " + tank.getTankName() + " at " + tank.getLocation() + " is not available.");
            alert.setAlertDate(new Date());
            alertFacade.create(alert);
        }

        resp.sendRedirect("StudentTanksServlet.do");
    }
}
