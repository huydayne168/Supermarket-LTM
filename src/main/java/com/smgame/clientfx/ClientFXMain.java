package com.smgame.clientfx;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ClientFXMain extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Load file FXML từ resources
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/com/smgame/clientfx/views/login.fxml")
        );

        // Tạo scene từ FXML
        Scene scene = new Scene(loader.load());

        // Thêm CSS từ resources
        scene.getStylesheets().add(
            getClass().getResource("/com/smgame/clientfx/views/styles/style.css").toExternalForm()
        );

        // Cấu hình stage (cửa sổ)
        stage.setTitle("Supermarket Game - Đăng nhập");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
