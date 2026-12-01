package investigacao.ui;

import investigacao.model.Partida;

/** Pequenos utilitários de texto para o painel de status do jogo. */
public final class Hud {
    private Hud() { }

    /** Corações coloridos (cheios em vermelho, perdidos em cinza). */
    public static String coracoes(int atual) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Partida.CREDIBILIDADE_MAXIMA; i++) {
            sb.append("<span style='color:").append(i < atual ? "#D32F2F" : "#3A4260").append("'>♥</span>");
        }
        return sb.toString();
    }
}
