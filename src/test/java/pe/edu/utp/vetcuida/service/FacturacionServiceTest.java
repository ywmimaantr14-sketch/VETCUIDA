package pe.edu.utp.vetcuida.service;

import org.junit.jupiter.api.Test;
import pe.edu.utp.vetcuida.EscenarioDePrueba;
import pe.edu.utp.vetcuida.modelo.Cita;
import pe.edu.utp.vetcuida.modelo.Comprobante;
import pe.edu.utp.vetcuida.modelo.Pago;
import pe.edu.utp.vetcuida.modelo.enums.MetodoPago;
import pe.edu.utp.vetcuida.modelo.enums.TipoComprobante;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de la emisión de comprobantes y del registro de pagos.
 */
class FacturacionServiceTest {

    private final EscenarioDePrueba e = new EscenarioDePrueba();

    private Cita atendida(int horasDespues) {
        Cita cita = e.confirmada(e.lunes10.plusHours(horasDespues));
        return e.citas.marcarAtendida(cita.getId());
    }

    @Test
    void emiteUnaBoletaConElServicioDeLaCitaYCalculaElIgv() {
        Cita cita = atendida(0);

        Comprobante boleta = e.facturacion.emitirComprobante(cita.getId(), TipoComprobante.BOLETA);

        assertEquals("B001-00000001", boleta.getNumeroCompleto());
        assertEquals(1, boleta.getDetalles().size());
        assertEquals(new BigDecimal("50.00"), boleta.calcularSubtotal());
        assertEquals(new BigDecimal("59.00"), e.facturacion.calcularTotal(boleta));
        assertSame(boleta, e.facturacion.buscarPorCita(cita.getId()).orElseThrow());
    }

    @Test
    void numeraCadaSerieDeFormaIndependiente() {
        Comprobante boleta1 = e.facturacion.emitirComprobante(atendida(0).getId(), TipoComprobante.BOLETA);
        Comprobante factura1 = e.facturacion.emitirComprobante(atendida(1).getId(), TipoComprobante.FACTURA);
        Comprobante boleta2 = e.facturacion.emitirComprobante(atendida(2).getId(), TipoComprobante.BOLETA);

        assertEquals("B001-00000001", boleta1.getNumeroCompleto());
        assertEquals("F001-00000001", factura1.getNumeroCompleto());
        assertEquals("B001-00000002", boleta2.getNumeroCompleto());
        assertEquals(boleta2, e.facturacion.listarComprobantes().get(0));
    }

    @Test
    void soloSeFacturaUnaVezUnaCitaAtendida() {
        Cita confirmada = e.confirmada(e.lunes10);
        assertThrows(IllegalStateException.class,
                () -> e.facturacion.emitirComprobante(confirmada.getId(), TipoComprobante.BOLETA));

        e.citas.marcarAtendida(confirmada.getId());
        e.facturacion.emitirComprobante(confirmada.getId(), TipoComprobante.BOLETA);

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> e.facturacion.emitirComprobante(confirmada.getId(), TipoComprobante.FACTURA));
        assertEquals("La cita ya tiene un comprobante", error.getMessage());
    }

    @Test
    void agregaLineasMientrasNoEstePagado() {
        Comprobante boleta = e.facturacion.emitirComprobante(atendida(0).getId(), TipoComprobante.BOLETA);

        e.facturacion.agregarDetalle(boleta.getId(), e.consulta.getId(), 2);

        assertEquals(new BigDecimal("177.00"), e.facturacion.calcularTotal(boleta));
        e.facturacion.registrarPago(boleta.getId(), new BigDecimal("177.00"), MetodoPago.EFECTIVO, null);
        assertThrows(IllegalStateException.class,
                () -> e.facturacion.agregarDetalle(boleta.getId(), e.consulta.getId(), 1));
    }

    @Test
    void elPagoDebeCubrirElTotalConIgv() {
        Comprobante boleta = e.facturacion.emitirComprobante(atendida(0).getId(), TipoComprobante.BOLETA);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> e.facturacion.registrarPago(boleta.getId(), new BigDecimal("50.00"), MetodoPago.EFECTIVO,
                        null));

        assertEquals("El monto no cubre el total de PEN 59.00", error.getMessage());
        assertFalse(e.facturacion.estaPagado(boleta.getId()));
        assertTrue(e.facturacion.listarPagos(boleta.getId()).isEmpty());
    }

    @Test
    void losPagosDigitalesNecesitanNumeroDeOperacion() {
        Comprobante boleta = e.facturacion.emitirComprobante(atendida(0).getId(), TipoComprobante.BOLETA);
        BigDecimal total = e.facturacion.calcularTotal(boleta);

        assertThrows(IllegalArgumentException.class,
                () -> e.facturacion.registrarPago(boleta.getId(), total, MetodoPago.YAPE, " "));
        Pago pago = e.facturacion.registrarPago(boleta.getId(), total, MetodoPago.YAPE, "OP-123");

        assertEquals("OP-123", pago.getNumeroOperacion());
        assertSame(boleta, pago.getComprobante());
        assertTrue(e.facturacion.estaPagado(boleta.getId()));
    }

    @Test
    void enEfectivoNoSeGuardaNumeroDeOperacionVacio() {
        Comprobante boleta = e.facturacion.emitirComprobante(atendida(0).getId(), TipoComprobante.BOLETA);

        Pago pago = e.facturacion.registrarPago(boleta.getId(), new BigDecimal("100"), MetodoPago.EFECTIVO, "  ");

        assertNull(pago.getNumeroOperacion());
    }

    @Test
    void noAceptaUnSegundoPago() {
        Comprobante boleta = e.facturacion.emitirComprobante(atendida(0).getId(), TipoComprobante.BOLETA);
        e.facturacion.registrarPago(boleta.getId(), new BigDecimal("59.00"), MetodoPago.EFECTIVO, null);

        assertThrows(IllegalStateException.class,
                () -> e.facturacion.registrarPago(boleta.getId(), new BigDecimal("59.00"), MetodoPago.EFECTIVO,
                        null));
    }

    @Test
    void sumaLoQueFaltaCobrar() {
        Comprobante pagada = e.facturacion.emitirComprobante(atendida(0).getId(), TipoComprobante.BOLETA);
        Comprobante pendiente = e.facturacion.emitirComprobante(atendida(1).getId(), TipoComprobante.FACTURA);
        e.facturacion.registrarPago(pagada.getId(), new BigDecimal("59.00"), MetodoPago.TARJETA, "VISA-1");

        assertEquals(1, e.facturacion.listarPorCobrar().size());
        assertSame(pendiente, e.facturacion.listarPorCobrar().get(0));
        assertEquals(new BigDecimal("59.00"), e.facturacion.totalPorCobrar());
    }
}
