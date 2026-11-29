package co.retorna.cambios.web;

import co.retorna.cambios.application.ConsultarCatalogo;
import co.retorna.cambios.web.dto.ProductoDto;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalogo")
public class CatalogoController {

    private final ConsultarCatalogo consultarCatalogo;

    public CatalogoController(ConsultarCatalogo consultarCatalogo) {
        this.consultarCatalogo = consultarCatalogo;
    }

    @GetMapping
    public List<ProductoDto> listar() {
        return consultarCatalogo.ejecutar().stream().map(ProductoDto::de).toList();
    }
}
