package co.retorna.cambios.domain.reglas.impl;

import co.retorna.cambios.domain.model.TipoProducto;
import co.retorna.cambios.domain.reglas.ContextoSolicitud;
import co.retorna.cambios.domain.reglas.ReglaElegibilidad;
import java.util.Optional;

/**
 * R01 / R02 / R03 / R15 / R28, con la excepcion de R22.
 *
 * <p>Treinta dias en general; sesenta para prendas mientras haya campana
 * vigente; treinta siempre para calzado, aunque la campana de prendas este
 * abierta. La garantia por defecto de fabrica no vence.
 */
public final class ReglaVentanaTiempo implements ReglaElegibilidad {

    @Override
    public String id() {
        return "R01";
    }

    @Override
    public String descripcion() {
        return "Ventana de cambio: 30 dias general, 60 para prendas en campana, 30 para calzado";
    }

    @Override
    public Optional<String> aplica(ContextoSolicitud solicitud) {
        if (solicitud.motivo().esGarantia()) {
            return Optional.empty();
        }
        int ventana = solicitud.ventanaAplicableDias();
        if (solicitud.diasDesdeEntrega() <= ventana) {
            return Optional.empty();
        }
        if (solicitud.campanaVigente() && solicitud.tipo() == TipoProducto.CALZADO) {
            return Optional.of("el calzado queda excluido de la campana de prendas despues de "
                    + ventana + " dias");
        }
        return Optional.of("fuera de la ventana permitida (" + solicitud.diasDesdeEntrega()
                + " dias > " + ventana + ")");
    }
}
