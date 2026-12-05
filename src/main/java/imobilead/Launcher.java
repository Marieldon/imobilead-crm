package imobilead;

import imobilead.dao.ConexaoBD;
import imobilead.exception.RegraNegocioException;
import imobilead.service.UsuarioService;
import imobilead.view.App;

import java.sql.SQLException;
public class Launcher {
    public static void main(String[] args) {
        try {
            ConexaoBD.criarTabelas();
            new UsuarioService().garantirAdminInicial();
            System.out.println("Banco pronto.");
        } catch (SQLException | RegraNegocioException e) {
            System.out.println("Erro ao iniciar o sistema: " + e.getMessage());
            return;
        }
        App.main(args);
    }
}