package investigacao.ui;

import investigacao.exception.ValidacaoException;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeParseException;

/** Diálogo de formulário no tema escuro, com mensagem de validação. */
public class Formulario extends JDialog {
    private final JPanel campos = new JPanel(new GridBagLayout());
    private final JLabel erro = Visual.rotulo(" ", new Color(0xFF, 0x6B, 0x6B), Tema.FONTE_NEGRITO);
    private final BotaoJogo salvar = new BotaoJogo("Salvar");
    private int linha = 0;

    public Formulario(Window dono, String titulo) {
        super(dono, titulo, Dialog.ModalityType.APPLICATION_MODAL);
        JPanel raiz = new JPanel(new BorderLayout(0, 14));
        raiz.setBackground(Tema.FUNDO_PAINEL);
        raiz.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));
        raiz.add(Visual.rotulo(titulo, Tema.TEXTO, Tema.FONTE_SUBTITULO), BorderLayout.NORTH);
        campos.setOpaque(false);
        raiz.add(campos, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.add(erro, BorderLayout.CENTER);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        BotaoJogo cancelar = new BotaoJogo("Cancelar", false);
        cancelar.addActionListener(e -> dispose());
        botoes.add(cancelar);
        botoes.add(salvar);
        rodape.add(botoes, BorderLayout.EAST);
        raiz.add(rodape, BorderLayout.SOUTH);
        setContentPane(raiz);
    }

    public void campo(String rotulo, JComponent componente) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = linha++;
        c.insets = new Insets(0, 0, 10, 12);
        c.anchor = GridBagConstraints.NORTHWEST;
        c.gridx = 0;
        campos.add(Visual.rotulo(rotulo, Tema.TEXTO_SUAVE, Tema.FONTE_NEGRITO), c);
        c.gridx = 1;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 10, 0);
        c.fill = GridBagConstraints.HORIZONTAL;
        campos.add(componente, c);
    }

    /** A ação pode lançar ValidacaoException; nesse caso a mensagem aparece no diálogo. */
    public void acaoSalvar(Runnable acao) {
        salvar.addActionListener(e -> {
            try {
                acao.run();
                dispose();
            } catch (ValidacaoException ex) {
                erro.setText(ex.getMessage());
            } catch (DateTimeParseException ex) {
                erro.setText("Data inválida. Use o formato dd/MM/aaaa.");
            }
        });
    }

    public void exibir() {
        pack();
        setMinimumSize(new Dimension(480, 0));
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }
}
