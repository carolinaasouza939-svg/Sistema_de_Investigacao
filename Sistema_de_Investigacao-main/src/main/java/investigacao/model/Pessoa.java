package investigacao.model;

import investigacao.util.Validador;

import java.io.Serializable;

/** Classe abstrata base para Investigador e Suspeito. */
public abstract class Pessoa implements Serializable {
    private String nome;
    private String documento;
    private String telefone;

    protected Pessoa(String nome, String documento, String telefone) {
        setNome(nome);
        this.documento = documento;
        this.telefone = telefone;
    }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = Validador.obrigatorio(nome, "Nome"); }
    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    /** Polimorfismo: cada subclasse informa seu tipo. */
    public abstract String getTipoPessoa();

    public String exibirInformacoes() {
        return getTipoPessoa() + ": " + nome;
    }

    @Override
    public String toString() { return nome; }
}
