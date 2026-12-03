package pe.edu.utp.vetcuida.vista;

import org.junit.jupiter.api.Test;
import pe.edu.utp.vetcuida.modelo.enums.EstadoCita;
import pe.edu.utp.vetcuida.modelo.enums.MetodoPago;
import pe.edu.utp.vetcuida.singleton.ConfiguracionClinica;

import java.math.BigDecimal;
import java.time.DayOfWeek;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Pruebas del formato de montos, fechas y etiquetas que usan las vistas.
 */
class FormatoTest {

    private final Formato formato = new Formato(ConfiguracionClinica.getInstancia());

    @Test
    void muestraLosMontosEnSoles() {
        assertEquals("S/ 1,250.50", formato.dinero(new BigDecimal("1250.5")));
        assertEquals("S/ 0.00", formato.dinero(null));
    }

    @Test
    void muestraLaTasaComoPorcentaje() {
        assertEquals("18 %", formato.porcentaje(new BigDecimal("0.18")));
    }

    @Test
    void traduceDiasYEstados() {
        assertEquals("Miércoles", formato.dia(DayOfWeek.WEDNESDAY));
        assertEquals("Confirmada", formato.etiqueta(EstadoCita.CONFIRMADA));
        assertEquals("Efectivo", formato.etiqueta(MetodoPago.EFECTIVO));
        assertEquals("", formato.etiqueta(null));
    }
}
