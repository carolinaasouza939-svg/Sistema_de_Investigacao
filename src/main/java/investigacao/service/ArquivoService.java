package investigacao.service;

import investigacao.exception.PersistenciaException;
import investigacao.model.CasoCriminal;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Salva e carrega os casos em arquivo local (RF07).
 * Implementação inicial com serialização Java.
 * TODO: se o grupo preferir, trocar por CSV/texto mantendo as mesmas assinaturas.
 */
public class ArquivoService {
    public static final Path ARQUIVO_PADRAO = Path.of("data", "jogo.dat");

    public void salvar(List<CasoCriminal> casos, Path destino) throws PersistenciaException {
        try {
            if (destino.getParent() != null) Files.createDirectories(destino.getParent());
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(destino.toFile()))) {
                out.writeObject(new ArrayList<>(casos));
            }
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível salvar os dados.", e);
        }
    }

    @SuppressWarnings("unchecked")
    public List<CasoCriminal> carregar(Path origem) throws PersistenciaException {
        if (!Files.exists(origem)) return new ArrayList<>();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(origem.toFile()))) {
            List<CasoCriminal> casos = (List<CasoCriminal>) in.readObject();
            int maior = casos.stream().mapToInt(CasoCriminal::getIdCaso).max().orElse(0);
            CasoCriminal.ajustarContador(maior + 1);
            int maiorEv = casos.stream().flatMap(c -> c.getEvidencias().stream())
                    .mapToInt(investigacao.model.Evidencia::getIdEvidencia).max().orElse(0);
            investigacao.model.Evidencia.ajustarContador(maiorEv + 1);
            int maiorDep = casos.stream().flatMap(c -> c.getDepoimentos().stream())
                    .mapToInt(investigacao.model.Depoimento::getIdDepoimento).max().orElse(0);
            investigacao.model.Depoimento.ajustarContador(maiorDep + 1);
            return casos;
        } catch (IOException | ClassNotFoundException e) {
            throw new PersistenciaException("Não foi possível carregar os dados.", e);
        }
    }
}
