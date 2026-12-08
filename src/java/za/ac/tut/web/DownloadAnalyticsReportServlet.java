package za.ac.tut.web;

import java.io.IOException;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import za.ac.tut.bl.AnalyticsResult;
import za.ac.tut.bl.AnalyticsServiceLocal;
import za.ac.tut.entities.Tank;
import za.ac.tut.entities.User;

public class DownloadAnalyticsReportServlet extends HttpServlet {

    @EJB
    private AnalyticsServiceLocal analyticsService;

    private final AnalyticsReportPdfGenerator pdfGenerator = new AnalyticsReportPdfGenerator();
    private final RecoveryEmailService emailService = new RecoveryEmailService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendRedirect("login.jsp");
            return;
        }

        String tankIdParam = req.getParameter("tankId");
        if (tankIdParam == null || tankIdParam.trim().isEmpty()) {
            redirectToAnalytics(resp, null, "No tank was selected for the report.", true);
            return;
        }

        try {
            Long tankId = Long.parseLong(tankIdParam);
            User user = (User) session.getAttribute("user");
            AnalyticsResult analytics = analyticsService.analyzeTank(tankId);
            Tank tank = analytics.getTank();
            if (tank == null) {
                redirectToAnalytics(resp, tankId, "Report could not be created because the tank was not found.", true);
                return;
            }

            byte[] pdf = pdfGenerator.generate(analytics);
            String subject = "Analytics report for " + tank.getTankName();
            String message = "Hello " + user.getFullname() + ",\n\n"
                    + "Your requested analytics report for " + tank.getTankName()
                    + " is attached as a PDF.\n\nSmartJojo Water Monitor";

            emailService.sendEmailWithAttachment(
                    user.getEmail(),
                    user.getFullname(),
                    subject,
                    message,
                    "analytics-report-tank-" + tank.getId() + ".pdf",
                    "application/pdf",
                    pdf);

            redirectToAnalytics(resp, tankId, "Analytics report was emailed to " + user.getEmail() + ".", false);
        } catch (NumberFormatException e) {
            redirectToAnalytics(resp, null, "Invalid tank selected for the report.", true);
        } catch (Exception e) {
            redirectToAnalytics(resp, tankIdParam, "The analytics report could not be emailed: " + clean(e.getMessage()), true);
        }
    }

    private void redirectToAnalytics(HttpServletResponse resp, Object tankId, String message, boolean error)
            throws IOException {
        StringBuilder url = new StringBuilder("AnalyticsServlet.do");
        if (tankId != null) {
            url.append("?tankId=").append(tankId);
            url.append(error ? "&reportError=" : "&reportMessage=");
        } else {
            url.append(error ? "?reportError=" : "?reportMessage=");
        }
        url.append(java.net.URLEncoder.encode(message, "UTF-8"));
        resp.sendRedirect(url.toString());
    }

    private String clean(String value) {
        return value != null && !value.trim().isEmpty() ? value : "Unexpected email error.";
    }
}
