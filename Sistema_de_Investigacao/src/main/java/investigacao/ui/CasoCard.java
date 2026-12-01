package investigacao.ui;

import investigacao.model.CasoCriminal;
import investigacao.model.EstadoPartida;

import javax.swing.*;
import java.awt.*;

/** Cartão de caso: capa, status, estrelas, título e nível. */
public class CasoCard extends CardPanel {
    public CasoCard(CasoCriminal c, boolean bloqueado, Runnable aoAbrir) {
        super(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 16, 10));
        Capa capa = new Capa(c.getTema());
        capa.setPreferredSize(new Dimension(100, 92));
        capa.setBloqueado(bloqueado);
        add(capa, BorderLayout.NORTH);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        Color cs = Tema.corStatus(c.getStatus());
        JLabel status = new JLabel(c.getStatus().toString(), Visual.iconePonto(cs), SwingConstants.LEFT);
        status.setForeground(cs);
        status.setFont(Tema.FONTE_PEQUENA);
        JPanel linhaStatus = new JPanel(new BorderLayout());
        linhaStatus.setOpaque(false);
        linhaStatus.setAlignmentX(LEFT_ALIGNMENT);
        linhaStatus.add(status, BorderLayout.WEST);
        if (c.isJogavel() && c.getPartida().getEstado() == EstadoPartida.RESOLVIDO) {
            linhaStatus.add(Visual.rotulo(Visual.estrelas(c.getPartida().getEstrelas()), Tema.OURO,
                    Tema.sans(Font.BOLD, 14f)), BorderLayout.EAST);
        }

        JLabel titulo = Visual.rotulo(c.getTitulo(), Tema.OURO_CLARO, Tema.serif(Font.BOLD, 15f));
        titulo.setAlignmentX(LEFT_ALIGNMENT);
        String nivel = c.getDificuldade() == null ? "-" : c.getDificuldade().toString();
        String extra = c.isJogavel() ? "" : "  ·  Caso livre";
        JLabel dif = Visual.rotulo("Nível: " + nivel + extra, Tema.corDificuldade(c.getDificuldade()), Tema.FONTE_PEQUENA);
        dif.setAlignmentX(LEFT_ALIGNMENT);

        info.add(linhaStatus);
        info.add(Box.createVerticalStrut(4));
        info.add(titulo);
        info.add(Box.createVerticalStrut(3));
        info.add(dif);
        add(info, BorderLayout.CENTER);

        setInterativo(aoAbrir);
        setPreferredSize(new Dimension(200, 206));
    }
}
