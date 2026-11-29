package co.retorna.cambios.domain.port;

import co.retorna.cambios.domain.model.NuevaSolicitud;
import co.retorna.cambios.domain.model.ResultadoInspeccion;
import co.retorna.cambios.domain.model.SolicitudCambio;
import java.util.List;
import java.util.Optional;

public interface SolicitudRepository {

    SolicitudCambio guardar(NuevaSolicitud nueva);

    Optional<SolicitudCambio> buscar(String solicitudId);

    List<SolicitudCambio> listarPorPedido(String pedidoId);

    /**
     * R30: registra la inspeccion y el movimiento de inventario que genera.
     * Reclasificar la unidad como merma no revierte la aprobacion previa.
     */
    SolicitudCambio registrarInspeccion(String solicitudId, ResultadoInspeccion resultado);
}
