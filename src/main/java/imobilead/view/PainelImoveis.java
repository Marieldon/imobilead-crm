package imobilead.view;

import imobilead.model.Imovel;
import imobilead.service.ImovelService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableRow;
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
 * CRUD de imoveis: listar, cadastrar, editar (duplo clique ou botao) e remover.
 */
public class PainelImoveis extends BorderPane {

    private final ImovelService imovelService = new ImovelService();
    private final TableView<Imovel> tabela = Tabelas.nova("Nenhum imóvel cadastrado.");

    private static final String[] TIPOS = {"Apartamento", "Casa", "Cobertura", "Terreno", "Sala comercial"};

    public PainelImoveis() {
        tabela.getColumns().add(Tabelas.coluna("ID", i -> String.valueOf(i.getId()), 50));
        tabela.getColumns().add(Tabelas.coluna("Morada (endereço)", Imovel::getMorada, 320));
        tabela.getColumns().add(Tabelas.coluna("Tipo", Imovel::getTipo, 140));
        tabela.getColumns().add(Tabelas.coluna("Valor", i -> Formatos.dinheiro(i.getValor()), 140));

        tabela.setRowFactory(t -> {
            TableRow<Imovel> linha = new TableRow<>();
            linha.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !linha.isEmpty()) {
                    abrirFormulario(linha.getItem());
                }
            });
            return linha;
        });

        Button novo = Estilo.botaoPrimario("+ Novo imóvel");
        novo.setOnAction(e -> abrirFormulario(null));
        Button editar = Estilo.botaoSecundario("Editar");
        editar.setOnAction(e -> {
            Imovel i = selecionado();
            if (i != null) {
                abrirFormulario(i);
            }
        });
        Button remover = Estilo.botaoPerigo("Remover");
        remover.setOnAction(e -> remover());
        Button atualizar = Estilo.botaoSecundario("Atualizar");
        atualizar.setOnAction(e -> atualizar());

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox topo = new HBox(10, Estilo.titulo("Imóveis"), espaco, atualizar, editar, remover, novo);
        topo.setAlignment(Pos.CENTER_LEFT);

        VBox conteudo = new VBox(14, topo, tabela);
        VBox.setVgrow(tabela, Priority.ALWAYS);
        conteudo.setPadding(new Insets(20));
        setCenter(conteudo);

        atualizar();
    }

    private void atualizar() {
        List<Imovel> imoveis = new ArrayList<>();
        Mensagens.executar(() -> imoveis.addAll(imovelService.listar()), null);
        tabela.getItems().setAll(imoveis);
    }

    private Imovel selecionado() {
        Imovel i = tabela.getSelectionModel().getSelectedItem();
        if (i == null) {
            Mensagens.aviso("Selecione um imóvel na tabela.");
        }
        return i;
    }

    private void remover() {
        Imovel i = selecionado();
        if (i != null && Mensagens.confirmar("Remover o imóvel " + i.getMorada() + "?")) {
            Mensagens.executar(() -> imovelService.remover(i.getId()), this::atualizar);
        }
    }

    /** Cadastro (imovel == null) ou edicao. */
    private void abrirFormulario(Imovel imovel) {
        boolean novo = (imovel == null);

        TextField campoMorada = new TextField();
        campoMorada.setPromptText("Rua, número - bairro");
        ComboBox<String> campoTipo = new ComboBox<>();
        campoTipo.getItems().addAll(TIPOS);
        campoTipo.setEditable(true); // permite digitar outro tipo
        campoTipo.setMaxWidth(Double.MAX_VALUE);
        TextField campoValor = new TextField();
        campoValor.setPromptText("Ex.: 350000,00");

        if (!novo) {
            campoMorada.setText(imovel.getMorada());
            campoTipo.setValue(imovel.getTipo());
            campoValor.setText(Formatos.numeroParaCampo(imovel.getValor()));
        }

        Formulario form = new Formulario(novo ? "Novo imóvel" : "Editar imóvel #" + imovel.getId());
        form.adicionar("Morada:", campoMorada);
        form.adicionar("Tipo:", campoTipo);
        form.adicionar("Valor:", campoValor);

        form.aoSalvar(() -> {
            String tipo = campoTipo.getEditor().getText().trim();
            double valor = Formatos.lerNumero(campoValor.getText());
            if (novo) {
                imovelService.cadastrar(new Imovel(campoMorada.getText().trim(), tipo, valor));
            } else {
                imovel.setMorada(campoMorada.getText().trim());
                imovel.setTipo(tipo);
                imovel.setValor(valor);
                imovelService.atualizar(imovel);
            }
        });

        form.mostrar();
        atualizar();
    }
}
