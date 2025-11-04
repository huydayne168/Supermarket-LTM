package com.smgame.clientfx.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class RegisterController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label statusLabel;

    // Khi bấm Đăng ký
    @FXML
    private void onRegister() {
        String u = usernameField.getText();
        String p = passwordField.getText();

        if (u.isEmpty() || p.isEmpty()) {
            statusLabel.setText("⚠️ Vui lòng nhập đầy đủ thông tin!");
        } else {
            statusLabel.setText("✅ Đăng ký thành công! Quay lại đăng nhập nhé.");
        }
    }

    // Quay lại màn hình Đăng nhập
    @FXML
    private void onBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/smgame/clientfx/views/login.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setTitle("Supermarket Game - Đăng nhập");
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
