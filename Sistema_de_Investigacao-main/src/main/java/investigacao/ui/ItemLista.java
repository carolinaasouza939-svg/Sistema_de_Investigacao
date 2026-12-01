package investigacao.ui;

import javax.swing.*;
import java.awt.*;

/** Linha de uma lista: ícone/avatar à esquerda, título e subtítulo. */
public class ItemLista extends CardPanel {
    public ItemLista(JComponent esquerda, String titulo, String subtitulo) {
        super(new BorderLayout(12, 0));
        setBorder(BorderFactory.createEmptyBorder(9, 10, 9, 10));
        add(esquerda, BorderLayout.WEST);

        JPanel texto = new JPanel();
        texto.setOpaque(false);
        texto.setLayout(new BoxLayout(texto, BoxLayout.Y_AXIS));
        JLabel t = Visual.rotulo(titulo, Tema.TEXTO, Tema.FONTE_NEGRITO);
        JLabel s = Visual.rotulo(subtitulo == null ? " " : subtitulo, Tema.TEXTO_SUAVE, Tema.FONTE);
        texto.add(Box.createVerticalGlue());
        texto.add(t);
        texto.add(Box.createVerticalStrut(2));
        texto.add(s);
        texto.add(Box.createVerticalGlue());
        add(texto, BorderLayout.CENTER);
        setPreferredSize(new Dimension(100, 58));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
    }
}
