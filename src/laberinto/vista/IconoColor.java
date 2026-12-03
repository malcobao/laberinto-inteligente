package laberinto.vista;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.Icon;

/** Cuadradito de color para la leyenda (se usa como ícono de un JLabel). */
public class IconoColor implements Icon {

    private final Color color;
    private final int tamano;
    private final boolean circulo;

    public IconoColor(Color color, int tamano, boolean circulo) {
        this.color = color;
        this.tamano = tamano;
        this.circulo = circulo;
    }

    @Override
    public void paintIcon(Component componente, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        if (circulo) {
            g2.fillOval(x, y, tamano, tamano);
        } else {
            g2.fillRoundRect(x, y, tamano, tamano, 4, 4);
        }
        g2.setColor(Tema.mezclar(color, Color.BLACK, 0.25));
        if (circulo) {
            g2.drawOval(x, y, tamano - 1, tamano - 1);
        } else {
            g2.drawRoundRect(x, y, tamano - 1, tamano - 1, 4, 4);
        }
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return tamano;
    }

    @Override
    public int getIconHeight() {
        return tamano;
    }
}
