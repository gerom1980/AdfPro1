package servlets;
 

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;

import java.net.HttpURLConnection;
import java.net.URL;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/getDepartmentsServlet")
public class GetDepartmentsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8"); 
        resp.setContentType("application/json; charset=UTF-8");

        PrintWriter out = resp.getWriter();

        try {
            // Call your Node.js REST service
            URL url = new URL("http://localhost:4000/graphql");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader br =
                    new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));

            String line;
            StringBuilder json = new StringBuilder();

            while ((line = br.readLine()) != null) {
                json.append(line);
            }

            conn.disconnect();

            // Return JSON to ADF client
            out.print(json.toString());

        } catch (Exception e) {
            e.printStackTrace();
            out.print("[]");  // return empty JSON list on error
        }

        out.flush();
        out.close();
    }
}
