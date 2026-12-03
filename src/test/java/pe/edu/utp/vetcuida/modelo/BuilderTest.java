package pe.edu.utp.vetcuida.modelo;

import org.junit.jupiter.api.Test;
import pe.edu.utp.vetcuida.modelo.enums.EstadoCita;
import pe.edu.utp.vetcuida.modelo.enums.Sexo;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas del patrón Builder en {@link Cita}, {@link Mascota} y {@link Veterinario}.
 */
class BuilderTest {

    @Test
    void construyeUnaCitaProgramadaConTodosSusDatos() {
        Mascota mascota = new Mascota();
        Veterinario veterinario = new Veterinario();
        Consultorio consultorio = new Consultorio();
        Servicio servicio = new Servicio();
        LocalDateTime fechaHora = LocalDateTime.of(2026, 11, 2, 10, 0);

        Cita cita = Cita.builder()
                .mascota(mascota)
                .veterinario(veterinario)
                .consultorio(consultorio)
                .servicio(servicio)
                .fechaHora(fechaHora)
                .motivo("Vacuna")
                .build();

        assertNull(cita.getId());
        assertSame(mascota, cita.getMascota());
        assertSame(veterinario, cita.getVeterinario());
        assertSame(consultorio, cita.getConsultorio());
        assertSame(servicio, cita.getServicio());
        assertEquals(fechaHora, cita.getFechaHora());
        assertEquals("Vacuna", cita.getMotivo());
        assertEquals(EstadoCita.PROGRAMADA, cita.getEstado());
    }

    @Test
    void laCitaExigeMascotaVeterinarioYFecha() {
        assertThrows(IllegalArgumentException.class, () -> Cita.builder()
                .veterinario(new Veterinario()).fechaHora(LocalDateTime.now()).build());
        assertThrows(IllegalArgumentException.class, () -> Cita.builder()
                .mascota(new Mascota()).fechaHora(LocalDateTime.now()).build());
        assertThrows(IllegalArgumentException.class, () -> Cita.builder()
                .mascota(new Mascota()).veterinario(new Veterinario()).build());
    }

    @Test
    void construyeUnaMascotaConSuFichaMedica() {
        Mascota mascota = Mascota.builder()
                .nombre("Firulais")
                .especie("Perro")
                .raza("Mestizo")
                .sexo(Sexo.MACHO)
                .fechaNacimiento(LocalDate.now().minusYears(4))
                .peso(12.5)
                .build();

        assertEquals("Firulais", mascota.getNombre());
        assertEquals("Perro", mascota.getEspecie());
        assertEquals(Sexo.MACHO, mascota.getSexo());
        assertEquals(4, mascota.calcularEdadEnAnios());
        assertNotNull(mascota.getFichaMedica());
        assertTrue(mascota.getFichaMedica().getDiagnosticos().isEmpty());
    }

    @Test
    void laMascotaValidaNombrePesoYFechaDeNacimiento() {
        assertThrows(IllegalArgumentException.class, () -> Mascota.builder().especie("Perro").build());
        assertThrows(IllegalArgumentException.class, () -> Mascota.builder().nombre("Toby").build());
        assertThrows(IllegalArgumentException.class,
                () -> Mascota.builder().nombre("Toby").especie("Perro").peso(-1).build());
        assertThrows(IllegalArgumentException.class, () -> Mascota.builder().nombre("Toby").especie("Perro")
                .fechaNacimiento(LocalDate.now().plusDays(1)).build());
    }

    @Test
    void construyeUnVeterinarioQueEsUnaPersona() {
        Especialidad cirugia = new Especialidad(1L, "Cirugía", "Cirugía general");

        Veterinario veterinario = Veterinario.builder()
                .nombres("Rosa")
                .apellidos("Huamán")
                .dni("43215678")
                .telefono("999888777")
                .correo("rosa@vetcuida.pe")
                .colegiatura("CMVP 34567")
                .especialidad(cirugia)
                .build();

        assertEquals("Rosa Huamán", veterinario.getNombreCompleto());
        assertEquals("CMVP 34567", veterinario.getColegiatura());
        assertSame(cirugia, veterinario.getEspecialidad());
        assertTrue(veterinario.getHorarios().isEmpty());
    }

    @Test
    void elVeterinarioExigeNombresApellidosYColegiatura() {
        assertThrows(IllegalArgumentException.class,
                () -> Veterinario.builder().apellidos("Huamán").colegiatura("CMVP 1").build());
        assertThrows(IllegalArgumentException.class,
                () -> Veterinario.builder().nombres("Rosa").colegiatura("CMVP 1").build());
        assertThrows(IllegalArgumentException.class,
                () -> Veterinario.builder().nombres("Rosa").apellidos("Huamán").build());
    }
}
