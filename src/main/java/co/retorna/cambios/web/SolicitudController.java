package co.retorna.cambios.web;

import co.retorna.cambios.application.EvaluarSolicitudCambio;
import co.retorna.cambios.application.RegistrarInspeccion;
import co.retorna.cambios.web.dto.InspeccionRequest;
import co.retorna.cambios.web.dto.SolicitudDto;
import co.retorna.cambios.web.dto.SolicitudRequest;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/solicitudes")
public class SolicitudController {

    private final EvaluarSolicitudCambio evaluarSolicitud;
    private final RegistrarInspeccion registrarInspeccion;

    public SolicitudController(EvaluarSolicitudCambio evaluarSolicitud, RegistrarInspeccion registrarInspeccion) {
        this.evaluarSolicitud = evaluarSolicitud;
        this.registrarInspeccion = registrarInspeccion;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitudDto evaluar(@Valid @RequestBody SolicitudRequest peticion) {
        return SolicitudDto.de(evaluarSolicitud.ejecutar(peticion.aDominio(), LocalDate.now()));
    }

    /** Paso de bodega del diagrama de secuencia: recibir, inspeccionar y clasificar. */
    @PostMapping("/{id}/inspeccion")
    public SolicitudDto inspeccionar(@PathVariable String id, @Valid @RequestBody InspeccionRequest peticion) {
        return SolicitudDto.de(registrarInspeccion.ejecutar(id, peticion.aDominio()));
    }
}
