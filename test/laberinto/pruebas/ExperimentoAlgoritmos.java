package laberinto.pruebas;

import java.util.HashMap;
import java.util.Random;

import laberinto.algoritmos.AlgoritmoBusqueda;
import laberinto.algoritmos.GeneradorLaberinto;
import laberinto.algoritmos.Ordenamiento;
import laberinto.algoritmos.ResolverBFS;
import laberinto.algoritmos.ResolverDFS;
import laberinto.algoritmos.ResolverDFSRecursivo;
import laberinto.algoritmos.ResultadoBusqueda;
import laberinto.estructuras.ArbolBST;
import laberinto.estructuras.ListaDoble;
import laberinto.estructuras.NodoDoble;
import laberinto.modelo.CriterioOrden;
import laberinto.modelo.Dificultad;
import laberinto.modelo.Laberinto;
import laberinto.modelo.Puntaje;

/**
 * Experimentos para el análisis de complejidad del informe.
 * Mide con datos reales lo que la notación Big-O predice.
 *
 * Ejecutar: experimentos.bat
 */
public class ExperimentoAlgoritmos {

    private static final int LABERINTOS_POR_NIVEL = 200;

    public static void main(String[] args) {
        System.out.println("# Experimentos del Laberinto Inteligente");
        experimentoBusquedas();
        experimentoOrdenamiento();
        experimentoArbol();
        experimentoHash();
    }

    /** DFS vs BFS en muchos laberintos aleatorios de cada dificultad. */
    private static void experimentoBusquedas() {
        System.out.println();
        System.out.println("## 1. DFS vs BFS (" + LABERINTOS_POR_NIVEL + " laberintos aleatorios por nivel, semilla 2026)");
        System.out.println();
        System.out.println("| Nivel | Matriz | V (casillas libres) | Visitadas DFS | Visitadas BFS | Pasos DFS | Pasos BFS"
                + " | DFS más largo | Exceso DFS | Pico pila DFS | Pico cola BFS | ms DFS | ms DFS rec. | ms BFS |");
        System.out.println("|---|---|---|---|---|---|---|---|---|---|---|---|---|---|");

        AlgoritmoBusqueda dfs = new ResolverDFS();
        AlgoritmoBusqueda rec = new ResolverDFSRecursivo();
        AlgoritmoBusqueda bfs = new ResolverBFS();
        // Calentamiento de la JVM para que los tiempos sean estables
        GeneradorLaberinto calentamiento = new GeneradorLaberinto(1);
        for (int i = 0; i < 200; i++) {
            Laberinto lab = calentamiento.generar(Dificultad.MEDIO);
            dfs.resolver(lab, lab.getInicio(), lab.getSalida());
            rec.resolver(lab, lab.getInicio(), lab.getSalida());
            bfs.resolver(lab, lab.getInicio(), lab.getSalida());
        }

        GeneradorLaberinto generador = new GeneradorLaberinto(2026);
        for (Dificultad d : Dificultad.values()) {
            double v = 0, visDfs = 0, visBfs = 0, pasDfs = 0, pasBfs = 0, picoPila = 0, picoCola = 0;
            double tDfs = 0, tRec = 0, tBfs = 0, exceso = 0;
            int dfsMasLargo = 0;
            int filas = 0, columnas = 0;
            for (int i = 0; i < LABERINTOS_POR_NIVEL; i++) {
                Laberinto lab = generador.generar(d);
                filas = lab.getFilas();
                columnas = lab.getColumnas();
                ResultadoBusqueda a = dfs.resolver(lab, lab.getInicio(), lab.getSalida());
                ResultadoBusqueda b = rec.resolver(lab, lab.getInicio(), lab.getSalida());
                ResultadoBusqueda c = bfs.resolver(lab, lab.getInicio(), lab.getSalida());
                v += lab.contarCaminos();
                visDfs += a.getCeldasVisitadas();
                visBfs += c.getCeldasVisitadas();
                pasDfs += a.getPasos();
                pasBfs += c.getPasos();
                picoPila += a.getMaximoEnEstructura();
                picoCola += c.getMaximoEnEstructura();
                tDfs += a.getTiempoMilisegundos();
                tRec += b.getTiempoMilisegundos();
                tBfs += c.getTiempoMilisegundos();
                if (a.getPasos() > c.getPasos()) {
                    dfsMasLargo++;
                    exceso += (a.getPasos() - c.getPasos()) * 100.0 / c.getPasos();
                }
            }
            int n = LABERINTOS_POR_NIVEL;
            System.out.printf("| %s | %d × %d | %.0f | %.0f | %.0f | %.1f | %.1f | %d %% | +%.0f %% | %.0f | %.0f | %.3f | %.3f | %.3f |%n",
                    d, filas, columnas, v / n, visDfs / n, visBfs / n, pasDfs / n, pasBfs / n,
                    dfsMasLargo * 100 / n, dfsMasLargo == 0 ? 0 : exceso / dfsMasLargo,
                    picoPila / n, picoCola / n, tDfs / n, tRec / n, tBfs / n);
        }
    }

    /** MergeSort O(n log n) vs Burbuja O(n²) con arreglos de puntajes aleatorios. */
    private static void experimentoOrdenamiento() {
        System.out.println();
        System.out.println("## 2. MergeSort vs Burbuja (puntajes aleatorios, mejor de 3 ejecuciones)");
        System.out.println();
        System.out.println("| n | MergeSort (ms) | Burbuja (ms) | Burbuja / MergeSort |");
        System.out.println("|---|---|---|---|");
        int[] tamanos = {1000, 2000, 5000, 10000, 20000};
        Random aleatorio = new Random(7);
        // Calentamiento
        for (int i = 0; i < 20; i++) {
            Puntaje[] p = arregloAleatorio(2000, aleatorio);
            Ordenamiento.mergeSort(p.clone(), CriterioOrden.PUNTOS);
            Ordenamiento.burbuja(p.clone(), CriterioOrden.PUNTOS);
        }
        for (int n : tamanos) {
            double mejorMerge = Double.MAX_VALUE;
            double mejorBurbuja = Double.MAX_VALUE;
            for (int repeticion = 0; repeticion < 3; repeticion++) {
                Puntaje[] original = arregloAleatorio(n, aleatorio);
                Puntaje[] a = original.clone();
                Puntaje[] b = original.clone();
                long t0 = System.nanoTime();
                Ordenamiento.mergeSort(a, CriterioOrden.PUNTOS);
                long t1 = System.nanoTime();
                Ordenamiento.burbuja(b, CriterioOrden.PUNTOS);
                long t2 = System.nanoTime();
                mejorMerge = Math.min(mejorMerge, (t1 - t0) / 1e6);
                mejorBurbuja = Math.min(mejorBurbuja, (t2 - t1) / 1e6);
            }
            System.out.printf("| %d | %.3f | %.3f | %.0f× |%n", n, mejorMerge, mejorBurbuja, mejorBurbuja / mejorMerge);
        }
    }

    /** Altura del BST: datos aleatorios (≈ log n) vs datos ya ordenados (= n). */
    private static void experimentoArbol() {
        System.out.println();
        System.out.println("## 3. Altura del árbol BST del ranking");
        System.out.println();
        System.out.println("| n puntajes | log2(n) | Altura con datos aleatorios | Altura con datos ordenados |");
        System.out.println("|---|---|---|---|");
        Random aleatorio = new Random(11);
        int[] tamanos = {100, 1000, 3000};
        for (int n : tamanos) {
            ArbolBST<Integer> azar = new ArbolBST<>();
            ArbolBST<Integer> ordenado = new ArbolBST<>();
            for (int i = 0; i < n; i++) {
                azar.insertar(aleatorio.nextInt(1_000_000));
                ordenado.insertar(i);
            }
            System.out.printf("| %d | %.1f | %d | %d |%n", n, Math.log(n) / Math.log(2), azar.altura(), ordenado.altura());
        }
    }

    /** Buscar un jugador: HashMap O(1) promedio vs recorrer una lista O(n). */
    private static void experimentoHash() {
        System.out.println();
        System.out.println("## 4. Buscar jugadores: HashMap vs recorrido de lista");
        System.out.println();
        System.out.println("| Jugadores | Búsquedas | HashMap (ms) | Lista doble (ms) | Lista / HashMap |");
        System.out.println("|---|---|---|---|---|");
        int[] tamanos = {1000, 5000, 20000};
        int busquedas = 5000;
        Random aleatorio = new Random(3);
        for (int n : tamanos) {
            HashMap<String, Integer> mapa = new HashMap<>();
            ListaDoble<String> lista = new ListaDoble<>();
            for (int i = 0; i < n; i++) {
                String nombre = "jugador" + i;
                mapa.put(nombre, i);
                lista.agregarFinal(nombre);
            }
            String[] consultas = new String[busquedas];
            for (int i = 0; i < busquedas; i++) {
                consultas[i] = "jugador" + aleatorio.nextInt(n);
            }
            long t0 = System.nanoTime();
            int encontradosMapa = 0;
            for (String c : consultas) {
                if (mapa.containsKey(c)) {
                    encontradosMapa++;
                }
            }
            long t1 = System.nanoTime();
            int encontradosLista = 0;
            for (String c : consultas) {
                NodoDoble<String> aux = lista.getInicio();
                while (aux != null) {
                    if (aux.getDato().equals(c)) {
                        encontradosLista++;
                        break;
                    }
                    aux = aux.getSiguiente();
                }
            }
            long t2 = System.nanoTime();
            if (encontradosMapa != encontradosLista) {
                System.out.println("Error: los resultados no coinciden");
            }
            double msMapa = (t1 - t0) / 1e6;
            double msLista = (t2 - t1) / 1e6;
            System.out.printf("| %d | %d | %.3f | %.3f | %.0f× |%n", n, busquedas, msMapa, msLista, msLista / msMapa);
        }
    }

    private static Puntaje[] arregloAleatorio(int n, Random aleatorio) {
        Puntaje[] arreglo = new Puntaje[n];
        Dificultad[] niveles = Dificultad.values();
        for (int i = 0; i < n; i++) {
            arreglo[i] = new Puntaje("J" + i, niveles[aleatorio.nextInt(3)], aleatorio.nextInt(3000),
                    aleatorio.nextInt(300), 50, 40, 0, "2026-12-01 10:00");
        }
        return arreglo;
    }
}
