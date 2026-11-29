package co.retorna.cambios.application;

import co.retorna.cambios.domain.modelo.ModeloDinamico;
import co.retorna.cambios.domain.modelo.ParametrosModelo;
import co.retorna.cambios.domain.modelo.ProyeccionFlujo;
import co.retorna.cambios.domain.modelo.ResumenFinanciero;

/** Corre el modelo de la seccion 3 con los supuestos que llegan del tablero. */
public class SimularModelo {

    private final ModeloDinamico modelo;

    public SimularModelo(ModeloDinamico modelo) {
        this.modelo = modelo;
    }

    public Resultado ejecutar(ParametrosModelo parametros, int dias) {
        ProyeccionFlujo proyeccion = modelo.proyectar(parametros, dias);
        return new Resultado(proyeccion, modelo.resumir(proyeccion, parametros));
    }

    public record Resultado(ProyeccionFlujo proyeccion, ResumenFinanciero financiero) {
    }
}
