package pe.edu.utp.vetcuida.vista.pantallas;

import org.junit.jupiter.api.Test;
import pe.edu.utp.vetcuida.modelo.Cita;
import pe.edu.utp.vetcuida.modelo.Comprobante;
import pe.edu.utp.vetcuida.modelo.enums.EstadoCita;
import pe.edu.utp.vetcuida.modelo.enums.TipoComprobante;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Pruebas del diálogo de atención, que usa el patrón Facade.
 */
class PanelAtencionTest {

    private final PantallaDePrueba p = new PantallaDePrueba();
    private final AtomicReference<Comprobante> emitido = new AtomicReference<>();

    @Test
    void registraLaAtencionYEmiteElComprobante() {
        Cita cita = p.e.confirmada(p.e.lunes10);
        PanelAtencion panel = new PanelAtencion(p.contexto, cita, emitido::set, () -> { });
        panel.getDiagnostico().setText("Otitis externa");
        panel.getTratamiento().setText("Limpieza ótica");
        panel.getMedicamentos().marcar(p.e.gotas, true);
        panel.getFactura().setSelected(true);

        panel.getRegistrar().doClick();

        assertEquals(TipoComprobante.FACTURA, emitido.get().getTipo());
        assertEquals(EstadoCita.ATENDIDA, cita.getEstado());
        assertEquals(4, p.e.gotas.getStock());
        assertEquals("Cita atendida y comprobante F001-00000001 emitido", p.ultimoExito());
    }

    @Test
    void sinDiagnosticoNoTerminaLaAtencion() {
        Cita cita = p.e.confirmada(p.e.lunes10);
        PanelAtencion panel = new PanelAtencion(p.contexto, cita, emitido::set, () -> { });

        panel.getRegistrar().doClick();

        assertNull(emitido.get());
        assertFalse(p.ultimoError().isEmpty());
        assertEquals(EstadoCita.CONFIRMADA, cita.getEstado());
    }
}
