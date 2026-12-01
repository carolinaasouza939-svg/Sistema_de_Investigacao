package investigacao.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;

/** Carimbo animado ("batendo" na tela), usado no veredito. */
public class Carimbo extends JComponent {
    private final String linha1;
    private final String linha2;
    private final Color cor;
    private float escala = 2.4f;
    private float alfa = 0f;
    private Timer timer;

    public Carimbo(String linha1, String linha2, Color cor) {
        this.linha1 = linha1;
        this.linha2 = linha2;
        this.cor = cor;
        setPreferredSize(new Dimension(360, 130));
    }

    /** Inicia a animação de "batida". */
    public void iniciar() {
        timer = new Timer(20, e -> {
            escala = Math.max(1f, escala - 0.14f);
            alfa = Math.min(1f, alfa + 0.12f);
            repaint();
            if (escala <= 1f && alfa >= 1f) timer.stop();
        });
        timer.start();
    }

    public void parar() { if (timer != null) timer.stop(); }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);
        int w = getWidth(), h = getHeight();
        AffineTransform at = g.getTransform();
        g.translate(w / 2.0, h / 2.0);
        g.rotate(-0.12);
        g.scale(escala, escala);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0.02f, alfa)));
        g.setColor(cor);
        g.setStroke(new BasicStroke(5f));
        g.drawRoundRect(-150, -42, 300, 84, 10, 10);
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(-143, -35, 286, 70, 6, 6);
        g.setFont(new Font("SansSerif", Font.BOLD, 28));
        FontMetrics fm = g.getFontMetrics();
        if (linha2 == null) {
            g.drawString(linha1, -fm.stringWidth(linha1) / 2, 10);
        } else {
            g.drawString(linha1, -fm.stringWidth(linha1) / 2, -4);
            g.drawString(linha2, -fm.stringWidth(linha2) / 2, 26);
        }
        g.setTransform(at);
        g.dispose();
    }
}
