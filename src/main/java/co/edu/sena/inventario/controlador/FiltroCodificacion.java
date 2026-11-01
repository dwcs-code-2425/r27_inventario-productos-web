package co.edu.sena.inventario.controlador;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import java.io.IOException;

/**
 * Filtro que fuerza la codificación UTF-8 en las peticiones, para que las tildes
 * y la letra ñ enviadas desde los formularios se lean correctamente.
 * Se configura en web.xml.
 */
public class FiltroCodificacion implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain cadena)
            throws IOException, ServletException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        cadena.doFilter(request, response);
    }
}
