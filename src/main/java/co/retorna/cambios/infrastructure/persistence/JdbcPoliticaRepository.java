package co.retorna.cambios.infrastructure.persistence;

import co.retorna.cambios.domain.port.PoliticaRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcPoliticaRepository implements PoliticaRepository {

    private final JdbcClient jdbc;

    public JdbcPoliticaRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<String> vigente(String tipo, LocalDate fecha) {
        return jdbc.sql("""
                        SELECT id FROM politica_vigente
                         WHERE tipo = ? AND ? BETWEEN fecha_inicio AND fecha_fin
                         ORDER BY fecha_inicio DESC
                         LIMIT 1""")
                .params(tipo, fecha)
                .query(String.class)
                .optional();
    }
}
