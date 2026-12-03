package pe.edu.utp.vetcuida.vista.pantallas;

import org.junit.jupiter.api.Test;
import pe.edu.utp.vetcuida.modelo.Cita;
import pe.edu.utp.vetcuida.modelo.enums.EstadoCita;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas del panel de inicio, que toma el resumen de la fachada.
 */
class PanelInicioTest {

    private final PantallaDePrueba p = new PantallaDePrueba();
    private final PanelInicio panel = new PanelInicio(p.contexto);

    @Test
    void muestraLasProximasCitasYPermiteConfirmarlas() {
        Cita cita = p.e.programar(p.e.lunes10);
        panel.refrescar();
        assertEquals(1, panel.getCitas().getRowCount());
        assertEquals("S/ 0.00", panel.getPorCobrar().getText());

        panel.getCitas().seleccionar(cita);
        assertTrue(panel.getConfirmar().isEnabled());
        panel.getConfirmar().doClick();

        assertEquals(EstadoCita.CONFIRMADA, cita.getEstado());
        assertEquals("Cita " + cita.getId() + " confirmada", p.ultimoExito());
    }
}
