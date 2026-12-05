package imobilead.dao;

import imobilead.model.Administrador;
import imobilead.model.Corretor;
import imobilead.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public void inserir(Usuario u) throws SQLException {
        String sql = "INSERT INTO usuario " +
                "(nome, cpf, senha_hash, perfil, licenca_ami, departamento) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, u.getNome());
            ps.setString(2, u.getCpf());
            ps.setString(3, u.getSenhaHash());
            ps.setString(4, u.getPerfil());

            if (u instanceof Corretor corretor) {
                ps.setString(5, corretor.getLicencaAMI());
                ps.setNull(6, Types.VARCHAR);
            } else if (u instanceof Administrador admin) {
                ps.setNull(5, Types.VARCHAR);
                ps.setString(6, admin.getDepartamento());
            } else {
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.VARCHAR);
            }

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    u.setId(keys.getInt(1));
                }
            }
        }
    }

    public List<Usuario> listarTodos() throws SQLException {
        String sql = "SELECT * FROM usuario";
        List<Usuario> usuarios = new ArrayList<>();

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                usuarios.add(montarUsuario(rs));
            }
        }

        return usuarios;
    }

    public Usuario buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM usuario WHERE id = ?";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarUsuario(rs);
                }
            }
        }

        return null;
    }

    public Usuario buscarPorCpf(String cpf) throws SQLException {
        String sql = "SELECT * FROM usuario WHERE cpf = ?";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cpf);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarUsuario(rs);
                }
            }
        }

        return null;
    }

    public void atualizar(Usuario u) throws SQLException {
        String sql = "UPDATE usuario SET " +
                "nome = ?, cpf = ?, senha_hash = ?, perfil = ?, licenca_ami = ?, departamento = ? " +
                "WHERE id = ?";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, u.getNome());
            ps.setString(2, u.getCpf());
            ps.setString(3, u.getSenhaHash());
            ps.setString(4, u.getPerfil());

            if (u instanceof Corretor corretor) {
                ps.setString(5, corretor.getLicencaAMI());
                ps.setNull(6, Types.VARCHAR);
            } else if (u instanceof Administrador admin) {
                ps.setNull(5, Types.VARCHAR);
                ps.setString(6, admin.getDepartamento());
            } else {
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.VARCHAR);
            }

            ps.setInt(7, u.getId());

            ps.executeUpdate();
        }
    }

    public void remover(int id) throws SQLException {
        String sql = "DELETE FROM usuario WHERE id = ?";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Usuario montarUsuario(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nome = rs.getString("nome");
        String cpf = rs.getString("cpf");
        String senhaHash = rs.getString("senha_hash");
        String perfil = rs.getString("perfil");

        if ("ADMIN".equals(perfil)) {
            return new Administrador(id, nome, cpf, senhaHash, rs.getString("departamento"));
        }

        return new Corretor(id, nome, cpf, senhaHash, rs.getString("licenca_ami"));
    }
}