
package com.timemanager.web;

import com.timemanager.dao.UserDAO;
import com.timemanager.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.UUID;

@WebServlet("/login")
/**
 * Servlet for user login; checks the BCrypt password and starts a session.
 */
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User currentUser = WebUtil.currentUser(req);

        if (currentUser != null) {
            if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) {
                resp.sendRedirect(req.getContextPath() + "/admin");
            } else {
                resp.sendRedirect(req.getContextPath() + "/dashboard");
            }
            return;
        }

        String message = "1".equals(req.getParameter("loggedOut"))
                ? "<p class=\"ok\">You have been logged out.</p>" : "";

        showForm(req, resp, message, HttpServletResponse.SC_OK);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String email = req.getParameter("email") == null
                ? "" : req.getParameter("email").trim();

        String password = req.getParameter("password") == null
                ? "" : req.getParameter("password");

        if (email.isEmpty() || password.isEmpty()) {
            showForm(req, resp,
                    "<p class=\"err\">Email and password are required.</p>",
                    HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            User user = new UserDAO().login(email, password);

            if (user == null) {
                showForm(req, resp,
                        "<p class=\"err\">Invalid email or password.</p>",
                        HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }

            // Create a new session after login
            HttpSession old = req.getSession(false);

            if (old != null) {
                old.invalidate();
            }

            HttpSession session = req.getSession(true);
            session.setMaxInactiveInterval(30 * 60);
            session.setAttribute(WebUtil.USER, user);
            session.setAttribute(WebUtil.CSRF, UUID.randomUUID().toString());

            // Role-based redirection
            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                resp.sendRedirect(req.getContextPath() + "/admin");
            } else {
                resp.sendRedirect(req.getContextPath() + "/dashboard");
            }

        
} catch (Exception e) {
    e.printStackTrace();

    showForm(req, resp,
            "<p class=\"err\">Unable to process login. Please try again later.</p>",
            HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
}

    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp,
                          String message, int status) throws IOException {

        resp.setStatus(status);
        resp.setContentType("text/html");
        resp.setCharacterEncoding("UTF-8");

        resp.getWriter().write(WebUtil.page("Login",
                "<h1>Time Management System</h1><h2>Login</h2>" + message
                + "<form method=\"post\" action=\"" + req.getContextPath() + "/login\">"
                + "<div><input type=\"email\" name=\"email\" placeholder=\"Email\" required></div>"
                + "<div><input type=\"password\" name=\"password\" placeholder=\"Password\" required></div>"
                + "<button type=\"submit\">Login</button></form>"
                + "<p>Don't have an account? <a href=\""
                + req.getContextPath() + "/register\">Create Account</a></p>"));
    }
}

