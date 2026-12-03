package pe.edu.utp.vetcuida.facade;

import org.junit.jupiter.api.Test;
import pe.edu.utp.vetcuida.EscenarioDePrueba;
import pe.edu.utp.vetcuida.modelo.Cita;
import pe.edu.utp.vetcuida.modelo.Comprobante;
import pe.edu.utp.vetcuida.modelo.Diagnostico;
import pe.edu.utp.vetcuida.modelo.enums.EstadoCita;
import pe.edu.utp.vetcuida.modelo.enums.TipoComprobante;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas del patrón Facade: una sola llamada coordina ficha médica, agenda y facturación.
 */
class ClinicaFacadeTest {

    private final EscenarioDePrueba e = new EscenarioDePrueba();

    @Test
    void atenderUnaCitaRegistraDiagnosticoTratamientoYComprobante() {
        Cita cita = e.confirmada(e.lunes10);

        Comprobante comprobante = e.fachada.atenderCita(cita.getId(), "Otitis externa", "Limpieza ótica",
                "Cada 12 horas", 7, List.of(e.gotas.getId()), TipoComprobante.FACTURA);

        Diagnostico diagnostico = e.firulais.getFichaMedica().getDiagnosticos().get(0);
        assertEquals("Otitis externa", diagnostico.getDescripcion());
        assertEquals(LocalDate.now(), diagnostico.getFecha());
        assertEquals("Limpieza ótica", diagnostico.getTratamientos().get(0).getDescripcion());
        assertEquals(EstadoCita.ATENDIDA, e.citas.buscar(cita.getId()).getEstado());
        assertEquals("F001-00000001", comprobante.getNumeroCompleto());
        assertEquals(4, e.gotas.getStock());
    }

    @Test
    void elTratamientoEsOpcional() {
        Cita cita = e.confirmada(e.lunes10);

        e.fachada.atenderCita(cita.getId(), "Control sano", " ", null, 0, null, TipoComprobante.BOLETA);

        assertTrue(e.firulais.getFichaMedica().getDiagnosticos().get(0).getTratamientos().isEmpty());
    }

    @Test
    void validaTodoAntesDeCambiarNada() {
        Cita programada = e.programar(e.lunes10);
        assertThrows(IllegalStateException.class, () -> e.fachada.atenderCita(programada.getId(), "Otitis",
                null, null, 0, null, TipoComprobante.BOLETA));

        Cita cita = e.citas.confirmar(programada.getId());
        assertThrows(IllegalArgumentException.class, () -> e.fachada.atenderCita(cita.getId(), "Otitis",
                "Antibiótico", null, 5, List.of(e.agotado.getId()), TipoComprobante.BOLETA));
        assertThrows(IllegalArgumentException.class, () -> e.fachada.atenderCita(cita.getId(), "Otitis",
                "Antibiótico", null, 0, null, TipoComprobante.BOLETA));
        assertThrows(IllegalArgumentException.class, () -> e.fachada.atenderCita(cita.getId(), "Otitis",
                null, null, 0, null, null));

        assertTrue(e.firulais.getFichaMedica().getDiagnosticos().isEmpty());
        assertEquals(EstadoCita.CONFIRMADA, e.citas.buscar(cita.getId()).getEstado());
        assertTrue(e.facturacion.listarComprobantes().isEmpty());
    }

    @Test
    void elResumenReuneLosIndicadoresDelPanel() {
        Cita atendida = e.confirmada(e.lunes10);
        e.fachada.atenderCita(atendida.getId(), "Control", null, null, 0, null, TipoComprobante.BOLETA);
        Cita proxima = e.programar(e.lunes10.plusHours(1));
        e.prevencion.registrarDesparasitacion(e.firulais.getId(), "Pipeta", LocalDate.now(), 30);

        ResumenClinica resumen = e.fachada.obtenerResumen(LocalDateTime.now());

        assertEquals(1, resumen.propietarios());
        assertEquals(1, resumen.mascotas());
        assertEquals(1, resumen.veterinarios());
        assertEquals(List.of(proxima), resumen.proximasCitas());
        assertEquals(1, resumen.recordatoriosPendientes().size());
        assertEquals(1, resumen.porCobrar().size());
        assertEquals(new BigDecimal("59.00"), resumen.totalPorCobrar());
    }
}
