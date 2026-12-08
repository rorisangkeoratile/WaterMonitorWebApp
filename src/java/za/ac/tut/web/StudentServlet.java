package za.ac.tut.web;

import za.ac.tut.bl.StudentFacadeLocal;
import za.ac.tut.bl.EnrollmentMaintenanceService;
import za.ac.tut.entities.Student;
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


public class StudentServlet extends HttpServlet {

    @EJB
    private StudentFacadeLocal studentFacade;
    @EJB
    private EnrollmentMaintenanceService enrollmentMaintenanceService;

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
            enrollmentMaintenanceService.expirePreviousYearEnrollments();
            List<Student> students = studentFacade.findAll();
            req.setAttribute("students", students);
            req.getRequestDispatcher("student_list.jsp").forward(req, resp);
        } else if ("edit".equals(action)) {
            Long id = Long.parseLong(req.getParameter("id"));
            Student student = studentFacade.find(id);
            req.setAttribute("student", student);
            req.getRequestDispatcher("student_form.jsp").forward(req, resp);
        } else {
            req.getRequestDispatcher("student_form.jsp").forward(req, resp);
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
        Student s = new Student();
        Student existing = null;
        if ("update".equals(action) && idParam != null && !idParam.isEmpty()) {
            existing = studentFacade.find(Long.parseLong(idParam));
        }
        if ("delete".equals(action) && idParam != null && !idParam.isEmpty()) {
            Student toDelete = studentFacade.find(Long.parseLong(idParam));
            studentFacade.remove(toDelete);
            resp.sendRedirect("StudentServlet.do?action=list");
            return;
        }

        String idno = req.getParameter("idno");
        if (idno == null || !idno.matches("\\d{13}")) {
            req.setAttribute("error", "ID Number must be exactly 13 digits.");
            if ("update".equals(action) && existing != null) {
                req.setAttribute("student", existing);
            }
            req.getRequestDispatcher("student_form.jsp").forward(req, resp);
            return;
        }

        s.setFullname(req.getParameter("fullname"));
        s.setIdno(idno);
        s.setEmail(req.getParameter("email"));
        s.setPhoneNumber(req.getParameter("phoneNumber"));
        String password = req.getParameter("studentPassword");
        if (password != null && !password.trim().isEmpty()) {
            s.setPassword(PasswordUtil.hash(password));
        } else if (existing != null) {
            s.setPassword(existing.getPassword());
        }
        s.setUsertype("Student");
        s.setStudentNo(req.getParameter("studentNo"));
        Boolean isEnrolled = Boolean.parseBoolean(req.getParameter("isEnrolled"));
        s.setIsEnrolled(isEnrolled);
        s.setEnrolledTime(resolveEnrolledDate(existing, isEnrolled));

        if ("add".equals(action)) {
            studentFacade.create(s);
        } else if ("update".equals(action) && idParam != null && !idParam.isEmpty()) {
            s.setId(Long.parseLong(idParam));
            studentFacade.edit(s);
        }
        resp.sendRedirect("StudentServlet.do?action=list");
    }

    private Date resolveEnrolledDate(Student existing, Boolean isEnrolled) {
        if (existing == null || existing.getEnrolledTime() == null) {
            return new Date();
        }
        if (Boolean.TRUE.equals(isEnrolled) && !Boolean.TRUE.equals(existing.getIsEnrolled())) {
            return new Date();
        }
        return existing.getEnrolledTime();
    }
}
