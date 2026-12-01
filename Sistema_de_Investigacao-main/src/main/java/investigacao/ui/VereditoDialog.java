package investigacao.ui;

import investigacao.model.CasoCriminal;
import investigacao.model.Veredito;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** Resultado da acusação: carimbo animado, estrelas, pontos e a explicação do caso. */
public class VereditoDialog extends JDialog {
    private Timer digitando;

    private VereditoDialog(Window dono, CasoCriminal caso, Veredito v,
                           Runnable aoRelatorio, Runnable aoVoltar, Runnable aoReiniciar) {
        super(dono, "Veredito", Dialog.ModalityType.APPLICATION_MODAL);
        JPanel raiz = new JPanel(new BorderLayout(0, 10));
        raiz.setBackground(Tema.FUNDO_PAINEL);
        raiz.setBorder(BorderFactory.createEmptyBorder(18, 26, 18, 26));

        Carimbo carimbo;
        if (v.isSucesso()) carimbo = new Carimbo("CASO", "SOLUCIONADO", Tema.VERDE);
        else if (v.isArquivado()) carimbo = new Carimbo("CASO", "ARQUIVADO", Tema.PERIGO);
        else carimbo = new Carimbo("ACUSAÇÃO", "REJEITADA", Tema.AMARELO);
        raiz.add(carimbo, BorderLayout.NORTH);

        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));

        if (v.isSucesso()) {
            centro.add(centrado(Visual.rotulo("Parabéns, detetive!", Tema.TEXTO, Tema.FONTE_TITULO)));
            centro.add(Box.createVerticalStrut(4));
            centro.add(centrado(Visual.rotulo(Visual.estrelas(v.getEstrelas()), Tema.OURO,
                    new Font("SansSerif", Font.BOLD, 38))));
            centro.add(centrado(Visual.rotulo("+ " + v.getPontos() + " pontos   ·   " + v.getAcoes()
                    + " ações (par " + v.getPar() + ")", Tema.TEXTO_SUAVE, Tema.FONTE_NEGRITO)));
        } else {
            centro.add(centrado(Visual.rotulo(v.getAcertos() + " de " + v.getTotal() + " pontos corretos",
                    Tema.TEXTO, Tema.FONTE_TITULO)));
            JLabel c = Visual.rotulo("<html>Credibilidade: " + Hud.coracoes(v.getCredibilidade()) + "</html>",
                    Tema.TEXTO, new Font("SansSerif", Font.BOLD, 22));
            centro.add(centrado(c));
        }
        centro.add(Box.createVerticalStrut(10));
        int larguraTexto = 480;
        JLabel texto = Visual.rotulo(" ", Tema.TEXTO, Tema.FONTE);
        texto.setVerticalAlignment(SwingConstants.TOP);
        texto.setPreferredSize(new Dimension(larguraTexto, 125));
        texto.setMinimumSize(new Dimension(larguraTexto, 110));
        texto.setMaximumSize(new Dimension(larguraTexto, 220));
        texto.setAlignmentX(CENTER_ALIGNMENT);
        centro.add(texto);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        botoes.setOpaque(false);
        if (v.isSucesso()) {
            botoes.add(botao("Ver relatório", true, aoRelatorio));
            botoes.add(botao("Voltar aos casos", false, aoVoltar));
        } else if (v.isArquivado()) {
            botoes.add(botao("Reiniciar caso", true, aoReiniciar));
            botoes.add(botao("Voltar aos casos", false, aoVoltar));
        } else {
            botoes.add(botao("Continuar investigando", true, null));
        }
        raiz.add(botoes, BorderLayout.SOUTH);

        setContentPane(raiz);
        pack();
        setMinimumSize(new Dimension(540, 0));
        setLocationRelativeTo(dono);

        addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent e) {
                carimbo.iniciar();
                String conteudo = v.isSucesso() ? v.getExplicacao() : v.getMensagem();
                digitando = Digitacao.digitar(texto, conteudo, 410, null);
            }
            @Override public void windowClosed(WindowEvent e) {
                carimbo.parar();
                if (digitando != null) digitando.stop();
            }
        });
    }

    private static JComponent centrado(JComponent c) {
        c.setAlignmentX(CENTER_ALIGNMENT);
        return c;
    }

    private BotaoJogo botao(String texto, boolean cheio, Runnable acao) {
        BotaoJogo b = new BotaoJogo(texto, cheio);
        b.addActionListener(e -> {
            dispose();
            if (acao != null) acao.run();
        });
        return b;
    }

    public static void abrir(Window dono, CasoCriminal caso, Veredito v,
                             Runnable aoRelatorio, Runnable aoVoltar, Runnable aoReiniciar) {
        new VereditoDialog(dono, caso, v, aoRelatorio, aoVoltar, aoReiniciar).setVisible(true);
    }
}
