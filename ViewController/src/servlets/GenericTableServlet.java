package servlets;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Clob;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.json.JSONObject;
import org.json.JSONArray;

@WebServlet("/genericTableServlet")
public class GenericTableServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // ===============================
    // DB CONNECTION
    // ===============================
    private Connection getConnection() throws Exception {
        String dbUrl  = "jdbc:oracle:thin:@localhost:1521/ORCL";
        String dbUser = "ADMIN";
        String dbPass = "ADMIN";
        return DriverManager.getConnection(dbUrl, dbUser, dbPass);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8"); 
        response.setContentType("application/json;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {

            // ===============================
            // READ JSON BODY
            // ===============================
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = request.getReader()) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }

            JSONObject payload = new JSONObject(sb.toString());

            String tableName = payload.getString("TABLE_NAME");
            int page         = payload.optInt("PAGE", 1);
            int pageSize     = payload.optInt("PAGE_SIZE", 10);

            String filterJson = payload.optString("filterJson", null);
            if (filterJson == null || filterJson.trim().isEmpty()) {
                filterJson = "[]";
            }

            int offset = (page - 1) * pageSize;

            System.err.println("\n TABLE_NAME genericTableServlet : " + tableName);
            System.err.println("\n PAGE        : " + page);
            System.err.println("\n PAGE_SIZE   : " + pageSize);
            System.err.println("\n FILTER_JSON : " + filterJson);
            System.err.println("\n ");

            // ===============================
            // SQL
            // ===============================
           /* String countSql =
                "SELECT COUNT(*) " +
                "FROM TABLE(ADMIN.search_table_dynamic_col_name(?, ?))";*/
            
           String countSql =
                           "SELECT ADMIN.search_table_dynamic_fast(?,?) FROM dual";
            
            String dataSql =
                "SELECT * " +
                "FROM TABLE(ADMIN.search_table_dynamic_col_name(?, ?)) " +
                "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

            JSONArray rows = new JSONArray();
            int total = 0;

            try (Connection conn = getConnection()) {

                // ===============================
                // TOTAL COUNT
                // ===============================
                try (PreparedStatement cps = conn.prepareStatement(countSql)) {

                    cps.setString(1, tableName);
                    cps.setString(2, filterJson);
                    System.err.print("tableName >>>> genericTableServlet "+tableName);

                    try (ResultSet crs = cps.executeQuery()) {
                        if (crs.next()) {
                            total = crs.getInt(1);
                        }
                    }
                }
                System.err.print("total >>>> "+total);

                // ===============================
                // DATA
                // ===============================
                try (PreparedStatement ps = conn.prepareStatement(dataSql)) {

                    ps.setString(1, tableName);
                    ps.setString(2, filterJson);
                    ps.setInt(3, offset);
                    ps.setInt(4, pageSize);

                    try (ResultSet rs = ps.executeQuery()) {

                        int colCount = rs.getMetaData().getColumnCount();

                        while (rs.next()) {

                            JSONObject row = new JSONObject();

                            for (int i = 1; i <= colCount; i++) {

                                String colName = rs.getMetaData().getColumnLabel(i);
                                Object value  = rs.getObject(i);

                                // ===============================
                                // CLOB JSON SUPPORT
                                // ===============================
                                if (value instanceof Clob
                                        && "JSON_TEXT".equalsIgnoreCase(colName)) {

                                    Clob clob = (Clob) value;
                                    String jsonText =
                                            clob.getSubString(1, (int) clob.length());

                                    JSONObject jsonObj = new JSONObject(jsonText);

                                        for (java.util.Iterator<String> it = jsonObj.keys(); it.hasNext();) {
                                            String key = it.next();
                                            row.put(key, jsonObj.get(key));
                                        }

                                } else {
                                    row.put(colName, value);
                                }
                            }

                            rows.put(row);
                        }
                    }
                }
            }

            // ===============================
            // FINAL RESPONSE
            // ===============================
            JSONObject result = new JSONObject();
            result.put("data", rows);
            result.put("total", total);

            out.print(result.toString());

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().print(
                new JSONObject().put("error", e.getMessage()).toString()
            );
        }
    }
}
