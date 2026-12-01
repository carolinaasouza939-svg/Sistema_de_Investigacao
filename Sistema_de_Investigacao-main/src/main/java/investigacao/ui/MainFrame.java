package investigacao.ui;

import investigacao.exception.PersistenciaException;
import investigacao.model.CasoCriminal;
import investigacao.service.ArquivoService;
import investigacao.service.InvestigacaoService;
import investigacao.service.JogoService;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/** Janela principal: menu lateral + área de conteúdo. */
public class MainFrame extends JFrame implements Navegador {
    private final InvestigacaoService service;
    private final ArquivoService arquivos;
    private final CardLayout cartas = new CardLayout();
    private final JPanel conteudo = new JPanel(cartas);
    private final Map<String, PainelBase> telas = new LinkedHashMap<>();
    private final MenuLateral menu;
    private final DetalhesCasoPanel detalhes;
    private final JogoPanel jogoPanel;
    private CasoCriminal casoAtual;

    public MainFrame(InvestigacaoService service, ArquivoService arquivos) {
        super("Sistema de Investigação Criminal");
        this.service = service;
        this.arquivos = arquivos;
        JogoService jogo = new JogoService();
        this.detalhes = new DetalhesCasoPanel(this, service);
        this.jogoPanel = new JogoPanel(this, service, jogo);

        telas.put("Início", new InicioPanel(this, service));
        telas.put("Casos", new CasosPanel(this, service));
        telas.put("Ranking", new RankingPanel(this, service));
        telas.put("Relatórios", new RelatorioPanel(this, service));
        telas.put("Modo livre", new EvidenciasPanel(this, service));
        telas.put("Jogo", jogoPanel);
        telas.put("Detalhes", detalhes);
        telas.forEach((nome, painel) -> conteudo.add(painel, nome));
        conteudo.setBackground(Tema.FUNDO);

        this.menu = new MenuLateral(this::mostrar, this::sair);
        getContentPane().setBackground(Tema.FUNDO);
        setLayout(new BorderLayout());
        add(menu, BorderLayout.WEST);
        add(conteudo, BorderLayout.CENTER);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) { sair(); }
        });
        setSize(1240, 800);
        setMinimumSize(new Dimension(1180, 740));
        setLocationRelativeTo(null);
        mostrar("Início");
    }

    // ---------- Navegador ----------
    @Override
    public void mostrar(String nome) {
        PainelBase p = telas.get(nome);
        p.atualizar();
        cartas.show(conteudo, nome);
        String destaque = (nome.equals("Detalhes") || nome.equals("Jogo")) ? "Casos" : nome;
        menu.selecionar(destaque);
    }

    @Override
    public void abrirCaso(CasoCriminal caso) {
        if (service.estaBloqueado(caso)) {
            Visual.info(this, "Este caso está bloqueado.\nResolva antes: \"" + service.tituloAnterior(caso) + "\".");
            return;
        }
        casoAtual = caso;
        if (caso.isJogavel()) {
            cartas.show(conteudo, "Jogo");
            jogoPanel.carregar(caso);
            mostrar("Jogo");
        } else {
            detalhes.carregar(caso);
            mostrar("Detalhes");
        }
    }

    @Override public CasoCriminal getCasoAtual() { return casoAtual; }
    @Override public void setCasoAtual(CasoCriminal caso) { this.casoAtual = caso; }

    @Override
    public void novoCaso() {
        Formularios.novoCaso(this, service, this::abrirCaso);
    }

    @Override
    public void salvar() {
        try {
            arquivos.salvar(service.listarCasos(), ArquivoService.ARQUIVO_PADRAO);
        } catch (PersistenciaException ex) {
            System.err.println(ex.getMessage());
        }
    }

    private void sair() {
        try {
            arquivos.salvar(service.listarCasos(), ArquivoService.ARQUIVO_PADRAO);
        } catch (PersistenciaException ex) {
            Visual.erro(this, ex.getMessage());
        }
        dispose();
        System.exit(0);
    }
}
