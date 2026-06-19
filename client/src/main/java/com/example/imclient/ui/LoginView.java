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
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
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
        Label brandIcon = new Label("\u2709");
        brandIcon.getStyleClass().add("brand-icon");

        Label title = new Label("\u6821\u56ed\u5373\u65f6\u901a\u4fe1\u7cfb\u7edf");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("\u4f7f\u7528\u9884\u7f6e\u8d26\u53f7\u767b\u5f55\uff0c\u652f\u6301\u79c1\u804a\u3001\u7fa4\u804a\u548c\u6587\u4ef6\u4f20\u8f93");
        subtitle.getStyleClass().add("page-subtitle");

        HBox brandBar = new HBox(16, brandIcon, new VBox(6, title, subtitle));
        brandBar.setAlignment(Pos.CENTER_LEFT);

        TextField serverField = new TextField();
        serverField.getStyleClass().add("input-field");
        serverField.setPromptText("\u670d\u52a1\u5668\u5730\u5740\uff0c\u4f8b\u5982 localhost:8080 \u6216 192.168.1.10:8080");
        serverField.setText(stripHttpPrefix(application.getServerBaseUrl()));

        TextField usernameField = new TextField();
        usernameField.getStyleClass().add("input-field");
        usernameField.setPromptText("\u7528\u6237\u540d");

        PasswordField passwordField = new PasswordField();
        passwordField.getStyleClass().add("input-field");
        passwordField.setPromptText("\u5bc6\u7801");

        Label noticeLabel = new Label("\u8bf7\u8f93\u5165\u9884\u7f6e\u8d26\u53f7\u767b\u5f55");
        noticeLabel.getStyleClass().add("page-subtitle");

        Button loginButton = new Button("\u767b\u5f55\u8fdb\u5165");
        loginButton.getStyleClass().add("primary-button");
        loginButton.setMaxWidth(Double.MAX_VALUE);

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

        VBox form = new VBox(
                12,
                sectionTitle("\u670d\u52a1\u5668\u5730\u5740"),
                serverField,
                sectionTitle("\u7528\u6237\u767b\u5f55"),
                usernameField,
                passwordField,
                loginButton,
                noticeLabel
        );
        form.setFillWidth(true);

        VBox panel = new VBox(24, brandBar, form);
        panel.getStyleClass().add("login-panel");
        panel.setPadding(new Insets(34));
        panel.setMaxWidth(560);

        StackPane root = new StackPane(panel);
        root.getStyleClass().addAll("root-shell", "window-card");
        root.setPadding(new Insets(36));

        Scene scene = new Scene(root, 900, 620);
        attachStyles(scene);
        return scene;
    }

    private Label sectionTitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("brand-title");
        return label;
    }

    private String stripHttpPrefix(String value) {
        if (value == null) {
            return "localhost:8080";
        }
        return value.replaceFirst("^https?://", "");
    }

    private void attachStyles(Scene scene) {
        String css = getClass().getResource("/app.css").toExternalForm();
        if (!scene.getStylesheets().contains(css)) {
            scene.getStylesheets().add(css);
        }
    }
}
