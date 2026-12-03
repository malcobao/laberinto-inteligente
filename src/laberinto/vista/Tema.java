package laberinto.vista;

import java.awt.Color;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.FontUIResource;

/**
 * Colores y fuentes de la interfaz en un solo lugar.
 * Cambiar el aspecto del juego = cambiar valores aquí.
 */
public final class Tema {

    private Tema() {
    }

    // Colores generales
    public static final Color FONDO = new Color(0xF1F5F9);
    public static final Color TARJETA = Color.WHITE;
    public static final Color BORDE = new Color(0xE2E8F0);
    public static final Color TEXTO = new Color(0x0F172A);
    public static final Color TEXTO_SECUNDARIO = new Color(0x64748B);
    public static final Color ENCABEZADO = new Color(0x0F172A);
    public static final Color ENCABEZADO_CHIP = new Color(0x1E293B);
    public static final Color PRIMARIO = new Color(0x2563EB);
    public static final Color SECUNDARIO = new Color(0xE2E8F0);
    public static final Color PELIGRO = new Color(0xDC2626);
    public static final Color EXITO = new Color(0x16A34A);

    // Colores del laberinto
    public static final Color PARED = new Color(0x1E293B);
    public static final Color CAMINO = new Color(0xF8FAFC);
    public static final Color JUGADOR = new Color(0xF59E0B);
    public static final Color RASTRO = new Color(0xFEF3C7);
    public static final Color ENTRADA = new Color(0x0EA5E9);
    public static final Color SALIDA = new Color(0x16A34A);
    public static final Color PISTA = new Color(0x22C55E);
    public static final Color FANTASMA = new Color(0x7C3AED);

    // Un color por algoritmo
    public static final Color DFS = new Color(0xEA580C);
    public static final Color DFS_RECURSIVO = new Color(0xC026D3);
    public static final Color BFS = new Color(0x0284C7);

    // Fuentes (si "Segoe UI" no existe, Java usa una equivalente)
    public static final Font TITULO = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font SUBTITULO = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font TITULO_TARJETA = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font NEGRITA = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font PEQUENA = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font CHIP_VALOR = new Font("Segoe UI", Font.BOLD, 17);
    public static final Font MONO = new Font("Consolas", Font.PLAIN, 12);

    /** Mezcla dos colores: t = 0 devuelve a, t = 1 devuelve b. */
    public static Color mezclar(Color a, Color b, double t) {
        double u = Math.max(0, Math.min(1, t));
        int r = (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * u);
        int g = (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * u);
        int bl = (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * u);
        return new Color(r, g, bl);
    }

    /** Borde de las tarjetas: línea gris clara más margen interno. */
    public static Border bordeTarjeta() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                BorderFactory.createEmptyBorder(10, 14, 11, 14));
    }

    /**
     * Fuentes por defecto de Swing (diálogos, tablas, listas). Se llama una vez
     * al iniciar, antes de crear ventanas, para que todo use la misma tipografía.
     */
    public static void aplicarFuentesGlobales() {
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        String[] claves = {"Label.font", "Button.font", "ComboBox.font", "TextField.font", "Table.font",
            "TableHeader.font", "OptionPane.messageFont", "OptionPane.buttonFont", "List.font", "ToolTip.font"};
        for (String clave : claves) {
            UIManager.put(clave, new FontUIResource(NORMAL));
        }
    }

    public static JLabel etiqueta(String texto, Font fuente, Color color) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente);
        etiqueta.setForeground(color);
        return etiqueta;
    }
}
