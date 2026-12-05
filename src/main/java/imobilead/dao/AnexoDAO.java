package imobilead.dao;

import imobilead.model.Anexo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AnexoDAO {

    public void inserir(Anexo anexo) throws SQLException {
        String sql = "INSERT INTO anexo " +
                "(nome_original, caminho_arquivo, tipo, tamanho_bytes, data_envio, id_cliente, id_oportunidade) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, anexo.getNomeOriginal());
            ps.setString(2, anexo.getCaminhoArquivo());
            ps.setString(3, anexo.getTipo());
            ps.setLong(4, anexo.getTamanhoBytes());
            ps.setString(5, anexo.getDataEnvio().toString());

            if (anexo.getIdCliente() != null) {
                ps.setInt(6, anexo.getIdCliente());
            } else {
                ps.setNull(6, Types.INTEGER);
            }

            if (anexo.getIdOportunidade() != null) {
                ps.setInt(7, anexo.getIdOportunidade());
            } else {
                ps.setNull(7, Types.INTEGER);
            }

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    anexo.setId(keys.getInt(1));
                }
            }
        }
    }

    public List<Anexo> listarPorCliente(int idCliente) throws SQLException {
        String sql = "SELECT * FROM anexo WHERE id_cliente = ? ORDER BY id DESC";
        return listarPorColuna(sql, idCliente);
    }

    public List<Anexo> listarPorOportunidade(int idOportunidade) throws SQLException {
        String sql = "SELECT * FROM anexo WHERE id_oportunidade = ? ORDER BY id DESC";
        return listarPorColuna(sql, idOportunidade);
    }

    public Anexo buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM anexo WHERE id = ?";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarAnexo(rs);
                }
            }
        }

        return null;
    }

    public void remover(int id) throws SQLException {
        String sql = "DELETE FROM anexo WHERE id = ?";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private List<Anexo> listarPorColuna(String sql, int idParam) throws SQLException {
        List<Anexo> anexos = new ArrayList<>();

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idParam);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    anexos.add(montarAnexo(rs));
                }
            }
        }

        return anexos;
    }

    private Anexo montarAnexo(ResultSet rs) throws SQLException {
        int idCli = rs.getInt("id_cliente");
        Integer idCliente = rs.wasNull() ? null : idCli;

        int idOp = rs.getInt("id_oportunidade");
        Integer idOportunidade = rs.wasNull() ? null : idOp;

        String dataStr = rs.getString("data_envio");
        LocalDateTime dataEnvio = (dataStr != null && !dataStr.isBlank())
                ? LocalDateTime.parse(dataStr)
                : LocalDateTime.now();

        return new Anexo(
                rs.getInt("id"),
                rs.getString("nome_original"),
                rs.getString("caminho_arquivo"),
                rs.getString("tipo"),
                rs.getLong("tamanho_bytes"),
                dataEnvio,
                idCliente,
                idOportunidade
        );
    }
}