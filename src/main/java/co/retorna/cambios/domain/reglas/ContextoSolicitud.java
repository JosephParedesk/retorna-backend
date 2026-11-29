package co.retorna.cambios.domain.reglas;

import co.retorna.cambios.domain.model.ItemPedido;
import co.retorna.cambios.domain.model.Modalidad;
import co.retorna.cambios.domain.model.MotivoCambio;
import co.retorna.cambios.domain.model.Producto;
import co.retorna.cambios.domain.model.SoporteCompra;
import co.retorna.cambios.domain.model.TipoProducto;
import co.retorna.cambios.domain.model.Variante;
import java.math.BigDecimal;

/**
 * Todo lo que el motor necesita para decidir, ya resuelto: parte lo declara el
 * cliente en el formulario y parte se lee de la base (fecha del pedido,
 * catalogo, stock, politicas vigentes y cambios previos del item).
 *
 * @param varianteDestino talla/color a la que se quiere cambiar; null en una devolucion
 * @param productoDestino referencia destino; null cuando se cambia de talla dentro de la misma
 */
public record ContextoSolicitud(
        ItemPedido item,
        Producto productoDestino,
        Variante varianteDestino,
        MotivoCambio motivo,
        int diasDesdeEntrega,
        boolean campanaVigente,
        boolean diaSinIva,
        boolean sinUso,
        boolean etiquetaOriginal,
        SoporteCompra soporte,
        Modalidad modalidad,
        String ciudad,
        String canalCompra) {

    public TipoProducto tipo() {
        return item.producto().tipo();
    }

    public boolean promocional() {
        return item.producto().promocional();
    }

    public boolean personalizada() {
        return item.producto().personalizada();
    }

    public int cambiosPrevios() {
        return item.cambiosPrevios();
    }

    public BigDecimal valorOrigen() {
        return item.precio();
    }

    /** R23: dentro de la misma referencia el cambio de talla no mueve el valor. */
    public BigDecimal valorDestino() {
        return mismaReferencia() ? valorOrigen() : productoDestino.precio();
    }

    public boolean mismaReferencia() {
        return productoDestino == null || productoDestino.id().equals(item.producto().id());
    }

    public boolean mismoValor() {
        return valorDestino().compareTo(valorOrigen()) == 0;
    }

    /**
     * R01/R02/R03: la ventana depende de si hay campana vigente y de si el
     * articulo es prenda o calzado. El calzado nunca hereda los 60 dias (R28).
     */
    public int ventanaAplicableDias() {
        if (campanaVigente && tipo() == TipoProducto.PRENDA) {
            return PoliticaCambios.VENTANA_CAMPANA_PRENDAS_DIAS;
        }
        return tipo() == TipoProducto.CALZADO
                ? PoliticaCambios.VENTANA_CALZADO_DIAS
                : PoliticaCambios.VENTANA_GENERAL_DIAS;
    }
}
