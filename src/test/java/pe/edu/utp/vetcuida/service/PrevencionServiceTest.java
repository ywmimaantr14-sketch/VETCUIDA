package pe.edu.utp.vetcuida.service;

import org.junit.jupiter.api.Test;
import pe.edu.utp.vetcuida.EscenarioDePrueba;
import pe.edu.utp.vetcuida.modelo.Recordatorio;
import pe.edu.utp.vetcuida.modelo.enums.EstadoRecordatorio;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de vacunas, desparasitaciones y sus recordatorios automáticos.
 */
class PrevencionServiceTest {

    private final EscenarioDePrueba e = new EscenarioDePrueba();

    @Test
    void laVacunaGeneraElRecordatorioDelRefuerzo() {
        LocalDate aplicada = LocalDate.now().minusDays(10);

        e.prevencion.registrarVacuna(e.firulais.getId(), e.antirrabica.getId(), aplicada, "1 ml");

        Recordatorio recordatorio = e.prevencion.listarPendientes().get(0);
        assertEquals(aplicada.plusDays(365), recordatorio.getFechaProgramada());
        assertSame(e.ana, recordatorio.getDestinatario());
        assertTrue(recordatorio.getMensaje().startsWith("A Firulais le toca el refuerzo de la vacuna Antirrábica"));
        assertEquals(1, e.firulais.getFichaMedica().getVacunasAplicadas().size());
    }

    @Test
    void laDesparasitacionGeneraSuRecordatorio() {
        LocalDate hoy = LocalDate.now();

        e.prevencion.registrarDesparasitacion(e.firulais.getId(), "Pipeta", hoy, 30);

        assertEquals(hoy.plusDays(30), e.prevencion.listarPendientes().get(0).getFechaProgramada());
        assertEquals(1, e.firulais.getFichaMedica().getDesparasitaciones().size());
    }

    @Test
    void ordenaLosPendientesPorFechaYQuitaLosEnviados() {
        LocalDate hoy = LocalDate.now();
        e.prevencion.registrarVacuna(e.firulais.getId(), e.antirrabica.getId(), hoy, null);
        e.prevencion.registrarDesparasitacion(e.firulais.getId(), "Tableta", hoy, 90);

        List<Recordatorio> pendientes = e.prevencion.listarPendientes();
        assertEquals(hoy.plusDays(90), pendientes.get(0).getFechaProgramada());

        Recordatorio enviado = e.prevencion.marcarEnviado(pendientes.get(0).getId());

        assertEquals(EstadoRecordatorio.ENVIADO, enviado.getEstado());
        assertEquals(1, e.prevencion.listarPendientes().size());
        assertEquals(2, e.prevencion.listarRecordatorios().size());
    }

    @Test
    void noRegistraEventosEnElFuturoNiSinProducto() {
        LocalDate manana = LocalDate.now().plusDays(1);

        assertThrows(IllegalArgumentException.class,
                () -> e.prevencion.registrarVacuna(e.firulais.getId(), e.antirrabica.getId(), manana, null));
        assertThrows(IllegalArgumentException.class,
                () -> e.prevencion.registrarDesparasitacion(e.firulais.getId(), " ", LocalDate.now(), 30));
        assertThrows(IllegalArgumentException.class,
                () -> e.prevencion.registrarDesparasitacion(e.firulais.getId(), "Pipeta", LocalDate.now(), 0));
        assertTrue(e.prevencion.listarRecordatorios().isEmpty());
    }
}
