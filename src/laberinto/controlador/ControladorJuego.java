package laberinto.controlador;

import java.awt.Color;
import java.awt.Component;
import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.swing.Timer;
import javax.swing.text.JTextComponent;

import laberinto.algoritmos.AlgoritmoBusqueda;
import laberinto.algoritmos.GeneradorLaberinto;
import laberinto.algoritmos.ResolverBFS;
import laberinto.algoritmos.ResolverDFS;
import laberinto.algoritmos.ResolverDFSRecursivo;
import laberinto.algoritmos.ResultadoBusqueda;
import laberinto.estructuras.ListaDoble;
import laberinto.estructuras.NodoDoble;
import laberinto.modelo.Dificultad;
import laberinto.modelo.Direccion;
import laberinto.modelo.Jugador;
import laberinto.modelo.Laberinto;
import laberinto.modelo.Partida;
import laberinto.modelo.Posicion;
import laberinto.modelo.Puntaje;
import laberinto.servicio.GestorPuntajes;
import laberinto.vista.Comandos;
import laberinto.vista.PanelInformacion;
import laberinto.vista.Tema;
import laberinto.vista.VentanaPrincipal;

/**
 * CONTROLADOR del patrón MVC.
 *
 * Recibe lo que hace el usuario (botones y teclado), actualiza el modelo
 * (Partida, GestorPuntajes), ejecuta los algoritmos y le dice a la vista qué
 * mostrar. Usa dos temporizadores de Swing:
 *  - reloj: suma un segundo a la partida.
 *  - animacion: muestra paso a paso la exploración de DFS/BFS y la repetición.
 */
public class ControladorJuego implements ActionListener, KeyEventDispatcher {

    /** Qué está mostrando la animación en este momento. */
    private enum Fase { NINGUNA, EXPLORANDO, TRAZANDO, REPITIENDO }

    private static final int TOP = 5;
    private static final int CASILLAS_PISTA = 5;
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final VentanaPrincipal vista;
    private final GestorPuntajes gestor;
    private final GeneradorLaberinto generador;

    // Estrategias de búsqueda (patrón Strategy)
    private final AlgoritmoBusqueda dfs = new ResolverDFS();
    private final AlgoritmoBusqueda dfsRecursivo = new ResolverDFSRecursivo();
    private final AlgoritmoBusqueda bfs = new ResolverBFS();

    private final Timer reloj;
    private final Timer animacion;
    private final Timer avisoVictoria;

    private Partida partida;
    private Fase fase = Fase.NINGUNA;
    private ResultadoBusqueda resultadoActual;
    private NodoDoble<Posicion> cursorAnimacion;    // nodo de la lista que se está animando
    private int contadorAnimacion;
    private NodoDoble<Posicion> cursorRepeticion;    // posición de la repetición (lista doble)
    private int pasoRepeticion;
    private Puntaje ultimoPuntaje;

    public ControladorJuego(VentanaPrincipal vista, GestorPuntajes gestor, GeneradorLaberinto generador) {
        this.vista = vista;
        this.gestor = gestor;
        this.generador = generador;
        this.reloj = new Timer(1000, this);
        this.animacion = new Timer(40, this);
        this.avisoVictoria = new Timer(250, this);
        this.avisoVictoria.setRepeats(false);
    }

    /** Conecta los eventos y crea la primera partida. */
    public void iniciar() {
        vista.conectar(this);
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(this);
        nuevaPartida();
        actualizarRanking();
    }

    // ------------------------------------------------------------------ eventos

    @Override
    public void actionPerformed(ActionEvent e) {
        Object fuente = e.getSource();
        if (fuente == reloj) {
            partida.sumarSegundo();
            vista.setTiempo(partida.getSegundos());
            return;
        }
        if (fuente == animacion) {
            avanzarAnimacion();
            return;
        }
        if (fuente == avisoVictoria) {
            mostrarResultadoFinal();
            return;
        }
        String comando = e.getActionCommand();
        if (comando == null) {
            return;
        }
        switch (comando) {
            case Comandos.NUEVO:
                nuevaPartida();
                break;
            case Comandos.DESHACER:
                deshacer();
                break;
            case Comandos.BIFURCACION:
                volverABifurcacion();
                break;
            case Comandos.PISTA:
                pedirPista();
                break;
            case Comandos.RESOLVER_DFS:
                resolver(dfs, Tema.DFS);
                break;
            case Comandos.RESOLVER_DFS_RECURSIVO:
                resolver(dfsRecursivo, Tema.DFS_RECURSIVO);
                break;
            case Comandos.RESOLVER_BFS:
                resolver(bfs, Tema.BFS);
                break;
            case Comandos.COMPARAR:
                comparar();
                break;
            case Comandos.LIMPIAR:
                limpiar();
                break;
            case Comandos.REPETIR:
                reproducirRepeticion();
                break;
            case Comandos.PASO_ANTERIOR:
                moverRepeticion(-1);
                break;
            case Comandos.PASO_SIGUIENTE:
                moverRepeticion(1);
                break;
            case Comandos.RANKING:
                vista.mostrarRanking(gestor);
                break;
            case Comandos.AYUDA:
                vista.mostrarAyuda();
                break;
            default:
                break;
        }
        vista.enfocarLaberinto();
    }

    /**
     * Recibe TODAS las teclas antes que los componentes, así las flechas
     * mueven al jugador aunque el foco esté en un botón o en la lista.
     * Devuelve true si la tecla fue usada por el juego.
     */
    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        if (e.getID() != KeyEvent.KEY_PRESSED || !vista.isActive()) {
            return false;                                   // hay un diálogo abierto
        }
        Component foco = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        if (foco instanceof JTextComponent) {
            return false;                                   // está escribiendo su nombre
        }
        return procesarTecla(e.getKeyCode());
    }

    /** Ejecuta la acción de una tecla. Devuelve true si la tecla pertenece al juego. */
    public boolean procesarTecla(int codigoTecla) {
        switch (codigoTecla) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                mover(Direccion.ARRIBA);
                return true;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                mover(Direccion.ABAJO);
                return true;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                mover(Direccion.IZQUIERDA);
                return true;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                mover(Direccion.DERECHA);
                return true;
            case KeyEvent.VK_Z:
                deshacer();
                return true;
            case KeyEvent.VK_B:
                volverABifurcacion();
                return true;
            case KeyEvent.VK_H:
                pedirPista();
                return true;
            case KeyEvent.VK_N:
                nuevaPartida();
                return true;
            case KeyEvent.VK_F1:
                vista.mostrarAyuda();
                return true;
            default:
                return false;
        }
    }

    // ------------------------------------------------------------------ partida

    private void nuevaPartida() {
        String nombre;
        try {
            nombre = Jugador.validarNombre(vista.getNombreJugador());
        } catch (IllegalArgumentException ex) {
            vista.mostrarError("Nombre no válido", ex.getMessage());
            return;
        }
        detenerAnimacion();
        reloj.stop();
        Dificultad dificultad = vista.getDificultad();
        Laberinto laberinto = generador.generar(dificultad);
        partida = new Partida(laberinto, dificultad, nombre);
        resultadoActual = null;
        cursorRepeticion = null;
        pasoRepeticion = 0;
        vista.mostrarPartidaNueva(partida);
        vista.setPasoRepeticion(0, 0);
        vista.setMensaje("Nuevo laberinto " + dificultad + " de " + laberinto.getFilas() + " × " + laberinto.getColumnas()
                + ". Llega de la E a la S con las flechas o W A S D.");
        actualizarEstructuras();
    }

    private void mover(Direccion direccion) {
        if (partida == null) {
            return;
        }
        if (partida.estaTerminada()) {
            vista.setMensaje("La partida terminó. Pulsa N o \"Nuevo laberinto\" para jugar otra vez.");
            return;
        }
        if (fase == Fase.REPITIENDO || cursorRepeticion != null) {
            detenerRepeticion();
        }
        if (!partida.mover(direccion)) {
            vista.setMensajeAviso("¡Pared! Por ahí no se puede pasar.");
            return;
        }
        if (!reloj.isRunning()) {
            reloj.start();
        }
        vista.limpiarPista();
        vista.actualizarPartida(partida);
        vista.setMensaje("Posición " + partida.getPosicionJugador() + ". La pila de deshacer tiene "
                + partida.getTamanoPilaDeshacer() + " elementos.");
        actualizarEstructuras();
        if (partida.estaTerminada()) {
            terminarPartida();
        }
    }

    private void deshacer() {
        if (partida == null) {
            return;
        }
        if (partida.deshacer()) {
            vista.actualizarPartida(partida);
            vista.setMensaje("Deshacer: se desapiló " + partida.getPosicionJugador() + ". Quedan "
                    + partida.getTamanoPilaDeshacer() + " en la pila.");
            actualizarEstructuras();
        } else {
            vista.setMensajeAviso(partida.estaTerminada() ? "La partida ya terminó."
                    : "No hay pasos para deshacer: la pila está vacía.");
        }
    }

    private void volverABifurcacion() {
        if (partida == null) {
            return;
        }
        int pasos = partida.deshacerHastaBifurcacion();
        if (pasos == 0) {
            vista.setMensajeAviso("No hay pasos para retroceder.");
            return;
        }
        vista.actualizarPartida(partida);
        vista.setMensaje("Retrocediste " + pasos + " pasos desapilando hasta " + partida.getPosicionJugador()
                + " (backtracking, como DFS).");
        actualizarEstructuras();
    }

    /** Pista: BFS desde la posición del jugador y se muestran los próximos pasos. */
    private void pedirPista() {
        if (partida == null || partida.estaTerminada()) {
            return;
        }
        if (!partida.usarPista()) {
            vista.setMensajeAviso("Ya usaste las " + Partida.MAXIMO_PISTAS + " pistas de esta partida.");
            return;
        }
        Laberinto laberinto = partida.getLaberinto();
        ResultadoBusqueda resultado = bfs.resolver(laberinto, partida.getPosicionJugador(), laberinto.getSalida());
        ListaDoble<Posicion> proximos = new ListaDoble<>();
        NodoDoble<Posicion> aux = resultado.getCamino().getInicio();
        if (aux != null) {
            aux = aux.getSiguiente();                       // la primera casilla es donde ya está
        }
        while (aux != null && proximos.tamano() < CASILLAS_PISTA) {
            proximos.agregarFinal(aux.getDato());
            aux = aux.getSiguiente();
        }
        vista.mostrarPista(proximos);
        vista.actualizarPartida(partida);
        vista.setMensaje("Pista (BFS desde tu posición): la salida está a " + resultado.getPasos()
                + " pasos. Te quedan " + partida.getPistasRestantes() + " pistas (-100 pts cada una).");
    }

    private void terminarPartida() {
        reloj.stop();
        Laberinto laberinto = partida.getLaberinto();
        // El camino óptimo se calcula con BFS desde la entrada
        int caminoOptimo = bfs.resolver(laberinto, laberinto.getInicio(), laberinto.getSalida()).getPasos();
        ultimoPuntaje = partida.crearPuntaje(caminoOptimo, LocalDateTime.now().format(FORMATO_FECHA));
        vista.actualizarPartida(partida);
        vista.setMensaje("¡Llegaste a la salida en " + ultimoPuntaje.getTiempoFormateado() + " con "
                + partida.getMovimientos() + " movimientos!");
        avisoVictoria.restart();   // se muestra el resultado un instante después, cuando ya se ve la ficha en la S
    }

    private void mostrarResultadoFinal() {
        String avisoArchivo = null;
        int posicion = 0;
        if (!partida.esAsistida()) {
            try {
                gestor.registrar(ultimoPuntaje);
            } catch (IOException ex) {
                avisoArchivo = "El puntaje quedó en memoria, pero no se pudo guardar en "
                        + gestor.getRutaArchivo() + ": " + ex.getMessage();
            }
            posicion = gestor.posicionEnRanking(ultimoPuntaje);
            actualizarRanking();
        }
        actualizarEstructuras();
        vista.mostrarResultado(ultimoPuntaje, posicion, gestor.getCantidadPartidas(), partida.esAsistida(), avisoArchivo);
    }

    // ------------------------------------------------------------------ algoritmos

    /** Ejecuta un algoritmo desde la posición del jugador y anima su exploración. */
    private void resolver(AlgoritmoBusqueda algoritmo, Color color) {
        if (partida == null) {
            return;
        }
        detenerAnimacion();
        detenerRepeticion();
        Laberinto laberinto = partida.getLaberinto();
        Posicion origen = partida.estaTerminada() ? laberinto.getInicio() : partida.getPosicionJugador();
        ResultadoBusqueda resultado;
        try {
            resultado = algoritmo.resolver(laberinto, origen, laberinto.getSalida());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            vista.mostrarError("No se pudo resolver", ex.getMessage());
            return;
        }
        // Si la partida sigue en juego, ya vio la solución: no entra al ranking
        partida.marcarAsistida();
        resultadoActual = resultado;
        vista.limpiarPista();
        vista.iniciarExploracion(color, resultado.getCeldasVisitadas());
        cursorAnimacion = resultado.getOrdenVisita().getInicio();
        contadorAnimacion = 0;
        fase = Fase.EXPLORANDO;
        animacion.setDelay(vista.getRetardoAnimacion());
        animacion.start();
        vista.setMensaje(algoritmo.getNombre() + " con " + algoritmo.getEstructura() + ": explorando desde "
                + origen + "...");
        actualizarEstructuras();
    }

    /** Un paso del temporizador de animación. */
    private void avanzarAnimacion() {
        if (fase == Fase.REPITIENDO) {
            avanzarRepeticion();
            return;
        }
        animacion.setDelay(vista.getRetardoAnimacion());
        int pasos = vista.getPasosPorTick();
        for (int i = 0; i < pasos && fase != Fase.NINGUNA; i++) {
            if (fase == Fase.EXPLORANDO) {
                vista.marcarExplorada(cursorAnimacion.getDato(), ++contadorAnimacion);
                cursorAnimacion = cursorAnimacion.getSiguiente();
                if (cursorAnimacion == null) {
                    // Terminó la exploración: ahora se dibuja el camino
                    fase = Fase.TRAZANDO;
                    cursorAnimacion = resultadoActual.getCamino().getInicio();
                    contadorAnimacion = 0;
                    vista.setCamino(resultadoActual.getCamino());
                    if (cursorAnimacion == null) {
                        terminarAnimacion();
                    }
                }
            } else if (fase == Fase.TRAZANDO) {
                vista.setPasosCaminoVisibles(++contadorAnimacion);
                cursorAnimacion = cursorAnimacion.getSiguiente();
                if (cursorAnimacion == null) {
                    terminarAnimacion();
                }
            }
        }
        vista.repintarLaberinto();
    }

    private void terminarAnimacion() {
        animacion.stop();
        fase = Fase.NINGUNA;
        ResultadoBusqueda r = resultadoActual;
        vista.setMensaje(String.format("%s con %s: visitó %d casillas, camino de %d pasos, pico en la estructura: %d, tiempo: %.3f ms.",
                r.getAlgoritmo(), r.getEstructura(), r.getCeldasVisitadas(), r.getPasos(),
                r.getMaximoEnEstructura(), r.getTiempoMilisegundos()));
    }

    private void detenerAnimacion() {
        if (fase == Fase.EXPLORANDO || fase == Fase.TRAZANDO) {
            animacion.stop();
            fase = Fase.NINGUNA;
        }
    }

    /** Corre los tres algoritmos sobre el mismo laberinto (de E a S) y muestra la comparación. */
    private void comparar() {
        if (partida == null) {
            return;
        }
        Laberinto laberinto = partida.getLaberinto();
        AlgoritmoBusqueda[] algoritmos = {dfs, dfsRecursivo, bfs};
        ResultadoBusqueda[] resultados = new ResultadoBusqueda[algoritmos.length];
        try {
            for (int i = 0; i < algoritmos.length; i++) {
                resultados[i] = algoritmos[i].resolver(laberinto, laberinto.getInicio(), laberinto.getSalida());
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            vista.mostrarError("No se pudo comparar", ex.getMessage());
            return;
        }
        Color[] colores = {Tema.DFS, Tema.DFS_RECURSIVO, Tema.BFS};
        vista.mostrarComparacion(resultados, colores, laberinto.contarCaminos());
    }

    private void limpiar() {
        detenerAnimacion();
        detenerRepeticion();
        resultadoActual = null;
        vista.limpiarSuperposiciones();
        vista.setMensaje("Se limpiaron las marcas de los algoritmos.");
        actualizarEstructuras();
    }

    // ------------------------------------------------------------------ repetición (lista doble)

    private void reproducirRepeticion() {
        if (partida == null) {
            return;
        }
        detenerAnimacion();
        vista.limpiarSuperposiciones();
        cursorRepeticion = partida.getRecorrido().getInicio();
        pasoRepeticion = 0;
        vista.setFantasma(cursorRepeticion.getDato());
        actualizarEtiquetaRepeticion();
        fase = Fase.REPITIENDO;
        animacion.setDelay(Math.max(60, vista.getRetardoAnimacion() * 2));
        animacion.start();
        vista.setMensaje("Repetición: se recorre la lista doble con getSiguiente(), un nodo por paso.");
    }

    private void avanzarRepeticion() {
        if (cursorRepeticion != null && cursorRepeticion.getSiguiente() != null) {
            cursorRepeticion = cursorRepeticion.getSiguiente();
            pasoRepeticion++;
            vista.setFantasma(cursorRepeticion.getDato());
            actualizarEtiquetaRepeticion();
        } else {
            animacion.stop();
            fase = Fase.NINGUNA;
            vista.setMensaje("Fin de la repetición. Usa « y » para revisar paso a paso (getAnterior / getSiguiente).");
        }
    }

    /** Avanza (+1) o retrocede (-1) un paso: O(1) gracias a los punteros de la lista doble. */
    private void moverRepeticion(int sentido) {
        if (partida == null) {
            return;
        }
        detenerAnimacion();
        if (fase == Fase.REPITIENDO) {
            animacion.stop();
            fase = Fase.NINGUNA;
        }
        if (cursorRepeticion == null) {
            vista.limpiarSuperposiciones();
            cursorRepeticion = partida.getRecorrido().getInicio();
            pasoRepeticion = 0;
        } else if (sentido > 0 && cursorRepeticion.getSiguiente() != null) {
            cursorRepeticion = cursorRepeticion.getSiguiente();
            pasoRepeticion++;
        } else if (sentido < 0 && cursorRepeticion.getAnterior() != null) {
            cursorRepeticion = cursorRepeticion.getAnterior();
            pasoRepeticion--;
        }
        vista.setFantasma(cursorRepeticion.getDato());
        actualizarEtiquetaRepeticion();
        vista.setMensaje("Repetición en el paso " + pasoRepeticion + ": " + cursorRepeticion.getDato() + ".");
    }

    private void detenerRepeticion() {
        if (fase == Fase.REPITIENDO) {
            animacion.stop();
            fase = Fase.NINGUNA;
        }
        cursorRepeticion = null;
        vista.setFantasma(null);
    }

    private void actualizarEtiquetaRepeticion() {
        vista.setPasoRepeticion(pasoRepeticion, partida.getRecorrido().tamano() - 1);
    }

    // ------------------------------------------------------------------ paneles de información

    private void actualizarRanking() {
        vista.actualizarTop(gestor.obtenerMejores(TOP));
    }

    /** Muestra en vivo el estado de cada estructura de datos. */
    private void actualizarEstructuras() {
        if (partida == null) {
            return;
        }
        Laberinto laberinto = partida.getLaberinto();
        vista.setDatoEstructura(PanelInformacion.MATRIZ, laberinto.getFilas() + " × " + laberinto.getColumnas());
        Posicion cima = partida.getCimaPilaDeshacer();
        vista.setDatoEstructura(PanelInformacion.PILA, partida.getTamanoPilaDeshacer()
                + (cima == null ? "" : "  · cima " + cima));
        vista.setDatoEstructura(PanelInformacion.LISTA, partida.getRecorrido().tamano() + " nodos");
        if (resultadoActual == null) {
            vista.setDatoEstructura(PanelInformacion.ALGORITMO, "—");
            vista.setDatoEstructura(PanelInformacion.PICO, "—");
            vista.setDatoEstructura(PanelInformacion.VISITADAS, "—");
        } else {
            vista.setDatoEstructura(PanelInformacion.ALGORITMO, resultadoActual.getAlgoritmo());
            vista.setDatoEstructura(PanelInformacion.PICO, String.valueOf(resultadoActual.getMaximoEnEstructura()));
            vista.setDatoEstructura(PanelInformacion.VISITADAS, resultadoActual.getCeldasVisitadas()
                    + " de " + laberinto.contarCaminos());
        }
        vista.setDatoEstructura(PanelInformacion.ARBOL, gestor.getNodosArbol() + " nodos · alt. " + gestor.getAlturaArbol());
        vista.setDatoEstructura(PanelInformacion.HASH, gestor.getCantidadJugadores() + " claves");
        vista.setDatoEstructura(PanelInformacion.HISTORIAL, gestor.getCantidadPartidas() + " partidas");
    }
}
