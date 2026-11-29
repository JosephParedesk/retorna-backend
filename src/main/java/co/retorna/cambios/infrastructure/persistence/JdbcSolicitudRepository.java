package co.retorna.cambios.infrastructure.persistence;

import co.retorna.cambios.application.RecursoNoEncontrado;
import co.retorna.cambios.domain.model.EstadoSolicitud;
import co.retorna.cambios.domain.model.Modalidad;
import co.retorna.cambios.domain.model.MotivoCambio;
import co.retorna.cambios.domain.model.NuevaSolicitud;
import co.retorna.cambios.domain.model.ResultadoInspeccion;
import co.retorna.cambios.domain.model.SolicitudCambio;
import co.retorna.cambios.domain.port.SolicitudRepository;
import co.retorna.cambios.domain.reglas.EvaluacionRegla;
import co.retorna.cambios.domain.reglas.Veredicto;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class JdbcSolicitudRepository implements SolicitudRepository {

    private static final String SELECT_SOLICITUD = """
            SELECT s.id, s.item_pedido_id, s.fecha_solicitud, s.modalidad, s.ciudad,
                   s.dias_desde_entrega, s.aprobada, s.regla_rechazo, s.motivo_rechazo,
                   s.costo_envio, m.descripcion AS motivo, e.descripcion AS estado,
                   i.resultado AS resultado_inspeccion
              FROM solicitud_cambio s
              JOIN motivo m     ON m.id = s.motivo_id
              JOIN estado e     ON e.id = s.estado_id
              LEFT JOIN inspeccion i ON i.solicitud_id = s.id
            """;

    private final JdbcClient jdbc;

    public JdbcSolicitudRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    @Transactional
    public SolicitudCambio guardar(NuevaSolicitud nueva) {
        String id = UUID.randomUUID().toString();
        Veredicto veredicto = nueva.veredicto();
        EstadoSolicitud estado = veredicto.aprobada() ? EstadoSolicitud.APROBADA : EstadoSolicitud.RECHAZADA;

        jdbc.sql("""
                        INSERT INTO solicitud_cambio (
                            id, item_pedido_id, motivo_id, estado_id, politica_id, fecha_solicitud,
                            variante_destino_id, dias_desde_entrega, campana_vigente, sin_uso,
                            etiqueta_original, soporte, modalidad, ciudad, aprobada,
                            regla_rechazo, motivo_rechazo, costo_envio)
                        VALUES (?, ?,
                            (SELECT id FROM motivo WHERE descripcion = ?),
                            (SELECT id FROM estado WHERE descripcion = ?),
                            ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""")
                .params(id, nueva.itemPedidoId(), nueva.motivo().etiqueta(), estado.etiqueta(),
                        nueva.politicaId(), nueva.fecha(), nueva.varianteDestinoId(),
                        nueva.diasDesdeEntrega(), nueva.campanaVigente(), nueva.sinUso(),
                        nueva.etiquetaOriginal(), nueva.soporte().etiqueta(),
                        veredicto.modalidad().etiqueta(), nueva.ciudad(), veredicto.aprobada(),
                        veredicto.reglaRechazo(), veredicto.motivoRechazo(), veredicto.costoEnvio())
                .update();

        guardarTraza(id, veredicto.evaluaciones());

        return new SolicitudCambio(id, nueva.itemPedidoId(), nueva.fecha(), nueva.motivo(), estado,
                veredicto.modalidad(), nueva.ciudad(), nueva.diasDesdeEntrega(), veredicto.aprobada(),
                veredicto.reglaRechazo(), veredicto.motivoRechazo(), veredicto.costoEnvio(),
                null, veredicto.evaluaciones());
    }

    @Override
    public Optional<SolicitudCambio> buscar(String solicitudId) {
        List<SolicitudCambio> encontradas = consultar(SELECT_SOLICITUD + " WHERE s.id = ?", solicitudId);
        return encontradas.stream().findFirst();
    }

    @Override
    public List<SolicitudCambio> listarPorPedido(String pedidoId) {
        return consultar(SELECT_SOLICITUD + """
                 JOIN item_pedido ip ON ip.id = s.item_pedido_id
                 WHERE ip.pedido_id = ?
                 ORDER BY s.creado_en DESC""", pedidoId);
    }

    /**
     * R30: reclasificar la unidad como merma no revierte la aprobacion previa,
     * solo cambia el movimiento de inventario que genera.
     */
    @Override
    @Transactional
    public SolicitudCambio registrarInspeccion(String solicitudId, ResultadoInspeccion resultado) {
        String inspeccionId = UUID.randomUUID().toString();
        LocalDate hoy = LocalDate.now();

        jdbc.sql("""
                        INSERT INTO inspeccion (id, solicitud_id, bodega_id, fecha, resultado)
                        VALUES (?, ?, (SELECT id FROM bodega ORDER BY nombre LIMIT 1), ?, ?)""")
                .params(inspeccionId, solicitudId, hoy, resultado.etiqueta())
                .update();

        jdbc.sql("""
                        INSERT INTO movimiento_inventario (id, inspeccion_id, bodega_id, tipo_movimiento, fecha)
                        VALUES (?, ?, (SELECT bodega_id FROM inspeccion WHERE id = ?), ?, ?)""")
                .params(UUID.randomUUID().toString(), inspeccionId, inspeccionId,
                        resultado.tipoMovimiento(), hoy)
                .update();

        jdbc.sql("UPDATE solicitud_cambio SET estado_id = (SELECT id FROM estado WHERE descripcion = ?) WHERE id = ?")
                .params(EstadoSolicitud.INSPECCIONADA.etiqueta(), solicitudId)
                .update();

        return buscar(solicitudId)
                .orElseThrow(() -> new RecursoNoEncontrado("no existe la solicitud " + solicitudId));
    }

    private List<SolicitudCambio> consultar(String sql, Object parametro) {
        List<SolicitudCambio> solicitudes = jdbc.sql(sql)
                .param(parametro)
                .query((fila, numero) -> new SolicitudCambio(
                        fila.getString("id"),
                        fila.getString("item_pedido_id"),
                        fila.getObject("fecha_solicitud", LocalDate.class),
                        MotivoCambio.desde(fila.getString("motivo")),
                        EstadoSolicitud.valueOf(fila.getString("estado").toUpperCase()),
                        Modalidad.desde(fila.getString("modalidad")),
                        fila.getString("ciudad"),
                        fila.getInt("dias_desde_entrega"),
                        fila.getBoolean("aprobada"),
                        fila.getString("regla_rechazo"),
                        fila.getString("motivo_rechazo"),
                        fila.getBigDecimal("costo_envio"),
                        resultadoInspeccion(fila.getString("resultado_inspeccion")),
                        List.of()))
                .list();
        if (solicitudes.isEmpty()) {
            return solicitudes;
        }
        Map<String, List<EvaluacionRegla>> traza = trazaDe(solicitudes.stream().map(SolicitudCambio::id).toList());
        return solicitudes.stream()
                .map(s -> conTraza(s, traza.getOrDefault(s.id(), List.of())))
                .toList();
    }

    private void guardarTraza(String solicitudId, List<EvaluacionRegla> evaluaciones) {
        for (int orden = 0; orden < evaluaciones.size(); orden++) {
            EvaluacionRegla evaluacion = evaluaciones.get(orden);
            jdbc.sql("""
                            INSERT INTO evaluacion_regla (id, solicitud_id, orden, regla_id, descripcion, cumple, nota)
                            VALUES (?, ?, ?, ?, ?, ?, ?)""")
                    .params(UUID.randomUUID().toString(), solicitudId, orden, evaluacion.reglaId(),
                            evaluacion.descripcion(), evaluacion.cumple(), evaluacion.nota())
                    .update();
        }
    }

    private Map<String, List<EvaluacionRegla>> trazaDe(List<String> solicitudIds) {
        String marcadores = solicitudIds.stream().map(id -> "?").collect(Collectors.joining(", "));
        record Fila(String solicitudId, EvaluacionRegla evaluacion) {
        }
        return jdbc.sql("""
                        SELECT solicitud_id, regla_id, descripcion, cumple, nota
                          FROM evaluacion_regla
                         WHERE solicitud_id IN (%s)
                         ORDER BY solicitud_id, orden""".formatted(marcadores))
                .params(solicitudIds)
                .query((fila, numero) -> new Fila(fila.getString("solicitud_id"),
                        new EvaluacionRegla(fila.getString("regla_id"), fila.getString("descripcion"),
                                fila.getBoolean("cumple"), fila.getString("nota"))))
                .list().stream()
                .collect(Collectors.groupingBy(Fila::solicitudId,
                        Collectors.mapping(Fila::evaluacion, Collectors.toList())));
    }

    private static SolicitudCambio conTraza(SolicitudCambio solicitud, List<EvaluacionRegla> traza) {
        return new SolicitudCambio(solicitud.id(), solicitud.itemPedidoId(), solicitud.fecha(),
                solicitud.motivo(), solicitud.estado(), solicitud.modalidad(), solicitud.ciudad(),
                solicitud.diasDesdeEntrega(), solicitud.aprobada(), solicitud.reglaRechazo(),
                solicitud.motivoRechazo(), solicitud.costoEnvio(), solicitud.resultadoInspeccion(), traza);
    }

    private static ResultadoInspeccion resultadoInspeccion(String valor) {
        return valor == null ? null : ResultadoInspeccion.desde(valor);
    }
}
