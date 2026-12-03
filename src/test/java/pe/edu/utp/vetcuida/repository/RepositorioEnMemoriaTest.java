package pe.edu.utp.vetcuida.repository;

import org.junit.jupiter.api.Test;
import pe.edu.utp.vetcuida.modelo.Cita;
import pe.edu.utp.vetcuida.modelo.Consultorio;
import pe.edu.utp.vetcuida.modelo.Mascota;
import pe.edu.utp.vetcuida.modelo.Propietario;
import pe.edu.utp.vetcuida.modelo.Veterinario;
import pe.edu.utp.vetcuida.modelo.enums.EstadoCita;
import pe.edu.utp.vetcuida.repository.impl.CitaRepositoryEnMemoria;
import pe.edu.utp.vetcuida.repository.impl.PropietarioRepositoryEnMemoria;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de los repositorios en memoria.
 */
class RepositorioEnMemoriaTest {

    private static final LocalDateTime LUNES_10AM = LocalDateTime.of(2026, 11, 2, 10, 0);

    private final PropietarioRepository propietarios = new PropietarioRepositoryEnMemoria();

    private final CitaRepository citas = new CitaRepositoryEnMemoria();

    private Propietario propietario(String dni) {
        return new Propietario(null, "Ana", "Torres", dni, "987654321", "ana@correo.com", "Lince");
    }

    private Cita cita(Long veterinarioId, Long consultorioId) {
        Veterinario veterinario = new Veterinario();
        veterinario.setId(veterinarioId);
        Consultorio consultorio = new Consultorio(consultorioId, "Consultorio " + consultorioId, "Primer piso");
        return Cita.builder().mascota(new Mascota()).veterinario(veterinario).consultorio(consultorio)
                .fechaHora(LUNES_10AM).build();
    }

    @Test
    void asignaCodigosCorrelativosAlGuardar() {
        Propietario primero = propietarios.guardar(propietario("45678912"));
        Propietario segundo = propietarios.guardar(propietario("41234567"));

        assertEquals(Long.valueOf(1), primero.getId());
        assertEquals(Long.valueOf(2), segundo.getId());
        assertEquals(2, propietarios.contar());
    }

    @Test
    void guardarUnObjetoConCodigoLoReemplaza() {
        Propietario ana = propietarios.guardar(propietario("45678912"));
        ana.setTelefono("900000000");

        propietarios.guardar(ana);

        assertEquals(1, propietarios.contar());
        assertEquals("900000000", propietarios.buscarPorId(ana.getId()).orElseThrow().getTelefono());
    }

    @Test
    void respetaLosCodigosAsignadosAMano() {
        Propietario conCodigo = propietario("45678912");
        conCodigo.setId(10L);
        propietarios.guardar(conCodigo);

        Propietario nuevo = propietarios.guardar(propietario("41234567"));

        assertEquals(Long.valueOf(11), nuevo.getId());
    }

    @Test
    void listaEnOrdenDeCodigoYBuscaPorDni() {
        propietarios.guardar(propietario("45678912"));
        Propietario carlos = propietarios.guardar(propietario("41234567"));

        List<Propietario> todos = propietarios.listarTodos();

        assertEquals(Long.valueOf(1), todos.get(0).getId());
        assertEquals(Long.valueOf(2), todos.get(1).getId());
        assertSame(carlos, propietarios.buscarPorDni("41234567").orElseThrow());
        assertTrue(propietarios.buscarPorDni("00000000").isEmpty());
        assertTrue(propietarios.buscarPorId(99L).isEmpty());
    }

    @Test
    void detectaCrucesSoloConCitasActivas() {
        Cita activa = citas.guardar(cita(1L, 1L));

        assertTrue(citas.existeCitaActivaDelVeterinario(1L, LUNES_10AM));
        assertTrue(citas.existeCitaActivaEnConsultorio(1L, LUNES_10AM));
        assertFalse(citas.existeCitaActivaDelVeterinario(2L, LUNES_10AM));
        assertFalse(citas.existeCitaActivaDelVeterinario(1L, LUNES_10AM.plusMinutes(30)));

        activa.cancelar();

        assertFalse(citas.existeCitaActivaDelVeterinario(1L, LUNES_10AM));
        assertFalse(citas.existeCitaActivaEnConsultorio(1L, LUNES_10AM));
        assertEquals(1, citas.listarPorEstado(EstadoCita.CANCELADA).size());
    }
}
