package co.retorna.cambios.web.dto;

import co.retorna.cambios.application.EvaluarSolicitudCambio;
import co.retorna.cambios.domain.model.Modalidad;
import co.retorna.cambios.domain.model.MotivoCambio;
import co.retorna.cambios.domain.model.SoporteCompra;
import jakarta.validation.constraints.NotBlank;

/**
 * Solo lo que el cliente puede declarar. La categoria del articulo, su precio,
 * el stock, los cambios previos, los dias transcurridos y las campanas vigentes
 * los resuelve el servidor contra la base: no se aceptan del cliente porque
 * decidirian la aprobacion.
 */
public record SolicitudRequest(
        @NotBlank(message = "falta el item del pedido") String itemPedidoId,
        String varianteDestinoId,
        @NotBlank(message = "falta el motivo") String motivo,
        boolean sinUso,
        boolean etiquetaOriginal,
        @NotBlank(message = "falta el soporte de compra") String soporte,
        @NotBlank(message = "falta la modalidad de recogida") String modalidad,
        @NotBlank(message = "falta la ciudad") String ciudad) {

    public EvaluarSolicitudCambio.Comando aDominio() {
        return new EvaluarSolicitudCambio.Comando(itemPedidoId,
                varianteDestinoId == null || varianteDestinoId.isBlank() ? null : varianteDestinoId,
                MotivoCambio.desde(motivo), sinUso, etiquetaOriginal,
                SoporteCompra.desde(soporte), Modalidad.desde(modalidad), ciudad);
    }
}
