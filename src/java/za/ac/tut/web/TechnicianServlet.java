package za.ac.tut.web;

import za.ac.tut.bl.TechnicianFacadeLocal;
import za.ac.tut.entities.Technician;
import java.io.IOException;
import java.util.List;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class TechnicianServlet extends HttpServlet {

    @EJB
    private TechnicianFacadeLocal technicianFacade;

    private boolean isAdmin(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && "Admin".equals(session.getAttribute("role"));
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String action = req.getParameter("action");
        if ("list".equals(action)) {
            List<Technician> techs = technicianFacade.findAll();
            req.setAttribute("technicians", techs);
            req.getRequestDispatcher("manage_technician.jsp").forward(req, resp);
        } else if ("edit".equals(action)) {
            Long id = Long.parseLong(req.getParameter("id"));
            Technician tech = technicianFacade.find(id);
            req.setAttribute("technician", tech);
            req.getRequestDispatcher("technician_form.jsp").forward(req, resp);
        } else {
            req.getRequestDispatcher("technician_form.jsp").forward(req, resp);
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
        Technician tech = new Technician();
        Technician existing = null;
        if ("update".equals(action) && idParam != null && !idParam.isEmpty()) {
            existing = technicianFacade.find(Long.parseLong(idParam));
        }
        tech.setFullname(req.getParameter("fullname"));
        tech.setIdno(req.getParameter("idno"));
        tech.setEmail(req.getParameter("email"));
        tech.setPhoneNumber(req.getParameter("phoneNumber"));
        String password = req.getParameter("password");
        if (password != null && !password.trim().isEmpty()) {
            tech.setPassword(PasswordUtil.hash(password));
        } else if (existing != null) {
            tech.setPassword(existing.getPassword());
        }
        tech.setUsertype("Technician");
        tech.setTechnicianId(Integer.parseInt(req.getParameter("technicianId")));

        if ("add".equals(action)) {
            technicianFacade.create(tech);
        } else if ("update".equals(action) && idParam != null && !idParam.isEmpty()) {
            tech.setId(Long.parseLong(idParam));
            technicianFacade.edit(tech);
        } else if ("delete".equals(action) && idParam != null && !idParam.isEmpty()) {
            Technician toDelete = technicianFacade.find(Long.parseLong(idParam));
            technicianFacade.remove(toDelete);
            resp.sendRedirect("TechnicianServlet.do?action=list");
            return;
        }
        resp.sendRedirect("TechnicianServlet.do?action=list");
    }
}
