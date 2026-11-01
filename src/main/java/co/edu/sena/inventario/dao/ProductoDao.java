package co.edu.sena.inventario.dao;

import co.edu.sena.inventario.modelo.Producto;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos para la entidad {@link Producto} (operaciones CRUD).
 */
public interface ProductoDao {

    /** Inserta un producto y devuelve el id generado por la base de datos. */
    int insertar(Producto producto) throws SQLException;

    /** Consulta un producto por su identificador. */
    Optional<Producto> buscarPorId(int idProducto) throws SQLException;

    /** Consulta un producto por su código único. */
    Optional<Producto> buscarPorCodigo(String codigo) throws SQLException;

    /** Lista todos los productos ordenados por nombre. */
    List<Producto> listarTodos() throws SQLException;

    /** Lista los productos cuyo nombre contiene el texto indicado. */
    List<Producto> buscarPorNombre(String texto) throws SQLException;

    /** Actualiza un producto existente. Devuelve true si se modificó una fila. */
    boolean actualizar(Producto producto) throws SQLException;

    /** Elimina un producto por id. Devuelve true si se eliminó una fila. */
    boolean eliminar(int idProducto) throws SQLException;
}
