package investigacao.model;

import java.io.Serializable;

/** Estado do jogo em um caso: ações gastas, credibilidade, resultado. */
public class Partida implements Serializable {
    public static final int CREDIBILIDADE_MAXIMA = 3;

    private int acoesUsadas;
    private int credibilidade = CREDIBILIDADE_MAXIMA;
    private EstadoPartida estado = EstadoPartida.EM_ANDAMENTO;
    private int estrelas;
    private int pontos;
    private boolean briefingVisto;

    public int getAcoesUsadas() { return acoesUsadas; }
    public int getCredibilidade() { return credibilidade; }
    public EstadoPartida getEstado() { return estado; }
    public int getEstrelas() { return estrelas; }
    public int getPontos() { return pontos; }
    public boolean isBriefingVisto() { return briefingVisto; }
    public void setBriefingVisto(boolean visto) { this.briefingVisto = visto; }
    public boolean isEncerrada() { return estado != EstadoPartida.EM_ANDAMENTO; }

    public void gastarAcao() { acoesUsadas++; }

    public void perderCredibilidade() {
        if (credibilidade > 0) credibilidade--;
        if (credibilidade == 0) estado = EstadoPartida.ARQUIVADO;
    }

    public void resolver(int estrelas, int pontos) {
        this.estrelas = estrelas;
        this.pontos = pontos;
        this.estado = EstadoPartida.RESOLVIDO;
    }
}
