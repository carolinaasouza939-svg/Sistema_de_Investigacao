package investigacao.model;

import investigacao.exception.ValidacaoException;
import investigacao.util.Validador;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CasoCriminal implements Serializable {
    private static int proximoId = 1; // contador de casos (static)

    private final int idCaso;
    private String titulo;
    private String descricao;
    private String local;
    private LocalDate dataCrime;
    private StatusCaso status = StatusCaso.ABERTO;
    private Dificuldade dificuldade;
    private Investigador investigador;
    private String hipotese;
    private String justificativa;
    private Suspeito culpado;

    private final List<Suspeito> suspeitos = new ArrayList<>();
    private final List<Evidencia> evidencias = new ArrayList<>();
    private final List<Depoimento> depoimentos = new ArrayList<>();

    // --- jogo ---
    private String codigoCatalogo;
    private int tema;
    private Solucao solucao;
    private Partida partida = new Partida();
    private final List<Cenario> cenarios = new ArrayList<>();
    private final List<Evidencia> ocultas = new ArrayList<>();

    public CasoCriminal(String titulo, String descricao, String local,
                        LocalDate dataCrime, Dificuldade dificuldade) {
        this.titulo = Validador.obrigatorio(titulo, "Título");
        this.idCaso = proximoId++;
        this.tema = Math.floorMod(idCaso - 1, 3);
        this.descricao = descricao;
        this.local = local;
        this.dataCrime = dataCrime;
        this.dificuldade = dificuldade;
    }

    // --- Regras de associação (RF02, RF03, RF04) ---
    public void adicionarSuspeito(Suspeito s) {
        if (s == null) throw new ValidacaoException("Suspeito inválido.");
        suspeitos.add(s);
    }

    public void adicionarEvidencia(Evidencia e) {
        if (e == null) throw new ValidacaoException("Evidência inválida.");
        evidencias.add(e);
    }

    public void adicionarDepoimento(Depoimento d) {
        if (d == null) throw new ValidacaoException("Depoimento inválido.");
        depoimentos.add(d);
    }

    // --- Hipótese e encerramento (RF06) ---
    public void registrarHipotese(String hipotese) {
        this.hipotese = Validador.obrigatorio(hipotese, "Hipótese");
        if (status == StatusCaso.ABERTO) status = StatusCaso.EM_ANDAMENTO;
    }

    public void finalizarCaso(Suspeito culpado, String justificativa) {
        if (status == StatusCaso.SOLUCIONADO) throw new ValidacaoException("O caso já foi solucionado.");
        if (culpado == null || !suspeitos.contains(culpado)) {
            throw new ValidacaoException("Selecione um suspeito vinculado ao caso.");
        }
        this.justificativa = Validador.obrigatorio(justificativa, "Justificativa");
        this.culpado = culpado;
        this.status = StatusCaso.SOLUCIONADO;
    }

    public Relatorio gerarRelatorio() { return new Relatorio(this); }

    // --- Jogo ---
    public boolean isJogavel() { return solucao != null; }
    public void adicionarCenario(Cenario c) { cenarios.add(c); }
    public void adicionarOculta(Evidencia e) { ocultas.add(e); }

    /** Move uma evidência oculta para a lista de descobertas. */
    public Evidencia revelar(String codigo) {
        if (codigo == null) return null;
        for (java.util.Iterator<Evidencia> it = ocultas.iterator(); it.hasNext(); ) {
            Evidencia e = it.next();
            if (codigo.equals(e.getCodigo())) {
                it.remove();
                e.setNova(true);
                evidencias.add(e);
                return e;
            }
        }
        return null;
    }

    public boolean possui(String codigo) {
        for (Evidencia e : evidencias) if (codigo.equals(e.getCodigo())) return true;
        return false;
    }

    public Cenario buscarCenario(String codigo) {
        for (Cenario c : cenarios) if (c.getCodigo().equals(codigo)) return c;
        return null;
    }

    public Suspeito buscarSuspeito(String nome) {
        for (Suspeito s : suspeitos) if (s.getNome().equals(nome)) return s;
        return null;
    }

    public Evidencia buscarEvidencia(String codigo) {
        for (Evidencia e : evidencias) if (codigo.equals(e.getCodigo())) return e;
        return null;
    }

    public int decisivasEncontradas() {
        int n = 0;
        for (Evidencia e : evidencias) if (e.isDecisiva()) n++;
        return n;
    }

    public int decisivasTotais() {
        int n = decisivasEncontradas();
        for (Evidencia e : ocultas) if (e.isDecisiva()) n++;
        return n;
    }

    public int totalEvidencias() { return evidencias.size() + ocultas.size(); }

    public boolean provasReunidas() {
        return isJogavel() && decisivasEncontradas() == decisivasTotais();
    }

    public void definirDesfecho(Suspeito culpado, String justificativa) {
        this.culpado = culpado;
        this.justificativa = justificativa;
        this.status = StatusCaso.SOLUCIONADO;
    }

    // --- Getters / setters ---
    public int getIdCaso() { return idCaso; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = Validador.obrigatorio(titulo, "Título"); }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getLocal() { return local; }
    public void setLocal(String local) { this.local = local; }
    public LocalDate getDataCrime() { return dataCrime; }
    public void setDataCrime(LocalDate dataCrime) { this.dataCrime = dataCrime; }
    public StatusCaso getStatus() { return status; }
    public void setStatus(StatusCaso status) { this.status = status; }
    public Dificuldade getDificuldade() { return dificuldade; }
    public Investigador getInvestigador() { return investigador; }
    public void setInvestigador(Investigador investigador) { this.investigador = investigador; }
    public String getHipotese() { return hipotese; }
    public String getJustificativa() { return justificativa; }
    public Suspeito getCulpado() { return culpado; }
    public List<Suspeito> getSuspeitos() { return Collections.unmodifiableList(suspeitos); }
    public List<Evidencia> getEvidencias() { return Collections.unmodifiableList(evidencias); }
    public List<Depoimento> getDepoimentos() { return Collections.unmodifiableList(depoimentos); }

    public String getCodigoCatalogo() { return codigoCatalogo; }
    public void setCodigoCatalogo(String codigoCatalogo) { this.codigoCatalogo = codigoCatalogo; }
    public int getTema() { return tema; }
    public void setTema(int tema) { this.tema = Math.floorMod(tema, 3); }
    public Solucao getSolucao() { return solucao; }
    public void setSolucao(Solucao solucao) { this.solucao = solucao; }
    public Partida getPartida() { return partida; }
    public List<Cenario> getCenarios() { return Collections.unmodifiableList(cenarios); }
    public List<Evidencia> getOcultas() { return Collections.unmodifiableList(ocultas); }

    public static void ajustarContador(int proximo) { proximoId = Math.max(proximoId, proximo); }

    @Override
    public String toString() { return titulo; }
}
