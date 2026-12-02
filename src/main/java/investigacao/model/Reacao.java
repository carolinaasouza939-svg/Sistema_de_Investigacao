package investigacao.model;

import java.io.Serializable;

/** Reação de um suspeito ao ser confrontado com uma evidência. */
public class Reacao implements Serializable {
    private final String fala;
    private final String revela;
    private final boolean contradicao;
    private boolean usada;

    public Reacao(String fala, String revela, boolean contradicao) {
        this.fala = fala;
        this.revela = revela;
        this.contradicao = contradicao;
    }

    public String getFala() { return fala; }
    public String getRevela() { return revela; }
    public boolean isContradicao() { return contradicao; }
    public boolean isUsada() { return usada; }
    public void marcarUsada() { this.usada = true; }
}
