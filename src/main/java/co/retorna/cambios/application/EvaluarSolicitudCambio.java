package co.retorna.cambios.application;

import co.retorna.cambios.domain.model.ItemPedido;
import co.retorna.cambios.domain.model.Modalidad;
import co.retorna.cambios.domain.model.MotivoCambio;
import co.retorna.cambios.domain.model.NuevaSolicitud;
import co.retorna.cambios.domain.model.Pedido;
import co.retorna.cambios.domain.model.Producto;
import co.retorna.cambios.domain.model.SolicitudCambio;
import co.retorna.cambios.domain.model.SoporteCompra;
import co.retorna.cambios.domain.model.Variante;
import co.retorna.cambios.domain.port.CatalogoRepository;
import co.retorna.cambios.domain.port.PedidoRepository;
import co.retorna.cambios.domain.port.PoliticaRepository;
import co.retorna.cambios.domain.port.SolicitudRepository;
import co.retorna.cambios.domain.reglas.ContextoSolicitud;
import co.retorna.cambios.domain.reglas.MotorDeReglas;
import co.retorna.cambios.domain.reglas.Veredicto;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/**
 * Caso de uso central, en el orden del diagrama de secuencia (seccion 4.5): se
 * consulta el pedido y su fecha de entrega, se resuelve la variante destino, se
 * leen las politicas vigentes, el motor decide y la decision se persiste con su
 * traza.
 *
 * <p>El cliente solo declara lo que el sistema no puede verificar solo: estado
 * fisico, etiqueta, soporte, modalidad y ciudad. Categoria, precio, stock,
 * cambios previos, dias transcurridos y campanas salen de la base.
 */
public class EvaluarSolicitudCambio {

    private final PedidoRepository pedidos;
    private final CatalogoRepository catalogo;
    private final PoliticaRepository politicas;
    private final SolicitudRepository solicitudes;
    private final MotorDeReglas motor;

    public EvaluarSolicitudCambio(PedidoRepository pedidos, CatalogoRepository catalogo,
                                  PoliticaRepository politicas, SolicitudRepository solicitudes,
                                  MotorDeReglas motor) {
        this.pedidos = pedidos;
        this.catalogo = catalogo;
        this.politicas = politicas;
        this.solicitudes = solicitudes;
        this.motor = motor;
    }

    public SolicitudCambio ejecutar(Comando comando, LocalDate hoy) {
        Pedido pedido = pedidos.buscarPorItem(comando.itemPedidoId())
                .orElseThrow(() -> new RecursoNoEncontrado("no existe el item " + comando.itemPedidoId()));
        ItemPedido item = pedido.items().stream()
                .filter(linea -> linea.id().equals(comando.itemPedidoId()))
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontrado("no existe el item " + comando.itemPedidoId()));

        Producto productoDestino = destino(comando.varianteDestinoId());
        Variante varianteDestino = productoDestino == null ? null
                : variante(productoDestino, comando.varianteDestinoId());

        boolean campanaVigente = politicas.vigente(PoliticaRepository.TIPO_CAMPANA_PRENDAS, hoy).isPresent();
        boolean diaSinIva = politicas.vigente(PoliticaRepository.TIPO_DIA_SIN_IVA, hoy).isPresent();
        int diasDesdeEntrega = (int) ChronoUnit.DAYS.between(pedido.fecha(), hoy);

        ContextoSolicitud contexto = new ContextoSolicitud(item, productoDestino, varianteDestino,
                comando.motivo(), diasDesdeEntrega, campanaVigente, diaSinIva, comando.sinUso(),
                comando.etiquetaOriginal(), comando.soporte(), comando.modalidad(), comando.ciudad(),
                pedido.canal());

        Veredicto veredicto = motor.evaluar(contexto);

        return solicitudes.guardar(new NuevaSolicitud(item.id(), politicaAplicable(campanaVigente, hoy),
                comando.varianteDestinoId(), hoy, comando.motivo(), diasDesdeEntrega, campanaVigente,
                comando.sinUso(), comando.etiquetaOriginal(), comando.soporte(), comando.ciudad(),
                veredicto));
    }

    private Producto destino(String varianteDestinoId) {
        if (varianteDestinoId == null) {
            return null;
        }
        return catalogo.buscarPorVariante(varianteDestinoId)
                .orElseThrow(() -> new RecursoNoEncontrado("no existe la variante " + varianteDestinoId));
    }

    private Variante variante(Producto producto, String varianteId) {
        return producto.variantes().stream()
                .filter(v -> v.id().equals(varianteId))
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontrado("no existe la variante " + varianteId));
    }

    /** La solicitud queda amarrada a la politica que la rigio, campana o ventana general. */
    private String politicaAplicable(boolean campanaVigente, LocalDate hoy) {
        Optional<String> campana = campanaVigente
                ? politicas.vigente(PoliticaRepository.TIPO_CAMPANA_PRENDAS, hoy)
                : Optional.empty();
        return campana
                .or(() -> politicas.vigente(PoliticaRepository.TIPO_VENTANA_GENERAL, hoy))
                .orElseThrow(() -> new IllegalStateException(
                        "no hay ninguna politica vigente el " + hoy + ": revise la tabla politica_vigente"));
    }

    /** Lo que el cliente declara en el formulario; el resto lo resuelve el caso de uso. */
    public record Comando(
            String itemPedidoId,
            String varianteDestinoId,
            MotivoCambio motivo,
            boolean sinUso,
            boolean etiquetaOriginal,
            SoporteCompra soporte,
            Modalidad modalidad,
            String ciudad) {
    }
}
