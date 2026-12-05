package imobilead.view;

import imobilead.model.Usuario;
import imobilead.service.UsuarioService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Tela de login.
 *
 * Fluxo: a tela so coleta CPF e senha e chama UsuarioService.autenticar(cpf, senha).
 * Quem calcula o hash da senha, compara com o banco e registra a sessao e o SERVICE.
 */
public class TelaLogin {

    private final Stage janela;
    private final UsuarioService usuarioService = new UsuarioService();

    private final TextField campoCpf = new TextField();
    private final PasswordField campoSenha = new PasswordField();
    private final Label mensagemErro = new Label();

    public TelaLogin(Stage janela) {
        this.janela = janela;
    }

    public void mostrar() {
        Label titulo = new Label("ImobiLead CRM");
        titulo.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: " + Estilo.COR_PRIMARIA + ";");
        Label subtitulo = Estilo.textoSuave("Entre com seu CPF e senha");

        campoCpf.setPromptText("CPF (somente números)");
        campoSenha.setPromptText("Senha");
        campoCpf.setPrefHeight(36);
        campoSenha.setPrefHeight(36);

        mensagemErro.setStyle("-fx-text-fill: " + Estilo.COR_PERIGO + ";");
        mensagemErro.setWrapText(true);

        Button entrar = Estilo.botaoPrimario("Entrar");
        entrar.setMaxWidth(Double.MAX_VALUE);
        entrar.setDefaultButton(true); // Enter tambem faz login
        entrar.setOnAction(e -> fazerLogin());

        VBox cartao = new VBox(12, titulo, subtitulo,
                new Label("CPF"), campoCpf,
                new Label("Senha"), campoSenha,
                entrar, mensagemErro);
        cartao.setPadding(new Insets(32));
        cartao.setMaxWidth(380);
        cartao.setMaxHeight(VBox.USE_PREF_SIZE);
        cartao.setStyle(Estilo.CARTAO);

        StackPane raiz = new StackPane(cartao);
        raiz.setAlignment(Pos.CENTER);
        raiz.setStyle(Estilo.FUNDO_TELA);

        janela.setScene(new Scene(raiz, 1280, 760));
        campoCpf.requestFocus();
    }

    private void fazerLogin() {
        mensagemErro.setText("");
        String cpf = campoCpf.getText().trim();
        String senha = campoSenha.getText();

        // Variavel auxiliar (array de 1 posicao) para receber o usuario de dentro do lambda.
        Usuario[] usuario = new Usuario[1];
        boolean ok = Mensagens.executar(() -> usuario[0] = usuarioService.autenticar(cpf, senha), null);
        if (!ok) {
            return; // a mensagem de erro ja foi mostrada
        }
        if (usuario[0] == null) {
            mensagemErro.setText("CPF ou senha inválidos.");
            campoSenha.clear();
            return;
        }
        new TelaPrincipal(janela, usuario[0]).mostrar();
    }
}
