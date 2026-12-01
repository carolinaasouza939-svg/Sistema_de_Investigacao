package investigacao.ui;

import javax.swing.*;
import java.awt.*;

/** Base das telas: fundo noturno com brilho e vinheta. */
public abstract class PainelBase extends JPanel {
    protected PainelBase() {
        super(new BorderLayout(0, 14));
        setOpaque(true);
        setBackground(Tema.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);
        Tema.pintarFundo(g, getWidth(), getHeight());
        g.dispose();
    }

    /** Chamado sempre que a tela é exibida, para recarregar os dados. */
    public void atualizar() { }

    protected JPanel cabecalho(String titulo, JComponent direita) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JPanel txt = new JPanel();
        txt.setOpaque(false);
        txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
        txt.add(Tema.sobretitulo("Arquivo criminal"));
        txt.add(Box.createVerticalStrut(2));
        txt.add(Tema.titulo(titulo));
        p.add(txt, BorderLayout.WEST);
        if (direita != null) p.add(direita, BorderLayout.EAST);
        return p;
    }

    protected Window janela() { return SwingUtilities.getWindowAncestor(this); }
}
