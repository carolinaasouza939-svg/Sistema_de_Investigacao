package investigacao.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Local que o jogador pode vasculhar. Pode ficar trancado até que uma evidência seja encontrada. */
public class Cenario implements Serializable {
    private final String codigo;
    private final String nome;
    private final String descricao;
    private final String requisito;       // código da evidência necessária (ou null)
    private final String motivoBloqueio;
    private final List<String> evidencias = new ArrayList<>();
    private boolean explorado;

    public Cenario(String codigo, String nome, String descricao,
                   String requisito, String motivoBloqueio, String... codigosEvidencias) {
        this.codigo = codigo;
        this.nome = nome;
        this.descricao = descricao;
        this.requisito = requisito;
        this.motivoBloqueio = motivoBloqueio;
        this.evidencias.addAll(Arrays.asList(codigosEvidencias));
    }

    public String getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public String getRequisito() { return requisito; }
    public String getMotivoBloqueio() { return motivoBloqueio; }
    public List<String> getEvidencias() { return Collections.unmodifiableList(evidencias); }
    public boolean isExplorado() { return explorado; }
    public void marcarExplorado() { this.explorado = true; }

    @Override
    public String toString() { return nome; }
}
