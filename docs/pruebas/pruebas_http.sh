#!/bin/bash
BASE=http://localhost:8080/inventario-web
JAR=/tmp/cj.txt; rm -f $JAR
OUT=/tmp/resultados_pruebas.txt; : > $OUT
PASS=0; FAIL=0
q() { mysql -uroot -N --default-character-set=utf8mb4 -e "$1" inventario_db; }
ok()  { PASS=$((PASS+1)); printf "PASS | %-6s | %s\n" "$1" "$2" | tee -a $OUT; }
bad() { FAIL=$((FAIL+1)); printf "FAIL | %-6s | %s\n" "$1" "$2" | tee -a $OUT; }
chk() { # id descripcion condicion(0=ok)
  if [ "$3" -eq 0 ]; then ok "$1" "$2"; else bad "$1" "$2"; fi; }
has() { echo "$1" | grep -q -F -- "$2"; echo $?; }

q "DELETE FROM producto"

# T01 listado vacío (GET)
R=$(curl -s -c $JAR -b $JAR $BASE/productos); S=$(curl -s -o /dev/null -w "%{http_code}" $BASE/productos)
chk T01 "GET /productos devuelve 200 y mensaje de lista vacía" $([ "$S" = 200 ] && [ "$(has "$R" 'No se encontraron productos')" = 0 ] && echo 0 || echo 1)

# T02 página de inicio (jsp:forward)
S=$(curl -s -o /dev/null -w "%{http_code}" $BASE/); R=$(curl -s $BASE/)
chk T02 "GET / ejecuta jsp:forward y muestra el listado" $([ "$S" = 200 ] && [ "$(has "$R" 'Listado de productos')" = 0 ] && echo 0 || echo 1)

# T03 formulario nuevo (GET)
R=$(curl -s -c $JAR -b $JAR "$BASE/productos?accion=nuevo")
chk T03 "GET ?accion=nuevo muestra formulario con method=\"post\"" $([ "$(has "$R" 'method="post"')" = 0 ] && [ "$(has "$R" 'Registrar producto')" = 0 ] && echo 0 || echo 1)

# T04 alta válida (POST + redirect + mensaje en sesión)
H=$(curl -s -i -c $JAR -b $JAR -X POST $BASE/productos --data-urlencode accion=guardar --data-urlencode idProducto=0 --data-urlencode codigo=P-100 --data-urlencode "nombre=Teclado mecánico" --data-urlencode "descripcion=Teclado USB" --data-urlencode precio=185000.50 --data-urlencode stock=12)
chk T04a "POST guardar válido responde 302 hacia /productos" $([ "$(has "$H" '302')" = 0 ] && [ "$(has "$H" '/inventario-web/productos')" = 0 ] && echo 0 || echo 1)
R=$(curl -s -c $JAR -b $JAR $BASE/productos)
chk T04b "El listado muestra el mensaje de éxito (HttpSession)" $([ "$(has "$R" 'Producto registrado correctamente')" = 0 ] && echo 0 || echo 1)
chk T04c "El producto aparece en el listado" $([ "$(has "$R" 'Teclado mecánico')" = 0 ] && echo 0 || echo 1)
chk T04d "BD: fila insertada con precio 185000.50 y stock 12" $([ "$(q "SELECT CONCAT(codigo,'|',precio,'|',stock) FROM producto WHERE codigo='P-100'")" = "P-100|185000.50|12" ] && echo 0 || echo 1)

# T05 el mensaje se muestra una sola vez
R=$(curl -s -c $JAR -b $JAR $BASE/productos)
chk T05 "El mensaje flash no se repite al recargar" $([ "$(has "$R" 'Producto registrado correctamente')" != 0 ] && echo 0 || echo 1)

# T06 código duplicado
R=$(curl -s -X POST $BASE/productos --data-urlencode accion=guardar --data-urlencode idProducto=0 --data-urlencode codigo=P-100 --data-urlencode nombre=Otro --data-urlencode precio=1000 --data-urlencode stock=1)
chk T06a "Código duplicado: se rechaza con mensaje" $([ "$(has "$R" 'Ya existe un producto con ese código.')" = 0 ] && echo 0 || echo 1)
chk T06b "BD: sigue habiendo 1 sola fila" $([ "$(q "SELECT COUNT(*) FROM producto")" = 1 ] && echo 0 || echo 1)

# T07 validaciones
R=$(curl -s -X POST $BASE/productos --data-urlencode accion=guardar --data-urlencode idProducto=0 --data-urlencode codigo= --data-urlencode nombre= --data-urlencode precio=-5 --data-urlencode stock=-1)
chk T07a "Campos obligatorios vacíos / negativos son rechazados" $([ "$(has "$R" 'El código es obligatorio.')" = 0 ] && [ "$(has "$R" 'El nombre es obligatorio.')" = 0 ] && [ "$(has "$R" 'El precio no puede ser negativo.')" = 0 ] && [ "$(has "$R" 'El stock no puede ser negativo.')" = 0 ] && echo 0 || echo 1)
R=$(curl -s -X POST $BASE/productos --data-urlencode accion=guardar --data-urlencode idProducto=0 --data-urlencode codigo=X1 --data-urlencode nombre=Algo --data-urlencode precio=abc --data-urlencode stock=1.5)
chk T07b "Precio no numérico y stock decimal son rechazados" $([ "$(has "$R" 'Ingrese un precio válido')" = 0 ] && [ "$(has "$R" 'Ingrese un número entero válido.')" = 0 ] && echo 0 || echo 1)
R=$(curl -s -X POST $BASE/productos --data-urlencode accion=guardar --data-urlencode idProducto=0 --data-urlencode codigo=X2 --data-urlencode nombre=Algo --data-urlencode precio=85.000 --data-urlencode stock=1)
chk T07c "Precio con 3 decimales (85.000) es rechazado" $([ "$(has "$R" 'máximo 2 decimales')" = 0 ] && echo 0 || echo 1)
R=$(curl -s -X POST $BASE/productos --data-urlencode accion=guardar --data-urlencode idProducto=0 --data-urlencode "codigo=a b!" --data-urlencode nombre=Algo --data-urlencode precio=1 --data-urlencode stock=1)
chk T07d "Código con caracteres no permitidos es rechazado" $([ "$(has "$R" 'Use de 1 a 20 caracteres')" = 0 ] && echo 0 || echo 1)
R=$(curl -s -X POST $BASE/productos --data-urlencode accion=guardar --data-urlencode idProducto=0 --data-urlencode codigo=X3 --data-urlencode "nombre=Conserva" --data-urlencode precio=zzz --data-urlencode stock=1)
chk T07e "El formulario conserva lo escrito tras un error" $([ "$(has "$R" 'value="Conserva"')" = 0 ] && [ "$(has "$R" 'value="zzz"')" = 0 ] && echo 0 || echo 1)
chk T07f "BD: ninguna validación fallida insertó filas" $([ "$(q "SELECT COUNT(*) FROM producto")" = 1 ] && echo 0 || echo 1)

# T08 búsqueda GET
R=$(curl -s -G $BASE/productos --data-urlencode accion=buscar --data-urlencode q=tecl)
chk T08a "GET buscar q=tecl encuentra el producto" $([ "$(has "$R" 'Teclado mecánico')" = 0 ] && echo 0 || echo 1)
R=$(curl -s -G $BASE/productos --data-urlencode accion=buscar --data-urlencode q=zzzz)
chk T08b "GET buscar q=zzzz muestra 'No se encontraron productos'" $([ "$(has "$R" 'No se encontraron productos')" = 0 ] && echo 0 || echo 1)

# T09 edición: formulario
ID=$(q "SELECT id_producto FROM producto WHERE codigo='P-100'")
R=$(curl -s "$BASE/productos?accion=editar&id=$ID")
chk T09a "GET editar carga datos actuales (jsp:useBean)" $([ "$(has "$R" 'value="Teclado mecánico"')" = 0 ] && [ "$(has "$R" 'Editar producto')" = 0 ] && echo 0 || echo 1)
chk T09b "En edición el código es de solo lectura" $([ "$(has "$R" 'readonly')" = 0 ] && echo 0 || echo 1)
chk T09c "jsp:getProperty imprime el id en el campo oculto" $([ "$(has "$R" "name=\"idProducto\" value=\"$ID\"")" = 0 ] && echo 0 || echo 1)

# T10 actualización
H=$(curl -s -i -X POST $BASE/productos --data-urlencode accion=guardar --data-urlencode idProducto=$ID --data-urlencode codigo=HACK-999 --data-urlencode "nombre=Teclado gamer" --data-urlencode descripcion=RGB --data-urlencode precio=210000 --data-urlencode stock=8)
chk T10a "POST actualizar responde 302" $([ "$(has "$H" '302')" = 0 ] && echo 0 || echo 1)
chk T10b "BD: nombre, precio y stock actualizados" $([ "$(q "SELECT CONCAT(nombre,'|',precio,'|',stock) FROM producto WHERE id_producto=$ID")" = "Teclado gamer|210000.00|8" ] && echo 0 || echo 1)
chk T10c "El código NO cambia aunque se manipule el POST" $([ "$(q "SELECT codigo FROM producto WHERE id_producto=$ID")" = "P-100" ] && echo 0 || echo 1)

# T11 seguridad XSS y UTF-8
curl -s -o /dev/null -X POST $BASE/productos --data-urlencode accion=guardar --data-urlencode idProducto=0 --data-urlencode codigo=XSS-1 --data-urlencode "nombre=<script>alert(1)</script>" --data-urlencode precio=1 --data-urlencode stock=1
curl -s -o /dev/null -X POST $BASE/productos --data-urlencode accion=guardar --data-urlencode idProducto=0 --data-urlencode codigo=UTF-1 --data-urlencode "nombre=Café ñandú ÁÉÍ" --data-urlencode precio=1 --data-urlencode stock=1
R=$(curl -s $BASE/productos)
chk T11a "XSS: el nombre con <script> se imprime escapado" $([ "$(has "$R" '&lt;script&gt;alert(1)&lt;/script&gt;')" = 0 ] && [ "$(has "$R" '<script>alert(1)')" != 0 ] && echo 0 || echo 1)
chk T11b "UTF-8: tildes y ñ se guardan y muestran bien" $([ "$(has "$R" 'Café ñandú ÁÉÍ')" = 0 ] && [ "$(q "SELECT nombre FROM producto WHERE codigo='UTF-1'")" = "Café ñandú ÁÉÍ" ] && echo 0 || echo 1)

# T12 acciones inválidas y recursos protegidos
S=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/productos?accion=hackear"); chk T12a "GET con acción inválida responde 400" $([ "$S" = 400 ] && echo 0 || echo 1)
S=$(curl -s -o /dev/null -w "%{http_code}" -X POST $BASE/productos --data accion=borrartodo); chk T12b "POST con acción inválida responde 400" $([ "$S" = 400 ] && echo 0 || echo 1)
S=$(curl -s -o /dev/null -w "%{http_code}" $BASE/WEB-INF/vistas/lista.jsp); chk T12c "Las vistas en WEB-INF no son accesibles directamente (404)" $([ "$S" = 404 ] && echo 0 || echo 1)
R=$(curl -s $BASE/noexiste); chk T12d "Una URL inexistente muestra la página de error personalizada" $([ "$(has "$R" 'Ocurrió un problema')" = 0 ] && echo 0 || echo 1)
H=$(curl -s -i -c $JAR -b $JAR "$BASE/productos?accion=editar&id=999999"); chk T12e "Editar un id inexistente redirige (302)" $([ "$(has "$H" '302')" = 0 ] && echo 0 || echo 1)
R=$(curl -s -c $JAR -b $JAR $BASE/productos); chk T12f "...y muestra 'El producto solicitado no existe.'" $([ "$(has "$R" 'El producto solicitado no existe.')" = 0 ] && echo 0 || echo 1)
S=$(curl -s -o /dev/null -w "%{http_code}" "$BASE/productos?accion=eliminar&idProducto=$ID"); chk T12g "GET no puede eliminar (accion=eliminar por GET → 400)" $([ "$S" = 400 ] && [ "$(q "SELECT COUNT(*) FROM producto WHERE id_producto=$ID")" = 1 ] && echo 0 || echo 1)

# T13 eliminación (POST)
H=$(curl -s -i -c $JAR -b $JAR -X POST $BASE/productos --data-urlencode accion=eliminar --data-urlencode idProducto=$ID)
chk T13a "POST eliminar responde 302" $([ "$(has "$H" '302')" = 0 ] && echo 0 || echo 1)
chk T13b "BD: el producto ya no existe" $([ "$(q "SELECT COUNT(*) FROM producto WHERE id_producto=$ID")" = 0 ] && echo 0 || echo 1)
R=$(curl -s -c $JAR -b $JAR $BASE/productos); chk T13c "Se muestra 'Producto eliminado correctamente.'" $([ "$(has "$R" 'Producto eliminado correctamente.')" = 0 ] && echo 0 || echo 1)
curl -s -o /dev/null -c $JAR -b $JAR -X POST $BASE/productos --data-urlencode accion=eliminar --data-urlencode idProducto=999999
R=$(curl -s -c $JAR -b $JAR $BASE/productos); chk T13d "Eliminar un id inexistente informa el error" $([ "$(has "$R" 'No se encontró el producto a eliminar.')" = 0 ] && echo 0 || echo 1)

echo "----" | tee -a $OUT
echo "TOTAL: $((PASS+FAIL))  PASS: $PASS  FAIL: $FAIL" | tee -a $OUT
