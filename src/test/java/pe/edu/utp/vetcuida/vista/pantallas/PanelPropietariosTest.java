package pe.edu.utp.vetcuida.vista.pantallas;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de la pantalla de propietarios.
 */
class PanelPropietariosTest {

    private final PantallaDePrueba p = new PantallaDePrueba();
    private final PanelPropietarios panel = new PanelPropietarios(p.contexto);

    @Test
    void registraUnPropietarioYLoMuestraEnLaTabla() {
        panel.refrescar();
        panel.llenar("Carlos", "Mendoza Vega", "41234567");

        panel.getRegistrar().doClick();

        assertEquals("Propietario Carlos Mendoza Vega registrado", p.ultimoExito());
        assertEquals(2, panel.getTabla().getRowCount());
    }

    @Test
    void muestraElErrorSiElDniYaExiste() {
        panel.refrescar();
        panel.llenar("Otra", "Persona", "45678912");

        panel.getRegistrar().doClick();

        assertTrue(p.ultimoError().contains("45678912"), p.ultimoError());
        assertEquals(1, panel.getTabla().getRowCount());
    }

    @Test
    void alElegirUnPropietarioMuestraSusMascotas() {
        panel.refrescar();
        assertEquals(0, panel.getMascotas().getRowCount());

        panel.getTabla().seleccionar(p.e.ana);

        assertEquals(1, panel.getMascotas().getRowCount());
        assertEquals("Firulais", panel.getMascotas().getValueAt(0, 0));
    }
}
