package co.retorna.cambios.domain.model;

import co.retorna.cambios.domain.reglas.EvaluacionRegla;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Solicitud ya evaluada y persistida. Las notas no se guardan aparte: son las
 * evaluaciones superadas que dejaron mensaje, para que la fila y la explicacion
 * que ve el cliente no puedan contradecirse.
 */
public record SolicitudCambio(
        String id,
        String itemPedidoId,
        LocalDate fecha,
        MotivoCambio motivo,
        EstadoSolicitud estado,
        Modalidad modalidad,
        String ciudad,
        int diasDesdeEntrega,
        boolean aprobada,
        String reglaRechazo,
        String motivoRechazo,
        BigDecimal costoEnvio,
        ResultadoInspeccion resultadoInspeccion,
        List<EvaluacionRegla> evaluaciones) {

    public List<String> notas() {
        return evaluaciones.stream()
                .filter(evaluacion -> evaluacion.cumple() && evaluacion.nota() != null)
                .map(EvaluacionRegla::nota)
                .toList();
    }
}
