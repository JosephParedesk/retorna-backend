package co.retorna.cambios.infrastructure.config;

import co.retorna.cambios.domain.modelo.ModeloDinamico;
import co.retorna.cambios.domain.reglas.MotorDeReglas;
import co.retorna.cambios.domain.reglas.impl.CondicionCanalCompra;
import co.retorna.cambios.domain.reglas.impl.CondicionCobertura;
import co.retorna.cambios.domain.reglas.impl.CondicionCostoEnvio;
import co.retorna.cambios.domain.reglas.impl.CondicionCostoOperativo;
import co.retorna.cambios.domain.reglas.impl.CondicionDiferenciaValor;
import co.retorna.cambios.domain.reglas.impl.CondicionStockTalla;
import co.retorna.cambios.domain.reglas.impl.ReglaDiaSinIva;
import co.retorna.cambios.domain.reglas.impl.ReglaEstadoPrenda;
import co.retorna.cambios.domain.reglas.impl.ReglaEtiquetaOriginal;
import co.retorna.cambios.domain.reglas.impl.ReglaPersonalizacion;
import co.retorna.cambios.domain.reglas.impl.ReglaPromocional;
import co.retorna.cambios.domain.reglas.impl.ReglaSoporteCompra;
import co.retorna.cambios.domain.reglas.impl.ReglaVentanaTiempo;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * El unico lugar donde se declara el orden de las reglas.
 *
 * <p>El dominio no conoce Spring, asi que se ensambla aqui. El orden importa
 * dos veces: las exclusiones absolutas (personalizada, promocional) van primero
 * para que el motivo de rechazo sea el mas especifico, y la cobertura
 * geografica corre antes que el costo de envio porque puede degradar la
 * modalidad y con ella la tarifa.
 */
@Configuration
public class ReglasConfig {

    @Bean
    public MotorDeReglas motorDeReglas() {
        return new MotorDeReglas(
                List.of(new ReglaPersonalizacion(),
                        new ReglaPromocional(),
                        new ReglaVentanaTiempo(),
                        new ReglaEstadoPrenda(),
                        new ReglaEtiquetaOriginal(),
                        new ReglaSoporteCompra(),
                        new ReglaDiaSinIva()),
                List.of(new CondicionCobertura(),
                        new CondicionCostoEnvio(),
                        new CondicionStockTalla(),
                        new CondicionDiferenciaValor(),
                        new CondicionCanalCompra(),
                        new CondicionCostoOperativo()));
    }

    @Bean
    public ModeloDinamico modeloDinamico() {
        return new ModeloDinamico();
    }
}
