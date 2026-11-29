package co.retorna.cambios.application;

import co.retorna.cambios.domain.model.Indicadores;
import co.retorna.cambios.domain.port.IndicadoresRepository;

public class ConsultarIndicadores {

    private final IndicadoresRepository indicadores;

    public ConsultarIndicadores(IndicadoresRepository indicadores) {
        this.indicadores = indicadores;
    }

    public Indicadores ejecutar() {
        return indicadores.calcular();
    }
}
