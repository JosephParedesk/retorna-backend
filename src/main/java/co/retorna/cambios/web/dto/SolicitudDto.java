package co.retorna.cambios.web.dto;

import co.retorna.cambios.domain.model.ResultadoInspeccion;
import co.retorna.cambios.domain.model.SolicitudCambio;
import co.retorna.cambios.domain.reglas.EvaluacionRegla;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record SolicitudDto(
        String id,
        String itemPedidoId,
        LocalDate fecha,
        String motivo,
        String estado,
        String modalidad,
        String ciudad,
        int diasDesdeEntrega,
        boolean aprobada,
        String reglaRechazo,
        String motivoRechazo,
        BigDecimal costoEnvio,
        String resultadoInspeccion,
        List<String> notas,
        List<EvaluacionDto> evaluaciones) {

    public static SolicitudDto de(SolicitudCambio solicitud) {
        return new SolicitudDto(solicitud.id(), solicitud.itemPedidoId(), solicitud.fecha(),
                solicitud.motivo().etiqueta(), solicitud.estado().etiqueta(),
                solicitud.modalidad().etiqueta(), solicitud.ciudad(), solicitud.diasDesdeEntrega(),
                solicitud.aprobada(), solicitud.reglaRechazo(), solicitud.motivoRechazo(),
                solicitud.costoEnvio(), etiqueta(solicitud.resultadoInspeccion()),
                solicitud.notas(), solicitud.evaluaciones().stream().map(EvaluacionDto::de).toList());
    }

    private static String etiqueta(ResultadoInspeccion resultado) {
        return resultado == null ? null : resultado.etiqueta();
    }

    public record EvaluacionDto(String reglaId, String descripcion, boolean cumple, String nota) {

        static EvaluacionDto de(EvaluacionRegla evaluacion) {
            return new EvaluacionDto(evaluacion.reglaId(), evaluacion.descripcion(),
                    evaluacion.cumple(), evaluacion.nota());
        }
    }
}
