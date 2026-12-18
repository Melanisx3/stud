package photocommentseditor;

import javafx.application.Application;
import javafx.stage.Stage;

public class PhotoCommentsEditor extends Application{

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        PCE_UI pceui = new PCE_UI(stage);
        pceui.makeUI();
        stage.setTitle("Редактор комментариев");
        stage.show();
    }

}
