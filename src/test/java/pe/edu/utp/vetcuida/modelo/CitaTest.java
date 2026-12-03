package pe.edu.utp.vetcuida.modelo;

import org.junit.jupiter.api.Test;
import pe.edu.utp.vetcuida.modelo.enums.EstadoCita;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de los cambios de estado de {@link Cita} y de los horarios del veterinario.
 */
class CitaTest {

    /** Lunes 2 de noviembre de 2026 a las 10:00. */
    private static final LocalDateTime LUNES_10AM = LocalDateTime.of(2026, 11, 2, 10, 0);

    private Veterinario crearVeterinarioDeLunes() {
        Veterinario veterinario = new Veterinario();
        veterinario.agregarHorario(DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(13, 0));
        return veterinario;
    }

    private Cita crearCita(LocalDateTime fechaHora) {
        return Cita.builder()
                .fechaHora(fechaHora)
                .motivo("Control")
                .mascota(new Mascota())
                .veterinario(crearVeterinarioDeLunes())
                .consultorio(new Consultorio())
                .servicio(new Servicio())
                .build();
    }

    @Test
    void pasaDeProgramadaAConfirmadaYLuegoAAtendida() {
        Cita cita = crearCita(LUNES_10AM);

        cita.confirmar();
        assertEquals(EstadoCita.CONFIRMADA, cita.getEstado());

        cita.marcarAtendida();
        assertEquals(EstadoCita.ATENDIDA, cita.getEstado());
    }

    @Test
    void noSePuedeAtenderUnaCitaSinConfirmar() {
        Cita cita = crearCita(LUNES_10AM);

        assertThrows(IllegalStateException.class, cita::marcarAtendida);
    }

    @Test
    void noSePuedeCancelarUnaCitaAtendida() {
        Cita cita = crearCita(LUNES_10AM);
        cita.confirmar();
        cita.marcarAtendida();

        assertThrows(IllegalStateException.class, cita::cancelar);
    }

    @Test
    void sePuedeCancelarUnaCitaProgramadaSoloUnaVez() {
        Cita cita = crearCita(LUNES_10AM);

        cita.cancelar();

        assertEquals(EstadoCita.CANCELADA, cita.getEstado());
        assertThrows(IllegalStateException.class, cita::cancelar);
        assertThrows(IllegalStateException.class, cita::confirmar);
    }

    @Test
    void verificaSiLaCitaEstaEnElHorarioDelVeterinario() {
        assertTrue(crearCita(LUNES_10AM).estaEnHorarioDelVeterinario());
        assertTrue(crearCita(LUNES_10AM.withHour(9)).estaEnHorarioDelVeterinario());
        assertFalse(crearCita(LUNES_10AM.withHour(8)).estaEnHorarioDelVeterinario());
        assertFalse(crearCita(LUNES_10AM.withHour(13)).estaEnHorarioDelVeterinario());
        assertFalse(crearCita(LUNES_10AM.plusDays(1)).estaEnHorarioDelVeterinario());
    }

    @Test
    void sinVeterinarioAsignadoNoEstaEnHorario() {
        Cita cita = new Cita();
        cita.setFechaHora(LUNES_10AM);

        assertFalse(cita.estaEnHorarioDelVeterinario());
    }

    @Test
    void noAceptaUnHorarioQueTerminaAntesDeEmpezar() {
        Veterinario veterinario = new Veterinario();

        assertThrows(IllegalArgumentException.class,
                () -> veterinario.agregarHorario(DayOfWeek.MONDAY, LocalTime.of(13, 0), LocalTime.of(9, 0)));
    }
}
