package investigacao;

import investigacao.exception.PersistenciaException;
import investigacao.service.ArquivoService;
import investigacao.service.DadosDemonstrativos;
import investigacao.service.InvestigacaoService;
import investigacao.ui.MainFrame;
import investigacao.ui.Tema;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        InvestigacaoService service = new InvestigacaoService();
        ArquivoService arquivos = new ArquivoService();

        try {
            service.definirCasos(arquivos.carregar(ArquivoService.ARQUIVO_PADRAO));
        } catch (PersistenciaException e) {
            System.err.println(e.getMessage());
        }
        // garante que os casos prontos existam (inclusive se o arquivo salvo for antigo ou vazio)
        DadosDemonstrativos.carregar(service);

        SwingUtilities.invokeLater(() -> {
            Tema.aplicar();
            new MainFrame(service, arquivos).setVisible(true);
        });
    }
}
