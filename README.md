# Pokémon TCG Pocket — Versión Java

![Java 21](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/UI-Java%20Swing-blue)
![JUnit 5](https://img.shields.io/badge/Tests-JUnit%205-25A162?logo=junit5&logoColor=white)
![CI](https://github.com/Herreron/PokemonTCG-Java-Version/actions/workflows/ci.yml/badge.svg)

Simulación para **dos jugadores** (en el mismo computador) del juego de cartas **Pokémon TCG Pocket** (*Genetic Apex*), desarrollada en **Java 21** sin librerías externas en tiempo de ejecución. Incluye interfaz gráfica en **Java Swing**, modo **consola** opcional, sistema completo de evolución, **persistencia** en texto plano con validación estricta, **tutorial** interactivo, audio por canales, **pruebas unitarias (JUnit 5)** e integración continua con **GitHub Actions**.

Cada jugador arma su campo, adjunta energías, evoluciona y ataca con sus Pokémon intentando ser el primero en conseguir **3 puntos de premio**, dejar al rival sin Pokémon en juego o agotar su mazo.

---

## Capturas

| Menú principal | Selección de jugador | Tablero de batalla |
| :---: | :---: | :---: |
| ![Menú principal](capturas/menu_principal.png) | ![Selección de jugador](capturas/seleccion_jugador.png) | ![Tablero de juego](capturas/tablero.png) |

---

## Características destacadas

- **Arquitectura MVC estricta:** el modelo no depende de Swing, AWT, `System.out`, `Scanner` ni de rutas de imágenes o audios.
- **Doble interfaz intercambiable:** `GuiView` (Swing) y `ConsoleView` (terminal) implementan la misma interfaz `GameView` sobre el mismo `GameController`.
- **25 Pokémon + 5 cartas de entrenador/objeto:** 4 mazos temáticos (`Fuego`, `Agua`, `Eléctrico` y `Psíquico`) de 20 cartas con reglas de validación, mulligan automático, debilidades (+20) y evoluciones Fase 1 / Fase 2.
- **Persistencia robusta:** guardado y carga de múltiples partidas (`data/*.txt`) y mazos por jugador (`data/mazos.csv`), validando formato, rangos numéricos, elegibilidad de evolución y nombres de archivo.
- **Experiencia de usuario en Swing puro:** pantalla completa con escalado dinámico (`ScaleManager`), temas de Poké Ball (`ThemeManager`), fondos de batalla intercambiables compatibles con JAR (`BattleBackgroundManager`), audio independiente para música/gritos/master (`AudioManager`), animación de moneda y tutorial interactivo.
- **Calidad e ingeniería:** build estándar con **Maven**, suite de **JUnit 5** (reglas de negocio, persistencia e integridad de recursos multimedia) y pipeline de **GitHub Actions**.

---

## Arquitectura MVC

```mermaid
flowchart LR
    App["App (main)"] -->|instancia| View["GameView (GuiView / ConsoleView)"]
    App -->|inyecta vista| Controller["GameController"]
    View -->|eventos del usuario| Controller
    Controller -->|actualiza estado / mensajes| View
    Controller -->|reglas y acciones| Model["Modelo (Game, Player, Deck, Hand, Cards)"]
    Controller -->|guardar / cargar| Persistence["Persistencia (GameRepository, DeckRepository)"]
    Persistence -->|lee / escribe .txt y .csv| Files[("data/")]
    View -->|resuelve sprites y audios| Media["PokemonMediaCatalog / ResourceManager"]
```

- **Modelo (`model.battlesystem`, `model.cards`, `model.persistence`):** contiene las reglas, cartas, estructuras de datos, excepciones propias y repositorios de texto. Totalmente desacoplado de la interfaz y de los recursos multimedia.
- **Vista (`view`, `view.console`, `view.panels`, `view.dialogs`, `view.components`, `view.data`):** ambas vistas (`GuiView` y `ConsoleView`) implementan `GameView`. Los sprites y gritos se resuelven únicamente en la capa de vista mediante `PokemonMediaCatalog` y `ResourceManager`.
- **Controlador (`controller.GameController`):** único intermediario que recibe intenciones de `GameView`, invoca al modelo/persistencia, captura las excepciones de dominio y ordena refrescar la vista.

---

## Requisitos

- **Java 21** (JDK). Verifica con `java -version`.
- No necesitas instalar Maven globalmente: el proyecto incluye **Maven Wrapper** (`./mvnw` en Linux/macOS, `mvnw.cmd` en Windows).

---

## Cómo compilar y ejecutar

1. Clona el repositorio y entra en la carpeta del proyecto:

   ```bash
   git clone https://github.com/Herreron/PokemonTCG-Java-Version.git
   cd PokemonTCG-Java-Version
   ```

2. Compila, ejecuta los tests y genera el JAR ejecutable:

   - **Linux / macOS:**
     ```bash
     ./mvnw package
     ```
   - **Windows:**
     ```powershell
     mvnw.cmd package
     ```

3. Ejecuta el juego:

   - **Interfaz gráfica (por defecto):**
     ```bash
     java -jar target/pokemon-tcg-java-1.0.0.jar
     ```
   - **Modo consola:**
     ```bash
     java -jar target/pokemon-tcg-java-1.0.0.jar --console
     ```
   - **Elegir modo al iniciar:**
     ```bash
     java -jar target/pokemon-tcg-java-1.0.0.jar --menu
     ```
   - **Ver ayuda de argumentos:**
     ```bash
     java -jar target/pokemon-tcg-java-1.0.0.jar --help
     ```

### Configuraciones y extras en la GUI

- En el botón de **configuración** (engranaje, esquina superior derecha) puedes activar **Pantalla completa**, cambiar el **tema** de las barras (Poké Ball, Super Ball, Ultra Ball, Master Ball) y ajustar el volumen de **Música**, **Gritos** y **Master**.
- En **Configuraciones → Imagen → Fondo de batalla** puedes cambiar el escenario del tablero en caliente. Las imágenes compatibles añadidas a `src/main/resources/images/backgrounds` se detectan automáticamente (incluso empaquetadas en un JAR).
- En el menú principal puedes pulsar las **tres Poké Balls** para revelar a Bulbasaur, Charmander y Squirtle en posiciones aleatorias y escuchar sus gritos.
- El botón **Tutorial** guía a ambos jugadores durante la preparación y cada acción de la partida.

---

## Pruebas unitarias e Integración Continua

Para ejecutar toda la suite de tests:

```bash
./mvnw test
```

La suite en `src/test/java/` cubre:

- **`TypeAndPokemonCardTest`:** tabla de debilidades (+20), daño, límites de curación, puntos de premio (`ex`), linajes de evolución y contrato de cartas `Activable`.
- **`DeckAndFactoryTest`:** validez de los 4 mazos temáticos, instancias independientes en memoria, rechazo de mazos inválidos (tamaño, copias, básicos mínimos), mulligan y reconstrucción desde nombres.
- **`BattleFlowTest`:** restricciones de ataque en turno 1, energía de zona por turno, reglas y preservación de daño/energía al evolucionar, retirada + Turbo Velocidad, límite de 1 soporte por turno y las **3 condiciones de victoria**.
- **`PersistenceTest`:** round-trip completo de `GameRepository`, prevención de *path traversal*, detección de archivos faltantes o corruptos y actualización sin duplicados en `DeckRepository`.
- **`MediaResourcesIntegrityTest`:** comprueba que las imágenes y archivos `.wav` de los 25 Pokémon, objetos, entrenadores, fondos y soundtracks existan y puedan decodificarse con `javax.sound.sampled.AudioSystem`.

Cada *push* o *pull request* hacia `main` y `develop` ejecuta automáticamente `./mvnw -B test package` mediante `.github/workflows/ci.yml`.

---

## Guardar y cargar

- **Partida:** en la GUI usa **Guardar partida** (barra inferior del tablero); en consola, la opción **8. Guardar partida**. Sugiere `Jugador1_vs_Jugador2`, valida el nombre para evitar rutas inválidas y pide confirmación antes de sobrescribir. Se restaura en el mismo turno con campos, manos, mazos, descartes, energías, puntos y elegibilidad de evolución intactos.
- **Mazos:** al iniciar una partida se guarda el mazo de cada jugador por nombre en `data/mazos.csv`. En la siguiente partida puedes elegir **Mazo guardado**.
- La carpeta `data/` se crea automáticamente y está excluida en `.gitignore`. En [`ejemplos/`](ejemplos/) hay un archivo de muestra de cada formato.

### Formato de archivos

Los campos se separan con `;` y las listas de cartas con `,`. Por diseño, los nombres de jugador no permiten `;` para evitar corromper el formato.

**`data/mazos.csv`**
```text
nombre;carta1,carta2,...,carta20;tipoDeEnergía
```

**`data/<nombre>.txt`**

| Etiqueta | Formato | Qué guarda |
|---|---|---|
| `TURN` | `TURN;número` | Número de turno |
| `CURRENT` | `CURRENT;1` o `CURRENT;2` | Jugador que tiene el turno |
| `POINTS` | `POINTS;puntosJ1;puntosJ2` | Puntos de premio |
| `NAME` | `NAME;n;nombre` | Nombre del jugador |
| `DECKTYPE` | `DECKTYPE;n;tipo` | Tipo de mazo (energía de la zona) |
| `ENERGY` | `ENERGY;n;cantidad` | Energía de la zona disponible |
| `FLAGS` | `FLAGS;n;yaAtacó;yaJugóSoporte;retiroReducido;turnosIniciados` | Estado del turno y reducción de Turbo Velocidad |
| `HAND` | `HAND;n;carta,carta,...` | Mano actual |
| `DECK` | `DECK;n;carta,carta,...` | Mazo en orden de robo |
| `DISCARD` | `DISCARD;n;carta,carta,...` | Pila de descarte (tope primero) |
| `ACTIVE` | `ACTIVE;n;nombre;vida;energía;puedeEvolucionar` | Pokémon activo |
| `BENCH` | `BENCH;n;nombre;vida;energía;puedeEvolucionar` | Un Pokémon de banca por línea (máx. 2) |

Ejemplo completo en [`ejemplos/partida.txt`](ejemplos/partida.txt).

---

## Excepciones propias

| Excepción | Dónde se lanza | Cuándo |
|---|---|---|
| `CorruptFileException` | `GameRepository`, `DeckRepository` | Archivo ilegible o línea mal formada (campos faltantes, número/booleano inválido, carta desconocida, vida fuera de rango). |
| `SaveGameNotFoundException` | `GameRepository.loadGame` | No existe ninguna partida guardada o falta el archivo seleccionado. |
| `InvalidDeckException` | `DeckFactory.createDeckFromNames` | Mazo guardado inexistente o que incumple las reglas (20 cartas, máx. 2 copias, mín. 6 básicos). |
| `InvalidActionException` | `Player` | Acción no permitida en el turno (atacar dos veces o sin energía, evolucionar en turno 1, adjuntar dos energías, banca llena, etc.). |

---

## Estructuras de datos

| Estructura | Dónde se usó | Por qué |
|---|---|---|
| `HashMap<String, Supplier<...>>` | `PokemonCatalog`, `ObjectCatalog`, `TrainerCatalog` | Instancia cartas por nombre en O(1) evitando cadenas de `if`/`switch`. |
| `HashMap<String, Integer>` | `Deck.validateDeck` | Cuenta copias por nombre en un solo recorrido O(n). |
| `HashSet<String>` | `DeckFactory.createRandomDeck` | Evita procesar nombres duplicados en O(1). |
| `HashSet<PokemonCard>` | `Player.pokemonEligibleToEvolve` | Consulta en O(1) qué instancias exactas pueden evolucionar este turno. |
| `WeakHashMap` (como `Set`) | `ThemeManager` | Permite actualizar temas dinámicamente sin retener paneles cerrados en memoria. |
| `TreeSet<String>` | `ResourceManager`, `GameRepository.listSavedGames` | Lista fondos y partidas guardadas sin duplicados y en orden alfabético. |
| `Queue<AbstractCard>` (`ArrayDeque`) | `Deck` | Cola FIFO: `poll()` roba la carta superior en O(1). |
| `Deque<AbstractCard>` (`ArrayDeque`) | `Player.discardPile` | Pila LIFO: `push()` y `peek()` operan sobre el tope en O(1). |
| `ArrayList` | `Hand`, banca de `Player` | Acceso indexado y orden variable para la mano y la banca. |

---

## Reglas resumidas

- **Condiciones de victoria:** (1) conseguir **3 puntos de premio**, (2) dejar al rival sin Pokémon en juego, o (3) que el rival no pueda robar carta al iniciar su turno.
- **Inicio:** lanzamiento de moneda, reparto de 5 cartas (mulligan automático si no hay básicos) y preparación secreta del Pokémon activo y hasta 2 básicos en banca.
- **En tu turno:** robas 1 carta y recibes 1 energía (no acumulable). Puedes adjuntar 1 energía, jugar múltiples **objetos**, hasta 1 **soporte**, bajar básicos a la banca, **evolucionar** (nunca en turno 1 ni en el mismo turno en que entra o evoluciona el Pokémon), **retirar** pagando su costo y **atacar** 1 vez (quien empieza no ataca en su turno 1).
- **Debilidades (+20 de daño):** `Fuego` débil a `Agua`, `Agua` débil a `Eléctrico`, `Incoloro` débil a `Psíquico` (aplica según el **tipo del ataque**).
- **Puntos de premio:** 1 punto por Pokémon normal, **2 puntos** por Pokémon **ex**.

### Cartas de entrenador y objeto

| Carta | Tipo | Efecto |
|---|---|---|
| Investigacion del Profesor | Soporte | Descartas toda tu mano y robas 2 cartas del mazo. |
| Misty | Soporte | Adjuntas hasta 3 energías a uno de tus Pokémon de tipo Agua en juego. |
| Pocion | Objeto | Curas 20 PS a tu Pokémon activo. |
| Poke Ball | Objeto | Buscas en tu mazo 1 Pokémon básico y lo pones en tu mano. |
| Turbo Velocidad | Objeto | Reduce en 1 el costo de retirada del Pokémon activo durante este turno. |

### Mazos disponibles

| Mazo | Pokémon | Entrenador / Objeto |
|---|---|---|
| 🔥 Fuego | Charmander, Charmeleon, Charizard, Moltres ex, Growlithe, Arcanine | Pocion, Poke Ball, Turbo Velocidad, Investigacion del Profesor |
| 💧 Agua | Squirtle, Wartortle, Blastoise, Magikarp, Gyarados, Articuno ex, Psyduck, Golduck | Poke Ball, Misty |
| ⚡ Eléctrico | Pikachu, Raichu, Zapdos ex, Electabuzz, Jigglypuff, Wigglytuff, Snorlax | Pocion, Poke Ball, Investigacion del Profesor |
| 🔮 Psíquico | Mewtwo ex, Gastly, Haunter, Gengar, Jigglypuff, Wigglytuff, Snorlax | Pocion, Turbo Velocidad, Investigacion del Profesor |

### Catálogo de Pokémon

| Pokémon | Tipo | Etapa | PS | Retirada | Ataques: nombre (energías) → daño | Evoluciona de |
|---|---|---|---|---|---|---|
| Charmander | 🔥 Fuego | Básico | 60 | 1 | Ascuas (1) → 30 | — |
| Charmeleon | 🔥 Fuego | Fase 1 | 90 | 2 | Garra ígnea (2) → 50 | Charmander |
| Charizard | 🔥 Fuego | Fase 2 | 150 | 2 | Giro Fuego (4) → 120 | Charmeleon |
| Moltres ex | 🔥 Fuego | Básico | 130 | 2 | Aleteo (1) → 30 · Danza Infernal (3) → 70 | — |
| Growlithe | 🔥 Fuego | Básico | 70 | 1 | Mordisco (1) → 10 | — |
| Arcanine | 🔥 Fuego | Fase 1 | 130 | 2 | Lanzallamas (3) → 90 | Growlithe |
| Squirtle | 💧 Agua | Básico | 60 | 1 | Placaje (1) → 20 | — |
| Wartortle | 💧 Agua | Fase 1 | 80 | 1 | Salpicadura (2) → 40 | Squirtle |
| Blastoise | 💧 Agua | Fase 2 | 150 | 3 | Hidrobomba (3) → 100 | Wartortle |
| Magikarp | 💧 Agua | Básico | 30 | 1 | Chapoteo (1) → 10 | — |
| Gyarados | 💧 Agua | Fase 1 | 150 | 4 | Hiperrayo (4) → 100 | Magikarp |
| Articuno ex | 💧 Agua | Básico | 130 | 2 | Viento Helado (1) → 30 · Ventisca (3) → 100 | — |
| Psyduck | 💧 Agua | Básico | 60 | 1 | Dolor de Cabeza (1) → 20 | — |
| Golduck | 💧 Agua | Fase 1 | 90 | 1 | Rayo Aurora (2) → 60 | Psyduck |
| Pikachu | ⚡ Eléctrico | Básico | 60 | 1 | Mordisco (1) → 20 | — |
| Raichu | ⚡ Eléctrico | Fase 1 | 100 | 1 | Trueno (2) → 60 | Pikachu |
| Zapdos ex | ⚡ Eléctrico | Básico | 130 | 2 | Picotazo (1) → 30 · Tormenta Electrica (3) → 100 | — |
| Electabuzz | ⚡ Eléctrico | Básico | 80 | 1 | Puño Trueno (2) → 40 | — |
| Mewtwo ex | 🔮 Psíquico | Básico | 150 | 2 | Ataque Psiquico (2) → 50 · Psicorrayo (3) → 150 | — |
| Gastly | 🔮 Psíquico | Básico | 50 | 1 | Lengüetazo (1) → 10 | — |
| Haunter | 🔮 Psíquico | Fase 1 | 70 | 1 | Tinieblas (2) → 40 | Gastly |
| Gengar | 🔮 Psíquico | Fase 2 | 130 | 2 | Bola Sombra (3) → 80 | Haunter |
| Jigglypuff | ⭐ Incoloro | Básico | 70 | 1 | Golpe (1) → 20 | — |
| Wigglytuff | ⭐ Incoloro | Fase 1 | 110 | 2 | Bofetón (2) → 50 | Jigglypuff |
| Snorlax | ⭐ Incoloro | Básico | 150 | 3 | Golpe Cuerpo (3) → 100 | — |

---

## Equipo y contexto

Proyecto académico desarrollado en **Programación Interactiva / Eventos** — **Universidad del Valle** (Java 21).

- **Juan Herrera** — Desarrollo principal, arquitectura MVC, interfaz gráfica Swing, gestión de audio/recursos, escalado, temas, fondos dinámicos y pruebas/empaquetado Maven.
- **Miguel Marín** — Documentación y soporte al desarrollo.
- **Juan Camilo Bolaños Riascos** — Catálogo de cartas, estructura de mazos y vista de consola.

---

## Aviso legal

Proyecto desarrollado estrictamente con **fines educativos y de portafolio**, sin ánimo de lucro. Pokémon, los nombres de personajes, sprites, ilustraciones, música y efectos de sonido son propiedad intelectual de **Nintendo**, **Creatures Inc.**, **GAME FREAK inc.** y **The Pokémon Company**.
