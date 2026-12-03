# Experimentos del Laberinto Inteligente

Salida real de `experimentos.bat` (clase `laberinto.pruebas.ExperimentoAlgoritmos`) ejecutada el 2 de diciembre de 2026 con JDK 27 en Windows 11. Los conteos (casillas, pasos, picos y alturas) son exactos y se repiten con la misma semilla; los tiempos en milisegundos dependen de la computadora y varían entre ejecuciones.

## 1. DFS vs BFS (200 laberintos aleatorios por nivel, semilla 2026)

| Nivel | Matriz | V (casillas libres) | Visitadas DFS | Visitadas BFS | Pasos DFS | Pasos BFS | DFS más largo | Exceso DFS | Pico pila DFS | Pico cola BFS | ms DFS | ms DFS rec. | ms BFS |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Fácil | 17 × 25 | 197 | 101 | 153 | 76.7 | 57.3 | 76 % | +48 % | 84 | 7 | 0.030 | 0.014 | 0.048 |
| Medio | 25 × 37 | 448 | 185 | 384 | 132.1 | 84.6 | 95 % | +64 % | 142 | 12 | 0.011 | 0.011 | 0.044 |
| Difícil | 35 × 53 | 927 | 303 | 860 | 208.8 | 115.1 | 98 % | +83 % | 223 | 20 | 0.030 | 0.020 | 0.069 |

## 2. MergeSort vs Burbuja (puntajes aleatorios, mejor de 3 ejecuciones)

| n | MergeSort (ms) | Burbuja (ms) | Burbuja / MergeSort |
|---|---|---|---|
| 1000 | 0.110 | 1.163 | 11× |
| 2000 | 0.242 | 5.033 | 21× |
| 5000 | 0.728 | 34.523 | 47× |
| 10000 | 1.481 | 296.465 | 200× |
| 20000 | 3.358 | 1210.134 | 360× |

## 3. Altura del árbol BST del ranking

| n puntajes | log2(n) | Altura con datos aleatorios | Altura con datos ordenados |
|---|---|---|---|
| 100 | 6.6 | 12 | 100 |
| 1000 | 10.0 | 23 | 1000 |
| 3000 | 11.6 | 24 | 3000 |

## 4. Buscar jugadores: HashMap vs recorrido de lista

| Jugadores | Búsquedas | HashMap (ms) | Lista doble (ms) | Lista / HashMap |
|---|---|---|---|---|
| 1000 | 5000 | 1.102 | 26.465 | 24× |
| 5000 | 5000 | 0.683 | 132.378 | 194× |
| 20000 | 5000 | 0.907 | 249.932 | 276× |
