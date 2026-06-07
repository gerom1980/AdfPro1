package servlets;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.sql.*;
import javax.naming.InitialContext;
import javax.sql.DataSource;

@WebServlet("/employees")
public class EmployeesServlet extends HttpServlet {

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
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8"); 
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        String empId = req.getParameter("empId");
        String deptId = req.getParameter("deptId");
        String minSalary = req.getParameter("minSalary");

        StringBuilder sql = new StringBuilder(
            "SELECT EMP_ID, EMP_NAME, SALARY, DEPT_ID, HIRE_DATE FROM EMPLOYEES WHERE 1=1"
        );

        if (empId != null) sql.append(" AND EMP_ID = ?");
        if (deptId != null) sql.append(" AND DEPT_ID = ?");
        if (minSalary != null) sql.append(" AND SALARY >= ?");

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            int idx = 1;
            if (empId != null) ps.setInt(idx++, Integer.parseInt(empId));
            if (deptId != null) ps.setInt(idx++, Integer.parseInt(deptId));
            if (minSalary != null) ps.setBigDecimal(idx++, new java.math.BigDecimal(minSalary));

            ResultSet rs = ps.executeQuery();

            out.print("{\"items\":[");
            boolean first = true;

            while (rs.next()) {
                if (!first) out.print(",");
                first = false;

                out.print("{");
                out.print("\"EMP_ID\":" + rs.getInt("EMP_ID") + ",");
                out.print("\"EMP_NAME\":\"" + rs.getString("EMP_NAME") + "\",");
                out.print("\"SALARY\":" + rs.getBigDecimal("SALARY") + ",");
                out.print("\"DEPT_ID\":" + rs.getInt("DEPT_ID") + ",");
                out.print("\"HIRE_DATE\":\"" + rs.getDate("HIRE_DATE") + "\"");
                out.print("}");
            }
            out.print("]}");

        } catch (Exception e) {
            resp.setStatus(500);
            out.print("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
