# LinkCraft 8.0

Juego de supervivencia y construcción con bloques que corre en el navegador, en **un solo archivo HTML**. Antes se llamaba MiniCraft. La 5.0 cierra la evolución que empezó en MiniCraft 4.0. Los mundos, ajustes, logros y servidores de MiniCraft siguen funcionando.

## Cómo jugar

**En el navegador, sin instalar nada**

1. Abre `index.html` con Chrome, Edge, Firefox o Safari, en computadora o en celular.
   - También sirve la versión publicada: <https://brun0carp.github.io/minicraft/>.
2. Necesitas conexión la primera vez: el motor 3D (Three.js) se descarga de un CDN.
3. Elige **Jugar → Crear mundo nuevo**.

Las partidas se guardan solas en el navegador (IndexedDB), con copias de seguridad automáticas.

**Como aplicación, con su propio icono**

| Dispositivo | Cómo se instala |
|---|---|
| Android 5 o superior | Descarga [`LinkCraft.apk`](https://brun0carp.github.io/minicraft/LinkCraft.apk) y ábrelo. Necesita «Android System WebView» 85 o superior, que se actualiza gratis en Play Store |
| iPhone y iPad | Abre la versión publicada en Safari → Compartir → **Añadir a pantalla de inicio** (iOS no admite APK) |
| Windows, Linux, ChromeOS | Chrome o Edge → icono de instalar de la barra de direcciones |
| Mac | Safari → Archivo → **Añadir al Dock**, o Chrome/Edge |

Las dos formas funcionan sin conexión. Cada una guarda sus propios mundos: para pasarlos, usa **Exportar todos** e **Importar archivo** en la lista de mundos. La app de Android busca versiones nuevas del juego al abrirse con internet y las aplica la próxima vez.

**Jugar con un amigo (sin servidor aparte)**

1. Uno abre **Multijugador → Crear partida** y toca **Invitar** para mandar el código de 6 letras.
2. El otro abre **Multijugador**, escribe el código y pulsa **Unirse**. También puede abrir el enlace de la invitación.

Sirve entre la app de Android y cualquier navegador, hasta 8 jugadores. El dispositivo de quien crea la partida hace de servidor y la guarda, así que tiene que quedarse dentro del juego.

Los dispositivos se conectan directo con WebRTC. Para encontrarse usan dos servicios públicos de mensajería (HiveMQ y EMQX), por donde solo pasan avisos cifrados con el código. Algunas redes, sobre todo de datos móviles, no permiten la conexión directa: en ese caso conviene usar Wi-Fi o un servidor propio.

**Multijugador con servidor propio**

Va por WebSocket, con el servidor de la carpeta [`server`](server/README.md):

```
cd server
node server.js            # Node.js 18 o superior, sin dependencias
```

1. Abre `http://localhost:8080` (o `http://IP-de-tu-equipo:8080` desde otro dispositivo de la red).
2. Elige **Multijugador → Usar un servidor propio**.
3. Crea una sala o entra con el código de un amigo.

Para jugar por internet, opciones y comandos, mira [`server/README.md`](server/README.md).

**Controles**

| | Teclado y ratón | Pantalla táctil | Mando |
|---|---|---|---|
| Moverse / mirar | WASD + ratón | joystick + arrastrar | sticks |
| Saltar / agacharse / correr | Espacio / Mayús / Ctrl | botones Saltar y Agachar | A / B / stick izquierdo |
| Minar / usar | clic izquierdo / derecho | botones Minar y Usar | RT / LT |
| Cámara (1.ª / 3.ª persona) | V o F5 | 🎥 | Pausa → Cámara |
| Inventario, mapa, misiones | E, M, J | 🎒 🗺 📜 | Y, Select, cruceta |
| Personaje (clase y habilidades), mochila, enciclopedia | H, B, K | Pausa → … | Pausa → … |
| Habilidad de clase / zoom | C / Z (mantener) | ✦ / 🔍 | Cruceta derecha / mantener R3 |
| Chat y panel de grupo (multijugador) | T, G (Tab: lista de jugadores) | 💬 👥 | Pausa → Grupo |

Todas las teclas y botones del mando se pueden cambiar en **Ajustes → Controles** y **Ajustes → Mando**. Los botones táctiles se pueden mover desde **Ajustes → Controles**.

## Qué tiene de nuevo respecto de MiniCraft 4.0

Cada versión intermedia está detallada en el juego, en **Novedades**.

**Mundo (4.2)**
- Generador nuevo con llanos, colinas, mesetas y tres tipos de montaña.
- Ríos con valles, lagos con orilla, cascadas, islas, cavernas, barrancos y geodas.
- 7 biomas y 7 lugares nuevos, decoración natural y minerales según el bioma.

**Aldeas (4.3)**
- Los aldeanos tienen rutina diaria, buscan caminos y se refugian.
- Tienen vida social, memoria y amistad.
- Las aldeas se especializan y tienen economía con precios variables, prosperidad que hace crecer la aldea y misiones comunitarias.
- Nuevos eventos: caravana, mercader ambulante y visitante misterioso.

**Zonas de exploración (4.4)**
- Catacumbas, templo antiguo, castillo en ruinas, laboratorio, cámara secreta, islas flotantes y ciudad sumergida.
- Cofres sellados con guardianes.
- Criaturas nuevas: arpía, centinela marino y autómata.
- Materiales nuevos: aerita y perla abisal.

**Progresión del personaje (4.5)**
- Árbol de 25 habilidades en 5 ramas.
- Bonos de conjunto y armaduras nuevas.
- Accesorios, mochilas y armas legendarias.
- Mascotas con ánimo y cuidados.
- Grifo como montura voladora.

**Combate y jefes (4.6)**
- Los enemigos telegrafían sus golpes, rodean obstáculos, se avisan entre ellos y pelean cada uno a su manera.
- Golpes con impacto e indicador de daño.
- Enemigos exclusivos de cada zona.
- Tres jefes nuevos con fases, ataques avisados y recompensas únicas: Liche, Rey caído y Roc de la tormenta.

**Actividades (4.7)**
- Pesca con minijuego y peces por tipo de agua.
- 5 cultivos nuevos, regadera y abono.
- Recolección silvestre.
- Cocina con 12 platos.
- Comedero para la cría.
- Expediciones y eventos nuevos.

**Construcción y mecanismos (4.8)**
- Bloques de decoración y muebles.
- Tolva, cinta transportadora, dispensador, detector y panel de almacén.
- Puertas y trampillas de hierro y de cristal, puertas dobles y elevadores.
- Compuerta Y, biestable y reloj.
- Lámparas de color y trampas.

**Multijugador (4.9)**
- Panel de grupo y lista de jugadores con latencia.
- Invitaciones entre salas.
- Equipos con chat y cofre compartido.
- Comercio seguro entre jugadores.
- Terrenos protegidos y cofres con candado.
- Permisos por jugador.
- Misiones cooperativas y eventos de grupo.
- Mascotas sincronizadas.
- Margen de reconexión.

**Interfaz, gráficos, rendimiento y guardado (5.0)**
- Calidad gráfica **Bajo / Medio / Alto / Ultra**.
- Ajustes de partículas, detalle lejano, tamaño de la interfaz y zoom del minimapa.
- Registro de avisos.
- Estadísticas por secciones.
- Guardado comprobado y copia verificada antes de tocar partidas antiguas.
- Copia diaria y pantalla de copias por mundo.
- Papelera de mundos.
- Exportar e importar todos los mundos.

**Agua y lava que corren (5.1)**
- El agua y la lava caen formando cascadas por los bordes, por ejemplo desde un arroyo hacia una cueva, y se extienden hacia el desnivel más cercano.
- Hay niveles (el agua llega a 7 bloques; la lava a 3, o 7 en el Inframundo) y la superficie se ve en pendiente.
- Lo que corre se retira al quitar la fuente.
- Agua y lava que se tocan forman obsidiana, roca o piedra.
- Al cargar una zona, los fluidos que quedaron al borde de un hueco empiezan a correr.

**Tercera persona y texturas (5.2)**
- Cámara en tercera persona, detrás o de frente (tecla V o F5, botón 🎥 en el celular, Pausa → Cámara), sin atravesar paredes.
- Personaje propio y personalizable en Pausa → Aspecto: piel, pelo, peinado, ojos, ropa y complemento.
  - Muestra la armadura y el objeto en la mano, con animaciones.
  - Los demás jugadores lo ven en un servidor 5.2.
- Texturas de bloques con relieve.
- Criaturas, jefes y jugadores con textura «pixelada» en lugar de colores lisos.
- Cama con patas y almohada, y cofres con tapa y cerrojo en 3D.

**Criaturas y jefes rediseñados (5.3)**
- Modelos 3D nuevos, mucho más detallados, para la araña, el murciélago, las aves, el calamar y los jefes: Gólem ancestral, Dragón de las ruinas, Guardián de las profundidades, Señor de las brasas y Heraldo del vacío.
- Las animaciones y los ataques no cambian.

**Gráficos renovados (5.4)**
- Gran mejora visual: luz, sombras, reflejos y color mucho más detallados; las texturas de bloques, criaturas y agua ganan volumen y brillo con la luz del sol.
- Nuevo ajuste en Ajustes → Gráficos → Shaders, con dos niveles: Suaves (lo trae la calidad Alto) y Completos (la calidad Ultra).
- **Suaves:** luz del sol con dirección y color, agua con olas, reflejos y brillo del sol, atardeceres naranjas y violetas, resplandor de las luces, rayos de sol y curva de tono cinematográfica.
- **Completos:** además, sombras reales del sol, el mundo reflejado en el agua y vegetación que se mece con el viento.
- Necesita WebGL 2.

**Libro de aventuras (5.5)**
- El registro de misiones (J) es ahora un libro abierto de pergamino con tapa de cuero, lomo, cinta y pestañas de colores: Misiones, Completadas, Aldeas y Oficios (LB/RB con mando).
- Misiones activas en cintas con rombo de estado, barra de progreso, «¡Lista para entregar!» y ✕ para abandonar (con confirmación). Tocando una, la página derecha muestra su detalle con Seguir y Abandonar.
- Diario del aventurero: puntos de misión, encargos n/5, completadas y avance de la historia.
- Reputación por oficios (Cazador, Recolector, Artesano, Explorador y Comerciante) calculada con tus estadísticas reales, con siete rangos de Novato a Leyenda.
- Doble página en PC y teléfono horizontal; una columna en teléfono vertical.
- Corregido el nombre «…undefined» de algunas aldeas.

**Combate RPG (5.6)**
- Lanzas, hachas de batalla, martillos de guerra y dagas en ocho materiales, cada familia con su mecánica (alcance y carga, barrido y sangrado, onda de choque, golpe por la espalda y dos dagas).
- Escudos de madera, hierro, diamante y vacuita, y parada perfecta de 0,25 s.
- Combo de tres golpes con estela, pausa en los críticos y reacción de los enemigos, también en tercera persona y multijugador.
- Peso de la armadura, armaduras de infernita y vacuita, conjuntos nuevos y detalles 3D (hombreras, visera, cresta y capa).
- Clases (Vanguardia, Lancero, Pícaro y Arcanista) con habilidad en la tecla C, botón táctil ✦ o cruceta derecha del mando.
- Oficios (Herrería con calidad y gemas, Cocina, Minería y Domador), planos de forja y Enciclopedia → Saber.
- Luna carmesí, tormentas que cargan cristales y runas, y zoom (Z, 🔍 o mantener R3).

**Menús con estilo (5.7)**
- Cada menú lleva la textura de lo que representa: la mesa de fabricación es de madera con patas, el cofre tiene cerrojo, el horno brilla, los encantamientos son de obsidiana, el mapa es de pergamino, los logros de oro, la enciclopedia una estantería…
- Se puede apagar en Ajustes → Gráficos.

**OneBlock y SkyBlock (5.8)**
- Tipo de mundo al crearlo: Clásico, OneBlock (un bloque que se regenera, con nueve fases de la Pradera al Vacío, cofres y criaturas) o SkyBlock (la isla en L con su árbol y cofre, y la isla de arena).
- Brotes de árbol que caen de las hojas y crecen, y cubo de lava.
- 5.8.1: en OneBlock el bloque mágico suelta lo que corresponde (antes se caía al vacío).

**Islas de bioma en SkyBlock (5.9)**
- Lejos de la isla principal flotan islas de los 26 biomas, cada una con su suelo, árboles, plantas, mineral, un cofre con objetos del bioma y sus criaturas.

**Cuaderno del explorador (6.0)**
- La enciclopedia es un cuaderno en blanco que se llena solo con lo que consigues, miras, ves y visitas, con fecha y bioma.
- Cada entrada está dibujada a mano (lápiz y acuarela generados a partir del icono, del modelo 3D o como boceto del paisaje) y escrita en primera persona a partir de los datos del juego.
- 6.0.1: arreglado el giro de las criaturas al golpearlas; menos memoria en el celular y aviso para bajar la calidad si el navegador se cerró de golpe.

**Gente con historia (8.0)**
- **Personaje:** editor de aspecto con vista previa en 3D. Cuerpo, altura, piel, cara, 20 peinados, barba, ropa por partes, accesorios y colores, todo con piezas en relieve. Seis conjuntos guardados y botón al azar. Lo ven también los demás jugadores.
- **Aldeanos como personas:** nombre y apellido, género, edad, personalidad, pasatiempos, gustos, familia y oficio. Hay cinco oficios nuevos: panadero, pescador, bibliotecario, curandero y maestro.
- **Familia:** conversar, regalar, casarse, tener hijos que crecen y tienen su propia familia. **Pausa → Familia** muestra el árbol genealógico y las personas que conoces.
- **Aldeas de cuatro tamaños** en los mundos nuevos: chica, mediana, grande y muy grande, con municipalidad, escuela, biblioteca, posada, mercado y más.
- **Regla nueva:** «Las personas cumplen años», para que nadie envejezca si la apagas.
- En las salas, cada jugador tiene su propia familia y sus propias amistades. Los demás ven a quien te acompaña, pero dos jugadores no pueden casarse entre sí.

**Las reglas del mundo (7.3)**
- **Luz:** motor nuevo que avanza bloque a bloque, no atraviesa paredes y se recalcula solo donde hubo un cambio. La carga del terreno al moverse es más rápida.
- **Monstruos:** aparecen solo sin luz de bloque (en cuevas a cualquier hora, afuera de noche), a más de 24 bloques, en grupos pequeños y con cupo propio para las cuevas. Se puede marcar en el suelo dónde aparecen.
- **Física y plantas:** la arena y la grava caen, las hojas se secan al talar, el césped se extiende, el hielo se derrite con luz y los cultivos piden luz 9.
- **Reglas del mundo:** pantalla en la pausa con diez reglas, compartidas en las salas.
- **Circuitos:** comparador y observador.
- **Aldeanos:** cambian de oficio con un bloque de trabajo cerca, si nunca comerciaste con ellos.
- **Comandos nuevos:** `/colocar`, `/rellenar`, `/localizar`, `/efecto`, `/experiencia`, `/regla`, `/luz` y `/zonas`. La lista completa sale con `/ayuda`.
- **Ajuste nuevo:** Distancia de simulación.

**Jugar con amigos (7.2)**
- Partidas en tiempo real con un código, sin servidor aparte: el programa de `server/server.js` corre dentro del juego de quien la crea.
- Mundo nuevo o copia de uno propio, lista de partidas guardadas, reconexión automática y botón «Invitar».

**LinkCraft como aplicación (7.1)**
- APK para Android, instalación desde el navegador en el resto de los sistemas, icono propio y juego sin conexión.
- Botón «Instalar» en el menú principal, con los pasos para cada dispositivo.
- En la app de Android: pantalla completa, botón Atrás, exportar e importar archivos y servidores `ws://` de la red local.
- El código está en [`android`](android). `build.sh` compila con el SDK oficial, `firmar.py` firma con la clave del autor (que no está en el repositorio) y `prueba.mjs` prueba el resultado en un emulador.

**Todo nuevo a la vista y al oído (7.0)**
- **Criaturas:** modelos rehechos con codos, rodillas, mandíbula, orejas y párpados, y 16 materiales con relieve (pelaje, lana, tela, metal, hueso, escama…). Los jefes, la araña y el murciélago conservan su forma y estrenan materiales.
- **Animaciones:** caminata, trote y galope con articulaciones, parpadeo, aterrizaje, puntería y muerte con desplome. El personaje y su armadura también doblan brazos y piernas.
- **Primera persona:** brazo y mano con dedos, objetos con volumen y movimientos propios para picar, comer, beber, tensar el arco y cambiar de objeto.
- **Mundo:** copas frondosas, nubes con volumen, Vía Láctea, fases de la luna, auroras, mariposas, luciérnagas, hojas y brasas. Noches y dimensiones más legibles.
- **HUD y menús:** marcos de hierro, barras e iconos nuevos, reloj con cielo, lista de objetos recogidos, cartel de bioma, ranuras y guía de crafteos renovadas, y letra propia. Barras reubicadas en el celular en vertical.
- **Sonido:** efectos nuevos por material, voces por criatura, eco en cuevas, sonido bajo el agua, ambiente por lugar y quince temas de música, además de la de los jefes. Todo se genera en el navegador, en segundo plano, sin archivos de audio.
- **Multijugador:** se ve lo que cada jugador lleva en la mano.
- **Ajustes nuevos:** Volumen del ambiente, Copas de árbol frondosas, Vida ambiental y Movimiento de cámara.
- **Corregido:** un movimiento fuera de lo normal podía dejar el juego congelado.

## Funciones existentes que se mejoraron

- **Generación del mundo:** ríos, cuevas y fronteras de biomas más naturales. Los mundos anteriores conservan su terreno.
- **Aldeanos:** ya no se traban, tienen horarios y reaccionan a los peligros.
- **Comercio con aldeanos:** precios dinámicos, descuentos por amistad y encargo del día.
- **IA de los enemigos:** esquivan obstáculos, no se tiran a pozos y los arqueros apuntan adonde vas.
- **Jefes anteriores:** el Dragón, el Gólem, el Señor de las brasas y el Heraldo del vacío ahora usan todos sus ataques.
- **Agua:** antes solo rellenaba el hueco al romper un bloque a su lado; ahora corre y cae con gravedad, y la lava también (5.1).
- **Agricultura:** la tierra regada y abonada crece según el bioma.
- **Cría de animales:** el comedero los alimenta solo.
- **Monturas:** cada caballo tiene su velocidad.
- **Circuitos:** compuertas y relojes nuevos y puertas dobles.
- **Multijugador:**
  - Permisos más finos, inventario guardado en el servidor al cambiar y mejor reconexión.
  - Los mecanismos respetan el permiso de construir.
- **Calidad automática:** baja de nivel en nivel.
- **Partículas y carga de chunks:** más eficientes.
- **Avisos:** se ven también en los menús.
- **Exportar e importar:** acepta el formato nuevo y el de MiniCraft.

## Errores corregidos

- Varios jefes nunca usaban algunos de sus ataques: sus tiempos de espera no bajaban (4.6).
- Los huevos de algunas criaturas guardados en cofres e inventarios se convertían en los de otra (4.4).
- En pantallas táctiles, la barra del jefe quedaba debajo de los botones de arriba (4.6).
- La barra del minijuego de pesca tapaba la vida en celulares (4.7).
- Dos recetas chocaban entre sí: cajonera con armario y dispensador con lanzaflechas (4.8).
- En multijugador, sin permiso de construir todavía se podían usar tolvas, dispensadores y otros mecanismos (4.9).
- El efecto «Hambre» de los mutantes no existía: rompía la barra de efectos y llenaba la consola de errores (5.0).
- Los avisos que el juego daba en los menús no se veían (5.0).
- Una partida de la 5.0 podía rechazarse como «versión desconocida» al cargarla o importarla, porque el validador solo aceptaba hasta la versión 4. Se corrigió antes de publicar (5.0).

## Explicación de los cambios

- **Un solo HTML.** El juego sigue siendo un único `index.html` hecho por secciones numeradas (§1 núcleo, §2 bloques… §49 multijugador 4.9, §50 LinkCraft 5.0… §65 a §73 LinkCraft 7.0, §74 y §75 aplicación y partidas con amigos, §76 motor de luz, §77 reglas del mundo, §78 y §79 cuerpos y editor de personaje, §80 personas y familias, §81 tamaños de aldea).
  - Cada versión agrega su sección y engancha sus cambios en las funciones existentes envolviéndolas, sin reemplazar sistemas completos.
  - Así no se eliminó ninguna función anterior.
- **Compatibilidad de mundos:**
  - Los mundos creados antes de la 4.2 conservan su generador (`gen`).
  - Las aldeas de cuatro tamaños usan el generador 6. Los mundos anteriores a la 8.0 conservan sus aldeas, y sus vecinos reciben una ficha y una familia.
  - Los bloques nuevos usan identificadores a partir de 1024 y no cambian los anteriores.
  - Las partidas guardadas se migran sin perder datos: formato 5, con el número de versión del juego.
- **Seguridad del guardado:**
  - Antes de modificar una partida de una versión anterior se guarda una copia (`-v3`, `-v4`), se vuelve a leer y solo entonces se continúa.
  - Además existen el guardado anterior (`-bak`), la copia diaria (`-day`), la copia previa a cada restauración (`-restore`) y la papelera.
  - Nada se borra sin una copia comprobada.
- **Multijugador:**
  - Todo pasa por el servidor WebSocket real (`server/server.js`): el servidor valida los permisos, los terrenos, los candados, el comercio y el cofre de equipo.
  - El protocolo sigue siendo el 4. El juego detecta qué funciones anuncia el servidor y no muestra las que un servidor anterior no tiene.
- **Rendimiento:**
  - Las entidades lejanas se actualizan con menos frecuencia, según el nivel de detalle.
  - Las partículas usan una reserva de objetos.
  - La descarga de chunks es más barata.
  - Las geometrías de chunks y criaturas se liberan al descargarse; se comprobó que la memoria no crece al recorrer el mundo ni al aparecer y desaparecer cientos de criaturas.

## Archivos

- `index.html`: el juego completo.
- `server/server.js`: el servidor multijugador (Node.js, sin dependencias).
- `server/README.md`: instrucciones del servidor.
