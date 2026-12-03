package pe.edu.utp.vetcuida.singleton;

import org.junit.jupiter.api.Test;
import pe.edu.utp.vetcuida.modelo.ParametrosTributarios;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas del patrón Singleton implementado en {@link ConfiguracionClinica}.
 */
class ConfiguracionClinicaTest {

    @Test
    void devuelveSiempreLaMismaInstancia() {
        ConfiguracionClinica primera = ConfiguracionClinica.getInstancia();
        ConfiguracionClinica segunda = ConfiguracionClinica.getInstancia();

        assertSame(primera, segunda);
    }

    @Test
    void tieneLosValoresDeLaClinica() {
        ConfiguracionClinica configuracion = ConfiguracionClinica.getInstancia();

        assertEquals("Clínica Veterinaria VetCuida", configuracion.getNombreClinica());
        assertEquals("PEN", configuracion.getMoneda());
        assertEquals(new BigDecimal("0.18"), configuracion.getTasaIgv());
    }

    @Test
    void suConstructorEsPrivado() throws NoSuchMethodException {
        Constructor<ConfiguracionClinica> constructor = ConfiguracionClinica.class.getDeclaredConstructor();

        assertTrue(Modifier.isPrivate(constructor.getModifiers()));
    }

    @Test
    void creaUnaSolaInstanciaAunqueLaPidanVariosHilos() throws Exception {
        Set<ConfiguracionClinica> instancias = new HashSet<>();
        try (ExecutorService hilos = Executors.newFixedThreadPool(8)) {
            List<Callable<ConfiguracionClinica>> tareas =
                    Collections.nCopies(100, ConfiguracionClinica::getInstancia);
            for (Future<ConfiguracionClinica> resultado : hilos.invokeAll(tareas)) {
                instancias.add(resultado.get());
            }
        }

        assertEquals(1, instancias.size());
    }

    @Test
    void implementaLaInterfazQueUsaElModelo() {
        assertInstanceOf(ParametrosTributarios.class, ConfiguracionClinica.getInstancia());
    }
}
