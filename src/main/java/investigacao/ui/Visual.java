package investigacao.ui;

import javax.swing.*;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collection;
import java.util.Vector;

/** Fábrica de componentes com o visual do tema. */
public final class Visual {
    public static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Visual() { }

    public static JTextField campo(int colunas) {
        JTextField f = new JTextField(colunas);
        f.setBackground(Tema.FUNDO);
        f.setForeground(Tema.TEXTO);
        f.setCaretColor(Tema.TEXTO);
        f.setFont(Tema.FONTE);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDA, 1), BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        return f;
    }

    public static JTextArea area(int linhas, int colunas) {
        JTextArea a = new JTextArea(linhas, colunas);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setBackground(Tema.FUNDO);
        a.setForeground(Tema.TEXTO);
        a.setCaretColor(Tema.TEXTO);
        a.setFont(Tema.FONTE);
        a.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        return a;
    }

    public static JScrollPane areaRolagem(JTextArea a) {
        JScrollPane sp = new JScrollPane(a);
        sp.setBorder(BorderFactory.createLineBorder(Tema.BORDA, 1));
        sp.getViewport().setBackground(Tema.FUNDO);
        sp.getVerticalScrollBar().setUI(new RolagemUI());
        int altura = Math.max(60, a.getRows() * 20 + 12);
        sp.setPreferredSize(new Dimension(100, altura));
        sp.setMinimumSize(new Dimension(50, altura));
        return sp;
    }

    /** Rolagem discreta para usar sobre o "papel" claro do relatório. */
    public static JScrollPane rolagemPapel(Component c) {
        JScrollPane sp = rolagem(c);
        sp.getVerticalScrollBar().setUI(new RolagemUI(new Color(0xC9, 0xBF, 0xA8), new Color(0xF3, 0xEC, 0xDD)));
        return sp;
    }

    public static JScrollPane rolagem(Component c) {
        JScrollPane sp = new JScrollPane(new Rastreador(c));
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getVerticalScrollBar().setUI(new RolagemUI());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        sp.getVerticalScrollBar().setUnitIncrement(18);
        return sp;
    }

    public static <T> JComboBox<T> combo(Collection<T> itens) {
        JComboBox<T> c = new JComboBox<>(new Vector<>(itens));
        c.setBackground(Tema.FUNDO);
        c.setForeground(Tema.TEXTO);
        c.setFont(Tema.FONTE);
        c.setBorder(BorderFactory.createLineBorder(Tema.BORDA, 1));
        c.setUI(new BasicComboBoxUI() {
            @Override public void paintCurrentValue(Graphics g, Rectangle r, boolean focus) {
                super.paintCurrentValue(g, r, false); // evita a cor de seleção azul quando em foco
            }
            @Override public void paintCurrentValueBackground(Graphics g, Rectangle r, boolean focus) {
                g.setColor(comboBox.isEnabled() ? Tema.FUNDO : Tema.FUNDO_CARD);
                g.fillRect(r.x, r.y, r.width, r.height);
            }
            @Override protected JButton createArrowButton() {
                BasicArrowButton b = new BasicArrowButton(BasicArrowButton.SOUTH,
                        Tema.FUNDO_CARD, Tema.FUNDO_CARD, Tema.TEXTO_SUAVE, Tema.FUNDO_CARD);
                b.setBorder(BorderFactory.createEmptyBorder());
                return b;
            }
        });
        c.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean sel, boolean focus) {
                super.getListCellRendererComponent(list, value, index, sel, focus);
                setBackground(index >= 0 ? (sel ? Tema.DESTAQUE_ESCURO : Tema.FUNDO_CARD) : Tema.FUNDO);
                setForeground(list != null && !list.isEnabled() ? Tema.TEXTO_SUAVE : Tema.TEXTO);
                setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
                return this;
            }
        });
        return c;
    }

    public static <T> JComboBox<T> combo(T[] itens) { return combo(Arrays.asList(itens)); }

    public static JCheckBox check(String texto) {
        JCheckBox c = new JCheckBox(texto);
        c.setOpaque(false);
        c.setForeground(Tema.TEXTO);
        c.setFont(Tema.FONTE);
        c.setFocusPainted(false);
        return c;
    }

    public static JLabel rotulo(String texto, Color cor, Font fonte) {
        JLabel l = new JLabel(texto);
        l.setForeground(cor);
        l.setFont(fonte);
        return l;
    }

    /** Estrelas preenchidas e vazias (máximo 3). */
    public static String estrelas(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3; i++) sb.append(i < n ? "★" : "☆");
        return sb.toString();
    }

    public static JLabel link(String texto, Runnable acao) {
        JLabel l = rotulo(texto, Tema.TEXTO_SUAVE, Tema.FONTE_NEGRITO);
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        l.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { acao.run(); }
            @Override public void mouseEntered(MouseEvent e) { l.setForeground(Tema.OURO_CLARO); }
            @Override public void mouseExited(MouseEvent e) { l.setForeground(Tema.TEXTO_SUAVE); }
        });
        return l;
    }

    public static Icon iconePonto(Color cor) {
        return new Icon() {
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                Tema.suavizar(g2);
                g2.setColor(cor);
                g2.fillOval(x, y + 1, 9, 9);
                g2.dispose();
            }
            @Override public int getIconWidth() { return 13; }
            @Override public int getIconHeight() { return 11; }
        };
    }

    public static String html(String texto, int largura) {
        String t = texto == null || texto.isBlank() ? "-" : texto;
        t = t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
        return "<html><div style='width:" + largura + "px'>" + t + "</div></html>";
    }

    public static void erro(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Investigação", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Etiqueta arredondada colorida (ex.: status do caso). */
    public static class Chip extends JLabel {
        private final Color cor;

        public Chip(String texto, Color cor) {
            super(texto, SwingConstants.CENTER);
            this.cor = cor;
            setForeground(Color.WHITE);
            setFont(Tema.rastro(Tema.sans(Font.BOLD, 10.5f), 0.08f));
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(5, 14, 5, 14));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            g.setColor(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 70));
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            g.setColor(cor);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            g.dispose();
            super.paintComponent(g0);
        }
    }

    /** Painel que acompanha a largura da área visível (o conteúdo nunca fica cortado na lateral). */
    private static class Rastreador extends JPanel implements Scrollable {
        Rastreador(Component c) {
            super(new BorderLayout());
            setOpaque(false);
            add(c, BorderLayout.CENTER);
        }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 18; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 80; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    private static class RolagemUI extends BasicScrollBarUI {
        private final Color corThumb;
        private final Color corTrilho;

        RolagemUI() { this(Tema.BORDA_CLARA, new Color(0x06, 0x10, 0x1A, 0)); }

        RolagemUI(Color thumb, Color trilho) {
            this.corThumb = thumb;
            this.corTrilho = trilho;
        }

        @Override protected void configureScrollBarColors() {
            thumbColor = corThumb;
            trackColor = corTrilho;
        }
        @Override protected JButton createDecreaseButton(int o) { return zero(); }
        @Override protected JButton createIncreaseButton(int o) { return zero(); }
        private JButton zero() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }
        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            Tema.suavizar(g2);
            g2.setColor(isThumbRollover() ? Tema.OURO_ESCURO : thumbColor);
            g2.fillRoundRect(r.x + 2, r.y, r.width - 4, r.height, 8, 8);
            g2.dispose();
        }
        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(trackColor);
            g.fillRect(r.x, r.y, r.width, r.height);
        }
    }
}