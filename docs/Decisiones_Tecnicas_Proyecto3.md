# Proyecto 3 · Decisiones técnicas y su porqué

Guía para la sustentación. El profesor pidió implementar con IA, siempre que el equipo sepa explicar cada decisión técnica y por qué se tomó. Cada sección responde una pregunta que pueden hacer en la sustentación y dice en qué archivo mirar.

---

## 1. ¿Cómo está organizada la interfaz?

**Decisión.** Hay una ventana por rol (`VentanaSocio`, `VentanaEmpleado`, `VentanaAdministrador`) y todas heredan de `club.interfaz.VentanaPrincipal`. Esa clase abstracta arma lo que comparten las tres:

- el encabezado con el usuario y el botón de salir;
- un **menú lateral** de botones (`JToggleButton`) agrupados por tema;
- un área central con **`CardLayout`**, donde cada sección es una "tarjeta" que se muestra al hacer clic en el menú.

Cada subclase solo implementa `construirSecciones()`, llamando a `grupo("...")` y `seccion("Nombre", panel)`.

**Por qué.**
- Es el patrón *Template Method*: el esqueleto se escribe una vez y cada rol solo decide qué secciones tiene. Si se cambia el encabezado, cambia en las tres ventanas.
- `CardLayout` evita abrir ventanas nuevas por cada historia. El usuario siempre ve el menú y sabe dónde está, y eso cuenta en el criterio de usabilidad.
- Las secciones van dentro de un `JScrollPane`, así los formularios largos caben en pantallas pequeñas.

**Cada sección** es un `PanelSeccion` (JPanel abstracto). El encabezado de la sección (título y descripción) va en `BorderLayout.NORTH`, y el contenido va en `CENTER`/`SOUTH`. La sección implementa `Refrescable`: cuando se muestra o cuando una operación termina, se llama a `refrescar()` para recargar listas y tablas con el estado actual del sistema.

> Ojo en la defensa: si un panel agrega su contenido en `NORTH`, tapa el encabezado. Por eso `PanelPractica` y `PanelAnaliticaJugador` envuelven su contenido en un panel central.

---

## 2. ¿Cómo se separa la lógica de la interfaz? (criterio "Separación lógica / UI")

**Decisión.**
- La interfaz **no tiene reglas de negocio**. Todos los botones llaman a métodos del modelo que ya existían en el Proyecto 2 (`socio.reservar(...)`, `entrenador.registrarResultadoPractica(...)`, `administrador.resolverCambioTurno(...)`, etc.).
- El modelo (`club.modelo.*`) **no importa nada de Swing**.
- Lo nuevo de lógica para las gráficas (`AnaliticaClub`) también vive en el modelo.

**Cómo se comunican los errores.** El modelo valida y lanza `IllegalArgumentException`/`IllegalStateException` con un mensaje para el usuario, por ejemplo "La instalación ya está reservada en ese horario". La interfaz no repite esas validaciones: solo las muestra.

**El camino único `ejecutar`** (en `VentanaPrincipal`):

```java
public boolean ejecutar(Accion accion, String mensajeExito) {
    try { accion.ejecutar(); }
    catch (IllegalArgumentException | IllegalStateException | DateTimeException | UnsupportedOperationException e) {
        Dialogos.error(this, e.getMessage()); return false;
    }
    contexto.guardar();                // persistencia después de cada operación exitosa
    if (mensajeExito != null) Dialogos.info(this, mensajeExito);
    if (visible != null) consultar(visible::refrescar);   // la sección se actualiza sola
    return true;
}
```

**Por qué.**
- Todas las operaciones siguen el mismo flujo: intentar, mostrar el error o guardar, avisar y refrescar. No hay que acordarse de guardar en cada botón, y un error nunca deja datos a medio guardar.
- `consultar(...)` es la versión que no guarda; sirve para filtros y reportes.
- `Accion` es una interfaz funcional propia, como `Runnable`, y por eso los botones se escriben con lambdas.

**La única validación que sí hace la interfaz es de formato**: que un campo numérico sea número, o que una fecha tenga el formato `AAAA-MM-DD`. De eso se encarga `club.interfaz.comun.Campos`. La regla de negocio ("no puede reservar en el pasado") sigue en el modelo.

---

## 3. ¿Qué son los componentes de `club.interfaz.comun`?

Son piezas que se repetían en casi todos los paneles y por eso se escribieron una sola vez:

| Clase | Para qué | Por qué existe |
|---|---|---|
| `Formulario` | Etiqueta + campo en filas, con `GridBagLayout` | Todos los formularios quedan alineados igual y pegados arriba (tiene un "relleno" al final para que no se centren verticalmente). |
| `Selector<T>` | `JComboBox` de objetos del dominio con una función que decide el texto | Se trabaja con objetos (`Equipo`, `Socio`) y no con Strings. `getSeleccion()` lanza "Seleccione …" si no hay nada elegido, y `ejecutar` lo muestra como cualquier otro error. |
| `ModeloTabla<T>` | `TableModel` genérico a partir de columnas con lambdas | Evita escribir un `AbstractTableModel` por cada tabla. |
| `TablaEditable<T>` | Tabla donde se escriben números por fila (estadísticas, puntos) | Captura las estadísticas de un partido jugador por jugador sin abrir un diálogo por cada uno. |
| `Campos`, `Dialogos`, `Textos`, `Estilo` | Validación de formato, mensajes, formato de dinero y fechas, colores y fuentes | Mensajes y formato iguales en toda la aplicación. |

También hay **paneles compartidos** que usan dos roles: `PanelCompra` (socio y empleado compran en tienda/cafetería), `PanelMisCompras`, `PanelTorneos` y `PanelCompetencias`. Se reutilizan y no se copian.

---

## 4. ¿Por qué las gráficas usan JFreeChart?

**Decisión.** El pastel, las barras y las líneas se construyen con **JFreeChart 1.5.5** dentro de `club.interfaz.graficas`:
- `PanelGrafica` es la clase base. Es un `JPanel` que contiene un `ChartPanel` y se encarga del título, el subtítulo, el mensaje "sin datos" y de desactivar el zoom.
- `GraficaPastel`, `GraficaBarras` (barras agrupadas) y `GraficaLineas` (eje de fechas) arman el conjunto de datos y crean la gráfica con `ChartFactory`; la apariencia (fuentes, colores, ejes, leyenda y ayudas emergentes) es la que trae la librería.
- `MapaCalor` sigue en Java2D con la clase `Grafica`, porque JFreeChart no trae este tipo de gráfica.

**Por qué.**
1. **El enunciado lo recomienda.** Dice que puede ser buena idea usar una librería externa y que es mejor una compatible con Swing que JavaFX.
2. **Menos código.** Las tres gráficas pasaron de 72, 85 y 115 líneas de dibujo a mano a 34, 32 y 35 líneas que solo arman los datos; con la clase base `PanelGrafica` (38 líneas) el total baja de 272 a 139. Los ejes, la leyenda, las escalas y las ayudas emergentes los resuelve la librería.
3. **Compatibilidad.** Las clases conservan `setTitulo` y `setDatos`, así que `PanelAnalitica` y `AnaliticaClub` no cambiaron.

**Costo.** Hay que agregar `lib/jfreechart-1.5.5.jar` al *build path* (ya está en el `.classpath`). El jar viene de Maven Central y no depende de otras librerías.

**Cómo funciona** (ejemplo, barras): se llena un `DefaultCategoryDataset` con un valor por categoría y serie, `ChartFactory.createBarChart` crea la gráfica y `mostrar(...)` (de `PanelGrafica`) le pone el título, el mensaje "sin datos" y la entrega al `ChartPanel`, que la dibuja y muestra el tooltip al pasar el mouse.

---

### Apariencia de la interfaz

La aplicación usa el aspecto estándar de Swing (Metal): `AplicacionClub` no cambia el *Look and Feel*. `Estilo` centraliza las fuentes y los colores y los toma del tema (`UIManager`), de modo que los botones, listas, tablas y campos se ven como componentes normales de Swing. Solo se mantienen propios el azul oscuro del encabezado y de las filas seleccionadas, y la paleta de las series de las gráficas. **Por qué:** una interfaz con componentes estándar es más fácil de sustentar y de modificar, porque no depende de un tema externo; si se quiere cambiar el estilo de toda la aplicación, se hace en `Estilo`.

---

## 5. ¿Dónde se calculan los datos de las gráficas?

**Decisión.** En `club.modelo.analitica.AnaliticaClub`, una clase del **dominio**. Las gráficas solo dibujan lo que esa clase devuelve.

| Gráfica (guía) | Método | Filtros |
|---|---|---|
| Pastel: victorias, empates y derrotas | `resultadosEquipo(equipo, tipo, desde, hasta)` / `resultadosJugador(socio, disciplina, desde, hasta)` | equipo o jugador, tipo de partido (interno / oficial / todos), rango de fechas |
| Barras: estadística por jugador | `estadisticaPorJugador(equipo, estadistica, tipo, desde, hasta)` | equipo, estadística según el deporte, tipo, fechas |
| Barras: ingresos en 5 días, sin impuestos | `ingresosPorRubro(inicio, dias)` | fecha inicial, número de días, rubros visibles |
| Líneas: evolución del ELO | `evolucionRanking(socio, disciplina, desde, hasta)` | disciplina, socio, fechas |
| Líneas: asistencia semanal | `asistenciaSemanal(equipo, desde, hasta)` | equipo, fechas |
| Complementaria: mapa de ocupación | `ocupacionInstalaciones(disciplina, desde, hasta)` | disciplina, fechas |

**Por qué en el dominio.**
- Se puede **probar con JUnit sin abrir ventanas** (`AnaliticaClubTest`, 12 pruebas).
- Cumple la separación lógica/UI: si mañana la interfaz fuera web, estos cálculos no cambian.
- Las pruebas comparan cada consulta con un cálculo hecho por otro camino. Por ejemplo, la suma de goles por jugador debe ser igual a los goles del equipo en los marcadores.

**Fórmula de ingresos (pregunta típica).** La guía pide ingresos *sin impuestos*:

```
ingreso neto de una transacción = total − impuestos − propina
```

- La **propina** se resta porque es del personal, no del club.
- Las **mensualidades** se suman con su valor, porque no tienen IVA.
- Solo cuentan transacciones **confirmadas**.

**Filtros dinámicos.** En `PanelAnalitica`, cada combo, campo o lista de filtros tiene un *listener* que llama a `actualizarVisible()`. Así la gráfica se recalcula al cambiar el filtro, sin botón "Aplicar". Algunos filtros dependen de otros: al cambiar la disciplina se recarga la lista de socios inscritos, y al cambiar el equipo, las estadísticas de su deporte.

---

## 6. ¿De dónde salen los datos que se ven en las gráficas?

**Problema.** Un sistema recién creado no tiene historia: no hay partidos jugados, ni ventas, ni ELO que evolucione, y las gráficas salen vacías.

**Decisión.** `club.persistencia.DatosHistoricos` genera **8 semanas de historia** así:

1. **Fija el reloj del sistema** (`Reloj.fijar(...)`) en cada día del pasado.
2. **Llama a las operaciones reales** del modelo: reservar, programar y registrar prácticas, partidos internos y oficiales, tomar asistencia, comprar y pagar mensualidades.
3. Usa `new Random(2026)`. Con la semilla fija, los datos salen **iguales en cada ejecución**, y las pruebas y capturas son reproducibles.

**Por qué así y no escribiendo los CSV a mano.**
- Si se usan las operaciones reales, **los datos cumplen todas las reglas**: un partido no se registra sin alineación y el ELO se calcula con la fórmula del sistema.
- Si se escribieran los datos directamente, podrían quedar inconsistentes.

**También deja cosas a medias a propósito** (`pendientesParaDemostrar`) para mostrarlas en la sustentación:
- una práctica jugada sin resultado y un partido interno sin resultado: entrenador → "Resultado de práctica" / "Partidos de equipos";
- una sesión terminada sin asistencia;
- una sugerencia de producto pendiente (de `fisio.demo`): administrador → "Inventario y sugerencias";
- una solicitud de cambio de turno pendiente (de `entrenador5.demo`): administrador → "Turnos".

---

## 7. ¿Qué se cambió del modelo y por qué? (el `Reloj`)

`Transaccion`, `PagoMensualidad`, `InscripcionDisciplina` y `Usuario.iniciarTransaccion` usaban `LocalDateTime.now()`. Se cambiaron a `Reloj.ahora()`.

**Por qué.** El sistema ya tenía `Reloj` para que las pruebas fijaran la hora, pero esas clases lo ignoraban. Con eso, todas las ventas generadas para la historia quedaban con fecha de hoy y la gráfica de ingresos de 5 días salía vacía. Es una corrección de **consistencia**: toda la aplicación toma la hora del mismo lugar. En uso normal `Reloj.ahora()` devuelve la hora real, así que no cambia el comportamiento.

**Pruebas que se adaptaron** (3 del Proyecto 2), porque ahora los datos iniciales traen historia:
- `ArchivoPlanoTest` ahora cuenta relativo a lo que ya había (`comprasPrevias`) y no un número fijo.
- `DatosInicialesTest` ahora espera un partido oficial ya jugado y otro programado.
- `HistoriasConsultasBancoTest` toma la fecha de `Reloj`.

---

## 8. ¿Por qué se quitó la consola?

La guía pide que la interfaz **deje de ser** de consola. Mantener `club.consola` obligaba a sostener dos interfaces con las mismas historias, y además podía hacer pensar que la GUI no estaba completa. El modelo no cambió, así que la consola se podría volver a conectar sin tocarlo, y esa es la prueba de que la lógica está separada.

---

## 9. ¿Cómo se guarda la información?

Igual que en el Proyecto 2: `ArchivoPlano` guarda el estado de `SistemaClub` en archivos CSV, uno por tipo, en la carpeta `datos_seneca/`. `ContextoClub` es el objeto que comparten las ventanas: tiene el `SistemaClub` y el `ArchivoPlano`, y su método `guardar()` es el que llama `ejecutar`. Al arrancar, `AplicacionClub` carga la carpeta. Si no existe, crea los datos iniciales (`DatosIniciales` + `DatosHistoricos`) y los guarda.

**Por qué guardar después de cada operación y no al cerrar.** Si la aplicación se cierra mal, no se pierde nada. Además, se probó recargando la carpeta: los cambios hechos desde la interfaz siguen ahí.

---

## 10. ¿Cómo se probó?

- **285 pruebas JUnit 4** (`club.TodasLasPruebas`): las 273 del Proyecto 2 más 12 de `AnaliticaClubTest`.
- **Flujos de interfaz automatizados:** un programa abrió las ventanas en una pantalla virtual, llenó formularios, hizo clic en los botones y verificó el estado del sistema. Por ejemplo, una compra aumenta las transacciones de 3 a 4; aprobar una sugerencia aumenta los productos de 7 a 8; una práctica registrada cambia el ELO.
- **Capturas** de cada sección y cada pestaña de gráficas (en el documento de diseño).

---

## 11. ¿Cómo se hicieron los diagramas?

- Los **detallados** (atributos y métodos) y el **de alto nivel de todo el sistema** se elaboraron a partir de las clases del código. Están en `docs/diagramas_drawio_proyecto3` (carpetas `interfaz_y_sistema`, `modelo` y `secuencia_proyecto`) como imágenes exportadas desde draw.io (`.png`; los del sistema en `.pdf` vectorial) y como archivos de draw.io (`.drawio`), que se abren y se editan en [draw.io](https://app.diagrams.net).
- El **de alto nivel de la interfaz conectada al dominio** (`interfaz_alto_nivel.drawio`) está hecho a mano. Un diagrama automático de esto sale ilegible, y este debe mostrar la idea: ventanas → paneles → componentes → `ContextoClub` → modelo.
- Los **de secuencia** están en el documento de diseño: inicio de sesión, cambio de filtro y compra.

Si una clase cambia, hay que actualizar su figura en el `.drawio` (clases, atributos y métodos) y volver a exportar la imagen con *File → Export as → PNG/PDF*.

---

## 12. Modificación de código en vivo: recetas

**Agregar una sección nueva a un rol**
1. Crear `class PanelX extends PanelSeccion` en el paquete del rol. En el constructor, llamar a `super(ventana, "Título", "Descripción")` y agregar el contenido en `CENTER`.
2. Implementar `refrescar()` para recargar los datos.
3. En `VentanaX.construirSecciones()`, agregar `seccion("Nombre", new PanelX(this));`.

**Agregar un botón que llama al modelo**
```java
JButton b = new JButton("Hacer algo");
b.addActionListener(e -> ventana.ejecutar(() -> socio.hacerAlgo(selector.getSeleccion()), "Listo."));
```
No hace falta try/catch ni llamar a guardar: `ejecutar` ya lo hace.

**Agregar un filtro a una gráfica**
1. En `PanelAnalitica`, crear el control (por ejemplo un `JComboBox`), agregarlo a la fila de filtros de esa pestaña y pasarlo a `alCambiar(...)`, que le pone el *listener* para que la gráfica se actualice sola.
2. Leer el valor en `actualizarBarras`/`actualizarPastel`/… y pasarlo al método de `AnaliticaClub`.
3. Si el filtro cambia el cálculo, agregar el parámetro en `AnaliticaClub` y una prueba en `AnaliticaClubTest`.

**Cambiar la apariencia de una gráfica.** Por ejemplo, cambiar el texto de las etiquetas del pastel: en `GraficaPastel.setDatos`, el `StandardPieSectionLabelGenerator("{0}: {1} ({2})")` define el formato (`{0}` nombre, `{1}` valor, `{2}` porcentaje). Para cambiar el color de una serie, `plot.setSectionPaint(clave, color)` en el pastel o el renderizador de la gráfica en barras y líneas.

**Agregar una columna a una tabla.** En la lista de columnas del `ModeloTabla`, agregar `columna("Título", obj -> obj.getAlgo())`.

---

## 13. ¿Dónde vive cada historia de usuario?

La matriz completa está en `docs/MATRIZ_TRAZABILIDAD_HU_P3.md` (historia → sección de la interfaz → método del modelo → prueba). En resumen:

| Rol | Secciones |
|---|---|
| Socio | Mis equipos, Disciplinas y ranking, Reservas, Partidos de práctica, Mi desempeño, Mis convocatorias, Competencias, Torneos internos, Comprar en la tienda/cafetería, Mis compras y puntos |
| Empleado | Turnos y solicitudes, Sugerir productos, Torneos internos, Comprar, Mis compras y puntos |
| Entrenador (además) | Sesiones de entrenamiento, Resultado de práctica, Partidos de equipos, Reporte de un jugador, Analítica de jugadores (gráficas) |
| Administrador | Gráficas del club; Usuarios; Equipos; Gestión de competencias; Tablas y clasificaciones; Torneos internos; Inventario y sugerencias; Turnos; Pagos y reportes |

---

## 14. Usuarios de demostración

| Rol | Usuario | Contraseña |
|---|---|---|
| Administrador | `admin` | `admin123` |
| Entrenador | `entrenador.demo` (y `entrenador2.demo` … `entrenador5.demo`) | `entre123` |
| Fisioterapeuta | `fisio.demo` | `fisio123` |
| Socio | `socio.demo` (y los demás socios de demostración) | `demo123` |

(Si cambian los datos, borrar la carpeta `datos_seneca/` y volver a abrir la aplicación para regenerarlos.)
