package pe.edu.utp.vetcuida.modelo;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Pruebas de la herencia {@link Persona} → {@link Propietario} y {@link Veterinario}.
 */
class PersonaTest {

    @Test
    void lasSubclasesSeUsanComoPersona() {
        Propietario propietario = new Propietario(1L, "Ana", "Torres", "45678912",
                "987654321", "ana@correo.com", "Lince");
        Especialidad cirugia = new Especialidad(1L, "Cirugía", "Cirugía general");
        Veterinario veterinario = Veterinario.builder()
                .nombres("Luis").apellidos("Paredes").dni("40112233")
                .telefono("912345678").correo("luis@vetcuida.pe")
                .colegiatura("CMVP 12345").especialidad(cirugia)
                .build();

        List<Persona> personas = List.of(propietario, veterinario);

        assertEquals("Ana Torres", personas.get(0).getNombreCompleto());
        assertEquals("Propietario", personas.get(0).obtenerRol());
        assertEquals("Luis Paredes", personas.get(1).getNombreCompleto());
        assertEquals("Veterinario", personas.get(1).obtenerRol());
    }
}
