package imobilead.view;

import javafx.scene.control.Button;
import javafx.scene.control.Label;

/**
 * Cores e estilos visuais usados por todas as telas.
 * Centralizar aqui evita repetir o mesmo CSS em cada classe da interface.
 */
public final class Estilo {

    private Estilo() { }

    // Paleta
    public static final String COR_PRIMARIA = "#1F5F8B";
    public static final String COR_PRIMARIA_ESCURA = "#174A6D";
    public static final String COR_FUNDO = "#F4F6F8";
    public static final String COR_BORDA = "#D9DEE3";
    public static final String COR_TEXTO = "#1E2A35";
    public static final String COR_TEXTO_SUAVE = "#5F6B76";
    public static final String COR_PERIGO = "#B3261E";

    public static final String FUNDO_TELA = "-fx-background-color: " + COR_FUNDO + ";";

    public static final String CARTAO = "-fx-background-color: white;"
            + "-fx-background-radius: 8;"
            + "-fx-border-color: " + COR_BORDA + ";"
            + "-fx-border-radius: 8;";

    public static final String BARRA_LATERAL = "-fx-background-color: " + COR_PRIMARIA_ESCURA + ";";

    /** Botao principal (acao mais importante da tela). */
    public static Button botaoPrimario(String texto) {
        Button b = new Button(texto);
        b.setStyle("-fx-background-color: " + COR_PRIMARIA + "; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 7 14; -fx-cursor: hand;");
        return b;
    }

    /** Botao secundario (acoes comuns). */
    public static Button botaoSecundario(String texto) {
        Button b = new Button(texto);
        b.setStyle("-fx-background-color: white; -fx-text-fill: " + COR_TEXTO + ";"
                + "-fx-border-color: " + COR_BORDA + "; -fx-border-radius: 6; -fx-background-radius: 6;"
                + "-fx-padding: 7 14; -fx-cursor: hand;");
        return b;
    }

    /** Botao para acoes destrutivas (remover). */
    public static Button botaoPerigo(String texto) {
        Button b = new Button(texto);
        b.setStyle("-fx-background-color: white; -fx-text-fill: " + COR_PERIGO + ";"
                + "-fx-border-color: " + COR_PERIGO + "; -fx-border-radius: 6; -fx-background-radius: 6;"
                + "-fx-padding: 7 14; -fx-cursor: hand;");
        return b;
    }

    /** Botao pequeno usado dentro dos cartoes do funil. */
    public static Button botaoPequeno(String texto) {
        Button b = new Button(texto);
        b.setStyle("-fx-background-color: " + COR_FUNDO + "; -fx-text-fill: " + COR_TEXTO + ";"
                + "-fx-font-size: 11px; -fx-background-radius: 4; -fx-padding: 3 7; -fx-cursor: hand;");
        return b;
    }

    /** Botao da barra lateral de navegacao. */
    public static Button botaoMenu(String texto) {
        Button b = new Button(texto);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setStyle(estiloMenu(false));
        return b;
    }

    public static String estiloMenu(boolean selecionado) {
        return "-fx-background-color: " + (selecionado ? COR_PRIMARIA : "transparent") + ";"
                + "-fx-text-fill: white; -fx-font-size: 14px; -fx-alignment: center-left;"
                + "-fx-padding: 10 16; -fx-background-radius: 6; -fx-cursor: hand;";
    }

    /** Titulo grande de cada painel. */
    public static Label titulo(String texto) {
        Label l = new Label(texto);
        l.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + COR_TEXTO + ";");
        return l;
    }

    /** Texto auxiliar em cinza. */
    public static Label textoSuave(String texto) {
        Label l = new Label(texto);
        l.setStyle("-fx-text-fill: " + COR_TEXTO_SUAVE + ";");
        return l;
    }

    /** Cor de destaque de cada coluna do funil, pelo nome do status. */
    public static String corDoStatus(String nomeStatus) {
        switch (nomeStatus) {
            case "NOVO_LEAD":        return "#5B8DEF";
            case "VISITA_AGENDADA":  return "#7B61FF";
            case "PROPOSTA_ENVIADA": return "#E0A100";
            case "NEGOCIACAO":       return "#E07B00";
            case "FECHADO_GANHO":    return "#2E9E5B";
            case "PERDIDO":          return "#B3261E";
            default:                 return COR_PRIMARIA;
        }
    }
}
