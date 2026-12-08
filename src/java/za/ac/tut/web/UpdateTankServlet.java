package za.ac.tut.web;

import java.io.IOException;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import za.ac.tut.bl.TankFacadeLocal;
import za.ac.tut.entities.Tank;

@WebServlet(name = "UpdateTankServlet", urlPatterns = {"/UpdateTankServlet.do"})
public class UpdateTankServlet extends HttpServlet {

    @EJB
    private TankFacadeLocal tankFacade;

    private boolean isTechnician(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && "Technician".equals(session.getAttribute("role"));
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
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

        req.setAttribute("tank", tank);
        req.getRequestDispatcher("technician_tank_form.jsp").forward(req, resp);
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

        tank.setTankName(req.getParameter("tankName"));
        tank.setCapacity(Double.parseDouble(req.getParameter("capacity")));
        tank.setLocation(req.getParameter("location"));
        tankFacade.edit(tank);

        resp.sendRedirect("StudentTanksServlet.do");
    }
}
