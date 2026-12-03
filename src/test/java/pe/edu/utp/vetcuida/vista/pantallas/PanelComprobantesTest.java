package pe.edu.utp.vetcuida.vista.pantallas;

import org.junit.jupiter.api.Test;
import pe.edu.utp.vetcuida.modelo.Comprobante;
import pe.edu.utp.vetcuida.modelo.enums.TipoComprobante;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de la pantalla de comprobantes: detalle, líneas y pago.
 */
class PanelComprobantesTest {

    private final PantallaDePrueba p = new PantallaDePrueba();
    private final PanelComprobantes panel = new PanelComprobantes(p.contexto);
    private final Comprobante boleta = p.e.fachada.atenderCita(p.e.confirmada(p.e.lunes10).getId(), "Control sano",
            null, null, 0, null, TipoComprobante.BOLETA);

    @Test
    void muestraElTotalConIgvYProponeEseMonto() {
        panel.seleccionar(boleta.getId());

        assertEquals("S/ 59.00", panel.getTotal().getText());
        assertEquals("59.00", panel.getMonto().getText());
    }

    @Test
    void noAceptaUnPagoMenorAlTotal() {
        panel.seleccionar(boleta.getId());
        panel.getMonto().setText("50");

        panel.getPagar().doClick();

        assertFalse(p.ultimoError().isEmpty());
        assertFalse(p.e.facturacion.estaPagado(boleta.getId()));
    }

    @Test
    void registraElPagoYBloqueaElComprobante() {
        panel.seleccionar(boleta.getId());

        panel.getPagar().doClick();

        assertTrue(p.e.facturacion.estaPagado(boleta.getId()));
        assertEquals("Pago de B001-00000001 registrado", p.ultimoExito());
        assertFalse(panel.getPagar().isEnabled());
        assertFalse(panel.getAgregarLinea().isEnabled());
    }

    @Test
    void agregaUnaLineaYRecalculaElTotal() {
        panel.seleccionar(boleta.getId());

        panel.getAgregarLinea().doClick();

        assertEquals(2, boleta.getDetalles().size());
        assertEquals("S/ 118.00", panel.getTotal().getText());
    }

    @Test
    void unMontoQueNoEsNumeroMuestraUnError() {
        panel.seleccionar(boleta.getId());
        panel.getMonto().setText("cincuenta");

        panel.getPagar().doClick();

        assertTrue(p.ultimoError().contains("Monto"), p.ultimoError());
    }
}
