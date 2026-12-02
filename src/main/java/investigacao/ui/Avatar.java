package investigacao.ui;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.text.Normalizer;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Retrato circular estilizado:
 * - exibe a imagem do personagem quando encontrada em /avatares/;
 * - caso contrário, mostra silhueta com iniciais ou glifo (✔ ✖ ?) com moldura dourada.
 */
public class Avatar extends JComponent {
    private static final Map<String, BufferedImage> CACHE = new ConcurrentHashMap<>();

    private final String texto;
    private final Color cor;
    private final BufferedImage imagem;

    /** Construtor padrão (usado para glifos, cenários ou suspeitos sem foto). */
    public Avatar(String texto, Color cor, int tamanho) {
        this(texto, cor, tamanho, null);
    }

    /** Construtor com caminho explícito de imagem no classpath (ex.: "/avatares/renato.png"). */
    public Avatar(String texto, Color cor, int tamanho, String caminhoRecurso) {
        this.texto = texto;
        this.cor = cor;
        this.imagem = carregarImagem(caminhoRecurso);
        Dimension d = new Dimension(tamanho, tamanho);
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(d);
    }

    /** Fábrica prática para criar o avatar diretamente a partir do nome completo do suspeito. */
    public static Avatar paraSuspeito(String nomeCompleto, Color cor, int tamanho) {
        return new Avatar(iniciais(nomeCompleto), cor, tamanho, caminhoPorNome(nomeCompleto));
    }

    /** Mapeia o nome completo de qualquer suspeito dos 3 casos para o arquivo em /avatares/. */
    public static String caminhoPorNome(String nome) {
        if (nome == null || nome.isBlank()) return null;
        String normalizado = Normalizer.normalize(nome.trim().toLowerCase(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");

        return switch (normalizado) {
            // Caso 1 — O Desaparecimento
            case "marcos lima" -> "/avatares/marcos.png";
            case "lucia prado" -> "/avatares/lucia.png";
            case "bruno teles" -> "/avatares/bruno.png";

            // Caso 2 — O Mistério do Museu
            case "carlos almeida" -> "/avatares/carlos.png";
            case "helena duarte" -> "/avatares/helena.png";
            case "roberto santos" -> "/avatares/roberto.png";

            // Caso 3 — O Roubo no Banco
            case "renato fagundes" -> "/avatares/renato.png";
            case "clara mendes" -> "/avatares/clara.png";
            case "otavio brandao" -> "/avatares/otavio.png";
            case "davi cunha" -> "/avatares/davi.png";

            default -> null;
        };
    }

    private static BufferedImage reduzir(BufferedImage src, int lado) {
        BufferedImage dst = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = dst.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, lado, lado, null);
        g.dispose();
        return dst;
    }

    private static BufferedImage carregarImagem(String caminhoRecurso) {
        if (caminhoRecurso == null || caminhoRecurso.isBlank()) return null;
        if (CACHE.containsKey(caminhoRecurso)) return CACHE.get(caminhoRecurso);

        try (InputStream is = Avatar.class.getResourceAsStream(caminhoRecurso)) {
            if (is == null) return null;
            BufferedImage img = ImageIO.read(is);
            if (img == null) return null;
            // As fotos já vêm com moldura circular (~80% da imagem): recorta o miolo e reduz uma vez só.
            int lado = (int) (Math.min(img.getWidth(), img.getHeight()) * 0.80);
            int x0 = (img.getWidth() - lado) / 2, y0 = (img.getHeight() - lado) / 2;
            BufferedImage atual = img.getSubimage(x0, y0, lado, lado);
            int alvo = 256;
            while (atual.getWidth() / 2 >= alvo) atual = reduzir(atual, atual.getWidth() / 2);
            BufferedImage pronto = reduzir(atual, alvo);
            CACHE.put(caminhoRecurso, pronto);
            return pronto;
        } catch (IOException e) {
            return null;
        }
    }

    public static String iniciais(String nome) {
        if (nome == null || nome.isBlank()) return "?";
        String[] p = nome.trim().split("\\s+");
        String s = p[0].substring(0, 1);
        if (p.length > 1) s += p[p.length - 1].substring(0, 1);
        return s.toUpperCase();
    }

    private boolean glifo() {
        return texto != null && texto.length() == 1 && !Character.isLetter(texto.charAt(0));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.suavizar(g);
        int w = getWidth(), h = getHeight();
        Ellipse2D disco = new Ellipse2D.Double(1, 1, w - 3, h - 3);

        g.setPaint(new RadialGradientPaint(w * 0.35f, h * 0.30f, Math.max(w, h) * 0.9f, new float[]{0f, 1f},
                new Color[]{cor.brighter(), cor.darker().darker()}));
        g.fill(disco);

        Graphics2D c = (Graphics2D) g.create();
        c.setClip(disco);

        if (imagem != null && !glifo()) {
            c.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            c.drawImage(imagem, 0, 0, w, h, null);
        } else if (glifo()) {
            c.setColor(Color.WHITE);
            char ch = texto.charAt(0);
            double m = w * 0.30;
            c.setStroke(new BasicStroke(Math.max(2f, w * 0.085f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (ch == '✔') {
                java.awt.geom.Path2D v = new java.awt.geom.Path2D.Double();
                v.moveTo(m, h * 0.52);
                v.lineTo(w * 0.45, h * 0.67);
                v.lineTo(w - m, h * 0.34);
                c.draw(v);
            } else if (ch == '✖') {
                c.draw(new java.awt.geom.Line2D.Double(m, m, w - m, h - m));
                c.draw(new java.awt.geom.Line2D.Double(w - m, m, m, h - m));
            } else {
                c.setFont(Tema.sans(Font.BOLD, Math.max(12, w * 0.46f)));
                FontMetrics fm = c.getFontMetrics();
                c.drawString(texto, (w - fm.stringWidth(texto)) / 2f, (h + fm.getAscent() - fm.getDescent()) / 2f);
            }
        } else {
            // Silhueta + iniciais (fallback quando não há imagem)
            c.setColor(new Color(0, 0, 0, 120));
            Area corpo = new Area(new Ellipse2D.Double(w * 0.12, h * 0.62, w * 0.76, h * 0.70));
            corpo.add(new Area(new Ellipse2D.Double(w * 0.34, h * 0.20, w * 0.32, h * 0.36)));
            c.fill(corpo);
            if (w >= 34) {
                c.setColor(new Color(255, 255, 255, 215));
                c.setFont(Tema.sans(Font.BOLD, Math.max(9, w * 0.26f)));
                FontMetrics fm = c.getFontMetrics();
                c.drawString(texto, (w - fm.stringWidth(texto)) / 2f, h * 0.90f);
            } else {
                c.setColor(Color.WHITE);
                c.setFont(Tema.sans(Font.BOLD, Math.max(10, w * 0.40f)));
                FontMetrics fm = c.getFontMetrics();
                c.drawString(texto, (w - fm.stringWidth(texto)) / 2f, (h + fm.getAscent() - fm.getDescent()) / 2f);
            }
        }
        c.dispose();

        g.setPaint(new GradientPaint(0, 0, Tema.OURO_CLARO, w, h, Tema.OURO_ESCURO));
        g.setStroke(new BasicStroke(Math.max(1.4f, w / 22f)));
        g.draw(disco);
        g.dispose();
    }
}