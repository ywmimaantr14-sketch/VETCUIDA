# VetCuida — Sistema de escritorio para una clínica veterinaria

Proyecto final del curso **Diseño de Patrones**. Aplicación de escritorio con
interfaz gráfica en **Java Swing** (`JFrame`), diseñada con los formularios de
IntelliJ (Swing UI Designer), y Spring Boot como contenedor de dependencias.
Gestiona propietarios, mascotas y su ficha médica, veterinarios y
sus horarios, la agenda de citas, la facturación (boletas y facturas con IGV) y
los recordatorios de vacunas y desparasitaciones.

## Requisitos

- JDK 21 o superior
- No hace falta instalar Maven: el proyecto incluye el wrapper (`mvnw` / `mvnw.cmd`)
- La primera ejecución descarga las dependencias, así que necesita internet

## Cómo ejecutarlo

| Acción | Windows | Linux / macOS |
|---|---|---|
| Abrir la aplicación | `mvnw.cmd spring-boot:run` | `./mvnw spring-boot:run` |
| Ejecutar pruebas y generar cobertura | `mvnw.cmd test` | `./mvnw test` |
| Generar el JAR ejecutable | `mvnw.cmd package` | `./mvnw package` |
| Ejecutar el JAR | `java -jar target/vetcuida.jar` | `java -jar target/vetcuida.jar` |
| Generar Javadoc | `mvnw.cmd javadoc:javadoc` | `./mvnw javadoc:javadoc` |
| Revisión con Checkstyle | `mvnw.cmd checkstyle:checkstyle` | `./mvnw checkstyle:checkstyle` |
| Revisión con PMD | `mvnw.cmd pmd:pmd` | `./mvnw pmd:pmd` |

También se puede ejecutar desde el IDE (NetBeans, IntelliJ o Eclipse) con la
clase `pe.edu.utp.vetcuida.VetCuidaApplication`.

Al iniciar se abre la ventana principal y se cargan datos de demostración
(3 propietarios, 4 mascotas, 2 veterinarios, 7 citas y 2 comprobantes) con
fechas calculadas desde el día de hoy. Los datos se guardan en memoria: se
pierden al cerrar la ventana y se vuelven a cargar al abrirla.

El reporte de cobertura de JaCoCo queda en `target/site/jacoco/index.html`.

## Pantallas

El menú lateral de la ventana principal cambia de pantalla con un `CardLayout`.

| Pantalla | Qué permite |
|---|---|
| Inicio | Indicadores, próximas citas, recordatorios pendientes y comprobantes por cobrar |
| Citas | Programar, confirmar, atender o cancelar citas; filtrar por estado |
| Atender cita (diálogo) | Diagnóstico, tratamiento y comprobante en un solo paso |
| Mascotas y ficha médica | Registro de mascotas; diagnósticos, tratamientos, vacunas, desparasitaciones e historial de citas |
| Propietarios | Registro con DNI único y lista de sus mascotas |
| Veterinarios | Registro, especialidad y horarios de atención |
| Comprobantes | Boletas y facturas, líneas adicionales y registro del pago |
| Recordatorios | Próximos refuerzos de vacunas y desparasitaciones |
| Catálogos | Servicios, medicamentos, vacunas, especialidades y consultorios |

Las reglas de negocio que no se cumplen (un horario que el veterinario no
atiende, un DNI repetido, un pago menor al total) se muestran en un cuadro de
aviso y en la barra de estado.

## Formularios de IntelliJ (Swing UI Designer)

La ventana principal y cada pantalla tienen un archivo `.form` (distribución
`GridLayoutManager`) junto a su clase enlazada, en `vista/` y `vista/pantallas/`:
`VentanaPrincipal`, `PanelInicio`, `PanelCitas`, `PanelAtencion`,
`PanelMascotas`, `PanelFichaMedica`, `PanelPropietarios`, `PanelVeterinarios`,
`PanelComprobantes`, `PanelRecordatorios` y `PanelCatalogos`.

- El proyecto usa **Generate GUI into: Java source code**: cada clase trae ya
  el método `$$$setupUI$$$` generado, así que Maven compila sin el IDE. La
  dependencia `com.jetbrains.intellij.java:java-gui-forms-rt` (del repositorio
  de JetBrains, declarado en el `pom.xml`) aporta `GridLayoutManager`,
  `GridConstraints` y `Spacer`.
- Al guardar un `.form`, IntelliJ vuelve a escribir `$$$setupUI$$$` y
  `$$$getRootComponent$$$`, así que esos métodos no se editan a mano. Lo propio
  de cada pantalla (cargar datos, conectar botones) está en el constructor,
  después de la llamada a `$$$setupUI$$$()`.
- Las tablas y las listas desplegables están marcadas como **Custom Create**:
  se crean en `createUIComponents()`, porque sus columnas y textos dependen
  del dominio.
- Los colores y las fuentes vienen de `vista/componentes/Estilo.java`. En el
  diseñador se usan los componentes de `vista/componentes` (`Titulo`,
  `Seccion`, `Nota`, `EtiquetaCampo`, `Tarjeta`, `Desplazable`, `Boton` con su
  propiedad `tipo`...), que ya traen ese estilo.
- La navegación del menú lateral sigue usando un `CardLayout`: es el panel
  `paginas` de `VentanaPrincipal.form`, donde la ventana agrega las pantallas.

## Arquitectura y patrones

```
vista (Swing + .form) → facade → service → repository → modelo
```

| Patrón | Tipo | Dónde |
|---|---|---|
| Singleton | Creacional | `singleton.ConfiguracionClinica`, publicado como bean de `ParametrosTributarios` |
| Builder | Creacional | `Cita.Builder`, `Mascota.Builder`, `Veterinario.Builder` |
| Facade | Estructural | `facade.ClinicaFacade` (atender una cita y resumen del panel de inicio) |
| State | Comportamiento | `modelo.estado`: `EstadoDeCita` y sus 4 estados |
| Repository | Arquitectura | `repository` (interfaces) y `repository.impl` (en memoria) |

Las pantallas no conocen la ventana: reciben un `ContextoVista` con los
servicios, el formato y dos interfaces, `Avisos` y `Navegador`, que implementa
`VentanaPrincipal`. Por eso se pueden probar sin abrir ventanas.

## Estructura

- `src/main/java/pe/edu/utp/vetcuida/`
  - `modelo`: 20 clases de dominio y 2 interfaces; `modelo.enums`: 5 enumeraciones;
    `modelo.estado`: patrón State
  - `repository` y `repository.impl`: capa de persistencia (12 repositorios)
  - `service` y `service.impl`: capa de servicios (7 servicios con las reglas de negocio)
  - `facade`: `ClinicaFacade`
  - `vista`: `VentanaPrincipal` (`JFrame` + `.form`), navegación, avisos y formato
  - `vista.pantallas`: los 10 paneles de la aplicación, cada uno con su `.form`
  - `vista.componentes`: componentes Swing para el diseñador (botón, tabla, selector,
    etiquetas y tarjetas con estilo) y `Estilo`
  - `config`: beans y datos de demostración; `singleton`: `ConfiguracionClinica`
- `src/test/java`: 116 pruebas (JUnit 5), incluidas las de las pantallas, la del arranque de
  Spring y una que revisa que cada `.form` siga enlazado a su clase
- `docs/uml`: diagramas UML (PNG y SVG); `docs/capturas`: capturas de la interfaz
- `config/checkstyle.xml`: configuración de Checkstyle usada en la revisión de calidad
