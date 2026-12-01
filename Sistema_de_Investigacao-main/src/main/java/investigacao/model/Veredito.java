package investigacao.model;

/** Resultado de uma acusação. */
public class Veredito {
    private final boolean sucesso;
    private final boolean arquivado;
    private final int acertos;
    private final int total;
    private final String mensagem;
    private final String explicacao;
    private final int estrelas;
    private final int pontos;
    private final int credibilidade;
    private final int acoes;
    private final int par;

    public Veredito(boolean sucesso, boolean arquivado, int acertos, int total, String mensagem,
                    String explicacao, int estrelas, int pontos, int credibilidade, int acoes, int par) {
        this.sucesso = sucesso;
        this.arquivado = arquivado;
        this.acertos = acertos;
        this.total = total;
        this.mensagem = mensagem;
        this.explicacao = explicacao;
        this.estrelas = estrelas;
        this.pontos = pontos;
        this.credibilidade = credibilidade;
        this.acoes = acoes;
        this.par = par;
    }

    public boolean isSucesso() { return sucesso; }
    public boolean isArquivado() { return arquivado; }
    public int getAcertos() { return acertos; }
    public int getTotal() { return total; }
    public String getMensagem() { return mensagem; }
    public String getExplicacao() { return explicacao; }
    public int getEstrelas() { return estrelas; }
    public int getPontos() { return pontos; }
    public int getCredibilidade() { return credibilidade; }
    public int getAcoes() { return acoes; }
    public int getPar() { return par; }
}
