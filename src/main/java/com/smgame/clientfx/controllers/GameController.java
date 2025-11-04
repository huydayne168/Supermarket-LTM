package com.smgame.clientfx.controllers;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;

public class GameController {

    @FXML private Label lblOrder;
    @FXML private Label lblTime;
    @FXML private Label lblScore;
    @FXML private GridPane gridShelves;
    @FXML private ListView<String> cartList;

    private int score = 0;
    private int timeLeft = 30;
    private boolean finished = false;

    @FXML
    public void initialize() {
        // Hiển thị đơn hàng mẫu
        lblOrder.setText("Sữa x2, Táo x1");

        // Tạo sản phẩm demo trong kệ hàng
        addProduct("Sữa", "https://cdn-icons-png.flaticon.com/512/1046/1046784.png", 0, 0);
        addProduct("Táo", "https://cdn-icons-png.flaticon.com/512/415/415682.png", 1, 0);
        addProduct("Bánh mì", "https://cdn-icons-png.flaticon.com/512/1046/1046751.png", 2, 0);

        // Bắt đầu đếm ngược
        startTimer();
    }

    /** Thêm ảnh sản phẩm vào kệ hàng **/
    private void addProduct(String name, String imageUrl, int col, int row) {
        ImageView img = new ImageView(new Image(imageUrl, 80, 80, true, true));
        img.setUserData(name);
        img.setOnMouseClicked(e -> {
            cartList.getItems().add(name);
        });
        gridShelves.add(img, col, row);
    }

    /** Bắt đầu đếm ngược thời gian **/
    private void startTimer() {
        Thread timer = new Thread(() -> {
            while (timeLeft > 0 && !finished) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ignored) {}
                timeLeft--;
                Platform.runLater(() -> lblTime.setText(timeLeft + "s"));
            }
            if (!finished) {
                Platform.runLater(this::onSubmit);
            }
        });
        timer.setDaemon(true);
        timer.start();
    }

    /** Khi nhấn Submit hoặc hết giờ **/
    @FXML
    private void onSubmit() {
        finished = true;
        // Giả lập tính điểm: mỗi sản phẩm chọn được 1 điểm
        score = cartList.getItems().size();
        lblScore.setText(String.valueOf(score));
        cartList.getItems().add("==> Tổng điểm: " + score);
    }

    /** Khi nhấn Thoát game **/
    @FXML
    private void onExit(ActionEvent e) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/smgame/clientfx/views/lobby.fxml")
            );
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Supermarket Game - Sảnh chờ");
            stage.show();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
