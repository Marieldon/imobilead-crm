package imobilead.view;

import imobilead.model.Administrador;
import imobilead.model.Corretor;
import imobilead.model.Usuario;
import imobilead.service.UsuarioService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Gestao de usuarios (so aparece no menu para ADMIN).
 *
 * A tela monta o objeto certo (Corretor ou Administrador) conforme o perfil escolhido
 * e envia a senha digitada ao service, que gera o hash antes de gravar.
 */
public class PainelUsuarios extends BorderPane {

    private final UsuarioService usuarioService = new UsuarioService();
    private final TableView<Usuario> tabela = Tabelas.nova("Nenhum usuário cadastrado.");

    public PainelUsuarios() {
        tabela.getColumns().add(Tabelas.coluna("ID", u -> String.valueOf(u.getId()), 50));
        tabela.getColumns().add(Tabelas.coluna("Nome", Usuario::getNome, 200));
        tabela.getColumns().add(Tabelas.coluna("CPF", Usuario::getCpf, 130));
        tabela.getColumns().add(Tabelas.coluna("Perfil", Usuario::getPerfil, 110));
        tabela.getColumns().add(Tabelas.coluna("Licença AMI / Departamento", this::detalhe, 200));

        Button novo = Estilo.botaoPrimario("+ Novo usuário");
        novo.setOnAction(e -> novoUsuario());
        Button remover = Estilo.botaoPerigo("Remover");
        remover.setOnAction(e -> remover());
        Button atualizar = Estilo.botaoSecundario("Atualizar");
        atualizar.setOnAction(e -> atualizar());

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox topo = new HBox(10, Estilo.titulo("Usuários"), espaco, atualizar, remover, novo);
        topo.setAlignment(Pos.CENTER_LEFT);

        VBox conteudo = new VBox(14, topo, tabela);
        VBox.setVgrow(tabela, Priority.ALWAYS);
        conteudo.setPadding(new Insets(20));
        setCenter(conteudo);

        atualizar();
    }

    /** Mostra a informacao especifica de cada subclasse (polimorfismo na exibicao). */
    private String detalhe(Usuario u) {
        if (u instanceof Corretor) {
            return ((Corretor) u).getLicencaAMI();
        }
        if (u instanceof Administrador) {
            return ((Administrador) u).getDepartamento();
        }
        return "";
    }

    private void atualizar() {
        List<Usuario> usuarios = new ArrayList<>();
        Mensagens.executar(() -> usuarios.addAll(usuarioService.listar()), null);
        tabela.getItems().setAll(usuarios);
    }

    private void remover() {
        Usuario u = tabela.getSelectionModel().getSelectedItem();
        if (u == null) {
            Mensagens.aviso("Selecione um usuário na tabela.");
            return;
        }
        if (Mensagens.confirmar("Remover o usuário " + u.getNome() + "?")) {
            Mensagens.executar(() -> usuarioService.remover(u.getId()), this::atualizar);
        }
    }

    private void novoUsuario() {
        ComboBox<String> campoPerfil = new ComboBox<>();
        campoPerfil.getItems().addAll("CORRETOR", "ADMIN");
        campoPerfil.setValue("CORRETOR");
        campoPerfil.setMaxWidth(Double.MAX_VALUE);
        TextField campoNome = new TextField();
        TextField campoCpf = new TextField();
        campoCpf.setPromptText("Somente números");
        PasswordField campoSenha = new PasswordField();
        TextField campoExtra = new TextField();
        campoExtra.setPromptText("Ex.: AMI-1234");
        Label rotuloExtra = new Label("Licença AMI:");

        // O campo extra muda conforme o perfil escolhido.
        campoPerfil.setOnAction(e -> {
            boolean corretor = "CORRETOR".equals(campoPerfil.getValue());
            rotuloExtra.setText(corretor ? "Licença AMI:" : "Departamento:");
            campoExtra.setPromptText(corretor ? "Ex.: AMI-1234" : "Ex.: Comercial");
        });

        Formulario form = new Formulario("Novo usuário");
        form.adicionar("Perfil:", campoPerfil);
        form.adicionar("Nome:", campoNome);
        form.adicionar("CPF:", campoCpf);
        form.adicionar("Senha:", campoSenha);
        form.adicionar(rotuloExtra, campoExtra);

        form.aoSalvar(() -> {
            String nome = campoNome.getText().trim();
            String cpf = campoCpf.getText().trim();
            String extra = campoExtra.getText().trim();
            // id 0 e hash null: o banco gera o id e o service gera o hash da senha.
            Usuario u = "CORRETOR".equals(campoPerfil.getValue())
                    ? new Corretor(0, nome, cpf, null, extra)
                    : new Administrador(0, nome, cpf, null, extra);
            usuarioService.cadastrar(u, campoSenha.getText());
        });

        if (form.mostrar()) {
            atualizar();
        }
    }
}
