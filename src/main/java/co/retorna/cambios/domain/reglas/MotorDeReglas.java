package co.retorna.cambios.domain.reglas;

import java.util.ArrayList;
import java.util.List;

/**
 * Evalua una solicitud en dos pasos: primero las reglas de elegibilidad, que
 * pueden rechazarla, y despues las condiciones de aprobacion, que fijan
 * modalidad, costo de envio y notas. Se detiene en la primera regla incumplida
 * para que el motivo de rechazo sea uno solo y trazable.
 */
public final class MotorDeReglas {

    private final List<ReglaElegibilidad> reglas;
    private final List<CondicionAprobacion> condiciones;

    public MotorDeReglas(List<ReglaElegibilidad> reglas, List<CondicionAprobacion> condiciones) {
        this.reglas = List.copyOf(reglas);
        this.condiciones = List.copyOf(condiciones);
    }

    public Veredicto evaluar(ContextoSolicitud solicitud) {
        List<EvaluacionRegla> traza = new ArrayList<>();
        for (ReglaElegibilidad regla : reglas) {
            var motivoRechazo = regla.aplica(solicitud);
            if (motivoRechazo.isPresent()) {
                traza.add(EvaluacionRegla.fallida(regla, motivoRechazo.get()));
                return Veredicto.rechazada(regla, motivoRechazo.get(), solicitud.modalidad(), traza);
            }
            traza.add(EvaluacionRegla.superada(regla));
        }

        Aprobacion aprobacion = Aprobacion.inicial(solicitud.modalidad());
        for (CondicionAprobacion condicion : condiciones) {
            aprobacion = condicion.aplicar(solicitud, aprobacion);
        }
        return Veredicto.aprobada(aprobacion, traza);
    }

    /** Catalogo de reglas vigentes, para el modulo de reglas del tablero. */
    public List<ReglaPublicada> catalogo() {
        List<ReglaPublicada> catalogo = new ArrayList<>();
        reglas.forEach(r -> catalogo.add(new ReglaPublicada(r.id(), r.descripcion(), "elegibilidad")));
        condiciones.forEach(c -> catalogo.add(new ReglaPublicada(c.id(), c.descripcion(), "condicion de aprobacion")));
        return List.copyOf(catalogo);
    }

    /** Una regla tal como se muestra en el tablero, sin evaluar. */
    public record ReglaPublicada(String id, String descripcion, String tipo) {
    }
}
