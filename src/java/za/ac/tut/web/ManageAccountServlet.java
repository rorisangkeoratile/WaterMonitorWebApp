package za.ac.tut.web;

import java.io.IOException;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import za.ac.tut.bl.StudentFacadeLocal;
import za.ac.tut.entities.Student;

@WebServlet(name = "ManageAccountServlet", urlPatterns = {"/ManageAccountServlet.do"})
public class ManageAccountServlet extends HttpServlet {

    @EJB
    private StudentFacadeLocal studentFacade;

    private Student getLoggedInStudent(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null || !"Student".equals(session.getAttribute("role"))) {
            return null;
        }
        return (Student) session.getAttribute("user");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Student student = getLoggedInStudent(req);
        if (student == null) {
            resp.sendRedirect("login.jsp");
            return;
        }

        req.setAttribute("student", student);
        req.getRequestDispatcher("manage_account.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Student sessionStudent = getLoggedInStudent(req);
        if (sessionStudent == null) {
            resp.sendRedirect("login.jsp");
            return;
        }

        Student student = studentFacade.find(sessionStudent.getId());
        if (student == null) {
            resp.sendRedirect("login.jsp");
            return;
        }

        String email = req.getParameter("email");
        String phoneNumber = req.getParameter("phoneNumber");
        String password = req.getParameter("password");

        if (email == null || email.trim().isEmpty()
                || phoneNumber == null || phoneNumber.trim().isEmpty()) {
            req.setAttribute("student", student);
            req.setAttribute("error", "Email and phone number are required.");
            req.getRequestDispatcher("manage_account.jsp").forward(req, resp);
            return;
        }

        student.setEmail(email.trim());
        student.setPhoneNumber(phoneNumber.trim());
        if (password != null && !password.trim().isEmpty()) {
            student.setPassword(PasswordUtil.hash(password));
        }
        studentFacade.edit(student);

        req.getSession().setAttribute("user", student);
        req.setAttribute("student", student);
        req.setAttribute("message", "Account updated successfully.");
        req.getRequestDispatcher("manage_account.jsp").forward(req, resp);
    }
}
