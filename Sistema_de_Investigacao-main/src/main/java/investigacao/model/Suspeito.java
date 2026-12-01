package investigacao.model;

public class Suspeito extends Pessoa {
    private String alibi;
    private String profissao;
    private String relacoes;
    private String motivo;
    private final java.util.List<Pergunta> perguntas = new java.util.ArrayList<>();
    private final java.util.Map<String, Reacao> reacoes = new java.util.HashMap<>();

    public Suspeito(String nome, String documento, String telefone,
                    String alibi, String profissao, String relacoes, String motivo) {
        super(nome, documento, telefone);
        this.alibi = alibi;
        this.profissao = profissao;
        this.relacoes = relacoes;
        this.motivo = motivo;
    }

    public String getAlibi() { return alibi; }
    public String getProfissao() { return profissao; }
    public String getRelacoes() { return relacoes; }
    public String getMotivo() { return motivo; }

    /** Adiciona uma pergunta do interrogatório (encadeável). */
    public Suspeito pergunta(String texto, String resposta, String revela) {
        perguntas.add(new Pergunta(texto, resposta, revela));
        return this;
    }

    /** Define a reação a uma evidência (encadeável). */
    public Suspeito reacao(String codigoEvidencia, String fala, String revela, boolean contradicao) {
        reacoes.put(codigoEvidencia, new Reacao(fala, revela, contradicao));
        return this;
    }

    public java.util.List<Pergunta> getPerguntas() { return java.util.Collections.unmodifiableList(perguntas); }
    public Reacao getReacao(String codigoEvidencia) { return reacoes.get(codigoEvidencia); }

    @Override
    public String getTipoPessoa() { return "Suspeito"; }
}
