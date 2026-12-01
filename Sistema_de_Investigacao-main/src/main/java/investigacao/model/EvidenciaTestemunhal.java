package investigacao.model;

import java.time.LocalDate;

public class EvidenciaTestemunhal extends Evidencia {
    private String testemunha;

    public EvidenciaTestemunhal(String descricao, String localEncontrada, LocalDate dataColeta, String testemunha) {
        super(descricao, localEncontrada, dataColeta);
        this.testemunha = testemunha;
    }

    public String getTestemunha() { return testemunha; }

    @Override
    public String getTipo() { return "Testemunhal"; }

    @Override
    public String analisar() {
        return "Análise do relato de " + testemunha + ": " + laudoOuDescricao();
    }
}
