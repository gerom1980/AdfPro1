package servlets;
 

import java.io.IOException;
import java.io.PrintWriter;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.sql.DataSource;

@WebServlet("/pagesServlet") 
public class PagesServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

   /* private Connection getConnection() throws Exception {
        Context ctx = new InitialContext();
        DataSource ds = (DataSource) ctx.lookup("java:comp/env/jdbc/YourDS");
        return ds.getConnection();
    }*/
    
    private Connection getConnection() throws Exception {
        InitialContext ctx = new InitialContext();
        
        // --- JDBC parameters (from your ADF screenshot) ---
        String dbUrl  = "jdbc:oracle:thin:@localhost:1521/ORCL";
        String dbUser = "ADMIN";
        String dbPass = "ADMIN";   // <- change it
        Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
    
        return   conn  ;
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8"); 
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String tableName = request.getParameter("tableName"); // APP_PAGES
        String filterJson = request.getParameter("filterJson"); // []
        System.err.print("\n filterJson pagesServlet>>> "+filterJson);
        if (tableName == null) {
            tableName = "APP_PAGES";
        }
        if (filterJson == null) {
            filterJson = "[]";
        }
        
        

        String sql =
            "SELECT * FROM TABLE(ADMIN.search_table_dynamic_col_name(?, ?))";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tableName);
            ps.setString(2, filterJson);

            ResultSet rs = ps.executeQuery();

            out.print("[");
            boolean firstRow = true;

            while (rs.next()) {
                if (!firstRow) {
                    out.print(",");
                }
                firstRow = false;

                out.print("{");
                int colCount = rs.getMetaData().getColumnCount();

                for (int i = 1; i <= colCount; i++) {
                    if (i > 1) out.print(",");

                    String colName = rs.getMetaData().getColumnLabel(i);
                    String value = rs.getString(i);

                    out.print("\"" + colName + "\":");
                    if (value == null) {
                        out.print("null");
                    } else {
                        out.print("\"" + value.replace("\"", "\\\"") + "\"");
                    }
                }
                out.print("}");
            }

            out.print("]");

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"" + e.getMessage() + "\"}");
        }

        out.flush();
    }
}