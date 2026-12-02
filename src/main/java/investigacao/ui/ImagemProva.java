package investigacao.ui;

import investigacao.model.Evidencia;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.text.Normalizer;

/**
 * "Foto de perícia" de uma evidência, desenhada em Java2D: mesa escura sob holofote, o objeto,
 * plaqueta numerada amarela, régua de escala e etiqueta da prova. Cada prova do catálogo
 * tem seu desenho; provas novas caem num desenho padrão pelo tipo (física, digital, testemunhal).
 */
public class ImagemProva extends JComponent {
    private final Evidencia prova;

    public ImagemProva(Evidencia prova, int largura, int altura) {
        this.prova = prova;
        Dimension d = new Dimension(largura, altura);
        setPreferredSize(d);
        setMinimumSize(new Dimension(120, altura));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, altura));
    }

    private static String chave(Evidencia e) {
        String t = e.getDescricao() + " " + (e.getCodigo() == null ? "" : e.getCodigo());
        return Normalizer.normalize(t, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);
        int w = getWidth(), h = getHeight();
        RoundRectangle2D forma = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 14, 14);
        g.setClip(forma);

        // mesa + holofote
        g.setPaint(new GradientPaint(0, 0, new Color(0x1A, 0x22, 0x28), 0, h, new Color(0x07, 0x0B, 0x0F)));
        g.fillRect(0, 0, w, h);
        g.setPaint(new RadialGradientPaint(w * 0.5f, h * 0.45f, Math.max(w, h) * 0.62f, new float[]{0f, 1f},
                new Color[]{new Color(255, 244, 214, 150), new Color(255, 244, 214, 0)}));
        g.fillRect(0, 0, w, h);
        g.setColor(new Color(255, 255, 255, 8));
        for (int y = 0; y < h; y += 4) g.drawLine(0, y, w, y);

        double s = Math.min(w, h * 1.5) / 375.0;
        AffineTransform base = g.getTransform();
        g.translate(w / 2.0, h * 0.55);
        g.scale(s, s);
        desenhar(g, chave(prova), prova);
        g.setTransform(base);

        // plaqueta numerada
        int n = Math.max(1, prova.getIdEvidencia() % 99);
        g.setColor(new Color(0, 0, 0, 90));
        g.fillPolygon(new int[]{26, 52, 40}, new int[]{h - 18, h - 18, h - 52}, 3);
        Path2D tenda = new Path2D.Double();
        tenda.moveTo(24, h - 22); tenda.lineTo(50, h - 22); tenda.lineTo(40, h - 58); tenda.lineTo(34, h - 58); tenda.closePath();
        g.setColor(new Color(0xF2, 0xC2, 0x1B));
        g.fill(tenda);
        g.setColor(new Color(0x15, 0x15, 0x15));
        g.setFont(Tema.sans(Font.BOLD, 15f));
        String num = String.valueOf(n);
        g.drawString(num, 37 - g.getFontMetrics().stringWidth(num) / 2f, h - 30);

        // régua
        int rx = w - 20 - 150, ry = h - 22;
        g.setColor(new Color(0xE9, 0xDC, 0xB0));
        g.fillRect(rx, ry, 150, 9);
        g.setColor(new Color(0x30, 0x28, 0x10));
        for (int i = 0; i <= 15; i++) g.drawLine(rx + i * 10, ry, rx + i * 10, ry + (i % 5 == 0 ? 6 : 3));
        g.setFont(Tema.sans(Font.BOLD, 8f));
        g.drawString("cm", rx + 140, ry + 8);

        // etiqueta
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, w, 26);
        g.setFont(Tema.rastro(Tema.sans(Font.BOLD, 10f), 0.14f));
        g.setColor(Tema.OURO);
        g.drawString("PROVA Nº " + String.format("%02d", n) + "  ·  " + prova.getTipo().toUpperCase(), 14, 17);
        String local = prova.getLocalEncontrada() == null ? "" : prova.getLocalEncontrada().toUpperCase();
        g.setColor(Tema.TEXTO_SUAVE);
        g.drawString(local, w - 14 - g.getFontMetrics().stringWidth(local), 17);

        g.setPaint(new RadialGradientPaint(w / 2f, h / 2f, Math.max(w, h) * 0.75f, new float[]{0.6f, 1f},
                new Color[]{new Color(0, 0, 0, 0), new Color(0, 0, 0, 140)}));
        g.fillRect(0, 0, w, h);
        g.setClip(null);
        g.setColor(Tema.alfa(Tema.OURO, 140));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(forma);
        g.dispose();
    }

    // ---------- desenhos (centro em 0,0; espaço ~ 300 x 190) ----------
    private static void desenhar(Graphics2D g, String k, Evidencia e) {
        sombra(g, 0, 70, 120, 14);
        if (k.contains("cadeado")) cadeado(g);
        else if (k.contains("pegada")) pegada(g, k.contains("quadro"));
        else if (k.contains("camera") || k.contains("cftv")) camera(g, k.contains("desligada"), k.contains("estac"));
        else if (k.contains("sacola")) sacola(g);
        else if (k.contains("alicate")) alicate(g);
        else if (k.contains("chave")) chaveObj(g);
        else if (k.contains("solvente")) solvente(g);
        else if (k.contains("pendrive")) pendrive(g);
        else if (k.contains("cofre")) cofre(g);
        else if (k.contains("extrato")) papel(g, "EXTRATO", new String[]{"Saldo anterior", "Transferencia", "Deposito 48.000", "Saldo atual"}, null, true);
        else if (k.contains("cobranca") || k.contains("divida")) papel(g, k.contains("cobranca") ? "COBRANCA" : "NOTIFICACAO", new String[]{"Valor em atraso", "Vencimento expirado", "Sob pena de protesto"}, "VENCIDA", false);
        else if (k.contains("bilhete")) bilhete(g, "Esta preparada?\nE amanha.");
        else if (k.contains("carta") || k.contains("oferta")) papel(g, "OFERTA", new String[]{"Prezado restaurador,", "faco uma proposta", "pela peca original..."}, null, false);
        else if (e.getTipo().equals("Testemunhal")) depoimento(g);
        else if (e.getTipo().equals("Digital")) terminal(g, k);
        else caixaPadrao(g);
    }

    private static void sombra(Graphics2D g, double x, double y, double rx, double ry) {
        g.setPaint(new RadialGradientPaint((float) x, (float) y, (float) rx, new float[]{0f, 1f},
                new Color[]{new Color(0, 0, 0, 170), new Color(0, 0, 0, 0)}, MultipleGradientPaint.CycleMethod.NO_CYCLE));
        AffineTransform a = g.getTransform();
        g.translate(x, y); g.scale(1, ry / rx); g.translate(-x, -y);
        g.fill(new Ellipse2D.Double(x - rx, y - rx, rx * 2, rx * 2));
        g.setTransform(a);
    }

    private static Paint aco(double x1, double y1, double x2, double y2) {
        return new LinearGradientPaint((float) x1, (float) y1, (float) x2, (float) y2, new float[]{0f, 0.35f, 0.6f, 1f},
                new Color[]{new Color(0xE8, 0xEE, 0xF2), new Color(0x9A, 0xA6, 0xB0), new Color(0xD2, 0xDA, 0xE0), new Color(0x5A, 0x66, 0x70)});
    }

    private static void cadeado(Graphics2D g) {
        Stroke fino = new BasicStroke(13, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND);
        // haste do lado esquerdo: sobe, faz a curva e termina no ar (corte)
        g.setStroke(fino);
        g.setPaint(aco(-40, -80, 40, 0));
        Path2D haste = new Path2D.Double();
        haste.moveTo(-30, -14);
        haste.lineTo(-30, -50);
        haste.append(new Arc2D.Double(-30, -92, 60, 84, 180, -128, Arc2D.OPEN), true);
        g.draw(haste);
        // toco do lado direito, rente ao corpo
        g.draw(new Line2D.Double(30, -14, 30, -36));
        // faces do corte (metal vivo, brilhante)
        g.setColor(new Color(0xFF, 0xFA, 0xE0));
        g.fill(new Ellipse2D.Double(23.5, -41, 13, 8));
        g.fill(new Ellipse2D.Double(10, -80, 13, 8));
        g.setColor(new Color(0xFF, 0xE0, 0x80));
        g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int k = -1; k <= 1; k++) { // faíscas do corte
            g.draw(new Line2D.Double(48 + k * 4, -58, 58 + k * 9, -66 + Math.abs(k) * 4));
        }
        // corpo
        RoundRectangle2D c = new RoundRectangle2D.Double(-55, -15, 110, 80, 16, 16);
        g.setPaint(new GradientPaint(0, -15, new Color(0xC9, 0x9A, 0x2E), 0, 65, new Color(0x6E, 0x4E, 0x12)));
        g.fill(c);
        g.setColor(new Color(0x3B, 0x2A, 0x08));
        g.setStroke(new BasicStroke(2));
        g.draw(c);
        g.setColor(new Color(0x20, 0x16, 0x06));
        g.fill(new Ellipse2D.Double(-8, 10, 16, 16));
        g.fill(new Rectangle2D.Double(-4, 22, 8, 22));
        g.setColor(new Color(255, 255, 255, 70));
        g.fill(new RoundRectangle2D.Double(-48, -9, 96, 12, 8, 8));
        // pedaço cortado caído na mesa
        AffineTransform a = g.getTransform();
        g.translate(98, 52);
        g.rotate(0.5);
        g.setStroke(fino);
        g.setPaint(aco(0, -10, 0, 10));
        g.draw(new Arc2D.Double(-28, -28, 56, 56, 200, 110, Arc2D.OPEN));
        g.setColor(new Color(0xFF, 0xFA, 0xE0));
        g.fill(new Ellipse2D.Double(-34, -3, 13, 8));
        g.setTransform(a);
    }

    private static void pegada(Graphics2D g, boolean quadro) {
        if (quadro) { // piso de museu
            g.setColor(new Color(0x2B, 0x2F, 0x38));
            g.fill(new Rectangle2D.Double(-140, -70, 280, 140));
            g.setColor(new Color(255, 255, 255, 14));
            for (int i = -140; i < 140; i += 56) g.draw(new Line2D.Double(i, -70, i, 70));
        } else {
            g.setPaint(new LinearGradientPaint(-140, 0, 140, 0, new float[]{0f, 1f}, new Color[]{new Color(0x3A, 0x32, 0x28), new Color(0x2A, 0x24, 0x1C)}));
            g.fill(new Rectangle2D.Double(-140, -70, 280, 140));
        }
        AffineTransform a = g.getTransform();
        g.rotate(-0.25);
        Color tinta = quadro ? new Color(0x14, 0x14, 0x16) : new Color(0xC9, 0x92, 0x20, 200);
        g.setColor(tinta);
        Path2D sola = new Path2D.Double();
        sola.moveTo(-18, -66); sola.curveTo(-40, -60, -38, -10, -28, 0); sola.curveTo(-24, 14, -26, 30, -22, 40);
        sola.curveTo(-10, 52, 18, 52, 24, 38); sola.curveTo(28, 14, 26, -10, 30, -34); sola.curveTo(32, -62, 0, -76, -18, -66);
        sola.closePath();
        g.fill(sola);
        g.setColor(new Color(0, 0, 0, 120));
        g.setStroke(new BasicStroke(2));
        for (int i = -56; i < 40; i += 10) g.draw(new Line2D.Double(-24, i, 24, i + 4));
        g.setColor(new Color(255, 255, 255, quadro ? 25 : 70));
        g.fill(new Ellipse2D.Double(6, -52, 16, 8));
        g.setTransform(a);
    }

    private static void camera(Graphics2D g, boolean desligada, boolean estac) {
        RoundRectangle2D tela = new RoundRectangle2D.Double(-110, -72, 220, 132, 10, 10);
        g.setColor(new Color(0x10, 0x14, 0x18));
        g.fill(new RoundRectangle2D.Double(-118, -80, 236, 148, 14, 14));
        g.setPaint(desligada ? new GradientPaint(0, -72, new Color(0x08, 0x0A, 0x0C), 0, 60, new Color(0x03, 0x04, 0x05))
                : new GradientPaint(0, -72, new Color(0x2A, 0x4A, 0x4E), 0, 60, new Color(0x0E, 0x1E, 0x22)));
        g.fill(tela);
        Shape clip = g.getClip();
        g.clip(tela);
        if (desligada) {
            g.setColor(new Color(255, 255, 255, 40));
            for (int i = 0; i < 90; i++) g.fill(new Rectangle2D.Double(-110 + (i * 53) % 220, -72 + (i * 29) % 132, 3, 1.5));
            g.setColor(new Color(0xE0, 0x50, 0x48));
            g.setFont(Tema.rastro(Tema.sans(Font.BOLD, 14f), 0.2f));
            g.drawString("SEM SINAL", -42, 6);
        } else {
            g.setColor(new Color(0x16, 0x2C, 0x30));
            g.fill(new Rectangle2D.Double(-110, 10, 220, 50));
            if (estac) {
                g.setColor(new Color(0x07, 0x0E, 0x12));
                g.fill(new RoundRectangle2D.Double(-70, 8, 70, 26, 8, 8));
                g.fill(new RoundRectangle2D.Double(10, 14, 60, 22, 8, 8));
            } else {
                g.setColor(new Color(0x0B, 0x16, 0x1A));
                g.fill(new Rectangle2D.Double(-30, -60, 8, 70));
                g.fill(new Rectangle2D.Double(26, -60, 8, 70));
                g.setColor(new Color(0xFF, 0xD0, 0x80, 130));
                g.fill(new Ellipse2D.Double(-6, -58, 12, 12));
            }
            g.setColor(new Color(255, 255, 255, 25));
            for (int y = -72; y < 60; y += 3) g.drawLine(-110, y, 110, y);
        }
        g.setClip(clip);
        g.setFont(Tema.mono(Font.BOLD, 10f));
        g.setColor(new Color(0xE8, 0xF0, 0xF5, 220));
        g.drawString(desligada ? "CAM 02  02:14:07" : "CAM 01  23:41:55", -102, -58);
        g.setColor(desligada ? new Color(0x55, 0x55, 0x55) : new Color(0xE0, 0x30, 0x30));
        g.fill(new Ellipse2D.Double(92, -64, 8, 8));
    }

    private static void sacola(Graphics2D g) {
        Path2D b = new Path2D.Double();
        b.moveTo(-60, -30); b.curveTo(-80, 10, -76, 60, -40, 66); b.lineTo(40, 66); b.curveTo(76, 60, 80, 10, 60, -30);
        b.curveTo(30, -40, -30, -40, -60, -30); b.closePath();
        g.setPaint(new GradientPaint(-60, -30, new Color(0x8A, 0x6A, 0x44), 60, 66, new Color(0x4A, 0x34, 0x1E)));
        g.fill(b);
        g.setColor(new Color(0x2E, 0x1F, 0x10));
        g.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(-28, -34, -10, -48));
        g.draw(new Line2D.Double(28, -34, 10, -48));
        g.draw(new Arc2D.Double(-12, -58, 24, 18, 0, 180, Arc2D.OPEN));
        for (int i = 0; i < 7; i++) moeda(g, -90 + i * 34 + (i % 2) * 6, 56 + (i % 3) * 7, 11);
        moeda(g, 62, 40, 11); moeda(g, 84, 52, 11);
    }

    private static void moeda(Graphics2D g, double x, double y, double r) {
        g.setPaint(new RadialGradientPaint((float) (x - r * .3), (float) (y - r * .3), (float) r * 1.4f, new float[]{0f, 1f},
                new Color[]{new Color(0xF8, 0xE0, 0x90), new Color(0xA0, 0x74, 0x20)}));
        g.fill(new Ellipse2D.Double(x - r, y - r * .8, r * 2, r * 1.6));
        g.setColor(new Color(0x6A, 0x4A, 0x10));
        g.setStroke(new BasicStroke(1));
        g.draw(new Ellipse2D.Double(x - r, y - r * .8, r * 2, r * 1.6));
    }

   private static void alicate(Graphics2D g) {
        AffineTransform a = g.getTransform();
        g.rotate(-0.30);

        // cabos (emborrachados) e corpo articulado
        g.setStroke(new BasicStroke(17, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0xB8, 0x2A, 0x24));
        g.draw(new Line2D.Double(-122, -22, -40, -12));
        g.setColor(new Color(0xA0, 0x22, 0x1E));
        g.draw(new Line2D.Double(-122, 24, -40, 14));
        g.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0xE0, 0x60, 0x58, 160));
        g.draw(new Line2D.Double(-116, -27, -46, -18));

        // mandíbula superior
        Path2D sup = new Path2D.Double();
        sup.moveTo(-44, -20); sup.curveTo(-10, -34, 30, -30, 70, -10); sup.lineTo(70, -2); sup.lineTo(8, -3);
        sup.curveTo(-10, -2, -26, 0, -44, 0); sup.closePath();
        g.setPaint(aco(-44, -34, 70, 0));
        g.fill(sup);

        // mandíbula inferior
        Path2D inf = new Path2D.Double();
        inf.moveTo(-44, 20); inf.curveTo(-10, 34, 30, 30, 70, 10); inf.lineTo(70, 2); inf.lineTo(8, 3);
        inf.curveTo(-10, 2, -26, 0, -44, 0); inf.closePath();
        g.setPaint(aco(-44, 34, 70, 0));
        g.fill(inf);

        // ferrugem granulada 
        java.util.Random rng = new java.util.Random(606L);
        Color[] tonsFerrugem = {
            new Color(0x8C, 0x36, 0x12, 185),
            new Color(0xA8, 0x49, 0x1A, 170),
            new Color(0x5E, 0x21, 0x09, 195),
            new Color(0xC2, 0x5B, 0x22, 150)
        };
        for (int i = 0; i < 420; i++) {
            double px = -126 + rng.nextDouble() * 196;
            double py = -28 + rng.nextDouble() * 56;
            boolean noMetal = px > -46 && px < 70 && Math.abs(py) < 28;
            boolean noCaboSup = px >= -126 && px <= -40 && py >= -28 && py <= -4;
            boolean noCaboInf = px >= -126 && px <= -40 && py >= 6 && py <= 30;
            if (noMetal || noCaboSup || noCaboInf) {
                g.setColor(tonsFerrugem[rng.nextInt(tonsFerrugem.length)]);
                double r = 0.9 + rng.nextDouble() * 2.2;
                g.fill(new Ellipse2D.Double(px, py, r, r));
            }
        }
        // concentração mais forte na articulação e bordas das garras
        g.setColor(new Color(0x7A, 0x2E, 0x0E, 140));
        g.fill(new Ellipse2D.Double(-36, -15, 28, 22));
        g.fill(new Ellipse2D.Double(16, -24, 38, 14));
        g.fill(new Ellipse2D.Double(14, 10, 38, 14));

        g.setColor(new Color(0x2E, 0x38, 0x40));
        g.setStroke(new BasicStroke(1.6f));
        g.draw(sup); g.draw(inf);

        // dentes
        for (int k = 0; k < 6; k++) {
            g.draw(new Line2D.Double(22 + k * 8, -3, 25 + k * 8, -9));
            g.draw(new Line2D.Double(22 + k * 8, 3, 25 + k * 8, 9));
        }

        // pino de articulação e parafuso de ajuste
        g.setPaint(aco(-30, -10, -10, 10));
        g.fill(new Ellipse2D.Double(-30, -9, 18, 18));
        g.setColor(new Color(0x2E, 0x38, 0x40));
        g.draw(new Ellipse2D.Double(-30, -9, 18, 18));
        g.fill(new Ellipse2D.Double(-24, -3, 6, 6));
        g.setPaint(aco(-136, -6, -122, 6));
        g.fill(new RoundRectangle2D.Double(-138, -8, 16, 16, 6, 6));

        // teia de aranha fina sobre o alicate
        g.setStroke(new BasicStroke(0.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        double ox = -96, oy = -2;
        double[][] pontas = {
            {-115, -24}, {-75, -26}, {-35, -26}, {10, -24}, {52, -14},
            {52, 14}, {10, 24}, {-35, 26}, {-75, 26}, {-115, 22}
        };
        g.setColor(new Color(235, 242, 248, 115));
        for (double[] p : pontas) {
            g.draw(new Line2D.Double(ox, oy, p[0], p[1]));
        }
        double[] raios = {0.35, 0.58, 0.82};
        for (double r : raios) {
            g.setColor(new Color(235, 242, 248, (int) (130 * (1.15 - r * 0.4))));
            for (int i = 0; i < pontas.length; i++) {
                double[] p1 = pontas[i];
                double[] p2 = pontas[(i + 1) % pontas.length];
                double x1 = ox + (p1[0] - ox) * r;
                double y1 = oy + (p1[1] - oy) * r;
                double x2 = ox + (p2[0] - ox) * r;
                double y2 = oy + (p2[1] - oy) * r;
                double mx = (x1 + x2) / 2.0;
                double my = (y1 + y2) / 2.0 + 3.0;
                g.draw(new QuadCurve2D.Double(x1, y1, mx, my, x2, y2));
            }
        }

        g.setTransform(a);
    }
    
    private static void chaveObj(Graphics2D g) {
        AffineTransform a = g.getTransform();
        g.rotate(-0.2);
        g.setPaint(aco(-100, -20, 100, 20));
        g.fill(new Ellipse2D.Double(-110, -34, 68, 68));
        g.setColor(new Color(0x10, 0x16, 0x1A));
        g.fill(new Ellipse2D.Double(-92, -16, 32, 32));
        g.setPaint(aco(-60, -8, 100, 8));
        g.fill(new RoundRectangle2D.Double(-50, -8, 150, 16, 6, 6));
        for (int i = 0; i < 4; i++) g.fill(new Rectangle2D.Double(58 + i * 12, 6, 7, 14 + (i % 2) * 8));
        g.setTransform(a);
    }

    private static void solvente(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, new Color(0x5A, 0xA8, 0xC8, 160), 0, 60, new Color(0x2A, 0x6A, 0x8A, 120)));
        g.fill(new Ellipse2D.Double(10, 30, 130, 44));
        g.fill(new Ellipse2D.Double(-20, 44, 60, 24));
        AffineTransform a = g.getTransform();
        g.translate(-40, 0); g.rotate(-1.15);
        RoundRectangle2D f = new RoundRectangle2D.Double(-30, -70, 60, 110, 12, 12);
        g.setPaint(new LinearGradientPaint(-30, 0, 30, 0, new float[]{0f, 0.4f, 1f},
                new Color[]{new Color(0x8A, 0xC8, 0xE0, 200), new Color(0xD8, 0xF0, 0xFA, 230), new Color(0x4A, 0x90, 0xB0, 200)}));
        g.fill(f);
        g.setColor(new Color(0xE8, 0xE8, 0xE8));
        g.fill(new RoundRectangle2D.Double(-12, -92, 24, 24, 6, 6));
        g.setColor(new Color(0xE0, 0xB4, 0x30));
        g.fill(new Rectangle2D.Double(-30, -26, 60, 36));
        g.setColor(new Color(0x20, 0x20, 0x20));
        g.setFont(Tema.sans(Font.BOLD, 9f));
        g.drawString("SOLVENTE", -26, -4);
        g.setTransform(a);
    }

    private static void cofre(Graphics2D g) {
        g.setPaint(new GradientPaint(-90, -70, new Color(0x58, 0x62, 0x6C), 90, 70, new Color(0x24, 0x2A, 0x30)));
        g.fill(new RoundRectangle2D.Double(-100, -75, 200, 145, 10, 10));
        g.setColor(new Color(0x05, 0x07, 0x09));
        g.fill(new Rectangle2D.Double(-80, -55, 130, 105));
        g.setColor(new Color(0xD6, 0xC0, 0x80, 90));
        g.fill(new Rectangle2D.Double(-70, -20, 110, 65)); // interior vazio
        AffineTransform a = g.getTransform(); // porta aberta
        g.setPaint(aco(40, -60, 120, 60));
        Path2D p = new Path2D.Double();
        p.moveTo(50, -55); p.lineTo(112, -72); p.lineTo(112, 62); p.lineTo(50, 50); p.closePath();
        g.fill(p);
        g.setColor(new Color(0x30, 0x38, 0x40));
        g.draw(p);
        g.fill(new Ellipse2D.Double(76, -10, 20, 20));
        g.setTransform(a);
        g.setColor(new Color(0xE8, 0x50, 0x48));
        g.setFont(Tema.rastro(Tema.sans(Font.BOLD, 10f), 0.2f));
        g.drawString("VAZIO", -44, 20);
    }

    private static void pendrive(Graphics2D g) {
        AffineTransform a = g.getTransform();
        g.rotate(-0.18);
        g.setPaint(aco(-20, -20, 80, 20));
        g.fill(new Rectangle2D.Double(70, -16, 54, 32));
        g.setColor(new Color(0x20, 0x26, 0x2C));
        g.fill(new Rectangle2D.Double(104, -8, 8, 6));
        g.fill(new Rectangle2D.Double(104, 3, 8, 6));
        g.setPaint(new GradientPaint(0, -26, new Color(0x2A, 0x60, 0xC8), 0, 26, new Color(0x10, 0x2C, 0x6A)));
        g.fill(new RoundRectangle2D.Double(-90, -26, 164, 52, 16, 16));
        g.setColor(new Color(255, 255, 255, 60));
        g.fill(new RoundRectangle2D.Double(-84, -22, 150, 14, 10, 10));
        g.setColor(new Color(0xF2, 0xF6, 0xFA));
        g.setFont(Tema.sans(Font.BOLD, 12f));
        g.drawString("COFRE.KEY", -62, 10);
        g.setTransform(a);
    }

    private static void papel(Graphics2D g, String titulo, String[] linhas, String carimbo, boolean tabela) {
        AffineTransform a = g.getTransform();
        g.rotate(-0.07);
        g.setColor(new Color(0, 0, 0, 90));
        g.fill(new Rectangle2D.Double(-78, -78, 168, 158));
        g.setPaint(new GradientPaint(0, -80, new Color(0xF6, 0xF1, 0xE2), 0, 80, new Color(0xDD, 0xD3, 0xB8)));
        g.fill(new Rectangle2D.Double(-85, -85, 170, 160));
        g.setColor(new Color(0x24, 0x28, 0x34));
        g.setFont(Tema.serif(Font.BOLD, 14f));
        g.drawString(titulo, -70, -62);
        g.setStroke(new BasicStroke(1.5f));
        g.draw(new Line2D.Double(-70, -54, 70, -54));
        g.setFont(Tema.serif(Font.PLAIN, 11f));
        for (int i = 0; i < linhas.length; i++) {
            g.drawString(linhas[i], -70, -34 + i * 20);
            if (tabela) { g.setColor(new Color(0x24, 0x28, 0x34, 120)); g.draw(new Line2D.Double(-70, -30 + i * 20, 70, -30 + i * 20)); g.setColor(new Color(0x24, 0x28, 0x34)); }
        }
        g.setColor(new Color(0x80, 0x80, 0x80, 120));
        for (int i = 0; i < 3; i++) g.draw(new Line2D.Double(-70, 40 + i * 9, 40 - i * 10, 40 + i * 9));
        if (carimbo != null) {
            g.rotate(-0.35);
            g.setColor(new Color(0xC6, 0x28, 0x28, 210));
            g.setStroke(new BasicStroke(3));
            g.draw(new RoundRectangle2D.Double(-50, 10, 110, 30, 6, 6));
            g.setFont(Tema.rastro(Tema.sans(Font.BOLD, 17f), 0.1f));
            g.drawString(carimbo, -42, 33);
        }
        g.setTransform(a);
    }

    private static void bilhete(Graphics2D g, String texto) {
        AffineTransform a = g.getTransform();
        g.rotate(0.08);
        g.setColor(new Color(0, 0, 0, 90));
        g.fill(new Rectangle2D.Double(-96, -50, 200, 120));
        g.setColor(new Color(0xF8, 0xE6, 0x7A));
        g.fill(new Rectangle2D.Double(-100, -56, 200, 120));
        g.setColor(new Color(0xE0, 0xC8, 0x50));
        g.fill(new Rectangle2D.Double(-100, -56, 200, 14));
        g.setColor(new Color(0x2A, 0x2A, 0x6A));
        g.setFont(new Font("Serif", Font.ITALIC, 20));
        String[] l = texto.split("\n");
        for (int i = 0; i < l.length; i++) g.drawString(l[i], -84, -8 + i * 30);
        g.setTransform(a);
    }

    private static void terminal(Graphics2D g, String k) {
        g.setColor(new Color(0x0C, 0x10, 0x14));
        g.fill(new RoundRectangle2D.Double(-126, -80, 252, 150, 12, 12));
        RoundRectangle2D t = new RoundRectangle2D.Double(-118, -72, 236, 134, 6, 6);
        g.setPaint(new GradientPaint(0, -72, new Color(0x0A, 0x24, 0x2A), 0, 62, new Color(0x04, 0x10, 0x14)));
        g.fill(t);
        Shape c = g.getClip();
        g.clip(t);
        g.setFont(Tema.mono(Font.PLAIN, 9.5f));
        String arq = k.contains("escala") ? "escala.xlsx" : k.contains("ponto") ? "ponto.csv" : k.contains("alarme") ? "alarme.log"
                : k.contains("acesso") ? "acessos.log" : k.contains("ronda") ? "ronda.csv" : "registro.log";
        String alertaTxt = k.contains("alarme") ? "ALARME DESATIVADO" : k.contains("acesso") ? "ACESSO SEM CRACHA"
                : k.contains("ronda") ? "RONDA NAO REGISTRADA" : k.contains("escala") ? "TROCA DE TURNO SUSPEITA" : "SAIDA FORA DO HORARIO";
        g.setColor(new Color(0x6A, 0xD8, 0xE8));
        g.drawString("> abrir " + arq, -108, -56);
        for (int i = 0; i < 9; i++) {
            boolean alerta = i == 5;
            g.setColor(alerta ? new Color(0xFF, 0x6A, 0x5A) : new Color(0x40, 0xC0, 0x90, 190));
            int h = 21 + (i * 7) % 20, m = (i * 13) % 60;
            g.drawString(String.format("%02d:%02d:%02d  %s", h % 24, m, (i * 29) % 60, alerta ? alertaTxt : "evento registrado"), -108, -38 + i * 12);
        }
        g.setColor(new Color(255, 255, 255, 14));
        for (int y = -72; y < 62; y += 3) g.drawLine(-118, y, 118, y);
        g.setClip(c);
    }

    private static void depoimento(Graphics2D g) {
        g.setColor(new Color(0xE8, 0xF0, 0xF5, 230));
        g.setFont(Tema.serif(Font.BOLD, 90f));
        g.setColor(Tema.alfa(Tema.OURO, 190));
        g.drawString("\u201C", -112, 10);
        g.setColor(new Color(0x6A, 0xD8, 0xE8));
        g.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = -4; i <= 8; i++) {
            double hgt = 10 + Math.abs(Math.sin(i * 1.3)) * 44;
            g.draw(new Line2D.Double(-20 + i * 11, -hgt / 2 + 6, -20 + i * 11, hgt / 2 + 6));
        }
        g.setColor(Tema.alfa(Tema.TEXTO, 160));
        g.setFont(Tema.rastro(Tema.sans(Font.BOLD, 10f), 0.2f));
        g.drawString("GRAVACAO DE DEPOIMENTO", -66, 62);
    }

    private static void caixaPadrao(Graphics2D g) {
        g.setPaint(new GradientPaint(0, -50, new Color(0xA0, 0x80, 0x50), 0, 50, new Color(0x60, 0x48, 0x28)));
        g.fill(new RoundRectangle2D.Double(-70, -40, 140, 90, 8, 8));
        g.setColor(new Color(0xF0, 0xE0, 0xB0));
        g.fill(new Rectangle2D.Double(-70, -12, 140, 12));
        g.setColor(new Color(0xC0, 0x30, 0x30));
        g.setFont(Tema.rastro(Tema.sans(Font.BOLD, 13f), 0.2f));
        g.drawString("EVIDENCIA", -42, 30);
    }
}
