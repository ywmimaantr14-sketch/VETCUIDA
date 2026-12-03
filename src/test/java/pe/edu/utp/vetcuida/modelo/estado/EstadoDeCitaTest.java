package pe.edu.utp.vetcuida.modelo.estado;

import org.junit.jupiter.api.Test;
import pe.edu.utp.vetcuida.modelo.enums.EstadoCita;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas del patrón State: cada estado decide qué transiciones permite.
 */
class EstadoDeCitaTest {

    @Test
    void programadaPuedeConfirmarseOCancelarsePeroNoAtenderse() {
        EstadoDeCita estado = new CitaProgramada();

        assertEquals(EstadoCita.PROGRAMADA, estado.getTipo());
        assertTrue(estado.puedeConfirmar());
        assertTrue(estado.puedeCancelar());
        assertFalse(estado.puedeAtender());
        assertInstanceOf(CitaConfirmada.class, estado.confirmar());
        assertInstanceOf(CitaCancelada.class, estado.cancelar());
        assertThrows(IllegalStateException.class, estado::marcarAtendida);
    }

    @Test
    void confirmadaPuedeAtenderseOCancelarse() {
        EstadoDeCita estado = new CitaConfirmada();

        assertEquals(EstadoCita.CONFIRMADA, estado.getTipo());
        assertFalse(estado.puedeConfirmar());
        assertTrue(estado.puedeAtender());
        assertTrue(estado.puedeCancelar());
        assertInstanceOf(CitaAtendida.class, estado.marcarAtendida());
        assertInstanceOf(CitaCancelada.class, estado.cancelar());
        assertThrows(IllegalStateException.class, estado::confirmar);
    }

    @Test
    void atendidaYCanceladaSonEstadosFinales() {
        for (EstadoDeCita estado : new EstadoDeCita[] {new CitaAtendida(), new CitaCancelada()}) {
            assertFalse(estado.puedeConfirmar());
            assertFalse(estado.puedeAtender());
            assertFalse(estado.puedeCancelar());
            assertThrows(IllegalStateException.class, estado::confirmar);
            assertThrows(IllegalStateException.class, estado::marcarAtendida);
            assertThrows(IllegalStateException.class, estado::cancelar);
        }
    }

    @Test
    void elMensajeDeErrorNombraElEstadoActual() {
        IllegalStateException error = assertThrows(IllegalStateException.class, new CitaCancelada()::confirmar);

        assertEquals("No se puede confirmar una cita cancelada", error.getMessage());
    }

    @Test
    void creaElEstadoQueCorrespondeACadaValorDelEnum() {
        for (EstadoCita tipo : EstadoCita.values()) {
            assertEquals(tipo, EstadoDeCita.desde(tipo).getTipo());
        }
    }
}
