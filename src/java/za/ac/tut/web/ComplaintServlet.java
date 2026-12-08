package za.ac.tut.web;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.ejb.EJB;
import javax.ejb.EJBException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import za.ac.tut.bl.ComplaintFacadeLocal;
import za.ac.tut.bl.TankFacadeLocal;
import za.ac.tut.entities.Complaint;
import za.ac.tut.entities.Tank;
import za.ac.tut.entities.Technician;
import za.ac.tut.entities.User;

public class ComplaintServlet extends HttpServlet {

    @EJB
    private ComplaintFacadeLocal complaintFacade;
    @EJB
    private TankFacadeLocal tankFacade;

    private String role(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null ? (String) session.getAttribute("role") : null;
    }

    private User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null ? (User) session.getAttribute("user") : null;
    }

    private boolean canLodgeComplaint(HttpServletRequest req) {
        String role = role(req);
        return "Admin".equals(role) || "Student".equals(role);
    }

    private boolean isTechnician(HttpServletRequest req) {
        return "Technician".equals(role(req));
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp, String error)
            throws ServletException, IOException {
        req.setAttribute("error", error);
        try {
            req.setAttribute("tanks", tankFacade.findAll());
        } catch (EJBException e) {
            e.printStackTrace();
            req.setAttribute("tanks", new ArrayList<Tank>());
            if (error == null) {
                req.setAttribute("error", "Tanks could not be loaded. Please refresh or try again.");
            }
        }
        req.getRequestDispatcher("complaint_form.jsp").forward(req, resp);
    }

    private void showComplaintList(HttpServletRequest req, HttpServletResponse resp, List<Complaint> complaints, String error)
            throws ServletException, IOException {
        req.setAttribute("error", error);
        req.setAttribute("complaints", complaints);
        req.getRequestDispatcher("complaint_list.jsp").forward(req, resp);
    }

    private void showTechnicianList(HttpServletRequest req, HttpServletResponse resp, List<Complaint> complaints, String error)
            throws ServletException, IOException {
        req.setAttribute("error", error);
        req.setAttribute("complaints", complaints);
        req.getRequestDispatcher("technician_complaints.jsp").forward(req, resp);
    }

    private Technician currentTechnician(User user) {
        return user instanceof Technician ? (Technician) user : null;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = currentUser(req);
        if (user == null) {
            resp.sendRedirect("login.jsp");
            return;
        }

        String action = req.getParameter("action");
        if ("technicianList".equals(action)) {
            if (!isTechnician(req)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            try {
                req.setAttribute("complaints", complaintFacade.findForTechnician(user.getId()));
            } catch (EJBException e) {
                e.printStackTrace();
                showTechnicianList(req, resp, new ArrayList<Complaint>(),
                        "Complaints could not be loaded. Please refresh or try again.");
                return;
            }
            String message = (String) req.getSession().getAttribute("complaintMessage");
            String error = (String) req.getSession().getAttribute("complaintError");
            req.getSession().removeAttribute("complaintMessage");
            req.getSession().removeAttribute("complaintError");
            req.setAttribute("message", message);
            req.setAttribute("error", error);
            req.getRequestDispatcher("technician_complaints.jsp").forward(req, resp);
            return;
        }

        if (!canLodgeComplaint(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        if ("add".equals(action)) {
            showForm(req, resp, null);
        } else {
            try {
                if ("Admin".equals(role(req)) || "Student".equals(role(req))) {
                    req.setAttribute("complaints", complaintFacade.findAllForAdmin());
                } else {
                    req.setAttribute("complaints", complaintFacade.findBySubmittedUser(user.getId()));
                }
            } catch (EJBException e) {
                e.printStackTrace();
                showComplaintList(req, resp, new ArrayList<Complaint>(),
                        "Complaints could not be loaded. Please refresh or try again.");
                return;
            }
            req.getRequestDispatcher("complaint_list.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = currentUser(req);
        if (user == null) {
            resp.sendRedirect("login.jsp");
            return;
        }

        String action = req.getParameter("action");
        if ("add".equals(action)) {
            addComplaint(req, resp, user);
        } else if ("updateStatus".equals(action)) {
            updateStatus(req, resp, user);
        } else if ("resolve".equals(action)) {
            resolveComplaint(req, resp, user);
        } else {
            resp.sendRedirect("ComplaintServlet.do?action=list");
        }
    }

    private void addComplaint(HttpServletRequest req, HttpServletResponse resp, User user)
            throws ServletException, IOException {
        if (!canLodgeComplaint(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        Long tankId;
        try {
            tankId = Long.parseLong(req.getParameter("tankId"));
        } catch (NumberFormatException e) {
            showForm(req, resp, "Please select a valid tank.");
            return;
        }

        Tank tank;
        try {
            tank = tankFacade.find(tankId);
        } catch (EJBException e) {
            e.printStackTrace();
            showForm(req, resp, "Selected tank could not be loaded. Please try again.");
            return;
        }
        if (tank == null) {
            showForm(req, resp, "Selected tank was not found.");
            return;
        }

        String type = req.getParameter("complaintType");
        String description = req.getParameter("description");
        if (type == null || type.trim().isEmpty() || description == null || description.trim().isEmpty()) {
            showForm(req, resp, "Please enter the complaint type and description.");
            return;
        }

        Complaint complaint = new Complaint();
        complaint.setComplaintType(type.trim());
        complaint.setDescription(description.trim());
        complaint.setStatus(Complaint.STATUS_INCOMPLETE);
        complaint.setCreatedDate(new Date());
        complaint.setSubmittedBy(user);
        complaint.setTank(tank);
            try {
                complaintFacade.create(complaint);
            } catch (EJBException e) {
                e.printStackTrace();
                showForm(req, resp, "Complaint could not be saved. Please try again.");
                return;
            }
        resp.sendRedirect("ComplaintServlet.do?action=list");
    }

    private void updateStatus(HttpServletRequest req, HttpServletResponse resp, User user)
            throws IOException {
        if (!isTechnician(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        Technician technician = currentTechnician(user);
        if (technician == null) {
            req.getSession().setAttribute("complaintError", "Your technician session is invalid. Please log in again.");
            resp.sendRedirect("ComplaintServlet.do?action=technicianList");
            return;
        }

        Complaint complaint = complaintFromRequest(req);
        String status = req.getParameter("status");
        if (complaint != null
                && isTechnicianStatus(status)) {
            complaint.setStatus(status);
            complaint.setTechnician(technician);
            try {
                complaintFacade.edit(complaint);
                req.getSession().setAttribute("complaintMessage", "Complaint status updated.");
            } catch (EJBException e) {
                e.printStackTrace();
                req.getSession().setAttribute("complaintError", "Complaint status could not be updated. Please try again.");
            }
        } else {
            req.getSession().setAttribute("complaintError", "Please choose a valid complaint status.");
        }
        resp.sendRedirect("ComplaintServlet.do?action=technicianList");
    }

    private void resolveComplaint(HttpServletRequest req, HttpServletResponse resp, User user)
            throws IOException {
        if (!isTechnician(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        Technician technician = currentTechnician(user);
        if (technician == null) {
            req.getSession().setAttribute("complaintError", "Your technician session is invalid. Please log in again.");
            resp.sendRedirect("ComplaintServlet.do?action=technicianList");
            return;
        }

        Complaint complaint = complaintFromRequest(req);
        if (complaint != null) {
            complaint.setStatus(Complaint.STATUS_RESOLVED);
            complaint.setTechnician(technician);
            try {
                complaintFacade.edit(complaint);
                req.getSession().setAttribute("complaintMessage", "Complaint marked as resolved.");
            } catch (EJBException e) {
                e.printStackTrace();
                req.getSession().setAttribute("complaintError", "Complaint could not be marked as resolved. Please try again.");
            }
        } else {
            req.getSession().setAttribute("complaintError", "Complaint was not found.");
        }
        resp.sendRedirect("ComplaintServlet.do?action=technicianList");
    }

    private boolean isTechnicianStatus(String status) {
        return Complaint.STATUS_COMPLETE.equals(status)
                || Complaint.STATUS_IN_PROGRESS.equals(status)
                || Complaint.STATUS_INCOMPLETE.equals(status);
    }

    private Complaint complaintFromRequest(HttpServletRequest req) {
        try {
            return complaintFacade.find(Long.parseLong(req.getParameter("id")));
        } catch (NumberFormatException | EJBException e) {
            e.printStackTrace();
            return null;
        }
    }
}
