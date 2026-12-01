package investigacao.ui;

import javax.swing.*;
import java.awt.*;

/** Barra de progresso arredondada com brilho. */
public class Barra extends JComponent {
    private int valor;
    private int maximo = 1;
    private final Color cor;

    public Barra(Color cor, int largura) {
        this.cor = cor;
        Dimension d = new Dimension(largura, 10);
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));
    }

    public void setValores(int valor, int maximo) {
        this.valor = valor;
        this.maximo = Math.max(1, maximo);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);
        int w = getWidth(), h = getHeight();
        g.setColor(new Color(0x04, 0x0C, 0x14));
        g.fillRoundRect(0, 0, w - 1, h - 1, h, h);
        int f = (int) ((w - 1) * Math.min(1.0, valor / (double) maximo));
        if (f > 0) {
            int fw = Math.max(f, h);
            g.setPaint(new GradientPaint(0, 0, cor.brighter(), 0, h, cor.darker()));
            g.fillRoundRect(0, 0, fw, h - 1, h, h);
            g.setPaint(new GradientPaint(0, 0, new Color(255, 255, 255, 110), 0, h / 2f, new Color(255, 255, 255, 0)));
            g.fillRoundRect(2, 1, Math.max(fw - 4, 2), h / 2, h, h);
        }
        g.setColor(Tema.BORDA);
        g.drawRoundRect(0, 0, w - 1, h - 1, h, h);
        g.dispose();
    }
}
