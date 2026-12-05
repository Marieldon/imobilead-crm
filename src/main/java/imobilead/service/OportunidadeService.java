package imobilead.service;

import imobilead.dao.OportunidadeDAO;
import imobilead.exception.RegraNegocioException;
import imobilead.model.Cliente;
import imobilead.model.Imovel;
import imobilead.model.Oportunidade;
import imobilead.model.StatusFunil;
import imobilead.model.Usuario;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class OportunidadeService {

    private final OportunidadeDAO oportunidadeDAO = new OportunidadeDAO();

    private Oportunidade buscarObrigatoria(int id) throws SQLException, RegraNegocioException {
        Oportunidade op = oportunidadeDAO.buscarPorId(id);
        if (op == null) {
            throw new RegraNegocioException("Oportunidade não encontrada.");
        }
        return op;
    }

    private void exigirAdmin(String acao) throws RegraNegocioException {
        Usuario logado = Sessao.getUsuarioLogado();
        if (logado == null || !"ADMIN".equals(logado.getPerfil())) {
            throw new RegraNegocioException("Apenas administradores podem " + acao + ".");
        }
    }

    public void criar(Cliente cliente, Imovel imovel, double valor, LocalDate data)
            throws SQLException, RegraNegocioException {
        if (cliente == null) {
            throw new RegraNegocioException("Escolha o cliente.");
        }
        if (imovel == null) {
            throw new RegraNegocioException("Escolha o imóvel.");
        }
        if (valor < 0) {
            throw new RegraNegocioException("O valor da proposta não pode ser negativo.");
        }
        if (data == null) {
            throw new RegraNegocioException("Informe a data prevista.");
        }
        if (data.isBefore(LocalDate.now())) {
            throw new RegraNegocioException("A data prevista não pode estar no passado.");
        }

        Oportunidade op = new Oportunidade(cliente, imovel, valor, data);
        oportunidadeDAO.inserir(op);
        RegistroLog.registrar("Criação da oportunidade #" + op.getId() + " (" + cliente.getNome() + ")");
    }

    public List<Oportunidade> listar() throws SQLException {
        List<Oportunidade> todas = oportunidadeDAO.listarTodos();
        Usuario logado = Sessao.getUsuarioLogado();
        if (logado != null && "CORRETOR".equals(logado.getPerfil())) {
            return todas.stream()
                    .filter(op -> op.getCliente() != null
                            && op.getCliente().getCorretorResponsavel() != null
                            && op.getCliente().getCorretorResponsavel().getId() == logado.getId())
                    .collect(Collectors.toList());
        }
        return todas;
    }

    public Oportunidade buscarPorId(int id) throws SQLException {
        return oportunidadeDAO.buscarPorId(id);
    }

    public void avancarEtapa(int id) throws SQLException, RegraNegocioException {
        Oportunidade op = buscarObrigatoria(id);
        StatusFunil anterior = op.getStatus();
        op.avancarFunil();
        oportunidadeDAO.atualizar(op);
        RegistroLog.registrar("Oportunidade #" + id + ": " + anterior + " -> " + op.getStatus());
    }

    public void registrarPerda(int id, String motivo) throws SQLException, RegraNegocioException {
        Oportunidade op = buscarObrigatoria(id);
        op.marcarComoPerdido(motivo);
        oportunidadeDAO.atualizar(op);
        RegistroLog.registrar("Oportunidade #" + id + " marcada como PERDIDA. Motivo: " + op.getJustificativaPerda());
    }

    public void alterarValor(int id, double valor) throws SQLException, RegraNegocioException {
        if (valor < 0) {
            throw new RegraNegocioException("O valor da proposta não pode ser negativo.");
        }

        Oportunidade op = buscarObrigatoria(id);
        if (op.getStatus() == StatusFunil.FECHADO_GANHO || op.getStatus() == StatusFunil.PERDIDO) {
            throw new RegraNegocioException("Não é possível alterar o valor de uma oportunidade encerrada.");
        }

        op.setValorProposta(valor);
        oportunidadeDAO.atualizar(op);
        RegistroLog.registrar("Alteração de valor da oportunidade #" + id + " para " + valor);
    }

    public void remover(int id) throws SQLException, RegraNegocioException {
        exigirAdmin("remover oportunidades");
        buscarObrigatoria(id);

        try {
            oportunidadeDAO.remover(id);
        } catch (SQLException e) {
            throw new RegraNegocioException("Não é possível remover: a oportunidade possui anexos. Remova os anexos antes.");
        }

        RegistroLog.registrar("Remoção da oportunidade #" + id);
    }
}