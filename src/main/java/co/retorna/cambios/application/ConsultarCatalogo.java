package co.retorna.cambios.application;

import co.retorna.cambios.domain.model.Producto;
import co.retorna.cambios.domain.port.CatalogoRepository;
import java.util.List;

public class ConsultarCatalogo {

    private final CatalogoRepository catalogo;

    public ConsultarCatalogo(CatalogoRepository catalogo) {
        this.catalogo = catalogo;
    }

    public List<Producto> ejecutar() {
        return catalogo.listar();
    }
}
