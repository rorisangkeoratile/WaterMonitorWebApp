package za.ac.tut.web;

import java.io.IOException;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import za.ac.tut.bl.AnalyticsResult;
import za.ac.tut.bl.AnalyticsServiceLocal;

@WebServlet(name = "AnalyticsServlet", urlPatterns = {"/AnalyticsServlet.do", "/AnalyticsServlet"})
public class AnalyticsServlet extends HttpServlet {

    @EJB
    private AnalyticsServiceLocal analyticsService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("role") == null) {
            resp.sendRedirect("login.jsp");
            return;
        }

        String tankIdParam = req.getParameter("tankId");
        if (tankIdParam == null || tankIdParam.trim().isEmpty()) {
            req.setAttribute("error", "No tank was selected.");
            req.getRequestDispatcher("analytics.jsp").forward(req, resp);
            return;
        }

        try {
            Long tankId = Long.parseLong(tankIdParam);
            AnalyticsResult result = analyticsService.analyzeTank(tankId);
            req.setAttribute("analytics", result);
            req.setAttribute("reportMessage", req.getParameter("reportMessage"));
            req.setAttribute("reportError", req.getParameter("reportError"));
            req.getRequestDispatcher("analytics.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            req.setAttribute("error", "Invalid tank selected.");
            req.getRequestDispatcher("analytics.jsp").forward(req, resp);
        } catch (Exception e) {
            req.setAttribute("error", "Analytics cannot run yet. Check the database tables, procedure, and JDBC connection.");
            req.getRequestDispatcher("analytics.jsp").forward(req, resp);
        }
    }
}
