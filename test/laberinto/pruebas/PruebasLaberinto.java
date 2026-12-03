package laberinto.pruebas;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Random;

import laberinto.algoritmos.GeneradorLaberinto;
import laberinto.algoritmos.Ordenamiento;
import laberinto.algoritmos.ResolverBFS;
import laberinto.algoritmos.ResolverDFS;
import laberinto.algoritmos.ResolverDFSRecursivo;
import laberinto.algoritmos.ResultadoBusqueda;
import laberinto.estructuras.ArbolBST;
import laberinto.estructuras.Cola;
import laberinto.estructuras.EstructuraVaciaException;
import laberinto.estructuras.ListaDoble;
import laberinto.estructuras.NodoDoble;
import laberinto.estructuras.Pila;
import laberinto.modelo.CriterioOrden;
import laberinto.modelo.Dificultad;
import laberinto.modelo.Direccion;
import laberinto.modelo.Jugador;
import laberinto.modelo.Laberinto;
import laberinto.modelo.Partida;
import laberinto.modelo.Posicion;
import laberinto.modelo.Puntaje;
import laberinto.persistencia.ArchivoPuntajes;
import laberinto.servicio.GestorPuntajes;

/**
 * Pruebas automáticas del proyecto, sin librerías externas.
 * Cada verificación imprime [OK] o [FALLA]; al final se muestra el resumen
 * y, si algo falló, el programa termina con código 1.
 *
 * Ejecutar: pruebas.bat
 */
public class PruebasLaberinto {

    private static int aprobadas = 0;
    private static int fallidas = 0;

    /**
     * Laberinto de ejemplo con DOS caminos (sirve también como prueba de escritorio):
     *   - por la izquierda: 8 pasos (el más corto, lo encuentra BFS)
     *   - por la derecha: 12 pasos (el que encuentra DFS, porque prueba primero DERECHA)
     */
    static final String[] EJEMPLO = {
        "#######",
        "#E....#",
        "#.###.#",
        "#...#.#",
        "###.#.#",
        "#S....#",
        "#######"
    };

    public static void main(String[] args) {
        System.out.println("=== Pruebas del Laberinto Inteligente ===");
        probarPila();
        probarCola();
        probarListaDoble();
        probarArbolBST();
        probarLaberinto();
        probarGenerador();
        probarBusquedasEnEjemplo();
        probarBusquedasAleatorias();
        probarOrdenamiento();
        probarPartida();
        probarGestorYArchivo();
        probarValidaciones();

        System.out.println();
        System.out.println("Resultado: " + aprobadas + " pruebas aprobadas, " + fallidas + " fallidas.");
        if (fallidas > 0) {
            System.exit(1);
        }
    }

    // ------------------------------------------------------------------ utilidades

    private static void titulo(String texto) {
        System.out.println();
        System.out.println("--- " + texto + " ---");
    }

    private static void verificar(boolean condicion, String descripcion) {
        if (condicion) {
            aprobadas++;
            System.out.println("  [OK]    " + descripcion);
        } else {
            fallidas++;
            System.out.println("  [FALLA] " + descripcion);
        }
    }

    private static void verificarIgual(Object esperado, Object obtenido, String descripcion) {
        boolean iguales = esperado == null ? obtenido == null : esperado.equals(obtenido);
        String texto = String.valueOf(esperado);
        if (iguales && (texto.length() > 60 || texto.contains("\n"))) {
            verificar(true, descripcion);           // valor muy largo: no se imprime
        } else {
            verificar(iguales, descripcion + " (esperado: " + esperado + ", obtenido: " + obtenido + ")");
        }
    }

    private static Puntaje puntaje(String jugador, Dificultad d, int puntos, int segundos, int movimientos, String fecha) {
        return new Puntaje(jugador, d, puntos, segundos, movimientos, Math.max(1, movimientos - 5), 0, fecha);
    }

    // ------------------------------------------------------------------ estructuras

    private static void probarPila() {
        titulo("Pila (LIFO)");
        Pila<Integer> pila = new Pila<>();
        verificar(pila.estaVacia() && pila.tamano() == 0, "una pila nueva está vacía");
        pila.apilar(1);
        pila.apilar(2);
        pila.apilar(3);
        verificarIgual(3, pila.tamano(), "apilar 1, 2, 3 deja 3 elementos");
        verificarIgual(3, pila.verCima(), "la cima es el último apilado");
        verificarIgual("[cima -> 3, 2, 1]", pila.toString(), "toString muestra de la cima al fondo");
        verificarIgual(3, pila.desapilar(), "desapilar devuelve el último (LIFO)");
        verificarIgual(2, pila.desapilar(), "luego el penúltimo");
        verificarIgual(1, pila.tamano(), "queda un elemento");
        pila.desapilar();
        try {
            pila.desapilar();
            verificar(false, "desapilar una pila vacía lanza excepción");
        } catch (EstructuraVaciaException e) {
            verificar(true, "desapilar una pila vacía lanza EstructuraVaciaException: " + e.getMessage());
        }
    }

    private static void probarCola() {
        titulo("Cola (FIFO)");
        Cola<String> cola = new Cola<>();
        verificar(cola.estaVacia(), "una cola nueva está vacía");
        cola.encolar("A");
        cola.encolar("B");
        cola.encolar("C");
        verificarIgual("A", cola.verFrente(), "el frente es el primero en llegar");
        verificarIgual("A", cola.desencolar(), "desencolar devuelve el primero (FIFO)");
        verificarIgual("B", cola.desencolar(), "luego el segundo");
        verificarIgual("C", cola.desencolar(), "luego el tercero");
        verificar(cola.estaVacia(), "después de sacar todo queda vacía");
        cola.encolar("D");
        verificarIgual("D", cola.verFrente(), "se puede volver a encolar tras vaciarla (fin se reinició bien)");
        cola.vaciar();
        try {
            cola.desencolar();
            verificar(false, "desencolar una cola vacía lanza excepción");
        } catch (EstructuraVaciaException e) {
            verificar(true, "desencolar una cola vacía lanza EstructuraVaciaException");
        }
    }

    private static void probarListaDoble() {
        titulo("Lista doblemente enlazada");
        // El mismo ejemplo de la clase: 5, "Hola", 'j'
        ListaDoble<Object> lista = new ListaDoble<>();
        lista.agregarInicio(5);
        lista.agregarFinal("Hola");
        lista.agregarFinal('j');
        verificarIgual("5, Hola, j", lista.mostrarInicioFin(), "mostrarInicioFin recorre con getSiguiente");
        verificarIgual("j, Hola, 5", lista.mostrarFinInicio(), "mostrarFinInicio recorre con getAnterior");
        verificarIgual(3, lista.tamano(), "cantidad = 3");
        verificarIgual("Hola", lista.obtener(1), "obtener(1) devuelve el del medio");
        lista.agregarInicio(0);
        verificarIgual(0, lista.getPrimero(), "agregarInicio cambia el primero");
        verificarIgual('j', lista.eliminarFinal(), "eliminarFinal devuelve el último");
        verificarIgual(0, lista.eliminarInicio(), "eliminarInicio devuelve el primero");
        verificarIgual("5, Hola", lista.mostrarInicioFin(), "quedan 5 y Hola");

        // Recorrer hacia atrás desde el fin, como hace la repetición
        ListaDoble<Integer> numeros = new ListaDoble<>();
        for (int i = 1; i <= 5; i++) {
            numeros.agregarFinal(i);
        }
        StringBuilder alReves = new StringBuilder();
        NodoDoble<Integer> aux = numeros.getFin();
        while (aux != null) {
            alReves.append(aux.getDato());
            aux = aux.getAnterior();
        }
        verificarIgual("54321", alReves.toString(), "recorrido con getFin() y getAnterior()");
        verificarIgual(4, numeros.obtener(3), "obtener(3) busca desde el extremo más cercano");
        try {
            numeros.obtener(5);
            verificar(false, "obtener fuera de rango lanza excepción");
        } catch (IndexOutOfBoundsException e) {
            verificar(true, "obtener fuera de rango lanza IndexOutOfBoundsException");
        }
        numeros.vaciar();
        verificar(numeros.estaVacia() && numeros.getInicio() == null, "vaciar deja inicio y fin en null");
    }

    private static void probarArbolBST() {
        titulo("Árbol binario de búsqueda");
        ArbolBST<Integer> arbol = new ArbolBST<>();
        int[] datos = {50, 30, 70, 20, 40, 60, 80};
        for (int d : datos) {
            arbol.insertar(d);
        }
        ListaDoble<Integer> inorden = new ListaDoble<>();
        arbol.recorridoInorden(inorden);
        verificarIgual("20, 30, 40, 50, 60, 70, 80", inorden.mostrarInicioFin(), "inorden devuelve los datos ordenados");
        verificarIgual(3, arbol.altura(), "altura del árbol balanceado de 7 nodos = 3");
        verificar(arbol.contiene(60) && !arbol.contiene(65), "contiene encuentra 60 y no 65");
        verificarIgual(80, arbol.maximo(), "máximo = nodo más a la derecha");
        verificarIgual(20, arbol.minimo(), "mínimo = nodo más a la izquierda");
        verificarIgual("80, 70, 60", arbol.obtenerMayores(3).mostrarInicioFin(), "obtenerMayores(3) usa inorden inverso");
        verificarIgual(3, arbol.contarMayores(55), "hay 3 datos mayores que 55 (posición 4 en el ranking)");

        // Empate: los iguales van a la izquierda, así el Top respeta el orden de llegada (como MergeSort)
        ArbolBST<Puntaje> conEmpate = new ArbolBST<>();
        Puntaje antes = puntaje("Luis", Dificultad.MEDIO, 1200, 30, 60, "2026-12-01 10:00");
        Puntaje despues = puntaje("Carlos", Dificultad.MEDIO, 1200, 30, 60, "2026-12-01 11:00");
        conEmpate.insertar(puntaje("Ana", Dificultad.MEDIO, 850, 30, 60, "2026-12-01 09:00"));
        conEmpate.insertar(antes);
        conEmpate.insertar(despues);
        ListaDoble<Puntaje> top = conEmpate.obtenerMayores(2);
        verificar(top.getPrimero() == antes && top.getUltimo() == despues,
                "en un empate el Top del BST muestra primero a quien jugó antes, igual que MergeSort");

        ArbolBST<Integer> degenerado = new ArbolBST<>();
        for (int i = 1; i <= 10; i++) {
            degenerado.insertar(i);
        }
        verificarIgual(10, degenerado.altura(), "insertar datos ya ordenados degenera el árbol (altura = n, peor caso O(n))");
        try {
            arbol.insertar(null);
            verificar(false, "insertar null lanza excepción");
        } catch (IllegalArgumentException e) {
            verificar(true, "insertar null lanza IllegalArgumentException");
        }
    }

    // ------------------------------------------------------------------ laberinto

    private static void probarLaberinto() {
        titulo("Laberinto (matriz)");
        Laberinto lab = Laberinto.desdeTexto(EJEMPLO);
        verificar(lab.getFilas() == 7 && lab.getColumnas() == 7, "el ejemplo mide 7 x 7");
        verificarIgual(new Posicion(1, 1), lab.getInicio(), "la entrada está en (1, 1)");
        verificarIgual(new Posicion(5, 1), lab.getSalida(), "la salida está en (5, 1)");
        verificar(lab.esCamino(1, 2) && !lab.esCamino(0, 0) && !lab.esCamino(-1, 3), "esCamino respeta paredes y bordes");
        verificarIgual(18, lab.contarCaminos(), "el ejemplo tiene 18 casillas libres (V = 18)");
        verificarIgual(3, lab.contarVecinosLibres(new Posicion(5, 3)), "(5, 3) es una bifurcación con 3 salidas");
        verificarIgual(String.join("\n", EJEMPLO) + "\n", lab.toString(), "toString reproduce el texto original");
    }

    private static void probarGenerador() {
        titulo("Generador (backtracking recursivo)");
        GeneradorLaberinto generador = new GeneradorLaberinto(2026);
        ResolverBFS bfs = new ResolverBFS();
        for (Dificultad d : Dificultad.values()) {
            Laberinto lab = generador.generar(d.getFilasCeldas(), d.getColumnasCeldas(), 0);
            int celdas = d.getFilasCeldas() * d.getColumnasCeldas();
            verificar(lab.getFilas() == 2 * d.getFilasCeldas() + 1 && lab.getColumnas() == 2 * d.getColumnasCeldas() + 1,
                    d + ": la matriz mide 2*celdas+1");
            // Un laberinto perfecto es un árbol: C celdas + (C - 1) pasos entre ellas
            verificarIgual(2 * celdas - 1, lab.contarCaminos(), d + ": laberinto perfecto = árbol (C celdas + C-1 aristas)");
            boolean bordeCerrado = true;
            for (int c = 0; c < lab.getColumnas(); c++) {
                bordeCerrado &= lab.esPared(0, c) && lab.esPared(lab.getFilas() - 1, c);
            }
            for (int f = 0; f < lab.getFilas(); f++) {
                bordeCerrado &= lab.esPared(f, 0) && lab.esPared(f, lab.getColumnas() - 1);
            }
            verificar(bordeCerrado, d + ": el borde exterior es todo pared");
            ResultadoBusqueda todo = bfs.resolver(lab, lab.getInicio(), lab.getSalida());
            verificar(todo.encontroCamino(), d + ": siempre hay camino de E a S");

            Laberinto conCiclos = generador.generar(d);
            verificar(conCiclos.contarCaminos() > 2 * celdas - 1, d + ": con aperturas extra hay más pasos (ciclos)");
        }
        Laberinto a = new GeneradorLaberinto(7).generar(Dificultad.MEDIO);
        Laberinto b = new GeneradorLaberinto(7).generar(Dificultad.MEDIO);
        verificarIgual(a.toString(), b.toString(), "la misma semilla genera el mismo laberinto (reproducible)");
    }

    private static void probarBusquedasEnEjemplo() {
        titulo("DFS y BFS en el laberinto de ejemplo");
        Laberinto lab = Laberinto.desdeTexto(EJEMPLO);
        ResultadoBusqueda dfs = new ResolverDFS().resolver(lab, lab.getInicio(), lab.getSalida());
        ResultadoBusqueda dfsRec = new ResolverDFSRecursivo().resolver(lab, lab.getInicio(), lab.getSalida());
        ResultadoBusqueda bfs = new ResolverBFS().resolver(lab, lab.getInicio(), lab.getSalida());

        verificarIgual(8, bfs.getPasos(), "BFS encuentra el camino más corto (8 pasos, por la izquierda)");
        verificarIgual(12, dfs.getPasos(), "DFS encuentra un camino más largo (12 pasos, prueba primero DERECHA)");
        verificarIgual(18, dfs.getCeldasVisitadas(), "DFS recorrió las 18 casillas antes de llegar");
        verificarIgual(18, bfs.getCeldasVisitadas(), "BFS también: en un laberinto tan pequeño ambos recorren todo");
        verificarIgual(16, dfs.getMaximoEnEstructura(), "pico de la pila de DFS = 16 (ruta más larga explorada)");
        verificarIgual(16, dfsRec.getMaximoEnEstructura(), "profundidad máxima de la recursión = 16 (igual a la pila)");
        verificarIgual(3, bfs.getMaximoEnEstructura(), "pico de la cola de BFS = 3 (solo guarda la frontera)");
        verificarIgual(dfs.getCamino().mostrarInicioFin(), dfsRec.getCamino().mostrarInicioFin(),
                "DFS iterativo (pila propia) y recursivo (pila de llamadas) dan el mismo camino");
        verificarIgual(dfs.getOrdenVisita().mostrarInicioFin(), dfsRec.getOrdenVisita().mostrarInicioFin(),
                "y exploran exactamente en el mismo orden");
        verificarIgual("(1, 1), (2, 1), (3, 1), (3, 2), (3, 3), (4, 3), (5, 3), (5, 2), (5, 1)",
                bfs.getCamino().mostrarInicioFin(), "camino de BFS reconstruido con la matriz padre");

        Laberinto cerrado = Laberinto.desdeTexto("#####", "#E#S#", "#####");
        ResultadoBusqueda sinCamino = new ResolverBFS().resolver(cerrado, cerrado.getInicio(), cerrado.getSalida());
        verificar(!sinCamino.encontroCamino() && sinCamino.getPasos() == 0, "si la salida está encerrada no hay camino");
        verificar(!new ResolverDFS().resolver(cerrado, cerrado.getInicio(), cerrado.getSalida()).encontroCamino(),
                "DFS también informa que no hay camino");
        try {
            new ResolverBFS().resolver(lab, new Posicion(0, 0), lab.getSalida());
            verificar(false, "buscar desde una pared lanza excepción");
        } catch (IllegalArgumentException e) {
            verificar(true, "buscar desde una pared lanza IllegalArgumentException");
        }
    }

    private static void probarBusquedasAleatorias() {
        titulo("DFS y BFS en 90 laberintos aleatorios");
        GeneradorLaberinto generador = new GeneradorLaberinto(12345);
        boolean bfsNuncaPeor = true;
        boolean recursivoIgual = true;
        boolean caminosValidos = true;
        boolean perfectosIguales = true;
        for (int i = 0; i < 30; i++) {
            for (Dificultad d : Dificultad.values()) {
                Laberinto lab = generador.generar(d);
                ResultadoBusqueda dfs = new ResolverDFS().resolver(lab, lab.getInicio(), lab.getSalida());
                ResultadoBusqueda rec = new ResolverDFSRecursivo().resolver(lab, lab.getInicio(), lab.getSalida());
                ResultadoBusqueda bfs = new ResolverBFS().resolver(lab, lab.getInicio(), lab.getSalida());
                bfsNuncaPeor &= bfs.getPasos() <= dfs.getPasos();
                recursivoIgual &= dfs.getPasos() == rec.getPasos();
                caminosValidos &= caminoValido(lab, dfs) && caminoValido(lab, bfs);

                Laberinto perfecto = generador.generar(d.getFilasCeldas(), d.getColumnasCeldas(), 0);
                int pasosDfs = new ResolverDFS().resolver(perfecto, perfecto.getInicio(), perfecto.getSalida()).getPasos();
                int pasosBfs = new ResolverBFS().resolver(perfecto, perfecto.getInicio(), perfecto.getSalida()).getPasos();
                perfectosIguales &= pasosDfs == pasosBfs;
            }
        }
        verificar(bfsNuncaPeor, "BFS nunca encuentra un camino más largo que DFS");
        verificar(recursivoIgual, "DFS recursivo e iterativo coinciden siempre");
        verificar(caminosValidos, "todos los caminos van de E a S por casillas libres y vecinas");
        verificar(perfectosIguales, "en laberintos perfectos (árbol, camino único) DFS y BFS dan la misma longitud");
    }

    /** El camino empieza en E, termina en S y cada paso va a una casilla vecina libre. */
    private static boolean caminoValido(Laberinto lab, ResultadoBusqueda r) {
        NodoDoble<Posicion> aux = r.getCamino().getInicio();
        if (aux == null || !aux.getDato().equals(lab.getInicio()) || !r.getCamino().getUltimo().equals(lab.getSalida())) {
            return false;
        }
        while (aux.getSiguiente() != null) {
            Posicion a = aux.getDato();
            Posicion b = aux.getSiguiente().getDato();
            int distancia = Math.abs(a.getFila() - b.getFila()) + Math.abs(a.getColumna() - b.getColumna());
            if (distancia != 1 || !lab.esCamino(b)) {
                return false;
            }
            aux = aux.getSiguiente();
        }
        return true;
    }

    // ------------------------------------------------------------------ ordenamiento

    private static void probarOrdenamiento() {
        titulo("Ordenamiento (MergeSort)");
        Random aleatorio = new Random(99);
        Dificultad[] niveles = Dificultad.values();
        for (CriterioOrden criterio : CriterioOrden.values()) {
            Puntaje[] arreglo = new Puntaje[200];
            for (int i = 0; i < arreglo.length; i++) {
                arreglo[i] = puntaje("J" + aleatorio.nextInt(50), niveles[aleatorio.nextInt(3)], aleatorio.nextInt(3000),
                        aleatorio.nextInt(300), 20 + aleatorio.nextInt(200), "2026-12-" + (10 + aleatorio.nextInt(20)) + " 10:00");
            }
            Ordenamiento.mergeSort(arreglo, criterio);
            verificar(Ordenamiento.estaOrdenado(arreglo, criterio), "MergeSort ordena 200 puntajes por " + criterio);
        }

        // Estabilidad: con puntos iguales se conserva el orden de llegada
        Puntaje primero = puntaje("Primero", Dificultad.FACIL, 500, 30, 40, "2026-12-01 10:00");
        Puntaje segundo = puntaje("Segundo", Dificultad.FACIL, 500, 20, 40, "2026-12-01 11:00");
        Puntaje mejor = puntaje("Mejor", Dificultad.FACIL, 900, 50, 40, "2026-12-01 12:00");
        Puntaje[] empate = {primero, segundo, mejor};
        Ordenamiento.mergeSort(empate, CriterioOrden.PUNTOS);
        verificar(empate[0] == mejor && empate[1] == primero && empate[2] == segundo,
                "MergeSort es estable: en el empate queda primero quien jugó antes");

        // MergeSort y Burbuja deben dar exactamente el mismo resultado (ambos son estables)
        Puntaje[] a = new Puntaje[300];
        for (int i = 0; i < a.length; i++) {
            a[i] = puntaje("J" + i, Dificultad.MEDIO, aleatorio.nextInt(100), 10, 30, "2026-12-01");
        }
        Puntaje[] b = a.clone();
        Ordenamiento.mergeSort(a, CriterioOrden.PUNTOS);
        Ordenamiento.burbuja(b, CriterioOrden.PUNTOS);
        boolean iguales = true;
        for (int i = 0; i < a.length; i++) {
            iguales &= a[i] == b[i];
        }
        verificar(iguales, "MergeSort y Burbuja producen el mismo orden");

        Puntaje[] vacio = new Puntaje[0];
        Ordenamiento.mergeSort(vacio, CriterioOrden.TIEMPO);
        verificar(vacio.length == 0, "ordenar un arreglo vacío no falla (caso base)");
        try {
            Ordenamiento.mergeSort(null, CriterioOrden.TIEMPO);
            verificar(false, "ordenar null lanza excepción");
        } catch (IllegalArgumentException e) {
            verificar(true, "ordenar null lanza IllegalArgumentException");
        }
    }

    // ------------------------------------------------------------------ partida

    private static void probarPartida() {
        titulo("Partida (pila deshacer + lista de recorrido)");
        Laberinto lab = Laberinto.desdeTexto(EJEMPLO);
        Partida partida = new Partida(lab, Dificultad.FACIL, "Ana");
        verificar(!partida.mover(Direccion.ARRIBA) && partida.getMovimientos() == 0, "no se puede atravesar una pared");
        partida.sumarSegundo();
        verificarIgual(0, partida.getSegundos(), "el reloj no corre antes del primer movimiento");
        verificar(partida.mover(Direccion.DERECHA), "mover a la derecha es válido");
        verificarIgual(new Posicion(1, 2), partida.getPosicionJugador(), "el jugador está en (1, 2)");
        verificarIgual(1, partida.getTamanoPilaDeshacer(), "se apiló la posición anterior");
        verificar(partida.deshacer(), "deshacer funciona");
        verificarIgual(new Posicion(1, 1), partida.getPosicionJugador(), "volvió a la entrada");
        verificar(!partida.deshacer(), "con la pila vacía no se puede deshacer");
        verificarIgual("(1, 1), (1, 2), (1, 1)", partida.getRecorrido().mostrarInicioFin(), "la lista guarda todos los pasos");
        verificarIgual("(1, 1), (1, 2), (1, 1)", partida.getRecorrido().mostrarFinInicio(), "y se puede leer al revés");

        // Ir por la derecha hasta (5, 2) y volver a la bifurcación (5, 3)
        Direccion[] ruta = {Direccion.DERECHA, Direccion.DERECHA, Direccion.DERECHA, Direccion.DERECHA,
            Direccion.ABAJO, Direccion.ABAJO, Direccion.ABAJO, Direccion.ABAJO,
            Direccion.IZQUIERDA, Direccion.IZQUIERDA, Direccion.IZQUIERDA};
        for (Direccion d : ruta) {
            partida.mover(d);
        }
        verificarIgual(new Posicion(5, 2), partida.getPosicionJugador(), "llegó a (5, 2)");
        verificarIgual(1, partida.deshacerHastaBifurcacion(), "retrocede 1 paso hasta la bifurcación (5, 3)");
        verificarIgual(new Posicion(5, 3), partida.getPosicionJugador(), "quedó en la bifurcación");
        partida.sumarSegundo();
        verificarIgual(1, partida.getSegundos(), "ya iniciada, el reloj suma segundos");
        partida.mover(Direccion.IZQUIERDA);
        partida.mover(Direccion.IZQUIERDA);
        verificar(partida.estaTerminada(), "al pisar la S la partida termina");
        verificar(!partida.mover(Direccion.DERECHA), "terminada, ya no se mueve");

        Partida perfecta = new Partida(lab, Dificultad.FACIL, "Luis");
        Direccion[] corta = {Direccion.ABAJO, Direccion.ABAJO, Direccion.DERECHA, Direccion.DERECHA,
            Direccion.ABAJO, Direccion.ABAJO, Direccion.IZQUIERDA, Direccion.IZQUIERDA};
        for (Direccion d : corta) {
            perfecta.mover(d);
        }
        verificar(perfecta.estaTerminada(), "el camino de BFS llega a la salida en 8 movimientos");
        verificarIgual(1000, perfecta.calcularPuntos(8), "jugada perfecta sin tiempo ni pistas = puntaje base (1000)");
        verificarIgual(100, perfecta.crearPuntaje(8, "hoy").getEficiencia(), "eficiencia 100 %");

        Partida conPistas = new Partida(lab, Dificultad.FACIL, "Carlos");
        verificar(conPistas.usarPista() && conPistas.usarPista() && conPistas.usarPista(), "se pueden usar 3 pistas");
        verificar(!conPistas.usarPista(), "la cuarta pista se rechaza");
    }

    // ------------------------------------------------------------------ ranking y archivo

    private static void probarGestorYArchivo() {
        titulo("Ranking: ListaDoble + ArbolBST + HashMap + archivo");
        File temporal = null;
        try {
            temporal = File.createTempFile("puntajes-prueba", ".csv");
            temporal.delete();   // se empieza sin archivo
            GestorPuntajes gestor = new GestorPuntajes(new ArchivoPuntajes(temporal.getPath()));
            verificarIgual(0, gestor.cargar(), "sin archivo se empieza vacío");
            gestor.registrar(puntaje("Ana", Dificultad.MEDIO, 1500, 60, 90, "2026-12-01 10:00"));
            gestor.registrar(puntaje("Luis", Dificultad.FACIL, 900, 30, 50, "2026-12-01 11:00"));
            gestor.registrar(puntaje("ana", Dificultad.DIFICIL, 2500, 120, 160, "2026-12-01 12:00"));
            gestor.registrar(puntaje("Carlos", Dificultad.MEDIO, 1200, 45, 85, "2026-12-01 13:00"));

            verificarIgual(4, gestor.getCantidadPartidas(), "historial con 4 partidas");
            verificarIgual(3, gestor.getCantidadJugadores(), "HashMap con 3 jugadores (Ana = ana)");
            Jugador ana = gestor.buscarJugador("ANA");
            verificar(ana != null && ana.getPartidas() == 2 && ana.getMejorPuntaje() == 2500,
                    "buscarJugador (HashMap, O(1)) acumula las 2 partidas de Ana");
            verificar(gestor.buscarJugador("Pedro") == null, "un jugador inexistente devuelve null");
            verificarIgual("ana - 2500 pts (Difícil, 02:00), Ana - 1500 pts (Medio, 01:00)",
                    gestor.obtenerMejores(2).mostrarInicioFin(), "el Top 2 sale del BST sin ordenar");
            verificarIgual(3, gestor.posicionEnRanking(puntaje("X", Dificultad.FACIL, 1300, 1, 1, "")),
                    "1300 pts quedaría en la posición 3");
            Puntaje[] medio = gestor.obtenerRanking(CriterioOrden.TIEMPO, Dificultad.MEDIO);
            verificar(medio.length == 2 && medio[0].getJugador().equals("Carlos"), "filtro por dificultad + orden por tiempo");

            GestorPuntajes recargado = new GestorPuntajes(new ArchivoPuntajes(temporal.getPath()));
            recargado.cargar();
            verificarIgual(4, recargado.getCantidadPartidas(), "al volver a abrir se recuperan las 4 partidas del archivo");

            // Se agregan líneas dañadas a mano
            try (Writer escritor = new OutputStreamWriter(new FileOutputStream(temporal, true), StandardCharsets.UTF_8)) {
                escritor.write("linea;rota\n");
                escritor.write("Pedro;MEDIO;mil;10;10;10;0;2026-12-01\n");
            }
            GestorPuntajes conErrores = new GestorPuntajes(new ArchivoPuntajes(temporal.getPath()));
            verificarIgual(2, conErrores.cargar(), "las 2 líneas dañadas se ignoran y se cuentan");
            verificarIgual(4, conErrores.getCantidadPartidas(), "las líneas buenas se cargan igual");
        } catch (IOException e) {
            verificar(false, "error de archivo inesperado: " + e.getMessage());
        } finally {
            if (temporal != null) {
                temporal.delete();
            }
        }
        try {
            ArchivoPuntajes.convertir("Ana;NIVEL_FALSO;1;1;1;1;0;hoy");
            verificar(false, "una dificultad desconocida se rechaza");
        } catch (IllegalArgumentException e) {
            verificar(true, "una dificultad desconocida se rechaza con IllegalArgumentException");
        }
    }

    // ------------------------------------------------------------------ validaciones

    private static void probarValidaciones() {
        titulo("Manejo de errores y validaciones");
        verificarIgual("Ana", Jugador.validarNombre("   Ana  "), "el nombre se limpia de espacios");
        String[] invalidos = {"", "   ", "NombreDemasiadoLargo", "Ana;1", "<b>Ana</b>"};
        for (String nombre : invalidos) {
            try {
                Jugador.validarNombre(nombre);
                verificar(false, "nombre inválido \"" + nombre + "\" se rechaza");
            } catch (IllegalArgumentException e) {
                verificar(true, "nombre inválido \"" + nombre + "\" se rechaza: " + e.getMessage());
            }
        }
        try {
            new Laberinto(6, 7);
            verificar(false, "dimensiones pares se rechazan");
        } catch (IllegalArgumentException e) {
            verificar(true, "dimensiones pares se rechazan: " + e.getMessage());
        }
        try {
            Laberinto.desdeTexto("#####", "#E..#", "#####");
            verificar(false, "un laberinto sin salida 'S' se rechaza");
        } catch (IllegalArgumentException e) {
            verificar(true, "un laberinto sin salida 'S' se rechaza");
        }
        try {
            new GeneradorLaberinto().generar(1, 5, 0);
            verificar(false, "un tamaño muy pequeño se rechaza");
        } catch (IllegalArgumentException e) {
            verificar(true, "el generador rechaza tamaños menores a 2 x 2");
        }
        try {
            new Puntaje("Ana", Dificultad.FACIL, -5, 0, 0, 0, 0, "");
            verificar(false, "puntos negativos se rechazan");
        } catch (IllegalArgumentException e) {
            verificar(true, "un puntaje con valores negativos se rechaza");
        }
    }
}
