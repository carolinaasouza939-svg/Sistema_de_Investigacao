package investigacao.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Aba do caderno: ouro com sublinhado quando selecionada. */
public class AbaBotao extends JButton {
    private boolean selecionada;
    private boolean hover;

    public AbaBotao(String texto) {
        super(texto);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setFont(Tema.rastro(Tema.sans(Font.BOLD, 12.5f), 0.05f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
        setForeground(Tema.TEXTO_SUAVE);
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
        });
    }

    public void setSelecionada(boolean s) {
        selecionada = s;
        setForeground(s ? Tema.OURO_CLARO : Tema.TEXTO_SUAVE);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);
        int w = getWidth(), h = getHeight();
        if (selecionada) {
            g.setPaint(new GradientPaint(0, 0, new Color(0x1B, 0x43, 0x58), 0, h, new Color(0x0F, 0x2D, 0x40)));
            g.fillRoundRect(0, 0, w, h + 10, 12, 12);
            g.setColor(Tema.alfa(Tema.OURO, 140));
            g.setStroke(new BasicStroke(1f));
            g.drawRoundRect(0, 0, w - 1, h + 10, 12, 12);
            g.setPaint(new GradientPaint(0, 0, Tema.OURO_ESCURO, w, 0, Tema.OURO_CLARO));
            g.fillRoundRect(w / 2 - 22, h - 3, 44, 3, 3, 3);
        } else {
            g.setColor(hover ? Tema.alfa(Tema.FUNDO_CARD_ALTO, 200) : Tema.alfa(Tema.FUNDO_CARD, 170));
            g.fillRoundRect(0, 0, w, h + 10, 12, 12);
        }
        g.dispose();
        super.paintComponent(g0);
    }
}
