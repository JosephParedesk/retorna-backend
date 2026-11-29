package co.retorna.cambios.infrastructure.persistence;

import co.retorna.cambios.domain.model.Indicadores;
import co.retorna.cambios.domain.port.IndicadoresRepository;
import co.retorna.cambios.domain.reglas.PoliticaCambios;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Tabla 6 del documento. Se calcula sobre lo que realmente ocurrio, no sobre la
 * simulacion: por eso el tablero puede quedar en ceros hasta que existan
 * pedidos y solicitudes.
 */
@Repository
public class JdbcIndicadoresRepository implements IndicadoresRepository {

    private static final String CONTEOS = """
            SELECT
              (SELECT COALESCE(SUM(cantidad), 0) FROM item_pedido)                     AS unidades_vendidas,
              (SELECT COUNT(*) FROM solicitud_cambio)                                  AS solicitudes,
              (SELECT COUNT(*) FROM solicitud_cambio WHERE aprobada)                   AS aprobadas,
              (SELECT COUNT(*) FROM inspeccion)                                        AS recibidas,
              (SELECT COUNT(*) FROM inspeccion WHERE resultado = 'vendible')           AS vendibles,
              (SELECT COUNT(*) FROM inspeccion WHERE resultado = 'merma')              AS merma,
              (SELECT COALESCE(SUM(ip.precio), 0)
                 FROM inspeccion i
                 JOIN solicitud_cambio s ON s.id = i.solicitud_id
                 JOIN item_pedido ip     ON ip.id = s.item_pedido_id
                WHERE i.resultado = 'merma')                                           AS valor_merma,
              (SELECT AVG(DATEDIFF(i.fecha, s.fecha_solicitud))
                 FROM inspeccion i
                 JOIN solicitud_cambio s ON s.id = i.solicitud_id)                     AS duracion_ciclo
            """;

    private final JdbcClient jdbc;

    public JdbcIndicadoresRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Indicadores calcular() {
        return jdbc.sql(CONTEOS).query((fila, numero) -> {
            long vendidas = fila.getLong("unidades_vendidas");
            long solicitudes = fila.getLong("solicitudes");
            long aprobadas = fila.getLong("aprobadas");
            long recibidas = fila.getLong("recibidas");
            long vendibles = fila.getLong("vendibles");
            long merma = fila.getLong("merma");
            BigDecimal valorMerma = fila.getBigDecimal("valor_merma");
            BigDecimal duracion = fila.getBigDecimal("duracion_ciclo");
            Double duracionCiclo = duracion == null ? null : duracion.doubleValue();

            // CT = suma A(t) * C(u) + perdida de valor de lo declarado merma (seccion 3.5).
            BigDecimal costoAcumulado = PoliticaCambios.COSTO_TOTAL_CAMBIO
                    .multiply(BigDecimal.valueOf(aprobadas))
                    .add(valorMerma);

            return new Indicadores(vendidas, solicitudes, aprobadas, recibidas, vendibles, merma,
                    porcentaje(solicitudes, vendidas),
                    porcentaje(aprobadas, solicitudes),
                    porcentaje(vendibles, recibidas),
                    porcentaje(merma, recibidas),
                    PoliticaCambios.COSTO_TOTAL_CAMBIO,
                    dividir(costoAcumulado, aprobadas),
                    costoAcumulado,
                    duracionCiclo);
        }).single();
    }

    private static double porcentaje(long parte, long total) {
        return total == 0 ? 0 : (parte * 100.0) / total;
    }

    private static BigDecimal dividir(BigDecimal total, long divisor) {
        return divisor == 0 ? BigDecimal.ZERO
                : total.divide(BigDecimal.valueOf(divisor), 0, RoundingMode.HALF_UP);
    }
}
