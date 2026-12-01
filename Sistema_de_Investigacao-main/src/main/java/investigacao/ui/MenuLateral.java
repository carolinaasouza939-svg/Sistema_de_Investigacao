package investigacao.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Menu lateral: brasão, nome da delegacia e navegação principal. */
public class MenuLateral extends JPanel {
    private final Map<String, ItemMenu> itens = new LinkedHashMap<>();

    public MenuLateral(Consumer<String> aoMostrar, Runnable aoSair) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(true);
        setBackground(Tema.FUNDO_PAINEL);
        setBorder(BorderFactory.createEmptyBorder(22, 12, 16, 12));
        setPreferredSize(new Dimension(214, 0));

        Distintivo d = new Distintivo(120, 140);
        d.setAlignmentX(CENTER_ALIGNMENT);
        add(d);
        add(Box.createVerticalStrut(10));

        JLabel nome = new JLabel("INVESTIGAÇÃO", SwingConstants.CENTER);
        nome.setFont(Tema.rastro(Tema.serif(Font.BOLD, 16f), 0.10f));
        nome.setForeground(Tema.OURO_CLARO);
        nome.setAlignmentX(CENTER_ALIGNMENT);
        add(nome);
        JLabel sub = new JLabel("CRIMINAL  ·  DELEGACIA CENTRAL", SwingConstants.CENTER);
        sub.setFont(Tema.rastro(Tema.sans(Font.BOLD, 8.5f), 0.14f));
        sub.setForeground(Tema.TEXTO_SUAVE);
        sub.setAlignmentX(CENTER_ALIGNMENT);
        add(Box.createVerticalStrut(2));
        add(sub);
        add(Box.createVerticalStrut(16));
        add(new Divisor());
        add(Box.createVerticalStrut(16));

        String[][] defs = {{"Início", "home"}, {"Casos", "casos"}, {"Ranking", "ranking"},
                {"Relatórios", "relatorios"}, {"Modo livre", "livre"}};
        for (String[] it : defs) {
            ItemMenu m = new ItemMenu(it[1], it[0], () -> aoMostrar.accept(it[0]));
            itens.put(it[0], m);
            add(m);
            add(Box.createVerticalStrut(4));
        }
        add(Box.createVerticalGlue());
        add(new Divisor());
        add(Box.createVerticalStrut(10));
        add(new ItemMenu("sair", "Sair", aoSair));
    }

    public void selecionar(String nome) {
        itens.forEach((k, v) -> v.setSelecionado(k.equals(nome)));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);
        int w = getWidth(), h = getHeight();
        g.setPaint(new GradientPaint(0, 0, new Color(0x0D, 0x26, 0x38), 0, h, new Color(0x05, 0x0E, 0x17)));
        g.fillRect(0, 0, w, h);
        g.setPaint(new RadialGradientPaint(w / 2f, 80f, w * 0.9f, new float[]{0f, 1f},
                new Color[]{Tema.alfa(Tema.OURO, 34), Tema.alfa(Tema.OURO, 0)}));
        g.fillRect(0, 0, w, h);
        g.setPaint(new GradientPaint(0, 0, Tema.alfa(Tema.OURO, 0), 0, h / 2f, Tema.alfa(Tema.OURO, 140)));
        g.fillRect(w - 1, 0, 1, h / 2);
        g.setPaint(new GradientPaint(0, h / 2f, Tema.alfa(Tema.OURO, 140), 0, h, Tema.alfa(Tema.OURO, 0)));
        g.fillRect(w - 1, h / 2, 1, h - h / 2);
        g.dispose();
    }

    /** Linha fina com um losango dourado no centro. */
    private static class Divisor extends JComponent {
        Divisor() {
            setPreferredSize(new Dimension(10, 10));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));
            setAlignmentX(CENTER_ALIGNMENT);
        }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            int w = getWidth(), cy = getHeight() / 2;
            g.setPaint(new GradientPaint(0, 0, Tema.alfa(Tema.OURO, 0), w / 2f, 0, Tema.alfa(Tema.OURO, 180)));
            g.drawLine(0, cy, w / 2 - 8, cy);
            g.setPaint(new GradientPaint(w / 2f, 0, Tema.alfa(Tema.OURO, 180), w, 0, Tema.alfa(Tema.OURO, 0)));
            g.drawLine(w / 2 + 8, cy, w, cy);
            g.setColor(Tema.OURO);
            g.fillPolygon(new int[]{w / 2, w / 2 + 4, w / 2, w / 2 - 4}, new int[]{cy - 4, cy, cy + 4, cy}, 4);
            g.dispose();
        }
    }

    /** Item do menu: barra dourada e realce petróleo quando selecionado. */
    private static class ItemMenu extends JButton {
        private boolean selecionado;
        private boolean hover;
        private final String icone;

        ItemMenu(String icone, String texto, Runnable acao) {
            super(texto);
            this.icone = icone;
            setAlignmentX(CENTER_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setPreferredSize(new Dimension(188, 42));
            setHorizontalAlignment(SwingConstants.LEFT);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setFont(Tema.rastro(Tema.sans(Font.BOLD, 13f), 0.03f));
            setForeground(Tema.TEXTO);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(0, 48, 0, 8));
            addActionListener(e -> acao.run());
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        void setSelecionado(boolean s) {
            selecionado = s;
            setForeground(s ? Tema.OURO_CLARO : Tema.TEXTO);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            int w = getWidth(), h = getHeight();
            if (selecionado) {
                g.setPaint(new GradientPaint(0, 0, Tema.alfa(Tema.DESTAQUE, 95), w, 0, Tema.alfa(Tema.DESTAQUE, 8)));
                g.fillRoundRect(0, 0, w, h, 12, 12);
                g.setPaint(new GradientPaint(0, 0, Tema.OURO_CLARO, 0, h, Tema.OURO_ESCURO));
                g.fillRoundRect(0, 7, 4, h - 14, 4, 4);
            } else if (hover) {
                g.setColor(Tema.alfa(Tema.FUNDO_CARD_ALTO, 190));
                g.fillRoundRect(0, 0, w, h, 12, 12);
            }
            desenharIcone(g, icone, 27, h / 2, selecionado ? Tema.OURO : (hover ? Tema.TEXTO : Tema.TEXTO_SUAVE));
            g.dispose();
            super.paintComponent(g0);
        }

        /** Ícones vetoriais (não dependem de fontes de símbolos). */
        private static void desenharIcone(Graphics2D g, String chave, int cx, int cy, Color cor) {
            g.setColor(cor);
            g.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (chave) {
                case "home" -> {
                    java.awt.geom.Path2D p = new java.awt.geom.Path2D.Double();
                    p.moveTo(cx - 9, cy); p.lineTo(cx, cy - 8); p.lineTo(cx + 9, cy);
                    g.draw(p);
                    g.drawLine(cx - 6, cy - 2, cx - 6, cy + 8);
                    g.drawLine(cx + 6, cy - 2, cx + 6, cy + 8);
                    g.drawLine(cx - 6, cy + 8, cx + 6, cy + 8);
                    g.drawRect(cx - 2, cy + 2, 4, 6);
                }
                case "casos" -> {
                    g.draw(new java.awt.geom.RoundRectangle2D.Double(cx - 9, cy - 5, 18, 14, 3, 3));
                    g.drawLine(cx - 9, cy - 5, cx - 9, cy - 8);
                    g.drawLine(cx - 9, cy - 8, cx - 2, cy - 8);
                    g.drawLine(cx - 2, cy - 8, cx, cy - 5);
                    g.drawLine(cx - 9, cy - 1, cx + 9, cy - 1);
                }
                case "ranking" -> {
                    java.awt.geom.Path2D st = new java.awt.geom.Path2D.Double();
                    for (int i = 0; i < 10; i++) {
                        double a = -Math.PI / 2 + i * Math.PI / 5, r = i % 2 == 0 ? 9.5 : 4.2;
                        double x = cx + Math.cos(a) * r, y = cy + 1 + Math.sin(a) * r;
                        if (i == 0) st.moveTo(x, y); else st.lineTo(x, y);
                    }
                    st.closePath();
                    g.draw(st);
                }
                case "relatorios" -> {
                    g.draw(new java.awt.geom.RoundRectangle2D.Double(cx - 7, cy - 9, 14, 18, 3, 3));
                    g.drawLine(cx - 3, cy - 3, cx + 3, cy - 3);
                    g.drawLine(cx - 3, cy + 1, cx + 3, cy + 1);
                    g.drawLine(cx - 3, cy + 5, cx + 1, cy + 5);
                }
                case "livre" -> {
                    java.awt.geom.Path2D lp = new java.awt.geom.Path2D.Double();
                    lp.moveTo(cx - 8, cy + 8); lp.lineTo(cx - 7, cy + 3); lp.lineTo(cx + 3, cy - 7);
                    lp.lineTo(cx + 8, cy - 2); lp.lineTo(cx - 2, cy + 8); lp.closePath();
                    g.draw(lp);
                    g.drawLine(cx + 1, cy - 5, cx + 6, cy);
                }
                default -> { // sair (botão liga/desliga)
                    g.draw(new java.awt.geom.Arc2D.Double(cx - 8, cy - 7, 16, 16, 120, 300, java.awt.geom.Arc2D.OPEN));
                    g.drawLine(cx, cy - 10, cx, cy - 1);
                }
            }
        }
    }
}
