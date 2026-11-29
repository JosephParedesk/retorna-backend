package co.retorna.cambios.web;

import co.retorna.cambios.application.ConsultarPedidos;
import co.retorna.cambios.application.RegistrarPedido;
import co.retorna.cambios.web.dto.PedidoDto;
import co.retorna.cambios.web.dto.PedidoRequest;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    /** El front todavia no autentica; todo lo compra el cliente sembrado en V3. */
    private static final String CLIENTE_DEMO = "demo@lumbre.co";

    private final RegistrarPedido registrarPedido;
    private final ConsultarPedidos consultarPedidos;

    public PedidoController(RegistrarPedido registrarPedido, ConsultarPedidos consultarPedidos) {
        this.registrarPedido = registrarPedido;
        this.consultarPedidos = consultarPedidos;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoDto registrar(@Valid @RequestBody PedidoRequest peticion) {
        return PedidoDto.de(registrarPedido.ejecutar(peticion.aDominio(CLIENTE_DEMO, LocalDate.now())));
    }

    @GetMapping
    public List<PedidoDto> listar(@RequestParam(defaultValue = CLIENTE_DEMO) String cliente) {
        return consultarPedidos.ejecutar(cliente).stream().map(PedidoDto::de).toList();
    }
}
