package imobilead.dao;

import imobilead.model.Cliente;
import imobilead.model.Corretor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    private static final String SELECT_COM_CORRETOR =
            "SELECT c.*, u.nome AS nome_corretor, u.licenca_ami AS licenca_corretor " +
                    "FROM cliente c " +
                    "JOIN usuario u ON u.id = c.id_corretor ";

    public void inserir(Cliente c) throws SQLException {
        String sql = "INSERT INTO cliente " +
                "(id_corretor, nome, orcamento_maximo, classificacao, telefone, email, caminho_foto) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, c.getCorretorResponsavel().getId());
            ps.setString(2, c.getNome());
            ps.setDouble(3, c.getOrcamentoMaximo());
            ps.setString(4, c.getClassificacao());
            ps.setString(5, c.getTelefone());
            ps.setString(6, c.getEmail());
            ps.setString(7, c.getCaminhoFoto());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    c.setId(keys.getInt(1));
                }
            }
        }
    }

    public List<Cliente> listarTodos() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(SELECT_COM_CORRETOR);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clientes.add(montarCliente(rs));
            }
        }

        return clientes;
    }

    public Cliente buscarPorId(int id) throws SQLException {
        String sql = SELECT_COM_CORRETOR + "WHERE c.id = ?";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarCliente(rs);
                }
            }
        }

        return null;
    }

    public void atualizar(Cliente c) throws SQLException {
        String sql = "UPDATE cliente SET " +
                "id_corretor = ?, nome = ?, orcamento_maximo = ?, classificacao = ?, " +
                "telefone = ?, email = ?, caminho_foto = ? " +
                "WHERE id = ?";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, c.getCorretorResponsavel().getId());
            ps.setString(2, c.getNome());
            ps.setDouble(3, c.getOrcamentoMaximo());
            ps.setString(4, c.getClassificacao());
            ps.setString(5, c.getTelefone());
            ps.setString(6, c.getEmail());
            ps.setString(7, c.getCaminhoFoto());
            ps.setInt(8, c.getId());

            ps.executeUpdate();
        }
    }

    public void remover(int id) throws SQLException {
        String sql = "DELETE FROM cliente WHERE id = ?";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Cliente montarCliente(ResultSet rs) throws SQLException {
        Corretor corretor = new Corretor(
                rs.getInt("id_corretor"),
                rs.getString("nome_corretor"),
                rs.getString("licenca_corretor")
        );

        return new Cliente(
                rs.getInt("id"),
                corretor,
                rs.getString("nome"),
                rs.getDouble("orcamento_maximo"),
                rs.getString("classificacao"),
                rs.getString("telefone"),
                rs.getString("email"),
                rs.getString("caminho_foto")
        );
    }
}