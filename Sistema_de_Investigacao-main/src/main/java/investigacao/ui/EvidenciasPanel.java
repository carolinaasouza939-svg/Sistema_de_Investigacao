package investigacao.ui;

import investigacao.exception.ValidacaoException;
import investigacao.model.*;
import investigacao.service.InvestigacaoService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/** Cadastro de evidências: lista à esquerda e formulário de detalhes à direita. */
public class EvidenciasPanel extends PainelBase {
    private final Navegador nav;
    private final InvestigacaoService service;

    private final JComboBox<CasoCriminal> comboCaso = Visual.combo(Collections.<CasoCriminal>emptyList());
    private final Lista<Evidencia> lista = new Lista<>();
    private final JPanel areaAvatar = new JPanel(new BorderLayout());
    private final JComboBox<String> tipo = Visual.combo(new String[]{"Física", "Digital", "Testemunhal"});
    private final JTextField local = Visual.campo(20);
    private final JLabel rotuloExtra = Visual.rotulo("Material:", Tema.TEXTO_SUAVE, Tema.FONTE);
    private final JTextField extra = Visual.campo(20);
    private final JTextArea descricao = Visual.area(4, 20);
    private final JCheckBox analisada = Visual.check("Marcar como analisada");
    private final JLabel resultado = Visual.rotulo(" ", Tema.TEXTO_SUAVE, Tema.FONTE);

    private Evidencia selecionada;
    private boolean ajustando;

    public EvidenciasPanel(Navegador nav, InvestigacaoService service) {
        super();
        this.nav = nav;
        this.service = service;

        BotaoJogo nova = new BotaoJogo("+  Nova evidência");
        nova.addActionListener(e -> novaEvidencia());
        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        direita.setOpaque(false);
        direita.add(Visual.rotulo("Caso:", Tema.TEXTO_SUAVE, Tema.FONTE_NEGRITO));
        direita.add(comboCaso);
        direita.add(nova);
        comboCaso.setPreferredSize(new Dimension(220, 34));
        add(cabecalho("Modo livre · Cadastro de Evidências", direita), BorderLayout.NORTH);

        // esquerda
        CardPanel esq = new CardPanel(new BorderLayout(0, 10));
        esq.setPreferredSize(new Dimension(320, 0));
        esq.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        esq.add(Visual.rotulo("Lista de Evidências", Tema.TEXTO, Tema.FONTE_SUBTITULO), BorderLayout.NORTH);
        JPanel envolve = new JPanel(new BorderLayout());
        envolve.setOpaque(false);
        envolve.add(lista, BorderLayout.NORTH);
        esq.add(Visual.rolagem(envolve), BorderLayout.CENTER);

        // direita
        CardPanel det = new CardPanel(new BorderLayout(0, 12));
        det.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        det.add(Visual.rotulo("Detalhes da Evidência", Tema.TEXTO, Tema.FONTE_SUBTITULO), BorderLayout.NORTH);

        JPanel corpo = new JPanel(new BorderLayout(18, 0));
        corpo.setOpaque(false);
        areaAvatar.setOpaque(false);
        areaAvatar.setPreferredSize(new Dimension(110, 110));
        JPanel avatarTopo = new JPanel(new BorderLayout());
        avatarTopo.setOpaque(false);
        avatarTopo.add(areaAvatar, BorderLayout.NORTH);
        corpo.add(avatarTopo, BorderLayout.WEST);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        linha(form, 0, "Tipo:", tipo);
        linha(form, 1, "Local:", local);
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 2;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(0, 0, 10, 12);
        form.add(rotuloExtra, c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 10, 0);
        form.add(extra, c);
        linha(form, 3, "Descrição:", Visual.areaRolagem(descricao));
        GridBagConstraints c2 = new GridBagConstraints();
        c2.gridy = 4;
        c2.gridx = 1;
        c2.anchor = GridBagConstraints.WEST;
        c2.insets = new Insets(0, 0, 8, 0);
        form.add(analisada, c2);
        c2.gridy = 5;
        c2.fill = GridBagConstraints.HORIZONTAL;
        form.add(resultado, c2);
        JPanel formTopo = new JPanel(new BorderLayout());
        formTopo.setOpaque(false);
        formTopo.add(form, BorderLayout.NORTH);
        corpo.add(formTopo, BorderLayout.CENTER);
        det.add(corpo, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        BotaoJogo cancelar = new BotaoJogo("Cancelar", false);
        BotaoJogo salvar = new BotaoJogo("Salvar");
        cancelar.addActionListener(e -> {
            if (selecionada != null) mostrar(selecionada); else novaEvidencia();
        });
        salvar.addActionListener(e -> salvar());
        botoes.add(cancelar);
        botoes.add(salvar);
        det.add(botoes, BorderLayout.SOUTH);

        JPanel centro = new JPanel(new BorderLayout(14, 0));
        centro.setOpaque(false);
        centro.add(esq, BorderLayout.WEST);
        centro.add(det, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        tipo.addActionListener(e -> rotuloExtra.setText(switch ((String) tipo.getSelectedItem()) {
            case "Digital" -> "Arquivo:";
            case "Testemunhal" -> "Testemunha:";
            default -> "Material:";
        }));
        comboCaso.addActionListener(e -> { if (!ajustando) recarregar(null); });
    }

    private static void linha(JPanel form, int y, String rotulo, JComponent comp) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = y;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(0, 0, 10, 12);
        form.add(Visual.rotulo(rotulo, Tema.TEXTO_SUAVE, Tema.FONTE), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 10, 0);
        form.add(comp, c);
    }

    @Override
    public void atualizar() {
        ajustando = true;
        comboCaso.removeAllItems();
        for (CasoCriminal c : service.listarCasos()) if (!c.isJogavel()) comboCaso.addItem(c);
        CasoCriminal atual = nav.getCasoAtual();
        if (atual != null && !atual.isJogavel()) comboCaso.setSelectedItem(atual);
        ajustando = false;
        recarregar(null);
    }

    private CasoCriminal caso() { return (CasoCriminal) comboCaso.getSelectedItem(); }

    private void recarregar(Evidencia manter) {
        CasoCriminal c = caso();
        List<Evidencia> evs = c == null ? Collections.emptyList() : c.getEvidencias();
        lista.definir(evs,
                e -> new ItemLista(new Avatar(e.getTipo().substring(0, 1), DetalhesCasoPanel.corTipo(e), 36),
                        e.getDescricao(), "( " + e.getTipo() + " )" + (e.isAnalisada() ? "   ✔" : "")),
                this::mostrar);
        if (manter != null && evs.contains(manter)) lista.selecionar(evs.indexOf(manter));
        else if (!evs.isEmpty()) lista.selecionar(0);
        else novaEvidencia();
    }

    private void mostrar(Evidencia e) {
        selecionada = e;
        tipo.setSelectedItem(e.getTipo());
        tipo.setEnabled(false);
        local.setText(e.getLocalEncontrada() == null ? "" : e.getLocalEncontrada());
        descricao.setText(e.getDescricao());
        extra.setEditable(false);
        String valorExtra = "";
        if (e instanceof EvidenciaFisica f) valorExtra = f.getTipoMaterial();
        else if (e instanceof EvidenciaDigital d) valorExtra = d.getArquivo();
        else if (e instanceof EvidenciaTestemunhal t) valorExtra = t.getTestemunha();
        extra.setText(valorExtra == null ? "" : valorExtra);
        analisada.setSelected(e.isAnalisada());
        resultado.setText(Visual.html(e.analisar(), 340));
        trocarAvatar(new Avatar(e.getTipo().substring(0, 1), DetalhesCasoPanel.corTipo(e), 100));
    }

    private void novaEvidencia() {
        selecionada = null;
        tipo.setEnabled(true);
        tipo.setSelectedIndex(0);
        local.setText("");
        descricao.setText("");
        extra.setEditable(true);
        extra.setText("");
        analisada.setSelected(false);
        resultado.setText(" ");
        trocarAvatar(new Avatar("+", Tema.BORDA, 100));
    }

    private void trocarAvatar(Avatar a) {
        areaAvatar.removeAll();
        areaAvatar.add(a, BorderLayout.NORTH);
        areaAvatar.revalidate();
        areaAvatar.repaint();
    }

    private void salvar() {
        try {
            CasoCriminal c = caso();
            if (c == null) throw new ValidacaoException("Cadastre um caso antes de registrar evidências.");
            Evidencia alvo = selecionada;
            if (alvo == null) {
                LocalDate hoje = LocalDate.now();
                alvo = switch ((String) tipo.getSelectedItem()) {
                    case "Digital" -> new EvidenciaDigital(descricao.getText(), local.getText(), hoje, extra.getText());
                    case "Testemunhal" -> new EvidenciaTestemunhal(descricao.getText(), local.getText(), hoje, extra.getText());
                    default -> new EvidenciaFisica(descricao.getText(), local.getText(), hoje, extra.getText());
                };
                service.adicionarEvidencia(c, alvo);
            } else {
                alvo.setDescricao(descricao.getText());
                alvo.setLocalEncontrada(local.getText());
            }
            alvo.setAnalisada(analisada.isSelected());
            recarregar(alvo);
        } catch (ValidacaoException ex) {
            Visual.erro(this, ex.getMessage());
        }
    }
}