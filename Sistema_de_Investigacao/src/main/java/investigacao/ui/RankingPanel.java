package investigacao.ui;

import investigacao.model.CasoCriminal;
import investigacao.model.EstadoPartida;
import investigacao.model.Partida;
import investigacao.model.Patente;
import investigacao.service.InvestigacaoService;

import javax.swing.*;
import java.awt.*;

/** Patente, estrelas e desempenho em cada caso. */
public class RankingPanel extends PainelBase {
    private final InvestigacaoService service;
    private final JPanel conteudo = new JPanel();

    public RankingPanel(Navegador nav, InvestigacaoService service) {
        super();
        this.service = service;
        BotaoJogo reiniciar = new BotaoJogo("Reiniciar progresso", false);
        reiniciar.addActionListener(e -> {
            int r = JOptionPane.showConfirmDialog(this,
                    "Isso apaga estrelas e pontos de todos os casos. Continuar?", "Reiniciar progresso",
                    JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) {
                service.reiniciarProgresso();
                nav.salvar();
                atualizar();
            }
        });
        add(cabecalho("Ranking do Detetive", reiniciar), BorderLayout.NORTH);
        conteudo.setOpaque(false);
        conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));
        JPanel envolve = new JPanel(new BorderLayout());
        envolve.setOpaque(false);
        envolve.add(conteudo, BorderLayout.NORTH);
        add(Visual.rolagem(envolve), BorderLayout.CENTER);
    }

    @Override
    public void atualizar() {
        conteudo.removeAll();

        CardPanel topo = new CardPanel(new BorderLayout(20, 0));
        topo.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        topo.setAlignmentX(LEFT_ALIGNMENT);
        topo.add(new Distintivo(120, 140), BorderLayout.WEST);
        JPanel txt = new JPanel();
        txt.setOpaque(false);
        txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
        Patente p = service.patente();
        txt.add(Tema.sobretitulo("Patente atual"));
        txt.add(Visual.rotulo(p.toString(), Tema.OURO_CLARO, Tema.serif(Font.BOLD, 32f)));
        txt.add(Box.createVerticalStrut(6));
        txt.add(Visual.rotulo("★ " + service.totalEstrelas() + " de " + service.estrelasMaximas()
                + " estrelas   ·   " + service.totalPontos() + " pontos", Tema.OURO, Tema.FONTE_SUBTITULO));
        txt.add(Box.createVerticalStrut(10));
        Patente prox = p.proxima();
        Barra barra = new Barra(Tema.OURO, 320);
        barra.setAlignmentX(LEFT_ALIGNMENT);
        if (prox == null) {
            txt.add(Visual.rotulo("Você alcançou a patente máxima!", Tema.VERDE, Tema.FONTE_NEGRITO));
            barra.setValores(1, 1);
        } else {
            txt.add(Visual.rotulo("Próxima patente: " + prox + " (" + prox.getMinimoEstrelas() + " estrelas)",
                    Tema.TEXTO_SUAVE, Tema.FONTE));
            barra.setValores(service.totalEstrelas() - p.getMinimoEstrelas(),
                    prox.getMinimoEstrelas() - p.getMinimoEstrelas());
        }
        txt.add(Box.createVerticalStrut(4));
        txt.add(barra);
        topo.add(txt, BorderLayout.CENTER);
        conteudo.add(topo);
        conteudo.add(Box.createVerticalStrut(16));

        JLabel titulo = Visual.rotulo("Desempenho por caso", Tema.TEXTO, Tema.FONTE_SUBTITULO);
        titulo.setAlignmentX(LEFT_ALIGNMENT);
        conteudo.add(titulo);
        conteudo.add(Box.createVerticalStrut(10));

        for (CasoCriminal c : service.listarCasos()) {
            if (!c.isJogavel()) continue;
            Partida pa = c.getPartida();
            Color cor;
            String glifo;
            String sub;
            if (pa.getEstado() == EstadoPartida.RESOLVIDO) {
                cor = new Color(0x2E, 0x8B, 0x57);
                glifo = "✔";
                sub = Visual.estrelas(pa.getEstrelas()) + "   ·   " + pa.getPontos() + " pontos   ·   "
                        + pa.getAcoesUsadas() + " ações (par " + c.getSolucao().getAcoesPar() + ")";
            } else if (pa.getEstado() == EstadoPartida.ARQUIVADO) {
                cor = new Color(0x8E, 0x1B, 0x24);
                glifo = "✖";
                sub = "Arquivado: tente novamente";
            } else if (service.estaBloqueado(c)) {
                cor = new Color(0x5A, 0x6B, 0x8C);
                glifo = "?";
                sub = "Bloqueado: resolva \"" + service.tituloAnterior(c) + "\"";
            } else {
                cor = Tema.AZUL;
                glifo = "▶";
                sub = pa.getAcoesUsadas() == 0 ? "Não iniciado" : "Em andamento · " + pa.getAcoesUsadas() + " ações";
            }
            ItemLista item = new ItemLista(new Avatar(glifo, cor, 38), c.getTitulo() + "  (" + c.getDificuldade() + ")", sub);
            item.setAlignmentX(LEFT_ALIGNMENT);
            conteudo.add(item);
            conteudo.add(Box.createVerticalStrut(8));
        }
        conteudo.revalidate();
        conteudo.repaint();
    }
}
