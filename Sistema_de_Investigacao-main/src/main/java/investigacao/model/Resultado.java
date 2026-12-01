package investigacao.model;

import java.util.ArrayList;
import java.util.List;

/** Resultado de uma ação do jogador (explorar, interrogar, apresentar). */
public class Resultado {
    private final String falante;
    private final String texto;
    private final List<Evidencia> reveladas;
    private final boolean contradicao;

    public Resultado(String falante, String texto) {
        this(falante, texto, new ArrayList<>(), false);
    }

    public Resultado(String falante, String texto, List<Evidencia> reveladas, boolean contradicao) {
        this.falante = falante;
        this.texto = texto;
        this.reveladas = reveladas;
        this.contradicao = contradicao;
    }

    public String getFalante() { return falante; }
    public String getTexto() { return texto; }
    public List<Evidencia> getReveladas() { return reveladas; }
    public boolean isContradicao() { return contradicao; }
}
