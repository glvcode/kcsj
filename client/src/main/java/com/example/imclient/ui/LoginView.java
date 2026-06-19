package com.example.imclient.ui;

import com.example.imclient.CampusImClientApplication;
import com.example.imclient.model.LoginResponse;
import com.example.imclient.net.ApiClient;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginView {

    private final Stage stage;
    private final CampusImClientApplication application;

    public LoginView(Stage stage, CampusImClientApplication application) {
        this.stage = stage;
        this.application = application;
    }

    public Scene createScene() {
        TextField serverField = new TextField();
        serverField.setPromptText("\u670d\u52a1\u5668\u5730\u5740\uff0c\u4f8b\u5982 localhost:8080 \u6216 192.168.1.10:8080");
        serverField.setText(stripHttpPrefix(application.getServerBaseUrl()));

        TextField usernameField = new TextField();
        usernameField.setPromptText("\u7528\u6237\u540d");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("\u5bc6\u7801");

        Label noticeLabel = new Label("\u8bf7\u8f93\u5165\u9884\u7f6e\u8d26\u53f7\u767b\u5f55");
        Button loginButton = new Button("\u767b\u5f55");

        loginButton.setOnAction(event -> {
            loginButton.setDisable(true);
            noticeLabel.setText("\u767b\u5f55\u4e2d...");
            ApiClient apiClient = application.configureServer(serverField.getText().trim());
            new Thread(() -> {
                try {
                    LoginResponse response = apiClient.login(usernameField.getText().trim(), passwordField.getText());
                    Platform.runLater(() -> application.showChat(stage, response.getUsername(), response.getNickname()));
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        noticeLabel.setText("\u767b\u5f55\u5931\u8d25: " + e.getMessage());
                        loginButton.setDisable(false);
                    });
                }
            }, "login-thread").start();
        });

        VBox root = new VBox(
                12,
                new Label("\u6821\u56ed\u5373\u65f6\u901a\u4fe1\u7cfb\u7edf"),
                new Label("\u670d\u52a1\u5668\u5730\u5740"),
                serverField,
                usernameField,
                passwordField,
                loginButton,
                noticeLabel
        );
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);
        root.setPrefSize(420, 320);
        return new Scene(root);
    }

    private String stripHttpPrefix(String value) {
        if (value == null) {
            return "localhost:8080";
        }
        return value.replaceFirst("^https?://", "");
    }
}
