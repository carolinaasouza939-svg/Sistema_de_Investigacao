package investigacao.model;

import investigacao.util.Validador;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class Evidencia implements Serializable {
    private static int proximoId = 1; // atributo de classe (static)

    private final int idEvidencia;
    private String descricao;
    private String localEncontrada;
    private LocalDate dataColeta;
    private boolean analisada;

    // --- dados de jogo ---
    private String codigo;
    private String detalhe;
    private String laudo;
    private String dica;
    private boolean decisiva;
    private boolean nova;

    protected Evidencia(String descricao, String localEncontrada, LocalDate dataColeta) {
        this.descricao = Validador.obrigatorio(descricao, "Descrição da evidência");
        this.idEvidencia = proximoId++;
        this.localEncontrada = localEncontrada;
        this.dataColeta = dataColeta;
    }

    public int getIdEvidencia() { return idEvidencia; }
    public String getDescricao() { return descricao; }
    public String getLocalEncontrada() { return localEncontrada; }
    public LocalDate getDataColeta() { return dataColeta; }
    public boolean isAnalisada() { return analisada; }

    public void marcarComoAnalisada() { this.analisada = true; }
    public void setAnalisada(boolean analisada) { this.analisada = analisada; }
    public void setDescricao(String descricao) {
        this.descricao = Validador.obrigatorio(descricao, "Descrição da evidência");
    }
    public void setLocalEncontrada(String localEncontrada) { this.localEncontrada = localEncontrada; }

    /** Preenche os dados de jogo (usado pelo catálogo de casos). */
    public Evidencia dados(String codigo, String detalhe, String laudo, String dica, boolean decisiva) {
        this.codigo = codigo;
        this.detalhe = detalhe;
        this.laudo = laudo;
        this.dica = dica;
        this.decisiva = decisiva;
        return this;
    }

    public String getCodigo() { return codigo; }
    public String getDetalhe() { return detalhe; }
    public String getLaudo() { return laudo; }
    public String getDica() { return dica; }
    public boolean isDecisiva() { return decisiva; }
    public boolean isNova() { return nova; }
    public void setNova(boolean nova) { this.nova = nova; }

    protected String laudoOuDescricao() {
        return laudo == null || laudo.isBlank() ? descricao : laudo;
    }

    public abstract String getTipo();
    public abstract String analisar();

    /** Usado ao recarregar dados para não repetir ids. */
    public static void ajustarContador(int proximo) { proximoId = Math.max(proximoId, proximo); }

    @Override
    public String toString() { return descricao + " (" + getTipo() + ")"; }
}
