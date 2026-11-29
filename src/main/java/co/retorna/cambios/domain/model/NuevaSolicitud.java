package co.retorna.cambios.domain.model;

import co.retorna.cambios.domain.reglas.Veredicto;
import java.time.LocalDate;

/**
 * Solicitud lista para persistir: lo que declaro el cliente, lo que el sistema
 * resolvio de la base y el veredicto del motor, todo junto para que la fila
 * guardada explique por si sola la decision.
 */
public record NuevaSolicitud(
        String itemPedidoId,
        String politicaId,
        String varianteDestinoId,
        LocalDate fecha,
        MotivoCambio motivo,
        int diasDesdeEntrega,
        boolean campanaVigente,
        boolean sinUso,
        boolean etiquetaOriginal,
        SoporteCompra soporte,
        String ciudad,
        Veredicto veredicto) {
}
