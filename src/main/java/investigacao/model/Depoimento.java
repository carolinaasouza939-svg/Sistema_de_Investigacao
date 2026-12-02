package investigacao.model;

import investigacao.exception.ValidacaoException;
import investigacao.util.Validador;

import java.io.Serializable;
import java.time.LocalDate;

public class Depoimento implements Serializable {
    private static int proximoId = 1;

    private final int idDepoimento;
    private Pessoa entrevistado;
    private String conteudo;
    private LocalDate data;
    private boolean contradicoes;

    public Depoimento(Pessoa entrevistado, String conteudo, LocalDate data) {
        if (entrevistado == null) {
            throw new ValidacaoException("O entrevistado é obrigatório.");
        }
        this.entrevistado = entrevistado;
        this.conteudo = Validador.obrigatorio(conteudo, "Conteúdo do depoimento");
        this.idDepoimento = proximoId++;
        this.data = data;
    }

    public int getIdDepoimento() { return idDepoimento; }
    public Pessoa getEntrevistado() { return entrevistado; }
    public String getConteudo() { return conteudo; }
    public LocalDate getData() { return data; }
    public boolean isContradicoes() { return contradicoes; }

    public void marcarContradicao() { this.contradicoes = true; }

    public String exibirResumo() {
        return entrevistado.getNome() + " (" + (data == null ? "-" : data.format(
                java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))) + ")" + (contradicoes ? " [divergente]" : "");
    }

    public static void ajustarContador(int proximo) { proximoId = Math.max(proximoId, proximo); }
}
