package investigacao.model;

public class Investigador extends Pessoa {
    private String matricula;
    private String especialidade;

    public Investigador(String nome, String documento, String telefone,
                        String matricula, String especialidade) {
        super(nome, documento, telefone);
        this.matricula = matricula;
        this.especialidade = especialidade;
    }

    public String getMatricula() { return matricula; }
    public String getEspecialidade() { return especialidade; }

    @Override
    public String getTipoPessoa() { return "Investigador"; }

    public void analisarCaso(CasoCriminal caso) {
        // TODO: regra de análise (por enquanto apenas marca o caso como EM_ANDAMENTO)
        caso.setStatus(StatusCaso.EM_ANDAMENTO);
    }
}
