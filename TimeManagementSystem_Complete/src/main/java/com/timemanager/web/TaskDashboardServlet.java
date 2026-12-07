
package com.timemanager.web;
import com.timemanager.dao.CategoryDAO;
import com.timemanager.model.Category;
import com.timemanager.dao.TaskDAO;
import com.timemanager.dao.TimeLogDAO;
import com.timemanager.model.Task;
import com.timemanager.model.User;
import com.timemanager.service.PriorityService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;

import java.util.List;

@WebServlet("/dashboard")
/**
 * Servlet that shows the logged-in user's tasks and handles task actions.
 */
public class TaskDashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User user = WebUtil.currentUser(req);

        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String csrf = (String) req.getSession(false)
                .getAttribute(WebUtil.CSRF);

        String ctx = req.getContextPath();

        String notice = "";

        String message = req.getParameter("msg");

        if ("added".equals(message)) {
            notice = "<p class='ok'>Task added successfully.</p>";
        } else if ("deleted".equals(message)) {
            notice = "<p class='ok'>Task deleted successfully.</p>";
        } else if ("started".equals(message)) {
            notice = "<p class='ok'>Timer started.</p>";
        } else if ("stopped".equals(message)) {
            notice = "<p class='ok'>Timer stopped.</p>";
        } else if ("updated".equals(message)) {
            notice = "<p class='ok'>Task status updated.</p>";
        } else if ("error".equals(message)) {
            notice = "<p class='err'>Action could not be completed.</p>";
        }

        try {
            TaskDAO taskDAO = new TaskDAO();
            TimeLogDAO timeDAO = new TimeLogDAO();

            List<Task> tasks = taskDAO.findByUser(user.getUserId());
         List<Category> categories = new CategoryDAO().findAll();

StringBuilder categoryOptions = new StringBuilder();

for (Category category : categories) {
    categoryOptions.append("<option value='")
        .append(category.getCategoryId())
        .append("'>")
        .append(WebUtil.escape(category.getName()))
        .append("</option>");
}
            new PriorityService().calculateAndSort(tasks);

            long totalSeconds =
                    timeDAO.totalSecondsForUser(user.getUserId());

            StringBuilder rows = new StringBuilder();

            for (Task t : tasks) {

                long taskSeconds =
                        timeDAO.totalSecondsForTask(t.getTaskId());

                int activeLogId =
                        timeDAO.getActiveLogId(
                                t.getTaskId(), user.getUserId());

                rows.append("<tr>")
                    .append("<td>")
                    .append(WebUtil.escape(t.getTaskName()))
                    .append("</td>")

                    .append("<td>")
                    .append(t.getDeadline())
                    .append("</td>")

                    .append("<td>")
                    .append(WebUtil.escape(t.getImportance()))
                    .append("</td>")

                    .append("<td>")
                    .append(String.format("%.1f", t.getPriorityScore()))
                    .append("</td>")

                    .append("<td>")
                    .append(WebUtil.escape(t.getStatus()))
                    .append("</td>")

                    .append("<td>")
                    .append(formatDuration(taskSeconds))
                    .append("</td>")

                    .append("<td>");

                // Status update form
                rows.append("<form class='inline' method='post' action='")
                    .append(ctx).append("/dashboard'>")

                    .append(hidden("csrf", csrf))
                    .append(hidden("action", "status"))
                    .append(hidden("taskId", String.valueOf(t.getTaskId())))

                    .append("<select name='status'>");

                for (String s : WebUtil.STATUSES) {
                    rows.append("<option value='").append(s).append("'")
                        .append(s.equals(t.getStatus()) ? " selected" : "")
                        .append(">").append(s).append("</option>");
                }

                rows.append("</select>")
                    .append("<button type='submit'>Update</button>")
                    .append("</form>");

                // Timer form
                if (activeLogId > 0) {

                    rows.append("<form class='inline' method='post' action='")
                        .append(ctx).append("/dashboard'>")

                        .append(hidden("csrf", csrf))
                        .append(hidden("action", "stop"))
                        .append(hidden("logId", String.valueOf(activeLogId)))

                        .append("<button type='submit'>Stop Timer</button>")
                        .append("</form>");

                    rows.append("<p class='ok'>Timer running</p>");

                } else {

                    rows.append("<form class='inline' method='post' action='")
                        .append(ctx).append("/dashboard'>")

                        .append(hidden("csrf", csrf))
                        .append(hidden("action", "start"))
                        .append(hidden("taskId", String.valueOf(t.getTaskId())))

                        .append("<button type='submit'>Start Timer</button>")
                        .append("</form>");
                }

                // Delete form
                rows.append("<form class='inline' method='post' action='")
                    .append(ctx).append("/dashboard'>")

                    .append(hidden("csrf", csrf))
                    .append(hidden("action", "delete"))
                    .append(hidden("taskId", String.valueOf(t.getTaskId())))

                    .append("<button type='submit'>Delete</button>")
                    .append("</form>")

                    .append("</td></tr>");
            }

            if (tasks.isEmpty()) {
                rows.append("<tr><td colspan='7'>No tasks yet. Add your first task below.</td></tr>");
            }

            String body =
                "<h1>Task Dashboard</h1>"
                + "<p>Welcome, " + WebUtil.escape(user.getName()) + "</p>"

                + "<form class='inline' method='post' action='" + ctx + "/logout'>"
                + hidden("csrf", csrf)
                + "<button type='submit'>Logout</button></form>"

                + " <a href='" + ctx + "/dashboard'>"
                + "<button type='button'>Refresh</button></a>"

                + notice

                + "<h2>Add New Task</h2>"

                + "<form method='post' action='" + ctx + "/dashboard'>"
                + hidden("csrf", csrf)
                + hidden("action", "add")

                + "<div><input type='text' name='taskName' "
                + "placeholder='Task Name' maxlength='150' required></div>"

                + "<div><textarea name='description' "
                + "placeholder='Description'></textarea></div>"

                + "<div><label>Deadline: </label>"
                + "<input type='date' name='deadline' required></div>"

                + "<div><label>Importance: </label>"
                + "<select name='importance'>"
                + "<option value='HIGH'>HIGH</option>"
                + "<option value='MEDIUM' selected>MEDIUM</option>"
                + "<option value='LOW'>LOW</option>"
                + "</select></div>"

                + "<div><label>Category: </label>"
+ "<select name='categoryId' required>"
+ "<option value=''>Select Category</option>"
+ categoryOptions
+ "</select></div>"

                + "<button type='submit'>Add Task</button>"
                + "</form>"

                + "<h2>My Tasks</h2>"

                + "<p><b>Total recorded time:</b> "
                + formatDuration(totalSeconds) + "</p>"

                + "<table><tr>"
                + "<th>Task</th><th>Deadline</th>"
                + "<th>Importance</th><th>Priority</th>"
                + "<th>Status</th><th>Time</th><th>Actions</th>"
                + "</tr>"

                + rows
                + "</table>";

            resp.setContentType("text/html");
            resp.setCharacterEncoding("UTF-8");

            resp.getWriter().write(
                    WebUtil.page("Task Dashboard", body));

        } catch (Exception e) {

            getServletContext().log("Dashboard loading failed", e);

            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

            resp.setContentType("text/html");
            resp.getWriter().write(
                    WebUtil.page("Error",
                            "<p class='err'>Unable to load dashboard.</p>"));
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

        if (!WebUtil.csrfValid(req)) {
            resp.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Invalid request token");
            return;
        }

        String action = req.getParameter("action");

        try {
            TaskDAO taskDAO = new TaskDAO();
            TimeLogDAO timeDAO = new TimeLogDAO();

            boolean success = false;
            String result = "error";

            if ("add".equals(action)) {

                String name = req.getParameter("taskName");
                String description = req.getParameter("description");
                String importance = req.getParameter("importance");
                String deadlineText = req.getParameter("deadline");
                int categoryId = Integer.parseInt(req.getParameter("categoryId"));

boolean categoryExists = new CategoryDAO().findAll()
        .stream()
        .anyMatch(c -> c.getCategoryId() == categoryId);

if (!categoryExists) {
    throw new IllegalArgumentException("Invalid category");
}

                if (name == null || name.trim().isEmpty()
                        || deadlineText == null
                        || !("HIGH".equals(importance)
                        || "MEDIUM".equals(importance)
                        || "LOW".equals(importance))) {

                    throw new IllegalArgumentException("Invalid task details");
                }

                LocalDate deadline = LocalDate.parse(deadlineText);

                Task task = new Task(
                        0,
                        user.getUserId(),
                        name.trim(),
                        description == null ? "" : description.trim(),
                        deadline,
                        importance,
                        categoryId,
                        "PENDING",
                        0
                );

                task.setPriorityScore(task.calculatePriorityScore());

                success = taskDAO.add(task) > 0;

                if (success) result = "added";

            } else if ("status".equals(action)) {

                int taskId = Integer.parseInt(req.getParameter("taskId"));
                String status = req.getParameter("status");

                if (!WebUtil.isValidStatus(status)) {
                    throw new IllegalArgumentException("Invalid status");
                }

                success = taskDAO.updateStatus(
                        taskId, user.getUserId(), status);

                if (success) result = "updated";

            } else if ("delete".equals(action)) {

                int taskId = Integer.parseInt(req.getParameter("taskId"));

                success = taskDAO.delete(taskId, user.getUserId());

                if (success) result = "deleted";

            } else if ("start".equals(action)) {

                int taskId = Integer.parseInt(req.getParameter("taskId"));

                success = timeDAO.start(taskId, user.getUserId()) > 0;

                if (success) result = "started";

            } else if ("stop".equals(action)) {

                int logId = Integer.parseInt(req.getParameter("logId"));

                success = timeDAO.stop(logId, user.getUserId());

                if (success) result = "stopped";
            }

            resp.sendRedirect(
                    req.getContextPath() + "/dashboard?msg=" + result);

        } catch (Exception e) {

            getServletContext().log("Dashboard action failed", e);

            resp.sendRedirect(
                    req.getContextPath() + "/dashboard?msg=error");
        }
    }

    private static String hidden(String name, String value) {
        return "<input type='hidden' name='" + name
                + "' value='" + WebUtil.escape(value) + "'>";
    }

    private static String formatDuration(long seconds) {

        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long remainingSeconds = seconds % 60;

        return String.format(
                "%02d:%02d:%02d",
                hours, minutes, remainingSeconds);
    }
}


