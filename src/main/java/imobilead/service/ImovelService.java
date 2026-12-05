package imobilead.service;

import imobilead.dao.ImovelDAO;
import imobilead.exception.RegraNegocioException;
import imobilead.model.Imovel;

import java.sql.SQLException;
import java.util.List;

public class ImovelService {

    private final ImovelDAO imovelDAO = new ImovelDAO();

    public void cadastrar(Imovel imovel) throws SQLException, RegraNegocioException {
        validarImovel(imovel);
        imovelDAO.inserir(imovel);
        RegistroLog.registrar("Cadastro do imóvel #" + imovel.getId() + " (" + imovel.getMorada() + ")");
    }

    public void atualizar(Imovel imovel) throws SQLException, RegraNegocioException {
        validarImovel(imovel);
        if (imovel.getId() <= 0 || imovelDAO.buscarPorId(imovel.getId()) == null) {
            throw new RegraNegocioException("Imóvel não encontrado.");
        }
        imovelDAO.atualizar(imovel);
        RegistroLog.registrar("Atualização do imóvel #" + imovel.getId() + " (" + imovel.getMorada() + ")");
    }

    public void remover(int id) throws SQLException, RegraNegocioException {
        Imovel imovel = imovelDAO.buscarPorId(id);
        if (imovel == null) {
            throw new RegraNegocioException("Imóvel não encontrado.");
        }

        String descricao = "#" + imovel.getId() + " - " + imovel.getMorada();

        try {
            imovelDAO.remover(id);
        } catch (SQLException e) {
            throw new RegraNegocioException("Não é possível remover: o imóvel está vinculado a oportunidades ou anexos.");
        }

        RegistroLog.registrar("Remoção do imóvel " + descricao);
    }

    public List<Imovel> listar() throws SQLException {
        return imovelDAO.listarTodos();
    }

    public Imovel buscarPorId(int id) throws SQLException {
        return imovelDAO.buscarPorId(id);
    }

    private void validarImovel(Imovel imovel) throws RegraNegocioException {
        if (imovel == null) {
            throw new RegraNegocioException("Dados do imóvel são obrigatórios.");
        }
        if (imovel.getMorada() == null || imovel.getMorada().isBlank()) {
            throw new RegraNegocioException("Morada é obrigatória.");
        }
        if (imovel.getTipo() == null || imovel.getTipo().isBlank()) {
            throw new RegraNegocioException("Tipo do imóvel é obrigatório.");
        }
        if (imovel.getValor() < 0) {
            throw new RegraNegocioException("Valor do imóvel não pode ser negativo.");
        }
    }
}