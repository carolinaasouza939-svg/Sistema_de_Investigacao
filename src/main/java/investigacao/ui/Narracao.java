package investigacao.ui;

import javax.swing.*;
import java.awt.*;

/** Caixa de diálogo na parte de baixo da tela (falante + texto digitado). */
public class Narracao extends CardPanel {
    private final JLabel falante = Visual.rotulo(" ", Tema.OURO, Tema.rastro(Tema.sans(Font.BOLD, 11.5f), 0.14f));
    private final JLabel texto = Visual.rotulo(" ", Tema.TEXTO, Tema.FONTE);
    private Timer timer;

    public Narracao() {
        super(new BorderLayout(14, 0));
        setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        setPreferredSize(new Dimension(100, 120));
        Distintivo d = new Distintivo(40, 48);
        JPanel esq = new JPanel(new BorderLayout());
        esq.setOpaque(false);
        esq.add(d, BorderLayout.NORTH);
        add(esq, BorderLayout.WEST);

        JPanel centro = new JPanel(new BorderLayout(0, 4));
        centro.setOpaque(false);
        centro.add(falante, BorderLayout.NORTH);
        texto.setVerticalAlignment(SwingConstants.TOP);
        centro.add(texto, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);
    }

    public void exibir(String quem, String conteudo) {
        if (timer != null) timer.stop();
        falante.setText(quem == null ? " " : quem.toUpperCase());
        timer = Digitacao.digitar(texto, conteudo, 640, null);
    }
}
