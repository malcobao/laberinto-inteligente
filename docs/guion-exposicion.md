# Guion de exposición: Laberinto Inteligente

**Estudiante:** Cristian Marcelo Alcoba Ortega · **Asignatura:** [SIS-211] Estructuras de Datos · **Docente:** Valenzuela Pamela Shirley · **Fecha:** 9 de diciembre de 2026

**Duración prevista:** unos 15 minutos de exposición, más las preguntas y la modificación en vivo. Si te piden menos tiempo, los bloques marcados como *(recortable)* se pueden resumir en una frase.

**Idea central que debe quedar clara:** *el mismo laberinto se resuelve con casi el mismo código; lo que cambia el resultado es la estructura de datos.*

---

## Índice

0. [Antes de exponer (lista de verificación)](#0-antes-de-exponer-lista-de-verificación)
1. [Guion minuto a minuto](#1-guion-minuto-a-minuto)
2. [Cómo se cumple cada criterio de la rúbrica](#2-cómo-se-cumple-cada-criterio-de-la-rúbrica)
3. [Fichas rápidas de cada estructura](#3-fichas-rápidas-de-cada-estructura)
4. [Números que conviene saber de memoria](#4-números-que-conviene-saber-de-memoria)
5. [Cómo explicar cualquier algoritmo en 5 pasos](#5-cómo-explicar-cualquier-algoritmo-en-5-pasos)
6. [Preguntas probables y respuestas](#6-preguntas-probables-y-respuestas)
7. [Modificaciones en vivo (probadas)](#7-modificaciones-en-vivo-probadas)
8. [Plan B si algo falla](#8-plan-b-si-algo-falla)

---

## 0. Antes de exponer (lista de verificación)

Hazlo 15 minutos antes, en la computadora con la que vas a exponer y desde la carpeta `ProyectoFinal`.

- [ ] **Java instalado:** `java -version` debe mostrar 17 o superior.
- [ ] **Pruebas:** ejecuta `.\pruebas.bat`. La última línea debe decir `Resultado: 131 pruebas aprobadas, 0 fallidas.`
- [ ] **Ranking con datos de ejemplo** (para que el Top 5 y el ordenamiento tengan qué mostrar):

  ```powershell
  New-Item -ItemType Directory -Force datos; Copy-Item docs\ejemplo-puntajes.csv datos\puntajes.csv
  ```

  Si te preguntan, di la verdad: «son datos de ejemplo que cargué para mostrar el ordenamiento; las partidas que juegue ahora se agregan al mismo archivo».
- [ ] **Juego abierto y maximizado:** `.\ejecutar.bat`. Escribe tu nombre en *Jugador*.
- [ ] **VS Code** con estas pestañas abiertas, en este orden, y la letra agrandada (`Ctrl` + `+`):
  1. `src/laberinto/algoritmos/ResolverDFS.java` (línea 37, `resolver`)
  2. `src/laberinto/algoritmos/ResolverBFS.java` (línea 38, `resolver`)
  3. `src/laberinto/algoritmos/ResolverDFSRecursivo.java` (línea 68, `buscar`)
  4. `src/laberinto/algoritmos/GeneradorLaberinto.java` (línea 67, `excavar`)
  5. `src/laberinto/algoritmos/Ordenamiento.java` (línea 55, `mezclar`)
  6. `src/laberinto/estructuras/ArbolBST.java` (línea 46, `insertar`)
  7. `src/laberinto/estructuras/Pila.java` y `Cola.java`
  8. `src/laberinto/modelo/Partida.java` (líneas 19 a 21, constantes; línea 135, `calcularPuntos`)
  9. `src/laberinto/modelo/CriterioOrden.java`
- [ ] **Navegador:** el repositorio en GitHub abierto (README con capturas) y `docs/informe.pdf` abierto.
- [ ] **Notificaciones silenciadas** (Windows: «No molestar»).
- [ ] **Practica una vez** ganar una partida Fácil: se hace en un minuto usando una o dos pistas (H).

---

## 1. Guion minuto a minuto

| Tiempo | Bloque | Qué se muestra |
|---|---|---|
| 0:00 – 1:00 | Presentación | Portada del informe o el juego abierto |
| 1:00 – 2:30 | El problema y las estructuras | Juego abierto, panel «Estructuras en vivo» |
| 2:30 – 5:30 | Demo: jugar, deshacer, pista, ganar | Juego (Fácil) |
| 5:30 – 8:30 | DFS, BFS y DFS recursivo | Juego (Medio) + `ResolverDFS` / `ResolverBFS` |
| 8:30 – 10:30 | Ranking: MergeSort, BST, HashMap, archivo | Diálogo de ranking + `Ordenamiento`, `ArbolBST` |
| 10:30 – 12:00 | Recursividad | `GeneradorLaberinto.excavar`, `buscar` |
| 12:00 – 13:00 | Arquitectura *(recortable)* | Diagrama de arquitectura |
| 13:00 – 14:15 | Pruebas, errores y experimentos | `pruebas.bat`, nombre inválido, tablas del informe |
| 14:15 – 15:00 | Cierre | README en GitHub |

### Bloque 1 · Presentación (0:00 – 1:00)

> «Buenos días. Soy Cristian Marcelo Alcoba Ortega y presento **Laberinto Inteligente**, la propuesta 1 del lineamiento. Es un juego en Java con interfaz gráfica: el jugador busca la salida de un laberinto generado al azar, y en cualquier momento puede pedirle al sistema que lo resuelva con tres algoritmos distintos.
>
> El proyecto usa **siete estructuras de datos**: matriz, pila, cola, lista doblemente enlazada, árbol binario de búsqueda, tabla hash y un grafo implícito. La pila, la cola, la lista doble y el árbol los programé yo, con nodos y genéricos, como en clase. Además tiene **MergeSort** como ordenamiento, **cuatro usos de recursividad** y **131 pruebas automáticas**.»

### Bloque 2 · El problema y por qué es de estructuras de datos (1:00 – 2:30)

> «Un laberinto parece un dibujo, pero en realidad es un **grafo**: cada casilla libre es un vértice y cada paso posible es una arista. Lo guardo en una **matriz** de enteros, 0 camino y 1 pared, porque así saber si una casilla es pared cuesta O(1).
>
> Cada parte del juego necesita una operación distinta, y por eso cada una usa una estructura distinta:
> - **deshacer** un movimiento: lo último que hice es lo primero que deshago → **pila** (LIFO);
> - encontrar el **camino más corto**: explorar por distancias → **cola** (FIFO) con BFS;
> - **repetir** la partida hacia adelante y hacia atrás → **lista doblemente enlazada**;
> - tener siempre el **Top 5** ordenado → **árbol binario de búsqueda**;
> - **buscar un jugador** por su nombre → **tabla hash** (`HashMap`).»

Señala el panel izquierdo **«Estructuras en vivo»**: ahí se ven el tamaño y la cima de la pila, los nodos de la lista, la altura del árbol y las claves del HashMap mientras se juega.

### Bloque 3 · Demo jugando (2:30 – 5:30)

1. Elige **Fácil** y pulsa **Nuevo laberinto (N)**.
   > «El laberinto se genera con *backtracking* recursivo; cada vez es distinto.»
2. Muévete con las flechas unos 8 o 10 pasos. Señala que **la pila crece** y que su cima es tu posición anterior.
   > «Antes de cada movimiento apilo la posición en la que estaba. Apilar cuesta O(1).»
3. Pulsa **Z** dos veces.
   > «Deshacer es *desapilar*: vuelvo a la última posición guardada, también en O(1).»
4. Entra a un callejón y pulsa **B**.
   > «Retroceder desapila hasta llegar a una casilla con tres o más salidas, una bifurcación. Es el *backtracking* de DFS, pero hecho por el jugador.»
5. Pulsa **H** (pista).
   > «La pista ejecuta **BFS** desde mi posición y marca en verde las próximas 5 casillas del camino más corto. Cuesta 100 puntos y hay un máximo de 3.»
6. Llega a la salida **S**. Aparece el diálogo de victoria.
   > «Al ganar se calcula el puntaje: `max(10, base × eficiencia − 2 × segundos − 100 × pistas)`. La eficiencia compara mis movimientos con el camino más corto que calcula BFS. La partida se guarda en tres estructuras: la lista doble del historial, el árbol del ranking y el HashMap de jugadores, y se agrega una línea al archivo CSV. La **posición** se calcula en el árbol con `contarMayores`.»
7. Pulsa **Reproducir** y luego **«** y **»**.
   > «La repetición recorre la lista doble del recorrido: `getSiguiente()` para avanzar y `getAnterior()` para retroceder, las dos en O(1). Por eso elegí una lista **doble**.»

*Si te falta tiempo:* no ganes la partida; muestra la figura 18 del informe (victoria) y sigue.

### Bloque 4 · DFS, BFS y DFS recursivo (5:30 – 8:30)

1. Cambia a **Medio** y pulsa **Nuevo laberinto**. Pulsa **DFS · Pila**.
   > «DFS se mete hasta el fondo de cada pasillo; cuando choca con un callejón, desapila y prueba otra dirección. Fíjense en el pico de la pila: guarda toda la ruta actual.»
2. Pulsa **Limpiar** y luego **BFS · Cola**.
   > «BFS avanza en ondas: primero todas las casillas a distancia 1, luego a distancia 2, y así. La primera vez que toca la salida, ese camino es el más corto. Por eso BFS **garantiza el óptimo** y DFS no.»
3. Muestra `ResolverDFS.java` (líneas 55 a 75) y `ResolverBFS.java` (línea 63) lado a lado.
   > «Los dos algoritmos se parecen muchísimo. La diferencia es que uno saca de una **pila** (el último que entró) y el otro de una **cola** (el primero que entró). Cambiar la estructura cambia el orden de exploración, el camino que se encuentra y la memoria que se usa.»
4. Pulsa **DFS · Recursivo**.
   > «Esta versión no tiene una pila propia: usa la **pila de llamadas** de Java. Explora exactamente en el mismo orden que el DFS con pila; una prueba automática lo verifica.»
5. Pulsa **Comparar**.
   > «Aquí se ve todo junto: casillas visitadas, largo del camino, pico de la estructura y tiempo. En 600 laberintos de prueba, BFS siempre encontró el camino más corto; DFS encontró uno más largo en el 76 % de los laberintos fáciles y en el 98 % de los difíciles.»
6. Dato que sorprende (dilo, queda muy bien):
   > «Se suele decir que BFS usa más memoria, pero en mis laberintos pasó lo contrario: la pila de DFS llegó a ser **11 a 12 veces más grande** que la cola de BFS. Como los pasillos tienen una casilla de ancho, la frontera de BFS es pequeña, y la pila de DFS guarda una ruta larga que serpentea. La complejidad O(V) es la misma; el comportamiento real depende de los datos.»

### Bloque 5 · Ranking: MergeSort, BST, HashMap y archivo (8:30 – 10:30)

1. Pulsa **Ver ranking completo**. Cambia el criterio: *Mayor puntaje* → *Menor tiempo* → *Nombre (A-Z)*.
   > «Cada vez que cambio el criterio, el ranking se ordena con **MergeSort**, que programé de forma recursiva. Hay 6 criterios; el lineamiento pedía ordenar los mejores tiempos, y ese es el criterio *Menor tiempo*. Elegí MergeSort porque es O(n log n) **siempre** y porque es **estable**: si dos jugadores empatan, queda primero el que jugó antes.»
2. Muestra `Ordenamiento.java`, método `mezclar` (línea 55), en especial la línea 67:
   > «Este `< 0` es el que hace estable al algoritmo: solo tomo el elemento de la derecha si es estrictamente menor. En un empate tomo el de la izquierda, que es el que llegó antes.»
3. Filtra por dificultad y busca un jugador en **Buscar jugador (HashMap)**.
   > «Buscar un jugador por nombre es O(1) en promedio con el HashMap. La clave es el nombre en minúsculas y sin espacios, así *Ana* y *ana* son la misma persona. En el experimento, con 20 000 jugadores, el HashMap fue 276 veces más rápido que recorrer la lista.»
4. Vuelve a la ventana principal y señala el **Top 5**.
   > «El Top 5 no se ordena: sale del **árbol binario de búsqueda** con un recorrido **inorden inverso** (derecha, raíz, izquierda), que entrega los puntajes de mayor a menor y se detiene al juntar 5.»
5. Muestra `ArbolBST.java`, `insertar` (línea 46):
   > «Insertar es recursivo: si el dato es menor o igual baja a la izquierda; si es mayor, a la derecha. Cuesta O(h), la altura del árbol. Con datos aleatorios h es del orden de log n; si los puntajes llegaran ordenados, el árbol se degeneraría en una lista. Lo medí: con 3 000 puntajes la altura fue 24 con datos aleatorios y 3 000 con datos ordenados.»
6. Archivo:
   > «Todo se guarda en `datos/puntajes.csv`, una partida por línea, separada por punto y coma. Si una línea está dañada, se ignora y se cuenta, y el juego carga las demás.»

### Bloque 6 · Recursividad (10:30 – 12:00)

> «Uso la recursividad en cuatro lugares reales del juego, no como ejercicio aparte.»

1. Muestra `GeneradorLaberinto.excavar` (línea 67):
   > «Para generar el laberinto: abro la celda actual, mezclo las 4 direcciones con Fisher-Yates y, por cada vecina que siga cerrada, derribo la pared del medio y **me llamo a mí mismo** desde esa vecina. El **caso base** es implícito: cuando ya no quedan vecinas cerradas, el método termina y la ejecución regresa a la llamada anterior. Eso es *backtracking*. El resultado es un laberinto perfecto: exactamente un camino entre dos casillas. Luego abro algunas paredes extra (6, 8 o 10 %) para que haya varios caminos y se note la diferencia entre DFS y BFS.»
2. Muestra `ResolverDFSRecursivo.buscar` (línea 68):
   > «Caso base 1: pared o casilla visitada, devuelve `false`. Caso base 2: llegué a la salida, devuelve `true`. Caso recursivo: pruebo las 4 direcciones; si alguna llega, agrego mi casilla al inicio del camino. Como un laberinto enorme podría agotar la pila de llamadas, capturo `StackOverflowError` y muestro un mensaje claro.»
3. Menciona los otros dos usos: **MergeSort** (divide y vencerás: el caso base es un tramo de 0 o 1 elementos) y los métodos del **BST** (`insertar`, `altura`, recorridos, `contarMayores`; el caso base es el nodo `null`).

### Bloque 7 · Arquitectura (12:00 – 13:00) *(recortable)*

Abre `docs/diagramas/arquitectura.png` (o la figura 1 del informe).

> «El proyecto sigue **Modelo-Vista-Controlador**. El modelo y las estructuras no conocen la interfaz; la vista solo dibuja; el controlador recibe las teclas y los botones y llama al modelo. Gracias a eso, las 131 pruebas ejecutan todo el modelo sin abrir una ventana.
>
> Los tres algoritmos de búsqueda aplican el patrón **Strategy**: extienden la clase abstracta `AlgoritmoBusqueda` y el controlador los usa sin saber cuál es. Agregar uno nuevo, por ejemplo A*, sería escribir una sola clase.
>
> Está organizado en 8 paquetes: `app`, `vista`, `controlador`, `modelo`, `algoritmos`, `servicio`, `persistencia` y `estructuras`, sin dependencias circulares.»

### Bloque 8 · Pruebas, errores y experimentos (13:00 – 14:15)

1. En una terminal: `.\pruebas.bat`. Muestra el final: **131 pruebas aprobadas, 0 fallidas**.
   > «Las pruebas cubren cada estructura (pila vacía, orden LIFO y FIFO, inserción en ambos extremos), el generador, DFS y BFS en un laberinto de ejemplo y en 90 laberintos aleatorios, MergeSort contra Burbuja, la partida, el ranking con su archivo y las validaciones.»
2. En el juego, escribe un nombre inválido (por ejemplo `Ana;1`) y pulsa **Nuevo laberinto**.
   > «Los datos inválidos se rechazan con un mensaje claro y el juego sigue funcionando. El punto y coma no se permite porque es el separador del archivo.»
3. Experimentos (muestra la sección 13 del informe):
   > «Medí lo que dice la teoría. Con 20 000 puntajes, MergeSort tardó 3.4 milisegundos y Burbuja 1.2 segundos: unas 360 veces más. Al duplicar n, MergeSort crece un poco más del doble y Burbuja unas cuatro veces, que es justo la diferencia entre O(n log n) y O(n²).»

### Bloque 9 · Cierre (14:15 – 15:00)

Muestra el README en GitHub.

> «En resumen: el juego cumple todos los requisitos del lineamiento con siete estructuras, MergeSort, cuatro usos de recursividad, interfaz gráfica, arquitectura MVC y 131 pruebas. Lo más importante que aprendí es que **no existe una estructura perfecta, sino una adecuada para cada operación**: el mismo ranking usa una lista para el historial, un árbol para el Top 5 y una tabla hash para buscar jugadores. Todo está en el repositorio con el README, el informe, los diagramas y las capturas. Muchas gracias; quedo atento a sus preguntas.»

---

## 2. Cómo se cumple cada criterio de la rúbrica

| Criterio (puntos) | Qué mostrar o decir | Dónde está |
|---|---|---|
| Requisitos funcionales (10) | Juego en Java con interfaz; todo lo de la propuesta 1: jugar, resolver automáticamente, laberintos aleatorios, 3 niveles, cronómetro, ranking | Bloques 3 a 5; informe secciones 6 y 11 |
| Estructuras de datos, mínimo 3 (20) | 7 estructuras; 4 propias (Pila, Cola, ListaDoble, ArbolBST), genéricas y con nodos | `laberinto.estructuras`; informe sección 8 |
| Ordenamiento (12) | MergeSort recursivo y estable, 6 criterios; Burbuja para comparar; experimento | `Ordenamiento.java`; informe 9.1 y 13.4 |
| Recursividad (8) | `excavar`, `buscar`, `mergeSort`, métodos del BST, con su caso base | Bloque 6; informe 9.2 |
| Calidad del código (12) | Paquetes, encapsulamiento, genéricos, enumeraciones, excepción propia, comentarios, nombres en español | Cualquier archivo; informe 7.2 |
| Interfaz (8) | Swing con 5 zonas, 2 diálogos, animaciones, atajos de teclado, estructuras en vivo | Bloques 3 a 5; informe 11 |
| Pruebas y manejo de errores (7) | 131 pruebas; nombre inválido, archivo dañado, recursión profunda | Bloque 8; informe 13.2 |
| Diseño y arquitectura (6) | MVC + Strategy, 8 paquetes, 8 diagramas | Bloque 7; informe 7 |
| Documentación, repositorio e informe (17) | README, informe PDF, diagramas, capturas, commits claros, este guion | GitHub |

---

## 3. Fichas rápidas de cada estructura

Úsalas cuando la docente pregunte «¿dónde usaste X y por qué?». Responde siempre en este orden: **dónde → para qué → operación y costo → por qué no otra.**

| Estructura | Dónde | Operación clave y costo | ¿Por qué no otra? |
|---|---|---|---|
| **Matriz `int[][]`** | `Laberinto.mapa` (0 camino, 1 pared); también `visitado`, `padre`, `pisadas` | `esCamino(f, c)`: O(1) | Una lista de adyacencia obliga a guardar aristas; en una cuadrícula los vecinos se calculan sumando ±1 |
| **Pila** | Deshacer (Z) y retroceder (B) en `Partida`; ruta actual de `ResolverDFS` | `apilar`, `desapilar`, `verCima`: O(1) | Deshacer es LIFO por naturaleza; con un arreglo habría que redimensionar |
| **Cola** | Frontera de `ResolverBFS` (pistas y camino óptimo) | `encolar`, `desencolar`: O(1) con referencias `frente` y `fin` | Con una pila sería DFS y se pierde la garantía del camino más corto; con un arreglo, sacar del frente es O(n) |
| **Lista doble** | Recorrido del jugador (repetición), orden de visita y camino de cada algoritmo, historial del ranking | `agregarFinal`, `agregarInicio`: O(1); `getSiguiente` / `getAnterior`: O(1) | Una lista simple no retrocede en O(1); un `ArrayList` inserta al inicio en O(n) |
| **Árbol BST** | `GestorPuntajes.arbolRanking`, ordenado por puntos | `insertar`: O(h); Top 5: O(h + 5); posición: `contarMayores` | Ordenar todo para ver 5 cuesta O(n log n) cada vez; el árbol ya está ordenado al insertar |
| **HashMap** | `GestorPuntajes.jugadores`: nombre → perfil del jugador | `get`, `put`, `containsKey`: O(1) en promedio, O(n) en el peor caso | Recorrer la lista es O(n): 276 veces más lento con 20 000 jugadores |
| **Grafo implícito** | La cuadrícula: casillas libres = vértices, vecinas libres = aristas | Vecinos de una casilla: O(1) | No hace falta guardarlo: se deduce de la matriz |

---

## 4. Números que conviene saber de memoria

| Dato | Valor |
|---|---|
| Estructuras | 7 (4 propias) |
| Usos de recursividad | 4 |
| Pruebas | 131 aprobadas, 0 fallidas |
| Código | 40 clases, 8 paquetes, unas 4 750 líneas |
| Niveles (matriz / casillas libres V) | Fácil 17 × 25 / 197 · Medio 25 × 37 / 448 · Difícil 35 × 53 / 927 |
| Puntaje base | 1000 / 2000 / 3000 |
| Puntaje | `max(10, round(base × min(1, óptimo / movimientos)) − 2 × segundos − 100 × pistas)` |
| Ejemplo de puntaje | Medio, 80 movimientos, óptimo 80, 16 s, sin pistas: 2000 − 32 = **1968** |
| Pistas | Máximo 3, 5 casillas cada una, −100 puntos |
| DFS con camino más largo que BFS | 76 % (Fácil), 95 % (Medio), 98 % (Difícil) |
| Exceso de DFS cuando falla | +48 %, +64 %, +83 % |
| Pico de la pila (DFS) / de la cola (BFS) | 84 / 7, 142 / 12, 223 / 20 |
| MergeSort vs Burbuja (20 000 puntajes) | 3.4 ms vs 1 210 ms (≈ 360 veces) |
| Altura del BST con 3 000 puntajes | 24 (aleatorios) vs 3 000 (ordenados) |
| HashMap vs lista (20 000 jugadores) | 0.9 ms vs 250 ms (≈ 276 veces) |
| Ejemplo 7 × 7 | DFS: 12 pasos, pico 16 · BFS: 8 pasos, pico 3 · ambos visitan 18 casillas |

---

## 5. Cómo explicar cualquier algoritmo en 5 pasos

En la revisión te pueden pedir que expliques un algoritmo. Usa siempre esta estructura:

1. **Qué hace**, en una frase.
2. **Qué estructura usa** y por qué esa.
3. **Paso a paso con un ejemplo pequeño**: el laberinto de 7 × 7 del informe (figura 10, tablas 8 y 9) o los 6 puntajes de la tabla 6.
4. **Complejidad** temporal y espacial, y qué parte del código la provoca.
5. **Qué pasaría si cambio algo** (por ejemplo, la pila por una cola).

**Ejemplo con BFS:**
1. «Encuentra el camino más corto desde la entrada hasta la salida.»
2. «Usa una cola, porque atiende las casillas en el orden en que se descubren: primero las de distancia 1, luego las de distancia 2…»
3. «Encolo la entrada (1,1). La saco, encolo sus vecinas libres (1,2) y (2,1) y anoto que su padre es (1,1). Saco (1,2)… La primera vez que saco la salida, termino. Para armar el camino sigo `padre[]` desde la salida hacia atrás e inserto cada casilla al inicio de la lista: (5,1) ← (5,2) ← … ← (1,1), 8 pasos.»
4. «Cada casilla entra a la cola una sola vez y revisa 4 vecinas: O(V + E) = O(V). En espacio, las matrices `visitado` y `padre` ocupan O(V).»
5. «Si cambio la cola por una pila, exploraría en profundidad: sería DFS y ya no garantizaría el camino más corto.»

---

## 6. Preguntas probables y respuestas

### Sobre las estructuras

**¿Por qué programaste tu propia pila y cola en vez de usar `Stack` o `LinkedList` de Java?**
Para demostrar que entiendo cómo funcionan por dentro: nodos, referencias y el costo O(1) de cada operación. Además, `Stack` de Java hereda de `Vector`, que permite acceder por índice (rompe la idea de LIFO) y está sincronizado, lo que la hace más lenta. Solo usé `HashMap` del JDK, que es la tabla hash que estudiamos en clase.

**¿Por qué una lista doblemente enlazada y no una simple?**
Por la repetición: para retroceder un paso necesito `getAnterior()` en O(1). Con una lista simple tendría que recorrer desde el inicio (O(n)). También me permite `agregarInicio` y `agregarFinal` en O(1) gracias a las referencias `inicio` y `fin`.

**¿Dónde está el grafo? No veo una clase Grafo.**
Es un grafo **implícito**: la matriz ya lo define. Cada casilla libre es un vértice y sus vecinas libres (arriba, derecha, abajo, izquierda) son sus aristas. Los vecinos se calculan con `posicion.mover(direccion)` y `laberinto.esCamino(vecino)`, en O(1), sin guardar una lista de adyacencia.

**¿Por qué un BST si ya ordenas con MergeSort?**
Porque responden consultas distintas. El Top 5 se muestra siempre en la pantalla; con el árbol sale en O(h + 5) sin ordenar nada. MergeSort se usa cuando el usuario quiere ver el ranking completo por **otro** criterio (tiempo, movimientos, nombre…), y el árbol solo está ordenado por puntos.

**¿Qué pasa si el árbol se degenera?**
Si los puntajes llegaran en orden creciente, cada nodo colgaría a la derecha del anterior y el árbol sería una lista: altura n y operaciones O(n). Lo medí: con 3 000 puntajes ordenados la altura fue 3 000. En el juego los puntajes llegan en orden cronológico, que no tiene relación con los puntos, así que el caso normal es el aleatorio (altura 24 con 3 000). La solución sería un árbol AVL; está en el trabajo futuro.

**¿Cómo maneja `HashMap` las colisiones?**
Con encadenamiento: cada cubeta guarda una lista de pares clave-valor. Cuando el factor de carga supera 0.75, duplica la tabla y redistribuye las claves. Desde Java 8, si una cubeta acumula muchas colisiones, la convierte en un árbol para que el peor caso no sea tan malo.

**¿Por qué la clave del HashMap es el nombre en minúsculas?**
Para que «Ana», «ana» y «Ana » sean el mismo jugador. Uso `nombre.trim().toLowerCase()`.

### Sobre los algoritmos

**¿Por qué BFS garantiza el camino más corto y DFS no?**
BFS procesa las casillas por capas de distancia: todas las de distancia 1, luego las de distancia 2, etc. La primera vez que llega a la salida lo hace por el camino con menos pasos. DFS sigue una dirección hasta el fondo y se queda con el primer camino que encuentra, aunque sea largo.

**¿Por qué BFS marca la casilla como visitada al encolarla y no al sacarla?**
Para que ninguna casilla entre dos veces a la cola. Si la marcara al sacarla, dos vecinas podrían encolar la misma casilla y la cola crecería sin necesidad.

**¿Cuál es la complejidad de DFS y BFS?**
O(V + E) en tiempo, porque cada casilla entra una vez a la estructura y cada conexión se revisa un número constante de veces. En una cuadrícula cada casilla tiene como máximo 4 vecinas, así que E ≤ 2V y queda O(V). En espacio también O(V): la matriz `visitado` y, en el peor caso, la pila o la cola.

**¿En qué se diferencia el DFS iterativo del recursivo?**
En dónde vive la pila. El iterativo usa mi clase `Pila`; el recursivo usa la pila de llamadas de Java, y cada llamada activa es una casilla de la ruta. Exploran en el mismo orden y devuelven el mismo camino (una prueba lo comprueba en 90 laberintos). El recursivo puede agotar la pila de llamadas en laberintos muy grandes; por eso capturo `StackOverflowError`.

**¿Por qué el orden de las direcciones es arriba, derecha, abajo, izquierda?**
Es una convención (el orden de las agujas del reloj). Cambia el camino que encuentra DFS, pero no el largo del camino de BFS, que siempre es el mínimo. Si quiere, lo cambio en vivo (sección 7.1).

**¿Cómo se genera el laberinto?**
Con *backtracking* recursivo: desde una celda, mezclo las 4 direcciones (Fisher-Yates) y excavo hacia cada vecina que siga cerrada, derribando la pared del medio. Eso produce un laberinto perfecto (un solo camino entre dos casillas). Después abro algunas paredes al azar (6 %, 8 % o 10 % según el nivel) para que existan varios caminos.

**¿Por qué abres paredes extra?**
Porque en un laberinto perfecto hay un solo camino entre la entrada y la salida, y entonces DFS y BFS siempre devolverían el mismo. Con ciclos aparecen caminos alternativos y se ve que DFS no garantiza el más corto. Hay una prueba que comprueba que en laberintos perfectos ambos coinciden.

**¿Por qué MergeSort y no QuickSort o `Arrays.sort`?**
Porque MergeSort es O(n log n) en **todos** los casos, mientras que QuickSort puede caer en O(n²); porque es **estable**, y en un ranking el desempate justo es que quede primero quien lo logró antes; y porque es recursivo, lo que también suma al requisito de recursividad. No usé `Arrays.sort` porque el objetivo era implementar el algoritmo.

**¿Qué significa que un ordenamiento sea estable? Dame un ejemplo.**
Que los elementos iguales conservan su orden original. En la tabla 6 del informe, Luis (1200) jugó antes que Carlos (1200): después de ordenar por puntos, Luis sigue antes que Carlos.

**¿Cuál es la complejidad espacial de MergeSort?**
O(n) por el arreglo auxiliar, que reservo **una sola vez** y reutilizo en todas las mezclas, más O(log n) de la pila de llamadas.

**¿Qué hace `contarMayores` y por qué es eficiente?**
Cuenta cuántos puntajes son mayores que el mío; mi posición es ese número + 1. Si el nodo actual no es mayor que el mío, todo su subárbol izquierdo tampoco lo es, así que lo descarto (poda) y solo bajo a la derecha.

### Sobre el diseño, las pruebas y los errores

**¿Qué es MVC y qué ganaste con él?**
Separar los datos y las reglas (modelo) de lo que se dibuja (vista) y de quien recibe los eventos (controlador). Gané que las 131 pruebas ejecutan todo el modelo sin abrir ventanas, y que pude rediseñar la interfaz sin tocar los algoritmos.

**¿Qué es el patrón Strategy en tu proyecto?**
`ResolverDFS`, `ResolverDFSRecursivo` y `ResolverBFS` extienden la clase abstracta `AlgoritmoBusqueda` y tienen el mismo método `resolver`. El controlador, la animación, la comparación y las pruebas trabajan con `AlgoritmoBusqueda` sin saber cuál es. Agregar A* sería una clase más.

**¿Cómo hiciste las pruebas sin JUnit?**
Con una clase propia, `PruebasLaberinto`, que tiene métodos `verificar` y `verificarIgual`, imprime `[OK]` o `[FALLA]` y cuenta los resultados. Así no hace falta ninguna librería externa. Se ejecuta con `pruebas.bat`.

**¿Qué pasa si el archivo de puntajes está dañado o no existe?**
Si no existe, el ranking empieza vacío y el archivo se crea con la primera partida ganada. Si una línea tiene un número de campos distinto de 8 o números inválidos, se ignora y se cuenta; las demás se cargan. Si el archivo está bloqueado, se captura `IOException`: el puntaje queda en memoria y se avisa al usuario.

**¿Qué pasa si desapilo una pila vacía?**
Se lanza `EstructuraVaciaException`, una excepción propia, en lugar de un `NullPointerException`. Hay pruebas para eso.

**¿Por qué una partida asistida no entra al ranking?**
Porque si el jugador usa DFS o BFS para ver la solución, el puntaje dejaría de ser justo. *Comparar* no marca la partida como asistida, porque ejecuta los algoritmos desde la entrada y solo muestra estadísticas, no el camino desde la posición del jugador.

**¿Qué mejorarías?**
Un árbol AVL para que la altura sea siempre O(log n); el algoritmo A* con una cola de prioridad (montículo); y mi propia tabla hash con encadenamiento para compararla con `HashMap`.

---

## 7. Modificaciones en vivo (probadas)

Todas se probaron sobre una copia del proyecto antes de escribir este guion: se aplicó el cambio, se compiló y se corrieron las pruebas. El resultado indicado es el que salió de verdad.

**Procedimiento para cualquier cambio:**
1. Haz el cambio en VS Code y guarda (`Ctrl` + `S`).
2. Ejecuta `.\pruebas.bat` (recompila todo y corre las pruebas).
3. Cierra el juego y ábrelo otra vez con `.\ejecutar.bat`, que siempre recompila antes de abrir.
4. Explica qué cambió y **por qué** falló o no falló una prueba.
5. Para volver al original: `git restore src test` (o `Ctrl` + `Z` en VS Code).

> Si una prueba falla después de tu cambio, **no es un error tuyo**: es la prueba haciendo su trabajo. Explica qué comportamiento verificaba esa prueba y que tu cambio lo alteró a propósito.

### 7.1 Cambiar el orden en que se exploran las direcciones

- **Archivo:** `src/laberinto/modelo/Direccion.java`, líneas 12 a 15.
- **Cambio:** intercambia `ARRIBA(-1, 0),` y `ABAJO(1, 0),` para que el orden sea ABAJO, DERECHA, ARRIBA, IZQUIERDA.
- **Resultado probado:** `130 pruebas aprobadas, 1 fallidas`. Falla `DFS encuentra un camino más largo (12 pasos, prueba primero DERECHA) (esperado: 12, obtenido: 8)`.
- **Qué decir:** «Los tres algoritmos recorren `Direccion.values()`, así que el orden del `enum` es el orden de exploración. En el laberinto de ejemplo, ahora DFS prueba primero ABAJO y encuentra por casualidad el camino corto de 8 pasos. La prueba que falla es justamente la que documentaba que, con el orden anterior, DFS tomaba el camino largo. BFS no cambia: su camino sigue siendo el más corto.»
- **Si te piden que la prueba pase:** en `test/laberinto/pruebas/PruebasLaberinto.java`, línea 294, cambia el 12 esperado por 8 y el texto a «(8 pasos, prueba primero ABAJO)».

### 7.2 Cambiar la penalización por tiempo

- **Archivo:** `src/laberinto/modelo/Partida.java`, línea 20.
- **Cambio:** `PENALIZACION_POR_SEGUNDO = 2;` → `PENALIZACION_POR_SEGUNDO = 5;`
- **Resultado probado:** `131 pruebas aprobadas, 0 fallidas`.
- **Qué decir:** «La fórmula está en `calcularPuntos` (línea 135) y usa la constante, no un número escrito a mano; por eso un solo cambio afecta a todo el juego. Con el ejemplo de la figura 18, 16 segundos restarían 80 puntos en vez de 32: 2000 − 80 = 1920.»

### 7.3 Permitir más pistas

- **Archivo:** `src/laberinto/modelo/Partida.java`, línea 19.
- **Cambio:** `MAXIMO_PISTAS = 3;` → `MAXIMO_PISTAS = 5;`
- **Resultado probado:** `130 pruebas aprobadas, 1 fallidas`. Falla `la cuarta pista se rechaza`.
- **Qué decir:** «La prueba verificaba la regla de 3 pistas; ahora la cuarta se acepta, así que el cambio funciona y la prueba lo detecta.» Para que pase: en `PruebasLaberinto.java`, línea 464, la prueba debería pedir la sexta pista en lugar de la cuarta.
- **Variante sin pruebas que fallen:** `src/laberinto/controlador/ControladorJuego.java`, línea 53, `CASILLAS_PISTA = 5;` → `8;`. Cada pista marca 8 casillas. Resultado probado: 131 aprobadas.

### 7.4 Agregar un criterio de ordenamiento

- **Archivo:** `src/laberinto/modelo/CriterioOrden.java`.
- **Cambio 1** (lista de constantes): el `;` final de `FECHA` pasa a ser una coma y se agrega una constante:

  ```java
  FECHA("Más recientes"),
  PISTAS("Menos pistas");
  ```

- **Cambio 2** (dentro del `switch` de `comparar`, antes de `default:`):

  ```java
  case PISTAS:
      return Integer.compare(a.getPistas(), b.getPistas());   // menos pistas primero
  ```

- **Resultado probado:** `132 pruebas aprobadas, 0 fallidas`. Hay una prueba más porque las pruebas recorren **todos** los criterios con `CriterioOrden.values()` y verifican que MergeSort deje el arreglo ordenado.
- **Qué decir:** «No toqué MergeSort: el algoritmo recibe el criterio y llama a `comparar`. El nuevo criterio aparece solo en el combo del ranking, porque el diálogo se llena con `CriterioOrden.values()`.»

### 7.5 Cambiar la regla de empates del BST

- **Archivo:** `src/laberinto/estructuras/ArbolBST.java`, línea 52.
- **Cambio:** `if (dato.compareTo(nodo.getDato()) <= 0) {` → `if (dato.compareTo(nodo.getDato()) < 0) {`
- **Resultado probado:** `130 pruebas aprobadas, 1 fallidas`. Falla `en un empate el Top del BST muestra primero a quien jugó antes, igual que MergeSort`.
- **Qué decir:** «Ahora los empates bajan a la derecha. Como el Top 5 se arma con un inorden inverso (primero la derecha), en un empate aparecería primero el que jugó **después**, y el Top 5 no coincidiría con el ranking ordenado por MergeSort. El árbol sigue siendo un BST válido; lo que cambia es el desempate.»

### 7.6 Romper la estabilidad de MergeSort

- **Archivo:** `src/laberinto/algoritmos/Ordenamiento.java`, línea 67.
- **Cambio:** `criterio.comparar(auxiliar[j], auxiliar[i]) < 0` → `criterio.comparar(auxiliar[j], auxiliar[i]) <= 0`
- **Resultado probado:** `129 pruebas aprobadas, 2 fallidas`. Fallan `MergeSort es estable: en el empate queda primero quien jugó antes` y `MergeSort y Burbuja producen el mismo orden`.
- **Qué decir:** «Con `<= 0`, en un empate tomo primero el de la derecha, que llegó después: el algoritmo sigue ordenando, pero deja de ser estable. La segunda prueba falla porque Burbuja sí es estable y ahora los dos dan órdenes distintos en los empates.»

### 7.7 Cambiar el tamaño de un nivel

- **Archivo:** `src/laberinto/modelo/Dificultad.java`, línea 13.
- **Cambio:** `FACIL("Fácil", 8, 12, 0.06, 1000)` → `FACIL("Fácil", 10, 15, 0.06, 1000)`
- **Resultado probado:** `131 pruebas aprobadas, 0 fallidas`.
- **Qué decir:** «Los números son filas y columnas de **celdas**; la matriz mide 2 × celdas + 1 porque entre dos celdas siempre hay una pared. Ahora el Fácil es de 21 × 31. El generador, los algoritmos y el dibujo se adaptan solos porque leen el tamaño de la matriz.»

### 7.8 Si te piden algo que no está aquí

1. Pregunta qué comportamiento quieren ver.
2. Busca la clase con `Ctrl` + `P` en VS Code (todas tienen nombres descriptivos).
3. Haz el cambio mínimo, corre `pruebas.bat` y explica el resultado.
4. **No recomendado en vivo:** cambiar el Top 5 por un Top 10. El panel tiene 5 filas fijas en `PanelInformacion` (línea 114) además de la constante `TOP` del controlador; habría que cambiar tres lugares.

---

## 8. Plan B si algo falla

| Problema | Qué hacer |
|---|---|
| `ejecutar.bat` no compila | Abre el juego ya compilado: `java -jar dist\LaberintoInteligente.jar` |
| La computadora no tiene Java | Muestra las capturas del README en GitHub o la sección 11.4 del informe, y explica con ellas |
| El ranking aparece vacío | Copia los datos de ejemplo (sección 0) y vuelve a abrir el juego |
| La animación es muy lenta | Mueve el control de **velocidad** a la derecha o pulsa **Comparar**, que es instantáneo |
| Te quedas en blanco en una pregunta | Vuelve a la idea central: «la estructura define el algoritmo» y usa el ejemplo de 7 × 7 |
| Una modificación no compila | `Ctrl` + `Z` hasta volver al original, o `git restore src test`, y explica qué intentabas hacer |
