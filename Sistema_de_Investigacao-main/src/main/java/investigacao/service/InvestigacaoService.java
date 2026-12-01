package investigacao.service;

import investigacao.exception.ValidacaoException;
import investigacao.model.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Coordena casos (do catálogo e livres), buscas, progresso e desbloqueios. */
public class InvestigacaoService {
    private final List<CasoCriminal> casos = new ArrayList<>();

    // ---------- modo livre ----------
    public CasoCriminal cadastrarCaso(String titulo, String descricao, String local,
                                      LocalDate data, Dificuldade dificuldade) {
        CasoCriminal caso = new CasoCriminal(titulo, descricao, local, data, dificuldade);
        casos.add(caso);
        return caso;
    }

    // Sobrecarga: versão simples do cadastro
    public CasoCriminal cadastrarCaso(String titulo) {
        return cadastrarCaso(titulo, "", "", LocalDate.now(), Dificuldade.FACIL);
    }

    public void associarSuspeito(CasoCriminal caso, Suspeito suspeito) { caso.adicionarSuspeito(suspeito); }
    public void adicionarEvidencia(CasoCriminal caso, Evidencia evidencia) { caso.adicionarEvidencia(evidencia); }
    public void registrarDepoimento(CasoCriminal caso, Depoimento depoimento) { caso.adicionarDepoimento(depoimento); }
    public void concluirCaso(CasoCriminal caso, Suspeito culpado, String justificativa) {
        caso.finalizarCaso(culpado, justificativa);
    }

    public List<CasoCriminal> listarCasos() { return new ArrayList<>(casos); }

    // Sobrecarga: busca por título ou por status
    public List<CasoCriminal> buscar(String trecho) {
        List<CasoCriminal> r = new ArrayList<>();
        for (CasoCriminal c : casos) {
            if (c.getTitulo().toLowerCase().contains(trecho.toLowerCase())) r.add(c);
        }
        return r;
    }

    public List<CasoCriminal> buscar(StatusCaso status) {
        List<CasoCriminal> r = new ArrayList<>();
        for (CasoCriminal c : casos) {
            if (c.getStatus() == status) r.add(c);
        }
        return r;
    }

    public long contar(StatusCaso status) { return buscar(status).size(); }

    /** Substitui os casos (usado ao carregar do arquivo). */
    public void definirCasos(List<CasoCriminal> carregados) {
        casos.clear();
        casos.addAll(carregados);
    }

    // ---------- catálogo e progresso ----------
    /** Garante que todos os casos do catálogo existam (os do catálogo vêm primeiro, em ordem). */
    public void garantirCatalogo() {
        for (String codigo : CatalogoCasos.CODIGOS) {
            boolean existe = false;
            for (CasoCriminal c : casos) if (codigo.equals(c.getCodigoCatalogo())) existe = true;
            if (!existe) casos.add(CatalogoCasos.criar(codigo));
        }
        casos.sort((a, b) -> Integer.compare(posicao(a), posicao(b)));
    }

    private int posicao(CasoCriminal c) {
        int i = CatalogoCasos.indice(c.getCodigoCatalogo());
        return i < 0 ? 1000 : i;
    }

    /** Um caso do catálogo só abre depois de resolver o anterior. */
    public boolean estaBloqueado(CasoCriminal caso) {
        int i = CatalogoCasos.indice(caso.getCodigoCatalogo());
        if (i <= 0) return false;
        CasoCriminal anterior = buscarPorCodigo(CatalogoCasos.CODIGOS[i - 1]);
        return anterior != null && anterior.getStatus() != StatusCaso.SOLUCIONADO;
    }

    public String tituloAnterior(CasoCriminal caso) {
        int i = CatalogoCasos.indice(caso.getCodigoCatalogo());
        if (i <= 0) return "";
        CasoCriminal anterior = buscarPorCodigo(CatalogoCasos.CODIGOS[i - 1]);
        return anterior == null ? "" : anterior.getTitulo();
    }

    public CasoCriminal buscarPorCodigo(String codigo) {
        for (CasoCriminal c : casos) if (codigo.equals(c.getCodigoCatalogo())) return c;
        return null;
    }

    /** Primeiro caso jogável ainda não resolvido e desbloqueado (ou o primeiro da lista). */
    public CasoCriminal proximoCaso() {
        for (CasoCriminal c : casos) {
            if (c.isJogavel() && !estaBloqueado(c) && c.getStatus() != StatusCaso.SOLUCIONADO) return c;
        }
        for (CasoCriminal c : casos) if (c.isJogavel()) return c;
        return null;
    }

    public int totalEstrelas() {
        int n = 0;
        for (CasoCriminal c : casos) {
            if (c.isJogavel() && c.getPartida().getEstado() == EstadoPartida.RESOLVIDO) n += c.getPartida().getEstrelas();
        }
        return n;
    }

    public int totalPontos() {
        int n = 0;
        for (CasoCriminal c : casos) {
            if (c.isJogavel() && c.getPartida().getEstado() == EstadoPartida.RESOLVIDO) n += c.getPartida().getPontos();
        }
        return n;
    }

    public int estrelasMaximas() {
        int n = 0;
        for (CasoCriminal c : casos) if (c.isJogavel()) n += 3;
        return n;
    }

    public Patente patente() { return Patente.de(totalEstrelas()); }

    /** Recria um caso do catálogo do zero (tentar de novo). */
    public CasoCriminal reiniciarCaso(CasoCriminal caso) {
        String codigo = caso.getCodigoCatalogo();
        if (codigo == null) throw new ValidacaoException("Apenas casos do catálogo podem ser reiniciados.");
        CasoCriminal novo = CatalogoCasos.criar(codigo);
        int i = casos.indexOf(caso);
        if (i >= 0) casos.set(i, novo); else casos.add(novo);
        return novo;
    }

    public void reiniciarProgresso() {
        for (CasoCriminal c : listarCasos()) {
            if (c.getCodigoCatalogo() != null) reiniciarCaso(c);
        }
    }
}
