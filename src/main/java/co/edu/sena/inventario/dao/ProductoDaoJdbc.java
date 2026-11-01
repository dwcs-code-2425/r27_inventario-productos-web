package co.edu.sena.inventario.dao;

import co.edu.sena.inventario.modelo.Producto;
import co.edu.sena.inventario.util.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC de {@link ProductoDao}.
 * Usa {@link PreparedStatement} para evitar inyección SQL.
 */
public class ProductoDaoJdbc implements ProductoDao {

    private static final String SQL_INSERTAR =
            "INSERT INTO producto (codigo, nombre, descripcion, precio, stock) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_BUSCAR_POR_ID =
            "SELECT * FROM producto WHERE id_producto = ?";
    private static final String SQL_BUSCAR_POR_CODIGO =
            "SELECT * FROM producto WHERE codigo = ?";
    private static final String SQL_LISTAR_TODOS =
            "SELECT * FROM producto ORDER BY nombre";
    private static final String SQL_BUSCAR_POR_NOMBRE =
            "SELECT * FROM producto WHERE nombre LIKE ? ORDER BY nombre";
    private static final String SQL_ACTUALIZAR =
            "UPDATE producto SET codigo = ?, nombre = ?, descripcion = ?, precio = ?, stock = ? "
            + "WHERE id_producto = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM producto WHERE id_producto = ?";

    @Override
    public int insertar(Producto producto) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(
                     SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, producto.getCodigo());
            sentencia.setString(2, producto.getNombre());
            sentencia.setString(3, producto.getDescripcion());
            sentencia.setBigDecimal(4, producto.getPrecio());
            sentencia.setInt(5, producto.getStock());
            sentencia.executeUpdate();

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    int idGenerado = claves.getInt(1);
                    producto.setIdProducto(idGenerado);
                    return idGenerado;
                }
            }
            throw new SQLException("No se obtuvo el id generado del producto");
        }
    }

    @Override
    public Optional<Producto> buscarPorId(int idProducto) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_ID)) {
            sentencia.setInt(1, idProducto);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? Optional.of(mapearProducto(resultado)) : Optional.empty();
            }
        }
    }

    @Override
    public Optional<Producto> buscarPorCodigo(String codigo) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_CODIGO)) {
            sentencia.setString(1, codigo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? Optional.of(mapearProducto(resultado)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Producto> listarTodos() throws SQLException {
        List<Producto> productos = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR_TODOS);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                productos.add(mapearProducto(resultado));
            }
        }
        return productos;
    }

    @Override
    public List<Producto> buscarPorNombre(String texto) throws SQLException {
        List<Producto> productos = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_NOMBRE)) {
            sentencia.setString(1, "%" + texto + "%");
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    productos.add(mapearProducto(resultado));
                }
            }
        }
        return productos;
    }

    @Override
    public boolean actualizar(Producto producto) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {
            sentencia.setString(1, producto.getCodigo());
            sentencia.setString(2, producto.getNombre());
            sentencia.setString(3, producto.getDescripcion());
            sentencia.setBigDecimal(4, producto.getPrecio());
            sentencia.setInt(5, producto.getStock());
            sentencia.setInt(6, producto.getIdProducto());
            return sentencia.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int idProducto) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {
            sentencia.setInt(1, idProducto);
            return sentencia.executeUpdate() > 0;
        }
    }

    private Producto mapearProducto(ResultSet resultado) throws SQLException {
        Producto producto = new Producto();
        producto.setIdProducto(resultado.getInt("id_producto"));
        producto.setCodigo(resultado.getString("codigo"));
        producto.setNombre(resultado.getString("nombre"));
        producto.setDescripcion(resultado.getString("descripcion"));
        producto.setPrecio(resultado.getBigDecimal("precio"));
        producto.setStock(resultado.getInt("stock"));
        producto.setFechaRegistro(resultado.getTimestamp("fecha_registro"));
        return producto;
    }
}
