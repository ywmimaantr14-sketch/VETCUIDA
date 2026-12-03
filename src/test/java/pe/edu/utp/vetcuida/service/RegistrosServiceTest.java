package pe.edu.utp.vetcuida.service;

import org.junit.jupiter.api.Test;
import pe.edu.utp.vetcuida.EscenarioDePrueba;
import pe.edu.utp.vetcuida.modelo.Medicamento;
import pe.edu.utp.vetcuida.modelo.Servicio;
import pe.edu.utp.vetcuida.modelo.Veterinario;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pruebas de los registros básicos: propietarios, veterinarios y catálogos.
 */
class RegistrosServiceTest {

    private final EscenarioDePrueba e = new EscenarioDePrueba();

    @Test
    void elDniDelPropietarioTieneOchoDigitosYNoSeRepite() {
        IllegalArgumentException repetido = assertThrows(IllegalArgumentException.class,
                () -> e.propietarios.registrar("Otra", "Persona", "45678912", null, null, null));
        IllegalArgumentException corto = assertThrows(IllegalArgumentException.class,
                () -> e.propietarios.registrar("Otra", "Persona", "1234", null, null, null));

        assertEquals("Ya existe un propietario con el DNI 45678912", repetido.getMessage());
        assertEquals("El DNI debe tener 8 dígitos", corto.getMessage());
        assertEquals(1, e.propietarios.contar());
    }

    @Test
    void elPropietarioExigeNombresYApellidos() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> e.propietarios.registrar(" ", "Torres", "41234567", null, null, null));

        assertEquals("El campo «Nombres» es obligatorio", error.getMessage());
    }

    @Test
    void registraVeterinariosConSuEspecialidadYHorarios() {
        Veterinario rosa = e.veterinarios.registrar("Rosa", "Huamán", "43215678", null, null, "CMVP 34567",
                e.luis.getEspecialidad().getId());
        e.veterinarios.agregarHorario(rosa.getId(), DayOfWeek.SATURDAY, LocalTime.of(8, 0), LocalTime.of(12, 0));

        assertEquals(1, rosa.getHorarios().size());
        assertEquals(2, e.veterinarios.contar());
        assertThrows(IllegalArgumentException.class, () -> e.veterinarios.agregarHorario(rosa.getId(),
                DayOfWeek.SATURDAY, LocalTime.of(11, 0), LocalTime.of(13, 0)));
        assertThrows(RecursoNoEncontradoException.class, () -> e.veterinarios.registrar("Rosa", "Huamán",
                "43215678", null, null, "CMVP 34567", 99L));
    }

    @Test
    void losPreciosSeGuardanConDosDecimales() {
        Servicio servicio = e.catalogos.registrarServicio("Baño", null, new BigDecimal("45.5"));

        assertEquals(new BigDecimal("45.50"), servicio.getPrecio());
        assertThrows(IllegalArgumentException.class,
                () -> e.catalogos.registrarServicio("Gratis", null, BigDecimal.ZERO));
    }

    @Test
    void validaLosDatosDeLosCatalogos() {
        Medicamento sinStock = e.catalogos.registrarMedicamento("Meloxicam", null, 0);

        assertEquals(0, sinStock.getStock());
        assertThrows(IllegalArgumentException.class, () -> e.catalogos.registrarMedicamento("X", null, -1));
        assertThrows(IllegalArgumentException.class, () -> e.catalogos.registrarVacuna("X", null, 0));
        assertThrows(IllegalArgumentException.class, () -> e.catalogos.registrarEspecialidad(null, null));
        assertThrows(IllegalArgumentException.class, () -> e.catalogos.registrarConsultorio("", null));
        assertEquals(3, e.catalogos.listarMedicamentos().size());
        assertEquals(1, e.catalogos.listarConsultorios().size());
        assertEquals(1, e.catalogos.listarEspecialidades().size());
        assertEquals(1, e.catalogos.listarVacunas().size());
        assertEquals(1, e.catalogos.listarServicios().size());
    }
}
