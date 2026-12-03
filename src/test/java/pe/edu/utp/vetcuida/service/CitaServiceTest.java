package pe.edu.utp.vetcuida.service;

import org.junit.jupiter.api.Test;
import pe.edu.utp.vetcuida.EscenarioDePrueba;
import pe.edu.utp.vetcuida.modelo.Cita;
import pe.edu.utp.vetcuida.modelo.Consultorio;
import pe.edu.utp.vetcuida.modelo.Veterinario;
import pe.edu.utp.vetcuida.modelo.enums.EstadoCita;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de la agenda: reglas para programar y cambios de estado.
 */
class CitaServiceTest {

    private final EscenarioDePrueba e = new EscenarioDePrueba();

    @Test
    void programaUnaCitaDentroDelHorario() {
        Cita cita = e.programar(e.lunes10);

        assertEquals(Long.valueOf(1), cita.getId());
        assertEquals(EstadoCita.PROGRAMADA, cita.getEstado());
        assertEquals("Firulais", cita.getMascota().getNombre());
    }

    @Test
    void soloAceptaBloquesDeMediaHora() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> e.programar(e.lunes10.withMinute(15)));

        assertEquals("Las citas se programan en punto o a la media hora", error.getMessage());
        e.programar(e.lunes10.withMinute(30));
    }

    @Test
    void noProgramaCitasEnElPasado() {
        LocalDateTime ayer = LocalDateTime.now().minusDays(1).with(LocalTime.of(10, 0));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> e.programar(ayer));

        assertEquals("No se puede programar una cita en una fecha u hora pasada", error.getMessage());
    }

    @Test
    void rechazaHorasFueraDelHorarioDelVeterinario() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> e.programar(e.lunes10.withHour(15)));

        assertTrue(error.getMessage().startsWith("Luis Paredes Soto no atiende el lunes"));
        assertThrows(IllegalArgumentException.class, () -> e.programar(e.lunes10.minusDays(1)));
    }

    @Test
    void elVeterinarioNoPuedeTenerDosCitasALaMismaHora() {
        e.programar(e.lunes10);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> e.programar(e.lunes10));

        assertTrue(error.getMessage().contains("ya tiene una cita"));
    }

    @Test
    void elConsultorioNoPuedeUsarseDosVecesALaMismaHora() {
        e.programar(e.lunes10);
        Veterinario otro = e.veterinarios.registrar("Rosa", "Huamán", "43215678", null, null, "CMVP 2",
                e.luis.getEspecialidad().getId());
        e.veterinarios.agregarHorario(otro.getId(), e.lunes10.getDayOfWeek(), LocalTime.of(8, 0),
                LocalTime.of(12, 0));
        Consultorio consultorio = e.consultorio;

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> e.citas.programar(e.firulais.getId(), otro.getId(), consultorio.getId(), e.consulta.getId(),
                        e.lunes10, null));

        assertTrue(error.getMessage().startsWith("Consultorio 1 ya está ocupado el lunes"));
    }

    @Test
    void unaCitaCanceladaLiberaElHorario() {
        Cita cita = e.programar(e.lunes10);
        e.citas.cancelar(cita.getId());

        Cita nueva = e.programar(e.lunes10);

        assertEquals(EstadoCita.PROGRAMADA, nueva.getEstado());
    }

    @Test
    void sigueElCicloDeVidaDeLaCita() {
        Cita cita = e.programar(e.lunes10);

        assertEquals(EstadoCita.CONFIRMADA, e.citas.confirmar(cita.getId()).getEstado());
        assertEquals(EstadoCita.ATENDIDA, e.citas.marcarAtendida(cita.getId()).getEstado());
        assertThrows(IllegalStateException.class, () -> e.citas.cancelar(cita.getId()));
    }

    @Test
    void listaLasProximasEnOrdenYLasDemasDeLaMasRecienteALaMasAntigua() {
        Cita tarde = e.programar(e.lunes10.plusHours(2));
        Cita temprano = e.programar(e.lunes10);
        Cita cancelada = e.programar(e.lunes10.plusHours(1));
        e.citas.cancelar(cancelada.getId());

        List<Cita> proximas = e.citas.listarProximas(LocalDateTime.now());
        List<Cita> todas = e.citas.listar();

        assertEquals(List.of(temprano, tarde), proximas);
        assertEquals(List.of(tarde, cancelada, temprano), todas);
        assertEquals(List.of(cancelada), e.citas.listarPorEstado(EstadoCita.CANCELADA));
        assertEquals(3, e.citas.listarPorMascota(e.firulais.getId()).size());
    }

    @Test
    void avisaCuandoUnCodigoNoExiste() {
        RecursoNoEncontradoException error = assertThrows(RecursoNoEncontradoException.class,
                () -> e.citas.buscar(99L));

        assertEquals("Cita con código 99 no existe", error.getMessage());
    }
}
