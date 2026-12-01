package investigacao.util;

import investigacao.exception.ValidacaoException;

/** Validações reutilizáveis (campos obrigatórios etc.). */
public final class Validador {
    private Validador() { }

    public static String obrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacaoException("O campo \"" + campo + "\" é obrigatório.");
        }
        return valor.trim();
    }
}
