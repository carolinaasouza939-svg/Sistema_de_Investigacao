package investigacao.model;

/** Patente do jogador, conforme o total de estrelas conquistadas. */
public enum Patente {
    NOVATO(0, "Novato"),
    INVESTIGADOR(1, "Investigador"),
    DETETIVE(4, "Detetive"),
    INSPETOR(7, "Inspetor"),
    MESTRE(9, "Mestre Detetive");

    private final int minimoEstrelas;
    private final String rotulo;

    Patente(int minimoEstrelas, String rotulo) {
        this.minimoEstrelas = minimoEstrelas;
        this.rotulo = rotulo;
    }

    public int getMinimoEstrelas() { return minimoEstrelas; }

    public static Patente de(int estrelas) {
        Patente r = NOVATO;
        for (Patente p : values()) if (estrelas >= p.minimoEstrelas) r = p;
        return r;
    }

    /** Próxima patente, ou null se já é a máxima. */
    public Patente proxima() {
        int i = ordinal() + 1;
        return i < values().length ? values()[i] : null;
    }

    @Override
    public String toString() { return rotulo; }
}
