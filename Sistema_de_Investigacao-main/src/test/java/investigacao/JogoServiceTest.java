package investigacao;

import investigacao.exception.ValidacaoException;
import investigacao.model.*;
import investigacao.service.CatalogoCasos;
import investigacao.service.InvestigacaoService;
import investigacao.service.JogoService;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JogoServiceTest {
    private final JogoService jogo = new JogoService();

    private CasoCriminal casoFacilComTodasAsProvas() {
        CasoCriminal c = CatalogoCasos.criar("desaparecimento");
        jogo.explorar(c, c.buscarCenario("coreto"));
        jogo.explorar(c, c.buscarCenario("portao"));
        jogo.explorar(c, c.buscarCenario("barraca"));
        Suspeito lucia = c.buscarSuspeito("Lúcia Prado");
        jogo.interrogar(c, lucia, lucia.getPerguntas().get(1));
        return c;
    }

    private List<Evidencia> decisivas(CasoCriminal c) {
        List<Evidencia> r = new ArrayList<>();
        for (Evidencia e : c.getEvidencias()) if (e.isDecisiva()) r.add(e);
        return r;
    }

    @Test
    void cenarioTrancadoExigeAPistaCerta() {
        CasoCriminal c = CatalogoCasos.criar("desaparecimento");
        assertThrows(ValidacaoException.class, () -> jogo.explorar(c, c.buscarCenario("barraca")));
        assertEquals(0, c.getPartida().getAcoesUsadas()); // tentativa bloqueada não gasta ação
    }

    @Test
    void naoPodeAcusarSemTodasAsProvasDecisivas() {
        CasoCriminal c = CatalogoCasos.criar("desaparecimento");
        Suspeito s = c.getSuspeitos().get(0);
        assertThrows(ValidacaoException.class,
                () -> jogo.acusar(c, s, "x", "y", new ArrayList<>(c.getEvidencias())));
    }

    @Test
    void acusacaoCorretaSolucionaOCaso() {
        CasoCriminal c = casoFacilComTodasAsProvas();
        assertTrue(c.provasReunidas());
        Solucao s = c.getSolucao();
        Veredito v = jogo.acusar(c, c.buscarSuspeito(s.getCulpado()), s.getMotivoCorreto(),
                s.getMetodoCorreto(), decisivas(c));
        assertTrue(v.isSucesso());
        assertEquals(StatusCaso.SOLUCIONADO, c.getStatus());
        assertEquals(3, v.getEstrelas()); // dentro do par e sem erros
    }

    @Test
    void acusacaoErradaCustaCredibilidadeETresErrosArquivam() {
        CasoCriminal c = casoFacilComTodasAsProvas();
        Solucao s = c.getSolucao();
        Suspeito inocente = c.buscarSuspeito("Marcos Lima");
        Veredito v = jogo.acusar(c, inocente, s.getMotivoCorreto(), s.getMetodoCorreto(), decisivas(c));
        assertFalse(v.isSucesso());
        assertEquals(3, v.getAcertos());
        assertEquals(2, c.getPartida().getCredibilidade());
        jogo.acusar(c, inocente, s.getMotivoCorreto(), s.getMetodoCorreto(), decisivas(c));
        v = jogo.acusar(c, inocente, s.getMotivoCorreto(), s.getMetodoCorreto(), decisivas(c));
        assertTrue(v.isArquivado());
        assertEquals(StatusCaso.ARQUIVADO, c.getStatus());
    }

    @Test
    void apresentarEvidenciaPodeGerarContradicao() {
        CasoCriminal c = casoFacilComTodasAsProvas();
        Suspeito bruno = c.buscarSuspeito("Bruno Teles");
        Resultado r = jogo.apresentar(c, bruno, c.buscarEvidencia("camera"));
        assertTrue(r.isContradicao());
        long marcados = c.getDepoimentos().stream().filter(Depoimento::isContradicoes).count();
        assertEquals(1, marcados);
    }

    @Test
    void casosDoCatalogoDesbloqueiamEmSequencia() {
        InvestigacaoService service = new InvestigacaoService();
        service.garantirCatalogo();
        List<CasoCriminal> casos = service.listarCasos();
        assertFalse(service.estaBloqueado(casos.get(0)));
        assertTrue(service.estaBloqueado(casos.get(1)));
        casos.get(0).definirDesfecho(casos.get(0).getSuspeitos().get(0), "ok");
        assertFalse(service.estaBloqueado(casos.get(1)));
    }
}
