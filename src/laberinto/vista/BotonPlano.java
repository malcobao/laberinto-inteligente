package laberinto.vista;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JButton;

/**
 * Botón con diseño plano y esquinas redondeadas.
 * No toma el foco del teclado, así las flechas siempre mueven al jugador.
 */
public class BotonPlano extends JButton {

    private static final long serialVersionUID = 1L;

    private final Color colorFondo;
    private final boolean claro;

    public BotonPlano(String texto, String comando, Color colorFondo, Color colorTexto) {
        super(texto);
        this.colorFondo = colorFondo;
        // Un fondo claro se oscurece al pasar el mouse; uno oscuro se aclara
        this.claro = (colorFondo.getRed() + colorFondo.getGreen() + colorFondo.getBlue()) > 600;
        setActionCommand(comando);
        setForeground(colorTexto);
        setFont(Tema.NEGRITA);
        setFocusable(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
    }

    /** Botón principal (azul). */
    public static BotonPlano primario(String texto, String comando) {
        return new BotonPlano(texto, comando, Tema.PRIMARIO, Color.WHITE);
    }

    /** Botón secundario (gris claro). */
    public static BotonPlano secundario(String texto, String comando) {
        return new BotonPlano(texto, comando, Tema.SECUNDARIO, Tema.TEXTO);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color color = colorFondo;
        if (!isEnabled()) {
            color = Tema.mezclar(colorFondo, Color.WHITE, 0.6);
        } else if (getModel().isPressed()) {
            color = Tema.mezclar(colorFondo, Color.BLACK, 0.2);
        } else if (getModel().isRollover()) {
            color = claro ? Tema.mezclar(colorFondo, Color.BLACK, 0.08) : Tema.mezclar(colorFondo, Color.WHITE, 0.15);
        }
        g2.setColor(color);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        g2.dispose();
        super.paintComponent(g);   // dibuja el texto encima
    }
}
