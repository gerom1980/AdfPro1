package servlets;
 

import java.io.IOException;
import java.io.PrintWriter;

import java.sql.CallableStatement;
import java.sql.Clob;
import java.sql.Connection;

import java.sql.DriverManager;

import javax.naming.Context;
import javax.naming.InitialContext;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import javax.sql.DataSource;

@WebServlet("/dynamicFormServlet")
public class DynamicFormServlet extends HttpServlet {

    private static final String SQL =
        "{ ? = call GET_FORM_JSON_M(?) }";

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String formId = request.getParameter("formId");
        System.out.print("\n formId>>>>"+formId);

        if (formId == null || formId.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                               "Missing formId parameter");
            return;
        }
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8"); 
        response.setContentType("application/json;charset=UTF-8");

        try (
            Connection conn = getConnection();
            CallableStatement stmt = conn.prepareCall(SQL)
        ) {
            stmt.registerOutParameter(1, java.sql.Types.CLOB);
            stmt.setString(2, formId);

            stmt.execute();

            Clob clob = stmt.getClob(1);
            String json = clobToString(clob);

            PrintWriter out = response.getWriter();
            out.print(json);
            out.flush();

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                e.getMessage()
            );
        }
    }

    // 🔹 Convert CLOB → String
    private String clobToString(Clob clob) throws Exception {
        if (clob == null) return "{}";
        return clob.getSubString(1, (int) clob.length());
    }

 
    
    private Connection getConnection() throws Exception {
        InitialContext ctx = new InitialContext();
        
        // --- JDBC parameters (from your ADF screenshot) ---
        String dbUrl  = "jdbc:oracle:thin:@localhost:1521/ORCL";
        String dbUser = "ADMIN";
        String dbPass = "ADMIN";   // <- change it
        Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
    
        return   conn  ;
    }
}

