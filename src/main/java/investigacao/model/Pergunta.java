package investigacao.model;

import java.io.Serializable;

/** Pergunta que o jogador pode fazer a um suspeito. */
public class Pergunta implements Serializable {
    private final String texto;
    private final String resposta;
    private final String revela; // código de evidência revelada (ou null)
    private boolean feita;

    public Pergunta(String texto, String resposta, String revela) {
        this.texto = texto;
        this.resposta = resposta;
        this.revela = revela;
    }

    public String getTexto() { return texto; }
    public String getResposta() { return resposta; }
    public String getRevela() { return revela; }
    public boolean isFeita() { return feita; }
    public void marcarFeita() { this.feita = true; }
}
