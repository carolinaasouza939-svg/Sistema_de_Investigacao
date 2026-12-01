package investigacao.ui;

import investigacao.exception.ValidacaoException;
import investigacao.model.*;
import investigacao.service.InvestigacaoService;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Detalhes do caso, com abas de Suspeitos, Evidências, Depoimentos e Hipóteses. */
public class DetalhesCasoPanel extends PainelBase {
    private static final Color[] CORES = {
            new Color(0x3D, 0x6F, 0xB5), new Color(0x8E, 0x4A, 0x9E), new Color(0x2E, 0x8B, 0x6E),
            new Color(0xB5, 0x6A, 0x2F), new Color(0x5A, 0x6B, 0x8C)};

    private final Navegador nav;
    private final InvestigacaoService service;
    private CasoCriminal caso;
    private int abaAtual = 0;
    private final List<AbaBotao> botoes = new ArrayList<>();

    public DetalhesCasoPanel(Navegador nav, InvestigacaoService service) {
        super();
        this.nav = nav;
        this.service = service;
    }

    public void carregar(CasoCriminal c) {
        this.caso = c;
        this.abaAtual = 0;
        montar();
    }

    @Override
    public void atualizar() { if (caso != null) montar(); }

    private void montar() {
        removeAll();
        JPanel norte = new JPanel(new BorderLayout(0, 10));
        norte.setOpaque(false);
        norte.add(Visual.link("←  Voltar para os casos", () -> nav.mostrar("Casos")), BorderLayout.NORTH);
        norte.add(cabecalhoCaso(), BorderLayout.CENTER);
        add(norte, BorderLayout.NORTH);

        String[] chaves = {"Suspeitos", "Evidências", "Depoimentos", "Hipóteses"};
        String[] rotulos = {
                "Suspeitos (" + caso.getSuspeitos().size() + ")",
                "Evidências (" + caso.getEvidencias().size() + ")",
                "Depoimentos (" + caso.getDepoimentos().size() + ")",
                "Hipóteses"};
        JPanel[] abas = {abaSuspeitos(), abaEvidencias(), abaDepoimentos(), abaHipoteses()};

        CardLayout cl = new CardLayout();
        JPanel cartas = new JPanel(cl);
        cartas.setOpaque(false);
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        barra.setOpaque(false);
        botoes.clear();
        for (int i = 0; i < chaves.length; i++) {
            final int idx = i;
            AbaBotao b = new AbaBotao(rotulos[i]);
            b.addActionListener(e -> {
                abaAtual = idx;
                cl.show(cartas, chaves[idx]);
                marcar();
            });
            botoes.add(b);
            barra.add(b);
            cartas.add(abas[i], chaves[i]);
        }
        marcar();
        cl.show(cartas, chaves[abaAtual]);

        JPanel corpo = new JPanel(new BorderLayout(0, 12));
        corpo.setOpaque(false);
        corpo.add(barra, BorderLayout.NORTH);
        corpo.add(cartas, BorderLayout.CENTER);
        add(corpo, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void marcar() {
        for (int i = 0; i < botoes.size(); i++) botoes.get(i).setSelecionada(i == abaAtual);
    }

    // ---------- cabeçalho ----------
    private JPanel cabecalhoCaso() {
        CardPanel card = new CardPanel(new BorderLayout(18, 0));
        card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 18));
        Capa capa = new Capa(caso.getTema());
        capa.setPreferredSize(new Dimension(180, 112));
        card.add(capa, BorderLayout.WEST);

        JPanel centro = new JPanel(new BorderLayout(0, 6));
        centro.setOpaque(false);
        JPanel linhaTitulo = new JPanel(new BorderLayout());
        linhaTitulo.setOpaque(false);
        linhaTitulo.add(Visual.rotulo(caso.getTitulo(), Tema.TEXTO, Tema.FONTE_TITULO), BorderLayout.WEST);
        JPanel chip = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        chip.setOpaque(false);
        chip.add(new Visual.Chip(caso.getStatus().toString(), Tema.corStatus(caso.getStatus())));
        linhaTitulo.add(chip, BorderLayout.EAST);
        centro.add(linhaTitulo, BorderLayout.NORTH);

        JLabel desc = Visual.rotulo(Visual.html(caso.getDescricao(), 560), Tema.TEXTO_SUAVE, Tema.FONTE);
        desc.setVerticalAlignment(SwingConstants.TOP);
        centro.add(desc, BorderLayout.CENTER);

        JPanel info = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        info.setOpaque(false);
        info.add(par("Local", caso.getLocal()));
        info.add(par("Dificuldade", caso.getDificuldade() == null ? null : caso.getDificuldade().toString()));
        info.add(par("Data", caso.getDataCrime() == null ? null : caso.getDataCrime().format(Visual.FORMATO_DATA)));
        if (caso.getInvestigador() != null) info.add(par("Investigador", caso.getInvestigador().getNome()));
        centro.add(info, BorderLayout.SOUTH);
        card.add(centro, BorderLayout.CENTER);
        return card;
    }

    private static JLabel par(String rotulo, String valor) {
        String v = valor == null || valor.isBlank() ? "-" : valor;
        JLabel l = Visual.rotulo("<html><span style='color:#9AA4B8'>" + rotulo + ":</span>  <b>"
                + v.replace("<", "&lt;") + "</b></html>", Tema.TEXTO, Tema.FONTE);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 30));
        return l;
    }

    // ---------- helpers de layout ----------
    private JPanel colunaEsquerda(JComponent lista, JComponent rodape) {
        JPanel esq = new JPanel(new BorderLayout(0, 8));
        esq.setOpaque(false);
        esq.setPreferredSize(new Dimension(340, 0));
        JPanel envolve = new JPanel(new BorderLayout());
        envolve.setOpaque(false);
        envolve.add(lista, BorderLayout.NORTH);
        esq.add(Visual.rolagem(envolve), BorderLayout.CENTER);
        if (rodape != null) esq.add(rodape, BorderLayout.SOUTH);
        return esq;
    }

    private JPanel grade(String[] chaves, JLabel[] valores) {
        JPanel g = new JPanel(new GridBagLayout());
        g.setOpaque(false);
        for (int i = 0; i < chaves.length; i++) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridy = i;
            c.anchor = GridBagConstraints.NORTHWEST;
            c.insets = new Insets(0, 0, 12, 20);
            g.add(Visual.rotulo(chaves[i] + ":", Tema.TEXTO_SUAVE, Tema.FONTE), c);
            valores[i] = Visual.rotulo(" ", Tema.TEXTO, Tema.FONTE_NEGRITO);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.insets = new Insets(0, 0, 12, 0);
            g.add(valores[i], c);
        }
        return g;
    }

    private CardPanel painelInfo(String titulo, JComponent conteudo, JComponent rodape) {
        CardPanel info = new CardPanel(new BorderLayout(0, 14));
        info.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));
        info.add(Visual.rotulo(titulo, Tema.TEXTO, Tema.FONTE_SUBTITULO), BorderLayout.NORTH);
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(conteudo, BorderLayout.NORTH);
        info.add(topo, BorderLayout.CENTER);
        if (rodape != null) info.add(rodape, BorderLayout.SOUTH);
        return info;
    }

    private static Color corDe(String nome) { return CORES[Math.abs(nome.hashCode()) % CORES.length]; }

    private static void set(JLabel l, String texto) { l.setText(Visual.html(texto, 380)); }

    // ---------- abas ----------
    private JPanel abaSuspeitos() {
        Lista<Suspeito> lista = new Lista<>();
        BotaoJogo novo = new BotaoJogo("+  Novo suspeito", false);
        novo.addActionListener(e -> Formularios.novoSuspeito(janela(), service, caso, this::atualizar));

        JLabel[] v = new JLabel[5];
        JPanel grade = grade(new String[]{"Nome", "Ocupação", "Álibi", "Possível motivo", "Relações"}, v);
        CardPanel info = painelInfo("Informações do Suspeito", grade, null);

        lista.definir(caso.getSuspeitos(),
                s -> new ItemLista(new Avatar(Avatar.iniciais(s.getNome()), corDe(s.getNome()), 38),
                        s.getNome(), s.getProfissao()),
                s -> {
                    set(v[0], s.getNome());
                    set(v[1], s.getProfissao());
                    set(v[2], s.getAlibi());
                    set(v[3], s.getMotivo());
                    set(v[4], s.getRelacoes());
                });
        if (lista.tamanho() > 0) lista.selecionar(0);
        else set(v[0], "Nenhum suspeito cadastrado.");

        JPanel p = new JPanel(new BorderLayout(14, 0));
        p.setOpaque(false);
        p.add(colunaEsquerda(lista, novo), BorderLayout.WEST);
        p.add(info, BorderLayout.CENTER);
        return p;
    }

    private JPanel abaEvidencias() {
        Lista<Evidencia> lista = new Lista<>();
        BotaoJogo gerenciar = new BotaoJogo("Gerenciar evidências", false);
        gerenciar.addActionListener(e -> {
            nav.setCasoAtual(caso);
            nav.mostrar("Evidências");
        });

        JLabel[] v = new JLabel[5];
        JPanel grade = grade(new String[]{"Tipo", "Local", "Coletada em", "Situação", "Análise"}, v);
        CardPanel info = painelInfo("Detalhes da Evidência", grade, null);

        lista.definir(caso.getEvidencias(),
                e -> new ItemLista(new Avatar(e.getTipo().substring(0, 1), corTipo(e), 38),
                        e.getDescricao(), "( " + e.getTipo() + " )"),
                e -> {
                    set(v[0], e.getTipo());
                    set(v[1], e.getLocalEncontrada());
                    set(v[2], e.getDataColeta() == null ? null : e.getDataColeta().format(Visual.FORMATO_DATA));
                    set(v[3], e.isAnalisada() ? "✔ Analisada" : "Pendente de análise");
                    set(v[4], e.analisar());
                });
        if (lista.tamanho() > 0) lista.selecionar(0);
        else set(v[0], "Nenhuma evidência cadastrada.");

        JPanel p = new JPanel(new BorderLayout(14, 0));
        p.setOpaque(false);
        p.add(colunaEsquerda(lista, gerenciar), BorderLayout.WEST);
        p.add(info, BorderLayout.CENTER);
        return p;
    }

    static Color corTipo(Evidencia e) {
        return switch (e.getTipo()) {
            case "Digital" -> new Color(0x3D, 0x6F, 0xB5);
            case "Física" -> new Color(0xB5, 0x6A, 0x2F);
            default -> new Color(0x8E, 0x4A, 0x9E);
        };
    }

    private JPanel abaDepoimentos() {
        Lista<Depoimento> lista = new Lista<>();
        BotaoJogo novo = new BotaoJogo("+  Novo depoimento", false);
        novo.addActionListener(e -> Formularios.novoDepoimento(janela(), service, caso, this::atualizar));

        JLabel[] v = new JLabel[4];
        JPanel grade = grade(new String[]{"Entrevistado", "Data", "Divergência", "Conteúdo"}, v);
        Depoimento[] atual = new Depoimento[1];
        BotaoJogo marcar = new BotaoJogo("Marcar divergência");
        marcar.addActionListener(e -> {
            if (atual[0] != null) {
                atual[0].marcarContradicao();
                atualizar();
            }
        });
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rodape.setOpaque(false);
        rodape.add(marcar);
        CardPanel info = painelInfo("Detalhes do Depoimento", grade, rodape);

        lista.definir(caso.getDepoimentos(),
                d -> new ItemLista(new Avatar(Avatar.iniciais(d.getEntrevistado().getNome()),
                        d.isContradicoes() ? Tema.PERIGO : corDe(d.getEntrevistado().getNome()), 38),
                        d.getEntrevistado().getNome(),
                        d.isContradicoes() ? "Depoimento divergente" : "Depoimento"),
                d -> {
                    atual[0] = d;
                    set(v[0], d.getEntrevistado().getNome());
                    set(v[1], d.getData() == null ? null : d.getData().format(Visual.FORMATO_DATA));
                    set(v[2], d.isContradicoes() ? "Sim — contradições encontradas" : "Não");
                    set(v[3], d.getConteudo());
                });
        if (lista.tamanho() > 0) lista.selecionar(0);
        else set(v[0], "Nenhum depoimento registrado.");

        JPanel p = new JPanel(new BorderLayout(14, 0));
        p.setOpaque(false);
        p.add(colunaEsquerda(lista, novo), BorderLayout.WEST);
        p.add(info, BorderLayout.CENTER);
        return p;
    }

    private JPanel abaHipoteses() {
        boolean encerrado = caso.getStatus() == StatusCaso.SOLUCIONADO;
        CardPanel card = new CardPanel(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));
        card.add(Visual.rotulo("Hipótese do investigador", Tema.TEXTO, Tema.FONTE_SUBTITULO), BorderLayout.NORTH);

        JTextArea area = Visual.area(8, 40);
        area.setText(caso.getHipotese() == null ? "" : caso.getHipotese());
        area.setEditable(!encerrado);
        card.add(Visual.areaRolagem(area), BorderLayout.CENTER);

        JPanel sul = new JPanel(new BorderLayout());
        sul.setOpaque(false);
        if (encerrado) {
            String culpado = caso.getCulpado() == null ? "-" : caso.getCulpado().getNome();
            sul.add(Visual.rotulo(Visual.html("Caso encerrado. Responsável: " + culpado
                    + "\nJustificativa: " + caso.getJustificativa(), 700), Tema.VERDE, Tema.FONTE_NEGRITO),
                    BorderLayout.CENTER);
        } else {
            JPanel botoesPainel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            botoesPainel.setOpaque(false);
            BotaoJogo salvar = new BotaoJogo("Salvar hipótese", false);
            salvar.addActionListener(e -> {
                try {
                    caso.registrarHipotese(area.getText());
                    atualizar();
                    Visual.info(this, "Hipótese registrada.");
                } catch (ValidacaoException ex) {
                    Visual.erro(this, ex.getMessage());
                }
            });
            BotaoJogo encerrar = new BotaoJogo("Encerrar caso");
            encerrar.addActionListener(e -> Formularios.concluir(janela(), service, caso, this::atualizar));
            botoesPainel.add(salvar);
            botoesPainel.add(encerrar);
            sul.add(botoesPainel, BorderLayout.EAST);
        }
        card.add(sul, BorderLayout.SOUTH);
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(card, BorderLayout.CENTER);
        return p;
    }

    /** Botão de aba: vermelho quando selecionado. */
    private static class AbaBotao extends JButton {
        private boolean selecionada;

        AbaBotao(String texto) {
            super(texto);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setForeground(Color.WHITE);
            setFont(Tema.FONTE_NEGRITO);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 22, 9, 22));
        }

        void setSelecionada(boolean s) { selecionada = s; repaint(); }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            g.setColor(selecionada ? Tema.DESTAQUE_ESCURO : Tema.FUNDO_CARD);
            g.fillRoundRect(0, 0, getWidth(), getHeight() + 8, 10, 10);
            g.dispose();
            super.paintComponent(g0);
        }
    }
}
