# Módulo web de Gestión de Productos – Servlets y JSP

**Evidencia:** GA7-220501096-AA2-EV02 – Módulos de software codificados y probados
**Aprendiz:** Javier Eduardo Osorio Garcia
**Tecnologías:** Java 17+, Jakarta Servlet 6.0, JSP 3.1, JDBC, MySQL 8, Tomcat 10.1, Maven (WAR)

Evolución del módulo de la evidencia EV01 (consola + JDBC) hacia una aplicación **web**:
se reutiliza la capa de datos (`modelo`, `dao`, `util`) y se agrega la capa web
(servlet controlador, formularios HTML y vistas JSP).

## Funcionalidades

| Operación | Método HTTP | URL | Vista |
|---|---|---|---|
| Listar productos | GET | `/productos` | `lista.jsp` |
| Buscar por nombre | GET | `/productos?accion=buscar&q=texto` | `lista.jsp` |
| Formulario de registro | GET | `/productos?accion=nuevo` | `formulario.jsp` |
| Formulario de edición | GET | `/productos?accion=editar&id=N` | `formulario.jsp` |
| Registrar / actualizar | **POST** | `/productos` (`accion=guardar`) | redirección al listado |
| Eliminar | **POST** | `/productos` (`accion=eliminar`) | redirección al listado |

Las operaciones que modifican datos solo se aceptan por POST. Después de un POST exitoso se
redirige al listado (patrón Post-Redirect-Get) y el mensaje de resultado se guarda en la
`HttpSession` para mostrarse una sola vez.

## Elementos del componente formativo aplicados

- **Servlet:** `ProductoServlet` (`init`, `doGet`, `doPost`, `destroy`), mapeado en `web.xml`.
- **Formularios HTML:** búsqueda (GET), registro/edición (POST) y eliminación (POST).
- **HttpSession:** mensajes de resultado (`setAttribute`, `getAttribute`, `removeAttribute`).
- **JSP – directivas:** `page` e `include`.
- **JSP – acciones:** `jsp:forward`, `jsp:include`, `jsp:param`, `jsp:useBean`, `jsp:getProperty`.
- **JSP – código:** expresiones `<%= %>`, scriptlets `<% %>` y declaraciones `<%! %>`; además EL (`${...}`).
- **Filtro:** `FiltroCodificacion` fuerza UTF-8 (tildes y ñ).

## Estructura

```
src/main/java/co/edu/sena/inventario/
    controlador/  ProductoServlet, FiltroCodificacion
    modelo/       Producto
    dao/          ProductoDao, ProductoDaoJdbc
    util/         ConexionBD, Html (escape contra XSS)
src/main/resources/db.properties
src/main/webapp/
    index.jsp, css/estilos.css
    WEB-INF/web.xml
    WEB-INF/vistas/  lista.jsp, formulario.jsp, error.jsp, fragmentos/{encabezado,pie}.jsp
database/schema.sql
docs/            informe técnico y de pruebas, diagramas, capturas, evidencia de pruebas
```

Las vistas están dentro de `WEB-INF` para que no se puedan abrir directamente desde el navegador:
todo pasa por el servlet.

## Requisitos

- JDK 17 o superior
- Apache Tomcat **10.1 o 11** (usa `jakarta.servlet`; Tomcat 9 **no** es compatible)
- MySQL 8 con la base creada por `database/schema.sql` (la misma de EV01)
- IDE: NetBeans 17+ (o VS Code / Eclipse con soporte para Tomcat)

## Puesta en marcha

1. Ejecutar `database/schema.sql` en MySQL (Workbench → File → Open SQL Script → ⚡).
   Si ya lo ejecutó en EV01 no es necesario repetirlo.
2. Revisar `src/main/resources/db.properties` (URL, usuario y contraseña).
3. Abrir el proyecto en NetBeans, registrar Tomcat (Services → Servers → Add Server) y ejecutar
   (**Run**). Se abre `http://localhost:8080/inventario-web/`.
4. Alternativa sin IDE: `mvn clean package` y copiar `target/inventario-web.war` a la carpeta
   `webapps` de Tomcat.

## Pruebas

- `docs/pruebas/pruebas_http.sh`: 37 pruebas automatizadas (GET, POST, validaciones, seguridad
  y verificación en la base de datos). Resultado en `docs/pruebas/resultados_pruebas.txt`.
- `src/test/.../PruebaCrudProducto.java`: prueba de integración de la capa DAO.
- El informe `docs/Informe_Tecnico_y_Pruebas_EV02.pdf` incluye el plan de pruebas y capturas.

## Estándares de codificación

Clases `PascalCase`, métodos y variables `camelCase`, constantes `MAYUSCULAS_CON_GUION_BAJO`,
paquetes en minúscula (`co.edu.sena.inventario.controlador`), columnas SQL en `snake_case`.

## Limitaciones conocidas

Sin autenticación de usuarios, sin token CSRF, sin paginación y con una conexión nueva por
consulta (sin pool). Son mejoras previstas para siguientes iteraciones.
