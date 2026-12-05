package imobilead.view;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.function.Function;

/**
 * Ajudantes para montar tabelas (TableView) com pouco codigo.
 * Cada coluna recebe uma Function (lambda) que diz qual texto mostrar para cada objeto,
 * por exemplo: Tabelas.coluna("Nome", Cliente::getNome, 200).
 */
public final class Tabelas {

    private Tabelas() { }

    public static <T> TableColumn<T, String> coluna(String titulo, Function<T, String> valor, double largura) {
        TableColumn<T, String> coluna = new TableColumn<>(titulo);
        coluna.setCellValueFactory(linha -> {
            String texto = valor.apply(linha.getValue());
            return new SimpleStringProperty(texto == null ? "" : texto);
        });
        coluna.setPrefWidth(largura);
        return coluna;
    }

    public static <T> TableView<T> nova(String textoVazio) {
        TableView<T> tabela = new TableView<>();
        tabela.setPlaceholder(new Label(textoVazio));
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        return tabela;
    }
}
