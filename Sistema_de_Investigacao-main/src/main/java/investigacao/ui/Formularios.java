package investigacao.ui;

import investigacao.exception.ValidacaoException;
import investigacao.model.*;
import investigacao.service.InvestigacaoService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.function.Consumer;

/** Diálogos de cadastro usados pelas telas. */
public final class Formularios {
    private Formularios() { }

    public static void novoCaso(Window dono, InvestigacaoService service, Consumer<CasoCriminal> aposSalvar) {
        Formulario f = new Formulario(dono, "Novo Caso");
        JTextField titulo = Visual.campo(26);
        JTextArea descricao = Visual.area(3, 26);
        JTextField local = Visual.campo(26);
        JTextField data = Visual.campo(26);
        data.setText(LocalDate.now().format(Visual.FORMATO_DATA));
        JComboBox<Dificuldade> dificuldade = Visual.combo(Dificuldade.values());
        JTextField investigador = Visual.campo(26);
        f.campo("Título *", titulo);
        f.campo("Descrição", Visual.areaRolagem(descricao));
        f.campo("Local", local);
        f.campo("Data (dd/MM/aaaa)", data);
        f.campo("Dificuldade", dificuldade);
        f.campo("Investigador", investigador);
        f.acaoSalvar(() -> {
            LocalDate d = LocalDate.parse(data.getText().trim(), Visual.FORMATO_DATA);
            CasoCriminal c = service.cadastrarCaso(titulo.getText(), descricao.getText(), local.getText(),
                    d, (Dificuldade) dificuldade.getSelectedItem());
            if (!investigador.getText().isBlank()) {
                c.setInvestigador(new Investigador(investigador.getText(), "", "", "", ""));
            }
            aposSalvar.accept(c);
        });
        f.exibir();
    }

    public static void novoSuspeito(Window dono, InvestigacaoService service, CasoCriminal caso, Runnable aposSalvar) {
        Formulario f = new Formulario(dono, "Novo Suspeito");
        JTextField nome = Visual.campo(26);
        JTextField profissao = Visual.campo(26);
        JTextField alibi = Visual.campo(26);
        JTextField motivo = Visual.campo(26);
        JTextField relacoes = Visual.campo(26);
        f.campo("Nome *", nome);
        f.campo("Ocupação", profissao);
        f.campo("Álibi", alibi);
        f.campo("Possível motivo", motivo);
        f.campo("Relações", relacoes);
        f.acaoSalvar(() -> {
            Suspeito s = new Suspeito(nome.getText(), "", "", alibi.getText(), profissao.getText(),
                    relacoes.getText(), motivo.getText());
            service.associarSuspeito(caso, s);
            aposSalvar.run();
        });
        f.exibir();
    }

    public static void novoDepoimento(Window dono, InvestigacaoService service, CasoCriminal caso, Runnable aposSalvar) {
        Formulario f = new Formulario(dono, "Novo Depoimento");
        JComboBox<Suspeito> entrevistado = Visual.combo(caso.getSuspeitos());
        JTextField data = Visual.campo(26);
        data.setText(LocalDate.now().format(Visual.FORMATO_DATA));
        JTextArea conteudo = Visual.area(5, 26);
        f.campo("Entrevistado *", entrevistado);
        f.campo("Data (dd/MM/aaaa)", data);
        f.campo("Conteúdo *", Visual.areaRolagem(conteudo));
        f.acaoSalvar(() -> {
            if (entrevistado.getSelectedItem() == null) {
                throw new ValidacaoException("Cadastre um suspeito antes de registrar um depoimento.");
            }
            LocalDate d = LocalDate.parse(data.getText().trim(), Visual.FORMATO_DATA);
            service.registrarDepoimento(caso,
                    new Depoimento((Pessoa) entrevistado.getSelectedItem(), conteudo.getText(), d));
            aposSalvar.run();
        });
        f.exibir();
    }

    public static void concluir(Window dono, InvestigacaoService service, CasoCriminal caso, Runnable aposSalvar) {
        Formulario f = new Formulario(dono, "Encerrar caso");
        JComboBox<Suspeito> culpado = Visual.combo(caso.getSuspeitos());
        JTextArea justificativa = Visual.area(5, 26);
        f.campo("Culpado *", culpado);
        f.campo("Justificativa *", Visual.areaRolagem(justificativa));
        f.acaoSalvar(() -> {
            service.concluirCaso(caso, (Suspeito) culpado.getSelectedItem(), justificativa.getText());
            aposSalvar.run();
        });
        f.exibir();
    }
}
