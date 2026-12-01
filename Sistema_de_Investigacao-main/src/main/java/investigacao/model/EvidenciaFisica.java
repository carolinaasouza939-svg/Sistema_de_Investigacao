package investigacao.model;

import java.time.LocalDate;

public class EvidenciaFisica extends Evidencia {
    private String tipoMaterial;

    public EvidenciaFisica(String descricao, String localEncontrada, LocalDate dataColeta, String tipoMaterial) {
        super(descricao, localEncontrada, dataColeta);
        this.tipoMaterial = tipoMaterial;
    }

    public String getTipoMaterial() { return tipoMaterial; }

    @Override
    public String getTipo() { return "Física"; }

    @Override
    public String analisar() {
        return "Laudo pericial (" + tipoMaterial + "): " + laudoOuDescricao();
    }
}
