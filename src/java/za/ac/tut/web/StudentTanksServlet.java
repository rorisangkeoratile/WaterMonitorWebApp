package za.ac.tut.web;

import java.util.HashMap;
import za.ac.tut.bl.TankFacadeLocal;
import za.ac.tut.bl.SensorFacadeLocal;
import za.ac.tut.entities.Tank;
import za.ac.tut.entities.Sensor;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import javax.ejb.EJB;
import javax.ejb.EJBException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "StudentTanksServlet", urlPatterns = {"/StudentTanksServlet.do"})
public class StudentTanksServlet extends HttpServlet {

    @EJB
    private TankFacadeLocal tankFacade;
    @EJB
    private SensorFacadeLocal sensorFacade;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);

        HttpSession session = req.getSession(false);
    
    // Check if user is logged in
    if (session == null || session.getAttribute("role") == null) {
        resp.sendRedirect("login.jsp");
        return;
    }

    String role = (String) session.getAttribute("role");

    // Allow Students, Technicians, and Admins who reach this shared tanks view.
    if (!"Student".equals(role) && !"Technician".equals(role) && !"Admin".equals(role)) {
        resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: Unauthorized Role");
        return;
    }
    List<Tank> tanks;
    Map<Long, Sensor> latestReadings = new HashMap<>();
    try {
        tanks = tankFacade.findAll();
        for (Tank tank : tanks) {
            try {
                latestReadings.put(tank.getId(), sensorFacade.findLatestWaterLevelByTank(tank.getId()));
            } catch (EJBException e) {
                e.printStackTrace();
                latestReadings.put(tank.getId(), null);
            }
        }
    } catch (EJBException e) {
        e.printStackTrace();
        req.setAttribute("error", "Tanks could not be loaded. Please refresh or try again.");
        tanks = java.util.Collections.emptyList();
    }

    req.setAttribute("tanks", tanks);
    req.setAttribute("latestReadings", latestReadings);
     
    // Forward to the JSP
    req.getRequestDispatcher("student_tanks.jsp").forward(req, resp);
    }
}
