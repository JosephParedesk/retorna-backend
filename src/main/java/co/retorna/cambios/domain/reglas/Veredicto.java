package co.retorna.cambios.domain.reglas;

import co.retorna.cambios.domain.model.Modalidad;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Decision del motor sobre una solicitud, con la traza que la sustenta. */
public record Veredicto(
        boolean aprobada,
        String reglaRechazo,
        String motivoRechazo,
        Modalidad modalidad,
        BigDecimal costoEnvio,
        List<String> notas,
        List<EvaluacionRegla> evaluaciones) {

    public static Veredicto rechazada(ReglaElegibilidad regla, String motivo,
                                      Modalidad modalidadSolicitada, List<EvaluacionRegla> traza) {
        return new Veredicto(false, regla.id(), motivo, modalidadSolicitada,
                BigDecimal.ZERO, List.of(), List.copyOf(traza));
    }

    public static Veredicto aprobada(Aprobacion aprobacion, List<EvaluacionRegla> traza) {
        List<EvaluacionRegla> completa = new ArrayList<>(traza);
        completa.addAll(aprobacion.traza());
        return new Veredicto(true, null, null, aprobacion.modalidad(), aprobacion.costoEnvio(),
                aprobacion.notas(), List.copyOf(completa));
    }
}
