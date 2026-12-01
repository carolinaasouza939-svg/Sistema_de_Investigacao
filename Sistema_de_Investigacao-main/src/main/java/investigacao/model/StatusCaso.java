package investigacao.model;

public enum StatusCaso {
    ABERTO("Aberto"),
    EM_ANDAMENTO("Em andamento"),
    SOLUCIONADO("Solucionado"),
    ARQUIVADO("Arquivado");

    private final String rotulo;

    StatusCaso(String rotulo) { this.rotulo = rotulo; }

    @Override
    public String toString() { return rotulo; }
}
