package co.edu.sena.inventario.util;

/**
 * Utilidades para generar HTML de forma segura.
 */
public final class Html {

    private Html() {
    }

    /**
     * Escapa los caracteres especiales de HTML para evitar ataques XSS
     * cuando se imprimen datos ingresados por el usuario.
     *
     * @param texto texto original (puede ser null)
     * @return texto seguro para insertar en una página HTML
     */
    public static String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        StringBuilder resultado = new StringBuilder(texto.length() + 16);
        for (char caracter : texto.toCharArray()) {
            switch (caracter) {
                case '&' -> resultado.append("&amp;");
                case '<' -> resultado.append("&lt;");
                case '>' -> resultado.append("&gt;");
                case '"' -> resultado.append("&quot;");
                case '\'' -> resultado.append("&#39;");
                default -> resultado.append(caracter);
            }
        }
        return resultado.toString();
    }
}
