package servlets;

import java.io.IOException;
import java.io.PrintWriter;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import org.json.JSONArray;
import org.json.JSONObject;

@WebServlet("/dynamicLOV")
public class DynamicLOV extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json; charset=UTF-8");
        PrintWriter out = response.getWriter();

        String table   = request.getParameter("table");
        String idCol   = request.getParameter("id");
        String descCol = request.getParameter("desc");
        String filter  = request.getParameter("filter");
        String limit   = request.getParameter("limit");

        String q = request.getParameter("q");
        System.out.print("q >>>>>>>>>>>>> "+q);

         if (limit == null || !limit.matches("\\d+")) {
            limit = "10";
        }

        // Validate inputs
        if (!isSafe(table) || !isSafe(idCol) || !isSafe(descCol)) {
            out.write("{\"error\":\"Invalid parameters\"}");
            return;
        }

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ").append(idCol).append(", ").append(descCol)
           .append(" FROM ").append(table);

        boolean hasFilter = (filter != null && !filter.trim().isEmpty());

        if (hasFilter) {
            sql.append(" WHERE UPPER(").append(descCol).append(") LIKE UPPER('%'||?||'%')");
        }
        //FETCH FIRST 50 ROWS ONLY
        sql.append(" ORDER BY ").append(descCol)
           .append(" FETCH FIRST ").append(limit).append(" ROWS ONLY");

        JSONArray itemsArray = new JSONArray();

        // --- JDBC parameters (from your ADF screenshot) ---
        String dbUrl  = "jdbc:oracle:thin:@localhost:1521/ORCL";
        String dbUser = "ADMIN";
        String dbPass = "ADMIN";   // <- change it

        try {
            Class.forName("oracle.jdbc.OracleDriver");

            try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
                 PreparedStatement ps = conn.prepareStatement(sql.toString())) {

                if (hasFilter) {
                    ps.setString(1, filter + "%");
                }

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        JSONObject row = new JSONObject();
                        row.put("id", rs.getString(1));
                        row.put("description", rs.getString(2));
                        itemsArray.put(row);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            out.write("{\"error\":\"" + e.getMessage() + "\"}");
            return;
        }

        JSONObject result = new JSONObject();
        result.put("items", itemsArray);
        out.write(result.toString());
    }

    // Prevent SQL injection
    private boolean isSafe(String v) {
        return v != null && v.matches("^[A-Za-z0-9_]+$");
    }
}
