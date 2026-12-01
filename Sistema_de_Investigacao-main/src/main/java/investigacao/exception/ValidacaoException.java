package investigacao.exception;

/** Lançada quando um dado informado pelo usuário é inválido (RF08). */
public class ValidacaoException extends RuntimeException {
    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
