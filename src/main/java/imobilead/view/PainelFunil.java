package imobilead.view;

import imobilead.model.Cliente;
import imobilead.model.Imovel;
import imobilead.model.Oportunidade;
import imobilead.model.StatusFunil;
import imobilead.service.ClienteService;
import imobilead.service.ImovelService;
import imobilead.service.OportunidadeService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Funil de vendas em formato kanban: uma coluna para cada StatusFunil.
 *
 * Cada cartao tem botoes de acao (avancar, marcar como perdida, alterar valor, anexos e,
 * para ADMIN, remover).
 * A tela NAO decide se a transicao e valida: ela pede ao OportunidadeService e,
 * se a regra for violada, mostra a mensagem da RegraNegocioException.
 * Depois de qualquer acao, o quadro e recarregado do banco.
 */
public class PainelFunil extends BorderPane {

    private final OportunidadeService oportunidadeService = new OportunidadeService();
    private final ClienteService clienteService = new ClienteService();
    private final ImovelService imovelService = new ImovelService();

    private final HBox colunas = new HBox(10);
    private final boolean usuarioEhAdmin;

    public PainelFunil(boolean usuarioEhAdmin) {
        this.usuarioEhAdmin = usuarioEhAdmin;
        Button nova = Estilo.botaoPrimario("+ Nova oportunidade");
        nova.setOnAction(e -> novaOportunidade());
        Button recarregar = Estilo.botaoSecundario("Atualizar");
        recarregar.setOnAction(e -> atualizar());

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox topo = new HBox(10, Estilo.titulo("Funil de vendas"), espaco, recarregar, nova);
        topo.setAlignment(Pos.CENTER_LEFT);
        topo.setPadding(new Insets(20, 20, 12, 20));

        colunas.setPadding(new Insets(4, 20, 20, 20));
        ScrollPane rolagem = new ScrollPane(colunas);
        rolagem.setFitToHeight(true);
        rolagem.setFitToWidth(true); // colunas ocupam a largura toda; rola so se a janela for estreita
        rolagem.setStyle("-fx-background-color: transparent; -fx-background: " + Estilo.COR_FUNDO + ";");

        setTop(topo);
        setCenter(rolagem);
        atualizar();
    }

    /** Busca as oportunidades no service e redesenha todas as colunas. */
    private void atualizar() {
        List<Oportunidade> todas = new ArrayList<>();
        boolean ok = Mensagens.executar(() -> todas.addAll(oportunidadeService.listar()), null);
        colunas.getChildren().clear();
        if (!ok) {
            return;
        }
        // Agrupa por status usando stream + lambda (so para exibir; nao e regra de negocio).
        for (StatusFunil status : StatusFunil.values()) {
            List<Oportunidade> doStatus = todas.stream()
                    .filter(o -> o.getStatus() == status)
                    .collect(Collectors.toList());
            colunas.getChildren().add(criarColuna(status, doStatus));
        }
    }

    private VBox criarColuna(StatusFunil status, List<Oportunidade> oportunidades) {
        String cor = Estilo.corDoStatus(status.name());

        Label nome = new Label(nomeAmigavel(status));
        nome.setStyle("-fx-font-weight: bold; -fx-text-fill: " + Estilo.COR_TEXTO + ";");
        nome.setWrapText(true); // nomes longos quebram em duas linhas em vez de cortar
        nome.setMinWidth(0);
        Label quantidade = new Label(String.valueOf(oportunidades.size()));
        quantidade.setStyle("-fx-background-color: " + cor + "; -fx-text-fill: white;"
                + "-fx-background-radius: 10; -fx-padding: 1 8; -fx-font-size: 11px;");
        nome.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(nome, Priority.ALWAYS); // o nome usa todo o espaco livre e quebra linha se precisar
        quantidade.setMinWidth(Region.USE_PREF_SIZE);
        HBox cabecalho = new HBox(6, nome, quantidade);
        cabecalho.setAlignment(Pos.CENTER_LEFT);
        cabecalho.setPadding(new Insets(10));
        cabecalho.setMinHeight(58);
        cabecalho.setPrefHeight(58);
        cabecalho.setStyle("-fx-border-color: transparent transparent " + cor + " transparent;"
                + "-fx-border-width: 0 0 3 0;");

        VBox cartoes = new VBox(8);
        cartoes.setPadding(new Insets(8));
        if (oportunidades.isEmpty()) {
            Label vazio = Estilo.textoSuave("Nenhuma oportunidade");
            vazio.setStyle(vazio.getStyle() + "-fx-font-size: 11px;");
            cartoes.getChildren().add(vazio);
        }
        for (Oportunidade o : oportunidades) {
            cartoes.getChildren().add(criarCartao(o));
        }

        ScrollPane rolagem = new ScrollPane(cartoes);
        rolagem.setFitToWidth(true);
        rolagem.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        rolagem.setStyle("-fx-background-color: transparent; -fx-background: #EEF1F4;");
        VBox.setVgrow(rolagem, Priority.ALWAYS);

        VBox coluna = new VBox(cabecalho, rolagem);
        coluna.setMinWidth(160);
        coluna.setPrefWidth(160);
        coluna.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(coluna, Priority.ALWAYS);
        coluna.setStyle("-fx-background-color: #EEF1F4; -fx-background-radius: 8;");
        return coluna;
    }

    private VBox criarCartao(Oportunidade o) {
        Label cliente = new Label(o.getCliente() != null ? o.getCliente().getNome() : "(sem cliente)");
        cliente.setStyle("-fx-font-weight: bold; -fx-text-fill: " + Estilo.COR_TEXTO + ";");
        Label imovel = Estilo.textoSuave(o.getImovelDeInteresse() != null ? o.getImovelDeInteresse().getMorada() : "(sem imóvel)");
        imovel.setWrapText(true);
        Label valor = new Label(Formatos.dinheiro(o.getValorProposta()));
        valor.setStyle("-fx-text-fill: " + Estilo.COR_PRIMARIA + "; -fx-font-weight: bold;");
        Label data = Estilo.textoSuave("Previsão: " + Formatos.data(o.getDataPrevista()));
        data.setStyle(data.getStyle() + "-fx-font-size: 11px;");

        VBox cartao = new VBox(4, cliente, imovel, valor, data);

        if (o.getStatus() == StatusFunil.PERDIDO && o.getJustificativaPerda() != null) {
            Label motivo = new Label("Motivo: " + o.getJustificativaPerda());
            motivo.setWrapText(true);
            motivo.setStyle("-fx-text-fill: " + Estilo.COR_PERIGO + "; -fx-font-size: 11px;");
            cartao.getChildren().add(motivo);
        }

        // Os botoes aparecem em todos os cartoes. Se a acao nao for permitida
        // (ex.: avancar uma oportunidade ja fechada), o SERVICE bloqueia e explica o motivo.
        Button avancar = Estilo.botaoPequeno("Avançar ▶");
        avancar.setOnAction(e -> Mensagens.executar(() -> oportunidadeService.avancarEtapa(o.getId()), this::atualizar));

        Button perdida = Estilo.botaoPequeno("Perdida");
        perdida.setOnAction(e -> marcarPerdida(o));

        Button alterarValor = Estilo.botaoPequeno("Valor");
        alterarValor.setOnAction(e -> alterarValor(o));

        Button remover = Estilo.botaoPequeno("Remover");
        remover.setOnAction(e -> {
            if (Mensagens.confirmar("Remover a oportunidade de " + cliente.getText() + "?")) {
                Mensagens.executar(() -> oportunidadeService.remover(o.getId()), this::atualizar);
            }
        });

        Button anexos = Estilo.botaoPequeno("Anexos");
        anexos.setOnAction(e -> JanelaAnexos.daOportunidade(getScene().getWindow(), o.getId(),
                "#" + o.getId() + " (" + cliente.getText() + ")"));

        FlowPane botoes = new FlowPane(4, 4, avancar, perdida, alterarValor, anexos);
        // Controle de acesso na interface: so ADMIN ve o botao Remover.
        // (O OportunidadeService tambem recusa, caso a operacao seja chamada de outro jeito.)
        if (usuarioEhAdmin) {
            botoes.getChildren().add(remover);
        }
        botoes.setPadding(new Insets(6, 0, 0, 0));
        cartao.getChildren().add(botoes);

        cartao.setPadding(new Insets(10));
        cartao.setStyle(Estilo.CARTAO + "-fx-border-color: " + Estilo.COR_BORDA + " " + Estilo.COR_BORDA + " "
                + Estilo.COR_BORDA + " " + Estilo.corDoStatus(o.getStatus().name()) + ";"
                + "-fx-border-width: 1 1 1 4;");
        return cartao;
    }

    private void marcarPerdida(Oportunidade o) {
        TextInputDialog dialogo = new TextInputDialog();
        dialogo.setTitle("Marcar como perdida");
        dialogo.setHeaderText("Por que esta oportunidade foi perdida?");
        dialogo.setContentText("Motivo:");
        Optional<String> motivo = dialogo.showAndWait();
        // Se o usuario cancelar, nao faz nada. Se confirmar vazio, o service recusa e explica.
        motivo.ifPresent(m -> Mensagens.executar(() -> oportunidadeService.registrarPerda(o.getId(), m), this::atualizar));
    }

    private void alterarValor(Oportunidade o) {
        TextInputDialog dialogo = new TextInputDialog(Formatos.numeroParaCampo(o.getValorProposta()));
        dialogo.setTitle("Alterar valor da proposta");
        dialogo.setHeaderText("Novo valor da proposta");
        dialogo.setContentText("Valor (R$):");
        Optional<String> texto = dialogo.showAndWait();
        texto.ifPresent(t -> Mensagens.executar(
                () -> oportunidadeService.alterarValor(o.getId(), Formatos.lerNumero(t)), this::atualizar));
    }

    private void novaOportunidade() {
        List<Cliente> clientes = new ArrayList<>();
        List<Imovel> imoveis = new ArrayList<>();
        boolean ok = Mensagens.executar(() -> {
            clientes.addAll(clienteService.listar());
            imoveis.addAll(imovelService.listar());
        }, null);
        if (!ok) {
            return;
        }
        if (clientes.isEmpty() || imoveis.isEmpty()) {
            Mensagens.aviso("Cadastre pelo menos um cliente e um imóvel antes de criar uma oportunidade.");
            return;
        }

        ComboBox<Cliente> campoCliente = comboBox(clientes, Cliente::getNome);
        ComboBox<Imovel> campoImovel = comboBox(imoveis, i -> i.getMorada() + " (" + i.getTipo() + ")");
        TextField campoValor = new TextField();
        campoValor.setPromptText("Ex.: 350000,00");
        DatePicker campoData = new DatePicker(LocalDate.now().plusDays(30));

        // Sugere o valor do imovel quando ele e escolhido.
        campoImovel.setOnAction(e -> {
            Imovel escolhido = campoImovel.getValue();
            if (escolhido != null && campoValor.getText().isBlank()) {
                campoValor.setText(Formatos.numeroParaCampo(escolhido.getValor()));
            }
        });

        Formulario form = new Formulario("Nova oportunidade");
        form.adicionar("Cliente:", campoCliente);
        form.adicionar("Imóvel:", campoImovel);
        form.adicionar("Valor da proposta:", campoValor);
        form.adicionar("Data prevista:", campoData);
        form.aoSalvar(() -> oportunidadeService.criar(
                campoCliente.getValue(),
                campoImovel.getValue(),
                Formatos.lerNumero(campoValor.getText()),
                campoData.getValue()));

        if (form.mostrar()) {
            atualizar();
        }
    }

    /** Cria uma ComboBox que mostra cada item com o texto devolvido pela funcao. */
    static <T> ComboBox<T> comboBox(List<T> itens, Function<T, String> texto) {
        ComboBox<T> combo = new ComboBox<>();
        combo.getItems().addAll(itens);
        combo.setMaxWidth(Double.MAX_VALUE);
        combo.setCellFactory(lista -> new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean vazio) {
                super.updateItem(item, vazio);
                setText(vazio || item == null ? null : texto.apply(item));
            }
        });
        combo.setButtonCell(combo.getCellFactory().call(null));
        return combo;
    }

    /** Texto mais legivel para o nome do status no cabecalho da coluna. */
    private String nomeAmigavel(StatusFunil status) {
        switch (status) {
            case NOVO_LEAD:        return "Novo lead";
            case VISITA_AGENDADA:  return "Visita agendada";
            case PROPOSTA_ENVIADA: return "Proposta enviada";
            case NEGOCIACAO:       return "Negociação";
            case FECHADO_GANHO:    return "Fechado (ganho)";
            case PERDIDO:          return "Perdido";
            default:               return status.name();
        }
    }
}
