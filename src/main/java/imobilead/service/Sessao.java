package imobilead.service;

import imobilead.model.Usuario;

public class Sessao {
    private static Usuario usuarioLogado;

    public static Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public static void iniciar(Usuario u) {
        usuarioLogado = u;
    }

    public static void encerrar() {
        usuarioLogado = null;
    }
}