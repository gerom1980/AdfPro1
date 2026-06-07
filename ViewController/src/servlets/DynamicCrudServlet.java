package servlets;
 

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.CallableStatement;
import java.sql.Connection;

import java.sql.DriverManager;

import javax.naming.InitialContext;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.sql.DataSource;

@WebServlet("/dynamicCrudServlet") 
public class DynamicCrudServlet extends HttpServlet {
 
    private Connection getConnection() throws Exception {
        InitialContext ctx = new InitialContext();
        
        // --- JDBC parameters (from your ADF screenshot) ---
        String dbUrl  = "jdbc:oracle:thin:@localhost:1521/ORCL";
        String dbUser = "ADMIN";
        String dbPass = "ADMIN";   // <- change it
        Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
    
        return   conn  ;
    }
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        response.setCharacterEncoding("UTF-8");

        response.setContentType(
            "application/json; charset=UTF-8"
        );
        //response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        StringBuilder jsonBuilder = new StringBuilder();
        String line;

        try (BufferedReader reader = request.getReader()) {
            while ((line = reader.readLine()) != null) {
                jsonBuilder.append(line);
            }
        }

        String jsonInput = jsonBuilder.toString();
        System.err.print("\n /dynamicCrudServlet jsonInput >>>>> "+jsonInput);
        Connection conn = null;
        CallableStatement stmt = null;

        try { 
            conn = getConnection();

            //stmt = conn.prepareCall("{ call dynamic_crud(?) }");//sync_json_crud
            stmt = conn.prepareCall("{ call sync_json_crud(?) }");//sync_json_crud
            stmt.setString(1, jsonInput);  // pass JSON as CLOB/string
            stmt.execute();

            out.write("{\"status\":\"SUCCESS\"}");

        } catch (Exception e) {
            e.printStackTrace();
            out.write("{\"status\":\"ERROR\",\"message\":\"" + e.getMessage() + "\"}");
        } finally {
            try { if (stmt != null) stmt.close(); } catch (Exception ignored) {}
            try { if (conn != null) conn.close(); } catch (Exception ignored) {}
        }
    }
}
