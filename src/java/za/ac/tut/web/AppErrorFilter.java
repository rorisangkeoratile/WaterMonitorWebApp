package za.ac.tut.web;

import java.io.IOException;
import javax.ejb.EJBException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class AppErrorFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        try {
            chain.doFilter(request, response);
        } catch (EJBException e) {
            handleError(httpRequest, httpResponse, e,
                    "The database request could not be completed. Please try again.");
        } catch (RuntimeException e) {
            handleError(httpRequest, httpResponse, e,
                    "Something went wrong while loading this page. Please try again.");
        }
    }

    private void handleError(HttpServletRequest request, HttpServletResponse response,
            Exception exception, String message) throws IOException, ServletException {
        exception.printStackTrace();
        if (response.isCommitted()) {
            throw new ServletException(exception);
        }

        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        request.setAttribute("errorTitle", "Page could not be loaded");
        request.setAttribute("errorMessage", message);
        request.setAttribute("errorPath", request.getRequestURI());
        request.getRequestDispatcher("error.jsp").forward(request, response);
    }

    @Override
    public void destroy() {
    }
}
