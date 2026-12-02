package investigacao.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Gabarito de um caso jogável. */
public class Solucao implements Serializable {
    private final String culpado;
    private final String motivoCorreto;
    private final String metodoCorreto;
    private final List<String> motivos;
    private final List<String> metodos;
    private final String explicacao;
    private final int acoesPar;

    public Solucao(String culpado, String motivoCorreto, String metodoCorreto,
                   String[] motivos, String[] metodos, String explicacao, int acoesPar) {
        this.culpado = culpado;
        this.motivoCorreto = motivoCorreto;
        this.metodoCorreto = metodoCorreto;
        this.motivos = new ArrayList<>(Arrays.asList(motivos));
        this.metodos = new ArrayList<>(Arrays.asList(metodos));
        this.explicacao = explicacao;
        this.acoesPar = acoesPar;
    }

    public String getCulpado() { return culpado; }
    public String getMotivoCorreto() { return motivoCorreto; }
    public String getMetodoCorreto() { return metodoCorreto; }
    public List<String> getMotivos() { return Collections.unmodifiableList(motivos); }
    public List<String> getMetodos() { return Collections.unmodifiableList(metodos); }
    public String getExplicacao() { return explicacao; }
    public int getAcoesPar() { return acoesPar; }
}
