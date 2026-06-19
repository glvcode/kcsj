package com.example.imclient.ui;

import com.example.imclient.CampusImClientApplication;
import com.example.imclient.model.ChatMessage;
import com.example.imclient.model.FriendInfo;
import com.example.imclient.model.WsMessage;
import com.example.imclient.net.ApiClient;
import com.example.imclient.net.WebSocketClientManager;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ChatView {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final String TEXT_CURRENT_USER = "\u5f53\u524d\u7528\u6237: ";
    private static final String TEXT_SERVER = "\u670d\u52a1\u5668: ";
    private static final String TEXT_DISCONNECTED = "\u672a\u8fde\u63a5";
    private static final String TEXT_PUBLIC_ROOM = "\u516c\u5171\u804a\u5929\u5ba4";
    private static final String TEXT_ADD_FRIEND = "\u6dfb\u52a0\u597d\u53cb";
    private static final String TEXT_REFRESH_FRIENDS = "\u5237\u65b0\u597d\u53cb";
    private static final String TEXT_REFRESH_FRIENDS_FAIL = "\u5237\u65b0\u597d\u53cb\u5931\u8d25";
    private static final String TEXT_VIEW_HISTORY = "\u67e5\u770b\u5386\u53f2";
    private static final String TEXT_INPUT_MESSAGE = "\u8bf7\u8f93\u5165\u6d88\u606f\u5185\u5bb9";
    private static final String TEXT_SEND_PRIVATE = "\u53d1\u9001\u79c1\u804a";
    private static final String TEXT_SEND_GROUP = "\u53d1\u9001\u7fa4\u804a";
    private static final String TEXT_SEND_FILE = "\u53d1\u9001\u6587\u4ef6";
    private static final String TEXT_TITLE = "\u6821\u56ed\u5373\u65f6\u901a\u4fe1\u7cfb\u7edf";
    private static final String TEXT_WS_CONNECTED = "WebSocket \u5df2\u8fde\u63a5";
    private static final String TEXT_WS_CLOSED = "WebSocket \u5df2\u5173\u95ed: ";
    private static final String TEXT_WS_ERROR = "WebSocket \u9519\u8bef: ";
    private static final String TEXT_CONNECT_ERROR = "\u8fde\u63a5\u9519\u8bef";
    private static final String TEXT_CONNECT_FAIL = "WebSocket \u8fde\u63a5\u5931\u8d25: ";
    private static final String TEXT_MARK_READ_FAIL = "\u6807\u8bb0\u5df2\u8bfb\u5931\u8d25";
    private static final String TEXT_SYSTEM_PREFIX = "[\u7cfb\u7edf] ";
    private static final String TEXT_HINT = "\u63d0\u793a";
    private static final String TEXT_MESSAGE_ERROR = "\u6d88\u606f\u9519\u8bef";
    private static final String TEXT_PARSE_MESSAGE_FAIL = "\u89e3\u6790\u6d88\u606f\u5931\u8d25: ";
    private static final String TEXT_CURRENT_CHAT = "\u5f53\u524d\u4f1a\u8bdd: ";
    private static final String TEXT_LOAD_HISTORY_FAIL = "\u52a0\u8f7d\u5386\u53f2\u5931\u8d25";
    private static final String TEXT_SELECT_FRIEND_FIRST = "\u8bf7\u5148\u9009\u62e9\u4e00\u4e2a\u597d\u53cb";
    private static final String TEXT_ME = "\u6211";
    private static final String TEXT_UNREAD = " [\u672a\u8bfb]";
    private static final String TEXT_SEND_FAIL = "\u53d1\u9001\u5931\u8d25";
    private static final String TEXT_SELECT_PRIVATE_BEFORE_FILE = "\u8bf7\u9009\u62e9\u79c1\u804a\u597d\u53cb\u540e\u518d\u53d1\u9001\u6587\u4ef6";
    private static final String TEXT_FILE_ERROR = "\u6587\u4ef6\u9519\u8bef";
    private static final String TEXT_FILE_NOT_FOUND = "\u6587\u4ef6\u4e0d\u5b58\u5728";
    private static final String TEXT_UPLOADING = "\u6587\u4ef6\u4e0a\u4f20\u4e2d...";
    private static final String TEXT_UPLOAD_FAIL = "\u4e0a\u4f20\u5931\u8d25";
    private static final String TEXT_FILE_SENT = "[\u7cfb\u7edf] \u6587\u4ef6\u5df2\u53d1\u9001: ";
    private static final String TEXT_UPLOAD_SUCCESS = "\u4e0a\u4f20\u6210\u529f";
    private static final String TEXT_FILE_NOTICE = "\u6587\u4ef6\u901a\u77e5";
    private static final String TEXT_RECEIVED_FILE = "\u6536\u5230\u6587\u4ef6";
    private static final String TEXT_DOWNLOAD_QUESTION = "\uff0c\u662f\u5426\u4e0b\u8f7d\uff1f";
    private static final String TEXT_DOWNLOADING = "\u6587\u4ef6\u4e0b\u8f7d\u4e2d...";
    private static final String TEXT_DOWNLOAD_SUCCESS = "\u4e0b\u8f7d\u6210\u529f";
    private static final String TEXT_FILE_SAVED_TO = "\u6587\u4ef6\u5df2\u4fdd\u5b58\u5230: ";
    private static final String TEXT_FILE_DOWNLOADED = "[\u7cfb\u7edf] \u5df2\u4e0b\u8f7d\u6587\u4ef6: ";
    private static final String TEXT_DOWNLOAD_FAIL = "\u4e0b\u8f7d\u5931\u8d25";
    private static final String TEXT_INPUT_FRIEND_USERNAME = "\u8f93\u5165\u8981\u6dfb\u52a0\u7684\u7528\u6237\u540d";
    private static final String TEXT_USERNAME = "\u7528\u6237\u540d:";
    private static final String TEXT_ADD_FRIEND_FAIL = "\u6dfb\u52a0\u597d\u53cb\u5931\u8d25";
    private static final String TEXT_LOAD_FRIENDS_FAIL = "\u52a0\u8f7d\u597d\u53cb\u5931\u8d25: ";
    private static final String TEXT_READ = " [\u5df2\u8bfb]";
    private static final String TEXT_OPERATION_FAIL = "\u64cd\u4f5c\u5931\u8d25";

    private final Stage stage;
    private final ApiClient apiClient;
    private final CampusImClientApplication application;
    private final String currentUser;
    private final String nickname;

    private final ObservableList<FriendInfo> friends = FXCollections.observableArrayList();
    private final Set<String> onlineUsers = ConcurrentHashMap.newKeySet();

    private ListView<FriendInfo> friendListView;
    private TextArea chatArea;
    private TextField inputField;
    private Label headerLabel;
    private Label statusLabel;

    private String currentTarget;
    private boolean groupMode;
    private WebSocketClientManager webSocketClientManager;

    public ChatView(Stage stage,
                    ApiClient apiClient,
                    CampusImClientApplication application,
                    String currentUser,
                    String nickname) {
        this.stage = stage;
        this.apiClient = apiClient;
        this.application = application;
        this.currentUser = currentUser;
        this.nickname = nickname;
    }

    public Scene createScene() {
        headerLabel = new Label(TEXT_CURRENT_USER + nickname + " (" + currentUser + ")  " + TEXT_SERVER + application.getServerBaseUrl());
        statusLabel = new Label(TEXT_DISCONNECTED);

        Button groupButton = new Button(TEXT_PUBLIC_ROOM);
        groupButton.setMaxWidth(Double.MAX_VALUE);
        groupButton.setOnAction(event -> switchToGroup());

        friendListView = new ListView<>(friends);
        friendListView.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(FriendInfo item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.toString());
            }
        });
        friendListView.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                switchToFriend(newValue);
            }
        });

        Button addFriendButton = new Button(TEXT_ADD_FRIEND);
        addFriendButton.setMaxWidth(Double.MAX_VALUE);
        addFriendButton.setOnAction(event -> addFriend());

        Button refreshButton = new Button(TEXT_REFRESH_FRIENDS);
        refreshButton.setMaxWidth(Double.MAX_VALUE);
        refreshButton.setOnAction(event -> runAsync(this::loadFriends, TEXT_REFRESH_FRIENDS_FAIL));

        Button historyButton = new Button(TEXT_VIEW_HISTORY);
        historyButton.setMaxWidth(Double.MAX_VALUE);
        historyButton.setOnAction(event -> reloadCurrentHistory());

        VBox leftPane = new VBox(10, groupButton, friendListView, addFriendButton, refreshButton, historyButton);
        leftPane.setPadding(new Insets(10));
        leftPane.setPrefWidth(280);
        VBox.setVgrow(friendListView, Priority.ALWAYS);

        chatArea = new TextArea();
        chatArea.setEditable(false);
        chatArea.setWrapText(true);

        inputField = new TextField();
        inputField.setPromptText(TEXT_INPUT_MESSAGE);
        HBox.setHgrow(inputField, Priority.ALWAYS);

        Button sendPrivateButton = new Button(TEXT_SEND_PRIVATE);
        sendPrivateButton.setOnAction(event -> sendPrivateMessage());

        Button sendGroupButton = new Button(TEXT_SEND_GROUP);
        sendGroupButton.setOnAction(event -> sendGroupMessage());

        Button sendFileButton = new Button(TEXT_SEND_FILE);
        sendFileButton.setOnAction(event -> sendFile());

        HBox bottomBar = new HBox(10, inputField, sendPrivateButton, sendGroupButton, sendFileButton);
        bottomBar.setPadding(new Insets(10));
        bottomBar.setAlignment(Pos.CENTER_LEFT);

        VBox centerTop = new VBox(6, headerLabel, statusLabel);
        centerTop.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setLeft(leftPane);
        root.setTop(centerTop);
        root.setCenter(chatArea);
        root.setBottom(bottomBar);
        return new Scene(root, 980, 640);
    }

    public void init() {
        stage.setTitle(TEXT_TITLE + " - " + currentUser);
        stage.setOnCloseRequest(event -> {
            if (webSocketClientManager != null) {
                webSocketClientManager.close();
            }
        });
        loadFriends();
        connectWebSocket();
    }

    private void connectWebSocket() {
        webSocketClientManager = new WebSocketClientManager(application.getWebSocketUrl(currentUser), new WebSocketClientManager.Listener() {
            @Override
            public void onOpen() {
                Platform.runLater(() -> statusLabel.setText(TEXT_WS_CONNECTED));
            }

            @Override
            public void onMessage(String text) {
                Platform.runLater(() -> handleWsMessage(text));
            }

            @Override
            public void onClose(String reason) {
                Platform.runLater(() -> statusLabel.setText(TEXT_WS_CLOSED + reason));
            }

            @Override
            public void onError(String message) {
                Platform.runLater(() -> {
                    statusLabel.setText(TEXT_WS_ERROR + message);
                    showAlert(Alert.AlertType.ERROR, TEXT_CONNECT_ERROR, TEXT_CONNECT_FAIL + message);
                });
            }
        });
        webSocketClientManager.connect();
    }

    private void handleWsMessage(String text) {
        try {
            WsMessage message = apiClient.fromJson(text);
            switch (message.getType()) {
                case "ONLINE_USERS" -> {
                    onlineUsers.clear();
                    if (message.getUsers() != null) {
                        onlineUsers.addAll(message.getUsers());
                    }
                    loadFriends();
                }
                case "PRIVATE" -> {
                    if (!groupMode && message.getSender().equals(currentTarget)) {
                        appendLine(formatWsMessage(message));
                        runAsync(() -> {
                            apiClient.markRead(currentUser, message.getSender());
                            loadFriends();
                        }, TEXT_MARK_READ_FAIL);
                    }
                    loadFriends();
                }
                case "GROUP" -> {
                    if (groupMode) {
                        appendLine(formatWsMessage(message));
                    }
                }
                case "READ_NOTICE" -> {
                    appendLine(TEXT_SYSTEM_PREFIX + message.getContent());
                    if (!groupMode && message.getSender() != null && message.getSender().equals(currentTarget)) {
                        reloadCurrentHistory();
                    }
                    loadFriends();
                }
                case "FILE_NOTICE" -> handleFileNotice(message);
                case "ERROR" -> showAlert(Alert.AlertType.INFORMATION, TEXT_HINT, message.getContent());
                default -> {
                }
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, TEXT_MESSAGE_ERROR, TEXT_PARSE_MESSAGE_FAIL + e.getMessage());
        }
    }

    private void switchToFriend(FriendInfo friend) {
        groupMode = false;
        currentTarget = friend.getUsername();
        headerLabel.setText(TEXT_CURRENT_CHAT + friend.getDisplayName() + " (" + friend.getUsername() + ")");
        reloadCurrentHistory();
        runAsync(() -> {
            apiClient.markRead(currentUser, currentTarget);
            loadFriends();
        }, TEXT_MARK_READ_FAIL);
    }

    private void switchToGroup() {
        groupMode = true;
        currentTarget = "ALL";
        friendListView.getSelectionModel().clearSelection();
        headerLabel.setText(TEXT_CURRENT_CHAT + TEXT_PUBLIC_ROOM);
        reloadCurrentHistory();
    }

    private void reloadCurrentHistory() {
        runAsync(() -> {
            if (groupMode) {
                List<ChatMessage> messages = apiClient.getGroupHistory();
                Platform.runLater(() -> renderHistory(messages));
            } else if (currentTarget != null && !currentTarget.isBlank()) {
                List<ChatMessage> messages = apiClient.getPrivateHistory(currentUser, currentTarget);
                Platform.runLater(() -> renderHistory(messages));
            }
        }, TEXT_LOAD_HISTORY_FAIL);
    }

    private void renderHistory(List<ChatMessage> messages) {
        chatArea.clear();
        for (ChatMessage message : messages) {
            chatArea.appendText(formatHistoryMessage(message) + System.lineSeparator());
        }
    }

    private void sendPrivateMessage() {
        String content = inputField.getText().trim();
        if (currentTarget == null || groupMode) {
            showAlert(Alert.AlertType.INFORMATION, TEXT_HINT, TEXT_SELECT_FRIEND_FIRST);
            return;
        }
        if (content.isBlank()) {
            return;
        }
        WsMessage message = new WsMessage();
        message.setType("PRIVATE");
        message.setSender(currentUser);
        message.setReceiver(currentTarget);
        message.setContent(content);
        try {
            webSocketClientManager.send(apiClient.toJson(message));
            appendLine("[" + nowString() + "] " + TEXT_ME + " -> " + currentTarget + ": " + content + TEXT_UNREAD);
            inputField.clear();
            loadFriends();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, TEXT_SEND_FAIL, e.getMessage());
        }
    }

    private void sendGroupMessage() {
        String content = inputField.getText().trim();
        if (content.isBlank()) {
            return;
        }
        WsMessage message = new WsMessage();
        message.setType("GROUP");
        message.setSender(currentUser);
        message.setReceiver("ALL");
        message.setContent(content);
        try {
            webSocketClientManager.send(apiClient.toJson(message));
            if (groupMode) {
                appendLine("[" + nowString() + "] " + TEXT_ME + ": " + content);
            }
            inputField.clear();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, TEXT_SEND_FAIL, e.getMessage());
        }
    }

    private void sendFile() {
        if (currentTarget == null || groupMode) {
            showAlert(Alert.AlertType.INFORMATION, TEXT_HINT, TEXT_SELECT_PRIVATE_BEFORE_FILE);
            return;
        }
        FileChooser chooser = new FileChooser();
        File file = chooser.showOpenDialog(stage);
        if (file == null) {
            return;
        }
        if (!file.exists()) {
            showAlert(Alert.AlertType.ERROR, TEXT_FILE_ERROR, TEXT_FILE_NOT_FOUND);
            return;
        }

        ProgressDialog dialog = new ProgressDialog(stage, TEXT_UPLOADING);
        dialog.show();
        apiClient.uploadFile(currentUser, currentTarget, file, progress -> Platform.runLater(() -> dialog.update(progress)),
                new Callback() {
                    @Override
                    public void onFailure(Call call, IOException e) {
                        Platform.runLater(() -> {
                            dialog.close();
                            showAlert(Alert.AlertType.ERROR, TEXT_UPLOAD_FAIL, e.getMessage());
                        });
                    }

                    @Override
                    public void onResponse(Call call, Response response) throws IOException {
                        ApiClient.FileUploadResult result = null;
                        String message;
                        try {
                            var apiResponse = apiClient.parseUploadResponse(response);
                            if (!apiResponse.isSuccess()) {
                                throw new IOException(apiResponse.getMessage());
                            }
                            result = apiResponse.getData();
                            message = apiResponse.getMessage();
                        } catch (Exception e) {
                            message = e.getMessage();
                        } finally {
                            response.close();
                        }
                        ApiClient.FileUploadResult finalResult = result;
                        String finalMessage = message;
                        Platform.runLater(() -> {
                            dialog.close();
                            if (finalResult != null) {
                                appendLine(TEXT_FILE_SENT + finalResult.getOriginalName());
                                showAlert(Alert.AlertType.INFORMATION, TEXT_UPLOAD_SUCCESS, finalMessage);
                            } else {
                                showAlert(Alert.AlertType.ERROR, TEXT_UPLOAD_FAIL, finalMessage);
                            }
                        });
                    }
                });
    }

    private void handleFileNotice(WsMessage message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(TEXT_FILE_NOTICE);
        alert.setHeaderText(TEXT_RECEIVED_FILE);
        alert.setContentText(message.getContent() + TEXT_DOWNLOAD_QUESTION);
        Optional<javafx.scene.control.ButtonType> result = alert.showAndWait();
        if (result.isEmpty() || result.get() != javafx.scene.control.ButtonType.OK) {
            return;
        }

        ProgressDialog dialog = new ProgressDialog(stage, TEXT_DOWNLOADING);
        dialog.show();
        new Thread(() -> {
            try {
                Path target = Paths.get("downloads", currentUser, message.getFileName());
                apiClient.downloadFile(message.getFileId(), target, progress -> Platform.runLater(() -> dialog.update(progress)));
                Platform.runLater(() -> {
                    dialog.close();
                    showAlert(Alert.AlertType.INFORMATION, TEXT_DOWNLOAD_SUCCESS, TEXT_FILE_SAVED_TO + target.toAbsolutePath());
                    appendLine(TEXT_FILE_DOWNLOADED + message.getFileName());
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    dialog.close();
                    showAlert(Alert.AlertType.ERROR, TEXT_DOWNLOAD_FAIL, e.getMessage());
                });
            }
        }, "download-thread").start();
    }

    private void addFriend() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(TEXT_ADD_FRIEND);
        dialog.setHeaderText(TEXT_INPUT_FRIEND_USERNAME);
        dialog.setContentText(TEXT_USERNAME);
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(friendUsername -> runAsync(() -> {
            String message = apiClient.addFriend(currentUser, friendUsername.trim());
            loadFriends();
            Platform.runLater(() -> showAlert(Alert.AlertType.INFORMATION, TEXT_ADD_FRIEND, message));
        }, TEXT_ADD_FRIEND_FAIL));
    }

    private void loadFriends() {
        if (Platform.isFxApplicationThread()) {
            new Thread(this::loadFriends, "load-friends-thread").start();
            return;
        }
        try {
            List<FriendInfo> friendInfos = apiClient.getFriends(currentUser);
            for (FriendInfo friendInfo : friendInfos) {
                friendInfo.setOnline(onlineUsers.contains(friendInfo.getUsername()));
            }
            Platform.runLater(() -> friends.setAll(friendInfos));
        } catch (Exception e) {
            Platform.runLater(() -> statusLabel.setText(TEXT_LOAD_FRIENDS_FAIL + e.getMessage()));
        }
    }

    private void appendLine(String text) {
        chatArea.appendText(text + System.lineSeparator());
    }

    private String formatHistoryMessage(ChatMessage message) {
        String time = message.getCreateTime() == null ? nowString() : message.getCreateTime().format(FORMATTER);
        if ("GROUP".equals(message.getType())) {
            return "[" + time + "] " + message.getSender() + ": " + message.getContent();
        }
        String readFlag = currentUser.equals(message.getSender())
                ? (message.getIsRead() != null && message.getIsRead() == 1 ? TEXT_READ : TEXT_UNREAD)
                : "";
        return "[" + time + "] " + message.getSender() + " -> " + message.getReceiver() + ": " + message.getContent() + readFlag;
    }

    private String formatWsMessage(WsMessage message) {
        String time = message.getCreateTime() == null ? nowString() : message.getCreateTime();
        if ("GROUP".equals(message.getType())) {
            return "[" + time + "] " + message.getSender() + ": " + message.getContent();
        }
        String readFlag = currentUser.equals(message.getSender())
                ? (Boolean.TRUE.equals(message.getRead()) ? TEXT_READ : TEXT_UNREAD)
                : "";
        return "[" + time + "] " + message.getSender() + " -> " + message.getReceiver() + ": " + message.getContent() + readFlag;
    }

    private String nowString() {
        return LocalDateTime.now().format(FORMATTER);
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void runAsync(TaskAction action, String failPrefix) {
        new Thread(() -> {
            try {
                action.run();
            } catch (Exception e) {
                Platform.runLater(() -> showAlert(Alert.AlertType.ERROR, TEXT_OPERATION_FAIL, failPrefix + ": " + e.getMessage()));
            }
        }, "chat-action-thread").start();
    }

    @FunctionalInterface
    private interface TaskAction {
        void run() throws Exception;
    }

    private static class ProgressDialog {
        private final Stage dialogStage;
        private final ProgressBar progressBar;

        private ProgressDialog(Stage owner, String title) {
            this.dialogStage = new Stage(StageStyle.UTILITY);
            this.dialogStage.initOwner(owner);
            this.dialogStage.initModality(Modality.APPLICATION_MODAL);
            this.dialogStage.setTitle(title);
            this.progressBar = new ProgressBar(0);
            this.progressBar.setPrefWidth(260);
            VBox root = new VBox(10, new Label(title), progressBar);
            root.setAlignment(Pos.CENTER);
            root.setPadding(new Insets(20));
            this.dialogStage.setScene(new Scene(root, 320, 120));
        }

        private void show() {
            dialogStage.show();
        }

        private void update(double progress) {
            progressBar.setProgress(progress);
        }

        private void close() {
            dialogStage.close();
        }
    }
}
