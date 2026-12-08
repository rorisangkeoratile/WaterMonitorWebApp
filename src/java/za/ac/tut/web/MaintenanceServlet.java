package za.ac.tut.web;

import za.ac.tut.bl.MaintenanceFacadeLocal;
import za.ac.tut.bl.TankFacadeLocal;
import za.ac.tut.bl.TechnicianFacadeLocal;
import za.ac.tut.entities.Maintenance;
import za.ac.tut.entities.Tank;
import za.ac.tut.entities.Technician;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class MaintenanceServlet extends HttpServlet {

    @EJB
    private MaintenanceFacadeLocal maintenanceFacade;
    @EJB
    private TankFacadeLocal tankFacade;
    @EJB
    private TechnicianFacadeLocal technicianFacade;

    private boolean isAdminOrTechnician(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) return false;
        String role = (String) session.getAttribute("role");
        return "Admin".equals(role) || "Technician".equals(role);
    }

    private void showFormWithError(HttpServletRequest req, HttpServletResponse resp, String error)
            throws ServletException, IOException {
        req.setAttribute("error", error);
        req.setAttribute("tanks", tankFacade.findAll());
        req.setAttribute("technicians", technicianFacade.findAll());
        req.getRequestDispatcher("maintenance_form.jsp").forward(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdminOrTechnician(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String action = req.getParameter("action");
        if ("list".equals(action)) {
            String tankIdParam = req.getParameter("tankId");
            List<Maintenance> logs;
            if (tankIdParam != null && !tankIdParam.isEmpty()) {
                logs = maintenanceFacade.findByTank(Long.parseLong(tankIdParam));
            } else {
                logs = maintenanceFacade.findAll();
            }
            req.setAttribute("logs", logs);
            req.getRequestDispatcher("maintenance_list.jsp").forward(req, resp);
        } else {
            // show add form
            req.setAttribute("tanks", tankFacade.findAll());
            req.setAttribute("technicians", technicianFacade.findAll());
            req.getRequestDispatcher("maintenance_form.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdminOrTechnician(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String action = req.getParameter("action");
        if ("add".equals(action)) {
            Long tankId;
            Long techId;
            Double invoice;

            try {
                tankId = Long.parseLong(req.getParameter("tankId"));
                techId = Long.parseLong(req.getParameter("technicianId"));
                invoice = Double.parseDouble(req.getParameter("invoice"));
            } catch (NumberFormatException e) {
                showFormWithError(req, resp, "Please select a tank and technician, and enter a valid invoice amount.");
                return;
            }

            Tank tank = tankFacade.find(tankId);
            Technician technician = technicianFacade.find(techId);

            if (tank == null) {
                showFormWithError(req, resp, "Selected tank was not found.");
                return;
            }

            if (technician == null) {
                showFormWithError(req, resp, "Selected technician was not found.");
                return;
            }

            Maintenance m = new Maintenance();
            m.setTank(tank);
            m.setTechnician(technician);
            m.setFault(req.getParameter("fault"));
            m.setService(req.getParameter("service"));
            m.setServiceDate(new Date());
            m.setInvoice(invoice);
            maintenanceFacade.create(m);
        }
        resp.sendRedirect("MaintenanceServlet.do?action=list");
    }
}
