package investigacao.ui;

import investigacao.exception.ValidacaoException;
import investigacao.model.*;
import investigacao.service.InvestigacaoService;
import investigacao.service.JogoService;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Mesa de investigação: cenários, suspeitos, caderno de evidências, diário e acusação. */
public class JogoPanel extends PainelBase {
    private static final Color[] CORES = {
            new Color(0x3D, 0x6F, 0xB5), new Color(0x8E, 0x4A, 0x9E), new Color(0x2E, 0x8B, 0x6E),
            new Color(0xB5, 0x6A, 0x2F), new Color(0x5A, 0x6B, 0x8C)};

    private final Navegador nav;
    private final InvestigacaoService service;
    private final JogoService jogo;
    private final Narracao narracao = new Narracao();
    private final List<AbaBotao> botoes = new ArrayList<>();

    private CasoCriminal caso;
    private int aba = 0;
    private int suspeitoSel = 0;
    private int evidenciaSel = 0;
    private int depoimentoSel = 0;
    private String[] pendente; // {falante, texto} a exibir após reconstruir a tela

    public JogoPanel(Navegador nav, InvestigacaoService service, JogoService jogo) {
        super();
        this.nav = nav;
        this.service = service;
        this.jogo = jogo;
    }

    public void carregar(CasoCriminal c) {
        this.caso = c;
        this.aba = 0;
        this.suspeitoSel = 0;
        this.evidenciaSel = 0;
        this.depoimentoSel = 0;
        Partida p = c.getPartida();
        if (p.getEstado() == EstadoPartida.RESOLVIDO) {
            pendente = new String[]{"Delegado Rocha", "Caso encerrado, detetive. Bom trabalho! Veja o relatório final quando quiser."};
        } else if (p.getEstado() == EstadoPartida.ARQUIVADO) {
            pendente = new String[]{"Delegado Rocha", "Esse caso foi arquivado. Reinicie para tentar de novo."};
        } else if (p.getAcoesUsadas() == 0) {
            pendente = new String[]{"Delegado Rocha", "Detetive, o caso é seu. Examine os cenários, converse com os suspeitos e reúna as provas."};
        } else {
            pendente = new String[]{"Delegado Rocha", "Bem-vindo de volta. Onde paramos?"};
        }
        montar();
        if (!p.isBriefingVisto() && p.getAcoesUsadas() == 0) {
            SwingUtilities.invokeLater(() -> BriefingDialog.abrir(janela(), caso));
        }
    }

    /** Seleciona uma aba (0 = Suspeitos, 1 = Caderno, 2 = Diário...). */
    public void abrirAba(int indice) { this.aba = indice; if (caso != null) montar(); }

    @Override
    public void atualizar() { if (caso != null) montar(); }

    private void narrar(String quem, String texto) {
        pendente = new String[]{quem, texto};
        montar();
    }

    // ---------- montagem ----------
    private void montar() {
        removeAll();
        add(hud(), BorderLayout.NORTH);

        JPanel corpo = new JPanel(new BorderLayout(14, 0));
        corpo.setOpaque(false);
        corpo.add(painelCenarios(), BorderLayout.WEST);
        corpo.add(painelAbas(), BorderLayout.CENTER);
        add(corpo, BorderLayout.CENTER);

        add(narracao, BorderLayout.SOUTH);
        if (pendente != null) {
            narracao.exibir(pendente[0], pendente[1]);
            pendente = null;
        }
        revalidate();
        repaint();
    }

    private JPanel hud() {
        Partida p = caso.getPartida();
        CardPanel hud = new CardPanel(new BorderLayout(16, 0));
        hud.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JPanel titulo = new JPanel();
        titulo.setOpaque(false);
        titulo.setLayout(new BoxLayout(titulo, BoxLayout.Y_AXIS));
        titulo.add(Tema.sobretitulo("Caso · " + caso.getLocal()));
        titulo.add(Visual.rotulo(caso.getTitulo(), Tema.OURO_CLARO, Tema.serif(Font.BOLD, 23f)));
        titulo.add(Visual.rotulo("Nível: " + caso.getDificuldade(),
                Tema.corDificuldade(caso.getDificuldade()), Tema.FONTE_PEQUENA));
        hud.add(titulo, BorderLayout.WEST);

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        stats.setOpaque(false);
        stats.add(stat("AÇÕES", p.getAcoesUsadas() + "  (par " + caso.getSolucao().getAcoesPar() + ")", null));
        JLabel cora = new JLabel("<html>" + Hud.coracoes(p.getCredibilidade()) + "</html>");
        cora.setFont(Tema.sans(Font.BOLD, 20f));
        stats.add(statComponente("CREDIBILIDADE", cora));
        Barra provas = new Barra(caso.provasReunidas() ? Tema.VERDE : Tema.OURO, 110);
        provas.setValores(caso.decisivasEncontradas(), caso.decisivasTotais());
        stats.add(stat("PROVAS DECISIVAS", caso.decisivasEncontradas() + " / " + caso.decisivasTotais(), provas));
        int achadas = caso.getEvidencias().size();
        stats.add(stat("EVIDÊNCIAS", achadas + " / " + caso.totalEvidencias(), null));
        hud.add(stats, BorderLayout.CENTER);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acoes.setOpaque(false);
        if (p.getEstado() == EstadoPartida.RESOLVIDO) {
            BotaoJogo rel = new BotaoJogo("Ver relatório");
            rel.addActionListener(e -> {
                nav.setCasoAtual(caso);
                nav.mostrar("Relatórios");
            });
            acoes.add(rel);
        } else if (p.getEstado() == EstadoPartida.ARQUIVADO) {
            BotaoJogo rei = new BotaoJogo("Reiniciar caso");
            rei.addActionListener(e -> nav.abrirCaso(service.reiniciarCaso(caso)));
            acoes.add(rei);
        } else {
            BotaoJogo dica = new BotaoJogo("Dica (−1 ação)", false);
            dica.addActionListener(e -> pedirDica());
            BotaoJogo acusar = new BotaoJogo("ACUSAR", BotaoJogo.Estilo.PERIGO);
            acusar.setEnabled(caso.provasReunidas());
            acusar.setToolTipText(caso.provasReunidas() ? "Hora de acusar o culpado!"
                    : "Reúna todas as provas decisivas (" + caso.decisivasEncontradas() + "/" + caso.decisivasTotais() + ")");
            acusar.addActionListener(e -> acusar());
            acoes.add(dica);
            acoes.add(acusar);
        }
        hud.add(acoes, BorderLayout.EAST);
        return hud;
    }

    private JPanel stat(String rotulo, String valor, Barra barra) {
        JLabel v = Visual.rotulo(valor, Tema.TEXTO, Tema.sans(Font.BOLD, 16f));
        JPanel p = statComponente(rotulo, v);
        if (barra != null) p.add(barra);
        return p;
    }

    private JPanel statComponente(String rotulo, JComponent valor) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel r = Visual.rotulo(rotulo, Tema.OURO, Tema.rastro(Tema.sans(Font.BOLD, 9.5f), 0.12f));
        r.setAlignmentX(CENTER_ALIGNMENT);
        valor.setAlignmentX(CENTER_ALIGNMENT);
        p.add(r);
        p.add(valor);
        return p;
    }

    // ---------- cenários ----------
    private JPanel painelCenarios() {
        CardPanel card = new CardPanel(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        card.setPreferredSize(new Dimension(250, 0));
        JPanel topo = new JPanel();
        topo.setOpaque(false);
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
        Capa capa = new Capa(caso.getTema());
        capa.setPreferredSize(new Dimension(100, 118));
        capa.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));
        capa.setAlignmentX(LEFT_ALIGNMENT);
        topo.add(capa);
        topo.add(Box.createVerticalStrut(10));
        long explorados = caso.getCenarios().stream().filter(Cenario::isExplorado).count();
        JPanel tit = new JPanel(new BorderLayout());
        tit.setOpaque(false);
        tit.setAlignmentX(LEFT_ALIGNMENT);
        tit.add(Visual.rotulo("Cenários", Tema.OURO_CLARO, Tema.FONTE_SUBTITULO), BorderLayout.WEST);
        tit.add(Visual.rotulo(explorados + " / " + caso.getCenarios().size(), Tema.TEXTO_SUAVE, Tema.FONTE_PEQUENA), BorderLayout.EAST);
        topo.add(tit);
        card.add(topo, BorderLayout.NORTH);

        Lista<Cenario> lista = new Lista<>();
        lista.definir(caso.getCenarios(), c -> {
            String glifo;
            Color cor;
            if (c.isExplorado()) { glifo = "✔"; cor = new Color(0x2E, 0x8B, 0x57); }
            else if (bloqueado(c)) { glifo = "✖"; cor = new Color(0x5A, 0x6B, 0x8C); }
            else { glifo = "?"; cor = new Color(0xB0, 0x84, 0x2E); }
            return new ItemLista(new Avatar(glifo, cor, 36), c.getNome(), c.getDescricao());
        }, this::explorar);
        JPanel envolve = new JPanel(new BorderLayout());
        envolve.setOpaque(false);
        envolve.add(lista, BorderLayout.NORTH);
        card.add(Visual.rolagem(envolve), BorderLayout.CENTER);
        card.add(Visual.rotulo(Visual.html("Clique num cenário para vasculhá-lo (−1 ação). Alguns só abrem com a pista certa.", 170),
                Tema.TEXTO_SUAVE, Tema.FONTE_PEQUENA), BorderLayout.SOUTH);
        return card;
    }

    private boolean bloqueado(Cenario c) {
        return c.getRequisito() != null && !caso.possui(c.getRequisito());
    }

    // ---------- abas ----------
    private JPanel painelAbas() {
        String[] chaves = {"Suspeitos", "Caderno", "Diário", "Quadro"};
        String[] rotulos = {
                "Suspeitos (" + caso.getSuspeitos().size() + ")",
                "Caderno (" + caso.getEvidencias().size() + ")",
                "Diário (" + caso.getDepoimentos().size() + ")",
                "Quadro"};
        JPanel[] abas = {abaSuspeitos(), abaCaderno(), abaDiario(), abaQuadro()};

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
                aba = idx;
                cl.show(cartas, chaves[idx]);
                marcar();
            });
            botoes.add(b);
            barra.add(b);
            cartas.add(abas[i], chaves[i]);
        }
        marcar();
        cl.show(cartas, chaves[aba]);

        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setOpaque(false);
        p.add(barra, BorderLayout.NORTH);
        p.add(cartas, BorderLayout.CENTER);
        return p;
    }

    private void marcar() {
        for (int i = 0; i < botoes.size(); i++) botoes.get(i).setSelecionada(i == aba);
    }

    private static Color corDe(String nome) { return CORES[Math.abs(nome.hashCode()) % CORES.length]; }

    private JPanel duasColunas(JComponent esquerda, JComponent direita) {
        JPanel p = new JPanel(new BorderLayout(14, 0));
        p.setOpaque(false);
        JPanel esq = new JPanel(new BorderLayout());
        esq.setOpaque(false);
        esq.setPreferredSize(new Dimension(250, 0));
        JPanel envolve = new JPanel(new BorderLayout());
        envolve.setOpaque(false);
        envolve.add(esquerda, BorderLayout.NORTH);
        esq.add(Visual.rolagem(envolve), BorderLayout.CENTER);
        p.add(esq, BorderLayout.WEST);
        p.add(direita, BorderLayout.CENTER);
        return p;
    }

    private CardPanel painelDireito() {
        CardPanel card = new CardPanel(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        return card;
    }

    private static JLabel texto(String t) {
        JLabel l = Visual.rotulo(Visual.html(t, 320), Tema.TEXTO, Tema.FONTE);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private static JLabel secao(String t) {
        JLabel l = Tema.sobretitulo(t);
        l.setAlignmentX(LEFT_ALIGNMENT);
        l.setBorder(BorderFactory.createEmptyBorder(14, 0, 6, 0));
        return l;
    }

    // ---------- aba Quadro ----------
    private JPanel abaQuadro() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(new QuadroPanel(caso, ev -> {
            aba = 1;
            evidenciaSel = Math.max(0, caso.getEvidencias().indexOf(ev));
            montar();
        }), BorderLayout.CENTER);
        return p;
    }

    // ---------- aba Suspeitos ----------
    private JPanel abaSuspeitos() {
        Lista<Suspeito> lista = new Lista<>();
        CardPanel direita = painelDireito();
        List<Suspeito> suspeitos = caso.getSuspeitos();
        lista.definir(suspeitos,
                s -> new ItemLista(Avatar.paraSuspeito(s.getNome(), corDe(s.getNome()), 38),
                        s.getNome(), s.getProfissao()),
                s -> {
                    suspeitoSel = suspeitos.indexOf(s);
                    preencherSuspeito(direita, s);
                });
        if (suspeitoSel >= suspeitos.size()) suspeitoSel = 0;
        lista.selecionar(suspeitoSel);
        return duasColunas(lista, direita);
    }

    private void preencherSuspeito(CardPanel card, Suspeito s) {
        card.removeAll();
        boolean encerrado = caso.getPartida().isEncerrada();

        JPanel c = new JPanel();
        c.setOpaque(false);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        JPanel cab = new JPanel(new BorderLayout(14, 0));
        cab.setOpaque(false);
        cab.setAlignmentX(LEFT_ALIGNMENT);
        cab.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        cab.add(Avatar.paraSuspeito(s.getNome(), corDe(s.getNome()), 88), BorderLayout.WEST);
        JPanel ident = new JPanel();
        ident.setOpaque(false);
        ident.setLayout(new BoxLayout(ident, BoxLayout.Y_AXIS));
        ident.add(Box.createVerticalGlue());
        JLabel nome = Visual.rotulo(s.getNome(), Tema.OURO_CLARO, Tema.serif(Font.BOLD, 23f));
        nome.setAlignmentX(LEFT_ALIGNMENT);
        ident.add(nome);
        JLabel prof = Visual.rotulo(s.getProfissao(), Tema.TEXTO_SUAVE, Tema.FONTE_NEGRITO);
        prof.setAlignmentX(LEFT_ALIGNMENT);
        ident.add(prof);
        ident.add(Box.createVerticalGlue());
        cab.add(ident, BorderLayout.CENTER);
        c.add(cab);
        c.add(Box.createVerticalStrut(8));
        c.add(texto(s.getRelacoes()));

        c.add(secao("INTERROGAR  (−1 ação por pergunta nova)"));
        for (Pergunta p : s.getPerguntas()) {
            BotaoJogo b = new BotaoJogo((p.isFeita() ? "•  " : "?  ") + p.getTexto(), false);
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setAlignmentX(LEFT_ALIGNMENT);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            b.addActionListener(e -> interrogar(s, p));
            c.add(b);
            c.add(Box.createVerticalStrut(6));
        }

        c.add(secao("APRESENTAR EVIDÊNCIA  (−1 ação)"));
        JComboBox<Evidencia> combo = Visual.combo(caso.getEvidencias());
        BotaoJogo apresentar = new BotaoJogo("Apresentar");
        apresentar.setEnabled(!caso.getEvidencias().isEmpty() && !encerrado);
        apresentar.addActionListener(e -> {
            Evidencia ev = (Evidencia) combo.getSelectedItem();
            if (ev != null) apresentar(s, ev);
        });
        JPanel linha = new JPanel(new BorderLayout(8, 0));
        linha.setOpaque(false);
        linha.setAlignmentX(LEFT_ALIGNMENT);
        linha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        linha.add(combo, BorderLayout.CENTER);
        linha.add(apresentar, BorderLayout.EAST);
        c.add(linha);
        if (caso.getEvidencias().isEmpty()) {
            c.add(Box.createVerticalStrut(6));
            c.add(Visual.rotulo("Encontre evidências nos cenários para confrontar os suspeitos.",
                    Tema.TEXTO_SUAVE, Tema.FONTE_PEQUENA));
        }

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(c, BorderLayout.NORTH);
        card.add(Visual.rolagem(topo), BorderLayout.CENTER);
        card.revalidate();
        card.repaint();
    }

    // ---------- aba Caderno ----------
    private JPanel abaCaderno() {
        Lista<Evidencia> lista = new Lista<>();
        CardPanel direita = painelDireito();
        List<Evidencia> evs = caso.getEvidencias();
        lista.definir(evs,
                e -> new ItemLista(new Avatar(e.getTipo().substring(0, 1), DetalhesCasoPanel.corTipo(e), 38),
                        e.getDescricao(),
                        "( " + e.getTipo() + " )" + (e.isNova() ? "   ● NOVO" : "") + (e.isAnalisada() ? "   · analisada" : "")),
                e -> {
                    evidenciaSel = evs.indexOf(e);
                    preencherEvidencia(direita, e);
                });
        if (evs.isEmpty()) {
            direita.add(Visual.rotulo("Seu caderno está vazio. Examine os cenários para começar.",
                    Tema.TEXTO_SUAVE, Tema.FONTE), BorderLayout.NORTH);
        } else {
            if (evidenciaSel >= evs.size()) evidenciaSel = 0;
            lista.selecionar(evidenciaSel);
        }
        return duasColunas(lista, direita);
    }

    private void preencherEvidencia(CardPanel card, Evidencia e) {
        e.setNova(false);
        card.removeAll();
        JPanel c = new JPanel();
        c.setOpaque(false);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        ImagemProva foto = new ImagemProva(e, 400, 210);
        foto.setAlignmentX(LEFT_ALIGNMENT);
        foto.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        foto.setToolTipText("Clique para ampliar");
        foto.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent ev) { ProvaDialog.abrir(janela(), e, false); }
        });
        c.add(foto);
        c.add(Box.createVerticalStrut(12));
        JLabel t = Visual.rotulo(e.getDescricao(), Tema.OURO_CLARO, Tema.serif(Font.BOLD, 23f));
        t.setAlignmentX(LEFT_ALIGNMENT);
        c.add(t);
        JLabel sub = Visual.rotulo(e.getTipo() + "  ·  " + e.getLocalEncontrada(), Tema.TEXTO_SUAVE, Tema.FONTE_NEGRITO);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        c.add(sub);
        c.add(secao("O QUE VOCÊ VIU"));
        c.add(texto(e.getDetalhe()));
        c.add(secao("LAUDO"));
        if (e.isAnalisada()) {
            c.add(texto(e.analisar()));
        } else {
            JLabel pend = Visual.rotulo("Laudo pendente. Clique em Analisar (não gasta ação).", Tema.TEXTO_SUAVE, Tema.FONTE);
            pend.setAlignmentX(LEFT_ALIGNMENT);
            c.add(pend);
            c.add(Box.createVerticalStrut(10));
            BotaoJogo analisar = new BotaoJogo("Analisar evidência");
            analisar.setAlignmentX(LEFT_ALIGNMENT);
            analisar.addActionListener(ev -> {
                e.setAnalisada(true);
                narrar("Laboratório", e.analisar());
            });
            c.add(analisar);
        }
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(c, BorderLayout.NORTH);
        card.add(Visual.rolagem(topo), BorderLayout.CENTER);
        card.revalidate();
        card.repaint();
    }

    // ---------- aba Diário ----------
    private JPanel abaDiario() {
        Lista<Depoimento> lista = new Lista<>();
        CardPanel direita = painelDireito();
        List<Depoimento> deps = caso.getDepoimentos();
        lista.definir(deps,
                d -> new ItemLista(Avatar.paraSuspeito(d.getEntrevistado().getNome(),
                        d.isContradicoes() ? Tema.PERIGO : corDe(d.getEntrevistado().getNome()), 38),
                        d.getEntrevistado().getNome(), d.isContradicoes() ? "⚠ Contradição" : "Depoimento"),
                d -> {
                    depoimentoSel = deps.indexOf(d);
                    preencherDepoimento(direita, d);
                });
        if (deps.isEmpty()) {
            direita.add(Visual.rotulo("Nenhum depoimento ainda. Interrogue os suspeitos.",
                    Tema.TEXTO_SUAVE, Tema.FONTE), BorderLayout.NORTH);
        } else {
            if (depoimentoSel >= deps.size()) depoimentoSel = 0;
            lista.selecionar(depoimentoSel);
        }
        return duasColunas(lista, direita);
    }

    private void preencherDepoimento(CardPanel card, Depoimento d) {
        card.removeAll();
        JPanel c = new JPanel();
        c.setOpaque(false);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        JLabel t = Visual.rotulo(d.getEntrevistado().getNome(), Tema.OURO_CLARO, Tema.serif(Font.BOLD, 23f));
        t.setAlignmentX(LEFT_ALIGNMENT);
        c.add(t);
        String data = d.getData() == null ? "-" : d.getData().format(Visual.FORMATO_DATA);
        JLabel sub = Visual.rotulo("Depoimento em " + data, Tema.TEXTO_SUAVE, Tema.FONTE_NEGRITO);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        c.add(sub);
        if (d.isContradicoes()) {
            c.add(Box.createVerticalStrut(8));
            Visual.Chip chip = new Visual.Chip("⚠ CONTRADIÇÃO ENCONTRADA", Tema.PERIGO);
            chip.setAlignmentX(LEFT_ALIGNMENT);
            c.add(chip);
        }
        c.add(secao("O QUE FOI DITO"));
        c.add(texto(d.getConteudo()));
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(c, BorderLayout.NORTH);
        card.add(Visual.rolagem(topo), BorderLayout.CENTER);
        card.revalidate();
        card.repaint();
    }

    // ---------- ações do jogo ----------
    private void explorar(Cenario c) {
        try {
            Resultado r = jogo.explorar(caso, c);
            nav.salvar();
            narrar(r.getFalante(), c.isExplorado() && r.getReveladas().isEmpty() && r.getTexto().startsWith("Você já")
                    ? r.getTexto() : r.getTexto());
            if (!r.getReveladas().isEmpty()) {
                aba = 1;
                mostrarProvas(r.getReveladas());
            }
        } catch (ValidacaoException e) {
            narrar("Aviso", e.getMessage());
        }
    }

    /** Abre a foto de cada prova recém-descoberta. */
    private void mostrarProvas(List<Evidencia> novas) {
        SwingUtilities.invokeLater(() -> {
            for (Evidencia ev : novas) ProvaDialog.abrir(janela(), ev, true);
        });
    }

    private void interrogar(Suspeito s, Pergunta p) {
        try {
            Resultado r = jogo.interrogar(caso, s, p);
            nav.salvar();
            narrarResultado(r);
        } catch (ValidacaoException e) {
            narrar("Aviso", e.getMessage());
        }
    }

    private void apresentar(Suspeito s, Evidencia ev) {
        try {
            Resultado r = jogo.apresentar(caso, s, ev);
            nav.salvar();
            narrarResultado(r);
        } catch (ValidacaoException e) {
            narrar("Aviso", e.getMessage());
        }
    }

    private void narrarResultado(Resultado r) {
        StringBuilder sb = new StringBuilder(r.getTexto());
        if (r.isContradicao()) sb.append("\n⚠ CONTRADIÇÃO registrada no Diário!");
        if (!r.getReveladas().isEmpty()) {
            sb.append("\n★ Nova evidência: ");
            for (int i = 0; i < r.getReveladas().size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(r.getReveladas().get(i).getDescricao());
            }
        }
        narrar(r.getFalante(), sb.toString());
        if (!r.getReveladas().isEmpty()) mostrarProvas(r.getReveladas());
    }

    private void pedirDica() {
        try {
            String d = jogo.dica(caso);
            nav.salvar();
            narrar("Delegado Rocha", d);
        } catch (ValidacaoException e) {
            narrar("Aviso", e.getMessage());
        }
    }

    private void acusar() {
        AcusacaoDialog.abrir(janela(), caso, jogo, this::aposVeredito);
    }

    private void aposVeredito(Veredito v) {
        nav.salvar();
        final CasoCriminal atual = caso;
        VereditoDialog.abrir(janela(), atual, v,
                () -> {
                    nav.setCasoAtual(atual);
                    nav.mostrar("Relatórios");
                },
                () -> nav.mostrar("Casos"),
                () -> nav.abrirCaso(service.reiniciarCaso(atual)));
        if (caso == atual) {
            pendente = new String[]{"Delegado Rocha", v.isSucesso()
                    ? "Excelente trabalho, detetive!" : "Ainda há pontas soltas. Revise as provas e tente de novo."};
            montar();
        }
    }
}