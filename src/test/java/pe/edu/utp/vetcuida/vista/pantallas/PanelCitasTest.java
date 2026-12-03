package pe.edu.utp.vetcuida.vista.pantallas;

import org.junit.jupiter.api.Test;
import pe.edu.utp.vetcuida.modelo.Cita;
import pe.edu.utp.vetcuida.modelo.enums.EstadoCita;
import pe.edu.utp.vetcuida.vista.componentes.Campos;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de la pantalla de citas: programar y los botones que siguen el
 * patrón State.
 */
class PanelCitasTest {

    private final PantallaDePrueba p = new PantallaDePrueba();
    private final PanelCitas panel = new PanelCitas(p.contexto);

    @Test
    void programaUnaCitaDentroDelHorario() {
        panel.refrescar();
        Campos.ponerFecha(panel.getFecha(), p.e.lunes10.toLocalDate());
        panel.getHora().seleccionar(LocalTime.of(10, 0));

        panel.getProgramar().doClick();

        assertTrue(p.ultimoExito().endsWith("programada para Firulais"), p.ultimoExito());
        assertEquals(1, panel.getTabla().getRowCount());
        assertEquals(EstadoCita.PROGRAMADA, p.e.citas.listar().get(0).getEstado());
    }

    @Test
    void rechazaUnaCitaFueraDelHorario() {
        panel.refrescar();
        Campos.ponerFecha(panel.getFecha(), p.e.lunes10.toLocalDate());
        panel.getHora().seleccionar(LocalTime.of(16, 0));

        panel.getProgramar().doClick();

        assertTrue(p.ultimoError().contains("no atiende"), p.ultimoError());
        assertTrue(p.e.citas.listar().isEmpty());
    }

    @Test
    void losBotonesDependenDelEstadoDeLaCita() {
        Cita cita = p.e.programar(p.e.lunes10);
        panel.refrescar();
        panel.getTabla().seleccionar(cita);
        assertTrue(panel.getConfirmar().isEnabled());
        assertFalse(panel.getAtender().isEnabled());

        panel.getConfirmar().doClick();

        assertEquals(EstadoCita.CONFIRMADA, cita.getEstado());
        assertFalse(panel.getConfirmar().isEnabled());
        assertTrue(panel.getAtender().isEnabled());
        panel.getAtender().doClick();
        assertEquals("atender " + cita.getId(), p.navegacion);
    }

    @Test
    void cancelaSoloSiElUsuarioLoConfirma() {
        Cita cita = p.e.programar(p.e.lunes10);
        panel.refrescar();
        panel.getTabla().seleccionar(cita);

        p.respuesta = false;
        panel.getCancelar().doClick();
        assertEquals(EstadoCita.PROGRAMADA, cita.getEstado());

        p.respuesta = true;
        panel.getCancelar().doClick();
        assertEquals(EstadoCita.CANCELADA, cita.getEstado());
        assertFalse(panel.getCancelar().isEnabled());
    }

    @Test
    void elFiltroMuestraSoloLasCitasDelEstadoElegido() {
        p.e.programar(p.e.lunes10);
        p.e.confirmada(p.e.lunes10.plusHours(1));
        panel.refrescar();
        assertEquals(2, panel.getTabla().getRowCount());

        panel.getFiltro().seleccionar(EstadoCita.CONFIRMADA);

        assertEquals(1, panel.getTabla().getRowCount());
    }
}
