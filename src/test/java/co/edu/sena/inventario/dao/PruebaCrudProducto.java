package co.edu.sena.inventario.dao;

import co.edu.sena.inventario.modelo.Producto;
import java.math.BigDecimal;
import java.util.Optional;

/**
 * Prueba de integración manual del CRUD (requiere la base de datos creada).
 * Ejecutar con: java -ea -cp ... co.edu.sena.inventario.dao.PruebaCrudProducto
 */
public class PruebaCrudProducto {

    public static void main(String[] args) throws Exception {
        ProductoDao dao = new ProductoDaoJdbc();

        Producto nuevo = new Producto("TEST-001", "Producto de prueba", "Descripción", new BigDecimal("1500.50"), 10);
        int id = dao.insertar(nuevo);
        verificar(id > 0, "INSERTAR: id generado " + id);

        Optional<Producto> leido = dao.buscarPorId(id);
        verificar(leido.isPresent() && leido.get().getNombre().equals("Producto de prueba"), "CONSULTAR por id");
        verificar(dao.buscarPorCodigo("TEST-001").isPresent(), "CONSULTAR por código");
        verificar(!dao.buscarPorNombre("prueba").isEmpty(), "CONSULTAR por nombre");
        verificar(!dao.listarTodos().isEmpty(), "LISTAR todos");

        Producto cambio = leido.get();
        cambio.setNombre("Producto modificado");
        cambio.setStock(25);
        verificar(dao.actualizar(cambio), "ACTUALIZAR ejecutado");
        verificar(dao.buscarPorId(id).get().getStock() == 25, "ACTUALIZAR persistido");

        verificar(dao.eliminar(id), "ELIMINAR ejecutado");
        verificar(dao.buscarPorId(id).isEmpty(), "ELIMINAR persistido");
        System.out.println("Todas las pruebas CRUD pasaron.");
    }

    private static void verificar(boolean condicion, String descripcion) {
        if (!condicion) {
            throw new AssertionError("FALLÓ: " + descripcion);
        }
        System.out.println("OK  - " + descripcion);
    }
}
