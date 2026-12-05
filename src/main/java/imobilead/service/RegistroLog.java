package imobilead.service;

import imobilead.model.Usuario;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;

public class RegistroLog {

    private static final Path ARQUIVO_LOG = Paths.get("log.txt");
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void registrar(String acao) {
        Usuario usuario = Sessao.getUsuarioLogado();
        String nomeUsuario = (usuario != null) ? usuario.getNome() : "SISTEMA";
        String linha = LocalDateTime.now().format(FORMATO) + " | " + nomeUsuario + " | " + acao;

        try {
            Files.write(
                    ARQUIVO_LOG,
                    Collections.singletonList(linha),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.err.println("Falha ao registrar log: " + e.getMessage());
        }
    }
}