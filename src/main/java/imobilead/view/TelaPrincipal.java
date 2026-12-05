package imobilead.view;

import imobilead.model.Usuario;
import imobilead.service.UsuarioService;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

/**
 * Tela principal depois do login: menu lateral + area de conteudo.
 *
 * Controle de acesso na interface: o menu "Usuarios" so aparece para ADMIN.
 * A protecao de verdade fica no service (que recusa a operacao); aqui apenas
 * escondemos o que o perfil nao pode usar, como pede o enunciado.
 */
public class TelaPrincipal {

    private final Stage janela;
    private final Usuario usuario;
    private final BorderPane raiz = new BorderPane();
    private final List<Button> botoesMenu = new ArrayList<>();

    public TelaPrincipal(Stage janela, Usuario usuario) {
        this.janela = janela;
        this.usuario = usuario;
    }

    private boolean ehAdmin() {
        return "ADMIN".equals(usuario.getPerfil());
    }

    public void mostrar() {
        raiz.setLeft(criarMenu());
        raiz.setStyle(Estilo.FUNDO_TELA);
        abrir(new PainelFunil(ehAdmin()), botoesMenu.get(0));
        janela.setScene(new Scene(raiz, 1280, 760));
    }

    private VBox criarMenu() {
        Label marca = new Label("ImobiLead");
        marca.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");

        Label nome = new Label(usuario.getNome());
        nome.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        Label perfil = new Label(ehAdmin() ? "Administrador" : "Corretor");
        perfil.setStyle("-fx-text-fill: #BFD3E3;");
        VBox quemEsta = new VBox(2, nome, perfil);
        quemEsta.setPadding(new Insets(8, 0, 16, 0));

        Button funil = Estilo.botaoMenu("Funil de vendas");
        Button clientes = Estilo.botaoMenu("Clientes");
        Button imoveis = Estilo.botaoMenu("Imóveis");
        funil.setOnAction(e -> abrir(new PainelFunil(ehAdmin()), funil));
        clientes.setOnAction(e -> abrir(new PainelClientes(ehAdmin()), clientes));
        imoveis.setOnAction(e -> abrir(new PainelImoveis(), imoveis));
        botoesMenu.add(funil);
        botoesMenu.add(clientes);
        botoesMenu.add(imoveis);

        VBox menu = new VBox(6, marca, quemEsta, funil, clientes, imoveis);

        if (ehAdmin()) {
            Button usuarios = Estilo.botaoMenu("Usuários");
            usuarios.setOnAction(e -> abrir(new PainelUsuarios(), usuarios));
            botoesMenu.add(usuarios);
            menu.getChildren().add(usuarios);
        }

        Region espaco = new Region();
        VBox.setVgrow(espaco, Priority.ALWAYS);
        Button sair = Estilo.botaoMenu("Sair");
        sair.setOnAction(e -> sair());
        menu.getChildren().addAll(espaco, sair);

        menu.setPadding(new Insets(20, 12, 20, 12));
        menu.setPrefWidth(210);
        menu.setStyle(Estilo.BARRA_LATERAL);
        return menu;
    }

    /** Troca o conteudo da direita e destaca o item do menu selecionado. */
    private void abrir(Node painel, Button botaoSelecionado) {
        for (Button b : botoesMenu) {
            b.setStyle(Estilo.estiloMenu(b == botaoSelecionado));
        }
        raiz.setCenter(painel);
    }

    private void sair() {
        if (!Mensagens.confirmar("Deseja sair do sistema?")) {
            return;
        }
        UsuarioService usuarioService = new UsuarioService();
        // Mesmo que o logout falhe, voltamos para o login.
        Mensagens.executar(usuarioService::logout, null);
        new TelaLogin(janela).mostrar();
    }
}
