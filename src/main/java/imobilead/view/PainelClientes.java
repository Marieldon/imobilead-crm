package imobilead.view;

import imobilead.model.Cliente;
import imobilead.model.Usuario;
import imobilead.service.ClienteService;
import imobilead.service.UsuarioService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUD de clientes: listar, cadastrar, editar e remover, com foto do cliente.
 *
 * - Duplo clique numa linha abre a ficha do cliente (com a foto).
 * - O botao Remover so aparece para ADMIN. Mesmo assim, quem bloqueia de verdade
 *   e o ClienteService (controle de acesso na camada de negocio).
 * - A foto escolhida e enviada ao service, que valida tipo/tamanho e guarda o arquivo.
 */
public class PainelClientes extends BorderPane {

    private final ClienteService clienteService = new ClienteService();
    private final UsuarioService usuarioService = new UsuarioService();
    private final TableView<Cliente> tabela = Tabelas.nova("Nenhum cliente cadastrado.");

    private static final String[] CLASSIFICACOES = {"QUENTE", "MORNO", "FRIO"};

    public PainelClientes(boolean usuarioEhAdmin) {
        tabela.getColumns().add(Tabelas.coluna("ID", c -> String.valueOf(c.getId()), 50));
        tabela.getColumns().add(Tabelas.coluna("Nome", Cliente::getNome, 180));
        tabela.getColumns().add(Tabelas.coluna("Telefone", Cliente::getTelefone, 130));
        tabela.getColumns().add(Tabelas.coluna("E-mail", Cliente::getEmail, 190));
        tabela.getColumns().add(Tabelas.coluna("Classificação", Cliente::getClassificacao, 110));
        tabela.getColumns().add(Tabelas.coluna("Orçamento máx.", c -> Formatos.dinheiro(c.getOrcamentoMaximo()), 130));
        tabela.getColumns().add(Tabelas.coluna("Corretor",
                c -> c.getCorretorResponsavel() != null ? c.getCorretorResponsavel().getNome() : "", 150));

        tabela.setRowFactory(t -> {
            javafx.scene.control.TableRow<Cliente> linha = new javafx.scene.control.TableRow<>();
            linha.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !linha.isEmpty()) {
                    abrirFormulario(linha.getItem());
                }
            });
            return linha;
        });

        Button novo = Estilo.botaoPrimario("+ Novo cliente");
        novo.setOnAction(e -> abrirFormulario(null));
        Button editar = Estilo.botaoSecundario("Editar / ver ficha");
        editar.setOnAction(e -> {
            Cliente selecionado = selecionado();
            if (selecionado != null) {
                abrirFormulario(selecionado);
            }
        });
        Button anexos = Estilo.botaoSecundario("Anexos");
        anexos.setOnAction(e -> {
            Cliente selecionado = selecionado();
            if (selecionado != null) {
                JanelaAnexos.doCliente(getScene().getWindow(), selecionado.getId(), selecionado.getNome());
            }
        });
        Button atualizar = Estilo.botaoSecundario("Atualizar");
        atualizar.setOnAction(e -> atualizar());

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox topo = new HBox(10, Estilo.titulo("Clientes"), espaco, atualizar, anexos, editar);

        // Controle de acesso na interface: corretor nao ve o botao Remover.
        if (usuarioEhAdmin) {
            Button remover = Estilo.botaoPerigo("Remover");
            remover.setOnAction(e -> remover());
            topo.getChildren().add(remover);
        }
        topo.getChildren().add(novo);
        topo.setAlignment(Pos.CENTER_LEFT);

        VBox conteudo = new VBox(14, topo, tabela);
        VBox.setVgrow(tabela, Priority.ALWAYS);
        conteudo.setPadding(new Insets(20));
        setCenter(conteudo);

        atualizar();
    }

    private void atualizar() {
        List<Cliente> clientes = new ArrayList<>();
        Mensagens.executar(() -> clientes.addAll(clienteService.listar()), null);
        tabela.getItems().setAll(clientes);
    }

    private Cliente selecionado() {
        Cliente c = tabela.getSelectionModel().getSelectedItem();
        if (c == null) {
            Mensagens.aviso("Selecione um cliente na tabela.");
        }
        return c;
    }

    private void remover() {
        Cliente c = selecionado();
        if (c != null && Mensagens.confirmar("Remover o cliente " + c.getNome() + "?")) {
            Mensagens.executar(() -> clienteService.remover(c.getId()), this::atualizar);
        }
    }

    /**
     * Formulario de cadastro (cliente == null) ou de edicao/ficha (cliente existente).
     */
    private void abrirFormulario(Cliente cliente) {
        boolean novo = (cliente == null);

        List<Usuario> corretores = new ArrayList<>();
        if (!Mensagens.executar(() -> corretores.addAll(usuarioService.listarCorretores()), null)) {
            return;
        }

        TextField campoNome = new TextField();
        TextField campoTelefone = new TextField();
        campoTelefone.setPromptText("(85) 99999-9999");
        TextField campoEmail = new TextField();
        campoEmail.setPromptText("nome@email.com");
        TextField campoOrcamento = new TextField();
        campoOrcamento.setPromptText("Ex.: 350000,00");
        ComboBox<String> campoClassificacao = new ComboBox<>();
        campoClassificacao.getItems().addAll(CLASSIFICACOES);
        campoClassificacao.setMaxWidth(Double.MAX_VALUE);
        ComboBox<Usuario> campoCorretor = PainelFunil.comboBox(corretores, Usuario::getNome);

        // Foto: pre-visualizacao + botao para escolher o arquivo.
        ImageView foto = new ImageView();
        foto.setFitWidth(120);
        foto.setFitHeight(120);
        foto.setPreserveRatio(true);
        Label semFoto = Estilo.textoSuave("Sem foto");
        File[] fotoEscolhida = new File[1];
        Button escolherFoto = Estilo.botaoSecundario("Escolher foto...");
        escolherFoto.setOnAction(e -> {
            FileChooser seletor = new FileChooser();
            seletor.setTitle("Escolher foto do cliente");
            seletor.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Imagens JPG ou PNG", "*.jpg", "*.jpeg", "*.png"));
            File arquivo = seletor.showOpenDialog(getScene().getWindow());
            if (arquivo != null) {
                fotoEscolhida[0] = arquivo;
                mostrarFoto(foto, semFoto, arquivo.getAbsolutePath());
            }
        });
        StackPane quadroFoto = new StackPane(semFoto, foto);
        quadroFoto.setMinSize(120, 120);
        quadroFoto.setMaxSize(120, 120);
        quadroFoto.setStyle("-fx-border-color: " + Estilo.COR_BORDA + "; -fx-border-radius: 6;"
                + "-fx-background-color: " + Estilo.COR_FUNDO + "; -fx-background-radius: 6;");
        HBox areaFoto = new HBox(16, quadroFoto, escolherFoto);
        areaFoto.setAlignment(Pos.CENTER_LEFT);

        if (!novo) {
            campoNome.setText(cliente.getNome());
            campoTelefone.setText(cliente.getTelefone());
            campoEmail.setText(cliente.getEmail());
            campoOrcamento.setText(Formatos.numeroParaCampo(cliente.getOrcamentoMaximo()));
            campoClassificacao.setValue(cliente.getClassificacao());
            // Seleciona o corretor atual comparando pelo id (os objetos vem de consultas diferentes).
            for (Usuario u : corretores) {
                if (cliente.getCorretorResponsavel() != null && u.getId() == cliente.getCorretorResponsavel().getId()) {
                    campoCorretor.setValue(u);
                }
            }
            mostrarFoto(foto, semFoto, cliente.getCaminhoFoto());
        } else {
            campoClassificacao.setValue("MORNO");
            mostrarFoto(foto, semFoto, null);
        }

        Formulario form = new Formulario(novo ? "Novo cliente" : "Ficha do cliente #" + cliente.getId());
        form.adicionarLinhaInteira(areaFoto);
        form.adicionar("Nome:", campoNome);
        form.adicionar("Telefone:", campoTelefone);
        form.adicionar("E-mail:", campoEmail);
        form.adicionar("Orçamento máximo:", campoOrcamento);
        form.adicionar("Classificação:", campoClassificacao);
        form.adicionar("Corretor:", campoCorretor);

        form.aoSalvar(() -> {
            double orcamento = campoOrcamento.getText().isBlank() ? 0 : Formatos.lerNumero(campoOrcamento.getText());
            Cliente alvo;
            if (novo) {
                alvo = new Cliente(campoCorretor.getValue(), campoNome.getText().trim(), orcamento,
                        campoClassificacao.getValue(), campoTelefone.getText().trim(),
                        campoEmail.getText().trim(), null);
                clienteService.cadastrar(alvo);
            } else {
                alvo = cliente;
                alvo.setNome(campoNome.getText().trim());
                alvo.setTelefone(campoTelefone.getText().trim());
                alvo.setEmail(campoEmail.getText().trim());
                alvo.setOrcamentoMaximo(orcamento);
                alvo.setClassificacao(campoClassificacao.getValue());
                alvo.setCorretorResponsavel(campoCorretor.getValue());
                clienteService.atualizar(alvo);
            }
            // A foto e enviada depois que o cliente ja tem id.
            if (fotoEscolhida[0] != null) {
                clienteService.definirFoto(alvo.getId(), fotoEscolhida[0]);
            }
        });

        if (form.mostrar()) {
            atualizar();
        } else if (!novo) {
            atualizar(); // descarta alteracoes nao salvas no objeto da tabela
        }
    }

    /** Mostra a imagem do caminho informado, ou o texto "Sem foto". */
    private void mostrarFoto(ImageView foto, Label semFoto, String caminho) {
        if (caminho != null && new File(caminho).exists()) {
            foto.setImage(new Image(new File(caminho).toURI().toString(), 120, 120, true, true));
            semFoto.setVisible(false);
        } else {
            foto.setImage(null);
            semFoto.setVisible(true);
        }
    }
}
