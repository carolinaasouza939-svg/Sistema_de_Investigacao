package investigacao.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.awt.geom.*;

/**
 * Brasão da Polícia Investigativa, desenhado 100% em Java2D.
 * Escudo dourado com bisel metálico, louros, selo com lupa e estrela de oito pontas,
 * plaquetas de texto (nos tamanhos maiores) e um brilho que percorre o metal de tempos em tempos.
 */
public class Distintivo extends JComponent {
    private static final Color AZUL_TOPO = new Color(0x12, 0x35, 0x4F);
    private static final Color AZUL_BASE = new Color(0x05, 0x12, 0x1F);

    private float brilho = -1f;       // -1 = parado; 0..1 = varrendo
    private int espera = 60;          // quadros até o próximo brilho
    private final Timer relogio;

    public Distintivo(int largura, int altura) {
        Dimension d = new Dimension(largura, altura);
        setPreferredSize(d);
        setMaximumSize(d);
        setMinimumSize(d);
        setOpaque(false);

        relogio = new Timer(40, e -> {
            if (brilho >= 0) {
                brilho += 0.045f;
                if (brilho > 1.2f) { brilho = -1f; espera = 110 + (int) (Math.random() * 90); }
                repaint();
            } else if (--espera <= 0) {
                brilho = 0f;
            }
        });
        addHierarchyListener(ev -> {
            if ((ev.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                if (isShowing()) relogio.start(); else relogio.stop();
            }
        });
    }

    // ---------- geometria ----------
    private static Path2D escudo(double w, double h) {
        Path2D p = new Path2D.Double();
        p.moveTo(w * 0.50, h * 0.00);
        p.curveTo(w * 0.64, h * 0.085, w * 0.80, h * 0.115, w * 0.95, h * 0.115);
        p.lineTo(w * 0.95, h * 0.55);
        p.curveTo(w * 0.95, h * 0.80, w * 0.72, h * 0.93, w * 0.50, h * 1.00);
        p.curveTo(w * 0.28, h * 0.93, w * 0.05, h * 0.80, w * 0.05, h * 0.55);
        p.lineTo(w * 0.05, h * 0.115);
        p.curveTo(w * 0.20, h * 0.115, w * 0.36, h * 0.085, w * 0.50, h * 0.00);
        p.closePath();
        return p;
    }

    private static Shape escalar(Shape s, double fator, double cx, double cy) {
        AffineTransform at = AffineTransform.getTranslateInstance(cx, cy);
        at.scale(fator, fator);
        at.translate(-cx, -cy);
        return at.createTransformedShape(s);
    }

    private static Path2D estrela(double cx, double cy, double re, double ri, int pontas, double rotacao) {
        Path2D p = new Path2D.Double();
        for (int i = 0; i < pontas * 2; i++) {
            double ang = rotacao + i * Math.PI / pontas;
            double r = i % 2 == 0 ? re : ri;
            double x = cx + Math.cos(ang) * r, y = cy + Math.sin(ang) * r;
            if (i == 0) p.moveTo(x, y); else p.lineTo(x, y);
        }
        p.closePath();
        return p;
    }

    private static Paint metal(double x1, double y1, double x2, double y2) {
        return new LinearGradientPaint((float) x1, (float) y1, (float) x2, (float) y2,
                new float[]{0f, 0.30f, 0.55f, 0.80f, 1f},
                new Color[]{Tema.OURO_CLARO, Tema.OURO, new Color(0xC2, 0x93, 0x3C), Tema.OURO, Tema.OURO_ESCURO});
    }

    // ---------- desenho ----------
    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        double w = getWidth(), h = getHeight();
        boolean medio = w >= 56, grande = w >= 110;

        if (medio) { // aura dourada suave atrás do escudo
            g.setPaint(new RadialGradientPaint((float) (w / 2), (float) (h / 2), (float) (Math.min(w, h) * 0.5),
                    new float[]{0.62f, 1f}, new Color[]{Tema.alfa(Tema.OURO, 40), Tema.alfa(Tema.OURO, 0)}));
            g.fill(new Rectangle2D.Double(0, 0, w, h));
        }

        double mx = Math.max(1, w * 0.02);
        Shape externo = escalar(escudo(w, h), 0.96, w / 2, h / 2);

        // sombra
        if (medio) {
            g.setColor(new Color(0, 0, 0, 90));
            g.fill(AffineTransform.getTranslateInstance(0, h * 0.025).createTransformedShape(externo));
        }
        // metal + bisel
        g.setPaint(metal(0, 0, w, h));
        g.fill(externo);
        g.setStroke(new BasicStroke((float) Math.max(1, w * 0.018)));
        g.setColor(Tema.OURO_ESCURO.darker());
        g.draw(externo);
        g.setColor(Tema.alfa(Color.WHITE, 120));
        g.setStroke(new BasicStroke((float) Math.max(0.8, w * 0.010)));
        g.draw(escalar(externo, 0.975, w / 2, h / 2));

        // campo azul
        Shape interno = escalar(externo, 0.82, w / 2, h * 0.5);
        g.setPaint(new GradientPaint(0, (float) (h * 0.08), AZUL_TOPO, 0, (float) h, AZUL_BASE));
        g.fill(interno);
        g.setPaint(new RadialGradientPaint((float) (w / 2), (float) (h * 0.46), (float) (w * 0.42),
                new float[]{0f, 1f}, new Color[]{Tema.alfa(Tema.DESTAQUE, 80), Tema.alfa(Tema.DESTAQUE, 0)}));
        g.fill(interno);
        g.setStroke(new BasicStroke((float) Math.max(0.8, w * 0.012)));
        g.setColor(Tema.OURO);
        g.draw(interno);
        if (medio) {
            g.setColor(Tema.alfa(Tema.OURO, 90));
            g.draw(escalar(interno, 0.94, w / 2, h * 0.5));
        }

        double cx = w / 2, cy = h * 0.475, r = w * 0.225;

        if (medio) louros(g, w, h, cx, cy);
        if (medio) plaqueta(g, w, h, "POLÍCIA", h * 0.150, w * 0.56, h * 0.085, w >= 70);

        // selo (lente da lupa)
        Ellipse2D lente = new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2);
        g.setPaint(metal(cx - r, cy - r, cx + r, cy + r));
        g.fill(lente);
        g.setStroke(new BasicStroke((float) Math.max(0.8, w * 0.012)));
        g.setColor(Tema.OURO_ESCURO.darker());
        g.draw(lente);
        double rin = r * 0.80;
        Ellipse2D vidro = new Ellipse2D.Double(cx - rin, cy - rin, rin * 2, rin * 2);
        g.setPaint(new RadialGradientPaint((float) (cx - rin * 0.3), (float) (cy - rin * 0.4), (float) (rin * 1.5),
                new float[]{0f, 1f}, new Color[]{new Color(0x1C, 0x4A, 0x6B), new Color(0x07, 0x18, 0x28)}));
        g.fill(vidro);
        g.setColor(Tema.alfa(Tema.OURO_CLARO, 150));
        g.draw(vidro);

        // cabo da lupa
        if (w >= 70) {
            double a = Math.PI / 4, c0 = r * 0.96, comp = w * 0.135;
            Line2D cabo = new Line2D.Double(cx + Math.cos(a) * c0, cy + Math.sin(a) * c0,
                    cx + Math.cos(a) * (c0 + comp), cy + Math.sin(a) * (c0 + comp));
            g.setStroke(new BasicStroke((float) (w * 0.062), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(Tema.OURO_ESCURO.darker());
            g.draw(cabo);
            g.setStroke(new BasicStroke((float) (w * 0.040), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setPaint(metal(cx, cy, cx + w * 0.2, cy + w * 0.2));
            g.draw(cabo);
        }

        // estrela de 8 pontas com esferas nas pontas
        double re = rin * 0.86, ri = re * 0.46;
        Path2D est = estrela(cx, cy, re, ri, 8, -Math.PI / 2);
        g.setPaint(new GradientPaint((float) cx, (float) (cy - re), Tema.OURO_CLARO, (float) cx, (float) (cy + re), Tema.OURO_ESCURO));
        g.fill(est);
        g.setStroke(new BasicStroke((float) Math.max(0.6, w * 0.006)));
        g.setColor(Tema.OURO_ESCURO.darker());
        g.draw(est);
        if (medio) {
            double bola = w * 0.016;
            g.setColor(Tema.OURO_CLARO);
            for (int i = 0; i < 8; i++) {
                double ang = -Math.PI / 2 + i * Math.PI / 4;
                g.fill(new Ellipse2D.Double(cx + Math.cos(ang) * re - bola, cy + Math.sin(ang) * re - bola, bola * 2, bola * 2));
            }
        }
        double rc = ri * 0.62;
        g.setPaint(new GradientPaint((float) cx, (float) (cy - rc), AZUL_TOPO, (float) cx, (float) (cy + rc), AZUL_BASE));
        g.fill(new Ellipse2D.Double(cx - rc, cy - rc, rc * 2, rc * 2));
        g.setColor(Tema.OURO);
        g.draw(new Ellipse2D.Double(cx - rc, cy - rc, rc * 2, rc * 2));

        if (w >= 70) fita(g, w, h, "INVESTIGATIVA", grande);

        // brilho que percorre o metal
        if (brilho >= 0 && medio) {
            Graphics2D s = (Graphics2D) g.create();
            s.setClip(externo);
            double x = -w * 0.4 + brilho * w * 1.8;
            s.setPaint(new LinearGradientPaint((float) x, (float) (h * 0.2), (float) (x + w * 0.30), (float) 0,
                    new float[]{0f, 0.5f, 1f},
                    new Color[]{new Color(255, 255, 255, 0), new Color(255, 255, 255, 120), new Color(255, 255, 255, 0)}));
            s.fill(new Rectangle2D.Double(0, 0, w, h));
            s.dispose();
        } else if (medio) { // reflexo fixo no canto superior
            Graphics2D s = (Graphics2D) g.create();
            s.setClip(externo);
            s.setPaint(new GradientPaint(0, 0, new Color(255, 255, 255, 60), (float) (w * 0.6), (float) (h * 0.5), new Color(255, 255, 255, 0)));
            s.fill(new Rectangle2D.Double(0, 0, w, h));
            s.dispose();
        }
        g.dispose();
    }

    /** Dois ramos de louro acompanhando o contorno inferior do campo azul. */
    private void louros(Graphics2D g, double w, double h, double cx, double cy) {
        double rx = w * 0.335, ry = h * 0.335;
        for (int lado = -1; lado <= 1; lado += 2) {
            Path2D ramo = new Path2D.Double();
            int passos = 7;
            double ini = Math.toRadians(lado < 0 ? 172 : 8), fim = Math.toRadians(lado < 0 ? 118 : 62);
            for (int i = 0; i <= passos; i++) {
                double t = ini + (fim - ini) * i / passos;
                double x = cx + rx * Math.cos(t), y = cy + ry * Math.sin(t);
                if (i == 0) ramo.moveTo(x, y); else ramo.lineTo(x, y);
            }
            g.setStroke(new BasicStroke((float) Math.max(0.8, w * 0.011), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(Tema.OURO_ESCURO);
            g.draw(ramo);
            for (int i = 1; i <= passos; i++) {
                double t = ini + (fim - ini) * i / passos;
                double x = cx + rx * Math.cos(t), y = cy + ry * Math.sin(t);
                double tang = Math.atan2(ry * Math.cos(t) * (fim - ini), -rx * Math.sin(t) * (fim - ini));
                for (int face = -1; face <= 1; face += 2) {
                    double ang = tang + face * Math.toRadians(52);
                    AffineTransform at = AffineTransform.getTranslateInstance(x, y);
                    at.rotate(ang);
                    Shape folha = at.createTransformedShape(new Ellipse2D.Double(0, -w * 0.011, w * 0.075, w * 0.022));
                    g.setPaint(metal(x, y - w * 0.05, x, y + w * 0.05));
                    g.fill(folha);
                }
            }
        }
    }

    /** Plaqueta horizontal com chanfro nas pontas. */
    private void plaqueta(Graphics2D g, double w, double h, String texto, double y, double largura, double altura, boolean comTexto) {
        double x = (w - largura) / 2, ch = altura * 0.45;
        Path2D p = new Path2D.Double();
        p.moveTo(x + ch, y);
        p.lineTo(x + largura - ch, y);
        p.lineTo(x + largura, y + altura / 2);
        p.lineTo(x + largura - ch, y + altura);
        p.lineTo(x + ch, y + altura);
        p.lineTo(x, y + altura / 2);
        p.closePath();
        g.setPaint(new GradientPaint(0, (float) y, new Color(0x0B, 0x25, 0x3A), 0, (float) (y + altura), AZUL_BASE));
        g.fill(p);
        g.setStroke(new BasicStroke((float) Math.max(0.8, w * 0.010)));
        g.setPaint(metal(x, y, x + largura, y + altura));
        g.draw(p);
        if (comTexto) texto(g, texto, w / 2, y, altura, largura * 0.82, Font.BOLD);
    }

    /** Fita com pontas em "V" para a legenda inferior. */
    private void fita(Graphics2D g, double w, double h, String texto, boolean comTexto) {
        double largura = w * 0.66, altura = h * 0.082, x = (w - largura) / 2, y = h * 0.748, v = altura * 0.55;
        Path2D p = new Path2D.Double();
        p.moveTo(x, y);
        p.lineTo(x + largura, y);
        p.lineTo(x + largura - v, y + altura / 2);
        p.lineTo(x + largura, y + altura);
        p.lineTo(x, y + altura);
        p.lineTo(x + v, y + altura / 2);
        p.closePath();
        g.setPaint(new GradientPaint(0, (float) y, new Color(0x0B, 0x25, 0x3A), 0, (float) (y + altura), AZUL_BASE));
        g.fill(p);
        g.setStroke(new BasicStroke((float) Math.max(0.8, w * 0.010)));
        g.setPaint(metal(x, y, x + largura, y + altura));
        g.draw(p);
        if (comTexto) texto(g, texto, w / 2, y, altura, largura * 0.66, Font.BOLD);
    }

    /** Escreve o texto centrado na faixa, reduzindo a fonte até caber. */
    private void texto(Graphics2D g, String t, double cx, double y, double altura, double larguraMax, int estilo) {
        float tam = (float) (altura * 0.62);
        Font f;
        FontMetrics fm;
        do {
            f = Tema.rastro(Tema.serif(estilo, tam), 0.08f);
            fm = g.getFontMetrics(f);
            tam -= 0.5f;
        } while (fm.stringWidth(t) > larguraMax && tam > 5);
        g.setFont(f);
        g.setPaint(new GradientPaint(0, (float) y, Tema.OURO_CLARO, 0, (float) (y + altura), Tema.OURO));
        float tx = (float) (cx - fm.stringWidth(t) / 2.0);
        float ty = (float) (y + (altura + fm.getAscent() - fm.getDescent()) / 2.0);
        g.drawString(t, tx, ty);
    }
}
