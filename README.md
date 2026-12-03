# Laberinto Inteligente

**Juego en Java (Swing) para la asignatura [SIS-211] Estructuras de Datos.**
El jugador recorre un laberinto generado al azar desde la entrada **E** hasta la salida **S**. En cualquier momento puede pedir que el sistema lo resuelva y mirar paso a paso cómo exploran **DFS con Pila**, **DFS recursivo** y **BFS con Cola**. Cada partida ganada entra a un ranking que usa una **lista doblemente enlazada**, un **árbol binario de búsqueda** y una **tabla hash**, y que se ordena con **MergeSort**.

![Laberinto difícil resuelto con BFS](docs/capturas/09-dificil-bfs.png)

---

## Contenido

1. [Características](#características)
2. [Estructuras de datos](#estructuras-de-datos)
3. [Algoritmos](#algoritmos)
4. [Complejidad](#complejidad)
5. [Arquitectura](#arquitectura)
6. [Requisitos y dependencias](#requisitos-y-dependencias)
7. [Cómo compilar y ejecutar](#cómo-compilar-y-ejecutar)
8. [Cómo se juega](#cómo-se-juega)
9. [Ejemplos de uso](#ejemplos-de-uso)
10. [Pruebas y experimentos](#pruebas-y-experimentos)
11. [Organización del repositorio](#organización-del-repositorio)
12. [Documentación](#documentación)

---

## Características

- **Laberintos aleatorios** en 3 niveles: Fácil (17 × 25), Medio (25 × 37) y Difícil (35 × 53), generados con *backtracking* recursivo.
- **Juego manual** con flechas o W A S D, cronómetro, contador de movimientos y puntaje.
- **Deshacer (Z)** y **retroceder hasta la última bifurcación (B)** con una **Pila**.
- **Pista (H)**: BFS calcula desde tu posición las próximas 5 casillas del camino más corto (máximo 3 pistas, −100 puntos cada una).
- **Resolución automática animada** con DFS (Pila), DFS recursivo y BFS (Cola), con control de velocidad.
- **Comparar**: ejecuta los 3 algoritmos sobre el mismo laberinto y muestra una tabla y un gráfico de barras (casillas visitadas, largo del camino, pico de la estructura y tiempo).
- **Repetición** de la partida recorriendo la **lista doble** hacia adelante y hacia atrás.
- **Ranking persistente** en `datos/puntajes.csv`: Top 5 desde el **BST**, ranking completo ordenado con **MergeSort** por 6 criterios y búsqueda de jugadores en el **HashMap**.
- **Panel «Estructuras en vivo»** que muestra el tamaño y la cima de la pila, los nodos de la lista, la altura del árbol, las claves del HashMap, etc., mientras juegas.
- **Manejo de errores**: nombres inválidos, archivo dañado o bloqueado, desbordamiento de la recursión y excepciones no previstas se informan con mensajes claros y el juego sigue funcionando.

---

## Estructuras de datos

Las estructuras de `laberinto.estructuras` son **propias y genéricas** (`<T>`), con nodos enlazados, tal como se vio en clase. Del JDK solo se usa `HashMap`.

| Estructura | Dónde se usa | Por qué se eligió | Operaciones clave |
|---|---|---|---|
| **Matriz `int[][]`** | `Laberinto`: 0 = camino, 1 = pared. También `pisadas` y `visitado`. | Acceso directo a cualquier casilla por (fila, columna). | `esCamino`: O(1) |
| **Pila `Pila<T>`** (LIFO) | `Partida.pilaDeshacer` (deshacer y retroceder) y `ResolverDFS` (ruta actual). | Lo último que se hizo es lo primero que se deshace; DFS retrocede desde el último paso. | `apilar`, `desapilar`, `verCima`: O(1) |
| **Cola `Cola<T>`** (FIFO) | `ResolverBFS`. | Atiende las casillas en el orden en que se descubren, por capas de distancia: así garantiza el camino más corto. | `encolar`, `desencolar`: O(1) |
| **Lista doble `ListaDoble<T>`** | Recorrido de la partida (repetición), orden de visita y camino de cada algoritmo, historial del ranking. | Se agrega al final en O(1) y se recorre en ambos sentidos (`getSiguiente` / `getAnterior`) para la repetición. | `agregarFinal`, `agregarInicio`: O(1) |
| **Árbol BST `ArbolBST<T>`** | `GestorPuntajes.arbolRanking`: puntajes ordenados por puntos. | Se mantiene ordenado al insertar; el Top 5 sale de un recorrido inorden inverso sin ordenar nada. | `insertar`: O(log n) promedio, O(n) peor |
| **Tabla hash `HashMap<String, Jugador>`** | `GestorPuntajes.jugadores`: perfil de cada jugador por nombre. | Buscar un jugador no depende de cuántas partidas haya. | `get`, `put`, `containsKey`: O(1) promedio |
| **Grafo implícito** | La grilla: cada casilla libre es un vértice y sus vecinas libres son las aristas. | DFS y BFS recorren grafos; no hace falta guardar una lista de adyacencia. | Vecinos de una casilla: O(1) |

---

## Algoritmos

**Recursivos (4 usos reales en el juego):**

| Método | Caso base | Caso recursivo |
|---|---|---|
| `GeneradorLaberinto.excavar(f, c)` | Ninguna celda vecina sigue cerrada: el método termina. | Derriba la pared hacia una vecina cerrada (en orden aleatorio) y excava desde ella. |
| `ResolverDFSRecursivo.buscar(p, prof)` | Pared o casilla visitada → `false`; salida → `true`. | Prueba las 4 direcciones; si alguna llega, agrega `p` al inicio del camino. |
| `Ordenamiento.mergeSort(a, aux, izq, der)` | `izq >= der` (0 o 1 elemento). | Ordena cada mitad y las mezcla. |
| `ArbolBST.insertar`, `contiene`, `altura`, `inorden`, `inordenInverso`, `contarMayores` | Nodo `null`. | Baja por la izquierda o por la derecha. |

**Ordenamiento:** `Ordenamiento.mergeSort` ordena el ranking por puntos, tiempo, movimientos, eficiencia, nombre o fecha. Se eligió porque es O(n log n) **siempre** (no depende del orden de entrada) y es **estable**: si dos puntajes empatan, conservan su orden cronológico. `Ordenamiento.burbuja` (O(n²)) solo se usa en las pruebas para comparar.

**Búsqueda en el laberinto:** DFS iterativo (Pila), DFS recursivo (pila de llamadas) y BFS (Cola) aplican el patrón **Strategy**: los tres extienden `AlgoritmoBusqueda` y el controlador los usa sin saber cuál es.

---

## Complejidad

V = casillas libres del laberinto, E = conexiones entre ellas (en una grilla E ≤ 2V, por eso O(V + E) = O(V)); n = puntajes guardados; h = altura del BST.

| Operación | Tiempo | Espacio |
|---|---|---|
| Generar laberinto (backtracking recursivo) | O(V) | O(V) por la recursión |
| DFS iterativo con Pila | O(V + E) = O(V) | O(V) |
| DFS recursivo | O(V) | O(V) en la pila de llamadas |
| BFS con Cola (+ reconstruir camino) | O(V) | O(V) |
| Mover, deshacer (Pila) | O(1) | O(1) por movimiento |
| Registrar un puntaje (lista + BST + HashMap + archivo) | O(log n) promedio, O(n) peor | O(1) adicional |
| Top 5 (inorden inverso del BST) | O(h + 5) | O(h) |
| Posición en el ranking (`contarMayores` con poda) | O(h + k), k = puntajes mayores | O(h) |
| Ranking completo con MergeSort | O(n log n) | O(n) |
| Buscar jugador en HashMap | O(1) promedio, O(n) peor | O(1) |
| Cargar el CSV al iniciar | O(n log n) promedio | O(n) |

---

## Arquitectura

El proyecto aplica **MVC**: la vista solo dibuja y avisa eventos, el controlador traduce cada evento en llamadas al modelo y el modelo no conoce a la interfaz.

![Arquitectura MVC](docs/diagramas/arquitectura.png)

| Paquete | Responsabilidad |
|---|---|
| `laberinto.app` | Punto de entrada (`LaberintoApp`) y manejador global de errores. |
| `laberinto.vista` | Interfaz Swing: ventana, paneles, diálogos de ranking y comparación. |
| `laberinto.controlador` | `ControladorJuego`: teclado, botones, temporizadores y animaciones. |
| `laberinto.modelo` | `Laberinto`, `Partida`, `Puntaje`, `Jugador`, `Posicion` y los `enum`. |
| `laberinto.algoritmos` | Generador, DFS, DFS recursivo, BFS y MergeSort. |
| `laberinto.servicio` | `GestorPuntajes`: el ranking con lista doble, BST y HashMap. |
| `laberinto.persistencia` | `ArchivoPuntajes`: lectura y escritura del CSV. |
| `laberinto.estructuras` | Pila, Cola, ListaDoble, ArbolBST y sus nodos. |

Diagramas UML (en `docs/diagramas/`, en PNG y en SVG vectorial):

- [Estructuras](docs/diagramas/uml-estructuras.png) · [Modelo](docs/diagramas/uml-modelo.png) · [Algoritmos (Strategy)](docs/diagramas/uml-algoritmos.png) · [Ranking](docs/diagramas/uml-ranking.png) · [MVC](docs/diagramas/uml-mvc.png)
- [Diagrama de flujo de una partida](docs/diagramas/flujo-juego.png) · [Diagrama de secuencia al registrar un puntaje](docs/diagramas/secuencia-registrar.png)

---

## Requisitos y dependencias

- **JDK 17 o superior** (probado con JDK 27). Se compila con `--release 17`.
- **Ninguna librería externa**: solo la API estándar de Java (`java.util`, `java.io`, `javax.swing`, `java.awt`).
- Windows, Linux o macOS. Los scripts `.bat` son para Windows; en los demás sistemas se usan los comandos manuales.

Verifica tu instalación:

```powershell
java -version
javac -version
```

---

## Cómo compilar y ejecutar

### Opción 1: scripts (Windows)

Desde la carpeta del proyecto:

| Script | Qué hace |
|---|---|
| `compilar.bat` | Compila el juego en `bin/` |
| `ejecutar.bat` | Compila (para tomar cualquier cambio del código) y abre el juego |
| `pruebas.bat` | Compila y ejecuta las 131 pruebas automáticas |
| `experimentos.bat` | Mide DFS vs BFS, MergeSort vs Burbuja, altura del BST y HashMap vs lista |
| `empaquetar.bat` | Genera `dist/LaberintoInteligente.jar` |

```powershell
.\ejecutar.bat
```

El ranking empieza vacío en cada computadora. Para probarlo con datos, copia el ranking de ejemplo antes de abrir el juego:

```powershell
New-Item -ItemType Directory -Force datos; Copy-Item docs\ejemplo-puntajes.csv datos\puntajes.csv
```

### Opción 2: el `.jar` listo

```powershell
java -jar dist\LaberintoInteligente.jar
```

En Windows también se abre con doble clic si Java está instalado.

### Opción 3: comandos manuales (cualquier sistema)

```bash
# Compilar
javac -encoding UTF-8 --release 17 -d bin $(find src -name "*.java")
# Ejecutar
java -cp bin laberinto.app.LaberintoApp
# Pruebas
javac -encoding UTF-8 --release 17 -cp bin -d bin test/laberinto/pruebas/*.java
java -cp bin laberinto.pruebas.PruebasLaberinto
```

En PowerShell, para compilar:

```powershell
javac -encoding UTF-8 --release 17 -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
```

### Opción 4: VS Code

Abre **la carpeta `ProyectoFinal`** (Archivo → Abrir carpeta) con el *Extension Pack for Java*. El archivo `.vscode/settings.json` ya indica que `src` y `test` son carpetas de código. Luego abre `src/laberinto/app/LaberintoApp.java` y pulsa **Run**.

> El ranking se guarda en `datos/puntajes.csv`, dentro de la carpeta desde donde se ejecuta el juego. Si el archivo no existe, se crea con la primera partida ganada.

---

## Cómo se juega

1. Escribe tu nombre, elige la dificultad y pulsa **Nuevo laberinto (N)**.
2. Lleva la ficha naranja desde **E** hasta **S**. El reloj empieza con el primer movimiento.
3. Al llegar, el juego calcula el camino más corto con BFS y tu puntaje:

```
puntos = max(10, base × eficiencia − 2 × segundos − 100 × pistas)
base: Fácil 1000 · Medio 2000 · Difícil 3000
eficiencia = min(1, camino más corto / movimientos)
```

Si usaste un algoritmo para resolver el laberinto antes de llegar, la partida queda **asistida** y no entra al ranking.

| Tecla | Acción | Estructura |
|---|---|---|
| Flechas / W A S D | Mover | Pila (se apila la posición anterior) y lista doble |
| Z | Deshacer un paso | Pila: `desapilar` |
| B | Retroceder hasta la última bifurcación | Pila (backtracking manual) |
| H | Pista: próximas 5 casillas | BFS con Cola |
| N | Nuevo laberinto | Generador recursivo |
| F1 | Ayuda | — |

Botones: **DFS · Pila**, **DFS · Recursivo**, **BFS · Cola**, **Comparar**, **Limpiar**, **Ver ranking completo** y la tarjeta **Repetición** («, Reproducir, »).

---

## Ejemplos de uso

**1. Jugar y pedir una pista.** La pila de deshacer tiene 43 elementos con su cima en (5, 15). Con **H**, BFS marca en verde las próximas casillas del camino más corto.

![Pista con BFS](docs/capturas/02-pista.png)

**2. Ver cómo explora DFS.** DFS (naranja) se mete hasta el fondo de cada pasillo: visitó 105 casillas pero su camino mide 75 pasos. El panel izquierdo muestra el pico de la pila.

![DFS con Pila](docs/capturas/03-dfs-pila.png)

**3. Comparar los tres algoritmos.** En el laberinto Medio, BFS encontró el camino más corto (96 pasos) visitando el 88 % del laberinto; DFS visitó solo el 37 %, pero su camino es 33 % más largo.

![Comparación DFS vs BFS](docs/capturas/05-comparacion.png)

**4. Ranking.** MergeSort ordena por el criterio elegido y el HashMap busca a un jugador por nombre.

![Ranking](docs/capturas/06-ranking.png)

**5. Ganar y repetir.** Al llegar a la S se registra el puntaje; luego **Reproducir** recorre la lista doble con `getSiguiente()` (el punto morado).

![Victoria](docs/capturas/07-victoria.png)
![Repetición](docs/capturas/08-repeticion.png)

---

## Pruebas y experimentos

`pruebas.bat` ejecuta **131 verificaciones** sin librerías externas: operaciones y excepciones de cada estructura, DFS y BFS sobre un laberinto de ejemplo con dos caminos (8 y 12 pasos), generador (laberinto perfecto con 2C − 1 casillas libres, borde cerrado, siempre con camino de E a S y reproducible con semilla), MergeSort estable frente a Burbuja, BST, HashMap, archivo CSV con líneas dañadas, puntaje y validación de nombres.

```
Resultado: 131 pruebas aprobadas, 0 fallidas.
```

`experimentos.bat` mide el comportamiento real (200 laberintos por nivel, semilla 2026; los tiempos varían un poco entre computadoras). La salida completa está en [docs/experimentos.md](docs/experimentos.md):

| Nivel | V | Visitadas DFS | Visitadas BFS | Pasos DFS | Pasos BFS | Pico pila DFS | Pico cola BFS |
|---|---|---|---|---|---|---|---|
| Fácil | 197 | 101 | 153 | 76.7 | 57.3 | 84 | 7 |
| Medio | 448 | 185 | 384 | 132.1 | 84.6 | 142 | 12 |
| Difícil | 927 | 303 | 860 | 208.8 | 115.1 | 223 | 20 |

| Experimento | Resultado |
|---|---|
| MergeSort vs Burbuja, n = 20 000 | 3.4 ms frente a 1 210 ms (unas 360 veces más rápido) |
| Altura del BST, n = 3 000 | 24 con datos aleatorios; 3 000 con datos ya ordenados (degenera en lista) |
| 5 000 búsquedas entre 20 000 jugadores | HashMap 0.9 ms; recorrer la lista 250 ms |

---

## Organización del repositorio

```
ProyectoFinal/
├── src/laberinto/
│   ├── app/            LaberintoApp, ManejadorErrores
│   ├── controlador/    ControladorJuego
│   ├── vista/          VentanaPrincipal, paneles, diálogos, Tema
│   ├── modelo/         Laberinto, Partida, Puntaje, Jugador, Posicion, enums
│   ├── algoritmos/     Generador, ResolverDFS, ResolverDFSRecursivo, ResolverBFS, Ordenamiento
│   ├── servicio/       GestorPuntajes
│   ├── persistencia/   ArchivoPuntajes
│   └── estructuras/    Pila, Cola, ListaDoble, ArbolBST, nodos y excepción
├── test/laberinto/pruebas/   PruebasLaberinto, ExperimentoAlgoritmos
├── docs/
│   ├── informe.pdf           informe final
│   ├── guion-exposicion.md   guion para la defensa
│   ├── experimentos.md       resultados de experimentos.bat
│   ├── ejemplo-puntajes.csv  ranking de ejemplo para la demostración
│   ├── capturas/             capturas del juego funcionando
│   ├── diagramas/            UML, arquitectura, flujo y secuencia (PNG y SVG)
│   └── fuente-informe/       HTML del informe y script para regenerar el PDF
├── dist/LaberintoInteligente.jar
└── compilar.bat · ejecutar.bat · pruebas.bat · experimentos.bat · empaquetar.bat
```

---

## Documentación

- [Informe final (PDF)](docs/informe.pdf): estructuras usadas y por qué, algoritmos, análisis de complejidad, UML, capturas, resultados y conclusiones.
- [Guion de la exposición](docs/guion-exposicion.md).
- [Fuente del informe](docs/fuente-informe/LEEME.md): el HTML del informe y `generar-pdf.ps1`, que vuelve a generar el PDF con Microsoft Edge.

---

**Autor:** Cristian Marcelo Alcoba Ortega · Ingeniería de Sistemas · Paralelo 2 · Universidad Católica Boliviana
**Asignatura:** [SIS-211] Estructuras de Datos · **Docente:** Valenzuela Pamela Shirley · 2026
