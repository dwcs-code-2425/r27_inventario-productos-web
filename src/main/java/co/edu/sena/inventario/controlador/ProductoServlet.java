package co.edu.sena.inventario.controlador;

import co.edu.sena.inventario.dao.ProductoDao;
import co.edu.sena.inventario.dao.ProductoDaoJdbc;
import co.edu.sena.inventario.modelo.Producto;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Controlador principal del módulo de productos (mapeado en web.xml a /productos).
 *
 * <p>Peticiones GET (consultas, no modifican datos):
 * {@code ?accion=listar | buscar&q=texto | nuevo | editar&id=N}</p>
 * <p>Peticiones POST (modifican datos):
 * {@code accion=guardar | eliminar}</p>
 *
 * <p>Tras un POST exitoso se aplica el patrón Post-Redirect-Get y el mensaje de
 * resultado se guarda en la sesión HTTP para mostrarse una sola vez.</p>
 */
public class ProductoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String VISTA_LISTA = "/WEB-INF/vistas/lista.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/vistas/formulario.jsp";
    private static final String ATRIBUTO_MENSAJE = "mensaje";
    private static final String ATRIBUTO_TIPO_MENSAJE = "tipoMensaje";
    private static final String TIPO_EXITO = "exito";
    private static final String TIPO_ERROR = "error";

    private static final Pattern PATRON_CODIGO = Pattern.compile("^[A-Za-z0-9_-]{1,20}$");
    private static final BigDecimal PRECIO_MAXIMO = new BigDecimal("9999999999.99");

    private transient ProductoDao productoDao;

    /** Ciclo de vida: se ejecuta una sola vez al cargar el servlet. */
    @Override
    public void init() throws ServletException {
        productoDao = new ProductoDaoJdbc();
        log("ProductoServlet inicializado");
    }

    /** Ciclo de vida: se ejecuta al descargar el servlet. */
    @Override
    public void destroy() {
        log("ProductoServlet destruido");
    }

    // ------------------------------------------------------------------
    // GET: consultas y formularios
    // ------------------------------------------------------------------
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = valorPorDefecto(request.getParameter("accion"), "listar");
        try {
            switch (accion) {
                case "listar" -> mostrarLista(request, response, null);
                case "buscar" -> mostrarLista(request, response, request.getParameter("q"));
                case "nuevo" -> mostrarFormulario(request, response, new Producto(), "", "",
                        new LinkedHashMap<>());
                case "editar" -> mostrarEdicion(request, response);
                default -> response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Acción no válida");
            }
        } catch (SQLException e) {
            log("Error de base de datos en GET", e);
            throw new ServletException("Error al consultar la base de datos", e);
        }
    }

    // ------------------------------------------------------------------
    // POST: guardar (insertar / actualizar) y eliminar
    // ------------------------------------------------------------------
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = valorPorDefecto(request.getParameter("accion"), "");
        try {
            switch (accion) {
                case "guardar" -> guardarProducto(request, response);
                case "eliminar" -> eliminarProducto(request, response);
                default -> response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Acción no válida");
            }
        } catch (SQLException e) {
            log("Error de base de datos en POST", e);
            throw new ServletException("Error al guardar en la base de datos", e);
        }
    }

    // ------------------------------------------------------------------
    // Acciones
    // ------------------------------------------------------------------
    private void mostrarLista(HttpServletRequest request, HttpServletResponse response, String texto)
            throws SQLException, ServletException, IOException {
        String criterio = texto == null ? "" : texto.trim();
        List<Producto> productos = criterio.isEmpty()
                ? productoDao.listarTodos()
                : productoDao.buscarPorNombre(criterio);

        trasladarMensajeDeSesion(request);
        request.setAttribute("productos", productos);
        request.setAttribute("criterio", criterio);
        request.getRequestDispatcher(VISTA_LISTA).forward(request, response);
    }

    private void mostrarEdicion(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        int id = convertirEntero(request.getParameter("id"), 0);
        Optional<Producto> existente = id > 0 ? productoDao.buscarPorId(id) : Optional.empty();
        if (existente.isEmpty()) {
            guardarMensaje(request, TIPO_ERROR, "El producto solicitado no existe.");
            redirigirALista(request, response);
            return;
        }
        Producto producto = existente.get();
        mostrarFormulario(request, response, producto, producto.getPrecio().toPlainString(),
                String.valueOf(producto.getStock()), new LinkedHashMap<>());
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response,
            Producto producto, String precioIngresado, String stockIngresado,
            Map<String, String> errores) throws ServletException, IOException {
        request.setAttribute("producto", producto);
        request.setAttribute("valorPrecio", precioIngresado);
        request.setAttribute("valorStock", stockIngresado);
        request.setAttribute("errores", errores);
        request.getRequestDispatcher(VISTA_FORMULARIO).forward(request, response);
    }

    private void guardarProducto(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        int id = convertirEntero(request.getParameter("idProducto"), 0);
        String codigo = limpiar(request.getParameter("codigo"));
        String nombre = limpiar(request.getParameter("nombre"));
        String descripcion = limpiar(request.getParameter("descripcion"));
        String precioTexto = limpiar(request.getParameter("precio"));
        String stockTexto = limpiar(request.getParameter("stock"));

        Producto producto = new Producto(codigo, nombre, descripcion, null, 0);
        producto.setIdProducto(id);
        Map<String, String> errores = new LinkedHashMap<>();

        if (id > 0) {
            // Edición: el código no se modifica, se conserva el almacenado.
            Optional<Producto> existente = productoDao.buscarPorId(id);
            if (existente.isEmpty()) {
                guardarMensaje(request, TIPO_ERROR, "El producto que intenta modificar ya no existe.");
                redirigirALista(request, response);
                return;
            }
            producto.setCodigo(existente.get().getCodigo());
        } else {
            validarCodigo(codigo, errores);
        }
        validarNombre(nombre, errores);
        if (descripcion.length() > 255) {
            errores.put("descripcion", "La descripción no puede superar 255 caracteres.");
        }
        BigDecimal precio = validarPrecio(precioTexto, errores);
        Integer stock = validarStock(stockTexto, errores);

        if (id == 0 && !errores.containsKey("codigo")
                && productoDao.buscarPorCodigo(codigo).isPresent()) {
            errores.put("codigo", "Ya existe un producto con ese código.");
        }
        if (!errores.isEmpty()) {
            mostrarFormulario(request, response, producto, precioTexto, stockTexto, errores);
            return;
        }

        producto.setPrecio(precio);
        producto.setStock(stock);

        if (id == 0) {
            try {
                int idGenerado = productoDao.insertar(producto);
                guardarMensaje(request, TIPO_EXITO, "Producto registrado correctamente (id " + idGenerado + ").");
            } catch (SQLIntegrityConstraintViolationException e) {
                // Respaldo ante dos registros simultáneos con el mismo código.
                errores.put("codigo", "Ya existe un producto con ese código.");
                mostrarFormulario(request, response, producto, precioTexto, stockTexto, errores);
                return;
            }
        } else if (productoDao.actualizar(producto)) {
            guardarMensaje(request, TIPO_EXITO, "Producto actualizado correctamente.");
        } else {
            guardarMensaje(request, TIPO_ERROR, "No se realizaron cambios en el producto.");
        }
        redirigirALista(request, response);
    }

    private void eliminarProducto(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        int id = convertirEntero(request.getParameter("idProducto"), 0);
        if (id > 0 && productoDao.eliminar(id)) {
            guardarMensaje(request, TIPO_EXITO, "Producto eliminado correctamente.");
        } else {
            guardarMensaje(request, TIPO_ERROR, "No se encontró el producto a eliminar.");
        }
        redirigirALista(request, response);
    }

    // ------------------------------------------------------------------
    // Validaciones
    // ------------------------------------------------------------------
    private void validarCodigo(String codigo, Map<String, String> errores) {
        if (codigo.isEmpty()) {
            errores.put("codigo", "El código es obligatorio.");
        } else if (!PATRON_CODIGO.matcher(codigo).matches()) {
            errores.put("codigo", "Use de 1 a 20 caracteres: letras, números, guion o guion bajo.");
        }
    }

    private void validarNombre(String nombre, Map<String, String> errores) {
        if (nombre.isEmpty()) {
            errores.put("nombre", "El nombre es obligatorio.");
        } else if (nombre.length() > 100) {
            errores.put("nombre", "El nombre no puede superar 100 caracteres.");
        }
    }

    private BigDecimal validarPrecio(String texto, Map<String, String> errores) {
        if (texto.isEmpty()) {
            errores.put("precio", "El precio es obligatorio.");
            return null;
        }
        try {
            BigDecimal precio = new BigDecimal(texto);
            if (precio.signum() < 0) {
                errores.put("precio", "El precio no puede ser negativo.");
            } else if (precio.scale() > 2) {
                errores.put("precio", "El precio admite máximo 2 decimales (use punto decimal).");
            } else if (precio.compareTo(PRECIO_MAXIMO) > 0) {
                errores.put("precio", "El precio supera el valor máximo permitido.");
            } else {
                return precio;
            }
        } catch (NumberFormatException e) {
            errores.put("precio", "Ingrese un precio válido, por ejemplo 12500.50");
        }
        return null;
    }

    private Integer validarStock(String texto, Map<String, String> errores) {
        if (texto.isEmpty()) {
            errores.put("stock", "El stock es obligatorio.");
            return null;
        }
        try {
            int stock = Integer.parseInt(texto);
            if (stock < 0) {
                errores.put("stock", "El stock no puede ser negativo.");
                return null;
            }
            return stock;
        } catch (NumberFormatException e) {
            errores.put("stock", "Ingrese un número entero válido.");
            return null;
        }
    }

    // ------------------------------------------------------------------
    // Utilidades
    // ------------------------------------------------------------------
    /** Guarda un mensaje en la sesión HTTP para mostrarlo en la siguiente petición. */
    private void guardarMensaje(HttpServletRequest request, String tipo, String texto) {
        HttpSession sesion = request.getSession();
        sesion.setAttribute(ATRIBUTO_MENSAJE, texto);
        sesion.setAttribute(ATRIBUTO_TIPO_MENSAJE, tipo);
    }

    /** Mueve el mensaje de la sesión a la petición y lo elimina (se muestra una sola vez). */
    private void trasladarMensajeDeSesion(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion != null && sesion.getAttribute(ATRIBUTO_MENSAJE) != null) {
            request.setAttribute(ATRIBUTO_MENSAJE, sesion.getAttribute(ATRIBUTO_MENSAJE));
            request.setAttribute(ATRIBUTO_TIPO_MENSAJE, sesion.getAttribute(ATRIBUTO_TIPO_MENSAJE));
            sesion.removeAttribute(ATRIBUTO_MENSAJE);
            sesion.removeAttribute(ATRIBUTO_TIPO_MENSAJE);
        }
    }

    private void redirigirALista(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.sendRedirect(request.getContextPath() + "/productos");
    }

    private static String limpiar(String texto) {
        return texto == null ? "" : texto.trim();
    }

    private static String valorPorDefecto(String texto, String porDefecto) {
        return texto == null || texto.isBlank() ? porDefecto : texto.trim();
    }

    private static int convertirEntero(String texto, int porDefecto) {
        try {
            return Integer.parseInt(texto == null ? "" : texto.trim());
        } catch (NumberFormatException e) {
            return porDefecto;
        }
    }
}
