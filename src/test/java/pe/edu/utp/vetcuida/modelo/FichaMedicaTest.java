package pe.edu.utp.vetcuida.modelo;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de las composiciones y agregaciones del módulo de historia clínica.
 */
class FichaMedicaTest {

    @Test
    void cadaMascotaCreaSuPropiaFichaMedica() {
        Mascota mascota = new Mascota();

        assertNotNull(mascota.getFichaMedica());
        assertEquals(LocalDate.now(), mascota.getFichaMedica().getFechaApertura());
    }

    @Test
    void elPropietarioRegistraSusMascotas() {
        Propietario propietario = new Propietario();
        Mascota mascota = new Mascota();

        propietario.agregarMascota(mascota);
        propietario.agregarMascota(mascota);

        assertEquals(1, propietario.getMascotas().size());
        assertSame(propietario, mascota.getPropietario());
    }

    @Test
    void registraDiagnosticosConTratamientos() {
        FichaMedica ficha = new Mascota().getFichaMedica();

        Diagnostico diagnostico =
                ficha.registrarDiagnostico("Otitis", LocalDate.of(2026, 11, 2), new Veterinario());
        Tratamiento tratamiento = diagnostico.agregarTratamiento("Limpieza ótica", "Cada 12 horas", 7);

        assertEquals(1, ficha.getDiagnosticos().size());
        assertSame(tratamiento, diagnostico.getTratamientos().get(0));
    }

    @Test
    void unMismoMedicamentoSeUsaEnVariosTratamientos() {
        Medicamento gotas = new Medicamento(1L, "Gotas óticas", "Frasco de 15 ml", 20);
        Tratamiento primero = new Tratamiento(1L, "Limpieza", "Cada 12 horas", 7);
        Tratamiento segundo = new Tratamiento(2L, "Control", "Cada 24 horas", 5);

        primero.agregarMedicamento(gotas);
        primero.agregarMedicamento(gotas);
        segundo.agregarMedicamento(gotas);

        assertEquals(1, primero.getMedicamentos().size());
        assertSame(primero.getMedicamentos().get(0), segundo.getMedicamentos().get(0));
        assertTrue(gotas.hayStock(20));
        assertFalse(gotas.hayStock(21));
    }

    @Test
    void calculaLaEdadDeLaMascota() {
        Mascota mascota = new Mascota();
        assertEquals(0, mascota.calcularEdadEnAnios());

        mascota.setFechaNacimiento(LocalDate.now().minusYears(3));
        assertEquals(3, mascota.calcularEdadEnAnios());
    }
}
