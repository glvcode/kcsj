package com.example.imclient;

import com.example.imclient.net.ApiClient;
import com.example.imclient.ui.ChatView;
import com.example.imclient.ui.LoginView;
import javafx.application.Application;
import javafx.stage.Stage;

public class CampusImClientApplication extends Application {

    private String serverBaseUrl = "http://localhost:8080";
    private ApiClient apiClient = new ApiClient(serverBaseUrl);

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("\u6821\u56ed\u5373\u65f6\u901a\u4fe1\u7cfb\u7edf");
        showLogin(primaryStage);
        primaryStage.show();
    }

    public void showLogin(Stage stage) {
        LoginView loginView = new LoginView(stage, this);
        stage.setScene(loginView.createScene());
    }

    public void showChat(Stage stage, String username, String nickname) {
        ChatView chatView = new ChatView(stage, apiClient, this, username, nickname);
        stage.setScene(chatView.createScene());
        chatView.init();
    }

    public ApiClient configureServer(String serverAddress) {
        this.serverBaseUrl = normalizeServerAddress(serverAddress);
        this.apiClient = new ApiClient(this.serverBaseUrl);
        return this.apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public String getServerBaseUrl() {
        return serverBaseUrl;
    }

    public String getWebSocketUrl(String username) {
        String wsBase = serverBaseUrl.replaceFirst("^http://", "ws://").replaceFirst("^https://", "wss://");
        return wsBase + "/ws?username=" + username;
    }

    private String normalizeServerAddress(String serverAddress) {
        String value = serverAddress == null ? "" : serverAddress.trim();
        if (value.isEmpty()) {
            value = "localhost:8080";
        }
        if (!value.startsWith("http://") && !value.startsWith("https://")) {
            value = "http://" + value;
        }
        if (value.endsWith("/")) {
            value = value.substring(0, value.length() - 1);
        }
        return value;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
