# Proyecto 3 · Entrega única — Club Deportivo Séneca (DPOO, Universidad de los Andes)

Grupo: Yury Dayana Velasquez Alvarez · Nelson Fabian Reyes Marquez · Juan José Sarmiento Bello

La aplicación del Proyecto 2 ahora tiene **interfaz gráfica en Swing** para los tres tipos de usuario y
**visualizaciones** dinámicas de los datos deportivos y financieros. La lógica del dominio (`club.modelo`) y la
persistencia (`club.persistencia`) son las del Proyecto 2, reorganizadas en subpaquetes por tema y con los ajustes documentados en el documento de diseño.

## Contenido

| Ruta | Contenido |
|---|---|
| `.project`, `.classpath` | Proyecto de Eclipse (se importa desde la raíz del repositorio) |
| `aplicacionClubDeportivo/ClubDeportivo` | Fuentes (`src`) y pruebas (`test`) |
| `datos_seneca` | Datos de demostración en CSV |
| `lib` | JFreeChart 1.5.5 |
| `docs` | Documento de diseño del Proyecto 3 (PDF y LaTeX), guía de decisiones técnicas, matriz de trazabilidad e historias de usuario |
| `docs/diagramas_drawio_proyecto3` | Diagramas de draw.io (`.drawio` con sus imágenes): interfaz y sistema, modelo del Proyecto 2 y secuencia |
| `Prompts-IAG.md` | Anexo de uso de inteligencia artificial generativa |

## Ejecución en Eclipse (JDK 17 o superior)

1. *File → Import → Existing Projects into Workspace* y elegir la carpeta raíz del repositorio (la que tiene `.project`).
2. Clic derecho sobre `aplicacionClubDeportivo/ClubDeportivo/src/club/interfaz/AplicacionClub.java` → *Run As → Java Application*.
3. Iniciar sesión; se abre la ventana del rol del usuario.

La única librería externa es **JFreeChart 1.5.5** (`lib/jfreechart-1.5.5.jar`, ya incluida en el *build path* del
`.classpath`): dibuja el pastel, las barras y las líneas dentro de paneles Swing. El mapa de calor se dibuja con Java2D
(`club.interfaz.graficas`).

| Rol | Usuario | Contraseña |
|---|---|---|
| Administrador | `admin` | `admin123` |
| Entrenador | `entrenador.demo` (también `entrenador2.demo` … `entrenador5.demo`) | `entre123` |
| Fisioterapeuta | `fisio.demo`, `fisio2.demo` | `fisio123` |
| Socio | `socio.demo` (Ana Torres), `socio.demo2` (Juan Medina), `jugador01` … `jugador14` | `demo123` |

Los datos se guardan en `datos_seneca` después de cada operación (se puede cambiar con `-Dclub.datos=RUTA`).
Si la carpeta no existe, se generan datos de demostración con **ocho semanas de historial** (prácticas, partidos,
entrenamientos, compras y mensualidades) creados con las mismas operaciones del sistema, para que las gráficas
tengan información coherente con las reglas.

## Visualizaciones (administrador: «Gráficas del club»; entrenador: «Analítica de jugadores»)

| Gráfica | Qué muestra | Filtros |
|---|---|---|
| Pastel | Victorias, empates y derrotas de un equipo o de un jugador individual | equipo o jugador, disciplina, tipo de competencia (internos u oficiales), rango de fechas |
| Barras | Estadística por jugador de un equipo (goles, asistencias, puntos, aces…) **o** ingresos netos de tienda, cafetería y mensualidades en 5 días (sin impuestos ni propinas) | equipo, estadística, competencia, fechas / primer día, rubros |
| Líneas | Evolución del ELO de uno o varios jugadores **o** asistencia semanal a entrenamientos de uno o varios equipos | disciplina, jugadores, equipos, fechas |
| Complementaria | Mapa de calor de ocupación de instalaciones por día y franja horaria, con la franja más ocupada | instalaciones (disciplina), fechas |

Los datos de cada gráfica los calcula `club.modelo.analitica.AnaliticaClub` (sin Swing, probado con JUnit).

## Pruebas

Clic derecho sobre `test/club/TodasLasPruebas.java` → *Run As → JUnit Test* (JUnit 4). **285 pruebas**, incluidas
las de `AnaliticaClubTest` para las visualizaciones.


## Paquetes

| Paquete | Contenido |
|---|---|
| `club.interfaz` (+ `comun`, `socio`, `empleado`, `administrador`, `graficas`) | Interfaz gráfica Swing: ventanas por rol, paneles, componentes reutilizables y gráficas |
| `club.modelo` y subpaquetes (`usuarios`, `deportesconjunto`, `deportesindividuales`, `competencias`, `entrenamiento`, `instalaciones`, `tienda`, `cafeteria`, `administracion`, `torneos`, `analitica`) | Lógica del dominio, sin dependencias de la interfaz |
| `club.persistencia` | Archivos CSV, datos iniciales e historial de demostración |

## Sustentación

`docs/Decisiones_Tecnicas_Proyecto3.md` explica cada decisión técnica, por qué se tomó y cómo modificar el código en vivo
(agregar una sección, un botón, un filtro o una columna). La matriz `docs/MATRIZ_TRAZABILIDAD_HU_P3.md` indica en qué
sección de la interfaz está cada historia de usuario.
