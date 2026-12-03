package laberinto.vista;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BoxLayout;
import javax.swing.JPanel;

/**
 * Panel blanco con título (y subtítulo opcional) que agrupa controles.
 * Los componentes se agregan uno debajo de otro con agregar().
 */
public class Tarjeta extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JPanel contenido;
    private int fila;

    public Tarjeta(String titulo, String subtitulo) {
        setLayout(new BorderLayout(0, 8));
        setBackground(Tema.TARJETA);
        setBorder(Tema.bordeTarjeta());
        setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel cabecera = new JPanel();
        cabecera.setOpaque(false);
        cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));
        cabecera.add(Tema.etiqueta(titulo, Tema.TITULO_TARJETA, Tema.TEXTO));
        if (subtitulo != null) {
            cabecera.add(Tema.etiqueta(subtitulo, Tema.PEQUENA, Tema.TEXTO_SECUNDARIO));
        }
        add(cabecera, BorderLayout.NORTH);

        contenido = new JPanel(new GridBagLayout());
        contenido.setOpaque(false);
        add(contenido, BorderLayout.CENTER);
    }

    /** Agrega un componente en una nueva fila que ocupa todo el ancho. */
    public void agregar(Component componente) {
        agregar(componente, fila == 0 ? 0 : 6);
    }

    public void agregar(Component componente, int espacioArriba) {
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.gridx = 0;
        restricciones.gridy = fila++;
        restricciones.weightx = 1;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        restricciones.insets = new Insets(espacioArriba, 0, 0, 0);
        contenido.add(componente, restricciones);
    }

    /** En un BoxLayout vertical la tarjeta no se estira más de su alto natural. */
    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}
