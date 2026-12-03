package pe.edu.utp.vetcuida.modelo;

import org.junit.jupiter.api.Test;
import pe.edu.utp.vetcuida.modelo.enums.EstadoRecordatorio;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Pruebas de los recordatorios generados a partir de eventos preventivos.
 */
class RecordatorioTest {

    private static final LocalDate HOY = LocalDate.of(2026, 11, 2);

    private Mascota crearMascotaConPropietario(Propietario propietario) {
        Mascota mascota = new Mascota();
        mascota.setNombre("Firulais");
        propietario.agregarMascota(mascota);
        return mascota;
    }

    @Test
    void generaElRecordatorioDelRefuerzoDeUnaVacuna() {
        Propietario propietario = new Propietario();
        Mascota mascota = crearMascotaConPropietario(propietario);
        Vacuna antirrabica = new Vacuna(1L, "Antirrábica", "Prevención de la rabia", 365);
        AplicacionVacuna aplicacion = mascota.getFichaMedica().registrarVacuna(antirrabica, HOY, "1 ml");

        Recordatorio recordatorio = new Recordatorio(mascota, aplicacion);

        assertEquals(LocalDate.of(2027, 11, 2), recordatorio.getFechaProgramada());
        assertEquals("A Firulais le toca el refuerzo de la vacuna Antirrábica el 02/11/2027.",
                recordatorio.getMensaje());
        assertEquals(EstadoRecordatorio.PENDIENTE, recordatorio.getEstado());
        assertSame(propietario, recordatorio.getDestinatario());
    }

    @Test
    void generaElRecordatorioDeLaSiguienteDesparasitacion() {
        Mascota mascota = crearMascotaConPropietario(new Propietario());
        Desparasitacion desparasitacion =
                mascota.getFichaMedica().registrarDesparasitacion("Antiparasitario oral", HOY, 90);

        Recordatorio recordatorio = new Recordatorio(mascota, desparasitacion);

        assertEquals(LocalDate.of(2027, 1, 31), recordatorio.getFechaProgramada());
        assertEquals(1, mascota.getFichaMedica().getDesparasitaciones().size());
    }

    @Test
    void cambiaAEnviadoAlMarcarlo() {
        Recordatorio recordatorio = new Recordatorio();

        recordatorio.marcarEnviado();

        assertEquals(EstadoRecordatorio.ENVIADO, recordatorio.getEstado());
    }
}
