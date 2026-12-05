package imobilead.service;

import imobilead.dao.ArquivoDAO;
import imobilead.dao.ClienteDAO;
import imobilead.exception.RegraNegocioException;
import imobilead.model.Cliente;
import imobilead.model.Usuario;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class ClienteService {

    private static final Pattern PADRAO_TELEFONE = Pattern.compile("^\\(?\\d{2}\\)?\\s?9?\\d{4}-?\\d{4}$");
    private static final Pattern PADRAO_EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final long TAMANHO_MAXIMO_FOTO_BYTES = 5L * 1024 * 1024;
    private static final Set<String> EXTENSOES_FOTO = Set.of("jpg", "jpeg", "png");

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ArquivoDAO arquivoDAO = new ArquivoDAO();

    public void cadastrar(Cliente cliente) throws SQLException, RegraNegocioException {
        validarCliente(cliente);
        clienteDAO.inserir(cliente);
        RegistroLog.registrar("Cadastro do cliente " + cliente.getNome() + " (#" + cliente.getId() + ")");
    }

    public void atualizar(Cliente cliente) throws SQLException, RegraNegocioException {
        validarCliente(cliente);
        if (cliente.getId() <= 0 || clienteDAO.buscarPorId(cliente.getId()) == null) {
            throw new RegraNegocioException("Cliente não encontrado.");
        }
        clienteDAO.atualizar(cliente);
        RegistroLog.registrar("Atualização do cliente " + cliente.getNome() + " (#" + cliente.getId() + ")");
    }

    public void remover(int id) throws SQLException, RegraNegocioException {
        exigirAdmin("remover clientes");

        Cliente cliente = clienteDAO.buscarPorId(id);
        if (cliente == null) {
            throw new RegraNegocioException("Cliente não encontrado.");
        }

        String nome = cliente.getNome();

        try {
            clienteDAO.remover(id);
        } catch (SQLException e) {
            throw new RegraNegocioException("Não é possível remover: o cliente possui oportunidades ou anexos vinculados.");
        }

        RegistroLog.registrar("Remoção do cliente " + nome + " (#" + id + ")");
    }

    public List<Cliente> listar() throws SQLException {
        Usuario logado = Sessao.getUsuarioLogado();
        List<Cliente> todos = clienteDAO.listarTodos();
        if (logado != null && "CORRETOR".equals(logado.getPerfil())) {
            return todos.stream()
                    .filter(c -> c.getCorretorResponsavel() != null && c.getCorretorResponsavel().getId() == logado.getId())
                    .collect(Collectors.toList());
        }
        return todos;
    }

    public Cliente buscarPorId(int id) throws SQLException {
        return clienteDAO.buscarPorId(id);
    }

    public void definirFoto(int idCliente, File arquivo) throws SQLException, RegraNegocioException {
        Cliente cliente = clienteDAO.buscarPorId(idCliente);
        if (cliente == null) {
            throw new RegraNegocioException("Cliente não encontrado.");
        }

        validarFoto(arquivo);

        try {
            String caminhoSalvo = arquivoDAO.salvar(arquivo, "fotos");
            cliente.setCaminhoFoto(caminhoSalvo);
            clienteDAO.atualizar(cliente);
            RegistroLog.registrar("Atualização de foto do cliente " + cliente.getNome() + " (#" + idCliente + ")");
        } catch (IOException e) {
            throw new RegraNegocioException("Erro ao salvar foto no disco: " + e.getMessage());
        }
    }

    private void exigirAdmin(String acao) throws RegraNegocioException {
        Usuario logado = Sessao.getUsuarioLogado();
        if (logado == null || !"ADMIN".equals(logado.getPerfil())) {
            throw new RegraNegocioException("Apenas administradores podem " + acao + ".");
        }
    }

    private void validarCliente(Cliente cliente) throws RegraNegocioException {
        if (cliente == null) {
            throw new RegraNegocioException("Dados do cliente são obrigatórios.");
        }
        if (cliente.getNome() == null || cliente.getNome().isBlank()) {
            throw new RegraNegocioException("Nome é obrigatório.");
        }
        if (cliente.getTelefone() == null || !PADRAO_TELEFONE.matcher(cliente.getTelefone().trim()).matches()) {
            throw new RegraNegocioException("Telefone inválido.");
        }
        if (cliente.getEmail() == null || !PADRAO_EMAIL.matcher(cliente.getEmail().trim()).matches()) {
            throw new RegraNegocioException("E-mail inválido.");
        }
        if (cliente.getOrcamentoMaximo() < 0) {
            throw new RegraNegocioException("Orçamento máximo não pode ser negativo.");
        }
        if (cliente.getCorretorResponsavel() == null) {
            throw new RegraNegocioException("Escolha o corretor responsável.");
        }
        if (!"CORRETOR".equals(cliente.getCorretorResponsavel().getPerfil())) {
            throw new RegraNegocioException("O responsável pelo cliente precisa ser um corretor.");
        }
    }

    private void validarFoto(File arquivo) throws RegraNegocioException {
        if (arquivo == null || !arquivo.exists() || !arquivo.isFile()) {
            throw new RegraNegocioException("Selecione uma imagem válida.");
        }
        if (arquivo.length() > TAMANHO_MAXIMO_FOTO_BYTES) {
            throw new RegraNegocioException("A imagem excede o tamanho máximo de 5 MB.");
        }
        String nome = arquivo.getName();
        int idx = nome.lastIndexOf('.');
        String ext = (idx >= 0 && idx < nome.length() - 1) ? nome.substring(idx + 1).toLowerCase(Locale.ROOT) : "";
        if (!EXTENSOES_FOTO.contains(ext)) {
            throw new RegraNegocioException("Formato de foto inválido. Use JPG, JPEG ou PNG.");
        }
    }
}