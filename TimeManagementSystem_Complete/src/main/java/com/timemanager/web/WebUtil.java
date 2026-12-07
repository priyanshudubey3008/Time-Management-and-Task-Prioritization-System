package com.timemanager.web;

import com.timemanager.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Set;

/**
 * Small helpers shared by the servlets: HTML escaping, page layout,
 * status validation, session lookup and CSRF token check.
 */
public final class WebUtil {

    public static final String USER = "user";
    public static final String CSRF = "csrf";
    public static final Set<String> STATUSES = Set.of("PENDING", "IN_PROGRESS", "COMPLETED");

    private WebUtil() {}

    /** Escapes text so it can be placed safely inside HTML. */
    public static String escape(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    /** Returns true only for the three allowed task statuses. */
    public static boolean isValidStatus(String status) {
        return status != null && STATUSES.contains(status);
    }

    /** Returns the logged-in user of this request's session, or null. */
    public static User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute(USER);
    }

    /** Returns true if the submitted CSRF token matches the one stored in the session. */
    public static boolean csrfValid(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        String expected = session == null ? null : (String) session.getAttribute(CSRF);
        String actual = req.getParameter(CSRF);
        return expected != null && actual != null && MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), actual.getBytes(StandardCharsets.UTF_8));
    }

    /** Wraps body HTML in a simple styled page. */
    public static String page(String title, String body) {
        return "<!DOCTYPE html><html><head><meta charset=\"UTF-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
                + "<title>" + escape(title) + "</title><style>"
                + "body{font-family:Arial,sans-serif;background:#eaf2f4;margin:0;padding:24px;color:#17202a}"
                + ".box{max-width:880px;margin:0 auto;background:#fff;border-radius:8px;padding:24px}"
                + "h1{color:#0b4f6c;margin-top:0}"
                + "input,select,button{padding:8px;margin:4px 0;font-size:14px}"
                + "button{background:#0b4f6c;color:#fff;border:0;border-radius:4px;cursor:pointer}"
                + "table{width:100%;border-collapse:collapse}th,td{padding:8px;border-bottom:1px solid #ddd;text-align:left}"
                + ".err{color:#b00020}.ok{color:#1b7f3b}form.inline{display:inline}"
                + "</style></head><body><div class=\"box\">" + body + "</div></body></html>";
    }
}
