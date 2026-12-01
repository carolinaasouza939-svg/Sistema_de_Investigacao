package investigacao.service;

import investigacao.exception.ValidacaoException;
import investigacao.model.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Regras do jogo: explorar, interrogar, apresentar evidências, pedir dica e acusar. */
public class JogoService {

    private void validarEmAndamento(CasoCriminal caso) {
        if (!caso.isJogavel()) throw new ValidacaoException("Este caso não é um caso jogável.");
        if (caso.getPartida().isEncerrada()) throw new ValidacaoException("Este caso já foi encerrado.");
    }

    /** Toda ação que consome tempo passa por aqui. */
    private void gastarAcao(CasoCriminal caso) {
        caso.getPartida().gastarAcao();
        if (caso.getStatus() == StatusCaso.ABERTO) caso.setStatus(StatusCaso.EM_ANDAMENTO);
    }

    private LocalDate dataDepoimento(CasoCriminal caso) {
        return caso.getDataCrime() == null ? LocalDate.now() : caso.getDataCrime().plusDays(1);
    }

    private List<Evidencia> revelar(CasoCriminal caso, String codigo) {
        List<Evidencia> r = new ArrayList<>();
        Evidencia e = caso.revelar(codigo);
        if (e != null) r.add(e);
        return r;
    }

    public Resultado explorar(CasoCriminal caso, Cenario cenario) {
        if (cenario.isExplorado()) {
            return new Resultado("Narrador", "Você já vasculhou " + cenario.getNome()
                    + " e não há mais nada de novo ali.");
        }
        validarEmAndamento(caso);
        if (cenario.getRequisito() != null && !caso.possui(cenario.getRequisito())) {
            throw new ValidacaoException(cenario.getMotivoBloqueio());
        }
        gastarAcao(caso);
        cenario.marcarExplorado();
        List<Evidencia> novas = new ArrayList<>();
        for (String codigo : cenario.getEvidencias()) {
            Evidencia e = caso.revelar(codigo);
            if (e != null) novas.add(e);
        }
        String texto;
        if (novas.isEmpty()) {
            texto = "Você examinou " + cenario.getNome() + ", mas não encontrou nada de útil.";
        } else {
            StringBuilder sb = new StringBuilder("Você examinou " + cenario.getNome() + " e encontrou: ");
            for (int i = 0; i < novas.size(); i++) {
                if (i > 0) sb.append("; ");
                sb.append(novas.get(i).getDescricao());
            }
            sb.append(". Veja os detalhes no Caderno.");
            texto = sb.toString();
        }
        return new Resultado("Narrador", texto, novas, false);
    }

    public Resultado interrogar(CasoCriminal caso, Suspeito suspeito, Pergunta pergunta) {
        if (pergunta.isFeita()) { // reler a resposta é de graça
            return new Resultado(suspeito.getNome(), pergunta.getResposta());
        }
        validarEmAndamento(caso);
        gastarAcao(caso);
        pergunta.marcarFeita();
        caso.adicionarDepoimento(new Depoimento(suspeito,
                "Pergunta: " + pergunta.getTexto() + "\nResposta: " + pergunta.getResposta(),
                dataDepoimento(caso)));
        return new Resultado(suspeito.getNome(), pergunta.getResposta(),
                revelar(caso, pergunta.getRevela()), false);
    }

    public Resultado apresentar(CasoCriminal caso, Suspeito suspeito, Evidencia evidencia) {
        Reacao r = suspeito.getReacao(evidencia.getCodigo());
        if (r != null && r.isUsada()) { // rever a reação é de graça
            return new Resultado(suspeito.getNome(), r.getFala(), new ArrayList<>(), r.isContradicao());
        }
        validarEmAndamento(caso);
        gastarAcao(caso);
        if (r == null) {
            return new Resultado(suspeito.getNome(), "Isso? Não tenho nada a dizer sobre isso, detetive.");
        }
        r.marcarUsada();
        Depoimento d = new Depoimento(suspeito,
                "Diante de \"" + evidencia.getDescricao() + "\": " + r.getFala(), dataDepoimento(caso));
        if (r.isContradicao()) d.marcarContradicao();
        caso.adicionarDepoimento(d);
        return new Resultado(suspeito.getNome(), r.getFala(), revelar(caso, r.getRevela()), r.isContradicao());
    }

    /** Dá uma pista sobre o próximo passo (custa 1 ação). */
    public String dica(CasoCriminal caso) {
        validarEmAndamento(caso);
        for (Evidencia e : caso.getOcultas()) {
            if (e.isDecisiva()) {
                gastarAcao(caso);
                return "Dica: " + (e.getDica() == null ? "revise os cenários e os suspeitos." : e.getDica());
            }
        }
        return "Você já tem todas as provas decisivas. Hora de acusar o culpado!";
    }

    public Veredito acusar(CasoCriminal caso, Suspeito culpado, String motivo, String metodo,
                           Collection<Evidencia> provas) {
        validarEmAndamento(caso);
        if (!caso.provasReunidas()) {
            throw new ValidacaoException("Reúna todas as provas decisivas antes de acusar ("
                    + caso.decisivasEncontradas() + "/" + caso.decisivasTotais() + ").");
        }
        if (culpado == null || motivo == null || metodo == null) {
            throw new ValidacaoException("Escolha o culpado, o motivo e o método.");
        }
        if (provas == null || provas.isEmpty()) {
            throw new ValidacaoException("Selecione ao menos uma prova que sustente a acusação.");
        }

        Solucao s = caso.getSolucao();
        Partida p = caso.getPartida();
        boolean culpadoOk = culpado.getNome().equals(s.getCulpado());
        boolean motivoOk = motivo.equals(s.getMotivoCorreto());
        boolean metodoOk = metodo.equals(s.getMetodoCorreto());

        Set<String> escolhidas = new HashSet<>();
        for (Evidencia e : provas) escolhidas.add(e.getCodigo());
        Set<String> chave = new HashSet<>();
        for (Evidencia e : caso.getEvidencias()) if (e.isDecisiva()) chave.add(e.getCodigo());
        boolean provasOk = escolhidas.equals(chave);

        int acertos = (culpadoOk ? 1 : 0) + (motivoOk ? 1 : 0) + (metodoOk ? 1 : 0) + (provasOk ? 1 : 0);
        int acoes = p.getAcoesUsadas();

        if (acertos == 4) {
            int cred = p.getCredibilidade();
            int estrelas = 1 + (acoes <= s.getAcoesPar() ? 1 : 0) + (cred == Partida.CREDIBILIDADE_MAXIMA ? 1 : 0);
            int pontos = 500 + cred * 150 + Math.max(0, s.getAcoesPar() - acoes) * 40
                    + (caso.getOcultas().isEmpty() ? 100 : 0);
            p.resolver(estrelas, pontos);
            caso.definirDesfecho(culpado, s.getExplicacao());
            return new Veredito(true, false, 4, 4, "Caso encerrado!", s.getExplicacao(),
                    estrelas, pontos, cred, acoes, s.getAcoesPar());
        }

        p.perderCredibilidade();
        boolean arquivado = p.getEstado() == EstadoPartida.ARQUIVADO;
        if (arquivado) caso.setStatus(StatusCaso.ARQUIVADO);

        String msg;
        if (arquivado) {
            msg = "O juiz perdeu a paciência: sem credibilidade, o caso foi arquivado.";
        } else if (acertos == 3) {
            msg = "Quase lá! Três pontos da sua acusação estão certos, mas algo ainda não fecha.";
            if (!provasOk && culpadoOk && motivoOk && metodoOk) {
                msg += " Dica: nem toda evidência sustenta a acusação; escolha só as que realmente importam.";
            }
        } else if (acertos == 2) {
            msg = "Seu raciocínio tem falhas importantes. Reveja as provas e os depoimentos.";
        } else {
            msg = "A acusação não se sustenta. O juiz rejeitou o pedido.";
        }
        return new Veredito(false, arquivado, acertos, 4, msg, null, 0, 0,
                p.getCredibilidade(), acoes, s.getAcoesPar());
    }
}
