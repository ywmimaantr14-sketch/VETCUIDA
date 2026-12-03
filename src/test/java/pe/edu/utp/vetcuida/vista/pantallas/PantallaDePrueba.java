package pe.edu.utp.vetcuida.vista.pantallas;

import pe.edu.utp.vetcuida.EscenarioDePrueba;
import pe.edu.utp.vetcuida.singleton.ConfiguracionClinica;
import pe.edu.utp.vetcuida.vista.Avisos;
import pe.edu.utp.vetcuida.vista.ContextoVista;
import pe.edu.utp.vetcuida.vista.Formato;
import pe.edu.utp.vetcuida.vista.Navegador;
import pe.edu.utp.vetcuida.vista.Pantalla;

import java.util.ArrayList;
import java.util.List;

/**
 * Escenario para probar las pantallas sin abrir ventanas: usa los servicios
 * reales en memoria y reemplaza los avisos y la navegación por versiones que
 * solo anotan lo que pasó.
 */
final class PantallaDePrueba implements Avisos, Navegador {

    /** Servicios y datos base. */
    final EscenarioDePrueba e = new EscenarioDePrueba();
    /** Contexto que reciben las pantallas. */
    final ContextoVista contexto = new ContextoVista(e.servicios(),
            new Formato(ConfiguracionClinica.getInstancia()), this, this);
    /** Mensajes de éxito mostrados. */
    final List<String> exitos = new ArrayList<>();
    /** Mensajes de error mostrados. */
    final List<String> errores = new ArrayList<>();
    /** Respuesta que dará el usuario a las confirmaciones. */
    boolean respuesta = true;
    /** Última navegación pedida. */
    String navegacion = "";

    /**
     * Devuelve el último mensaje de éxito.
     *
     * @return el mensaje, o una cadena vacía si no hubo
     */
    String ultimoExito() {
        return exitos.isEmpty() ? "" : exitos.get(exitos.size() - 1);
    }

    /**
     * Devuelve el último mensaje de error.
     *
     * @return el mensaje, o una cadena vacía si no hubo
     */
    String ultimoError() {
        return errores.isEmpty() ? "" : errores.get(errores.size() - 1);
    }

    @Override
    public void mostrarExito(String mensaje) {
        exitos.add(mensaje);
    }

    @Override
    public void mostrarError(String mensaje) {
        errores.add(mensaje);
    }

    @Override
    public boolean confirmar(String pregunta) {
        return respuesta;
    }

    @Override
    public void irA(Pantalla pantalla) {
        navegacion = "pantalla " + pantalla;
    }

    @Override
    public void verFicha(Long mascotaId) {
        navegacion = "ficha " + mascotaId;
    }

    @Override
    public void atender(Long citaId) {
        navegacion = "atender " + citaId;
    }

    @Override
    public void verComprobante(Long comprobanteId) {
        navegacion = "comprobante " + comprobanteId;
    }
}
