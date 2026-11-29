package co.retorna.cambios.domain.port;

import co.retorna.cambios.domain.model.Indicadores;

/** Tabla 6 del documento, calculada sobre las transacciones ya registradas. */
public interface IndicadoresRepository {

    Indicadores calcular();
}
