package investigacao;

import investigacao.exception.ValidacaoException;
import investigacao.model.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CasoCriminalTest {
    private CasoCriminal novoCaso() {
        return new CasoCriminal("Caso teste", "desc", "local", LocalDate.now(), Dificuldade.FACIL);
    }

    @Test
    void tituloObrigatorio() {
        assertThrows(ValidacaoException.class,
                () -> new CasoCriminal(" ", "d", "l", LocalDate.now(), Dificuldade.FACIL));
    }

    @Test
    void finalizarExigeSuspeitoDoCasoEJustificativa() {
        CasoCriminal caso = novoCaso();
        Suspeito s = new Suspeito("João", "", "", "", "", "", "");
        assertThrows(ValidacaoException.class, () -> caso.finalizarCaso(s, "x"));
        caso.adicionarSuspeito(s);
        assertThrows(ValidacaoException.class, () -> caso.finalizarCaso(s, " "));
        caso.finalizarCaso(s, "Provas suficientes");
        assertEquals(StatusCaso.SOLUCIONADO, caso.getStatus());
    }

    @Test
    void polimorfismoDeEvidencias() {
        Evidencia f = new EvidenciaFisica("Chave", "Corredor", LocalDate.now(), "Metal");
        Evidencia d = new EvidenciaDigital("Log", "Sala", LocalDate.now(), "log.txt");
        assertNotEquals(f.analisar(), d.analisar());
    }
}
