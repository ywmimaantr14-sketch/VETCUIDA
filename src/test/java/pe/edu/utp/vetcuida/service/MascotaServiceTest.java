package pe.edu.utp.vetcuida.service;

import org.junit.jupiter.api.Test;
import pe.edu.utp.vetcuida.EscenarioDePrueba;
import pe.edu.utp.vetcuida.modelo.Diagnostico;
import pe.edu.utp.vetcuida.modelo.Mascota;
import pe.edu.utp.vetcuida.modelo.Tratamiento;
import pe.edu.utp.vetcuida.modelo.enums.Sexo;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pruebas del registro de mascotas y de su ficha médica.
 */
class MascotaServiceTest {

    private final EscenarioDePrueba e = new EscenarioDePrueba();

    @Test
    void registraLaMascotaYLaVinculaConSuPropietario() {
        Mascota luna = e.mascotas.registrar(e.ana.getId(), " Luna ", "Gato", "", Sexo.HEMBRA, null, 4.2);

        assertEquals("Luna", luna.getNombre());
        assertNull(luna.getRaza());
        assertSame(e.ana, luna.getPropietario());
        assertEquals(List.of(e.firulais, luna), e.mascotas.listarPorPropietario(e.ana.getId()));
        assertEquals(2, e.mascotas.contar());
    }

    @Test
    void validaLosDatosDeLaMascota() {
        assertThrows(IllegalArgumentException.class,
                () -> e.mascotas.registrar(e.ana.getId(), "", "Gato", null, Sexo.HEMBRA, null, 1));
        assertThrows(IllegalArgumentException.class,
                () -> e.mascotas.registrar(e.ana.getId(), "Luna", "Gato", null, null, null, 1));
        assertThrows(RecursoNoEncontradoException.class,
                () -> e.mascotas.registrar(99L, "Luna", "Gato", null, Sexo.HEMBRA, null, 1));
    }

    @Test
    void registraDiagnosticosConFechaPasadaOActual() {
        Diagnostico diagnostico = e.mascotas.registrarDiagnostico(e.firulais.getId(), "Otitis", LocalDate.now(),
                e.luis.getId());

        assertSame(e.luis, diagnostico.getVeterinario());
        assertEquals(1, e.firulais.getFichaMedica().getDiagnosticos().size());
        assertThrows(IllegalArgumentException.class, () -> e.mascotas.registrarDiagnostico(e.firulais.getId(),
                "Otitis", LocalDate.now().plusDays(1), e.luis.getId()));
    }

    @Test
    void elTratamientoDescuentaUnaUnidadDeCadaMedicamento() {
        e.mascotas.registrarDiagnostico(e.firulais.getId(), "Otitis", LocalDate.now(), e.luis.getId());

        Tratamiento tratamiento = e.mascotas.agregarTratamiento(e.firulais.getId(), 0, "Limpieza ótica",
                "Cada 12 horas", 7, List.of(e.gotas.getId()));

        assertEquals(List.of(e.gotas), tratamiento.getMedicamentos());
        assertEquals(4, e.gotas.getStock());
    }

    @Test
    void noIndicaMedicamentosSinStock() {
        e.mascotas.registrarDiagnostico(e.firulais.getId(), "Otitis", LocalDate.now(), e.luis.getId());

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> e.mascotas.agregarTratamiento(e.firulais.getId(), 0, "Antibiótico", null, 5,
                        List.of(e.gotas.getId(), e.agotado.getId())));

        assertEquals("No hay stock de Amoxicilina", error.getMessage());
        assertEquals(5, e.gotas.getStock());
        assertEquals(0, e.firulais.getFichaMedica().getDiagnosticos().get(0).getTratamientos().size());
    }

    @Test
    void elTratamientoNecesitaUnDiagnosticoExistenteYDuracionPositiva() {
        assertThrows(RecursoNoEncontradoException.class,
                () -> e.mascotas.agregarTratamiento(e.firulais.getId(), 0, "Baño", null, 3, null));

        e.mascotas.registrarDiagnostico(e.firulais.getId(), "Dermatitis", LocalDate.now(), e.luis.getId());

        assertThrows(IllegalArgumentException.class,
                () -> e.mascotas.agregarTratamiento(e.firulais.getId(), 0, "Baño", null, 0, null));
    }
}
