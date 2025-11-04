package com.smgame.clientfx.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.scene.Node;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label statusLabel;

    // ======= SỰ KIỆN ĐĂNG NHẬP =======
    @FXML
    private void onLogin() {
        String user = usernameField.getText();
        String pass = passwordField.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            statusLabel.setText("⚠️ Vui lòng nhập đủ thông tin!");
            return;
        }

        // Giả lập đăng nhập thành công
        statusLabel.setText("✅ Đăng nhập thành công!");
        openLobby(user);
    }

    // ======= SỰ KIỆN CHUYỂN SANG MÀN ĐĂNG KÝ =======
    @FXML
    private void onGoRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/smgame/clientfx/views/register.fxml")
            );
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setTitle("Đăng ký tài khoản");
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("❌ Không mở được trang đăng ký!");
        }
    }

    // ======= CHUYỂN SANG MÀN HÌNH LOBBY =======
    private void openLobby(String username) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/smgame/clientfx/views/lobby.fxml")
            );
            Scene scene = new Scene(loader.load());

            // Lấy controller của Lobby để truyền username
            LobbyController controller = loader.getController();
            if (controller != null) {
                controller.setUsername(username);
            }

            Stage stage = (Stage) ((Node) usernameField).getScene().getWindow();
            stage.setTitle("Supermarket Game - " + username);
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("❌ Không mở được sảnh chờ!");
        }
    }
}
