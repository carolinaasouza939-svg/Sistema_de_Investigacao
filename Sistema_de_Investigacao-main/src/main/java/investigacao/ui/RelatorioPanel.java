package investigacao.ui;

import investigacao.model.*;
import investigacao.service.InvestigacaoService;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.io.File;
import java.io.IOException;

/** Relatório final em "papel" com carimbo, mais um resumo do caso. */
public class RelatorioPanel extends PainelBase {
    private final Navegador nav;
    private final InvestigacaoService service;
    private final JComboBox<CasoCriminal> comboCaso = Visual.combo(java.util.Collections.<CasoCriminal>emptyList());
    private final Papel papel = new Papel();
    private final JTextArea texto = new JTextArea();
    private final JPanel resumo = new JPanel(new BorderLayout());
    private boolean ajustando;

    public RelatorioPanel(Navegador nav, InvestigacaoService service) {
        super();
        this.nav = nav;
        this.service = service;

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        direita.setOpaque(false);
        direita.add(Visual.rotulo("Caso:", Tema.TEXTO_SUAVE, Tema.FONTE_NEGRITO));
        comboCaso.setPreferredSize(new Dimension(220, 34));
        direita.add(comboCaso);
        add(cabecalho("Relatório Final", direita), BorderLayout.NORTH);

        texto.setEditable(false);
        texto.setOpaque(false);
        texto.setLineWrap(true);
        texto.setWrapStyleWord(true);
        texto.setForeground(new Color(0x22, 0x22, 0x22));
        texto.setFont(new Font("Serif", Font.PLAIN, 14));
        texto.setBorder(BorderFactory.createEmptyBorder(0, 28, 0, 28));
        papel.add(Visual.rolagemPapel(texto), BorderLayout.CENTER);

        resumo.setOpaque(false);
        resumo.setPreferredSize(new Dimension(300, 0));

        JPanel centro = new JPanel(new BorderLayout(16, 0));
        centro.setOpaque(false);
        centro.add(papel, BorderLayout.CENTER);
        centro.add(resumo, BorderLayout.EAST);
        add(centro, BorderLayout.CENTER);

        comboCaso.addActionListener(e -> { if (!ajustando) montar(); });
    }

    @Override
    public void atualizar() {
        ajustando = true;
        comboCaso.removeAllItems();
        for (CasoCriminal c : service.listarCasos()) comboCaso.addItem(c);
        if (nav.getCasoAtual() != null) comboCaso.setSelectedItem(nav.getCasoAtual());
        ajustando = false;
        montar();
    }

    private void montar() {
        CasoCriminal c = (CasoCriminal) comboCaso.getSelectedItem();
        papel.setSolucionado(c != null && c.getStatus() == StatusCaso.SOLUCIONADO);
        texto.setText(c == null ? "Nenhum caso cadastrado." : c.gerarRelatorio().corpo());
        texto.setCaretPosition(0);

        resumo.removeAll();
        if (c != null) {
            CardPanel card = new CardPanel(new BorderLayout(0, 12));
            card.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
            card.add(Visual.rotulo("Resumo do Caso", Tema.TEXTO, Tema.FONTE_SUBTITULO), BorderLayout.NORTH);

            JPanel meio = new JPanel();
            meio.setOpaque(false);
            meio.setLayout(new BoxLayout(meio, BoxLayout.Y_AXIS));
            Capa capa = new Capa(c.getTema());
            capa.setPreferredSize(new Dimension(100, 120));
            capa.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
            capa.setAlignmentX(LEFT_ALIGNMENT);
            meio.add(capa);
            meio.add(Box.createVerticalStrut(14));
            String prova = c.getEvidencias().stream().filter(Evidencia::isAnalisada)
                    .map(Evidencia::getDescricao).findFirst()
                    .orElse(c.getEvidencias().isEmpty() ? "-" : c.getEvidencias().get(0).getDescricao());
            boolean ok = c.getStatus() == StatusCaso.SOLUCIONADO;
            meio.add(linha("Suspeito", c.getCulpado() == null ? "-" : c.getCulpado().getNome()));
            meio.add(linha("Prova principal", prova));
            meio.add(linha("Conclusão", ok ? "Culpa comprovada" : "Em investigação"));
            card.add(meio, BorderLayout.CENTER);

            BotaoJogo gerar = new BotaoJogo("Gerar Relatório");
            gerar.addActionListener(e -> salvar(c));
            card.add(gerar, BorderLayout.SOUTH);
            resumo.add(card, BorderLayout.NORTH);
        }
        resumo.revalidate();
        resumo.repaint();
    }

    private JComponent linha(String chave, String valor) {
        JLabel l = Visual.rotulo("<html><span style='color:#9AA4B8'>" + chave + ":</span><br><b>"
                + valor.replace("<", "&lt;") + "</b></html>", Tema.TEXTO, Tema.FONTE);
        l.setAlignmentX(LEFT_ALIGNMENT);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        return l;
    }

    private void salvar(CasoCriminal c) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("relatorio-caso-" + c.getIdCaso() + ".txt"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                c.gerarRelatorio().salvarArquivo(fc.getSelectedFile().toPath());
                Visual.info(this, "Relatório salvo com sucesso.");
            } catch (IOException ex) {
                Visual.erro(this, "Não foi possível salvar o relatório.");
            }
        }
    }

    /** Papel bege com cabeçalho do distintivo e carimbo "CASO SOLUCIONADO". */
    private static class Papel extends JPanel {
        private boolean solucionado;

        Papel() {
            super(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(112, 0, 22, 0));
        }

        void setSolucionado(boolean s) { solucionado = s; repaint(); }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            int w = getWidth(), h = getHeight();
            g.setColor(new Color(0, 0, 0, 90));
            g.fillRoundRect(5, 6, w - 8, h - 8, 10, 10);
            g.setColor(new Color(0xF3, 0xEC, 0xDD));
            g.fillRoundRect(0, 0, w - 6, h - 6, 10, 10);

            Distintivo d = new Distintivo(64, 74);
            d.setSize(64, 74);
            Graphics2D gd = (Graphics2D) g.create(w / 2 - 150, 18, 64, 74);
            d.paint(gd);
            gd.dispose();
            g.setColor(new Color(0x22, 0x22, 0x22));
            g.setFont(new Font("SansSerif", Font.BOLD, 20));
            g.drawString("POLÍCIA", w / 2 - 70, 44);
            g.setFont(new Font("SansSerif", Font.BOLD, 15));
            g.drawString("RELATÓRIO FINAL", w / 2 - 70, 66);
            g.drawString("DE INVESTIGAÇÃO", w / 2 - 70, 86);
            g.setColor(new Color(0, 0, 0, 60));
            g.drawLine(24, 104, w - 30, 104);
            g.dispose();
        }

        @Override
        protected void paintChildren(Graphics g0) {
            super.paintChildren(g0);
            if (!solucionado) return;
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            int w = getWidth(), h = getHeight();
            AffineTransform at = g.getTransform();
            g.rotate(-0.22, w - 150, h - 90);
            Color c = new Color(0xC6, 0x28, 0x28, 215);
            g.setColor(c);
            g.setStroke(new BasicStroke(4f));
            g.drawRoundRect(w - 270, h - 135, 220, 80, 8, 8);
            g.setFont(new Font("SansSerif", Font.BOLD, 24));
            FontMetrics fm = g.getFontMetrics();
            String a = "CASO", b = "SOLUCIONADO";
            g.drawString(a, w - 160 - fm.stringWidth(a) / 2, h - 100);
            g.drawString(b, w - 160 - fm.stringWidth(b) / 2, h - 70);
            g.setTransform(at);
            g.dispose();
        }
    }
}
