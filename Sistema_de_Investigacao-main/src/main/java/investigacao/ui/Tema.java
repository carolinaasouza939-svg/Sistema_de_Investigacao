package investigacao.ui;

import investigacao.model.Dificuldade;
import investigacao.model.StatusCaso;

import javax.swing.*;
import java.awt.*;
import java.awt.font.TextAttribute;
import java.util.HashMap;
import java.util.Map;

/**
 * Cores e fontes do tema "arquivo criminal": azul-petróleo noturno, bordas de aço
 * e detalhes dourados. Vermelho é reservado para perigo (acusar, contradição, credibilidade).
 */
public final class Tema {
    private Tema() { }

    // ---- superfícies ----
    public static final Color FUNDO = new Color(0x06, 0x10, 0x1A);
    public static final Color FUNDO_ALTO = new Color(0x0C, 0x24, 0x35);
    public static final Color FUNDO_PAINEL = new Color(0x09, 0x18, 0x26);
    public static final Color FUNDO_CARD = new Color(0x0F, 0x26, 0x38);
    public static final Color FUNDO_CARD_ALTO = new Color(0x16, 0x35, 0x4C);
    public static final Color BORDA = new Color(0x1E, 0x4A, 0x63);
    public static final Color BORDA_CLARA = new Color(0x2F, 0x6E, 0x8A);

    // ---- acentos ----
    /** Azul-petróleo: seleção, foco, progresso. */
    public static final Color DESTAQUE = new Color(0x2B, 0xB3, 0xC0);
    public static final Color DESTAQUE_ESCURO = new Color(0x14, 0x6B, 0x78);
    /** Dourado: títulos, selos, botões principais. */
    public static final Color OURO = new Color(0xE2, 0xB4, 0x55);
    public static final Color OURO_CLARO = new Color(0xF6, 0xDC, 0x8E);
    public static final Color OURO_ESCURO = new Color(0xA5, 0x7A, 0x2A);
    /** Vermelho: perigo / acusação / contradição. */
    public static final Color PERIGO = new Color(0xD6, 0x45, 0x3D);
    public static final Color PERIGO_ESCURO = new Color(0x8E, 0x1B, 0x24);

    public static final Color TEXTO = new Color(0xE8, 0xF0, 0xF5);
    public static final Color TEXTO_SUAVE = new Color(0x8F, 0xA9, 0xBA);
    public static final Color VERDE = new Color(0x35, 0xD0, 0x7F);
    public static final Color AMARELO = new Color(0xF1, 0xC4, 0x0F);
    public static final Color AZUL = new Color(0x4C, 0x9B, 0xFF);

    // ---- fontes ----
    private static final String SANS = escolher("Segoe UI", "Helvetica Neue", "Inter", "SansSerif");
    private static final String SERIF = escolher("Georgia", "Palatino Linotype", "Cambria", "Serif");
    private static final String MONO = escolher("Consolas", "Courier New", "Monospaced");

    public static final Font FONTE = new Font(SANS, Font.PLAIN, 13);
    public static final Font FONTE_NEGRITO = new Font(SANS, Font.BOLD, 13);
    public static final Font FONTE_PEQUENA = new Font(SANS, Font.BOLD, 11);
    public static final Font FONTE_SUBTITULO = new Font(SERIF, Font.BOLD, 18);
    public static final Font FONTE_TITULO = new Font(SERIF, Font.BOLD, 26);

    private static String escolher(String... familias) {
        java.util.Set<String> disponiveis = new java.util.HashSet<>(java.util.Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : familias) if (disponiveis.contains(f)) return f;
        return familias[familias.length - 1];
    }

    public static Font sans(int estilo, float tamanho) { return new Font(SANS, estilo, 12).deriveFont(tamanho); }
    public static Font serif(int estilo, float tamanho) { return new Font(SERIF, estilo, 12).deriveFont(tamanho); }
    public static Font mono(int estilo, float tamanho) { return new Font(MONO, estilo, 12).deriveFont(tamanho); }

    /** Fonte com espaçamento entre letras (visual de etiqueta de arquivo). */
    public static Font rastro(Font f, float tracking) {
        Map<TextAttribute, Object> a = new HashMap<>();
        a.put(TextAttribute.TRACKING, tracking);
        return f.deriveFont(a);
    }

    public static Color alfa(Color c, int a) { return new Color(c.getRed(), c.getGreen(), c.getBlue(), a); }

    public static void suavizar(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    /** Fundo de tela: degradê noturno, brilho azul-petróleo no canto e vinheta. */
    public static void pintarFundo(Graphics2D g, int w, int h) {
        g.setPaint(new GradientPaint(0, 0, FUNDO_ALTO, 0, h, FUNDO));
        g.fillRect(0, 0, w, h);
        float raio = Math.max(w, h) * 0.75f;
        g.setPaint(new RadialGradientPaint(w * 0.85f, -h * 0.1f, raio, new float[]{0f, 1f},
                new Color[]{alfa(DESTAQUE, 46), alfa(DESTAQUE, 0)}));
        g.fillRect(0, 0, w, h);
        g.setPaint(new RadialGradientPaint(w / 2f, h / 2f, Math.max(w, h) * 0.8f, new float[]{0.55f, 1f},
                new Color[]{new Color(0, 0, 0, 0), new Color(0, 0, 0, 120)}));
        g.fillRect(0, 0, w, h);
    }

    public static Color corStatus(StatusCaso s) {
        return switch (s) {
            case EM_ANDAMENTO -> OURO;
            case SOLUCIONADO -> VERDE;
            case ABERTO -> AZUL;
            case ARQUIVADO -> TEXTO_SUAVE;
        };
    }

    public static Color corDificuldade(Dificuldade d) {
        if (d == null) return TEXTO_SUAVE;
        return switch (d) {
            case FACIL -> VERDE;
            case MEDIA -> AMARELO;
            case DIFICIL -> PERIGO;
        };
    }

    public static JLabel titulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(FONTE_TITULO);
        l.setForeground(OURO_CLARO);
        return l;
    }

    /** Etiqueta pequena, dourada e espaçada (ex.: "ARQUIVO CRIMINAL"). */
    public static JLabel sobretitulo(String texto) {
        JLabel l = new JLabel(texto.toUpperCase());
        l.setFont(rastro(sans(Font.BOLD, 10.5f), 0.16f));
        l.setForeground(OURO);
        return l;
    }

    public static void aplicar() {
        UIManager.put("Panel.background", FUNDO);
        UIManager.put("Label.foreground", TEXTO);
        UIManager.put("Label.font", FONTE);
        UIManager.put("OptionPane.background", FUNDO_PAINEL);
        UIManager.put("OptionPane.messageForeground", TEXTO);
        UIManager.put("OptionPane.messageFont", FONTE);
        UIManager.put("OptionPane.buttonFont", FONTE_NEGRITO);
        UIManager.put("Button.background", FUNDO_CARD);
        UIManager.put("Button.foreground", TEXTO);
        UIManager.put("CheckBox.background", FUNDO_CARD);
        UIManager.put("CheckBox.foreground", TEXTO);
        UIManager.put("ComboBox.background", FUNDO);
        UIManager.put("ComboBox.foreground", TEXTO);
        UIManager.put("ComboBox.disabledBackground", FUNDO_CARD);
        UIManager.put("ComboBox.disabledForeground", TEXTO_SUAVE);
        UIManager.put("ToolTip.background", FUNDO_CARD_ALTO);
        UIManager.put("ToolTip.foreground", TEXTO);
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(OURO_ESCURO));
        UIManager.put("Button.disabledText", TEXTO_SUAVE);
    }
}
