package investigacao.model;

import java.time.LocalDate;

public class EvidenciaDigital extends Evidencia {
    private String arquivo;

    public EvidenciaDigital(String descricao, String localEncontrada, LocalDate dataColeta, String arquivo) {
        super(descricao, localEncontrada, dataColeta);
        this.arquivo = arquivo;
    }

    public String getArquivo() { return arquivo; }

    @Override
    public String getTipo() { return "Digital"; }

    @Override
    public String analisar() {
        return "Análise forense (" + arquivo + "): " + laudoOuDescricao();
    }
}
