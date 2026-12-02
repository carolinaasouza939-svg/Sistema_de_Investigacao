package investigacao.exception;

/** Lançada em falhas de leitura/escrita de arquivos (RF07). */
public class PersistenciaException extends Exception {
    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
