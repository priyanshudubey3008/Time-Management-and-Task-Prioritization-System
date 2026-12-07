
package com.timemanager.web;

import com.timemanager.dao.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/register")
/**
 * Servlet for user registration; new accounts are always created with the USER role.
 */
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        showForm(req, resp, "");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String name = req.getParameter("name");
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        if (name == null || email == null || password == null
                || name.trim().isEmpty()
                || email.trim().isEmpty()
                || password.length() < 8) {

            showForm(req, resp,
                    "<p class='err'>Enter all details. Password must be at least 8 characters.</p>");
            return;
        }

        try {
            boolean created = new UserDAO().register(
                    name.trim(),
                    email.trim(),
                    password,
                    "USER"
            );

            if (created) {
                resp.sendRedirect(req.getContextPath() + "/login?registered=1");
            } else {
                showForm(req, resp,
                        "<p class='err'>Account could not be created.</p>");
            }

        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            showForm(req, resp,
                    "<p class='err'>This email is already registered.</p>");
        } catch (Exception e) {
            getServletContext().log("Registration failed", e);
            showForm(req, resp,
                    "<p class='err'>Registration failed. Please try again.</p>");
        }
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp,
                          String message) throws IOException {

        resp.setContentType("text/html");
        resp.setCharacterEncoding("UTF-8");

        resp.getWriter().write(WebUtil.page("Create Account",
                "<h1>Time Management System</h1>"
                + "<h2>Create Account</h2>"
                + message
                + "<form method='post' action='" + req.getContextPath() + "/register'>"
                + "<div><input type='text' name='name' placeholder='Full Name' required></div>"
                + "<div><input type='email' name='email' placeholder='Email' required></div>"
                + "<div><input type='password' name='password' placeholder='Password (minimum 8 characters)' minlength='8' required></div>"
                + "<button type='submit'>Create Account</button>"
                + "</form>"
                + "<p>Already have an account? <a href='"
                + req.getContextPath() + "/login'>Login</a></p>"));
    }
}

