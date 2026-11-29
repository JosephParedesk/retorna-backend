package co.retorna.cambios.web.dto;

import co.retorna.cambios.domain.model.NuevoPedido;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.util.List;

/**
 * @param fecha fecha del pedido; si no viene, hoy. Permitir una fecha pasada es
 *              lo que deja probar el vencimiento de la ventana sin inventar
 *              dias transcurridos.
 */
public record PedidoRequest(
        String clienteEmail,
        LocalDate fecha,
        String canal,
        @NotEmpty(message = "el pedido necesita al menos una linea")
        @Valid List<LineaRequest> items) {

    public NuevoPedido aDominio(String clientePorDefecto, LocalDate hoy) {
        return new NuevoPedido(
                clienteEmail == null || clienteEmail.isBlank() ? clientePorDefecto : clienteEmail,
                fecha == null ? hoy : fecha,
                canal == null || canal.isBlank() ? "web" : canal,
                items.stream().map(linea -> new NuevoPedido.Linea(linea.varianteId(), linea.cantidad())).toList());
    }

    public record LineaRequest(
            @NotBlank(message = "cada linea necesita una variante") String varianteId,
            @Positive(message = "la cantidad debe ser mayor que cero") int cantidad) {
    }
}
