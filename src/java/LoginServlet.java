import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.InputStream;
import java.util.Scanner;

@WebServlet(name = "loginServlet", value = "/login")
public class LoginServlet extends HttpServlet {


    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String returnUrl = req.getParameter("returnUrl");

        if (password.equals("123")) {
            HttpSession newSession = req.getSession(true);
            newSession.setAttribute("email", email);
            newSession.setAttribute("password", password);
            newSession.setMaxInactiveInterval(30 * 60);
            if (returnUrl != null) {
                resp.sendRedirect(returnUrl);
            } else {
                resp.sendRedirect("dashboard");
            }
        } else {
            resp.setContentType("text/html;charset=utf-8");
            PrintWriter out = resp.getWriter();
            out.println(getLoginPage("Incorrect email or password", null));
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String returnUrl = req.getParameter("returnUrl");
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        out.println(getLoginPage(null, returnUrl));
    }

    private String getLoginPage(String error, String returnUrl) {
        String page = loadTemplate("login.html");
        
        String returnUrlHtml = (returnUrl != null) ? "<input type=\"hidden\" value=\"" + returnUrl + "\" name=\"returnUrl\">" : "";
        page = page.replace("<!-- RETURN_URL_FIELD -->", returnUrlHtml);
        
        String errorHtml = (error != null) ? "<p style=\"color: var(--md-sys-color-error); text-align: center;\">" + error + "</p>" : "";
        page = page.replace("<!-- ERROR_MESSAGE -->", errorHtml);
        
        return page;
    }

    private String loadTemplate(String name) {
        try (InputStream is = getClass().getResourceAsStream(name)) {
            if (is == null) return "Error: Template " + name + " not found. Make sure it is in the classpath.";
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
