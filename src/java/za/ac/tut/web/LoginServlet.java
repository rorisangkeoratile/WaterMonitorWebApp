package za.ac.tut.web;

import java.io.IOException;
import java.util.Calendar;
import javax.ejb.EJB;
import javax.ejb.EJBException;
import javax.persistence.NoResultException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import za.ac.tut.bl.AdminFacadeLocal;
import za.ac.tut.bl.EnrollmentMaintenanceService;
import za.ac.tut.bl.StudentFacadeLocal;
import za.ac.tut.bl.TechnicianFacadeLocal;
import za.ac.tut.bl.UserFacadeLocal;
import za.ac.tut.entities.Admin;
import za.ac.tut.entities.Student;
import za.ac.tut.entities.Technician;
import za.ac.tut.entities.User;

public class LoginServlet extends HttpServlet {

    @EJB
    private StudentFacadeLocal studentFacade;
    @EJB
    private AdminFacadeLocal adminFacade;
    @EJB
    private TechnicianFacadeLocal technicianFacade;
    @EJB
    private UserFacadeLocal userFacade;
    @EJB
    private EnrollmentMaintenanceService enrollmentMaintenanceService;

    private volatile String lastEnrollmentCleanupDate;

    private void showLoginError(HttpServletRequest req, HttpServletResponse resp, String role, String error)
            throws ServletException, IOException {
        req.setAttribute("selectedRole", role);
        req.setAttribute(role + "Error", error);
        req.getRequestDispatcher("login.jsp").forward(req, resp);
    }

    private boolean hasCause(Throwable throwable, Class causeType) {
        Throwable current = throwable;
        while (current != null) {
            if (causeType.isInstance(current)) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

@Override
protected void doPost(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {
     
    String role = req.getParameter("role"); 
    HttpSession session = req.getSession();
    runEnrollmentCleanupIfNeeded();

    try {
        if ("student".equals(role)) {
            String studentNumber = req.getParameter("student_number");
            String password = req.getParameter("student_password");

            Student student = studentFacade.findByStudentNo(studentNumber);

            if (!PasswordUtil.verify(password, student.getPassword())) {
                showLoginError(req, resp, role, "Password is incorrect.");
                return;
            }
            upgradeLegacyPassword(student, password);

            session.setAttribute("user", student);
            session.setAttribute("role", "Student");
            resp.sendRedirect("student_dashboard.jsp");

        } else if ("admin".equals(role)) {
            String adminKey = req.getParameter("staff_number");
            String password = req.getParameter("admin_password");

            Admin admin = adminFacade.findByStaffno(adminKey);

            if (!PasswordUtil.verify(password, admin.getPassword())) {
                showLoginError(req, resp, role, "Password is incorrect.");
                return;
            }
            upgradeLegacyPassword(admin, password);

            session.setAttribute("user", admin);
            session.setAttribute("role", "Admin");
            resp.sendRedirect("admin_dashboard.jsp");

        } else if ("technician".equals(role)) {
            // New logic for Technician
            Integer techId = Integer.parseInt(req.getParameter("technician_id"));
            String pass = req.getParameter("tech_password");

            Technician tech = technicianFacade.findByTechnicianId(techId);

            if (!PasswordUtil.verify(pass, tech.getPassword())) {
                showLoginError(req, resp, role, "Password is incorrect.");
                return;
            }
            upgradeLegacyPassword(tech, pass);

            session.setAttribute("user", tech);
            session.setAttribute("role", "Technician"); // Required for MaintenanceServlet
            resp.sendRedirect("technician_dashboard.jsp");
        }
    } catch (NoResultException e) {
        if ("student".equals(role)) {
            showLoginError(req, resp, role, "Student does not exist.");
        } else if ("admin".equals(role)) {
            showLoginError(req, resp, role, "Admin does not exist.");
        } else if ("technician".equals(role)) {
            showLoginError(req, resp, role, "Technician does not exist.");
        } else {
            showLoginError(req, resp, "student", "Please select a valid role.");
        }
    } catch (EJBException e) {
        if (hasCause(e, NoResultException.class)) {
            if ("student".equals(role)) {
                showLoginError(req, resp, role, "Student does not exist.");
            } else if ("admin".equals(role)) {
                showLoginError(req, resp, role, "Admin does not exist.");
            } else if ("technician".equals(role)) {
                showLoginError(req, resp, role, "Technician does not exist.");
            } else {
                showLoginError(req, resp, "student", "Please select a valid role.");
            }
            return;
        }
        e.printStackTrace();
        if ("student".equals(role)) {
            showLoginError(req, resp, role, "Student login is temporarily unavailable. Please try again.");
        } else if ("admin".equals(role)) {
            showLoginError(req, resp, role, "Admin login is temporarily unavailable. Please try again.");
        } else if ("technician".equals(role)) {
            showLoginError(req, resp, role, "Technician login is temporarily unavailable. Please try again.");
        } else {
            showLoginError(req, resp, "student", "Login is temporarily unavailable. Please try again.");
        }
    } catch (NumberFormatException e) {
        showLoginError(req, resp, "technician", "Technician ID must be a number.");
    }
}

    private void upgradeLegacyPassword(User user, String plainPassword) {
        if (!PasswordUtil.isHashed(user.getPassword())) {
            user.setPassword(PasswordUtil.hash(plainPassword));
            userFacade.edit(user);
        }
    }

    private void runEnrollmentCleanupIfNeeded() {
        String today = todayKey();
        if (today.equals(lastEnrollmentCleanupDate)) {
            return;
        }

        synchronized (this) {
            if (today.equals(lastEnrollmentCleanupDate)) {
                return;
            }

            try {
                enrollmentMaintenanceService.expirePreviousYearEnrollments();
                lastEnrollmentCleanupDate = today;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private String todayKey() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int dayOfYear = calendar.get(Calendar.DAY_OF_YEAR);
        return year + "-" + dayOfYear;
    }
  
}
