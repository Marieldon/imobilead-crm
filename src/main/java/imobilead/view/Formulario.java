package imobilead.view;

import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

import java.util.Optional;

/**
 * Janela de formulario reutilizavel (cadastro e edicao).
 *
 * Funcionamento: ao clicar em "Salvar", a acao configurada em aoSalvar(...) e executada.
 * Se o service recusar (ex.: campo obrigatorio vazio), a mensagem aparece e o formulario
 * continua aberto com os dados digitados, para o usuario corrigir.
 */
public class Formulario {

    private final Dialog<ButtonType> dialogo = new Dialog<>();
    private final GridPane grade = new GridPane();
    private final ButtonType botaoSalvar = new ButtonType("Salvar", ButtonBar.ButtonData.OK_DONE);
    private int linha = 0;

    public Formulario(String titulo) {
        dialogo.setTitle(titulo);
        dialogo.setHeaderText(titulo);
        dialogo.getDialogPane().getButtonTypes().addAll(botaoSalvar, ButtonType.CANCEL);

        grade.setHgap(12);
        grade.setVgap(10);
        grade.setPadding(new Insets(16));
        ColumnConstraints colunaRotulo = new ColumnConstraints();
        ColumnConstraints colunaCampo = new ColumnConstraints();
        colunaCampo.setHgrow(Priority.ALWAYS);
        colunaCampo.setMinWidth(280);
        grade.getColumnConstraints().addAll(colunaRotulo, colunaCampo);
        dialogo.getDialogPane().setContent(grade);
    }

    /** Adiciona uma linha "Rotulo: [campo]". */
    public void adicionar(String rotulo, Node campo) {
        grade.add(new Label(rotulo), 0, linha);
        grade.add(campo, 1, linha);
        linha++;
    }

    /** Mesma coisa, mas com um rotulo que a tela pode alterar depois. */
    public void adicionar(Label rotulo, Node campo) {
        grade.add(rotulo, 0, linha);
        grade.add(campo, 1, linha);
        linha++;
    }

    /** Adiciona um elemento ocupando a linha inteira (ex.: a foto). */
    public void adicionarLinhaInteira(Node elemento) {
        grade.add(elemento, 0, linha, 2, 1);
        linha++;
    }

    /**
     * Define o que acontece ao clicar em Salvar. Se a acao falhar,
     * o evento e consumido e a janela NAO fecha.
     */
    public void aoSalvar(Mensagens.Acao acao) {
        Button salvar = (Button) dialogo.getDialogPane().lookupButton(botaoSalvar);
        salvar.addEventFilter(ActionEvent.ACTION, evento -> {
            boolean deuCerto = Mensagens.executar(acao, null);
            if (!deuCerto) {
                evento.consume(); // mantem o formulario aberto
            }
        });
    }

    /** Abre a janela e espera. Devolve true se o usuario salvou com sucesso. */
    public boolean mostrar() {
        Optional<ButtonType> resultado = dialogo.showAndWait();
        return resultado.isPresent() && resultado.get() == botaoSalvar;
    }
}
