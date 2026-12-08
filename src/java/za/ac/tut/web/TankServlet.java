package za.ac.tut.web;

import za.ac.tut.bl.TankFacadeLocal;
import za.ac.tut.bl.SensorFacadeLocal;
import za.ac.tut.entities.Sensor;
import za.ac.tut.entities.Tank;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class TankServlet extends HttpServlet {

    @EJB
    private TankFacadeLocal tankFacade;
    @EJB
    private SensorFacadeLocal sensorFacade;

    private boolean isAdmin(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && "Admin".equals(session.getAttribute("role"));
    }

    private boolean canViewTankList(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return false;
        }
        String role = (String) session.getAttribute("role");
        return "Admin".equals(role) || "Technician".equals(role);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if ("list".equals(action)) {
            if (!canViewTankList(req)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            List<Tank> tanks = tankFacade.findAll();
            Map<Long, Sensor> latestReadings = new HashMap<>();
            for (Tank tank : tanks) {
                latestReadings.put(tank.getId(), sensorFacade.findLatestWaterLevelByTank(tank.getId()));
            }
            req.setAttribute("tanks", tanks);
            req.setAttribute("latestReadings", latestReadings);
            req.getRequestDispatcher("tank_list.jsp").forward(req, resp);
        } else if ("edit".equals(action)) {
            if (!isAdmin(req)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            Long id = Long.parseLong(req.getParameter("id"));
            Tank tank = tankFacade.find(id);
            req.setAttribute("tank", tank);
            req.getRequestDispatcher("tank_form.jsp").forward(req, resp);
        } else {
            if (!isAdmin(req)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            req.getRequestDispatcher("tank_form.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String action = req.getParameter("action");
        String idParam = req.getParameter("id");
        if ("delete".equals(action) && idParam != null && !idParam.isEmpty()) {
            tankFacade.deleteTank(Long.parseLong(idParam));
            resp.sendRedirect("TankServlet.do?action=list");
            return;
        }

        Tank tank = new Tank();
        tank.setTankName(req.getParameter("tankName"));
        tank.setCapacity(Double.parseDouble(req.getParameter("capacity")));
        tank.setLocation(req.getParameter("location"));

        if ("add".equals(action)) {
            tank.setAvailable(Boolean.TRUE);
            tankFacade.create(tank);
        } else if ("update".equals(action) && idParam != null && !idParam.isEmpty()) {
            Tank existing = tankFacade.find(Long.parseLong(idParam));
            if (existing != null) {
                existing.setTankName(tank.getTankName());
                existing.setCapacity(tank.getCapacity());
                existing.setLocation(tank.getLocation());
                tankFacade.edit(existing);
            }
        }
        resp.sendRedirect("TankServlet.do?action=list");
    }
}

