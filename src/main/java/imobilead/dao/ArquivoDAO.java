package imobilead.dao;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class ArquivoDAO {

    public String salvar(java.io.File origem, String pasta) throws IOException {
        Path diretorio = Paths.get(pasta);
        Files.createDirectories(diretorio);

        String nomeUnico = System.currentTimeMillis() + "_" + origem.getName();
        Path destino = diretorio.resolve(nomeUnico);
        Files.copy(origem.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);

        return destino.toString();
    }

    public void copiar(String caminho, java.io.File destino) throws IOException {
        Path origemPath = Paths.get(caminho);
        Path destinoPath = destino.toPath();

        if (destinoPath.getParent() != null) {
            Files.createDirectories(destinoPath.getParent());
        }

        Files.copy(origemPath, destinoPath, StandardCopyOption.REPLACE_EXISTING);
    }

    public boolean apagar(String caminho) throws IOException {
        if (caminho == null || caminho.isBlank()) {
            return false;
        }
        return Files.deleteIfExists(Paths.get(caminho));
    }
}