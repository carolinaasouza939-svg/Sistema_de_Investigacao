package investigacao.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/** Resumo textual de uma investigação. */
public class Relatorio {
    private static final java.time.format.DateTimeFormatter FORMATO =
            java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final CasoCriminal caso;
    private final LocalDate dataGeracao = LocalDate.now();

    public Relatorio(CasoCriminal caso) { this.caso = caso; }

    /** Texto completo (título + corpo), usado ao salvar em arquivo. */
    public String exibirRelatorio() {
        return "POLÍCIA — RELATÓRIO FINAL DE INVESTIGAÇÃO\n\n" + corpo();
    }

    /** Corpo do relatório, sem o título (a tela desenha o cabeçalho). */
    public String corpo() {
        StringBuilder sb = new StringBuilder();
        sb.append("Caso: ").append(caso.getTitulo()).append('\n');
        sb.append("Status: ").append(caso.getStatus()).append('\n');
        if (caso.getInvestigador() != null) {
            sb.append("Responsável: ").append(caso.getInvestigador().getNome()).append('\n');
        }
        if (caso.isJogavel()) {
            Partida p = caso.getPartida();
            sb.append("Ações: ").append(p.getAcoesUsadas()).append(" (par ").append(caso.getSolucao().getAcoesPar())
              .append(") · Credibilidade: ").append(p.getCredibilidade()).append("/")
              .append(Partida.CREDIBILIDADE_MAXIMA);
            if (p.getEstado() == EstadoPartida.RESOLVIDO) {
                sb.append(" · Estrelas: ").append(p.getEstrelas()).append(" · Pontos: ").append(p.getPontos());
            }
            sb.append('\n');
        }
        sb.append("Local: ").append(nv(caso.getLocal())).append('\n');
        sb.append("Data do crime: ").append(caso.getDataCrime() == null ? "-" : caso.getDataCrime().format(FORMATO)).append('\n');
        sb.append("Gerado em: ").append(dataGeracao.format(FORMATO)).append("\n\n");

        sb.append("Suspeitos:\n");
        if (caso.getSuspeitos().isEmpty()) sb.append("  (nenhum)\n");
        for (Suspeito s : caso.getSuspeitos()) {
            sb.append("  • ").append(s.getNome()).append(" — ").append(nv(s.getProfissao())).append('\n');
        }
        sb.append("\nEvidências:\n");
        if (caso.getEvidencias().isEmpty()) sb.append("  (nenhuma)\n");
        for (Evidencia e : caso.getEvidencias()) {
            sb.append("  • ").append(e.getDescricao()).append(" [").append(e.getTipo()).append("] — ")
              .append(e.analisar()).append('\n');
        }
        sb.append("\nDepoimentos:\n");
        if (caso.getDepoimentos().isEmpty()) sb.append("  (nenhum)\n");
        for (Depoimento d : caso.getDepoimentos()) {
            sb.append("  • ").append(d.exibirResumo()).append('\n');
        }
        if (caso.getHipotese() != null) {
            sb.append("\nHipótese: ").append(caso.getHipotese()).append('\n');
        }
        if (caso.getStatus() == StatusCaso.SOLUCIONADO && caso.getCulpado() != null) {
            sb.append("\nConclusão:\nApós análise das evidências e depoimentos, foi confirmado que ")
              .append(caso.getCulpado().getNome()).append(" é o responsável.\n");
            sb.append("Justificativa: ").append(caso.getJustificativa()).append('\n');
        }
        return sb.toString();
    }

    private static String nv(String s) { return s == null || s.isBlank() ? "-" : s; }

    public void salvarArquivo(Path destino) throws IOException {
        Files.writeString(destino, exibirRelatorio(), StandardCharsets.UTF_8);
    }

    // TODO (opcional): gerarPDF()
}
