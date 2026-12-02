package investigacao.ui;

import investigacao.model.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Quadro de evidências (inspirado nos "quadros de dedução" dos jogos de detetive):
 * locais examinados no topo, fotos das evidências no meio e suspeitos embaixo,
 * ligados por fios. Fio dourado = onde a evidência foi achada; fio azul = suspeito reagiu à evidência;
 * fio vermelho = contradição provocada.
 */
public class QuadroPanel extends JComponent {
    private static final int CARTA_L = 158, CARTA_A = 96;
    private static final Color PAPEL = new Color(0xEC, 0xE4, 0xCF);
    private static final Color TINTA = new Color(0x2A, 0x24, 0x1A);

    private final CasoCriminal caso;
    private final Consumer<Evidencia> aoAbrirEvidencia;
    private final Map<Evidencia, Rectangle> areas = new LinkedHashMap<>();
    private Evidencia sobre;

    public QuadroPanel(CasoCriminal caso, Consumer<Evidencia> aoAbrirEvidencia) {
        this.caso = caso;
        this.aoAbrirEvidencia = aoAbrirEvidencia;
        setOpaque(false);
        setPreferredSize(new Dimension(600, 420));
        addMouseMotionListener(new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                Evidencia achada = null;
                for (Map.Entry<Evidencia, Rectangle> en : areas.entrySet()) if (en.getValue().contains(e.getPoint())) achada = en.getKey();
                if (achada != sobre) {
                    sobre = achada;
                    setCursor(Cursor.getPredefinedCursor(achada == null ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
                    repaint();
                }
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (sobre != null && QuadroPanel.this.aoAbrirEvidencia != null) QuadroPanel.this.aoAbrirEvidencia.accept(sobre);
            }
            @Override public void mouseExited(MouseEvent e) { sobre = null; repaint(); }
        });
    }

    private static int tilt(String s) { return (Math.abs(s.hashCode()) % 5) - 2; }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);
        int w = getWidth(), h = getHeight();

        // mesa de feltro azul-petróleo com grade discreta
        RoundRectangle2D moldura = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 16, 16);
        g.setPaint(new GradientPaint(0, 0, new Color(0x12, 0x33, 0x45), 0, h, new Color(0x08, 0x1A, 0x27)));
        g.fill(moldura);
        g.setClip(moldura);
        g.setColor(new Color(255, 255, 255, 9));
        for (int x = 0; x < w; x += 28) g.drawLine(x, 0, x, h);
        for (int y = 0; y < h; y += 28) g.drawLine(0, y, w, y);
        g.setPaint(new RadialGradientPaint(w / 2f, h / 2f, Math.max(w, h) * 0.7f, new float[]{0.5f, 1f},
                new Color[]{new Color(0, 0, 0, 0), new Color(0, 0, 0, 120)}));
        g.fillRect(0, 0, w, h);
        g.setClip(null);
        g.setColor(Tema.BORDA);
        g.draw(moldura);

        // título e legenda
        g.setFont(Tema.rastro(Tema.sans(Font.BOLD, 10.5f), 0.16f));
        g.setColor(Tema.OURO);
        g.drawString("QUADRO DE EVIDÊNCIAS", 20, 26);

        List<Evidencia> evs = new ArrayList<>(caso.getEvidencias());
        List<Suspeito> suspeitos = caso.getSuspeitos();
        List<Cenario> locais = new ArrayList<>();
        for (Cenario c : caso.getCenarios()) if (c.isExplorado()) locais.add(c);
        areas.clear();

        if (evs.isEmpty()) {
            g.setFont(Tema.serif(Font.ITALIC, 16f));
            g.setColor(Tema.TEXTO_SUAVE);
            String t = "O quadro está vazio. Vasculhe os cenários para fixar as primeiras evidências.";
            g.drawString(t, (w - g.getFontMetrics().stringWidth(t)) / 2, h / 2);
            suspeitosLinha(g, suspeitos, w, h, new LinkedHashMap<>());
            g.dispose();
            return;
        }

        // --- posições ---
        int topoY = 52, margem = 24;
        Map<Cenario, Point2D> pinLocal = new LinkedHashMap<>();
        for (int i = 0; i < locais.size(); i++) {
            double x = margem + 70 + (w - 2 * margem - 140) * (locais.size() == 1 ? 0.5 : i / (double) (locais.size() - 1));
            pinLocal.put(locais.get(i), new Point2D.Double(x, topoY + 13));
        }

        int cols = Math.max(1, (w - 2 * margem) / (CARTA_L + 26));
        int linhas = (evs.size() + cols - 1) / cols;
        double areaY0 = topoY + 52, areaY1 = h - 120;
        double passoY = linhas <= 1 ? 0 : Math.min(CARTA_A + 38, (areaY1 - areaY0 - CARTA_A) / (linhas - 1));
        double larg = (w - 2 * margem) / (double) cols;
        Map<Evidencia, Point2D> pinEv = new LinkedHashMap<>();
        Map<Evidencia, Point2D> centro = new LinkedHashMap<>();
        for (int i = 0; i < evs.size(); i++) {
            int c = i % cols, l = i / cols;
            int n = Math.min(cols, evs.size() - l * cols);
            double offset = (cols - n) * larg / 2.0;
            double cx = margem + offset + larg * (c + 0.5), y = areaY0 + l * passoY + (c % 2) * 8;
            pinEv.put(evs.get(i), new Point2D.Double(cx, y + 4));
            centro.put(evs.get(i), new Point2D.Double(cx, y + CARTA_A / 2.0));
        }

        // --- fios (atrás das fotos) ---
        for (Evidencia e : evs) {
            for (Cenario c : locais) {
                if (c.getEvidencias().contains(e.getCodigo())) {
                    fio(g, pinLocal.get(c), pinEv.get(e), Tema.OURO, 1.6f, 0.10);
                }
            }
        }
        Map<Suspeito, Point2D> pinSusp = posSuspeitos(suspeitos, w, h);
        for (Suspeito s : suspeitos) {
            for (Evidencia e : evs) {
                Reacao r = s.getReacao(e.getCodigo());
                if (r == null || !r.isUsada()) continue;
                Point2D de = pinSusp.get(s), ate = pinEv.get(e);
                fio(g, de, new Point2D.Double(ate.getX(), ate.getY() + CARTA_A - 8), r.isContradicao() ? Tema.PERIGO : Tema.AZUL,
                        r.isContradicao() ? 2.4f : 1.5f, 0.07);
            }
        }

        // --- locais ---
        for (Map.Entry<Cenario, Point2D> en : pinLocal.entrySet()) etiqueta(g, en.getKey().getNome(), en.getValue());

        // --- evidências ---
        for (Evidencia e : evs) {
            Point2D p = pinEv.get(e);
            Rectangle r = carta(g, e, p.getX() - CARTA_L / 2.0, p.getY() - 4, e == sobre);
            areas.put(e, r);
        }
        suspeitosLinha(g, suspeitos, w, h, null);

        // legenda
        int lx = w - 330, ly = 26;
        g.setFont(Tema.sans(Font.PLAIN, 10.5f));
        legenda(g, lx, ly, Tema.OURO, "local");
        legenda(g, lx + 70, ly, Tema.AZUL, "reação");
        legenda(g, lx + 145, ly, Tema.PERIGO, "contradição");
        g.dispose();
    }

    private Map<Suspeito, Point2D> posSuspeitos(List<Suspeito> ss, int w, int h) {
        Map<Suspeito, Point2D> m = new LinkedHashMap<>();
        for (int i = 0; i < ss.size(); i++) {
            double x = 24 + (w - 48) * (i + 0.5) / ss.size();
            m.put(ss.get(i), new Point2D.Double(x, h - 92));
        }
        return m;
    }

    private void suspeitosLinha(Graphics2D g, List<Suspeito> ss, int w, int h, Object ignorado) {
        Map<Suspeito, Point2D> pos = posSuspeitos(ss, w, h);
        for (Map.Entry<Suspeito, Point2D> en : pos.entrySet()) {
            Suspeito s = en.getKey();
            double x = en.getValue().getX(), y = en.getValue().getY();
            Color cor = new Color[]{new Color(0x3D, 0x6F, 0xB5), new Color(0x8E, 0x4A, 0x9E), new Color(0x2E, 0x8B, 0x6E),
                    new Color(0xB5, 0x6A, 0x2F), new Color(0x5A, 0x6B, 0x8C)}[Math.abs(s.getNome().hashCode()) % 5];
            // moldura de foto
            AffineTransform velho = g.getTransform();
            g.rotate(Math.toRadians(tilt(s.getNome())), x, y + 34);
            RoundRectangle2D foto = new RoundRectangle2D.Double(x - 96, y - 6, 192, 84, 8, 8);
            g.setColor(new Color(0, 0, 0, 90));
            g.fill(new RoundRectangle2D.Double(x - 94, y - 2, 192, 84, 8, 8));
            g.setPaint(new GradientPaint(0, (float) y, new Color(0x16, 0x35, 0x4C), 0, (float) (y + 80), new Color(0x0D, 0x22, 0x32)));
            g.fill(foto);
            g.setColor(Tema.alfa(Tema.OURO, 150));
            g.setStroke(new BasicStroke(1.2f));
            g.draw(foto);
            Avatar av = new Avatar(Avatar.iniciais(s.getNome()), cor, 54);
            av.setSize(54, 54);
            Graphics2D ga = (Graphics2D) g.create((int) x - 88, (int) y + 9, 54, 54);
            av.paint(ga);
            ga.dispose();
            g.setFont(Tema.serif(Font.BOLD, 13f));
            g.setColor(Tema.OURO_CLARO);
            g.drawString(cortar(g, s.getNome(), 120), (float) (x - 26), (float) (y + 30));
            g.setFont(Tema.sans(Font.PLAIN, 10.5f));
            g.setColor(Tema.TEXTO_SUAVE);
            g.drawString(cortar(g, s.getProfissao() == null ? "" : s.getProfissao(), 120), (float) (x - 26), (float) (y + 47));
            g.setTransform(velho);
            alfinete(g, x, y - 6, Tema.OURO);
        }
    }

    // ---------- desenho de peças ----------
    private Rectangle carta(Graphics2D g, Evidencia e, double x, double y, boolean destaque) {
        AffineTransform velho = g.getTransform();
        double cx = x + CARTA_L / 2.0, cy = y + CARTA_A / 2.0;
        g.rotate(Math.toRadians(tilt(e.getCodigo() == null ? e.getDescricao() : e.getCodigo())), cx, cy);
        double esc = destaque ? 1.04 : 1.0;
        g.translate(cx, cy);
        g.scale(esc, esc);
        g.translate(-cx, -cy);
        // sombra e papel
        g.setColor(new Color(0, 0, 0, destaque ? 120 : 90));
        g.fill(new RoundRectangle2D.Double(x + 3, y + 5, CARTA_L, CARTA_A, 5, 5));
        g.setPaint(new GradientPaint(0, (float) y, Color.WHITE.equals(PAPEL) ? PAPEL : new Color(0xF4, 0xEE, 0xDC), 0, (float) (y + CARTA_A), new Color(0xDD, 0xD3, 0xBA)));
        g.fill(new RoundRectangle2D.Double(x, y, CARTA_L, CARTA_A, 5, 5));
        if (destaque) {
            g.setColor(Tema.OURO);
            g.setStroke(new BasicStroke(2f));
            g.draw(new RoundRectangle2D.Double(x, y, CARTA_L, CARTA_A, 5, 5));
        }
        // faixa do tipo
        Color tipo = DetalhesCasoPanel.corTipo(e);
        g.setColor(tipo);
        g.fill(new Rectangle2D.Double(x + 8, y + 16, 5, CARTA_A - 30));
        g.setFont(Tema.rastro(Tema.sans(Font.BOLD, 8.5f), 0.12f));
        g.setColor(tipo.darker());
        g.drawString(e.getTipo().toUpperCase(), (float) (x + 20), (float) (y + 22));
        // título quebrado em até 3 linhas
        g.setFont(Tema.serif(Font.BOLD, 12.5f));
        g.setColor(TINTA);
        FontMetrics fm = g.getFontMetrics();
        List<String> linhas = quebrar(fm, e.getDescricao(), CARTA_L - 34, 3);
        for (int i = 0; i < linhas.size(); i++) g.drawString(linhas.get(i), (float) (x + 20), (float) (y + 40 + i * 15));
        // selos
        if (e.isAnalisada()) selo(g, "ANALISADA", x + CARTA_L - 76, y + CARTA_A - 14, new Color(0x2E, 0x8B, 0x57));
        if (e.isNova()) selo(g, "NOVO", x + CARTA_L - 44, y + 8, Tema.PERIGO);
        alfinete(g, x + CARTA_L / 2.0, y + 4, Tema.PERIGO);
        Rectangle area = g.getTransform().createTransformedShape(new Rectangle2D.Double(x, y, CARTA_L, CARTA_A)).getBounds();
        g.setTransform(velho);
        return area;
    }

    private static void selo(Graphics2D g, String t, double x, double y, Color cor) {
        Font f = Tema.rastro(Tema.sans(Font.BOLD, 8f), 0.1f);
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        double w = fm.stringWidth(t) + 10;
        AffineTransform v = g.getTransform();
        g.rotate(Math.toRadians(-6), x + w / 2, y);
        g.setColor(Tema.alfa(cor, 40));
        g.fill(new RoundRectangle2D.Double(x, y - 9, w, 14, 3, 3));
        g.setColor(cor);
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new RoundRectangle2D.Double(x, y - 9, w, 14, 3, 3));
        g.drawString(t, (float) (x + 5), (float) (y + 1));
        g.setTransform(v);
    }

    private static void etiqueta(Graphics2D g, String texto, Point2D centro) {
        g.setFont(Tema.rastro(Tema.sans(Font.BOLD, 10.5f), 0.06f));
        FontMetrics fm = g.getFontMetrics();
        String t = cortar(g, texto, 150);
        double w = fm.stringWidth(t) + 26, h = 26, x = centro.getX() - w / 2, y = centro.getY() - h / 2;
        g.setColor(new Color(0, 0, 0, 80));
        g.fill(new RoundRectangle2D.Double(x + 2, y + 3, w, h, 13, 13));
        g.setPaint(new GradientPaint(0, (float) y, new Color(0x1B, 0x43, 0x58), 0, (float) (y + h), new Color(0x0F, 0x2D, 0x40)));
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 13, 13));
        g.setColor(Tema.alfa(Tema.OURO, 190));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new RoundRectangle2D.Double(x, y, w, h, 13, 13));
        g.setColor(Tema.OURO_CLARO);
        g.drawString(t, (float) (x + 13), (float) (y + (h + fm.getAscent() - fm.getDescent()) / 2));
        alfinete(g, centro.getX(), y + h, Tema.OURO);
    }

    /** Fio com leve curvatura (peso), sombra e cor. */
    private static void fio(Graphics2D g, Point2D a, Point2D b, Color cor, float espessura, double peso) {
        double mx = (a.getX() + b.getX()) / 2, my = (a.getY() + b.getY()) / 2 + a.distance(b) * peso + 12;
        QuadCurve2D c = new QuadCurve2D.Double(a.getX(), a.getY(), mx, my, b.getX(), b.getY());
        g.setStroke(new BasicStroke(espessura + 1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0, 0, 0, 70));
        QuadCurve2D sombra = new QuadCurve2D.Double(a.getX() + 1.5, a.getY() + 3, mx + 1.5, my + 3, b.getX() + 1.5, b.getY() + 3);
        g.draw(sombra);
        g.setStroke(new BasicStroke(espessura, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(cor);
        g.draw(c);
    }

    private static void alfinete(Graphics2D g, double x, double y, Color cor) {
        g.setColor(new Color(0, 0, 0, 100));
        g.fill(new Ellipse2D.Double(x - 4, y - 2, 9, 9));
        g.setPaint(new RadialGradientPaint((float) (x - 1.5), (float) (y - 2.5), 6f, new float[]{0f, 1f},
                new Color[]{cor.brighter().brighter(), cor.darker()}));
        g.fill(new Ellipse2D.Double(x - 4.5, y - 4.5, 9, 9));
    }

    private static void legenda(Graphics2D g, int x, int y, Color cor, String t) {
        g.setColor(cor);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(x, y - 4, x + 18, y - 4);
        g.setColor(Tema.TEXTO_SUAVE);
        g.drawString(t, x + 24, y);
    }

    private static String cortar(Graphics2D g, String t, int larguraMax) {
        FontMetrics fm = g.getFontMetrics();
        if (fm.stringWidth(t) <= larguraMax) return t;
        while (t.length() > 1 && fm.stringWidth(t + "…") > larguraMax) t = t.substring(0, t.length() - 1);
        return t + "…";
    }

    private static List<String> quebrar(FontMetrics fm, String texto, int largura, int maxLinhas) {
        List<String> res = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        for (String palavra : texto.split("\\s+")) {
            String teste = atual.length() == 0 ? palavra : atual + " " + palavra;
            if (fm.stringWidth(teste) <= largura) { atual = new StringBuilder(teste); continue; }
            if (atual.length() > 0) res.add(atual.toString());
            atual = new StringBuilder(palavra);
            if (res.size() == maxLinhas) break;
        }
        if (res.size() < maxLinhas && atual.length() > 0) res.add(atual.toString());
        if (res.size() == maxLinhas) {
            String ultima = res.get(maxLinhas - 1);
            boolean cortou = !String.join(" ", res).equals(texto.trim().replaceAll("\\s+", " "));
            if (cortou) {
                while (ultima.length() > 1 && fm.stringWidth(ultima + "…") > largura) ultima = ultima.substring(0, ultima.length() - 1);
                res.set(maxLinhas - 1, ultima + "…");
            }
        }
        return res;
    }
}
