package pe.edu.utp.vetcuida.vista.pantallas;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de la pantalla de catálogos.
 */
class PanelCatalogosTest {

    private final PantallaDePrueba p = new PantallaDePrueba();
    private final PanelCatalogos panel = new PanelCatalogos(p.contexto);

    @Test
    void agregaUnServicioConSuPrecio() {
        panel.refrescar();
        panel.getNombre(PanelCatalogos.SERVICIOS).setText("Baño y corte");
        panel.getPrecio().setText("35.50");

        panel.getAgregar(PanelCatalogos.SERVICIOS).doClick();

        assertEquals(2, panel.getServicios().getRowCount());
        assertEquals("", panel.getNombre(PanelCatalogos.SERVICIOS).getText());
    }

    @Test
    void unPrecioQueNoEsNumeroMuestraUnError() {
        panel.refrescar();
        panel.getNombre(PanelCatalogos.SERVICIOS).setText("Baño y corte");
        panel.getPrecio().setText("treinta");

        panel.getAgregar(PanelCatalogos.SERVICIOS).doClick();

        assertTrue(p.ultimoError().contains("Precio"), p.ultimoError());
        assertEquals(1, panel.getServicios().getRowCount());
    }

    @Test
    void agregaUnMedicamento() {
        panel.refrescar();
        panel.getNombre(PanelCatalogos.MEDICAMENTOS).setText("Ivermectina");

        panel.getAgregar(PanelCatalogos.MEDICAMENTOS).doClick();

        assertEquals(3, panel.getMedicamentos().getRowCount());
    }
}
