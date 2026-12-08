package za.ac.tut.web;

import za.ac.tut.bl.NotificationFacadeLocal;
import za.ac.tut.entities.Notification;
import za.ac.tut.entities.User;
import java.io.IOException;
import java.util.List;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class NotificationServlet extends HttpServlet {

    @EJB
    private NotificationFacadeLocal notificationFacade;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null) {
            resp.sendRedirect("login.jsp");
            return;
        }
        User user = (User) session.getAttribute("user");
        List<Notification> notifs = notificationFacade.findByRecipient(user);
        req.setAttribute("notifications", notifs);
        req.getRequestDispatcher("notifications.jsp").forward(req, resp);
    }
}