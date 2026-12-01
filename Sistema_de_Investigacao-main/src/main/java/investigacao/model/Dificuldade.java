package investigacao.model;

public enum Dificuldade {
    FACIL("Fácil"),
    MEDIA("Média"),
    DIFICIL("Difícil");

    private final String rotulo;

    Dificuldade(String rotulo) { this.rotulo = rotulo; }

    @Override
    public String toString() { return rotulo; }
}
