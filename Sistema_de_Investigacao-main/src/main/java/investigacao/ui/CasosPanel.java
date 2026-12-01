package investigacao.ui;

import investigacao.model.CasoCriminal;
import investigacao.model.StatusCaso;
import investigacao.service.InvestigacaoService;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Todos os casos em cartões, com busca por título e filtro por status. */
public class CasosPanel extends PainelBase {
    private final Navegador nav;
    private final InvestigacaoService service;
    private final JTextField busca = Visual.campo(22);
    private final JComboBox<Object> filtro;
    private final JPanel grade = new JPanel(new GridLayout(0, 3, 14, 14));

    public CasosPanel(Navegador nav, InvestigacaoService service) {
        super();
        this.nav = nav;
        this.service = service;

        List<Object> opcoes = new ArrayList<>();
        opcoes.add("Todos os status");
        for (StatusCaso s : StatusCaso.values()) opcoes.add(s);
        filtro = Visual.combo(opcoes);

        BotaoJogo novo = new BotaoJogo("+  Novo Caso");
        novo.addActionListener(e -> nav.novoCaso());

        JPanel topo = new JPanel(new BorderLayout(0, 12));
        topo.setOpaque(false);
        topo.add(cabecalho("Casos", novo), BorderLayout.NORTH);
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filtros.setOpaque(false);
        filtros.add(Visual.rotulo("Buscar:", Tema.TEXTO_SUAVE, Tema.FONTE_NEGRITO));
        filtros.add(busca);
        filtros.add(filtro);
        topo.add(filtros, BorderLayout.CENTER);
        add(topo, BorderLayout.NORTH);

        grade.setOpaque(false);
        JPanel envolve = new JPanel(new BorderLayout());
        envolve.setOpaque(false);
        envolve.add(grade, BorderLayout.NORTH);
        add(Visual.rolagem(envolve), BorderLayout.CENTER);

        busca.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { atualizar(); }
            public void removeUpdate(DocumentEvent e) { atualizar(); }
            public void changedUpdate(DocumentEvent e) { atualizar(); }
        });
        filtro.addActionListener(e -> atualizar());
    }

    @Override
    public void atualizar() {
        grade.removeAll();
        List<CasoCriminal> base = busca.getText().isBlank()
                ? service.listarCasos() : service.buscar(busca.getText().trim());
        Object f = filtro.getSelectedItem();
        int n = 0;
        for (CasoCriminal c : base) {
            if (f instanceof StatusCaso s && c.getStatus() != s) continue;
            grade.add(new CasoCard(c, service.estaBloqueado(c), () -> nav.abrirCaso(c)));
            n++;
        }
        int vazios = n == 0 ? 3 : (3 - n % 3) % 3;
        for (int i = 0; i < vazios; i++) {
            JPanel vazio = new JPanel();
            vazio.setOpaque(false);
            grade.add(vazio);
        }
        grade.revalidate();
        grade.repaint();
    }
}
