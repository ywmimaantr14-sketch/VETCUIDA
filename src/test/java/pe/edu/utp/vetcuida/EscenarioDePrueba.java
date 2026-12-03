package pe.edu.utp.vetcuida;

import pe.edu.utp.vetcuida.facade.ClinicaFacade;
import pe.edu.utp.vetcuida.modelo.Cita;
import pe.edu.utp.vetcuida.modelo.Consultorio;
import pe.edu.utp.vetcuida.modelo.Medicamento;
import pe.edu.utp.vetcuida.modelo.Mascota;
import pe.edu.utp.vetcuida.modelo.Propietario;
import pe.edu.utp.vetcuida.modelo.Servicio;
import pe.edu.utp.vetcuida.modelo.Vacuna;
import pe.edu.utp.vetcuida.modelo.Veterinario;
import pe.edu.utp.vetcuida.modelo.enums.Sexo;
import pe.edu.utp.vetcuida.repository.impl.CitaRepositoryEnMemoria;
import pe.edu.utp.vetcuida.repository.impl.ComprobanteRepositoryEnMemoria;
import pe.edu.utp.vetcuida.repository.impl.ConsultorioRepositoryEnMemoria;
import pe.edu.utp.vetcuida.repository.impl.EspecialidadRepositoryEnMemoria;
import pe.edu.utp.vetcuida.repository.impl.MascotaRepositoryEnMemoria;
import pe.edu.utp.vetcuida.repository.impl.MedicamentoRepositoryEnMemoria;
import pe.edu.utp.vetcuida.repository.impl.PagoRepositoryEnMemoria;
import pe.edu.utp.vetcuida.repository.impl.PropietarioRepositoryEnMemoria;
import pe.edu.utp.vetcuida.repository.impl.RecordatorioRepositoryEnMemoria;
import pe.edu.utp.vetcuida.repository.impl.ServicioRepositoryEnMemoria;
import pe.edu.utp.vetcuida.repository.impl.VacunaRepositoryEnMemoria;
import pe.edu.utp.vetcuida.repository.impl.VeterinarioRepositoryEnMemoria;
import pe.edu.utp.vetcuida.service.CatalogoService;
import pe.edu.utp.vetcuida.service.CitaService;
import pe.edu.utp.vetcuida.service.FacturacionService;
import pe.edu.utp.vetcuida.service.MascotaService;
import pe.edu.utp.vetcuida.service.PrevencionService;
import pe.edu.utp.vetcuida.service.PropietarioService;
import pe.edu.utp.vetcuida.service.VeterinarioService;
import pe.edu.utp.vetcuida.service.impl.CatalogoServiceImpl;
import pe.edu.utp.vetcuida.service.impl.CitaServiceImpl;
import pe.edu.utp.vetcuida.service.impl.FacturacionServiceImpl;
import pe.edu.utp.vetcuida.service.impl.MascotaServiceImpl;
import pe.edu.utp.vetcuida.service.impl.PrevencionServiceImpl;
import pe.edu.utp.vetcuida.service.impl.PropietarioServiceImpl;
import pe.edu.utp.vetcuida.service.impl.VeterinarioServiceImpl;
import pe.edu.utp.vetcuida.singleton.ConfiguracionClinica;
import pe.edu.utp.vetcuida.vista.Servicios;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;

/**
 * Arma las capas de servicio y repositorio a mano, sin Spring, con un juego
 * de datos pequeño. Cada prueba crea su propio escenario, así que las
 * pruebas no comparten estado.
 */
public final class EscenarioDePrueba {

    /** Servicio de catálogos. */
    public final CatalogoService catalogos;
    /** Servicio de propietarios. */
    public final PropietarioService propietarios;
    /** Servicio de veterinarios. */
    public final VeterinarioService veterinarios;
    /** Servicio de mascotas. */
    public final MascotaService mascotas;
    /** Servicio de citas. */
    public final CitaService citas;
    /** Servicio de facturación. */
    public final FacturacionService facturacion;
    /** Servicio de prevención. */
    public final PrevencionService prevencion;
    /** Fachada de la clínica. */
    public final ClinicaFacade fachada;

    /** Propietaria de prueba. */
    public final Propietario ana;
    /** Mascota de prueba, de Ana. */
    public final Mascota firulais;
    /** Veterinario que atiende de lunes a viernes de 9:00 a 13:00. */
    public final Veterinario luis;
    /** Consultorio de prueba. */
    public final Consultorio consultorio;
    /** Servicio de S/ 50.00 sin IGV. */
    public final Servicio consulta;
    /** Vacuna con refuerzo cada 365 días. */
    public final Vacuna antirrabica;
    /** Medicamento con stock. */
    public final Medicamento gotas;
    /** Medicamento sin stock. */
    public final Medicamento agotado;
    /** Un lunes a las 10:00, al menos una semana después de hoy. */
    public final LocalDateTime lunes10;

    /** Crea las capas y registra los datos base. */
    public EscenarioDePrueba() {
        catalogos = new CatalogoServiceImpl(new EspecialidadRepositoryEnMemoria(),
                new ConsultorioRepositoryEnMemoria(), new ServicioRepositoryEnMemoria(),
                new VacunaRepositoryEnMemoria(), new MedicamentoRepositoryEnMemoria());
        propietarios = new PropietarioServiceImpl(new PropietarioRepositoryEnMemoria());
        veterinarios = new VeterinarioServiceImpl(new VeterinarioRepositoryEnMemoria(), catalogos);
        mascotas = new MascotaServiceImpl(new MascotaRepositoryEnMemoria(), propietarios, veterinarios, catalogos);
        citas = new CitaServiceImpl(new CitaRepositoryEnMemoria(), mascotas, veterinarios, catalogos);
        facturacion = new FacturacionServiceImpl(new ComprobanteRepositoryEnMemoria(),
                new PagoRepositoryEnMemoria(), citas, catalogos, ConfiguracionClinica.getInstancia());
        prevencion = new PrevencionServiceImpl(new RecordatorioRepositoryEnMemoria(), mascotas, catalogos);
        fachada = new ClinicaFacade(propietarios, mascotas, veterinarios, citas, facturacion, prevencion,
                catalogos);

        consultorio = catalogos.registrarConsultorio("Consultorio 1", "Primer piso");
        consulta = catalogos.registrarServicio("Consulta general", "Evaluación clínica", new BigDecimal("50"));
        antirrabica = catalogos.registrarVacuna("Antirrábica", "Prevención de la rabia", 365);
        gotas = catalogos.registrarMedicamento("Gotas óticas", "Frasco de 15 ml", 5);
        agotado = catalogos.registrarMedicamento("Amoxicilina", "Caja", 0);
        Long medicinaGeneral = catalogos.registrarEspecialidad("Medicina general", "Control").getId();

        ana = propietarios.registrar("Ana", "Torres Ríos", "45678912", "987654321", "ana@correo.com", "Lince");
        firulais = mascotas.registrar(ana.getId(), "Firulais", "Perro", "Mestizo", Sexo.MACHO,
                LocalDate.of(2022, 3, 15), 12.5);
        luis = veterinarios.registrar("Luis", "Paredes Soto", "40112233", "912345678", "luis@vetcuida.pe",
                "CMVP 12345", medicinaGeneral);
        for (DayOfWeek dia : DayOfWeek.values()) {
            if (dia != DayOfWeek.SATURDAY && dia != DayOfWeek.SUNDAY) {
                veterinarios.agregarHorario(luis.getId(), dia, LocalTime.of(9, 0), LocalTime.of(13, 0));
            }
        }
        lunes10 = LocalDate.now().plusWeeks(1).with(TemporalAdjusters.next(DayOfWeek.MONDAY)).atTime(10, 0);
    }

    /**
     * Agrupa los servicios del escenario como los recibe la interfaz gráfica.
     *
     * @return los servicios, la fachada y los parámetros tributarios
     */
    public Servicios servicios() {
        return new Servicios(catalogos, propietarios, mascotas, veterinarios, citas, facturacion, prevencion,
                fachada, ConfiguracionClinica.getInstancia());
    }

    /**
     * Programa una cita de Firulais con Luis en el consultorio 1.
     *
     * @param fechaHora la fecha y hora
     * @return la cita programada
     */
    public Cita programar(LocalDateTime fechaHora) {
        return citas.programar(firulais.getId(), luis.getId(), consultorio.getId(), consulta.getId(), fechaHora,
                "Control");
    }

    /**
     * Programa y confirma una cita lista para atenderse.
     *
     * @param fechaHora la fecha y hora
     * @return la cita confirmada
     */
    public Cita confirmada(LocalDateTime fechaHora) {
        return citas.confirmar(programar(fechaHora).getId());
    }
}
