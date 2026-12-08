package za.ac.tut.web;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Date;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.ejb.EJB;
import javax.ejb.EJBException;
import za.ac.tut.bl.AdminFacadeLocal;
import za.ac.tut.bl.StudentFacadeLocal;
import za.ac.tut.bl.TechnicianFacadeLocal;
import za.ac.tut.bl.UserFacadeLocal;
import za.ac.tut.entities.Admin;
import za.ac.tut.entities.Student;
import za.ac.tut.entities.Technician;
import za.ac.tut.entities.User;

@WebServlet(name = "ForgotPasswordServlet", urlPatterns = {"/ForgotPasswordServlet.do"})
public class ForgotPasswordServlet extends HttpServlet {

    private static final long OTP_VALID_MILLIS = 10 * 60 * 1000;

    @PersistenceContext(unitName = "WaterMonitorWebAppV1PU")
    private EntityManager em;
    @EJB
    private UserFacadeLocal userFacade;
    @EJB
    private StudentFacadeLocal studentFacade;
    @EJB
    private AdminFacadeLocal adminFacade;
    @EJB
    private TechnicianFacadeLocal technicianFacade;
    @EJB
    private RecoveryNotificationService recoveryNotificationService;

    private final RecoveryEmailService emailService = new RecoveryEmailService();
    private final SecureRandom random = new SecureRandom();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String role = req.getParameter("role");
        req.setAttribute("selectedRole", isValidRole(role) ? role : "student");
        req.getRequestDispatcher("forgot_password.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if ("requestOtp".equals(action)) {
            requestOtp(req, resp);
        } else if ("resetPassword".equals(action)) {
            resetPassword(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private void requestOtp(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String role = req.getParameter("role");
        String identifier = req.getParameter("identifier");
        req.setAttribute("selectedRole", role);

        try {
            User user = findUserByIdentifier(role, identifier);
            if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
                showRequestError(req, resp, "This account does not have an email address saved.");
                return;
            }

            String otp = String.format("%06d", random.nextInt(1000000));
            HttpSession session = req.getSession();
            session.setAttribute("resetUserId", user.getId());
            session.setAttribute("resetRole", role);
            session.setAttribute("resetOtp", otp);
            session.setAttribute("resetOtpExpires", new Date().getTime() + OTP_VALID_MILLIS);

            String subject = "Water Monitor Password Reset OTP";
            String message = "Your Water Monitor password reset OTP is " + otp + ". It expires in 10 minutes.";
            emailService.sendEmail(user.getEmail(), user.getFullname(), subject, message);
            recoveryNotificationService.createRecoveryNotification("PASSWORD_RECOVERY", message, user);

            req.setAttribute("otpSent", Boolean.TRUE);
            req.setAttribute("maskedEmail", maskEmail(user.getEmail()));
            if (!emailService.isConfigured()) {
                req.setAttribute("devOtp", otp);
                req.setAttribute("emailNotice", "Brevo is not configured in GlassFish, so this OTP is shown for development testing.");
            }
            req.getRequestDispatcher("forgot_password.jsp").forward(req, resp);
        } catch (NoResultException e) {
            showRequestError(req, resp, notFoundMessage(role));
        } catch (Exception e) {
            showRequestError(req, resp, "Unable to send OTP email: " + e.getMessage());
        }
    }

    private void resetPassword(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("resetUserId") == null) {
            showResetError(req, resp, "Please request an OTP first.");
            return;
        }

        String otp = req.getParameter("otp");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");
        Long expires = (Long) session.getAttribute("resetOtpExpires");
        String expectedOtp = (String) session.getAttribute("resetOtp");
        String role = (String) session.getAttribute("resetRole");

        req.setAttribute("selectedRole", role);
        req.setAttribute("otpSent", Boolean.TRUE);

        if (expires == null || new Date().getTime() > expires) {
            clearResetSession(session);
            showResetError(req, resp, "OTP expired. Please request a new one.");
            return;
        }

        if (!expectedOtp.equals(otp)) {
            showResetError(req, resp, "OTP is incorrect.");
            return;
        }

        if (password == null || password.trim().isEmpty() || !password.equals(confirmPassword)) {
            showResetError(req, resp, "Passwords are required and must match.");
            return;
        }

        Long userId = (Long) session.getAttribute("resetUserId");
        try {
            boolean updated = updatePasswordForRole(role, userId, password);
            if (!updated) {
                clearResetSession(session);
                showResetError(req, resp, "Account could not be found.");
                return;
            }
            clearResetSession(session);
        } catch (EJBException e) {
            showResetError(req, resp, "Password could not be updated. Please choose a different password and try again.");
            return;
        } catch (Exception e) {
            showResetError(req, resp, "Password could not be updated. Please try again.");
            return;
        }

        req.setAttribute("message", "Password updated successfully. You can log in now.");
        req.getRequestDispatcher("login.jsp").forward(req, resp);
    }
    
    private boolean updatePasswordForRole(String role, Long userId, String password) {
        if ("student".equals(role)) {
            Student student = studentFacade.find(userId);
            if (student == null) {
                return false;
            }
            student.setPassword(PasswordUtil.hash(password));
            studentFacade.edit(student);
            return true;
        } else if ("admin".equals(role)) {
            Admin admin = adminFacade.find(userId);
            if (admin == null) {
                return false;
            }
            admin.setPassword(PasswordUtil.hash(password));
            adminFacade.edit(admin);
            return true;
        } else if ("technician".equals(role)) {
            Technician technician = technicianFacade.find(userId);
            if (technician == null) {
                return false;
            }
            technician.setPassword(PasswordUtil.hash(password));
            technicianFacade.edit(technician);
            return true;
        }
        
        User user = userFacade.find(userId);
        if (user == null) {
            return false;
        }
        user.setPassword(PasswordUtil.hash(password));
        userFacade.edit(user);
        return true;
    }

    private User findUserByIdentifier(String role, String identifier) {
        if ("student".equals(role)) {
            return em.createQuery("SELECT s FROM Student s WHERE s.studentNo = :identifier", Student.class)
                    .setParameter("identifier", identifier)
                    .getSingleResult();
        } else if ("admin".equals(role)) {
            return em.createQuery("SELECT a FROM Admin a WHERE a.staffno = :identifier", Admin.class)
                    .setParameter("identifier", identifier)
                    .getSingleResult();
        } else if ("technician".equals(role)) {
            Integer technicianId = Integer.parseInt(identifier);
            return em.createQuery("SELECT t FROM Technician t WHERE t.technicianId = :identifier", Technician.class)
                    .setParameter("identifier", technicianId)
                    .getSingleResult();
        }
        throw new NoResultException();
    }

    private boolean isValidRole(String role) {
        return "student".equals(role) || "admin".equals(role) || "technician".equals(role);
    }

    private String notFoundMessage(String role) {
        if ("admin".equals(role)) {
            return "Admin key does not exist.";
        } else if ("technician".equals(role)) {
            return "Technician ID does not exist.";
        }
        return "Student number does not exist.";
    }

    private String maskEmail(String email) {
        int atIndex = email.indexOf("@");
        if (atIndex <= 1) {
            return email;
        }
        return email.charAt(0) + "******" + email.substring(atIndex);
    }

    private void showRequestError(HttpServletRequest req, HttpServletResponse resp, String error)
            throws ServletException, IOException {
        req.setAttribute("requestError", error);
        req.getRequestDispatcher("forgot_password.jsp").forward(req, resp);
    }

    private void showResetError(HttpServletRequest req, HttpServletResponse resp, String error)
            throws ServletException, IOException {
        req.setAttribute("resetError", error);
        req.getRequestDispatcher("forgot_password.jsp").forward(req, resp);
    }

    private void clearResetSession(HttpSession session) {
        session.removeAttribute("resetUserId");
        session.removeAttribute("resetRole");
        session.removeAttribute("resetOtp");
        session.removeAttribute("resetOtpExpires");
    }
}
