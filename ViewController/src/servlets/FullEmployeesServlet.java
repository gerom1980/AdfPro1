package servlets;
 
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.sql.*;

import java.util.stream.Collectors;

import javax.naming.InitialContext;
import javax.sql.DataSource;

import org.json.JSONObject;


@WebServlet("/fullEmployeesServlet")
public class FullEmployeesServlet extends HttpServlet {

    private Connection getConn() throws Exception {
        InitialContext ctx = new InitialContext();
        
        // --- JDBC parameters (from your ADF screenshot) ---
        String dbUrl  = "jdbc:oracle:thin:@localhost:1521/ORCL";
        String dbUser = "ADMIN";
        String dbPass = "ADMIN";   // <- change it
        Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
    
        return   conn  ;
    }

  // ================= GET =================
  protected void doGet(HttpServletRequest req, HttpServletResponse res)
      throws IOException {

    res.setContentType("application/json;charset=UTF-8");
    PrintWriter out = res.getWriter();

    String id = req.getParameter("id");
    int limit = Integer.parseInt(req.getParameter("limit") != null ? req.getParameter("limit") : "6");
    int offset = Integer.parseInt(req.getParameter("offset") != null ? req.getParameter("offset") : "0");

    try (Connection c = getConn()) {

      if (id != null) {
        PreparedStatement ps = c.prepareStatement(
          "SELECT * FROM EMPLOYEES WHERE EMP_ID=?"
        );
        ps.setInt(1, Integer.parseInt(id));
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
          out.print(employeeToJson(rs));
        }
        return;
      }

      PreparedStatement ps = c.prepareStatement(
        "SELECT * FROM EMPLOYEES OFFSET ? ROWS FETCH NEXT ? ROWS ONLY"
      );
      ps.setInt(1, offset);
      ps.setInt(2, limit);

      ResultSet rs = ps.executeQuery();

      out.print("{\"items\":[");
      boolean first = true;
      while (rs.next()) {
        if (!first) out.print(",");
        first = false;
        out.print(employeeToJson(rs));
      }
      out.print("]}");

    } catch (Exception e) {
      res.setStatus(500);
      out.print("{\"error\":\"" + e.getMessage() + "\"}");
    }
  }

  // ================= POST =================
  protected void doPost(HttpServletRequest req, HttpServletResponse res)
      throws IOException {

    JSONObject json = new JSONObject(req.getReader().lines().collect(Collectors.joining()));

    try (Connection c = getConn()) {
      PreparedStatement ps = c.prepareStatement(
        "INSERT INTO EMPLOYEES (EMP_ID, EMP_NAME, SALARY, DEPT_ID, HIRE_DATE) " +
        "VALUES (EMP_SEQ.NEXTVAL, ?, ?, ?, ?)"
      );

      ps.setString(1, json.getString("EMP_NAME"));
      ps.setBigDecimal(2, json.getBigDecimal("SALARY"));
      ps.setInt(3, json.getInt("DEPT_ID"));
      ps.setDate(4, Date.valueOf(json.getString("HIRE_DATE")));

      ps.executeUpdate();
      c.commit();
    } catch (SQLException e) {
        } catch (Exception e) {
        }
    }

  // ================= PUT =================
  protected void doPut(HttpServletRequest req, HttpServletResponse res)
      throws IOException {

    String id = req.getParameter("id");
    JSONObject json = new JSONObject(req.getReader().lines().collect(Collectors.joining()));

    try (Connection c = getConn()) {
      PreparedStatement ps = c.prepareStatement(
        "UPDATE EMPLOYEES SET EMP_NAME=?, SALARY=?, DEPT_ID=?, HIRE_DATE=? WHERE EMP_ID=?"
      );

      ps.setString(1, json.getString("EMP_NAME"));
      ps.setBigDecimal(2, json.getBigDecimal("SALARY"));
      ps.setInt(3, json.getInt("DEPT_ID"));
      ps.setDate(4, Date.valueOf(json.getString("HIRE_DATE")));
      ps.setInt(5, Integer.parseInt(id));

      ps.executeUpdate();
      c.commit();
    } catch (SQLException e) {
        } catch (Exception e) {
        }
    }

  // ================= DELETE =================
  protected void doDelete(HttpServletRequest req, HttpServletResponse res)
      throws IOException {

    String id = req.getParameter("id");

    try (Connection c = getConn()) {
      PreparedStatement ps =
        c.prepareStatement("DELETE FROM EMPLOYEES WHERE EMP_ID=?");
      ps.setInt(1, Integer.parseInt(id));
      ps.executeUpdate();
      c.commit();
    } catch (SQLException e) {
        } catch (Exception e) {
        }
    }

  private String employeeToJson(ResultSet rs) throws SQLException {
    return "{"
      + "\"EMP_ID\":" + rs.getInt("EMP_ID") + ","
      + "\"EMP_NAME\":\"" + rs.getString("EMP_NAME") + "\","
      + "\"SALARY\":" + rs.getBigDecimal("SALARY") + ","
      + "\"DEPT_ID\":" + rs.getInt("DEPT_ID") + ","
      + "\"HIRE_DATE\":\"" + rs.getDate("HIRE_DATE") + "\""
      + "}";
  }
}

