package pe.edu.utp.vetcuida.modelo;

import org.junit.jupiter.api.Test;
import pe.edu.utp.vetcuida.modelo.enums.MetodoPago;
import pe.edu.utp.vetcuida.modelo.enums.TipoComprobante;
import pe.edu.utp.vetcuida.singleton.ConfiguracionClinica;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas del cálculo de montos de {@link Comprobante} y {@link Pago}.
 */
class ComprobanteTest {

    private final Servicio consulta =
            new Servicio(1L, "Consulta general", "Evaluación clínica", new BigDecimal("50.00"));
    private final Servicio vacunacion =
            new Servicio(2L, "Vacunación", "Aplicación de vacuna", new BigDecimal("40.00"));

    private Comprobante crearBoleta() {
        Comprobante boleta = new Comprobante(1L, TipoComprobante.BOLETA, "B001", 123,
                LocalDate.of(2026, 11, 2), new Cita());
        boleta.agregarDetalle(consulta, 1);
        boleta.agregarDetalle(vacunacion, 2);
        return boleta;
    }

    @Test
    void calculaSubtotalIgvYTotalConLaConfiguracionDeLaClinica() {
        Comprobante boleta = crearBoleta();
        ConfiguracionClinica configuracion = ConfiguracionClinica.getInstancia();

        assertEquals(new BigDecimal("130.00"), boleta.calcularSubtotal());
        assertEquals(new BigDecimal("23.40"), boleta.calcularIgv(configuracion));
        assertEquals(new BigDecimal("153.40"), boleta.calcularTotal(configuracion));
    }

    @Test
    void aceptaCualquierImplementacionDeParametrosTributarios() {
        ParametrosTributarios tasaDePrueba = new ParametrosTributarios() {
            @Override
            public String getMoneda() {
                return "USD";
            }

            @Override
            public BigDecimal getTasaIgv() {
                return new BigDecimal("0.10");
            }
        };

        assertEquals(new BigDecimal("143.00"), crearBoleta().calcularTotal(tasaDePrueba));
    }

    @Test
    void noAceptaCantidadesMenoresOIgualesACero() {
        Comprobante boleta = crearBoleta();

        assertThrows(IllegalArgumentException.class, () -> boleta.agregarDetalle(consulta, 0));
    }

    @Test
    void susDetallesSoloSeModificanDesdeElComprobante() {
        Comprobante boleta = crearBoleta();

        assertEquals(2, boleta.getDetalles().size());
        assertThrows(UnsupportedOperationException.class, () -> boleta.getDetalles().clear());
    }

    @Test
    void muestraSerieYNumeroConFormato() {
        assertEquals("B001-00000123", crearBoleta().getNumeroCompleto());
    }

    @Test
    void indicaSiElPagoCubreElTotal() {
        Comprobante boleta = crearBoleta();
        ConfiguracionClinica configuracion = ConfiguracionClinica.getInstancia();
        Pago completo = new Pago(1L, LocalDate.of(2026, 11, 2), new BigDecimal("153.40"),
                MetodoPago.YAPE, "OP-1", boleta);
        Pago incompleto = new Pago(2L, LocalDate.of(2026, 11, 2), new BigDecimal("100.00"),
                MetodoPago.EFECTIVO, "OP-2", boleta);

        assertTrue(completo.cubreElTotal(configuracion));
        assertFalse(incompleto.cubreElTotal(configuracion));
    }
}
