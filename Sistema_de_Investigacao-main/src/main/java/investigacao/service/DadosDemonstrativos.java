package investigacao.service;

/** Carrega os casos prontos do jogo. */
public final class DadosDemonstrativos {
    private DadosDemonstrativos() { }

    public static void carregar(InvestigacaoService service) {
        service.garantirCatalogo();
    }
}
