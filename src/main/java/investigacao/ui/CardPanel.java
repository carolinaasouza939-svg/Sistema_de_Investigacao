package investigacao.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;

/**
 * Painel de "ficha" do arquivo criminal: degradê azul-petróleo, borda de aço e cantoneiras douradas.
 * Pode ser clicável (brilho dourado ao passar o mouse) e ter um acento colorido opcional.
 */
public class CardPanel extends JPanel {
    private boolean hover;
    private boolean selecionado;
    private Runnable aoClicar;
    private Color acento;

    public CardPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    public void setInterativo(Runnable acao) {
        this.aoClicar = acao;
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            @Override public void mouseClicked(MouseEvent e) { clicar(); }
        });
    }

    public void clicar() { if (aoClicar != null) aoClicar.run(); }

    public void setSelecionado(boolean s) { this.selecionado = s; repaint(); }

    /** Faixa de cor no lado esquerdo (ex.: nível de dificuldade ou status). */
    public void setAcento(Color c) { this.acento = c; repaint(); }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);
        int w = getWidth(), h = getHeight(), arco = 16;
        boolean vivo = hover && aoClicar != null;

        Color topo = selecionado ? new Color(0x1B, 0x43, 0x58) : (vivo ? Tema.FUNDO_CARD_ALTO : Tema.FUNDO_CARD);
        Color base = selecionado ? new Color(0x0F, 0x2D, 0x40) : new Color(0x0B, 0x1E, 0x2E);
        g.setPaint(new GradientPaint(0, 0, topo, 0, h, base));
        g.fillRoundRect(0, 0, w - 1, h - 1, arco, arco);

        // brilho superior discreto
        g.setClip(new java.awt.geom.RoundRectangle2D.Float(0, 0, w - 1, h - 1, arco, arco));
        g.setPaint(new GradientPaint(0, 0, new Color(255, 255, 255, selecionado ? 22 : 12), 0, Math.min(h, 46), new Color(255, 255, 255, 0)));
        g.fillRect(0, 0, w, Math.min(h, 46));
        if (acento != null) {
            g.setColor(acento);
            g.fillRect(0, 0, 4, h);
        }
        g.setClip(null);

        Color borda;
        float espessura = 1f;
        if (selecionado) { borda = Tema.OURO; espessura = 1.6f; }
        else if (vivo) { borda = Tema.alfa(Tema.OURO, 210); espessura = 1.4f; }
        else borda = Tema.BORDA;
        if (selecionado || vivo) { // halo
            g.setColor(Tema.alfa(Tema.OURO, selecionado ? 38 : 26));
            g.setStroke(new BasicStroke(5f));
            g.drawRoundRect(1, 1, w - 3, h - 3, arco, arco);
        }
        g.setColor(borda);
        g.setStroke(new BasicStroke(espessura));
        g.drawRoundRect(1, 1, w - 3, h - 3, arco, arco);

        // cantoneiras douradas (marca de arquivo)
        if (w > 90 && h > 60) {
            g.setColor(Tema.alfa(Tema.OURO, selecionado || vivo ? 255 : 120));
            g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int c = 9, m = 6;
            cantoneira(g, m, m, c, 1, 1);
            cantoneira(g, w - 1 - m, m, c, -1, 1);
            cantoneira(g, m, h - 1 - m, c, 1, -1);
            cantoneira(g, w - 1 - m, h - 1 - m, c, -1, -1);
        }
        g.dispose();
        super.paintComponent(g0);
    }

    private static void cantoneira(Graphics2D g, int x, int y, int c, int dx, int dy) {
        Path2D p = new Path2D.Double();
        p.moveTo(x + dx * c, y);
        p.lineTo(x, y);
        p.lineTo(x, y + dy * c);
        g.draw(p);
    }
}
