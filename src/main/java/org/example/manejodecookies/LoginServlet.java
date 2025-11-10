package org.example.manejodecookies;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Optional;

@WebServlet({"/login", "/login.html"})
public class LoginServlet extends HttpServlet {

    final static String USERNAME = "admin";
    final static String PASSWORD = "12345";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Revisar si hay cookie
        Cookie[] cookies = req.getCookies() != null ? req.getCookies() : new Cookie[0];
        Optional<String> cookieOptional = Arrays.stream(cookies)
                .filter(c -> "username".equals(c.getName()))
                .map(Cookie::getValue)
                .findAny();

        if (cookieOptional.isPresent()) {
            // Usuario logueado
            resp.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = resp.getWriter()) {
                out.println("<!DOCTYPE html>");
                out.println("<html>");
                out.println("<head><meta charset='UTF-8'><title>Bienvenido</title></head>");
                out.println("<body>");
                out.println("<h1>Bienvenido " + cookieOptional.get() + "!</h1>");
                out.println("<a href='" + req.getContextPath() + "/producto'>Ver Productos</a><br>");
                out.println("<a href='" + req.getContextPath() + "/logout'>Cerrar sesión</a>");
                out.println("</body>");
                out.println("</html>");
            }
        } else {
            // No hay cookie → mostrar login
            getServletContext().getRequestDispatcher("/login.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = req.getParameter("user");
        String password = req.getParameter("password");

        if (USERNAME.equals(username) && PASSWORD.equals(password)) {
            // Crear cookie
            Cookie cookie = new Cookie("username", username);
            cookie.setMaxAge(60 * 60); // 1 hora
            cookie.setPath("/"); // importante para eliminar luego
            resp.addCookie(cookie);

            resp.sendRedirect(req.getContextPath() + "/producto");
        } else {
            resp.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = resp.getWriter()) {
                out.println("<!DOCTYPE html>");
                out.println("<html>");
                out.println("<head><meta charset='UTF-8'><title>Error</title></head>");
                out.println("<body>");
                out.println("<h1>Credenciales incorrectas</h1>");
                out.println("<a href='" + req.getContextPath() + "/login'>Volver al login</a>");
                out.println("</body>");
                out.println("</html>");
            }
        }
    }
}
