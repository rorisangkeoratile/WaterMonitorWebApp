package za.ac.tut.web;

import za.ac.tut.bl.AdminFacadeLocal;
import za.ac.tut.entities.Admin;
import java.io.IOException;
import java.util.List;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class AdminServlet extends HttpServlet {

    @EJB
    private AdminFacadeLocal adminFacade;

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
            List<Admin> admins = adminFacade.findAll();
            req.setAttribute("admins", admins);
            req.getRequestDispatcher("manage_admin.jsp").forward(req, resp);
        } else if ("edit".equals(action)) {
            Long id = Long.parseLong(req.getParameter("id"));
            Admin admin = adminFacade.find(id);
            req.setAttribute("admin", admin);
            req.getRequestDispatcher("admin_form.jsp").forward(req, resp);
        } else {
            req.getRequestDispatcher("admin_form.jsp").forward(req, resp);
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
        Admin admin = new Admin();
        Admin existing = null;
        if ("update".equals(action) && idParam != null && !idParam.isEmpty()) {
            existing = adminFacade.find(Long.parseLong(idParam));
        }
        admin.setFullname(req.getParameter("fullname"));
        admin.setIdno(req.getParameter("idno"));
        admin.setEmail(req.getParameter("email"));
        admin.setPhoneNumber(req.getParameter("phoneNumber"));
        String password = req.getParameter("password");
        if (password != null && !password.trim().isEmpty()) {
            admin.setPassword(PasswordUtil.hash(password));
        } else if (existing != null) {
            admin.setPassword(existing.getPassword());
        }
        admin.setUsertype("Admin");
        admin.setStaffno(req.getParameter("staffno"));

        if ("add".equals(action)) {
            adminFacade.create(admin);
        } else if ("update".equals(action) && idParam != null && !idParam.isEmpty()) {
            admin.setId(Long.parseLong(idParam));
            adminFacade.edit(admin);
        } else if ("delete".equals(action) && idParam != null && !idParam.isEmpty()) {
            Admin toDelete = adminFacade.find(Long.parseLong(idParam));
            adminFacade.remove(toDelete);
            resp.sendRedirect("AdminServlet.do?action=list");
            return;
        }
        resp.sendRedirect("AdminServlet.do?action=list");
    }
}
