package co.retorna.cambios.web;

import co.retorna.cambios.application.ConsultarIndicadores;
import co.retorna.cambios.application.SimularModelo;
import co.retorna.cambios.domain.model.Indicadores;
import co.retorna.cambios.domain.reglas.MotorDeReglas;
import co.retorna.cambios.web.dto.SimulacionRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Lo que alimenta el panel operativo: indicadores reales, reglas vigentes y la
 * simulacion del modelo dinamico.
 *
 * <p>Indicadores, proyeccion y resumen financiero se devuelven tal como los
 * produce el dominio: ya son modelos de lectura planos y un DTO uno a uno solo
 * agregaria una copia que mantener.
 */
@RestController
@RequestMapping("/api")
public class TableroController {

    private final ConsultarIndicadores consultarIndicadores;
    private final SimularModelo simularModelo;
    private final MotorDeReglas motor;

    public TableroController(ConsultarIndicadores consultarIndicadores, SimularModelo simularModelo,
                             MotorDeReglas motor) {
        this.consultarIndicadores = consultarIndicadores;
        this.simularModelo = simularModelo;
        this.motor = motor;
    }

    @GetMapping("/indicadores")
    public Indicadores indicadores() {
        return consultarIndicadores.ejecutar();
    }

    @GetMapping("/reglas")
    public List<MotorDeReglas.ReglaPublicada> reglas() {
        return motor.catalogo();
    }

    @PostMapping("/simulacion")
    public SimularModelo.Resultado simular(@Valid @RequestBody SimulacionRequest peticion) {
        return simularModelo.ejecutar(peticion.aDominio(), peticion.horizonte());
    }
}
