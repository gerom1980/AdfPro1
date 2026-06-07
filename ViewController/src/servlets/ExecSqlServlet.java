package servlets;

import java.io.IOException;
import java.sql.Types;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;

import java.util.stream.Collectors;

import javax.naming.InitialContext;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.json.JSONObject;

@WebServlet("/execSql")
public class ExecSqlServlet extends HttpServlet {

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
            throws IOException {

        request.setCharacterEncoding("UTF-8");

        response.setCharacterEncoding("UTF-8");

        response.setContentType(
            "application/json; charset=UTF-8"
        );

        JSONObject body =
            new JSONObject(request.getReader()
            .lines()
            .collect(Collectors.joining()));

        String sql = body.getString("sql");

        String resultValue = null;

        try (Connection conn = getConnection()) {

            CallableStatement stmt =
                conn.prepareCall("{ call exec_single_sql(?,?) }");

            stmt.setString(1, sql);
            stmt.registerOutParameter(2, Types.VARCHAR);

            stmt.execute();

            resultValue = stmt.getString(2);

        } catch (Exception e) {
            e.printStackTrace();
        }

        JSONObject result = new JSONObject();
        result.put("value", resultValue);

        response.getWriter().print(result.toString());
    }
}