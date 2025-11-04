package com.smgame.clientfx.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.event.ActionEvent;

public class LobbyController {

    // ====== CÁC THÀNH PHẦN TRONG FXML ======
    @FXML private ListView<String> listPlayers;
    @FXML private ListView<String> listRooms;
    @FXML private Label userLabel;

    // ====== BIẾN LƯU TÊN NGƯỜI CHƠI ======
    private String username;

    // ====== HÀM NHẬN USERNAME TỪ LOGIN ======
    public void setUsername(String username) {
        this.username = username;
        if (userLabel != null) {
            userLabel.setText("👋 Xin chào, " + username);
        }
    }

    // ====== KHỞI TẠO SAU KHI LOAD FXML ======
    @FXML
    private void initialize() {
        // Hiển thị tên người chơi nếu có
        if (username != null && userLabel != null) {
            userLabel.setText("👋 Xin chào, " + username);
        }

        // Tạo dữ liệu giả lập
        listPlayers.getItems().setAll("Player1", "Player2", "Player3");
        listRooms.getItems().setAll("Phòng 1 - Còn chỗ", "Phòng 2 - Đang chơi");
    }

    // ====== NÚT TẠO PHÒNG ======
    @FXML
    private void onCreateRoom(ActionEvent event) {
        System.out.println("[LOBBY] " + username + " tạo phòng mới");
        openGameScene(event, "create");
    }

    // ====== NÚT THAM GIA PHÒNG ======
    @FXML
    private void onJoinRoom(ActionEvent event) {
        System.out.println("[LOBBY] " + username + " tham gia phòng");
        openGameScene(event, "join");
    }

    // ====== NÚT ĐĂNG XUẤT ======
    @FXML
    private void onLogout(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/smgame/clientfx/views/login.fxml")
            );
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("Supermarket Game - Đăng nhập");
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ====== MỞ GIAO DIỆN GAME ======
    private void openGameScene(ActionEvent event, String actionType) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/smgame/clientfx/views/game.fxml")
            );
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            // Set tiêu đề khác nhau nếu tạo hoặc tham gia
            String title = actionType.equals("create")
                    ? "Supermarket Game - Tạo phòng"
                    : "Supermarket Game - Vào phòng";
            stage.setTitle(title);

            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
