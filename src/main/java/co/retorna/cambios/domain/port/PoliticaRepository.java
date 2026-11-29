package co.retorna.cambios.domain.port;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Campanas y politicas con fecha de inicio y fin. Que haya campana vigente no
 * lo declara el cliente: se consulta aqui.
 */
public interface PoliticaRepository {

    String TIPO_VENTANA_GENERAL = "ventana_general";
    String TIPO_CAMPANA_PRENDAS = "campana_prendas";
    String TIPO_DIA_SIN_IVA = "dia_sin_iva";

    Optional<String> vigente(String tipo, LocalDate fecha);
}
