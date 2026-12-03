package pe.edu.utp.vetcuida.vista.pantallas;

import org.junit.jupiter.api.Test;
import pe.edu.utp.vetcuida.modelo.Diagnostico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de la ficha médica: diagnósticos, tratamientos, vacunas y
 * desparasitaciones.
 */
class PanelFichaMedicaTest {

    private final PantallaDePrueba p = new PantallaDePrueba();
    private final PanelFichaMedica panel = new PanelFichaMedica(p.contexto);

    @Test
    void registraUnDiagnosticoYLeAgregaUnTratamiento() {
        panel.mostrar(p.e.firulais.getId());
        assertFalse(panel.getAgregarTratamiento().isEnabled());
        panel.getDescripcion().setText("Otitis externa");

        panel.getRegistrarDiagnostico().doClick();

        assertEquals(1, panel.getDiagnosticos().getRowCount());
        assertTrue(panel.getAgregarTratamiento().isEnabled());
        panel.getDescripcionTratamiento().setText("Limpieza ótica");
        panel.getAgregarTratamiento().doClick();
        Diagnostico diagnostico = p.e.firulais.getFichaMedica().getDiagnosticos().get(0);
        assertEquals("Limpieza ótica", diagnostico.getTratamientos().get(0).getDescripcion());
    }

    @Test
    void registraUnaVacunaYProgramaSuRecordatorio() {
        panel.mostrar(p.e.firulais.getId());

        panel.getRegistrarVacuna().doClick();

        assertEquals(1, panel.getVacunas().getRowCount());
        assertTrue(p.ultimoExito().startsWith("Vacuna registrada; recordatorio del refuerzo"), p.ultimoExito());
        assertEquals(1, p.e.prevencion.listarPendientes().size());
    }

    @Test
    void registraUnaDesparasitacion() {
        panel.mostrar(p.e.firulais.getId());
        panel.getProducto().setText("Pipeta antipulgas");

        panel.getRegistrarDesparasitacion().doClick();

        assertEquals(1, p.e.firulais.getFichaMedica().getDesparasitaciones().size());
        assertEquals("", panel.getProducto().getText());
    }

    @Test
    void unDiagnosticoVacioMuestraUnError() {
        panel.mostrar(p.e.firulais.getId());

        panel.getRegistrarDiagnostico().doClick();

        assertFalse(p.ultimoError().isEmpty());
        assertEquals(0, panel.getDiagnosticos().getRowCount());
    }
}
