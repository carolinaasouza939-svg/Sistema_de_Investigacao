package investigacao.ui;

import investigacao.model.CasoCriminal;
import investigacao.model.Patente;
import investigacao.service.InvestigacaoService;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/** Tela inicial: banner, patente do jogador e os casos. */
public class InicioPanel extends PainelBase {
    private final Navegador nav;
    private final InvestigacaoService service;
    private final JPanel linha = new JPanel(new GridLayout(1, 3, 14, 0));
    private final JLabel patente = Visual.rotulo(" ", Tema.OURO_CLARO, Tema.FONTE_SUBTITULO);
    private final JLabel estrelas = Visual.rotulo(" ", Tema.OURO, Tema.sans(Font.BOLD, 14f));
    private final JLabel meta = Visual.rotulo(" ", Tema.TEXTO_SUAVE, Tema.FONTE);
    private final Barra progresso = new Barra(Tema.OURO, 220);

    public InicioPanel(Navegador nav, InvestigacaoService service) {
        super();
        this.nav = nav;
        this.service = service;

        JPanel norte = new JPanel(new BorderLayout(0, 12));
        norte.setOpaque(false);
        norte.add(new Banner(nav, service), BorderLayout.NORTH);
        norte.add(faixaPatente(), BorderLayout.CENTER);
        add(norte, BorderLayout.NORTH);

        JPanel meio = new JPanel(new BorderLayout(0, 12));
        meio.setOpaque(false);
        JPanel cab = new JPanel(new BorderLayout());
        cab.setOpaque(false);
        cab.add(Visual.rotulo("Casos", Tema.OURO_CLARO, Tema.FONTE_SUBTITULO), BorderLayout.WEST);
        cab.add(Visual.link("Ver todos  →", () -> nav.mostrar("Casos")), BorderLayout.EAST);
        meio.add(cab, BorderLayout.NORTH);
        linha.setOpaque(false);
        JPanel envolve = new JPanel(new BorderLayout());
        envolve.setOpaque(false);
        envolve.add(linha, BorderLayout.NORTH);
        JPanel passos = new JPanel(new BorderLayout());
        passos.setOpaque(false);
        passos.add(comoJogar(), BorderLayout.NORTH);
        envolve.add(passos, BorderLayout.CENTER);
        meio.add(envolve, BorderLayout.CENTER);
        add(meio, BorderLayout.CENTER);
    }

    /** Três passos do jogo, no estilo de ficha numerada. */
    private JPanel comoJogar() {
        String[][] passos = {
                {"1", "Investigue", "Vasculhe os cenários e reúna evidências. Cada busca custa uma ação."},
                {"2", "Interrogue", "Faça perguntas e apresente provas para expor contradições."},
                {"3", "Acuse", "Aponte culpado, motivo e método. Errar custa credibilidade."}};
        JPanel linhaPassos = new JPanel(new GridLayout(1, 3, 14, 0));
        linhaPassos.setOpaque(false);
        linhaPassos.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        for (String[] p : passos) {
            CardPanel c = new CardPanel(new BorderLayout(14, 0));
            c.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
            JLabel n = new JLabel(p[0], SwingConstants.CENTER);
            n.setFont(Tema.serif(Font.BOLD, 34f));
            n.setForeground(Tema.OURO);
            n.setPreferredSize(new Dimension(34, 40));
            c.add(n, BorderLayout.WEST);
            JPanel t = new JPanel();
            t.setOpaque(false);
            t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
            t.add(Visual.rotulo(p[1], Tema.OURO_CLARO, Tema.serif(Font.BOLD, 16f)));
            t.add(Box.createVerticalStrut(3));
            t.add(Visual.rotulo(Visual.html(p[2], 190), Tema.TEXTO_SUAVE, Tema.FONTE));
            c.add(t, BorderLayout.CENTER);
            linhaPassos.add(c);
        }
        return linhaPassos;
    }

    private JPanel faixaPatente() {
        CardPanel card = new CardPanel(new BorderLayout(14, 0));
        card.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        card.add(new Distintivo(34, 40), BorderLayout.WEST);
        JPanel meioTxt = new JPanel();
        meioTxt.setOpaque(false);
        meioTxt.setLayout(new BoxLayout(meioTxt, BoxLayout.Y_AXIS));
        JLabel rotulo = Tema.sobretitulo("Sua patente");
        meioTxt.add(rotulo);
        meioTxt.add(patente);
        card.add(meioTxt, BorderLayout.CENTER);

        JPanel dir = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 4));
        dir.setOpaque(false);
        dir.add(meta);
        dir.add(progresso);
        dir.add(estrelas);
        card.add(dir, BorderLayout.EAST);
        return card;
    }

    @Override
    public void atualizar() {
        Patente p = service.patente();
        patente.setText(p.toString());
        int total = service.totalEstrelas();
        estrelas.setText("★ " + total + " / " + service.estrelasMaximas());
        Patente prox = p.proxima();
        if (prox == null) {
            meta.setText("Patente máxima!");
            progresso.setValores(1, 1);
        } else {
            int base = p.getMinimoEstrelas();
            meta.setText("Próxima: " + prox + " (" + prox.getMinimoEstrelas() + " ★)");
            progresso.setValores(total - base, prox.getMinimoEstrelas() - base);
        }

        linha.removeAll();
        List<CasoCriminal> casos = service.listarCasos();
        for (int i = 0; i < 3; i++) {
            if (i < casos.size()) {
                CasoCriminal c = casos.get(i);
                linha.add(new CasoCard(c, service.estaBloqueado(c), () -> nav.abrirCaso(c)));
            } else {
                JPanel vazio = new JPanel();
                vazio.setOpaque(false);
                linha.add(vazio);
            }
        }
        linha.revalidate();
        linha.repaint();
    }

    /** Banner de abertura: cena noturna, impressão digital, brasão grande e chamada para jogar. */
    private static class Banner extends JPanel {
        Banner(Navegador nav, InvestigacaoService service) {
            super(new BorderLayout());
            setOpaque(false);
            setPreferredSize(new Dimension(100, 250));
            JPanel txt = new JPanel();
            txt.setOpaque(false);
            txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
            txt.setBorder(BorderFactory.createEmptyBorder(26, 34, 22, 0));
            txt.add(esq(Tema.sobretitulo("Sistema de")));
            txt.add(Box.createVerticalStrut(4));
            txt.add(esq(Visual.rotulo("INVESTIGAÇÃO", Tema.OURO_CLARO, Tema.rastro(Tema.serif(Font.BOLD, 40f), 0.04f))));
            txt.add(esq(Visual.rotulo("CRIMINAL", Tema.TEXTO, Tema.rastro(Tema.serif(Font.BOLD, 40f), 0.04f))));
            txt.add(Box.createVerticalStrut(8));
            txt.add(esq(Visual.rotulo("Analise. Investigue. Resolva.", Tema.TEXTO_SUAVE, Tema.serif(Font.ITALIC, 17f))));
            txt.add(Box.createVerticalStrut(16));

            JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            botoes.setOpaque(false);
            botoes.setAlignmentX(LEFT_ALIGNMENT);
            BotaoJogo jogar = new BotaoJogo("▶   Continuar investigação");
            jogar.addActionListener(e -> {
                CasoCriminal c = service.proximoCaso();
                if (c != null) nav.abrirCaso(c);
            });
            BotaoJogo livre = new BotaoJogo("+   Caso livre", false);
            livre.addActionListener(e -> nav.novoCaso());
            botoes.add(jogar);
            botoes.add(Box.createHorizontalStrut(10));
            botoes.add(livre);
            txt.add(botoes);
            add(txt, BorderLayout.WEST);

            JPanel brasao = new JPanel(new GridBagLayout());
            brasao.setOpaque(false);
            brasao.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 56));
            brasao.add(new Distintivo(170, 198));
            add(brasao, BorderLayout.EAST);
        }

        private static JComponent esq(JComponent c) {
            c.setAlignmentX(LEFT_ALIGNMENT);
            return c;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            int w = getWidth(), h = getHeight();
            Shape forma = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 18, 18);
            g.setClip(forma);
            Capa.pintarCena(g, w, h, 2, false);
            // escurece a esquerda para o texto ficar legível
            g.setPaint(new GradientPaint(0, 0, Tema.alfa(Tema.FUNDO, 235), w * 0.62f, 0, Tema.alfa(Tema.FUNDO, 40)));
            g.fillRect(0, 0, w, h);

            // impressão digital atrás do brasão
            double cx = w - 56 - 85, cy = h * 0.50;
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 1; i <= 16; i++) {
                double r = i * 10.5;
                g.setColor(new Color(255, 255, 255, 10 + i));
                g.draw(new Arc2D.Double(cx - r * 0.85, cy - r * 1.1, r * 1.7, r * 2.2,
                        (i * 41) % 360, 290 - (i * 13) % 90, Arc2D.OPEN));
            }

            // fita de isolamento no canto inferior direito
            AffineTransform antigo = g.getTransform();
            g.rotate(-0.22, w * 0.9, h * 0.95);
            int fx = (int) (w * 0.66), fy = (int) (h * 0.88), fw = (int) (w * 0.55), fh = 22;
            g.setColor(new Color(0xF2, 0xC2, 0x1B));
            g.fillRect(fx, fy, fw, fh);
            g.setColor(new Color(0x14, 0x14, 0x14));
            for (int x = fx - fh; x < fx + fw; x += 28) {
                Path2D p = new Path2D.Double();
                p.moveTo(x, fy + fh);
                p.lineTo(x + 11, fy + fh);
                p.lineTo(x + 11 + fh, fy);
                p.lineTo(x + fh, fy);
                p.closePath();
                g.fill(p);
            }
            g.setTransform(antigo);

            g.setClip(null);
            g.setColor(Tema.alfa(Tema.OURO, 120));
            g.setStroke(new BasicStroke(1.2f));
            g.draw(forma);
            g.dispose();
        }
    }
}
