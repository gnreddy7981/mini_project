package com.examreg.servlet;

import com.examreg.dao.DBStatusDAO;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

/** Admin-only page showing DB connectivity status and table row counts. */
@WebServlet("/admin/dbcheck")
public class DBCheckServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        DBStatusDAO.Status st = new DBStatusDAO().check();
        String ctx = req.getContextPath();

        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        out.println("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1'>");
        out.println("<title>DB Check</title><link rel='stylesheet' href='" + ctx + "/css/style.css'></head>");
        out.println("<body><header class='topbar'><a class='brand' href='" + ctx + "/admin/dashboard'>ExamReg <span>Admin</span></a>");
        out.println("<nav><a href='" + ctx + "/admin/dashboard'>Dashboard</a>");
        out.println("<a href='" + ctx + "/admin/logout'>Logout</a></nav></header>");
        out.println("<main class='container'><h1>Database Status</h1>");

        if (st.connected) {
            out.println("<div class='alert success'>Database connection is healthy.</div>");
        } else {
            out.println("<div class='alert error'>Database is unreachable: " + esc(st.error) + "</div>");
        }

        out.println("<div class='stats'>");
        stat(out, "Status", st.connected ? "Connected" : "Down");
        if (st.connected) {
            stat(out, "Response", st.responseMillis + " ms");
            for (Map.Entry<String, Long> e : st.counts.entrySet()) stat(out, e.getKey(), String.valueOf(e.getValue()));
        }
        out.println("</div>");

        if (st.connected) {
            out.println("<section class='card'><table><tr><th>Database</th><td>" + esc(st.databaseName) + "</td></tr>");
            out.println("<tr><th>Server version</th><td>" + esc(st.serverVersion) + "</td></tr></table></section>");
        }
        out.println("</main></body></html>");
    }

    private void stat(PrintWriter out, String label, String value) {
        out.println("<div class='stat'><span class='stat-value'>" + esc(value) + "</span><span class='stat-label'>"
                + esc(label) + "</span></div>");
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
