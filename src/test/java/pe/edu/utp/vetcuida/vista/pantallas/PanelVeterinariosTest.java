package pe.edu.utp.vetcuida.vista.pantallas;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de la pantalla de veterinarios y sus horarios.
 */
class PanelVeterinariosTest {

    private final PantallaDePrueba p = new PantallaDePrueba();
    private final PanelVeterinarios panel = new PanelVeterinarios(p.contexto);

    @Test
    void agregaUnHorarioAlVeterinarioElegido() {
        panel.refrescar();
        assertFalse(panel.getAgregarHorario().isEnabled());
        panel.getTabla().seleccionar(p.e.luis);
        assertEquals(5, panel.getHorarios().getRowCount());
        panel.getDia().seleccionar(DayOfWeek.SATURDAY);

        panel.getAgregarHorario().doClick();

        assertEquals(6, panel.getHorarios().getRowCount());
        assertEquals(6, p.e.luis.getHorarios().size());
    }

    @Test
    void rechazaUnHorarioQueTerminaAntesDeEmpezar() {
        panel.refrescar();
        panel.getTabla().seleccionar(p.e.luis);
        panel.getDia().seleccionar(DayOfWeek.SATURDAY);
        panel.getInicio().seleccionar(LocalTime.of(13, 0));
        panel.getFin().seleccionar(LocalTime.of(9, 0));

        panel.getAgregarHorario().doClick();

        assertFalse(p.ultimoError().isEmpty());
        assertEquals(5, p.e.luis.getHorarios().size());
        assertTrue(panel.getAgregarHorario().isEnabled());
    }
}
