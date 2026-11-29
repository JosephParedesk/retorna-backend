package co.retorna.cambios.application;

/** Lo que se pidio no existe. La capa web la traduce a 404. */
public class RecursoNoEncontrado extends RuntimeException {

    public RecursoNoEncontrado(String mensaje) {
        super(mensaje);
    }
}
