
package com.timemanager.web;

import com.timemanager.dao.CategoryDAO;
import com.timemanager.dao.TaskDAO;
import com.timemanager.dao.UserDAO;
import com.timemanager.model.User;
import com.timemanager.model.Category;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;



@WebServlet("/admin")
/**
 * Servlet for the admin dashboard (users and categories); restricted to the ADMIN role.
 */
public class AdminDashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User user = WebUtil.currentUser(req);

        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }

        try {
            // UserDAO userDAO = new UserDAO();
            // CategoryDAO categoryDAO = new CategoryDAO();

            // List<User> users = userDAO.findAllUsers();
            // List<Category> categories = categoryDAO.findAll();

            UserDAO userDAO = new UserDAO();
CategoryDAO categoryDAO = new CategoryDAO();
TaskDAO taskDAO = new TaskDAO();

List<User> users = userDAO.findAllUsers();
List<Category> categories = categoryDAO.findAll();

Map<String, Integer> statusCounts =
        taskDAO.getTaskStatusCounts();

int pendingTasks = statusCounts.get("PENDING");
int inProgressTasks = statusCounts.get("IN_PROGRESS");
int completedTasks = statusCounts.get("COMPLETED");

int totalTasks =
        pendingTasks + inProgressTasks + completedTasks;

            String csrfToken = WebUtil.escape(
                (String) req.getSession(false).getAttribute(WebUtil.CSRF)
            );

            StringBuilder content = new StringBuilder();

            String message = req.getParameter("message");
            String error = req.getParameter("error");

            if (message != null) {
                content.append("<p class='ok'>")
                    .append(WebUtil.escape(message))
                    .append("</p>");
            }

            if (error != null) {
                content.append("<p class='err'>")
                    .append(WebUtil.escape(error))
                    .append("</p>");
            }

            content.append("<h1>Admin Dashboard</h1>");
            content.append("<p>Welcome, ")
                .append(WebUtil.escape(user.getName()))
                .append("</p>");

            // Dashboard Statistics
            content.append("<div class='card'>");
            content.append("<h2>Admin Panel</h2>");
            content.append("<p>Manage and monitor the Time Management System.</p>");
            content.append("<h3>Total Users: ")
                .append(users.size()).append("</h3>");
            content.append("<h3>Total Categories: ")
                .append(categories.size()).append("</h3>");
            content.append("</div>");



            // Prioritization Rules
            content.append("<div class='card'>");
            content.append("<h2>Task Prioritization Rules</h2>");
            content.append("<p>Tasks are prioritized using importance and deadline.</p>");

            content.append("<table border='1' cellpadding='10' cellspacing='0'>");
            content.append("<tr><th>Rule</th><th>Score</th><th>Weight</th></tr>");
            content.append("<tr><td>HIGH Importance</td><td>100</td><td rowspan='3'>60%</td></tr>");
            content.append("<tr><td>MEDIUM Importance</td><td>60</td></tr>");
            content.append("<tr><td>LOW Importance</td><td>30</td></tr>");
            content.append("<tr><td>Deadline (today or overdue)</td><td>100</td><td rowspan='2'>40%</td></tr>");
            content.append("<tr><td>Future deadline</td><td>Based on remaining days</td></tr>");
            content.append("</table>");

            content.append("<p><b>Final Priority Score = ");
            content.append("(Importance Score × 0.6) + ");
            content.append("(Deadline Score × 0.4)</b></p>");
            content.append("</div>");


            // Task Performance Graph
            content.append("<div class='card'>");
            content.append("<h2>Task Performance Overview</h2>");

            content.append("<h3>Total Tasks: ")
                .append(totalTasks)
                .append("</h3>");

            content.append("<div style='display:flex;gap:15px;flex-wrap:wrap;'>");

            // Pending
            content.append("<div style='flex:1;min-width:130px;background:#fff3cd;padding:15px;border-radius:8px;'>");
            content.append("<h3>Pending</h3><h2>")
                .append(pendingTasks)
                .append("</h2></div>");

            // In Progress
            content.append("<div style='flex:1;min-width:130px;background:#cfe2ff;padding:15px;border-radius:8px;'>");
            content.append("<h3>In Progress</h3><h2>")
                .append(inProgressTasks)
                .append("</h2></div>");

            // Completed
            content.append("<div style='flex:1;min-width:130px;background:#d1e7dd;padding:15px;border-radius:8px;'>");
            content.append("<h3>Completed</h3><h2>")
                .append(completedTasks)
                .append("</h2></div>");

            content.append("</div>");

            content.append("<h3>Task Status Graph</h3>");

            int maxTasks = Math.max(1, totalTasks);

            content.append("<p>Pending</p>");
            content.append("<div style='background:#eee;height:22px;border-radius:5px;'>");
            content.append("<div style='background:#e0a800;height:22px;width:")
                .append(pendingTasks * 100 / maxTasks)
                .append("%;border-radius:5px;'></div></div>");

            content.append("<p>In Progress</p>");
            content.append("<div style='background:#eee;height:22px;border-radius:5px;'>");
            content.append("<div style='background:#0d6efd;height:22px;width:")
                .append(inProgressTasks * 100 / maxTasks)
                .append("%;border-radius:5px;'></div></div>");

            content.append("<p>Completed</p>");
            content.append("<div style='background:#eee;height:22px;border-radius:5px;'>");
            content.append("<div style='background:#198754;height:22px;width:")
                .append(completedTasks * 100 / maxTasks)
                .append("%;border-radius:5px;'></div></div>");

            content.append("</div>");



            // User Management
            content.append("<div class='card'>");
            content.append("<h2>User Management</h2>");
            content.append("<table border='1' cellpadding='10' cellspacing='0'>");

            content.append("<tr>")
                .append("<th>User ID</th>")
                .append("<th>Name</th>")
                .append("<th>Email</th>")
                .append("<th>Role</th>")
                .append("</tr>");

            for (User u : users) {
                content.append("<tr>")
                    .append("<td>").append(u.getUserId()).append("</td>")
                    .append("<td>").append(WebUtil.escape(u.getName())).append("</td>")
                    .append("<td>").append(WebUtil.escape(u.getEmail())).append("</td>")
                    .append("<td>").append(WebUtil.escape(u.getRole())).append("</td>")
                    .append("</tr>");
            }

            content.append("</table>");
            content.append("</div>");

            // Category Management
            content.append("<div class='card'>");
            content.append("<h2>Category Management</h2>");
            content.append("<p>Total Categories: ")
                .append(categories.size()).append("</p>");

            // Add Category
            content.append("<h3>Add New Category</h3>");
            content.append("<form method='post' action='")
                .append(req.getContextPath()).append("/admin'>");

            content.append("<input type='hidden' name='")
                .append(WebUtil.CSRF)
                .append("' value='").append(csrfToken).append("'>");

            content.append("<input type='hidden' name='action' value='add'>");

            content.append("<input type='text' name='categoryName' ")
                .append("placeholder='Enter category name' maxlength='50' required>");

            content.append("<br><textarea name='description' ")
                .append("placeholder='Enter category description' ")
                .append("maxlength='255' rows='3'></textarea>");

            content.append("<br><button type='submit'>Add Category</button>");
            content.append("</form>");

            // Existing Categories
            content.append("<h3>Existing Categories</h3>");
            content.append("<table border='1' cellpadding='8' cellspacing='0'>");
            content.append("<tr>")
                .append("<th>Category ID</th>")
                .append("<th>Category Name</th>")
                .append("<th>Description</th>")
                .append("<th>Actions</th>")
                .append("</tr>");

            for (Category category : categories) {

                content.append("<tr>");

                content.append("<td>")
                    .append(category.getCategoryId())
                    .append("</td>");

                content.append("<td>");

                // Update Category Form
                content.append("<form method='post' action='")
                    .append(req.getContextPath())
                    .append("/admin'>");

                content.append("<input type='hidden' name='")
                    .append(WebUtil.CSRF)
                    .append("' value='").append(csrfToken).append("'>");

                content.append("<input type='hidden' name='action' value='update'>");

                content.append("<input type='hidden' name='categoryId' value='")
                    .append(category.getCategoryId())
                    .append("'>");

                content.append("<input type='text' name='categoryName' ")
                    .append("value='")
                    .append(WebUtil.escape(category.getName()))
                    .append("' maxlength='50' required>");

                content.append("</td>");

                content.append("<td>");

                content.append("<textarea name='description' ")
                    .append("maxlength='255' rows='2'>")
                    .append(WebUtil.escape(
                        category.getDescription() == null
                            ? "" : category.getDescription()
                    ))
                    .append("</textarea>");

                content.append("</td>");

                content.append("<td>");

                content.append("<button type='submit'>Update</button>");
                content.append("</form>");

                // Delete Category Form
                content.append("<form method='post' action='")
                    .append(req.getContextPath())
                    .append("/admin'>");

                content.append("<input type='hidden' name='")
                    .append(WebUtil.CSRF)
                    .append("' value='").append(csrfToken).append("'>");

                content.append("<input type='hidden' name='action' value='delete'>");

                content.append("<input type='hidden' name='categoryId' value='")
                    .append(category.getCategoryId())
                    .append("'>");

                content.append("<button type='submit'>Delete</button>");
                content.append("</form>");

                content.append("</td>");
                content.append("</tr>");
            }

            content.append("</table>");
            content.append("</div>");

            // Logout
            content.append("<p><a href='")
                .append(req.getContextPath())
                .append("/logout'>Logout</a></p>");

            resp.setContentType("text/html");
            resp.setCharacterEncoding("UTF-8");

            resp.getWriter().write(
                WebUtil.page("Admin Dashboard", content.toString())
            );

        } catch (Exception e) {
            throw new ServletException(
                "Unable to load admin dashboard.", e
            );
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User user = WebUtil.currentUser(req);

        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }

        if (!WebUtil.csrfValid(req)) {
            resp.sendError(
                HttpServletResponse.SC_FORBIDDEN,
                "Invalid security token. Please refresh the page."
            );
            return;
        }

        String action = req.getParameter("action");

        try {
            CategoryDAO categoryDAO = new CategoryDAO();

            if ("add".equals(action) || "update".equals(action)) {

                String name = req.getParameter("categoryName");
                String description = req.getParameter("description");

                if (name == null || name.trim().isEmpty()) {
                    redirectWithMessage(req, resp, "error",
                        "Category name cannot be empty.");
                    return;
                }

                if (name.trim().length() > 50) {
                    redirectWithMessage(req, resp, "error",
                        "Category name must be within 50 characters.");
                    return;
                }

                if (description != null && description.length() > 255) {
                    redirectWithMessage(req, resp, "error",
                        "Description must be within 255 characters.");
                    return;
                }

                if ("add".equals(action)) {

                    categoryDAO.add(name.trim(), description);

                    redirectWithMessage(req, resp, "message",
                        "Category added successfully.");

                } else {

                    int id = Integer.parseInt(req.getParameter("categoryId"));

                    boolean updated = categoryDAO.update(
                        id, name.trim(), description
                    );

                    if (updated) {
                        redirectWithMessage(req, resp, "message",
                            "Category updated successfully.");
                    } else {
                        redirectWithMessage(req, resp, "error",
                            "Category not found.");
                    }
                }

            } else if ("delete".equals(action)) {

                int id = Integer.parseInt(req.getParameter("categoryId"));

                boolean deleted = categoryDAO.delete(id);

                if (deleted) {
                    redirectWithMessage(req, resp, "message",
                        "Category deleted successfully.");
                } else {
                    redirectWithMessage(req, resp, "error",
                        "Category not found.");
                }

            } else {
                redirectWithMessage(req, resp, "error",
                    "Invalid action.");
            }

        } catch (SQLException e) {

            String errorMessage = e.getMessage();

            if (errorMessage != null
                    && errorMessage.contains("tasks are assigned")) {

                redirectWithMessage(req, resp, "error",
                    "Cannot delete this category because tasks are assigned to it.");

            } else if (errorMessage != null
                    && errorMessage.contains("already exists")) {

                redirectWithMessage(req, resp, "error",
                    "This category already exists.");

            } else {
                throw new ServletException(
                    "Category operation failed.", e
                );
            }

        } catch (NumberFormatException e) {

            redirectWithMessage(req, resp, "error",
                "Invalid category ID.");
        }
    }

    private void redirectWithMessage(
            HttpServletRequest req,
            HttpServletResponse resp,
            String type,
            String message) throws IOException {

        resp.sendRedirect(
            req.getContextPath() + "/admin?"
                + type + "="
                + java.net.URLEncoder.encode(
                    message,
                    java.nio.charset.StandardCharsets.UTF_8
                )
        );
    }
}

