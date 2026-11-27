package dominio;

/**
 * Se lanza cuando un dato tiene el formato correcto pero no tiene sentido
 * (un título vacío, una puntuación fuera de rango, unas horas negativas...).
 */
public class DatoInvalidoException extends Exception {

    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
