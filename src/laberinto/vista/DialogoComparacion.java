package laberinto.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import laberinto.algoritmos.ResultadoBusqueda;

/**
 * Compara los tres algoritmos sobre el MISMO laberinto: tabla con números,
 * gráfico de barras y una conclusión escrita a partir de los resultados.
 */
public class DialogoComparacion extends JDialog implements ActionListener {

    private static final long serialVersionUID = 1L;

    public DialogoComparacion(JFrame padre, ResultadoBusqueda[] resultados, Color[] colores, int casillasLibres) {
        super(padre, "Comparación de algoritmos: DFS vs BFS", true);

        int pasosMinimos = Integer.MAX_VALUE;
        for (ResultadoBusqueda r : resultados) {
            if (r.encontroCamino() && r.getPasos() < pasosMinimos) {
                pasosMinimos = r.getPasos();
            }
        }

        // --- Tabla ---
        String[] columnas = {"Algoritmo", "Estructura", "Casillas visitadas", "% del laberinto",
            "Pasos del camino", "Pico en estructura", "Tiempo (ms)", "¿Camino más corto?"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        for (ResultadoBusqueda r : resultados) {
            String esMinimo;
            if (r.getPasos() == pasosMinimos) {
                esMinimo = "Sí";
            } else {
                esMinimo = "No (+" + Math.round((r.getPasos() - pasosMinimos) * 100.0 / pasosMinimos) + " %)";
            }
            modelo.addRow(new Object[] {
                r.getAlgoritmo(), r.getEstructura(), r.getCeldasVisitadas(),
                Math.round(r.getCeldasVisitadas() * 100.0 / casillasLibres) + " %",
                r.getPasos(), r.getMaximoEnEstructura(), String.format("%.3f", r.getTiempoMilisegundos()), esMinimo
            });
        }
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(28);
        tabla.setFont(Tema.NORMAL);
        tabla.getTableHeader().setFont(Tema.NEGRITA);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setEnabled(false);
        DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
        centrado.setHorizontalAlignment(SwingConstants.CENTER);
        for (int c = 2; c < columnas.length; c++) {
            tabla.getColumnModel().getColumn(c).setCellRenderer(centrado);
        }
        tabla.getColumnModel().getColumn(1).setPreferredWidth(170);
        JScrollPane desplazamiento = new JScrollPane(tabla);
        desplazamiento.setPreferredSize(new Dimension(900, 28 * resultados.length + 32));
        desplazamiento.setBorder(BorderFactory.createLineBorder(Tema.BORDE));

        // --- Conclusión ---
        ResultadoBusqueda dfs = resultados[0];
        ResultadoBusqueda bfs = resultados[resultados.length - 1];
        String conclusion = "<html><div style='width:860px'>"
                + "<b>BFS</b> recorre el laberinto por capas de distancia gracias a la <b>Cola (FIFO)</b>; por eso garantiza el "
                + "camino más corto: <b>" + bfs.getPasos() + " pasos</b> visitando " + bfs.getCeldasVisitadas() + " casillas.<br>"
                + "<b>DFS</b> avanza hasta el fondo de cada pasillo usando una <b>Pila (LIFO)</b> y retrocede en los callejones: "
                + "encontró un camino de <b>" + dfs.getPasos() + " pasos</b> visitando " + dfs.getCeldasVisitadas() + " casillas.<br>"
                + "DFS iterativo y DFS recursivo exploran en el mismo orden: la recursión usa la pila de llamadas de Java en lugar de una pila propia.<br>"
                + "<b>Complejidad de los tres:</b> tiempo O(V + E) = O(V) y espacio O(V), con V = " + casillasLibres
                + " casillas libres. La diferencia no está en el orden de crecimiento sino en el <i>orden de exploración</i>."
                + "</div></html>";
        JLabel etiquetaConclusion = Tema.etiqueta(conclusion, Tema.NORMAL, Tema.TEXTO);
        etiquetaConclusion.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDE), BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        etiquetaConclusion.setOpaque(true);
        etiquetaConclusion.setBackground(Color.WHITE);

        BotonPlano cerrar = BotonPlano.primario("Cerrar", "CERRAR");
        cerrar.addActionListener(this);
        JPanel filaCerrar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        filaCerrar.setOpaque(false);
        filaCerrar.add(cerrar);

        JPanel sur = new JPanel(new BorderLayout(0, 10));
        sur.setOpaque(false);
        sur.add(etiquetaConclusion, BorderLayout.CENTER);
        sur.add(filaCerrar, BorderLayout.SOUTH);

        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(Tema.FONDO);
        raiz.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        raiz.add(desplazamiento, BorderLayout.NORTH);
        raiz.add(new GraficoBarras(resultados, colores, casillasLibres), BorderLayout.CENTER);
        raiz.add(sur, BorderLayout.SOUTH);
        setContentPane(raiz);
        pack();
        setLocationRelativeTo(padre);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        dispose();
    }

    /** Barras horizontales: casillas visitadas (claro) y pasos del camino (oscuro). */
    private static class GraficoBarras extends JPanel {

        private static final long serialVersionUID = 1L;

        private final ResultadoBusqueda[] resultados;
        private final Color[] colores;
        private final int maximo;

        GraficoBarras(ResultadoBusqueda[] resultados, Color[] colores, int maximo) {
            this.resultados = resultados;
            this.colores = colores;
            this.maximo = Math.max(1, maximo);
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(Tema.BORDE));
            setPreferredSize(new Dimension(900, 60 + resultados.length * 62));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int izquierda = 150;
            int derecha = 70;
            int anchoBarras = getWidth() - izquierda - derecha;
            g2.setFont(Tema.NEGRITA);
            g2.setColor(Tema.TEXTO);
            g2.drawString("Casillas visitadas (barra clara) y pasos del camino (barra oscura), escala: " + maximo + " casillas libres",
                    16, 26);

            int y = 46;
            for (int i = 0; i < resultados.length; i++) {
                ResultadoBusqueda r = resultados[i];
                Color color = colores[i];
                g2.setFont(Tema.NEGRITA);
                g2.setColor(Tema.TEXTO);
                g2.drawString(r.getAlgoritmo(), 16, y + 22);

                int anchoVisitadas = (int) (anchoBarras * (r.getCeldasVisitadas() / (double) maximo));
                int anchoPasos = (int) (anchoBarras * ((r.getPasos() + 1) / (double) maximo));
                g2.setColor(Tema.mezclar(color, Color.WHITE, 0.6));
                g2.fillRoundRect(izquierda, y, Math.max(4, anchoVisitadas), 20, 8, 8);
                g2.setColor(color);
                g2.fillRoundRect(izquierda, y + 24, Math.max(4, anchoPasos), 20, 8, 8);

                g2.setFont(Tema.PEQUENA);
                g2.setColor(Tema.TEXTO);
                g2.drawString(r.getCeldasVisitadas() + " visitadas", izquierda + anchoVisitadas + 8, y + 15);
                g2.drawString(r.getPasos() + " pasos", izquierda + anchoPasos + 8, y + 24 + 15);
                y += 62;
            }
            g2.dispose();
        }
    }
}
