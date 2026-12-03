package pe.edu.utp.vetcuida;

import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import pe.edu.utp.vetcuida.singleton.ConfiguracionClinica;
import pe.edu.utp.vetcuida.vista.Servicios;
import pe.edu.utp.vetcuida.vista.VentanaPrincipal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Prueba que el contexto de Spring arranca sin servidor web, con los datos de
 * demostración y sin abrir la ventana.
 */
class AplicacionTest {

    @Test
    void elContextoArrancaConLosDatosDeDemostracion() {
        try (ConfigurableApplicationContext contexto = new SpringApplicationBuilder(VetCuidaApplication.class)
                .web(WebApplicationType.NONE).headless(true).run()) {
            Servicios servicios = contexto.getBean(Servicios.class);

            assertEquals(3, servicios.propietarios().contar());
            assertEquals(4, servicios.mascotas().contar());
            assertEquals(7, servicios.citas().listar().size());
            assertSame(ConfiguracionClinica.getInstancia(), servicios.parametros());
        }
    }

    @Test
    void laVentanaSoloSeCreaCuandoSeAbre() {
        try (ConfigurableApplicationContext contexto = new SpringApplicationBuilder(VetCuidaApplication.class)
                .web(WebApplicationType.NONE).headless(true).run()) {
            assertFalse(contexto.getBeanFactory().containsSingleton("ventanaPrincipal"));
            assertEquals(1, contexto.getBeanNamesForType(VentanaPrincipal.class).length);
        }
    }
}
