package co.retorna.cambios.infrastructure.config;

import co.retorna.cambios.application.ConsultarCatalogo;
import co.retorna.cambios.application.ConsultarIndicadores;
import co.retorna.cambios.application.ConsultarPedidos;
import co.retorna.cambios.application.EvaluarSolicitudCambio;
import co.retorna.cambios.application.RegistrarInspeccion;
import co.retorna.cambios.application.RegistrarPedido;
import co.retorna.cambios.application.SimularModelo;
import co.retorna.cambios.domain.modelo.ModeloDinamico;
import co.retorna.cambios.domain.port.CatalogoRepository;
import co.retorna.cambios.domain.port.IndicadoresRepository;
import co.retorna.cambios.domain.port.PedidoRepository;
import co.retorna.cambios.domain.port.PoliticaRepository;
import co.retorna.cambios.domain.port.SolicitudRepository;
import co.retorna.cambios.domain.reglas.MotorDeReglas;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Los casos de uso reciben puertos, nunca implementaciones. Cambiar MySQL por
 * otra cosa se resuelve aqui y en {@code infrastructure.persistence}.
 */
@Configuration
public class CasosDeUsoConfig {

    @Bean
    public ConsultarCatalogo consultarCatalogo(CatalogoRepository catalogo) {
        return new ConsultarCatalogo(catalogo);
    }

    @Bean
    public RegistrarPedido registrarPedido(PedidoRepository pedidos) {
        return new RegistrarPedido(pedidos);
    }

    @Bean
    public ConsultarPedidos consultarPedidos(PedidoRepository pedidos, SolicitudRepository solicitudes) {
        return new ConsultarPedidos(pedidos, solicitudes);
    }

    @Bean
    public EvaluarSolicitudCambio evaluarSolicitudCambio(PedidoRepository pedidos, CatalogoRepository catalogo,
                                                         PoliticaRepository politicas,
                                                         SolicitudRepository solicitudes, MotorDeReglas motor) {
        return new EvaluarSolicitudCambio(pedidos, catalogo, politicas, solicitudes, motor);
    }

    @Bean
    public RegistrarInspeccion registrarInspeccion(SolicitudRepository solicitudes) {
        return new RegistrarInspeccion(solicitudes);
    }

    @Bean
    public ConsultarIndicadores consultarIndicadores(IndicadoresRepository indicadores) {
        return new ConsultarIndicadores(indicadores);
    }

    @Bean
    public SimularModelo simularModelo(ModeloDinamico modelo) {
        return new SimularModelo(modelo);
    }
}
