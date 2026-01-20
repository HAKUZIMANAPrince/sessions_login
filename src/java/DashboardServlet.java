import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.InputStream;
import java.util.Scanner;


@WebServlet(name = "dashboardServlet", value = "/dashboard")
public class DashboardServlet extends HttpServlet {
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession currentSession = request.getSession(false);
        if (currentSession == null) {
            response.sendRedirect("login?returnUrl=dashboard");
            return;
        }

        response.setContentType("text/html;charset=utf-8");
        
        String page = loadTemplate("dashboard.html");
        Object emailObj = currentSession.getAttribute("email");
        String email = (emailObj != null) ? emailObj.toString() : "User";
        
        page = page.replace("<!-- USER_EMAIL -->", email);

        PrintWriter out = response.getWriter();
        out.println(page);
    }

    public void destroy() {
    }

    private String loadTemplate(String name) {
        try (InputStream is = getClass().getResourceAsStream(name)) {
            if (is == null) return "Error: Template " + name + " not found.";
            try (Scanner scanner = new Scanner(is, "UTF-8")) {
                if (scanner.hasNext()) {
                    return scanner.useDelimiter("\\A").next();
                } else {
                    return "";
                }
            }
        } catch (IOException e) {
            return "Error loading template: " + e.getMessage();
        }
    }
}