package investigacao.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

/**
 * Cena noturna desenhada em código (sem imagens externas), no clima de "arquivo criminal":
 * céu, lua, chuva, chão molhado com reflexos e fita de isolamento.
 * tipo 0 = museu, 1 = banco, 2 = parque. Para usar fotos reais, troque por um ImageIcon.
 */
public class Capa extends JComponent {
    private final int tipo;
    private boolean bloqueado;

    public Capa(int tipo) {
        this.tipo = Math.floorMod(tipo, 3);
        setPreferredSize(new Dimension(160, 100));
    }

    public void setBloqueado(boolean b) { this.bloqueado = b; repaint(); }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);
        int w = getWidth(), h = getHeight();
        g.setClip(new RoundRectangle2D.Float(0, 0, w, h, 12, 12));
        pintarCena(g, w, h, tipo, true);
        if (bloqueado) {
            g.setColor(new Color(4, 10, 16, 215));
            g.fillRect(0, 0, w, h);
            int cx = w / 2, cy = h / 2 - 4;
            Color metal = new Color(0xB9, 0xC6, 0xD2);
            g.setColor(metal);
            g.setStroke(new BasicStroke(4f));
            g.drawArc(cx - 9, cy - 22, 18, 24, 0, 180);
            g.fillRoundRect(cx - 14, cy - 6, 28, 22, 6, 6);
            g.setColor(new Color(4, 10, 16));
            g.fillOval(cx - 3, cy + 1, 6, 6);
            g.setColor(metal);
            g.setFont(Tema.rastro(Tema.sans(Font.BOLD, 10f), 0.14f));
            String t = "BLOQUEADO";
            g.drawString(t, cx - g.getFontMetrics().stringWidth(t) / 2, cy + 34);
        }
        g.setClip(null);
        g.setColor(Tema.alfa(Tema.OURO, 90));
        g.setStroke(new BasicStroke(1f));
        g.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1.5f, h - 1.5f, 12, 12));
        g.dispose();
    }

    /** Desenha a cena inteira em (0,0)-(w,h). Reutilizada no banner da tela inicial. */
    public static void pintarCena(Graphics2D g, int w, int h, int tipo, boolean fita) {
        tipo = Math.floorMod(tipo, 3);
        Random r = new Random(7L + tipo * 131L);
        double chao = h * 0.80;

        // céu
        Color[][] ceus = {
                {new Color(0x1A, 0x2A, 0x58), new Color(0x2B, 0x3E, 0x6E), new Color(0x0A, 0x14, 0x2B)},
                {new Color(0x0D, 0x3A, 0x52), new Color(0x1B, 0x5A, 0x70), new Color(0x06, 0x16, 0x24)},
                {new Color(0x0F, 0x3B, 0x4F), new Color(0x25, 0x63, 0x6E), new Color(0x07, 0x18, 0x22)}};
        g.setPaint(new LinearGradientPaint(0, 0, 0, (float) chao, new float[]{0f, 0.65f, 1f}, ceus[tipo]));
        g.fillRect(0, 0, w, h);

        // estrelas
        for (int i = 0; i < Math.max(12, w / 8); i++) {
            double x = r.nextDouble() * w, y = r.nextDouble() * chao * 0.5;
            g.setColor(new Color(255, 255, 255, 40 + r.nextInt(110)));
            double s = 0.7 + r.nextDouble() * 1.1;
            g.fill(new Ellipse2D.Double(x, y, s, s));
        }
        // lua com halo
        double mx = w * (tipo == 1 ? 0.18 : 0.80), my = h * 0.17, mr = Math.max(6, h * 0.075);
        g.setPaint(new RadialGradientPaint((float) mx, (float) my, (float) (mr * 5), new float[]{0f, 1f},
                new Color[]{new Color(190, 225, 255, 120), new Color(190, 225, 255, 0)}));
        g.fill(new Ellipse2D.Double(mx - mr * 5, my - mr * 5, mr * 10, mr * 10));
        g.setColor(new Color(0xE8, 0xF3, 0xFF));
        g.fill(new Ellipse2D.Double(mx - mr, my - mr, mr * 2, mr * 2));

        // nuvens finas
        for (int i = 0; i < 3; i++) {
            double cx = w * (0.2 + 0.3 * i) + r.nextInt(20), cy = h * (0.12 + 0.1 * i);
            g.setPaint(new GradientPaint((float) (cx - w * 0.2), 0, new Color(255, 255, 255, 0),
                    (float) cx, 0, new Color(150, 190, 220, 28)));
            g.fill(new Ellipse2D.Double(cx - w * 0.2, cy, w * 0.4, h * 0.05));
        }

        switch (tipo) {
            case 0 -> museu(g, w, h, chao);
            case 1 -> banco(g, w, h, chao);
            default -> parque(g, w, h, chao, r);
        }

        // chão molhado
        g.setPaint(new GradientPaint(0, (float) chao, new Color(0x0B, 0x1B, 0x28), 0, h, new Color(0x03, 0x08, 0x0E)));
        g.fill(new Rectangle2D.Double(0, chao, w, h - chao));
        g.setPaint(new GradientPaint(0, (float) chao, new Color(255, 255, 255, 26), 0, (float) (chao + h * 0.06), new Color(255, 255, 255, 0)));
        g.fill(new Rectangle2D.Double(0, chao, w, h * 0.06));

        // chuva
        g.setStroke(new BasicStroke(Math.max(0.7f, w / 420f)));
        int gotas = Math.max(30, w / 4);
        for (int i = 0; i < gotas; i++) {
            double x = r.nextDouble() * (w + 40), y = r.nextDouble() * h, c = h * (0.05 + r.nextDouble() * 0.06);
            g.setColor(new Color(200, 225, 255, 22 + r.nextInt(40)));
            g.draw(new Line2D.Double(x, y, x - c * 0.28, y + c));
        }
        // respingos no chão
        for (int i = 0; i < Math.max(8, w / 14); i++) {
            double x = r.nextDouble() * w, y = chao + r.nextDouble() * (h - chao);
            g.setColor(new Color(200, 225, 255, 38));
            double rw = 3 + r.nextDouble() * 6;
            g.draw(new Ellipse2D.Double(x, y, rw, rw * 0.3));
        }

        if (fita && h >= 70) fitaIsolamento(g, w, h);

        // vinheta
        g.setPaint(new RadialGradientPaint(w / 2f, h / 2f, Math.max(w, h) * 0.75f, new float[]{0.5f, 1f},
                new Color[]{new Color(0, 0, 0, 0), new Color(0, 0, 0, 150)}));
        g.fillRect(0, 0, w, h);
    }

    // ---------- cenários ----------
    private static void parque(Graphics2D g, int w, int h, double chao, Random r) {
        // colinas distantes e duas fileiras de árvores
        silhuetaArvores(g, w, chao, h * 0.32, new Color(0x0A, 0x24, 0x2C), 11, r, 0.9);
        silhuetaArvores(g, w, chao, h * 0.24, new Color(0x07, 0x1A, 0x20), 9, r, 1.2);

        // gazebo central
        double cx = w * 0.46, base = chao - h * 0.02, gw = Math.min(w * 0.36, h * 0.9), gh = gw * 0.62;
        double teto = base - gh;
        glow(g, cx, base - gh * 0.45, gw * 0.85, new Color(255, 200, 110, 120));
        // piso/degraus
        g.setColor(new Color(0x1B, 0x2C, 0x36));
        g.fill(new Rectangle2D.Double(cx - gw * 0.58, base - gh * 0.07, gw * 1.16, gh * 0.07));
        g.setColor(new Color(0x25, 0x3A, 0x46));
        g.fill(new Rectangle2D.Double(cx - gw * 0.52, base - gh * 0.14, gw * 1.04, gh * 0.07));
        // interior iluminado
        g.setPaint(new GradientPaint(0, (float) (teto + gh * 0.25), new Color(0xFF, 0xD9, 0x8A, 210),
                0, (float) (base - gh * 0.14), new Color(0xB8, 0x7A, 0x32, 200)));
        g.fill(new Rectangle2D.Double(cx - gw * 0.44, teto + gh * 0.25, gw * 0.88, gh * 0.61));
        // colunas
        g.setColor(new Color(0x0C, 0x16, 0x1E));
        for (int i = 0; i < 5; i++) {
            double x = cx - gw * 0.46 + i * gw * 0.23;
            g.fill(new Rectangle2D.Double(x - gw * 0.018, teto + gh * 0.22, gw * 0.036, gh * 0.64));
        }
        // telhado octogonal
        Path2D t = new Path2D.Double();
        t.moveTo(cx - gw * 0.58, teto + gh * 0.27);
        t.lineTo(cx - gw * 0.30, teto + gh * 0.04);
        t.lineTo(cx, teto - gh * 0.10);
        t.lineTo(cx + gw * 0.30, teto + gh * 0.04);
        t.lineTo(cx + gw * 0.58, teto + gh * 0.27);
        t.closePath();
        g.setPaint(new GradientPaint(0, (float) teto, new Color(0x2C, 0x4A, 0x58), 0, (float) (teto + gh * 0.27), new Color(0x13, 0x26, 0x30)));
        g.fill(t);
        g.setColor(new Color(0xE6, 0xB9, 0x66, 150));
        g.setStroke(new BasicStroke(1f));
        g.draw(t);
        g.setColor(new Color(0xE6, 0xB9, 0x66));
        g.fill(new Ellipse2D.Double(cx - 2, teto - gh * 0.16, 4, 4));

        // postes de luz
        poste(g, w * 0.14, chao, h * 0.50);
        poste(g, w * 0.86, chao, h * 0.46);

        // cerca baixa
        g.setColor(new Color(0x05, 0x10, 0x16));
        g.setStroke(new BasicStroke(Math.max(1f, w / 300f)));
        double cy = chao - h * 0.05;
        g.draw(new Line2D.Double(0, cy, w, cy));
        for (double x = 0; x < w; x += Math.max(6, w / 36.0)) g.draw(new Line2D.Double(x, cy, x, chao));

        // reflexo do gazebo no chão molhado
        g.setPaint(new GradientPaint(0, (float) chao, new Color(0xFF, 0xC8, 0x70, 80), 0, h, new Color(0xFF, 0xC8, 0x70, 0)));
        g.fill(new Rectangle2D.Double(cx - gw * 0.42, chao, gw * 0.84, h - chao));
    }

    private static void museu(Graphics2D g, int w, int h, double chao) {
        double bw = w * 0.74, bx = (w - bw) / 2, topo = chao - h * 0.44;
        glow(g, w / 2.0, chao - h * 0.2, bw * 0.7, new Color(255, 214, 140, 70));
        // frontão
        Path2D fr = new Path2D.Double();
        fr.moveTo(bx - 4, topo + h * 0.10);
        fr.lineTo(w / 2.0, topo - h * 0.07);
        fr.lineTo(bx + bw + 4, topo + h * 0.10);
        fr.closePath();
        g.setPaint(new GradientPaint(0, (float) (topo - h * 0.07), new Color(0x6A, 0x72, 0x82), 0, (float) (topo + h * 0.10), new Color(0x3A, 0x42, 0x54)));
        g.fill(fr);
        // corpo
        g.setPaint(new GradientPaint(0, (float) (topo + h * 0.10), new Color(0x58, 0x60, 0x72), 0, (float) chao, new Color(0x2A, 0x32, 0x44)));
        g.fill(new Rectangle2D.Double(bx, topo + h * 0.10, bw, chao - topo - h * 0.10));
        // colunas e janelas acesas
        int n = 7;
        for (int i = 0; i < n; i++) {
            double x = bx + bw * (i + 0.5) / n;
            double cw = bw / n * 0.34;
            g.setPaint(new GradientPaint(0, (float) topo, new Color(255, 214, 120, 170), 0, (float) chao, new Color(255, 170, 70, 60)));
            g.fill(new Rectangle2D.Double(x - bw / n * 0.40, topo + h * 0.16, bw / n * 0.8, chao - topo - h * 0.24));
            g.setColor(new Color(0x80, 0x8A, 0x9C));
            g.fill(new Rectangle2D.Double(x - cw / 2, topo + h * 0.12, cw, chao - topo - h * 0.14));
            g.setColor(new Color(0xA2, 0xAC, 0xBC, 120));
            g.fill(new Rectangle2D.Double(x - cw / 2, topo + h * 0.12, cw * 0.25, chao - topo - h * 0.14));
        }
        // degraus
        for (int i = 0; i < 3; i++) {
            g.setColor(new Color(0x38 + i * 10, 0x42 + i * 10, 0x54 + i * 10));
            g.fill(new Rectangle2D.Double(bx - 8 - i * 8, chao - h * 0.025 * (i + 1) + 1, bw + 16 + i * 16, h * 0.025));
        }
        // holofotes
        g.setPaint(new GradientPaint(0, (float) chao, new Color(255, 255, 255, 40), 0, 0, new Color(255, 255, 255, 0)));
        Path2D feixe = new Path2D.Double();
        feixe.moveTo(w * 0.08, chao);
        feixe.lineTo(w * 0.02, 0);
        feixe.lineTo(w * 0.20, 0);
        feixe.closePath();
        g.fill(feixe);
        poste(g, w * 0.90, chao, h * 0.44);
    }

    private static void banco(Graphics2D g, int w, int h, double chao) {
        silhuetaPredios(g, w, chao, h);
        double bw = w * 0.62, bx = w * 0.30, topo = chao - h * 0.40;
        glow(g, bx + bw / 2, chao - h * 0.2, bw * 0.7, new Color(120, 220, 230, 70));
        g.setPaint(new GradientPaint(0, (float) topo, new Color(0x3A, 0x4E, 0x62), 0, (float) chao, new Color(0x16, 0x24, 0x34)));
        g.fill(new Rectangle2D.Double(bx, topo, bw, chao - topo));
        g.setColor(new Color(0x56, 0x6E, 0x84));
        g.fill(new Rectangle2D.Double(bx - 4, topo - 5, bw + 8, 7));
        // fachada de vidro
        int cols = 6;
        for (int i = 0; i < cols; i++) {
            double x = bx + bw * (i + 0.5) / cols, jw = bw / cols * 0.64;
            g.setPaint(new GradientPaint(0, (float) topo, new Color(120, 230, 240, 190), 0, (float) chao, new Color(40, 120, 150, 90)));
            g.fill(new Rectangle2D.Double(x - jw / 2, topo + h * 0.12, jw, chao - topo - h * 0.14));
        }
        // letreiro neon
        double sw = bw * 0.52, sh = h * 0.07, sx = bx + (bw - sw) / 2, sy = topo + h * 0.03;
        g.setColor(new Color(0x07, 0x14, 0x1E));
        g.fill(new RoundRectangle2D.Double(sx, sy, sw, sh, 4, 4));
        g.setColor(Tema.OURO);
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new RoundRectangle2D.Double(sx, sy, sw, sh, 4, 4));
        g.setFont(Tema.rastro(Tema.sans(Font.BOLD, Math.max(7f, (float) (sh * 0.7))), 0.2f));
        FontMetrics fm = g.getFontMetrics();
        g.drawString("BANCO", (float) (sx + (sw - fm.stringWidth("BANCO")) / 2), (float) (sy + (sh + fm.getAscent() - fm.getDescent()) / 2));
        // furgão
        double vx = w * 0.06, vy = chao - h * 0.10, vw = w * 0.2, vh = h * 0.10;
        g.setColor(new Color(0x06, 0x0D, 0x14));
        g.fill(new RoundRectangle2D.Double(vx, vy, vw, vh, 6, 6));
        g.setColor(new Color(255, 80, 70, 200));
        g.fill(new Ellipse2D.Double(vx + vw - 3, vy + vh * 0.35, 4, 4));
        poste(g, w * 0.22, chao, h * 0.50);
    }

    // ---------- elementos ----------
    private static void glow(Graphics2D g, double cx, double cy, double raio, Color cor) {
        g.setPaint(new RadialGradientPaint((float) cx, (float) cy, (float) raio, new float[]{0f, 1f},
                new Color[]{cor, new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 0)}));
        g.fill(new Ellipse2D.Double(cx - raio, cy - raio, raio * 2, raio * 2));
    }

    private static void poste(Graphics2D g, double x, double chao, double altura) {
        double topo = chao - altura;
        glow(g, x, topo, altura * 0.55, new Color(255, 214, 140, 120));
        g.setColor(new Color(0x05, 0x0D, 0x14));
        g.setStroke(new BasicStroke(Math.max(1.5f, (float) (altura * 0.03))));
        g.draw(new Line2D.Double(x, chao, x, topo));
        g.setColor(new Color(0xFF, 0xE9, 0xB0));
        double r = Math.max(2.2, altura * 0.035);
        g.fill(new Ellipse2D.Double(x - r, topo - r, r * 2, r * 2));
        // reflexo no chão
        g.setPaint(new GradientPaint(0, (float) chao, new Color(255, 214, 140, 70), 0, (float) (chao + altura * 0.5), new Color(255, 214, 140, 0)));
        g.fill(new Rectangle2D.Double(x - r, chao, r * 2, altura * 0.5));
    }

    private static void silhuetaArvores(Graphics2D g, int w, double chao, double altura, Color cor, int n, Random r, double escala) {
        g.setColor(cor);
        for (int i = 0; i < n; i++) {
            double x = w * (i + 0.5) / n + r.nextInt(14) - 7;
            double th = altura * (0.7 + 0.5 * r.nextDouble()) * escala;
            double tw = th * (0.55 + r.nextDouble() * 0.3);
            g.fill(new Rectangle2D.Double(x - 1.5, chao - th * 0.35, 3, th * 0.35));
            for (int k = 0; k < 3; k++) {
                double cy = chao - th * (0.32 + 0.22 * k);
                double rw = tw * (0.62 - 0.14 * k);
                g.fill(new Ellipse2D.Double(x - rw, cy - rw * 0.9, rw * 2, rw * 1.8));
            }
        }
    }

    private static void silhuetaPredios(Graphics2D g, int w, double chao, int h) {
        Random r = new Random(99);
        for (int i = 0; i < 9; i++) {
            double bw = w * (0.07 + r.nextDouble() * 0.06), x = w * i / 8.5 - bw / 3;
            double bh = h * (0.25 + r.nextDouble() * 0.30);
            g.setColor(new Color(0x07, 0x17, 0x22));
            g.fill(new Rectangle2D.Double(x, chao - bh, bw, bh));
            for (int j = 0; j < 6; j++) {
                if (r.nextDouble() > 0.45) continue;
                g.setColor(new Color(255, 214, 130, 90));
                g.fill(new Rectangle2D.Double(x + bw * (0.15 + 0.3 * (j % 2)), chao - bh + bh * (0.12 + 0.14 * (j / 2)), bw * 0.18, bh * 0.07));
            }
        }
    }

    private static void fitaIsolamento(Graphics2D g, int w, int h) {
        AffineTransform velho = g.getTransform();
        double fh = Math.max(8, h * 0.085);
        g.rotate(-0.16, w * 0.5, h * 0.9);
        double fy = h * 0.88;
        g.setColor(new Color(0xF2, 0xC2, 0x1B));
        g.fill(new Rectangle2D.Double(-w * 0.1, fy, w * 1.3, fh));
        g.setColor(new Color(0x14, 0x14, 0x14));
        for (double x = -w * 0.1 - fh; x < w * 1.2; x += fh * 1.9) {
            Path2D p = new Path2D.Double();
            p.moveTo(x, fy + fh);
            p.lineTo(x + fh * 0.8, fy + fh);
            p.lineTo(x + fh * 0.8 + fh, fy);
            p.lineTo(x + fh, fy);
            p.closePath();
            g.fill(p);
        }
        g.setTransform(velho);
    }
}
