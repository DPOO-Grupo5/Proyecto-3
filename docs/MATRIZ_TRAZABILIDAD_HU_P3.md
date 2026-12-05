# Matriz de trazabilidad: historias de usuario → código → pruebas

Proyecto 3 · Club Deportivo Séneca (DPOO) · Entrega única. La columna «Interfaz» indica la ventana y la sección de la interfaz gráfica Swing.

> **Método:** cada historia se siguió desde la interfaz gráfica (`club.interfaz`) hasta la lógica (`club.modelo` y sus subpaquetes) y se verificó con pruebas JUnit 4 en `test/club/historias`. Los métodos de prueba del banco llevan el ID de la historia (p. ej. `a06_rechazo_equipoYaInactivo`); los de torneos están en `HistoriasTorneosTest`. Corrida final: **285 pruebas, 0 fallos** (incluye `AnaliticaClubTest` para las visualizaciones) (`club.TodasLasPruebas`).

> El detalle de cada historia (redacción, criterios Dado–Cuando–Entonces, entradas y salidas, INVEST y cambios frente a la entrega anterior) está en `Historias_de_Usuario_Proyecto2.pdf`.

**Banco oficial:** 53 cumplen · 0 parciales · 0 no cumplen (de 53). **Torneos:** 12 de 12 cumplen.

| Rol | Banco (cumple / total) | Torneos (cumple / total) |
|---|---:|---:|
| Socio | 17 / 17 | 5 / 5 |
| Empleado | 6 / 6 | 2 / 2 |
| Entrenador | 10 / 10 | 0 / 0 |
| Administrador | 20 / 20 | 5 / 5 |

## Banco oficial de historias de usuario

### HU-S01 · Iniciar sesión como socio — **Cumple** (prioridad media)

- **Implementación:** SistemaClub.autenticar · Usuario.validarPassword (PBKDF2)
- **Interfaz:** VentanaLogin
- **Resultado:** Cumple. Proyecto 2: MainSocio solo admite usuarios Socio y responde «Credenciales incorrectas» para cualquier otro caso.
- **Verificación:** Hecho. Verificado en HistoriasSocioTest.
- **Casos de prueba:** autenticar() devuelve el socio con credenciales correctas; null con contraseña errada y con login inexistente.

### HU-S02 · Inscribirme en una academia individual — **Cumple** (prioridad alta)

- **Implementación:** Socio.inscribirseEnDisciplina(disciplina, nivelInicial)
- **Interfaz:** Socio › Disciplinas y ranking
- **Resultado:** Proyecto 2: el socio elige su nivel inicial (Principiante, Intermedio o Avanzado). Cumple éxito, ELO por disciplina, duplicado y nivel o disciplina inválidos.
- **Verificación:** Hecho (cambio frente a la Entrega 2: antes el nivel era siempre Principiante).
- **Casos de prueba:** Inscribe con nivel Intermedio y ELO 1000; inscripción en tenis y pádel con ELO separados; rechazo por duplicado; rechazo por nivel inválido.

### HU-S03 · Reservar una instalación — **Cumple** (prioridad media)

- **Implementación:** Socio.reservarInstalacion · Reserva.validar · DisciplinaIndividual.hayCupoSimultaneo · Cancha*.admiteJugadores
- **Interfaz:** Socio › Reservas
- **Resultado:** Cumple los cinco criterios: cupo simultáneo, capacidad por modalidad, traslape, inscripción y éxito asociado a la cuenta.
- **Verificación:** Solo pruebas.
- **Casos de prueba:** Éxito; rechazo por cupo simultáneo; pádel con 2 jugadores; tenis dobles con 3; traslape; socio no inscrito.

### HU-S04 · Programar un partido de práctica — **Cumple** (prioridad alta)

- **Implementación:** Socio.programarPartidoPractica(reserva, otros, entrenador) · PartidoPractica · Socio.tieneCompromisoEntre
- **Interfaz:** Socio › Partidos de práctica
- **Resultado:** Proyecto 2: el partido se programa sobre una reserva activa del socio, sin otro partido; los participantes son tantos socios como jugadores tenga la reserva (en dobles, dos lados de dos), distintos e inscritos en la disciplina. Niveles iguales o adyacentes, salvo si participa un entrenador (acompaña, no ocupa cupo). Se rechazan choques de agenda con otros partidos, reservas o sesiones.
- **Verificación:** Hecho.
- **Casos de prueba:** Éxito con reserva; dobles con 4; rechazo Principiante–Avanzado; excepción con entrenador; sin reserva; participante repetido; choque de agenda.

### HU-S05 · Iniciar el uso de mi reserva sin bebida caliente — **Cumple** (prioridad media)

- **Implementación:** Reserva.iniciarUso(socio, ahora) · regla de bebida caliente (30 min) solo en pádel
- **Interfaz:** Socio › Reservas (iniciar uso)
- **Resultado:** Cumple. Proyecto 2: la regla se valida al iniciar el uso de la reserva; rechaza al socio ajeno y permite tenis con bebida reciente.
- **Verificación:** Hecho. HistoriasCierreBancoTest (s05_*) e HistoriasCriteriosBancoTest.
- **Casos de prueba:** Pádel sin bebida → permite; pádel con bebida reciente → rechaza; tenis con bebida → permite.

### HU-S06 · Consultar mi ranking por disciplina — **Cumple** (prioridad media)

- **Implementación:** SistemaClub.posicionRanking · InscripcionDisciplina.getRanking
- **Interfaz:** Socio › Disciplinas y ranking
- **Resultado:** Cumple. Muestra ELO y posición por disciplina; aviso sin partidos y rechazo por disciplina no inscrita.
- **Verificación:** Hecho. HistoriasCierreBancoTest.s06_*.
- **Casos de prueba:** Posición correcta tras partidos; ELO 1000 sin partidos; rechazo por no inscrito.

### HU-S07 · Consultar mi historial de partidos de práctica — **Cumple** (prioridad alta)

- **Implementación:** Socio.historialPracticas · PartidoPractica.oponentesDe/resultadoPara
- **Interfaz:** Socio › Partidos de práctica (historial)
- **Resultado:** Proyecto 2: lista cronológica de partidos con resultado por disciplina, con fecha, oponentes, resultado («Ganó 2-1»), estadísticas y ELO actual. Rango de fechas opcional; lista vacía sin error; se rechazan una disciplina no inscrita y un rango invertido.
- **Verificación:** Hecho.
- **Casos de prueba:** Lista cronológica; lista vacía sin error; rechazo por rango invertido; rechazo por disciplina no inscrita.

### HU-S08 · Consultar mis convocatorias a entrenamiento — **Cumple** (prioridad media)

- **Implementación:** Socio.consultarConvocatorias
- **Interfaz:** Socio › Mis convocatorias
- **Resultado:** Proyecto 2: opción nueva que lista las sesiones convocadas (próximas y pasadas) con fecha, hora, duración, instalación y entrenador, y un mensaje si no hay.
- **Verificación:** Hecho.
- **Casos de prueba:** Socio convocado ve la sesión; socio sin convocatorias recibe lista vacía.

### HU-S09 · Consultar mi asistencia y evaluaciones — **Cumple** (prioridad baja)

- **Implementación:** Socio.getAsistencias · Socio.sesionesPendientesDeAsistencia
- **Interfaz:** Socio › Mi desempeño
- **Resultado:** Cumple. Las sesiones convocadas sin asistencia registrada aparecen como «pendiente».
- **Verificación:** Hecho. HistoriasConsultasBancoTest.s09_*.
- **Casos de prueba:** Sesión con asistencia; sesión sin asistencia → pendiente; sin registros.

### HU-S10 · Consultar las estadísticas de mi equipo y las mías — **Cumple** (prioridad media)

- **Implementación:** Equipo.resumenResultados (PJ, G, E, P, GF, GC) · Socio.getEstadisticas
- **Interfaz:** Socio › Mis equipos · Mi desempeño
- **Resultado:** Cumple. Resumen del equipo y estadísticas propias; sin partidos devuelve ceros. Solo se listan los equipos propios, así que el rechazo por equipo ajeno no puede ocurrir desde la consola.
- **Verificación:** Hecho. HistoriasCierreBancoTest.s10_*.
- **Casos de prueba:** Resumen correcto con victoria, empate y derrota; equipo sin partidos → ceros.

### HU-S11 · Consultar la tabla de posiciones de una competencia — **Cumple** (prioridad media)

- **Implementación:** FormatoLiga.actualizarPosiciones (desempate por enfrentamiento directo) · Grupo · PosicionEquipo
- **Interfaz:** Socio › Competencias
- **Resultado:** Cumple. El socio consulta la tabla; el empate en puntos se resuelve por enfrentamiento directo y una competencia sin resultados informa que no hay datos.
- **Verificación:** Hecho. HistoriasConsultasBancoTest.s11_*, s12_s11_*.
- **Casos de prueba:** Orden por puntos; desempate por enfrentamiento directo; tabla de grupo; competencia sin resultados.

### HU-S12 · Consultar goleadores y jugadores destacados — **Cumple** (prioridad media)

- **Implementación:** Competencia.clasificacionGoleadores · clasificacionDestacados (asistencias, puntos o aces según el deporte)
- **Interfaz:** Socio › Competencias
- **Resultado:** Cumple. Destacados por asistencias en fútbol, puntos en baloncesto y aces en voleibol; accesible también para el socio.
- **Verificación:** Hecho. HistoriasConsultasBancoTest.s12_*.
- **Casos de prueba:** Orden de goleadores; destacados por asistencias, puntos y aces; competencia sin estadísticas.

### HU-S13 · Comprar en la tienda — **Cumple** (prioridad media)

- **Implementación:** Transaccion.agregarDetalle/confirmar · validarExistencias · descontarExistencias
- **Interfaz:** Socio › Comprar en la tienda
- **Resultado:** Cumple: IVA 19 %, desglose, compra atómica que no altera el inventario si falta existencia e indica el artículo, y cantidad ≤ 0 rechazada.
- **Verificación:** Solo pruebas.
- **Casos de prueba:** Venta con IVA y descuento de inventario; rechazo total si falta un artículo (inventario intacto); cantidad 0.

### HU-S14 · Comprar en la cafetería — **Cumple** (prioridad baja)

- **Implementación:** Transaccion (rubro cafetería) · Snack (alérgenos obligatorios) · consultarAlergenos
- **Interfaz:** Socio › Comprar en la cafetería
- **Resultado:** Cumple. 8 % de impuesto al consumo, propina sugerida del 10 % modificable (incluso 0), aviso de alérgenos, snack sin alérgenos registrados rechazado y bloqueo de bebida caliente con reserva de pádel.
- **Verificación:** Hecho. HistoriasCriteriosBancoTest.s14_*, HistoriasCierreBancoTest.s14_*.
- **Casos de prueba:** Impuesto 8 % y propina 10 %; propina 0; snack sin alérgenos registrados; bebida caliente con reserva de pádel activa.

### HU-S15 · Acumular puntos de fidelidad — **Cumple** (prioridad alta)

- **Implementación:** Transaccion.calcularPuntosGenerados
- **Interfaz:** Socio › Mis compras y puntos
- **Resultado:** Proyecto 2: los puntos son el 2 % del total pagado sin propina y se truncan (antes se redondeaban).
- **Verificación:** Hecho.
- **Casos de prueba:** Total 10.990 → 219 puntos; compra rechazada → saldo sin cambio.

### HU-S16 · Redimir puntos de fidelidad — **Cumple** (prioridad alta)

- **Implementación:** Transaccion.redimirPuntos
- **Interfaz:** Socio › Comprar (puntos)
- **Resultado:** Proyecto 2: 1 punto = $1 sobre el total (antes $100), tope en el saldo y en el total, y el rechazo informa el saldo disponible. Los puntos cuentan como promoción y no se acumulan con códigos ni bonos.
- **Verificación:** Hecho. Documentar el cambio frente a la Entrega 1 (RF-TC-08).
- **Casos de prueba:** Redimir 500 puntos reduce $500; rechazo por más puntos que el saldo; rechazo por más que el total.

### HU-S17 · Usar el código de descuento de un empleado — **Cumple** (prioridad alta)

- **Implementación:** Transaccion.aplicarCodigoDescuento · TipoPromocion · Empleado.isCodigoActivo
- **Interfaz:** Socio › Comprar (código) · Mis compras y puntos
- **Resultado:** Proyecto 2: cualquier código activo de empleado da 8 % sobre el subtotal antes de impuestos, en tienda y cafetería. Se eliminó la autorización previa del empleado, que no estaba en el banco. Se rechaza un código inexistente o inactivo y la combinación con otra promoción.
- **Verificación:** Hecho.
- **Casos de prueba:** 8 % sobre el subtotal antes de impuestos; código inexistente; código con otra promoción ya aplicada; compra en cafetería.

### HU-E01 · Iniciar sesión como empleado — **Cumple** (prioridad media)

- **Implementación:** SistemaClub.autenticar
- **Interfaz:** VentanaLogin
- **Resultado:** Cumple. MainEmpleado admite entrenadores y fisioterapeutas; el menú del entrenador agrega sus opciones.
- **Verificación:** Hecho. Verificado en HistoriasEmpleadoTest.
- **Casos de prueba:** Entrenador y fisioterapeuta se autentican; rechazo con contraseña errada.

### HU-E02 · Consultar mis turnos semanales — **Cumple** (prioridad baja)

- **Implementación:** Empleado.consultarTurnos
- **Interfaz:** Empleado › Turnos y solicitudes
- **Resultado:** Cumple: día y franja de cada turno, y mensaje si no tiene turnos.
- **Verificación:** Solo pruebas.
- **Casos de prueba:** Turnos asignados listados; lista vacía.

### HU-E03 · Solicitar un cambio de turno — **Cumple** (prioridad media)

- **Implementación:** Empleado.solicitarCambioTurno · Turno.estaDentroDelHorarioDeAtencion
- **Interfaz:** Empleado › Turnos y solicitudes
- **Resultado:** Proyecto 2: horario de atención de lunes a sábado, de 05:00 a 23:00 (decisión del grupo). Valida turno propio, horario distinto del actual, dentro del horario de atención (el domingo queda fuera) y sin otra solicitud pendiente sobre el mismo turno.
- **Verificación:** Hecho.
- **Casos de prueba:** Solicitud pendiente con turno original vigente; turno ajeno; horario igual; fuera del horario; segunda solicitud pendiente.

### HU-E04 · Consultar el estado de mis solicitudes de cambio — **Cumple** (prioridad baja)

- **Implementación:** SolicitudCambioTurno.getEstado/getMotivoRechazo
- **Interfaz:** Empleado › Turnos y solicitudes
- **Resultado:** Proyecto 2: cada solicitud muestra su estado y, si fue rechazada, el motivo. Hay mensaje cuando no hay solicitudes.
- **Verificación:** Hecho.
- **Casos de prueba:** Solicitud rechazada muestra el motivo; sin solicitudes.

### HU-E05 · Sugerir un nuevo artículo o snack — **Cumple** (prioridad media)

- **Implementación:** Empleado.sugerirProducto · SugerenciaProducto (autor, descripción, motivo)
- **Interfaz:** Empleado › Sugerir productos
- **Resultado:** Cumple. La sugerencia queda pendiente con autor y descripción; rechaza descripción o nombre vacíos.
- **Verificación:** Hecho. HistoriasCierreBancoTest.e05_*.
- **Casos de prueba:** Sugerencia pendiente con autor; rechazo por nombre vacío; rechazo por descripción vacía.

### HU-E06 · Comprar con mi código de empleado — **Cumple** (prioridad alta)

- **Implementación:** Transaccion.aplicarCodigoDescuento
- **Interfaz:** Empleado › Comprar en la tienda / cafetería
- **Resultado:** Proyecto 2: código propio → 15 %; código de otro empleado → 8 %; inexistente → rechazo. Los empleados ya pueden comprar en la cafetería. La compra genera puntos.
- **Verificación:** Hecho.
- **Casos de prueba:** Código propio 15 %; código ajeno 8 %; código inexistente; compra en cafetería.

### HU-T01 · Planear una sesión de entrenamiento — **Cumple** (prioridad alta)

- **Implementación:** Entrenador.planearSesionEquipo/planearSesionAcademia
- **Interfaz:** Empleado (entrenador) › Sesiones de entrenamiento
- **Resultado:** Proyecto 2: sesión de equipo en cancha de conjunto (convoca a cada jugador activo) o de academia en una instalación de la disciplina (uno o varios inscritos). Se rechazan ocupación, incompatibilidad, convocados ajenos, duración ≤ 0, fecha pasada y traslape con otra sesión del mismo entrenador.
- **Verificación:** Hecho.
- **Casos de prueba:** Sesión de equipo con convocatoria por jugador; instalación incompatible; fecha pasada; traslape propio; convocado ajeno.

### HU-T02 · Registrar la asistencia de los convocados — **Cumple** (prioridad media)

- **Implementación:** Entrenador.registrarAsistencia · SesionEntrenamiento.haFinalizado
- **Interfaz:** Empleado (entrenador) › Sesiones de entrenamiento
- **Resultado:** Proyecto 2: solo en sesiones propias ya finalizadas; valida convocado y estado.
- **Verificación:** Hecho.
- **Casos de prueba:** Sesión finalizada OK; sesión futura rechazada; no convocado; estado inválido; sesión de otro entrenador.

### HU-T03 · Registrar una evaluación de desempeño — **Cumple** (prioridad media)

- **Implementación:** Entrenador.evaluar · Asistencia.evaluar
- **Interfaz:** Empleado (entrenador) › Sesiones de entrenamiento
- **Resultado:** Proyecto 2: nota entera de 1 a 5 con comentario, opcional. Se puede dar al registrar la asistencia o después; se rechaza para quien faltó o no tiene asistencia.
- **Verificación:** Hecho.
- **Casos de prueba:** Nota 4 a quien asistió; nota 0 y 6 rechazadas; evaluar a quien faltó → rechazo.

### HU-T04 · Programar un partido interno — **Cumple** (prioridad alta)

- **Implementación:** Entrenador.programarPartidoInterno · PartidoInterno.programar
- **Interfaz:** Empleado (entrenador) › Partidos de equipos
- **Resultado:** Proyecto 2: programar es un paso propio (fecha futura, equipos distintos del mismo deporte y categoría). Si falta el mínimo de habilitados, el mensaje indica el equipo y cuántos faltan.
- **Verificación:** Hecho.
- **Casos de prueba:** Programar OK; categorías distintas; mismo equipo; fecha pasada; equipo con habilitados insuficientes (mensaje con faltantes).

### HU-T05 · Definir la alineación de un partido — **Cumple** (prioridad alta)

- **Implementación:** PartidoInterno.definirAlineacion · PartidoCompetencia.definirAlineacion
- **Interfaz:** Empleado (entrenador) › Partidos de equipos
- **Resultado:** Proyecto 2: alineación por equipo con jugadores activos y sin suspensión (el mensaje informa la suspensión); en partidos oficiales, además, de la nómina. Una amarilla sola no impide jugar; cumplida la suspensión, el jugador vuelve a ser alineable.
- **Verificación:** Hecho.
- **Casos de prueba:** Alinear habilitados; jugador con una amarilla OK; suspendido rechazado; jugador ajeno o fuera de nómina rechazado; suspensión ya cumplida OK.

### HU-T06 · Registrar el resultado de un partido interno — **Cumple** (prioridad alta)

- **Implementación:** Entrenador.registrarResultadoInterno · PartidoInterno.registrarResultado
- **Interfaz:** Empleado (entrenador) › Partidos de equipos
- **Resultado:** Proyecto 2: solo el entrenador que programó el partido, una vez disputado, con las dos alineaciones y sin resultado previo. Valida empates en baloncesto y voleibol, sets de voleibol y negativos. Todo se valida antes de modificar el estado.
- **Verificación:** Hecho.
- **Casos de prueba:** Resultado válido finaliza el partido; empate en baloncesto; voleibol 3-3; partido de otro entrenador; doble registro.

### HU-T07 · Registrar las estadísticas individuales de un partido — **Cumple** (prioridad media)

- **Implementación:** PartidoInterno.validarEstadistica · PartidoCompetencia.agregarEstadistica
- **Interfaz:** Empleado (entrenador) › Partidos de equipos
- **Resultado:** Proyecto 2: estadísticas solo para jugadores alineados, del tipo del deporte y no negativas (también en partidos oficiales).
- **Verificación:** Hecho.
- **Casos de prueba:** Estadísticas de fútbol en partido de fútbol; estadística de otro deporte; valor negativo; jugador no alineado.

### HU-T08 · Registrar las tarjetas de un partido de fútbol — **Cumple** (prioridad media)

- **Implementación:** PartidoInterno/PartidoCompetencia.registrarSancionDisciplinaria · Sancion
- **Interfaz:** Empleado (entrenador) › Partidos de equipos
- **Resultado:** Roja → suspensión; dos amarillas en un partido interno → suspensión; amarillas acumuladas en competencia → suspensión; una sola amarilla → sin sanción. Proyecto 2: rechaza tarjetas a jugadores no alineados.
- **Verificación:** Hecho.
- **Casos de prueba:** Roja → suspendido; 2 amarillas interno → suspendido; 1+1 amarillas en competencia → suspendido; 1 amarilla → sin sanción.

### HU-T09 · Registrar el resultado de un partido oficial — **Cumple** (prioridad alta)

- **Implementación:** Entrenador.registrarResultadoOficial · PartidoCompetencia.registrarMarcador
- **Interfaz:** Empleado (entrenador) › Partidos de equipos
- **Resultado:** Proyecto 2: solo el entrenador responsable registra el resultado, y solo sobre un partido programado. Cumple 3/1/0 en fútbol, prohibición de empates en baloncesto y voleibol, negativos y doble registro.
- **Verificación:** Hecho.
- **Casos de prueba:** Victoria suma 3; empate en fútbol 1 y 1; empate en baloncesto rechazado; entrenador no responsable rechazado.

### HU-T10 · Registrar resultado y estadísticas de partido de práctica — **Cumple** (prioridad alta)

- **Implementación:** Entrenador.registrarResultadoPractica · PartidoPractica.registrarResultado
- **Interfaz:** Empleado (entrenador) › Resultado de práctica
- **Resultado:** Proyecto 2: lo registra un entrenador (antes, el socio). Valida el marcador por disciplina (tenis y pádel al mejor de 3, tenis de mesa al mejor de 5), los sets iguales entre compañeros de dobles y el tipo de estadística. Actualiza el ELO de cada participante frente al promedio del lado rival.
- **Verificación:** Hecho.
- **Casos de prueba:** ELO actualizado al ganador y al perdedor; doble registro; marcador 2-2; estadística de otra disciplina.

### HU-A01 · Iniciar sesión como administrador — **Cumple** (prioridad media)

- **Implementación:** SistemaClub.autenticar
- **Interfaz:** VentanaLogin
- **Resultado:** Cumple. MainAdministrador solo admite administradores.
- **Verificación:** Hecho. Verificado en HistoriasAdministradorTest.
- **Casos de prueba:** Autenticación correcta; rechazo genérico.

### HU-A02 · Registrar un socio — **Cumple** (prioridad media)

- **Implementación:** SistemaClub.registrarUsuario · Socio.documento (obligatorio y único)
- **Interfaz:** Administrador › Usuarios
- **Resultado:** Cumple. Proyecto 2: se agregó el documento del socio; se rechaza el repetido o faltante y los datos de demostración lo incluyen.
- **Verificación:** Hecho. HistoriasCierreBancoTest.a02_*.
- **Casos de prueba:** Registro OK; login repetido; documento repetido; fecha futura.

### HU-A03 · Crear un equipo — **Cumple** (prioridad media)

- **Implementación:** Administrador.crearEquipo · SistemaClub.registrarEquipo
- **Interfaz:** Administrador › Equipos
- **Resultado:** Cumple. Duplicado por nombre + deporte + categoría; cupo menor al mínimo del deporte, cero o negativo rechazado; el equipo queda activo y sin jugadores.
- **Verificación:** Hecho. HistoriasCierreBancoTest.a03_*, HistoriasCriteriosBancoTest.a03_*.
- **Casos de prueba:** Equipo creado activo y vacío; duplicado; cupo 0; cupo menor que el mínimo.

### HU-A04 · Inscribir a un socio en un equipo — **Cumple** (prioridad media)

- **Implementación:** Equipo.inscribirJugador
- **Interfaz:** Administrador › Equipos
- **Resultado:** Cumple: edad por categoría, equipo repetido en el deporte, camiseta, cupo, equipo inactivo y posición.
- **Verificación:** Solo pruebas.
- **Casos de prueba:** Éxito; edad 20 en Sub-15; segundo equipo del mismo deporte; camiseta repetida; equipo lleno; posición inválida.

### HU-A05 · Dar de baja a un jugador — **Cumple** (prioridad alta)

- **Implementación:** Administrador.darDeBajaJugador · Equipo.retirarJugador · Competencia.isEnCurso
- **Interfaz:** Administrador › Equipos
- **Resultado:** Proyecto 2: opción nueva en el menú. Libera cupo y camiseta y conserva el historial; se rechaza a un jugador en la nómina de una competencia en curso o ya dado de baja.
- **Verificación:** Hecho.
- **Casos de prueba:** Baja libera cupo y camiseta y conserva historial; jugador en nómina de competencia en curso; baja repetida.

### HU-A06 · Dar de baja un equipo — **Cumple** (prioridad media)

- **Implementación:** Administrador.darDeBajaEquipo(equipo, sistema) · Equipo.darDeBaja
- **Interfaz:** Administrador › Equipos
- **Resultado:** Cumple. Libera a los integrantes y conserva el historial; rechaza un equipo ya inactivo, con partido pendiente o en competencia en curso.
- **Verificación:** Hecho. HistoriasCierreBancoTest.a06_*, HistoriasCriteriosBancoTest.a06_*.
- **Casos de prueba:** Baja OK libera integrantes; equipo con partido programado; equipo inactivo.

### HU-A07 · Consultar el estado del inventario — **Cumple** (prioridad baja)

- **Implementación:** Administrador.estadoInventario(sistema, ubicacionFiltro)
- **Interfaz:** Administrador › Inventario y sugerencias
- **Resultado:** Cumple. Total por artículo y existencias por ubicación, con filtro; una ubicación inexistente se rechaza.
- **Verificación:** Hecho. HistoriasCierreBancoTest.a07_*.
- **Casos de prueba:** Totales correctos; filtro por ubicación; ubicación inexistente.

### HU-A08 · Mover artículos entre ubicaciones — **Cumple** (prioridad media)

- **Implementación:** Administrador.moverInventario
- **Interfaz:** Administrador › Inventario y sugerencias
- **Resultado:** Cumple. Rechaza destino inexistente, origen igual al destino, cantidad no positiva y existencia insuficiente (indicando la disponible).
- **Verificación:** Hecho. HistoriasCierreBancoTest.a08_*.
- **Casos de prueba:** Movimiento OK; cantidad mayor que la existencia (sin cambios); origen = destino; ubicación inexistente.

### HU-A09 · Reabastecer la tienda — **Cumple** (prioridad media)

- **Implementación:** Administrador.reabastecer
- **Interfaz:** Administrador › Inventario y sugerencias
- **Resultado:** Cumple. Rechaza cantidad no positiva y ubicación inexistente.
- **Verificación:** Hecho. HistoriasCierreBancoTest.a09_*.
- **Casos de prueba:** Aumenta la existencia; cantidad 0; ubicación inexistente.

### HU-A10 · Aprobar o rechazar sugerencias — **Cumple** (prioridad media)

- **Implementación:** Administrador.resolverSugerencia · rechazarSugerencia(motivo)
- **Interfaz:** Administrador › Inventario y sugerencias
- **Resultado:** Cumple. Aprobar agrega el producto al catálogo con cantidad 0; el rechazo exige motivo, el empleado lo ve y no se resuelve dos veces.
- **Verificación:** Hecho. HistoriasCierreBancoTest.a10_*, HistoriasCriteriosBancoTest.a10_*.
- **Casos de prueba:** Aprobación entra al catálogo; rechazo con motivo; rechazo sin motivo; sugerencia ya resuelta.

### HU-A11 · Programar los turnos semanales — **Cumple** (prioridad alta)

- **Implementación:** ProgramacionSemanal.asignar/quitar/bloquesSinCobertura/publicar · Administrador.publicarProgramacion
- **Interfaz:** Administrador › Turnos
- **Resultado:** Proyecto 2: nueva clase ProgramacionSemanal, un borrador que parte de los turnos vigentes. Al publicar exige 2 entrenadores y 1 fisioterapeuta en todo instante de lunes a sábado, de 05:00 a 23:00; si falla, indica los bloques sin cobertura y no cambia ningún turno. Rechaza traslapes y turnos fuera del horario. Reemplaza la opción «Asignar turno», que no validaba la cobertura.
- **Verificación:** Hecho.
- **Casos de prueba:** Programación con cobertura OK; bloque sin fisioterapeuta rechazado con el bloque; traslape.

### HU-A12 · Resolver solicitudes de cambio de turno — **Cumple** (prioridad baja)

- **Implementación:** Administrador.resolverCambioTurno(solicitud, empleados, aprobar, motivo) · SolicitudCambioTurno.rechazar(motivo)
- **Interfaz:** Administrador › Turnos
- **Resultado:** Proyecto 2: la cobertura, la actualización de turnos y el rechazo de solicitudes ya resueltas ya cumplían. Ahora el rechazo por cobertura guarda el motivo, el rechazo manual exige motivo y el empleado lo ve (E04).
- **Verificación:** Hecho.
- **Casos de prueba:** Aprobación actualiza turnos; rechazo por cobertura con motivo y turnos intactos; solicitud ya resuelta.

### HU-A13 · Consultar el historial de reservas, partidos y sesiones — **Cumple** (prioridad media)

- **Implementación:** Administrador.historialReservas/Sesiones/PartidosInternos/PartidosCompetencia/Practicas (rango y filtros)
- **Interfaz:** Administrador › Pagos y reportes
- **Resultado:** Cumple. Rango de fechas con filtros por socio, entrenador o disciplina; incluye partidos de práctica; rango invertido rechazado y periodo vacío informado.
- **Verificación:** Hecho. HistoriasCierreBancoTest.a13_*, HistoriasConsultasBancoTest.a13_*.
- **Casos de prueba:** Reservas en el rango; filtro por socio; periodo vacío; rango invertido.

### HU-A14 · Consultar reportes de ventas — **Cumple** (prioridad media)

- **Implementación:** Administrador.reporteVentasDetallado (número de ventas, neto, IVA, impuesto al consumo, propinas)
- **Interfaz:** Administrador › Pagos y reportes
- **Resultado:** Cumple. Desglose por rubro y periodo; incluye mensualidades; rubro o periodo inválido rechazado y mensaje sin datos.
- **Verificación:** Hecho. HistoriasCierreBancoTest.a14_*, HistoriasConsultasBancoTest.a14_*.
- **Casos de prueba:** Desglose correcto de tienda; periodo sin ventas; periodo inválido.

### HU-A15 · Consultar reportes deportivos — **Cumple** (prioridad media)

- **Implementación:** Administrador.reporteDeportivo(sistema, desde, hasta) · InscripcionDisciplina.historialRanking
- **Interfaz:** Administrador › Pagos y reportes
- **Resultado:** Cumple. Reporte por periodo con la evolución del ELO; el historial guarda una entrada por cambio.
- **Verificación:** Hecho. HistoriasCierreBancoTest.a15_*, HistoriasConsultasBancoTest.a15_*.
- **Casos de prueba:** Evolución de ELO tras dos partidos; periodo sin datos.

### HU-A16 · Registrar el pago de una mensualidad — **Cumple** (prioridad alta)

- **Implementación:** PagoMensualidad · SistemaClub.registrarPagoMensualidad · Administrador.registrarPagoMensualidad
- **Interfaz:** Administrador › Pagos y reportes
- **Resultado:** Proyecto 2: nueva clase PagoMensualidad (rubro mensualidades). Rechaza mes duplicado, valor ≤ 0 y socio inexistente. El reporte de ventas (A14) los incluye en el rubro «mensualidad».
- **Verificación:** Hecho.
- **Casos de prueba:** Pago registrado; mes duplicado; valor 0; socio inexistente.

### HU-A17 · Registrar una competencia — **Cumple** (prioridad media)

- **Implementación:** Administrador.crearCompetencia · SistemaClub.registrarCompetencia
- **Interfaz:** Administrador › Gestión de competencias
- **Resultado:** Cumple: datos obligatorios, formato liga o grupos y duplicado por nombre + temporada.
- **Verificación:** Solo pruebas.
- **Casos de prueba:** Creación OK; nombre y temporada duplicados; dato faltante.

### HU-A18 · Inscribir un equipo en una competencia — **Cumple** (prioridad media)

- **Implementación:** Competencia.agregarEquipo · registrarNomina · InscripcionCompetencia.registrarEn
- **Interfaz:** Administrador › Gestión de competencias
- **Resultado:** Cumple. Equipo y nómina se inscriben juntos; el mínimo descuenta suspendidos e indica cuántos faltan; rechaza categoría, deporte, duplicado y nómina ajena.
- **Verificación:** Hecho. HistoriasConsultasBancoTest.a18_*.
- **Casos de prueba:** Inscripción OK; otra categoría; nómina con suspendidos bajo el mínimo (mensaje con faltantes); nómina ajena; duplicado.

### HU-A19 · Programar un partido oficial — **Cumple** (prioridad alta)

- **Implementación:** PartidoCompetencia.programar · Administrador.programarPartidoOficial
- **Interfaz:** Administrador › Gestión de competencias
- **Resultado:** Proyecto 2 (decisión del grupo): el calendario sigue generándose automáticamente, pero cada partido queda «propuesto» hasta que el administrador le da el visto bueno con fecha, escenario y entrenador responsable. La institución rival es el otro equipo del partido. Se rechazan datos faltantes y partidos sin competencia o con equipos no inscritos.
- **Verificación:** Hecho.
- **Casos de prueba:** Programación OK; equipo no inscrito; falta rival, escenario o entrenador.

### HU-A20 · Restricción de uso personal del administrador — **Cumple** (prioridad baja)

- **Implementación:** Por diseño: Administrador no es Socio y no tiene reservarInstalacion ni participación en partidos
- **Interfaz:** Sin opciones de reserva en VentanaAdministrador
- **Resultado:** Cumple por construcción de tipos. Hay que documentarlo como decisión de diseño.
- **Verificación:** Documentar y probar.
- **Casos de prueba:** El administrador no puede ser participante ni responsable de una reserva (no compila o lanza excepción, según el diseño).

## Historias nuevas de torneos internos

### HU-TOR-A01 · Crear un torneo interno — **Cumple** (prioridad alta)

- **Implementación:** TorneoInterno (2 constructores) · SistemaClub.registrarTorneoInterno
- **Interfaz:** Administrador › Torneos internos
- **Resultado:** Recreativo o competitivo; conjunto, individual o dobles; varios simultáneos.
- **Verificación:** Hecho. HistoriasTorneosTest (creación).
- **Casos de prueba:** elAdministradorCreaTorneos…, unTorneoCompetitivoExigeTarifaPositiva, unTorneoNecesitaAlMenosDosCupos, noSeRegistranDosTorneosConElMismoNombreYFecha

### HU-TOR-A02 · Inscribir y retirar participantes externos o universitarios — **Cumple** (prioridad alta)

- **Implementación:** TorneoInterno.inscribirExternos · inscribirEquipo · retirar
- **Interfaz:** Administrador › Torneos internos
- **Resultado:** Nombre y afiliación; nómina mínima en conjunto; un integrante en individual; nombre no repetido. Retiro antes del inicio (opción 8, agregada en el cierre).
- **Verificación:** Hecho. HistoriasTorneosTest (externos y retiro).
- **Casos de prueba:** unEstudianteOExternoSeInscribePorNombreYAfiliacion, unEquipoExternoNecesitaLaNominaMinimaDelDeporte, noSeRepiteElNombreDeUnaInscripcionExterna

### HU-TOR-A03 · Iniciar un torneo — **Cumple** (prioridad alta)

- **Implementación:** TorneoInterno.iniciar · recalcularCupos(true)
- **Interfaz:** Administrador › Torneos internos
- **Resultado:** No antes de la fecha ni con menos de dos inscritos; libera cupos preferenciales vacíos y cierra inscripciones y retiros.
- **Verificación:** Hecho. HistoriasTorneosTest (inicio).
- **Casos de prueba:** unTorneoNoIniciaAntesDeSuFecha, unTorneoNoIniciaConMenosDeDosInscritos, alIniciarElTorneoPasaAEnCurso…

### HU-TOR-A04 · Programar encuentros y registrar resultados — **Cumple** (prioridad alta)

- **Implementación:** TorneoInterno.programarEncuentro · registrarResultado · EncuentroTorneo
- **Interfaz:** Administrador › Torneos internos
- **Resultado:** Solo en curso; dos participantes distintos con escenario; sin choques de hora; sin empate en individual; un solo resultado.
- **Verificación:** Hecho. HistoriasTorneosTest (encuentros).
- **Casos de prueba:** elAdministradorProgramaYRegistraLosEncuentros, unParticipanteNoTieneDosEncuentrosALaMismaHora, unEncuentroIndividualNoPuedeTerminarEmpatado

### HU-TOR-A05 · Finalizar un torneo y entregar premio o bono — **Cumple** (prioridad alta)

- **Implementación:** TorneoInterno.finalizar · entregarBono · entregarPremio
- **Interfaz:** Administrador › Torneos internos
- **Resultado:** Sin encuentros pendientes y con todos los inscritos en el orden final; recreativo entrega bono a los socios ganadores; competitivo entrega el total recaudado al mejor ubicado no empleado.
- **Verificación:** Hecho. HistoriasTorneosTest (cierre y premios).
- **Casos de prueba:** elGanadorDeUnRecreativoRecibeUnBonoYNadieMas, elPremioDeUnCompetitivoEsElTotalRecaudadoYLoRecibeElGanador, unEmpleadoNoRecibeElPremioEnEfectivo…

### HU-TOR-S01 · Inscribirme o inscribir a mi equipo en un torneo — **Cumple** (prioridad alta)

- **Implementación:** TorneoInterno.inscribirSocio · inscribirEquipo
- **Interfaz:** Socio › Torneos internos
- **Resultado:** Equipo de deporte y categoría correctos con nómina mínima; nivel igual al del torneo; pareja obligatoria y distinta en dobles; sin duplicados; lista de espera si no hay cupo.
- **Verificación:** Hecho. HistoriasTorneosTest (inscripción).
- **Casos de prueba:** unSocioSeInscribeEnUnTorneoIndividualConElPuntajeDeSuRanking, enDoblesSeInscribeUnaParejaQueOcupaUnSoloCupo, sinCuposLibresLaInscripcionQuedaEnListaDeEspera

### HU-TOR-S02 · Retirarme de un torneo antes de que inicie — **Cumple** (prioridad alta)

- **Implementación:** TorneoInterno.retirar · recalcularCupos
- **Interfaz:** Socio › Torneos internos
- **Resultado:** Libera el cupo, promueve la lista de espera y conserva el historial; no se retira dos veces ni después del inicio.
- **Verificación:** Hecho. HistoriasTorneosTest (retiro).
- **Casos de prueba:** alRetirarseSeLiberaElCupoYSeConservaElHistorial, siSeRetiraAlguien…ListaDeEsperaTomaElCupo

### HU-TOR-S03 · Obtener un cupo preferencial por mi ranking — **Cumple** (prioridad media)

- **Implementación:** TorneoInterno.getCuposPreferenciales · recalcularCupos · InscripcionTorneo.isPrioritaria
- **Interfaz:** Socio › Torneos internos
- **Resultado:** 20 % de los cupos, redondeado hacia arriba, para los mejores puntajes; si no se llenan, se liberan al iniciar.
- **Verificación:** Hecho. HistoriasTorneosTest (cupos preferenciales).
- **Casos de prueba:** seReservaElVeintePorCiento…, elMejorRankingQueLlegaTardeConservaElCupoPreferencial

### HU-TOR-S04 · Consultar el estado y el historial de un torneo — **Cumple** (prioridad media)

- **Implementación:** TorneoInterno.getEstado · historialDetallado
- **Interfaz:** Socio › Torneos internos (y empleado, administrador)
- **Resultado:** Disponible en cualquier estado: participantes, retiros, encuentros, posiciones y premios.
- **Verificación:** Hecho. HistoriasTorneosTest (historial).
- **Casos de prueba:** elEstadoYElHistorialSePuedenConsultarEnCualquierMomento, elHistorialIncluyeElRetiroYElPremioEnEfectivo

### HU-TOR-S05 · Usar mi bono de torneo en una compra — **Cumple** (prioridad alta)

- **Implementación:** Socio.getSaldoBonosTorneo · Transaccion (TipoPromocion.BONO_TORNEO)
- **Interfaz:** Socio › Comprar (bono de torneo)
- **Resultado:** Tienda o cafetería; no supera el saldo ni el total; no se acumula con códigos ni puntos; se usa en varias compras.
- **Verificación:** Hecho. HistoriasTorneosTest (bono).
- **Casos de prueba:** elSocioGuardaElBonoYLoUsaEnUnaCompraFutura, elBonoNoSeAcumulaConOtrosDescuentos, unBonoGanadoEnUnTorneoSeUsaDeExtremoAExtremo

### HU-TOR-E01 · Inscribirme en un torneo individual como empleado — **Cumple** (prioridad alta)

- **Implementación:** TorneoInterno.inscribirEmpleado · Turno
- **Interfaz:** Empleado › Torneos internos
- **Resultado:** Solo torneos individuales o de dobles y sin turno el día del torneo; gratis en competitivos; sin premio en efectivo.
- **Verificación:** Hecho. HistoriasTorneosTest (empleados).
- **Casos de prueba:** unEmpleadoSinTurnoEseDiaSeInscribeGratis…, unEmpleadoDeTurnoElDiaDelTorneoNoPuedeInscribirse, losEmpleadosNoSeInscribenEnTorneosDeConjunto

### HU-TOR-E02 · Retirarme de un torneo como empleado — **Cumple** (prioridad media)

- **Implementación:** TorneoInterno.retirar
- **Interfaz:** Empleado › Torneos internos
- **Resultado:** Mismo retiro que el socio, antes de que el torneo inicie.
- **Verificación:** Hecho. HistoriasTorneosTest (retiro).
- **Casos de prueba:** alRetirarseSeLiberaElCupo…, unaInscripcionNoSePuedeRetirarDosVeces
