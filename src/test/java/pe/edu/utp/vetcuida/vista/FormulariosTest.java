package pe.edu.utp.vetcuida.vista;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Revisa que cada formulario de IntelliJ ({@code .form}) siga enlazado a su
 * clase: que la clase exista, que tenga el código generado por el diseñador y
 * un campo por cada componente enlazado. Así un cambio en el diseñador o en
 * el código que los desincronice se detecta al ejecutar las pruebas.
 */
class FormulariosTest {

    /** Carpeta de las fuentes, relativa a la raíz del proyecto. */
    private static final File FUENTES = new File("src/main/java");

    @Test
    void hayUnFormularioPorPantallaYParaLaVentana() {
        List<File> formularios = formularios();

        assertEquals(11, formularios.size(), "formularios encontrados: " + formularios);
        assertTrue(formularios.stream().anyMatch(f -> "VentanaPrincipal.form".equals(f.getName())));
    }

    @Test
    void cadaFormularioEstaEnlazadoASuClase() throws Exception {
        for (File archivo : formularios()) {
            Document xml = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(archivo);
            Element form = xml.getDocumentElement();
            Class<?> clase = Class.forName(form.getAttribute("bind-to-class"));
            String nombre = archivo.getName();

            assertEquals(nombre, clase.getSimpleName() + ".form", nombre + ": bind-to-class");
            assertTrue(tieneMetodo(clase, "$$$setupUI$$$"), nombre + ": falta $$$setupUI$$$");
            assertTrue(tieneMetodo(clase, "$$$getRootComponent$$$"), nombre + ": falta $$$getRootComponent$$$");

            Element raiz = primerElemento(form);
            assertEquals("GridLayoutManager", raiz.getAttribute("layout-manager"), nombre + ": distribución raíz");
            assertFalse(raiz.getAttribute("binding").isEmpty(), nombre + ": la raíz necesita binding");

            NodeList elementos = form.getElementsByTagName("*");
            for (int i = 0; i < elementos.getLength(); i++) {
                Element e = (Element) elementos.item(i);
                String enlace = e.getAttribute("binding");
                if (!enlace.isEmpty()) {
                    Field campo = clase.getDeclaredField(enlace);
                    assertFalse(Modifier.isFinal(campo.getModifiers()), nombre + ": " + enlace + " no puede ser final");
                }
                if ("true".equals(e.getAttribute("custom-create"))) {
                    assertTrue(tieneMetodo(clase, "createUIComponents"), nombre + ": falta createUIComponents()");
                }
            }
        }
    }

    private static List<File> formularios() {
        List<File> lista = new ArrayList<>();
        buscar(FUENTES, lista);
        return lista;
    }

    private static void buscar(File carpeta, List<File> lista) {
        File[] archivos = carpeta.listFiles();
        if (archivos == null) {
            return;
        }
        for (File f : archivos) {
            if (f.isDirectory()) {
                buscar(f, lista);
            } else if (f.getName().endsWith(".form")) {
                lista.add(f);
            }
        }
    }

    private static boolean tieneMetodo(Class<?> clase, String nombre) {
        for (Method m : clase.getDeclaredMethods()) {
            if (m.getName().equals(nombre) && m.getParameterCount() == 0) {
                return true;
            }
        }
        return false;
    }

    private static Element primerElemento(Element padre) {
        NodeList hijos = padre.getChildNodes();
        for (int i = 0; i < hijos.getLength(); i++) {
            if (hijos.item(i) instanceof Element e) {
                return e;
            }
        }
        throw new IllegalStateException("formulario vacío");
    }
}
