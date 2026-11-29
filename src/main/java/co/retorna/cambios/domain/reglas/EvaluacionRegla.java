package co.retorna.cambios.domain.reglas;

/**
 * Rastro de una regla evaluada. Es lo que alimenta el "modulo de reglas" de la
 * seccion 5: que se evaluo, si la solicitud lo supero y por que.
 */
public record EvaluacionRegla(String reglaId, String descripcion, boolean cumple, String nota) {

    public static EvaluacionRegla superada(ReglaElegibilidad regla) {
        return new EvaluacionRegla(regla.id(), regla.descripcion(), true, null);
    }

    public static EvaluacionRegla fallida(ReglaElegibilidad regla, String motivo) {
        return new EvaluacionRegla(regla.id(), regla.descripcion(), false, motivo);
    }

    public static EvaluacionRegla aplicada(CondicionAprobacion condicion, String nota) {
        return new EvaluacionRegla(condicion.id(), condicion.descripcion(), true, nota);
    }
}
