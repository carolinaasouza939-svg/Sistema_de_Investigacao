package investigacao.ui;

import investigacao.model.Evidencia;

import javax.swing.*;
import java.awt.*;

/** Janela "PROVA ENCONTRADA": mostra a foto da evidência em tamanho grande, como nos jogos de investigação. */
public class ProvaDialog extends JDialog {
    private ProvaDialog(Window dono, Evidencia e, boolean nova) {
        super(dono, nova ? "Prova encontrada" : "Prova", ModalityType.APPLICATION_MODAL);
        PainelBase raiz = new PainelBase() { };
        raiz.setLayout(new BorderLayout(0, 12));
        raiz.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel topo = new JPanel();
        topo.setOpaque(false);
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
        JLabel sobre = Tema.sobretitulo(nova ? "Prova encontrada" : "Arquivo de provas");
        sobre.setAlignmentX(LEFT_ALIGNMENT);
        JLabel titulo = Visual.rotulo(e.getDescricao(), Tema.OURO_CLARO, Tema.serif(Font.BOLD, 24f));
        titulo.setAlignmentX(LEFT_ALIGNMENT);
        topo.add(sobre);
        topo.add(titulo);
        raiz.add(topo, BorderLayout.NORTH);

        raiz.add(new ImagemProva(e, 560, 340), BorderLayout.CENTER);

        JPanel baixo = new JPanel(new BorderLayout(0, 10));
        baixo.setOpaque(false);
        JLabel det = Visual.rotulo(Visual.html(e.getTipo() + "  ·  " + e.getLocalEncontrada()
                + (e.getDetalhe() == null ? "" : "\n" + e.getDetalhe()), 520), Tema.TEXTO, Tema.FONTE);
        baixo.add(det, BorderLayout.CENTER);
        BotaoJogo ok = new BotaoJogo(nova ? "Guardar no caderno" : "Fechar");
        ok.addActionListener(ev -> dispose());
        JPanel b = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        b.setOpaque(false);
        b.add(ok);
        baixo.add(b, BorderLayout.SOUTH);
        raiz.add(baixo, BorderLayout.SOUTH);

        setContentPane(raiz);
        pack();
        setLocationRelativeTo(dono);
    }

    public static void abrir(Window dono, Evidencia e, boolean nova) {
        new ProvaDialog(dono, e, nova).setVisible(true);
    }
}
