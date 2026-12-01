package investigacao.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Botão do jogo. Três estilos: PRINCIPAL (ouro cheio), SECUNDARIO (contorno dourado)
 * e PERIGO (vermelho, para acusar/encerrar).
 */
public class BotaoJogo extends JButton {
    public enum Estilo { PRINCIPAL, SECUNDARIO, PERIGO }

    private final Estilo estilo;
    private boolean hover;
    private boolean pressionado;

    public BotaoJogo(String texto) { this(texto, Estilo.PRINCIPAL); }

    public BotaoJogo(String texto, boolean preenchido) {
        this(texto, preenchido ? Estilo.PRINCIPAL : Estilo.SECUNDARIO);
    }

    public BotaoJogo(String texto, Estilo estilo) {
        super(texto);
        this.estilo = estilo;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setForeground(estilo == Estilo.PRINCIPAL ? new Color(0x1B, 0x12, 0x03)
                : estilo == Estilo.PERIGO ? Color.WHITE : Tema.OURO_CLARO);
        setFont(Tema.rastro(Tema.sans(Font.BOLD, 12.5f), 0.04f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; pressionado = false; repaint(); }
            @Override public void mousePressed(MouseEvent e) { pressionado = true; repaint(); }
            @Override public void mouseReleased(MouseEvent e) { pressionado = false; repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);
        int w = getWidth(), h = getHeight(), arco = 12;
        int dy = pressionado ? 1 : 0;
        g.translate(0, dy);
        if (!isEnabled()) {
            g.setColor(new Color(0x10, 0x24, 0x34));
            g.fillRoundRect(0, 0, w, h, arco, arco);
            g.setColor(Tema.BORDA);
            g.drawRoundRect(0, 0, w - 1, h - 1, arco, arco);
            setForeground(Tema.TEXTO_SUAVE);
        } else {
            switch (estilo) {
                case PRINCIPAL -> {
                    setForeground(new Color(0x1B, 0x12, 0x03));
                    g.setPaint(new GradientPaint(0, 0, hover ? Tema.OURO_CLARO : new Color(0xF0, 0xCB, 0x74),
                            0, h, hover ? Tema.OURO : Tema.OURO_ESCURO));
                    g.fillRoundRect(0, 0, w, h, arco, arco);
                    g.setColor(new Color(255, 255, 255, 90));
                    g.drawLine(arco / 2, 1, w - arco / 2, 1);
                }
                case PERIGO -> {
                    setForeground(Color.WHITE);
                    g.setPaint(new GradientPaint(0, 0, hover ? Tema.PERIGO.brighter() : Tema.PERIGO,
                            0, h, Tema.PERIGO_ESCURO));
                    g.fillRoundRect(0, 0, w, h, arco, arco);
                    g.setColor(new Color(255, 255, 255, 70));
                    g.drawLine(arco / 2, 1, w - arco / 2, 1);
                }
                default -> {
                    setForeground(hover ? Tema.OURO_CLARO : Tema.OURO);
                    g.setColor(hover ? Tema.alfa(Tema.OURO, 48) : Tema.alfa(Tema.FUNDO, 120));
                    g.fillRoundRect(0, 0, w, h, arco, arco);
                    g.setColor(hover ? Tema.OURO_CLARO : Tema.alfa(Tema.OURO, 190));
                    g.setStroke(new BasicStroke(1.6f));
                    g.drawRoundRect(1, 1, w - 3, h - 3, arco, arco);
                }
            }
        }
        g.dispose();
        Graphics2D t = (Graphics2D) g0.create();
        t.translate(0, dy);
        super.paintComponent(t);
        t.dispose();
    }
}
