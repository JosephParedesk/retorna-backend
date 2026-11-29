package co.retorna.cambios.domain.reglas;

import co.retorna.cambios.domain.model.Modalidad;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Condiciones acumuladas de una solicitud aprobada. Cada condicion recibe la
 * anterior y devuelve una nueva; asi la cobertura geografica puede degradar la
 * modalidad (R27) antes de que se calcule el costo de envio (R13/R14).
 */
public record Aprobacion(Modalidad modalidad, BigDecimal costoEnvio,
                         List<String> notas, List<EvaluacionRegla> traza) {

    public static Aprobacion inicial(Modalidad modalidad) {
        return new Aprobacion(modalidad, BigDecimal.ZERO, List.of(), List.of());
    }

    public Aprobacion conModalidad(Modalidad nueva) {
        return new Aprobacion(nueva, costoEnvio, notas, traza);
    }

    public Aprobacion conCosto(BigDecimal costo) {
        return new Aprobacion(modalidad, costo, notas, traza);
    }

    /** Registra la nota que la condicion deja al cliente y su rastro para la traza. */
    public Aprobacion anotando(CondicionAprobacion condicion, String nota) {
        List<String> siguientesNotas = new ArrayList<>(notas);
        siguientesNotas.add(nota);
        List<EvaluacionRegla> siguienteTraza = new ArrayList<>(traza);
        siguienteTraza.add(EvaluacionRegla.aplicada(condicion, nota));
        return new Aprobacion(modalidad, costoEnvio, List.copyOf(siguientesNotas), List.copyOf(siguienteTraza));
    }
}
