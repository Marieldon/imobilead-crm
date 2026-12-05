package imobilead.view;

import imobilead.exception.RegraNegocioException;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Mensagens ao usuario (alertas) e tratamento padrao de erros vindos da camada de servico.
 *
 * A interface NAO decide regras: ela chama o service e, se ele lancar uma
 * RegraNegocioException, apenas mostra a mensagem que o service escreveu.
 */
public final class Mensagens {

    private Mensagens() { }

    /**
     * Uma acao da interface que chama o service e pode falhar.
     * Interface funcional: permite passar a acao como lambda, por exemplo
     * Mensagens.executar(() -> service.remover(id), this::atualizar).
     */
    @FunctionalInterface
    public interface Acao {
        void executar() throws Exception;
    }

    /**
     * Executa a acao e trata os erros de forma padronizada.
     * @param acao    o que fazer (normalmente uma chamada ao service)
     * @param sucesso o que fazer se deu certo (ex.: recarregar a tela); pode ser null
     * @return true se a acao terminou sem erro
     */
    public static boolean executar(Acao acao, Runnable sucesso) {
        try {
            acao.executar();
            if (sucesso != null) {
                sucesso.run();
            }
            return true;
        } catch (RegraNegocioException e) {
            // Regra de negocio violada: a mensagem ja vem pronta do service.
            aviso(e.getMessage());
        } catch (NumberFormatException e) {
            // Erro de digitacao num campo numerico (conversao feita pela propria tela).
            aviso("Valor numérico inválido. Use apenas números, por exemplo: 350000,00");
        } catch (SQLException e) {
            erro("Erro ao acessar o banco de dados:\n" + e.getMessage());
        } catch (Exception e) {
            erro("Erro inesperado:\n" + e.getMessage());
        }
        return false;
    }

    public static void info(String mensagem) {
        mostrar(Alert.AlertType.INFORMATION, "Informação", mensagem);
    }

    public static void aviso(String mensagem) {
        mostrar(Alert.AlertType.WARNING, "Atenção", mensagem);
    }

    public static void erro(String mensagem) {
        mostrar(Alert.AlertType.ERROR, "Erro", mensagem);
    }

    /** Pergunta sim/nao. Devolve true se o usuario confirmou. */
    public static boolean confirmar(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensagem, ButtonType.YES, ButtonType.NO);
        alerta.setTitle("Confirmação");
        alerta.setHeaderText(null);
        Optional<ButtonType> resposta = alerta.showAndWait();
        return resposta.isPresent() && resposta.get() == ButtonType.YES;
    }

    private static void mostrar(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }
}
