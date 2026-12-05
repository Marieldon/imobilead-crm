package imobilead.view;

import imobilead.model.Anexo;
import imobilead.service.AnexoService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Janela de anexos de um cliente OU de uma oportunidade.
 *
 * A mesma janela serve para os dois casos: quem abre informa de quem sao os anexos
 * usando os metodos de fabrica doCliente(...) e daOportunidade(...).
 * Upload, download e remocao sao pedidos ao AnexoService, que valida tipo/tamanho
 * e delega a copia do arquivo e o registro no banco a camada de persistencia.
 */
public class JanelaAnexos {

    /** Busca a lista de anexos do dono (cliente ou oportunidade). */
    @FunctionalInterface
    private interface Listagem {
        List<Anexo> listar() throws Exception;
    }

    /** Envia um arquivo novo para o dono. */
    @FunctionalInterface
    private interface Envio {
        void enviar(File arquivo) throws Exception;
    }

    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final AnexoService anexoService = new AnexoService();
    private final TableView<Anexo> tabela = Tabelas.nova("Nenhum anexo enviado.");
    private final String titulo;
    private final Listagem listagem;
    private final Envio envio;

    private JanelaAnexos(String titulo, Listagem listagem, Envio envio) {
        this.titulo = titulo;
        this.listagem = listagem;
        this.envio = envio;
    }

    /** Anexos de um cliente. */
    public static void doCliente(Window dona, int idCliente, String nomeCliente) {
        AnexoService s = new AnexoService();
        new JanelaAnexos("Anexos do cliente " + nomeCliente,
                () -> s.listarDoCliente(idCliente),
                arquivo -> s.anexarAoCliente(idCliente, arquivo)).mostrar(dona);
    }

    /** Anexos de uma oportunidade. */
    public static void daOportunidade(Window dona, int idOportunidade, String descricao) {
        AnexoService s = new AnexoService();
        new JanelaAnexos("Anexos da oportunidade " + descricao,
                () -> s.listarDaOportunidade(idOportunidade),
                arquivo -> s.anexarAOportunidade(idOportunidade, arquivo)).mostrar(dona);
    }

    private void mostrar(Window dona) {
        tabela.getColumns().add(Tabelas.coluna("Arquivo", Anexo::getNomeOriginal, 240));
        tabela.getColumns().add(Tabelas.coluna("Tipo", Anexo::getTipo, 70));
        tabela.getColumns().add(Tabelas.coluna("Tamanho", a -> tamanhoLegivel(a.getTamanhoBytes()), 90));
        tabela.getColumns().add(Tabelas.coluna("Enviado em",
                a -> a.getDataEnvio() == null ? "" : a.getDataEnvio().format(DATA_HORA), 130));

        // Duplo clique numa linha = baixar.
        tabela.setRowFactory(t -> {
            TableRow<Anexo> linha = new TableRow<>();
            linha.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !linha.isEmpty()) {
                    baixar(linha.getItem());
                }
            });
            return linha;
        });

        Stage janela = new Stage();
        janela.initOwner(dona);
        janela.initModality(Modality.WINDOW_MODAL);
        janela.setTitle(titulo);

        Button enviar = Estilo.botaoPrimario("+ Enviar arquivo");
        enviar.setOnAction(e -> enviar(janela));
        Button baixar = Estilo.botaoSecundario("Baixar");
        baixar.setOnAction(e -> {
            Anexo a = selecionado();
            if (a != null) {
                baixar(a);
            }
        });
        Button remover = Estilo.botaoPerigo("Remover");
        remover.setOnAction(e -> remover());

        Label tituloTela = Estilo.titulo("Anexos");
        Label dica = Estilo.textoSuave("PDF, JPG ou PNG. Dê dois cliques num arquivo para baixar.");
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox barra = new HBox(10, espaco, baixar, remover, enviar);
        barra.setAlignment(Pos.CENTER_RIGHT);
        for (Button b : new Button[]{baixar, remover, enviar}) {
            b.setMinWidth(Region.USE_PREF_SIZE); // nunca corta o texto do botao
        }

        VBox raiz = new VBox(10, new VBox(2, tituloTela, dica), barra, tabela);
        VBox.setVgrow(tabela, Priority.ALWAYS);
        raiz.setPadding(new Insets(20));
        raiz.setStyle(Estilo.FUNDO_TELA);

        janela.setScene(new Scene(raiz, 720, 420));
        atualizar();
        janela.show();
    }

    private void atualizar() {
        List<Anexo> anexos = new ArrayList<>();
        Mensagens.executar(() -> anexos.addAll(listagem.listar()), null);
        tabela.getItems().setAll(anexos);
    }

    private Anexo selecionado() {
        Anexo a = tabela.getSelectionModel().getSelectedItem();
        if (a == null) {
            Mensagens.aviso("Selecione um anexo na lista.");
        }
        return a;
    }

    private void enviar(Stage janela) {
        FileChooser seletor = new FileChooser();
        seletor.setTitle("Escolher arquivo para anexar");
        seletor.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Documentos (PDF, JPG, PNG)", "*.pdf", "*.jpg", "*.jpeg", "*.png"));
        File arquivo = seletor.showOpenDialog(janela);
        if (arquivo != null) {
            // Validacao de tipo e tamanho fica no service: se recusar, a mensagem aparece.
            Mensagens.executar(() -> envio.enviar(arquivo), this::atualizar);
        }
    }

    private void baixar(Anexo anexo) {
        FileChooser seletor = new FileChooser();
        seletor.setTitle("Salvar anexo como");
        seletor.setInitialFileName(anexo.getNomeOriginal());
        File destino = seletor.showSaveDialog(tabela.getScene().getWindow());
        if (destino != null) {
            boolean ok = Mensagens.executar(() -> anexoService.baixar(anexo.getId(), destino), null);
            if (ok) {
                Mensagens.info("Arquivo salvo em:\n" + destino.getAbsolutePath());
            }
        }
    }

    private void remover() {
        Anexo a = selecionado();
        if (a != null && Mensagens.confirmar("Remover o anexo " + a.getNomeOriginal() + "?")) {
            Mensagens.executar(() -> anexoService.remover(a.getId()), this::atualizar);
        }
    }

    /** 245760 -> "240 KB" */
    private static String tamanhoLegivel(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        if (bytes < 1024 * 1024) {
            return (bytes / 1024) + " KB";
        }
        return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
    }
}
