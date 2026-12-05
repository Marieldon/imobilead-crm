package imobilead.service;

import imobilead.dao.UsuarioDAO;
import imobilead.exception.RegraNegocioException;
import imobilead.model.Administrador;
import imobilead.model.Usuario;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

public class UsuarioService {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    private static String gerarHash(String senha) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(senha.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo SHA-256 indisponível.", e);
        }
    }

    private void exigirAdmin(String acao) throws RegraNegocioException {
        Usuario logado = Sessao.getUsuarioLogado();
        if (logado == null || !"ADMIN".equals(logado.getPerfil())) {
            throw new RegraNegocioException("Apenas administradores podem " + acao + ".");
        }
    }

    public Usuario autenticar(String cpf, String senha) throws SQLException, RegraNegocioException {
        if (cpf == null || cpf.isBlank() || senha == null || senha.isBlank()) {
            throw new RegraNegocioException("Informe CPF e senha.");
        }

        Usuario u = usuarioDAO.buscarPorCpf(cpf.trim());
        if (u == null) {
            return null;
        }

        if (!gerarHash(senha).equals(u.getSenhaHash())) {
            return null;
        }

        Sessao.iniciar(u);
        RegistroLog.registrar("Login");
        return u;
    }

    public void logout() {
        if (Sessao.getUsuarioLogado() != null) {
            RegistroLog.registrar("Logout");
        }
        Sessao.encerrar();
    }

    public void cadastrar(Usuario usuario, String senha) throws SQLException, RegraNegocioException {
        if (Sessao.getUsuarioLogado() != null) {
            exigirAdmin("cadastrar usuários");
        }

        if (usuario == null || usuario.getNome() == null || usuario.getNome().isBlank()) {
            throw new RegraNegocioException("Nome é obrigatório.");
        }

        String cpf = usuario.getCpf();
        if (cpf == null || !cpf.matches("\\d{11}")) {
            throw new RegraNegocioException("CPF deve ter 11 números.");
        }

        if (senha == null || senha.length() < 6) {
            throw new RegraNegocioException("A senha deve ter pelo menos 6 caracteres.");
        }

        if (usuarioDAO.buscarPorCpf(cpf) != null) {
            throw new RegraNegocioException("Já existe um usuário com este CPF.");
        }

        usuario.setSenhaHash(gerarHash(senha));
        usuarioDAO.inserir(usuario);
        RegistroLog.registrar("Cadastro do usuário " + usuario.getNome() + " (" + usuario.getPerfil() + ")");
    }

    public List<Usuario> listar() throws SQLException {
        return usuarioDAO.listarTodos();
    }

    public List<Usuario> listarCorretores() throws SQLException {
        return listar().stream()
                .filter(u -> "CORRETOR".equals(u.getPerfil()))
                .collect(Collectors.toList());
    }

    public void remover(int id) throws SQLException, RegraNegocioException {
        exigirAdmin("remover usuários");

        if (id == Sessao.getUsuarioLogado().getId()) {
            throw new RegraNegocioException("Você não pode remover o próprio usuário.");
        }

        Usuario alvo = usuarioDAO.buscarPorId(id);
        if (alvo == null) {
            throw new RegraNegocioException("Usuário não encontrado.");
        }

        String nome = alvo.getNome();

        try {
            usuarioDAO.remover(id);
        } catch (SQLException e) {
            throw new RegraNegocioException("Não é possível remover: o corretor é responsável por clientes. Transfira os clientes antes.");
        }

        RegistroLog.registrar("Remoção do usuário " + nome);
    }

    public void garantirAdminInicial() throws SQLException, RegraNegocioException {
        if (usuarioDAO.listarTodos().isEmpty()) {
            cadastrar(new Administrador(0, "Administrador", "00000000000", null, "Diretoria"), "admin123");
        }
    }
}