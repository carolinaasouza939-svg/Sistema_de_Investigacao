package investigacao.ui;

import javax.swing.*;
import java.awt.*;

/** Tela provisória para menus ainda não implementados. */
public class EmBrevePanel extends PainelBase {
    public EmBrevePanel(String titulo) {
        super();
        add(cabecalho(titulo, null), BorderLayout.NORTH);
        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);
        JPanel caixa = new JPanel();
        caixa.setOpaque(false);
        caixa.setLayout(new BoxLayout(caixa, BoxLayout.Y_AXIS));
        Distintivo d = new Distintivo(80, 92);
        d.setAlignmentX(CENTER_ALIGNMENT);
        JLabel l = Visual.rotulo("Em construção", Tema.TEXTO_SUAVE, Tema.FONTE_SUBTITULO);
        l.setAlignmentX(CENTER_ALIGNMENT);
        caixa.add(d);
        caixa.add(Box.createVerticalStrut(12));
        caixa.add(l);
        centro.add(caixa);
        add(centro, BorderLayout.CENTER);
    }
}
