package pe.edu.utp.vetcuida.vista.pantallas;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Pruebas de la pantalla de mascotas.
 */
class PanelMascotasTest {

    private final PantallaDePrueba p = new PantallaDePrueba();
    private final PanelMascotas panel = new PanelMascotas(p.contexto);

    @Test
    void registraLaMascotaParaElPropietarioElegido() {
        panel.prepararPara(p.e.ana);
        panel.getNombre().setText("Luna");
        panel.getEspecie().setText("Gato");

        panel.getRegistrar().doClick();

        assertEquals("Mascota Luna registrada con su ficha médica", p.ultimoExito());
        assertEquals(2, panel.getTabla().getRowCount());
        assertEquals(2, p.e.ana.getMascotas().size());
        assertEquals("", panel.getNombre().getText());
    }

    @Test
    void sinNombreNoRegistraNada() {
        panel.refrescar();
        panel.getEspecie().setText("Gato");

        panel.getRegistrar().doClick();

        assertFalse(p.ultimoError().isEmpty());
        assertEquals(1, panel.getTabla().getRowCount());
    }
}
