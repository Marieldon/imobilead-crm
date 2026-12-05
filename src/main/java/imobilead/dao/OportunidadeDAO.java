package imobilead.dao;

import imobilead.model.Cliente;
import imobilead.model.Imovel;
import imobilead.model.Oportunidade;
import imobilead.model.StatusFunil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OportunidadeDAO {

    private static final String SELECT_COM_STATUS =
            "SELECT o.*, sf.nome AS nome_status " +
                    "FROM oportunidade o " +
                    "JOIN status_funil sf ON sf.id = o.id_status_funil ";

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ImovelDAO imovelDAO = new ImovelDAO();

    public void inserir(Oportunidade op) throws SQLException {
        String sql = "INSERT INTO oportunidade " +
                "(id_cliente, id_imovel, id_status_funil, valor_proposta, data_prevista, justificativa_perda) " +
                "VALUES (?, ?, (SELECT id FROM status_funil WHERE nome = ?), ?, ?, ?)";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, op.getCliente().getId());
            ps.setInt(2, op.getImovelDeInteresse().getId());
            ps.setString(3, op.getStatus().name());
            ps.setDouble(4, op.getValorProposta());
            ps.setString(5, op.getDataPrevista() != null ? op.getDataPrevista().toString() : null);
            ps.setString(6, op.getJustificativaPerda());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    op.setId(keys.getInt(1));
                }
            }
        }
    }

    public List<Oportunidade> listarTodos() throws SQLException {
        List<Oportunidade> oportunidades = new ArrayList<>();

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(SELECT_COM_STATUS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                oportunidades.add(montarOportunidade(rs));
            }
        }

        return oportunidades;
    }

    public Oportunidade buscarPorId(int id) throws SQLException {
        String sql = SELECT_COM_STATUS + "WHERE o.id = ?";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarOportunidade(rs);
                }
            }
        }

        return null;
    }

    public void atualizar(Oportunidade op) throws SQLException {
        String sql = "UPDATE oportunidade SET " +
                "id_cliente = ?, id_imovel = ?, id_status_funil = (SELECT id FROM status_funil WHERE nome = ?), " +
                "valor_proposta = ?, data_prevista = ?, justificativa_perda = ? " +
                "WHERE id = ?";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, op.getCliente().getId());
            ps.setInt(2, op.getImovelDeInteresse().getId());
            ps.setString(3, op.getStatus().name());
            ps.setDouble(4, op.getValorProposta());
            ps.setString(5, op.getDataPrevista() != null ? op.getDataPrevista().toString() : null);
            ps.setString(6, op.getJustificativaPerda());
            ps.setInt(7, op.getId());

            ps.executeUpdate();
        }
    }

    public void remover(int id) throws SQLException {
        String sql = "DELETE FROM oportunidade WHERE id = ?";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Oportunidade montarOportunidade(ResultSet rs) throws SQLException {
        Cliente cliente = clienteDAO.buscarPorId(rs.getInt("id_cliente"));
        Imovel imovel = imovelDAO.buscarPorId(rs.getInt("id_imovel"));
        StatusFunil status = StatusFunil.valueOf(rs.getString("nome_status"));

        String dataStr = rs.getString("data_prevista");
        LocalDate dataPrevista = (dataStr != null && !dataStr.isBlank()) ? LocalDate.parse(dataStr) : null;

        return new Oportunidade(
                rs.getInt("id"),
                cliente,
                imovel,
                status,
                rs.getDouble("valor_proposta"),
                dataPrevista,
                rs.getString("justificativa_perda")
        );
    }
}