package co.retorna.cambios.application;

import co.retorna.cambios.domain.model.ResultadoInspeccion;
import co.retorna.cambios.domain.model.SolicitudCambio;
import co.retorna.cambios.domain.port.SolicitudRepository;

/**
 * R30: la bodega recibe la unidad, la revisa y la clasifica. Solo una solicitud
 * aprobada llega a inspeccion; el resultado alimenta el movimiento de
 * inventario (reintegro o merma) pero nunca revierte la aprobacion.
 */
public class RegistrarInspeccion {

    private final SolicitudRepository solicitudes;

    public RegistrarInspeccion(SolicitudRepository solicitudes) {
        this.solicitudes = solicitudes;
    }

    public SolicitudCambio ejecutar(String solicitudId, ResultadoInspeccion resultado) {
        SolicitudCambio solicitud = solicitudes.buscar(solicitudId)
                .orElseThrow(() -> new RecursoNoEncontrado("no existe la solicitud " + solicitudId));
        if (!solicitud.aprobada()) {
            throw new IllegalStateException("una solicitud rechazada no llega a inspeccion");
        }
        if (solicitud.resultadoInspeccion() != null) {
            throw new IllegalStateException("la solicitud " + solicitudId + " ya fue inspeccionada");
        }
        return solicitudes.registrarInspeccion(solicitudId, resultado);
    }
}
