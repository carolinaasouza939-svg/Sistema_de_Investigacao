package investigacao.ui;

import investigacao.exception.ValidacaoException;
import investigacao.model.*;
import investigacao.service.JogoService;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** "Sala do tribunal": o jogador monta a acusação (culpado, motivo, método e provas). */
public class AcusacaoDialog extends JDialog {
    private final CasoCriminal caso;
    private final JogoService jogo;
    private final Consumer<Veredito> aoVeredito;
    private final JComboBox<Suspeito> culpado;
    private final JComboBox<String> motivo;
    private final JComboBox<String> metodo;
    private final List<JCheckBox> checks = new ArrayList<>();
    private final List<Evidencia> evidencias = new ArrayList<>();
    private final JLabel erro = Visual.rotulo(" ", new Color(0xFF, 0x6B, 0x6B), Tema.FONTE_NEGRITO);

    private AcusacaoDialog(Window dono, CasoCriminal caso, JogoService jogo, Consumer<Veredito> aoVeredito) {
        super(dono, "Sala do Tribunal", Dialog.ModalityType.APPLICATION_MODAL);
        this.caso = caso;
        this.jogo = jogo;
        this.aoVeredito = aoVeredito;

        culpado = Visual.combo(caso.getSuspeitos());
        motivo = Visual.combo(caso.getSolucao().getMotivos());
        metodo = Visual.combo(caso.getSolucao().getMetodos());

        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(Tema.FUNDO_PAINEL);
        raiz.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));

        int cred = caso.getPartida().getCredibilidade();
        JPanel cab = new JPanel();
        cab.setOpaque(false);
        cab.setLayout(new BoxLayout(cab, BoxLayout.Y_AXIS));
        cab.add(esq(Visual.rotulo("Sala do Tribunal", Tema.TEXTO, Tema.FONTE_TITULO)));
        cab.add(esq(Visual.rotulo("<html>Monte sua acusação com cuidado. Credibilidade: "
                + Hud.coracoes(cred) + "</html>", Tema.TEXTO_SUAVE, Tema.FONTE)));
        raiz.add(cab, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        linha(form, 0, "Quem é o culpado?", culpado);
        linha(form, 1, "Qual foi o motivo?", motivo);
        linha(form, 2, "Como o crime foi cometido?", metodo);

        JPanel lista = new JPanel();
        lista.setOpaque(false);
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        for (Evidencia e : caso.getEvidencias()) {
            JCheckBox cb = Visual.check(e.getDescricao() + "  ( " + e.getTipo() + " )");
            cb.setAlignmentX(LEFT_ALIGNMENT);
            checks.add(cb);
            evidencias.add(e);
            lista.add(cb);
        }
        JScrollPane sp = Visual.rolagem(lista);
        sp.setPreferredSize(new Dimension(420, 150));
        sp.setBorder(BorderFactory.createLineBorder(Tema.BORDA));
        sp.setOpaque(true);
        sp.setBackground(Tema.FUNDO);
        sp.getViewport().setOpaque(true);
        sp.getViewport().setBackground(Tema.FUNDO);
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 3;
        c.gridx = 0;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(8, 0, 4, 0);
        form.add(Visual.rotulo("Quais provas sustentam a acusação? (escolha só as que importam)",
                Tema.TEXTO_SUAVE, Tema.FONTE_NEGRITO), c);
        c.gridy = 4;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 0, 0);
        form.add(sp, c);
        raiz.add(form, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.add(erro, BorderLayout.CENTER);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        BotaoJogo cancelar = new BotaoJogo("Voltar", false);
        cancelar.addActionListener(e -> dispose());
        BotaoJogo acusar = new BotaoJogo("ACUSAR", BotaoJogo.Estilo.PERIGO);
        acusar.addActionListener(e -> acusar());
        botoes.add(cancelar);
        botoes.add(acusar);
        rodape.add(botoes, BorderLayout.EAST);
        raiz.add(rodape, BorderLayout.SOUTH);

        setContentPane(raiz);
        pack();
        setMinimumSize(new Dimension(520, 0));
        setLocationRelativeTo(dono);
    }

    private static JComponent esq(JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        return c;
    }

    private static void linha(JPanel form, int y, String rotulo, JComponent comp) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = y;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 0, 10, 14);
        form.add(Visual.rotulo(rotulo, Tema.TEXTO_SUAVE, Tema.FONTE_NEGRITO), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 10, 0);
        form.add(comp, c);
    }

    private void acusar() {
        Suspeito s = (Suspeito) culpado.getSelectedItem();
        List<Evidencia> provas = new ArrayList<>();
        for (int i = 0; i < checks.size(); i++) if (checks.get(i).isSelected()) provas.add(evidencias.get(i));
        if (s == null) { erro.setText("Escolha um culpado."); return; }
        if (provas.isEmpty()) { erro.setText("Selecione ao menos uma prova."); return; }

        int r = JOptionPane.showConfirmDialog(this,
                "Acusar " + s.getNome() + "?\nVocê tem " + caso.getPartida().getCredibilidade()
                        + " chance(s) de credibilidade.", "Confirmar acusação", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) return;
        try {
            Veredito v = jogo.acusar(caso, s, (String) motivo.getSelectedItem(),
                    (String) metodo.getSelectedItem(), provas);
            dispose();
            aoVeredito.accept(v);
        } catch (ValidacaoException ex) {
            erro.setText(ex.getMessage());
        }
    }

    public static void abrir(Window dono, CasoCriminal caso, JogoService jogo, Consumer<Veredito> aoVeredito) {
        new AcusacaoDialog(dono, caso, jogo, aoVeredito).setVisible(true);
    }
}
