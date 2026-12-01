package investigacao.ui;

import investigacao.model.CasoCriminal;
import investigacao.model.Partida;

import javax.swing.*;
import java.awt.*;

/** Apresentação do caso antes de começar (como o "briefing" de um jogo de investigação). */
public class BriefingDialog extends JDialog {
    private BriefingDialog(Window dono, CasoCriminal caso) {
        super(dono, "Novo caso", Dialog.ModalityType.APPLICATION_MODAL);
        JPanel raiz = new JPanel(new BorderLayout(0, 14));
        raiz.setBackground(Tema.FUNDO_PAINEL);
        raiz.setBorder(BorderFactory.createEmptyBorder(20, 22, 18, 22));

        Capa capa = new Capa(caso.getTema());
        capa.setPreferredSize(new Dimension(520, 150));
        raiz.add(capa, BorderLayout.NORTH);

        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.add(esq(Visual.rotulo("DOSSIÊ CONFIDENCIAL", Tema.OURO, Tema.FONTE_PEQUENA)));
        centro.add(esq(Visual.rotulo(caso.getTitulo(), Tema.TEXTO, Tema.FONTE_TITULO)));
        centro.add(esq(Visual.rotulo(caso.getLocal() + "   ·   Nível: " + caso.getDificuldade(),
                Tema.corDificuldade(caso.getDificuldade()), Tema.FONTE_NEGRITO)));
        centro.add(Box.createVerticalStrut(10));
        centro.add(esq(Visual.rotulo(Visual.html(caso.getDescricao(), 500), Tema.TEXTO, Tema.FONTE)));
        centro.add(Box.createVerticalStrut(12));
        centro.add(esq(Visual.rotulo("OBJETIVO", Tema.TEXTO_SUAVE, Tema.FONTE_PEQUENA)));
        centro.add(esq(Visual.rotulo(Visual.html(
                "• Examine os cenários e interrogue os suspeitos. Cada ação conta para as estrelas.\n"
                        + "• Reúna as " + caso.decisivasTotais() + " provas decisivas escondidas no caso.\n"
                        + "• Acuse o culpado, o motivo e o método. Você tem " + Partida.CREDIBILIDADE_MAXIMA
                        + " chances: cada erro custa credibilidade.", 500), Tema.TEXTO, Tema.FONTE)));
        raiz.add(centro, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rodape.setOpaque(false);
        BotaoJogo comecar = new BotaoJogo("Começar investigação");
        comecar.addActionListener(e -> dispose());
        rodape.add(comecar);
        raiz.add(rodape, BorderLayout.SOUTH);

        setContentPane(raiz);
        pack();
        setLocationRelativeTo(dono);
    }

    private static JComponent esq(JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        return c;
    }

    public static void abrir(Window dono, CasoCriminal caso) {
        new BriefingDialog(dono, caso).setVisible(true);
        caso.getPartida().setBriefingVisto(true);
    }
}
