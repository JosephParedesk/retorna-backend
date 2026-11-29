package co.retorna.cambios.domain.reglas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import co.retorna.cambios.domain.model.ItemPedido;
import co.retorna.cambios.domain.model.Modalidad;
import co.retorna.cambios.domain.model.MotivoCambio;
import co.retorna.cambios.domain.model.Producto;
import co.retorna.cambios.domain.model.SoporteCompra;
import co.retorna.cambios.domain.model.TipoProducto;
import co.retorna.cambios.domain.model.Variante;
import co.retorna.cambios.infrastructure.config.ReglasConfig;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Las reglas de la Tabla 3 sobre las que el resto del sistema decide. */
class MotorDeReglasTest {

    private final MotorDeReglas motor = new ReglasConfig().motorDeReglas();

    @Test
    void aprueba_un_cambio_de_talla_dentro_de_la_ventana() {
        Veredicto veredicto = motor.evaluar(solicitud().dias(10).construir());

        assertTrue(veredicto.aprobada());
        assertEquals(BigDecimal.ZERO, veredicto.costoEnvio(), "R07: el primer cambio no cuesta");
    }

    @Test
    void rechaza_fuera_de_la_ventana_general() {
        Veredicto veredicto = motor.evaluar(solicitud().dias(31).construir());

        assertFalse(veredicto.aprobada());
        assertEquals("R01", veredicto.reglaRechazo());
    }

    @Test
    void la_campana_extiende_a_60_dias_solo_las_prendas() {
        assertTrue(motor.evaluar(solicitud().dias(45).conCampana().construir()).aprobada());

        Veredicto calzado = motor.evaluar(solicitud().dias(45).conCampana().calzado().construir());
        assertFalse(calzado.aprobada(), "R28: el calzado no hereda los 60 dias");
    }

    @Test
    void la_garantia_por_defecto_no_vence() {
        Veredicto veredicto = motor.evaluar(solicitud().dias(200).motivo(MotivoCambio.GARANTIA).construir());

        assertTrue(veredicto.aprobada(), "R22");
    }

    @Test
    void lo_promocional_solo_vuelve_por_garantia() {
        assertFalse(motor.evaluar(solicitud().promocional().construir()).aprobada());
        assertTrue(motor.evaluar(solicitud().promocional().motivo(MotivoCambio.GARANTIA).construir()).aprobada());
    }

    @Test
    void rechaza_prenda_usada_sin_etiqueta_o_sin_soporte() {
        assertEquals("R04", motor.evaluar(solicitud().usada().construir()).reglaRechazo());
        assertEquals("R05", motor.evaluar(solicitud().sinEtiqueta().construir()).reglaRechazo());
        assertEquals("R06", motor.evaluar(solicitud().sinSoporte().construir()).reglaRechazo());
    }

    @Test
    void el_cambio_reincidente_paga_el_envio_de_su_modalidad() {
        Veredicto veredicto = motor.evaluar(solicitud().cambiosPrevios(1)
                .modalidad(Modalidad.RECOGIDA_TIENDA).construir());

        assertTrue(veredicto.aprobada());
        assertEquals(0, BigDecimal.valueOf(5_000).compareTo(veredicto.costoEnvio()), "R21 + R14");
    }

    @Test
    void una_ciudad_sin_tienda_degrada_a_domicilio_y_cobra_esa_tarifa() {
        Veredicto veredicto = motor.evaluar(solicitud().cambiosPrevios(1)
                .modalidad(Modalidad.RECOGIDA_TIENDA).ciudad("Tunja").construir());

        assertEquals(Modalidad.DOMICILIO, veredicto.modalidad(), "R27");
        assertEquals(0, BigDecimal.valueOf(7_000).compareTo(veredicto.costoEnvio()), "R13");
    }

    @Test
    void el_dia_sin_iva_solo_admite_la_misma_referencia_y_valor() {
        Producto otraReferencia = producto("LB-999", false, TipoProducto.PRENDA, 200_000);
        Veredicto veredicto = motor.evaluar(solicitud().diaSinIva().destino(otraReferencia).construir());

        assertFalse(veredicto.aprobada());
        assertEquals("R11", veredicto.reglaRechazo());
    }

    // --- construccion de casos -------------------------------------------

    private static Constructor solicitud() {
        return new Constructor();
    }

    private static Producto producto(String referencia, boolean promocional, TipoProducto tipo, int precio) {
        Variante talla = new Variante("v-" + referencia, "M", "unico", 12);
        return new Producto("p-" + referencia, referencia, "Prenda de prueba", tipo, "camiseta",
                "mujer", BigDecimal.valueOf(precio), BigDecimal.valueOf(precio), null,
                promocional, false, List.of(talla));
    }

    private static final class Constructor {
        private boolean promocional;
        private TipoProducto tipo = TipoProducto.PRENDA;
        private MotivoCambio motivo = MotivoCambio.TALLA;
        private int dias = 5;
        private boolean campana;
        private boolean diaSinIva;
        private boolean sinUso = true;
        private boolean etiqueta = true;
        private SoporteCompra soporte = SoporteCompra.FACTURA;
        private Modalidad modalidad = Modalidad.DOMICILIO;
        private String ciudad = "Bogota";
        private int cambiosPrevios;
        private Producto destino;

        Constructor promocional() {
            this.promocional = true;
            return this;
        }

        Constructor calzado() {
            this.tipo = TipoProducto.CALZADO;
            return this;
        }

        Constructor motivo(MotivoCambio motivo) {
            this.motivo = motivo;
            return this;
        }

        Constructor dias(int dias) {
            this.dias = dias;
            return this;
        }

        Constructor conCampana() {
            this.campana = true;
            return this;
        }

        Constructor diaSinIva() {
            this.diaSinIva = true;
            return this;
        }

        Constructor usada() {
            this.sinUso = false;
            return this;
        }

        Constructor sinEtiqueta() {
            this.etiqueta = false;
            return this;
        }

        Constructor sinSoporte() {
            this.soporte = SoporteCompra.NINGUNO;
            return this;
        }

        Constructor modalidad(Modalidad modalidad) {
            this.modalidad = modalidad;
            return this;
        }

        Constructor ciudad(String ciudad) {
            this.ciudad = ciudad;
            return this;
        }

        Constructor cambiosPrevios(int cambiosPrevios) {
            this.cambiosPrevios = cambiosPrevios;
            return this;
        }

        Constructor destino(Producto destino) {
            this.destino = destino;
            return this;
        }

        ContextoSolicitud construir() {
            Producto origen = producto("LB-001", promocional, tipo, 100_000);
            ItemPedido item = new ItemPedido("i-1", origen, origen.variantes().get(0), 1,
                    origen.precio(), cambiosPrevios);
            Variante varianteDestino = destino == null ? null : destino.variantes().get(0);
            return new ContextoSolicitud(item, destino, varianteDestino, motivo, dias, campana,
                    diaSinIva, sinUso, etiqueta, soporte, modalidad, ciudad, "web");
        }
    }
}
