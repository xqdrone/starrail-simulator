package com.starrail.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class StarRailApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        URL fxmlUrl = StarRailApplication.class.getResource(
                "/fxml/main-view.fxml"
        );

        if (fxmlUrl == null) {
            throw new IllegalStateException(
                    "找不到FXML文件：/fxml/main-view.fxml"
            );  
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);

        Scene scene = new Scene(
                loader.load(),
                1200,
                760
        );

        URL cssUrl = StarRailApplication.class.getResource(
                "/css/application.css"
        );

        if (cssUrl != null) {
            scene.getStylesheets().add(
                    cssUrl.toExternalForm()
            );
        }

        stage.setTitle("星穹铁道行动模拟器");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}