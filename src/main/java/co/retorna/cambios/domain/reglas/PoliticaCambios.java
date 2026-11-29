package co.retorna.cambios.domain.reglas;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Set;

/**
 * Condiciones publicadas por Lumbre. Son los unicos numeros del modelo que no son
 * supuesto academico, por eso viven aparte de las reglas que los consumen.
 */
public final class PoliticaCambios {

    public static final int VENTANA_GENERAL_DIAS = 30;
    public static final int VENTANA_CAMPANA_PRENDAS_DIAS = 60;
    public static final int VENTANA_CALZADO_DIAS = 30;

    public static final BigDecimal COSTO_RECOGIDA = BigDecimal.valueOf(7_000);
    public static final BigDecimal COSTO_DESPACHO = BigDecimal.valueOf(7_000);
    public static final BigDecimal COSTO_INSPECCION = BigDecimal.valueOf(1_500);
    public static final BigDecimal COSTO_REACONDICIONAMIENTO = BigDecimal.valueOf(1_000);

    /** Costo interno de atender un cambio aprobado (seccion 3.5: C(u)). */
    public static final BigDecimal COSTO_TOTAL_CAMBIO = COSTO_RECOGIDA
            .add(COSTO_DESPACHO).add(COSTO_INSPECCION).add(COSTO_REACONDICIONAMIENTO);

    private static final Set<String> CIUDADES_CON_TIENDA =
            Set.of("bogota", "medellin", "cali", "pasto", "barranquilla");

    private PoliticaCambios() {
    }

    /** R12/R27: solo estas ciudades habilitan la recogida en tienda en 24 h. */
    public static boolean ciudadTieneTienda(String ciudad) {
        return ciudad != null && CIUDADES_CON_TIENDA.contains(sinTildes(ciudad));
    }

    private static String sinTildes(String texto) {
        return Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase();
    }
}
