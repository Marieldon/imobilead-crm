package imobilead.view;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Classe principal da interface grafica (JavaFX).
 * Abre a janela e comeca pela tela de login: nenhuma outra tela e acessivel sem autenticacao.
 */
public class App extends Application {

    @Override
    public void start(Stage janela) {
        janela.setTitle("ImobiLead CRM");
        new TelaLogin(janela).mostrar();
        janela.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
