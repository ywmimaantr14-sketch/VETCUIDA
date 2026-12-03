package pe.edu.utp.vetcuida.vista.pantallas;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de la pantalla de recordatorios.
 */
class PanelRecordatoriosTest {

    private final PantallaDePrueba p = new PantallaDePrueba();
    private final PanelRecordatorios panel = new PanelRecordatorios(p.contexto);

    @Test
    void marcaUnRecordatorioComoEnviado() {
        p.e.prevencion.registrarVacuna(p.e.firulais.getId(), p.e.antirrabica.getId(), LocalDate.now(), "1 ml");
        panel.refrescar();
        assertFalse(panel.getMarcarEnviado().isEnabled());
        panel.getTabla().setRowSelectionInterval(0, 0);
        assertTrue(panel.getMarcarEnviado().isEnabled());

        panel.getMarcarEnviado().doClick();

        assertEquals(0, panel.getTabla().getRowCount());
        assertTrue(p.ultimoExito().contains("Firulais"), p.ultimoExito());
        panel.getTodos().doClick();
        assertEquals(1, panel.getTabla().getRowCount());
    }
}
