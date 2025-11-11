package org.example.manejodecookies;
/*
 * Clase: LoginServlet
 * Descripción: Servlet encargado de gestionar el inicio de sesión mediante cookies.
 * Si existe una cookie "username" se considera sesión iniciada y se muestra
 * un mensaje de bienvenida; si no, se reenvía al formulario login.jsp.
 *
 * Autores: Erick Sanguña, Ian Morales, Jesús Viera
 * Fecha: 10/11/2025
 *
 * Tema relevante: Manejo de Cookies en Servlets - Control de sesión y persistencia simple.
 */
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

    // Credenciales "hardcodeadas" usadas para la simulación de autenticación.
    final static String USERNAME = "admin";
    final static String PASSWORD = "12345";

    /*
     * doGet:
     * Recupera cookies de la petición.
     * Busca una cookie llamada "username".
     * Si la encuentra, considera al usuario logueado y escribe una respuesta HTML de bienvenida.
     * Si no la encuentra, reenvía al recurso /login.jsp para mostrar el formulario de login.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Obtener cookies; si no hay cookies, usar un arreglo vacío para evitar NullPointerException.
        Cookie[] cookies = req.getCookies() != null ? req.getCookies() : new Cookie[0];

        // Buscar la cookie con nombre "username" y extraer su valor (el nombre de usuario).
        Optional<String> cookieOptional = Arrays.stream(cookies)
                .filter(c -> "username".equals(c.getName()))
                .map(Cookie::getValue)
                .findAny();

        if (cookieOptional.isPresent()) {
            // Caso: cookie presente → usuario "logueado".
            resp.setContentType("text/html;charset=UTF-8");

            // Usamos try-with-resources para asegurar el cierre del PrintWriter.
            try (PrintWriter out = resp.getWriter()) {
                out.println("<!DOCTYPE html>");
                out.println("<html>");
                out.println("<head><meta charset='UTF-8'><title>Bienvenido</title></head>");
                out.println("<body>");

                // Mensaje de bienvenida. NOTA: línea sin modificar, solo comentada.
                out.println("<h1>Bienvenido su inicio de sesion fue un exito <span style='color:red;'>"
                        + cookieOptional.get() + "</span>!</h1>");

                // Enlaces del flujo de la aplicación (productos y logout).
                out.println("<a href='" + req.getContextPath() + "/producto'>Ver Productos</a><br>");
                out.println("<a href='" + req.getContextPath() + "/logout'>Cerrar sesión</a>");
                out.println("</body>");
                out.println("</html>");
            }
        } else {
            // Caso: no hay cookie → reenviar al JSP del formulario de login.
            // Se usa RequestDispatcher.forward para mantener la URL de /login y mostrar el formulario.
            getServletContext().getRequestDispatcher("/login.jsp").forward(req, resp);
        }
    }

    /*
     * doPost:
     * Recupera los parámetros 'user' y 'password' enviados desde el formulario.
     * Comprueba las credenciales contra las constantes USERNAME/PASSWORD.
     * Si son correctas:
     * Crea una cookie llamada "username" con duración de 1 hora y ruta "/" para toda la app.
     * Añade la cookie a la respuesta y redirige a /producto.
     * Si son incorrectas:
     * Escribe una respuesta HTML indicando error y ofreciendo enlace de retorno al login.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Recuperar parámetros del formulario
        String username = req.getParameter("user");
        String password = req.getParameter("password");

        // Validación simple contra credenciales hardcodeadas
        if (USERNAME.equals(username) && PASSWORD.equals(password)) {
            // Crear cookie con nombre "username" y valor del usuario
            Cookie cookie = new Cookie("username", username);
            cookie.setMaxAge(60 * 60); // Duración: 1 hora en segundos
            cookie.setPath("/"); // Path "/" para que la cookie sea válida en toda la aplicación

            // Añadir la cookie a la respuesta HTTP
            resp.addCookie(cookie);

            // Redirigir al recurso /producto (cambia la URL en el navegador)
            resp.sendRedirect(req.getContextPath() + "/producto");
        } else {
            // Credenciales incorrectas: mostrar página de error simple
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
