package za.ac.tut.web;

import java.io.IOException;
import javax.ejb.EJB;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import za.ac.tut.entities.Admin;
import za.ac.tut.entities.Student;
import za.ac.tut.entities.Technician;
import za.ac.tut.entities.User;

@WebServlet(name = "ForgotIdentifierServlet", urlPatterns = {"/ForgotIdentifierServlet.do"})
public class ForgotIdentifierServlet extends HttpServlet {

    @PersistenceContext(unitName = "WaterMonitorWebAppV1PU")
    private EntityManager em;
    @EJB
    private RecoveryNotificationService recoveryNotificationService;

    private final RecoveryEmailService emailService = new RecoveryEmailService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String role = req.getParameter("role");
        req.setAttribute("selectedRole", isValidRole(role) ? role : "student");
        req.getRequestDispatcher("forgot_identifier.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String role = req.getParameter("role");
        String idno = req.getParameter("idno");
        req.setAttribute("selectedRole", role);

        try {
            User user = findUserByIdno(role, idno);
            if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
                showError(req, resp, "This account does not have an email address saved.");
                return;
            }

            String detail = recoveredDetail(role, user);
            String subject = "Water Monitor " + detailLabel(role) + " Recovery";
            String message = "Your Water Monitor " + detailLabel(role) + " is: " + detail;
            emailService.sendEmail(user.getEmail(), user.getFullname(), subject, message);
            recoveryNotificationService.createRecoveryNotification("ACCOUNT_RECOVERY", message, user);

            req.setAttribute("message", detailLabel(role) + " sent to " + maskEmail(user.getEmail()) + ".");
            if (!emailService.isConfigured()) {
                req.setAttribute("devDetail", detail);
            }
            req.getRequestDispatcher("forgot_identifier.jsp").forward(req, resp);
        } catch (NoResultException e) {
            showError(req, resp, "No " + detailLabel(role).toLowerCase() + " account exists for that ID number.");
        } catch (NumberFormatException e) {
            showError(req, resp, "Invalid role selected.");
        } catch (Exception e) {
            showError(req, resp, "Unable to send recovery email: " + e.getMessage());
        }
    }

    private User findUserByIdno(String role, String idno) {
        if ("student".equals(role)) {
            return em.createQuery("SELECT s FROM Student s WHERE s.idno = :idno", Student.class)
                    .setParameter("idno", idno)
                    .getSingleResult();
        } else if ("admin".equals(role)) {
            return em.createQuery("SELECT a FROM Admin a WHERE a.idno = :idno", Admin.class)
                    .setParameter("idno", idno)
                    .getSingleResult();
        } else if ("technician".equals(role)) {
            return em.createQuery("SELECT t FROM Technician t WHERE t.idno = :idno", Technician.class)
                    .setParameter("idno", idno)
                    .getSingleResult();
        }
        throw new NoResultException();
    }

    private String recoveredDetail(String role, User user) {
        if ("student".equals(role)) {
            return ((Student) user).getStudentNo();
        } else if ("admin".equals(role)) {
            return ((Admin) user).getStaffno();
        }
        return String.valueOf(((Technician) user).getTechnicianId());
    }

    private String detailLabel(String role) {
        if ("admin".equals(role)) {
            return "Admin key";
        } else if ("technician".equals(role)) {
            return "Technician ID";
        }
        return "Student number";
    }

    private boolean isValidRole(String role) {
        return "student".equals(role) || "admin".equals(role) || "technician".equals(role);
    }

    private String maskEmail(String email) {
        int atIndex = email.indexOf("@");
        if (atIndex <= 1) {
            return email;
        }
        return email.charAt(0) + "******" + email.substring(atIndex);
    }

    private void showError(HttpServletRequest req, HttpServletResponse resp, String error)
            throws ServletException, IOException {
        req.setAttribute("error", error);
        req.getRequestDispatcher("forgot_identifier.jsp").forward(req, resp);
    }
}
