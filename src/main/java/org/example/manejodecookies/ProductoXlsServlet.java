package org.example.manejodecookies;

/*
 * Clase ProductoXlsServlet
 *
 * Servlet que genera un listado de productos en formato HTML (simulando un XLS).
 * Obtiene los productos desde el servicio ProductoServicios y los muestra en una tabla.
 *
 * Autores: Erick Sanguña, Ian Morales, Jesus Viera
 * Fecha: 06/11/2025
 */
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import models.Producto;
import services.ProductoServicios;
import services.ProductosServiceImpl;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet({"/producto.xls", "/producto"})
public class ProductoXlsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        // Verificar si el usuario está logueado revisando la cookie "username"
        boolean mostrarPrecios = false;
        Cookie[] cookies = req.getCookies() != null ? req.getCookies() : new Cookie[0];
        for (Cookie c : cookies) {
            if ("username".equals(c.getName())) {
                mostrarPrecios = true; // Usuario logueado
                break;
            }
        }

        // Obtener los productos
        ProductoServicios servicio = new ProductosServiceImpl();
        List<Producto> productos = servicio.listar();

        // Configurar tipo de respuesta según la ruta
        String path = req.getServletPath();
        if (path.endsWith(".xls")) {
            resp.setContentType("application/vnd.ms-excel");
            resp.setHeader("Content-Disposition", "attachment; filename=productos.xls");
        } else {
            resp.setContentType("text/html;charset=UTF-8");
        }

        try (PrintWriter out = resp.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html lang='es'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Listado de Productos</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Listado de Productos</h1>");
            out.println("<table border='1'>");
            out.println("<tr>");
            out.println("<th>ID Producto</th>");
            out.println("<th>Nombre</th>");
            out.println("<th>Tipo</th>");
            out.println("<th>Precio</th>");
            out.println("</tr>");

            for (Producto p : productos) {
                out.println("<tr>");
                out.println("<td>" + p.getIdProducto() + "</td>");
                out.println("<td>" + p.getNombre() + "</td>");
                out.println("<td>" + p.getTipo() + "</td>");
                if (mostrarPrecios) {
                    out.println("<td>" + p.getPrecio() + "</td>");
                } else {
                    out.println("<td>****</td>"); // precios ocultos si no está logueado
                }
                out.println("</tr>");
            }

            out.println("</table>");
            out.println("</body>");
            out.println("</html>");
        }
    }
}
