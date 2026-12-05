package imobilead.dao;

import imobilead.model.Imovel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ImovelDAO {

    public void inserir(Imovel imovel) throws SQLException {
        String sql = "INSERT INTO imovel (morada, tipo, valor) VALUES (?, ?, ?)";

        try (Connection conn = ConexaoBD.conectar(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, imovel.getMorada());
            ps.setString(2, imovel.getTipo());
            ps.setDouble(3, imovel.getValor());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    imovel.setId(keys.getInt(1));
                }
            }
        }
    }

    public List<Imovel> listarTodos() throws SQLException {
        String sql = "SELECT * FROM imovel";
        List<Imovel> imoveis = new ArrayList<>();

        try (Connection conn = ConexaoBD.conectar(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                imoveis.add(montarImovel(rs));
            }
        }

        return imoveis;
    }

    public Imovel buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM imovel WHERE id = ?";

        try (Connection conn = ConexaoBD.conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarImovel(rs);
                }
            }
        }

        return null;
    }

    public void atualizar(Imovel imovel) throws SQLException {
        String sql = "UPDATE imovel SET morada = ?, tipo = ?, valor = ? WHERE id = ?";

        try (Connection conn = ConexaoBD.conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, imovel.getMorada());
            ps.setString(2, imovel.getTipo());
            ps.setDouble(3, imovel.getValor());
            ps.setInt(4, imovel.getId());

            ps.executeUpdate();
        }
    }

    public void remover(int id) throws SQLException {
        String sql = "DELETE FROM imovel WHERE id = ?";

        try (Connection conn = ConexaoBD.conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Imovel montarImovel(ResultSet rs) throws SQLException {
        return new Imovel(rs.getInt("id"), rs.getString("morada"), rs.getString("tipo"), rs.getDouble("valor"));
    }
}