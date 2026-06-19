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
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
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

    private static final String TEXT_CURRENT_USER = "\u5f53\u524d\u7528\u6237\uff1a";
    private static final String TEXT_SERVER = "\u670d\u52a1\u5668\uff1a";
    private static final String TEXT_DISCONNECTED = "WebSocket \u672a\u8fde\u63a5";
    private static final String TEXT_PUBLIC_ROOM = "\u516c\u5171\u804a\u5929\u5ba4";
    private static final String TEXT_SEARCH = "\u641c\u7d22\u8054\u7cfb\u4eba";
    private static final String TEXT_FRIENDS = "\u597d\u53cb\u5217\u8868";
    private static final String TEXT_ADD_FRIEND = "\u6dfb\u52a0\u597d\u53cb";
    private static final String TEXT_REFRESH_FRIENDS = "\u5237\u65b0\u597d\u53cb";
    private static final String TEXT_VIEW_HISTORY = "\u67e5\u770b\u5386\u53f2";
    private static final String TEXT_INPUT_MESSAGE = "\u8f93\u5165\u6d88\u606f\uff0c\u6309 Enter \u53d1\u9001\uff08Shift + Enter \u6362\u884c\uff09";
    private static final String TEXT_SEND_PRIVATE = "\u53d1\u9001\u79c1\u804a";
    private static final String TEXT_SEND_GROUP = "\u53d1\u9001\u7fa4\u804a";
    private static final String TEXT_SEND_FILE = "\u53d1\u9001\u6587\u4ef6";
    private static final String TEXT_SEND = "\u53d1\u9001";
    private static final String TEXT_TITLE = "\u6821\u56ed\u5373\u65f6\u901a\u4fe1\u7cfb\u7edf";
    private static final String TEXT_WS_CONNECTED = "\u25cf WebSocket \u5df2\u8fde\u63a5";
    private static final String TEXT_WS_CLOSED = "WebSocket \u5df2\u5173\u95ed\uff1a";
    private static final String TEXT_WS_ERROR = "WebSocket \u9519\u8bef\uff1a";
    private static final String TEXT_CONNECT_ERROR = "\u8fde\u63a5\u9519\u8bef";
    private static final String TEXT_CONNECT_FAIL = "WebSocket \u8fde\u63a5\u5931\u8d25\uff1a";
    private static final String TEXT_MARK_READ_FAIL = "\u6807\u8bb0\u5df2\u8bfb\u5931\u8d25";
    private static final String TEXT_HINT = "\u63d0\u793a";
    private static final String TEXT_MESSAGE_ERROR = "\u6d88\u606f\u9519\u8bef";
    private static final String TEXT_PARSE_MESSAGE_FAIL = "\u89e3\u6790\u6d88\u606f\u5931\u8d25\uff1a";
    private static final String TEXT_LOAD_HISTORY_FAIL = "\u52a0\u8f7d\u5386\u53f2\u5931\u8d25";
    private static final String TEXT_SELECT_FRIEND_FIRST = "\u8bf7\u5148\u9009\u62e9\u4e00\u4e2a\u597d\u53cb";
    private static final String TEXT_ME = "\u6211";
    private static final String TEXT_UNREAD = "\u672a\u8bfb";
    private static final String TEXT_SEND_FAIL = "\u53d1\u9001\u5931\u8d25";
    private static final String TEXT_SELECT_PRIVATE_BEFORE_FILE = "\u8bf7\u9009\u62e9\u79c1\u804a\u597d\u53cb\u540e\u518d\u53d1\u9001\u6587\u4ef6";
    private static final String TEXT_FILE_ERROR = "\u6587\u4ef6\u9519\u8bef";
    private static final String TEXT_FILE_NOT_FOUND = "\u6587\u4ef6\u4e0d\u5b58\u5728";
    private static final String TEXT_UPLOADING = "\u6587\u4ef6\u4e0a\u4f20\u4e2d...";
    private static final String TEXT_UPLOAD_FAIL = "\u4e0a\u4f20\u5931\u8d25";
    private static final String TEXT_FILE_SENT = "\u6587\u4ef6\u5df2\u53d1\u9001\uff1a";
    private static final String TEXT_UPLOAD_SUCCESS = "\u4e0a\u4f20\u6210\u529f";
    private static final String TEXT_FILE_NOTICE = "\u6587\u4ef6\u901a\u77e5";
    private static final String TEXT_RECEIVED_FILE = "\u6536\u5230\u6587\u4ef6";
    private static final String TEXT_DOWNLOAD_QUESTION = "\uff0c\u662f\u5426\u4e0b\u8f7d\uff1f";
    private static final String TEXT_DOWNLOADING = "\u6587\u4ef6\u4e0b\u8f7d\u4e2d...";
    private static final String TEXT_DOWNLOAD_SUCCESS = "\u4e0b\u8f7d\u6210\u529f";
    private static final String TEXT_FILE_SAVED_TO = "\u6587\u4ef6\u5df2\u4fdd\u5b58\u5230\uff1a";
    private static final String TEXT_FILE_DOWNLOADED = "\u5df2\u4e0b\u8f7d\u6587\u4ef6\uff1a";
    private static final String TEXT_DOWNLOAD_FAIL = "\u4e0b\u8f7d\u5931\u8d25";
    private static final String TEXT_INPUT_FRIEND_USERNAME = "\u8f93\u5165\u8981\u6dfb\u52a0\u7684\u7528\u6237\u540d";
    private static final String TEXT_USERNAME = "\u7528\u6237\u540d\uff1a";
    private static final String TEXT_ADD_FRIEND_FAIL = "\u6dfb\u52a0\u597d\u53cb\u5931\u8d25";
    private static final String TEXT_LOAD_FRIENDS_FAIL = "\u52a0\u8f7d\u597d\u53cb\u5931\u8d25\uff1a";
    private static final String TEXT_READ = "\u5df2\u8bfb";
    private static final String TEXT_OPERATION_FAIL = "\u64cd\u4f5c\u5931\u8d25";
    private static final String TEXT_ONLINE = "\u5728\u7ebf";
    private static final String TEXT_OFFLINE = "\u79bb\u7ebf";
    private static final String TEXT_GROUP_SUBTITLE = "\u6240\u6709\u5728\u7ebf\u7528\u6237\u90fd\u80fd\u770b\u5230\u8fd9\u91cc\u7684\u6d88\u606f";

    private final Stage stage;
    private final ApiClient apiClient;
    private final CampusImClientApplication application;
    private final String currentUser;
    private final String nickname;

    private final ObservableList<FriendInfo> allFriends = FXCollections.observableArrayList();
    private final FilteredList<FriendInfo> filteredFriends = new FilteredList<>(allFriends, friend -> true);
    private final Set<String> onlineUsers = ConcurrentHashMap.newKeySet();

    private ListView<FriendInfo> friendListView;
    private VBox messageListBox;
    private ScrollPane messageScrollPane;
    private TextArea inputArea;
    private Label headerTitleLabel;
    private Label headerSubtitleLabel;
    private Label topStatusLabel;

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
        Label brandIcon = new Label("\u2630");
        brandIcon.getStyleClass().add("brand-icon");
        Label brandTitle = new Label(TEXT_TITLE);
        brandTitle.getStyleClass().add("section-title");
        HBox brandBox = new HBox(14, brandIcon, brandTitle);
        brandBox.setAlignment(Pos.CENTER_LEFT);

        Label userPill = createPill(TEXT_CURRENT_USER + nickname + " (" + currentUser + ")", "top-pill");
        Label serverPill = createPill(TEXT_SERVER + application.getServerBaseUrl(), "top-pill");
        topStatusLabel = createPill(TEXT_DISCONNECTED, "status-pill-warning");

        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);
        HBox topBar = new HBox(18, brandBox, topSpacer, userPill, serverPill, topStatusLabel);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(12, 16, 12, 16));

        VBox sidebar = buildSidebar();
        VBox chatPanel = buildChatPanel();

        HBox mainArea = new HBox(16, sidebar, chatPanel);
        HBox.setHgrow(chatPanel, Priority.ALWAYS);

        VBox content = new VBox(14, topBar, mainArea);
        content.getStyleClass().add("window-card");
        content.setPadding(new Insets(18));

        StackPane root = new StackPane(content);
        root.getStyleClass().add("root-shell");
        root.setPadding(new Insets(18));

        Scene scene = new Scene(root, 1420, 900);
        attachStyles(scene);
        return scene;
    }

    public void init() {
        stage.setTitle(TEXT_TITLE + " - " + currentUser);
        stage.setMinWidth(1200);
        stage.setMinHeight(760);
        stage.setOnCloseRequest(event -> {
            if (webSocketClientManager != null) {
                webSocketClientManager.close();
            }
        });
        updateChatHeaderForGroup();
        loadFriends();
        connectWebSocket();
    }

    private VBox buildSidebar() {
        Label roomIcon = new Label("\u2630");
        roomIcon.getStyleClass().add("brand-icon");
        roomIcon.setStyle("-fx-font-size: 14px; -fx-padding: 8 10 8 10;");
        Label roomTitle = new Label(TEXT_PUBLIC_ROOM);
        roomTitle.getStyleClass().add("public-room-title");
        HBox publicRoomBox = new HBox(12, roomIcon, roomTitle);
        publicRoomBox.setAlignment(Pos.CENTER_LEFT);

        Button groupButton = new Button();
        groupButton.setGraphic(publicRoomBox);
        groupButton.getStyleClass().add("public-room-card");
        groupButton.setMaxWidth(Double.MAX_VALUE);
        groupButton.setOnAction(event -> switchToGroup());

        TextField searchField = new TextField();
        searchField.getStyleClass().add("search-field");
        searchField.setPromptText(TEXT_SEARCH);
        searchField.textProperty().addListener((obs, oldValue, newValue) -> applyFriendFilter(newValue));

        Label friendTitle = new Label(TEXT_FRIENDS + " (" + filteredFriends.size() + ")");
        friendTitle.getStyleClass().add("brand-title");
        filteredFriends.addListener((javafx.collections.ListChangeListener<? super FriendInfo>) change ->
                friendTitle.setText(TEXT_FRIENDS + " (" + filteredFriends.size() + ")"));

        friendListView = new ListView<>(filteredFriends);
        friendListView.getStyleClass().add("list-view");
        friendListView.setCellFactory(listView -> new FriendCell());
        friendListView.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                switchToFriend(newValue);
            }
        });
        VBox.setVgrow(friendListView, Priority.ALWAYS);

        Button addFriendButton = createSecondaryButton("\u2795  " + TEXT_ADD_FRIEND, this::addFriend);
        Button refreshButton = createSecondaryButton("\u21bb  " + TEXT_REFRESH_FRIENDS,
                () -> runAsync(this::loadFriends, TEXT_LOAD_FRIENDS_FAIL));
        Button historyButton = createSecondaryButton("\u23f2  " + TEXT_VIEW_HISTORY, this::reloadCurrentHistory);

        VBox sidebar = new VBox(14,
                groupButton,
                searchField,
                friendTitle,
                friendListView,
                addFriendButton,
                refreshButton,
                historyButton
        );
        sidebar.getStyleClass().add("sidebar-card");
        sidebar.setPadding(new Insets(18));
        sidebar.setPrefWidth(330);
        return sidebar;
    }

    private VBox buildChatPanel() {
        Label avatar = new Label(initialsForName(nickname));
        avatar.getStyleClass().add("avatar-circle");
        avatar.setMinSize(56, 56);
        avatar.setPrefSize(56, 56);

        headerTitleLabel = new Label(TEXT_PUBLIC_ROOM);
        headerTitleLabel.getStyleClass().add("section-title");
        headerTitleLabel.setStyle("-fx-font-size: 18px;");
        headerSubtitleLabel = new Label(TEXT_GROUP_SUBTITLE);
        headerSubtitleLabel.getStyleClass().add("section-subtitle");
        VBox titleBox = new VBox(4, headerTitleLabel, headerSubtitleLabel);

        Button phoneButton = createGhostButton("\u260e");
        Button videoButton = createGhostButton("\u25b7");
        Button infoButton = createGhostButton("\u2139");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox headerBar = new HBox(14, avatar, titleBox, spacer, phoneButton, videoButton, infoButton);
        headerBar.setAlignment(Pos.CENTER_LEFT);
        headerBar.setPadding(new Insets(18));
        headerBar.getStyleClass().add("content-card");

        messageListBox = new VBox(16);
        messageListBox.getStyleClass().add("message-stack");

        messageScrollPane = new ScrollPane(messageListBox);
        messageScrollPane.getStyleClass().add("message-scroll");
        messageScrollPane.setFitToWidth(true);
        messageScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        messageScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        VBox.setVgrow(messageScrollPane, Priority.ALWAYS);

        inputArea = new TextArea();
        inputArea.getStyleClass().add("message-input");
        inputArea.setPromptText(TEXT_INPUT_MESSAGE);
        inputArea.setWrapText(true);
        inputArea.setPrefRowCount(3);
        inputArea.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ENTER && !event.isShiftDown()) {
                event.consume();
                if (groupMode) {
                    sendGroupMessage();
                } else {
                    sendPrivateMessage();
                }
            }
        });

        Label composerCaption = new Label(TEXT_INPUT_MESSAGE);
        composerCaption.getStyleClass().add("composer-caption");

        Button sendPrivateButton = createSecondaryButton(TEXT_SEND_PRIVATE, this::sendPrivateMessage);
        Button sendGroupButton = createSecondaryButton(TEXT_SEND_GROUP, this::sendGroupMessage);
        Button sendFileButton = createSecondaryButton(TEXT_SEND_FILE, this::sendFile);
        Button sendButton = new Button("\u27a4  " + TEXT_SEND);
        sendButton.getStyleClass().add("primary-button");
        sendButton.setOnAction(event -> {
            if (groupMode) {
                sendGroupMessage();
            } else {
                sendPrivateMessage();
            }
        });

        Region actionSpacer = new Region();
        HBox.setHgrow(actionSpacer, Priority.ALWAYS);
        HBox actionBar = new HBox(12, sendPrivateButton, sendGroupButton, sendFileButton, actionSpacer, sendButton);
        actionBar.setAlignment(Pos.CENTER_LEFT);

        VBox composer = new VBox(12, composerCaption, inputArea, actionBar);
        composer.getStyleClass().add("composer-card");
        composer.setPadding(new Insets(18));

        VBox panel = new VBox(14, headerBar, messageScrollPane, composer);
        VBox.setVgrow(messageScrollPane, Priority.ALWAYS);
        return panel;
    }

    private void connectWebSocket() {
        webSocketClientManager = new WebSocketClientManager(application.getWebSocketUrl(currentUser), new WebSocketClientManager.Listener() {
            @Override
            public void onOpen() {
                Platform.runLater(() -> setTopStatus(TEXT_WS_CONNECTED, "status-pill-connected"));
            }

            @Override
            public void onMessage(String text) {
                Platform.runLater(() -> handleWsMessage(text));
            }

            @Override
            public void onClose(String reason) {
                Platform.runLater(() -> setTopStatus(TEXT_WS_CLOSED + reason, "status-pill-warning"));
            }

            @Override
            public void onError(String message) {
                Platform.runLater(() -> {
                    setTopStatus(TEXT_WS_ERROR + message, "status-pill-error");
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
                    refreshCurrentHeaderState();
                }
                case "PRIVATE" -> {
                    if (!groupMode && message.getSender().equals(currentTarget)) {
                        addMessageNode(createRemoteMessageNode(message.getSender(), message.getContent(), message.getCreateTime(), null));
                        runAsync(() -> {
                            apiClient.markRead(currentUser, message.getSender());
                            loadFriends();
                        }, TEXT_MARK_READ_FAIL);
                    }
                    loadFriends();
                }
                case "GROUP" -> {
                    if (groupMode) {
                        boolean own = currentUser.equals(message.getSender());
                        addMessageNode(createChatMessageNode(message.getSender(), message.getContent(), message.getCreateTime(), own, null));
                    }
                }
                case "READ_NOTICE" -> {
                    addMessageNode(createSystemMessageNode(message.getContent()));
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
        updateChatHeaderForFriend(friend);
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
        updateChatHeaderForGroup();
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
        messageListBox.getChildren().clear();
        for (ChatMessage message : messages) {
            messageListBox.getChildren().add(createNodeForHistory(message));
        }
        scrollMessagesToBottom();
    }

    private Node createNodeForHistory(ChatMessage message) {
        String time = message.getCreateTime() == null ? nowString() : message.getCreateTime().format(FORMATTER);
        if ("GROUP".equals(message.getType())) {
            boolean own = currentUser.equals(message.getSender());
            return createChatMessageNode(message.getSender(), message.getContent(), time, own, null);
        }
        boolean own = currentUser.equals(message.getSender());
        String status = own ? (message.getIsRead() != null && message.getIsRead() == 1 ? TEXT_READ : TEXT_UNREAD) : null;
        return createChatMessageNode(message.getSender(), message.getContent(), time, own, status);
    }

    private void sendPrivateMessage() {
        String content = inputArea.getText().trim();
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
            addMessageNode(createLocalMessageNode(content, nowString(), TEXT_UNREAD));
            inputArea.clear();
            loadFriends();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, TEXT_SEND_FAIL, e.getMessage());
        }
    }

    private void sendGroupMessage() {
        String content = inputArea.getText().trim();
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
            inputArea.clear();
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
                                addMessageNode(createSystemMessageNode(TEXT_FILE_SENT + finalResult.getOriginalName()));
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
                    addMessageNode(createSystemMessageNode(TEXT_FILE_DOWNLOADED + message.getFileName()));
                    showAlert(Alert.AlertType.INFORMATION, TEXT_DOWNLOAD_SUCCESS, TEXT_FILE_SAVED_TO + target.toAbsolutePath());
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
            Platform.runLater(() -> {
                allFriends.setAll(friendInfos);
                refreshCurrentHeaderState();
            });
        } catch (Exception e) {
            Platform.runLater(() -> setTopStatus(TEXT_LOAD_FRIENDS_FAIL + e.getMessage(), "status-pill-error"));
        }
    }

    private void applyFriendFilter(String keyword) {
        String text = keyword == null ? "" : keyword.trim().toLowerCase();
        filteredFriends.setPredicate(friend -> {
            if (text.isEmpty()) {
                return true;
            }
            return friend.getUsername().toLowerCase().contains(text)
                    || friend.getDisplayName().toLowerCase().contains(text)
                    || (friend.getNickname() != null && friend.getNickname().toLowerCase().contains(text));
        });
    }

    private void updateChatHeaderForFriend(FriendInfo friend) {
        headerTitleLabel.setText("\u4e0e " + friend.getDisplayName() + " (" + friend.getUsername() + ") \u7684\u804a\u5929");
        headerSubtitleLabel.setText(friend.isOnline() ? "\u5728\u7ebf" : "\u79bb\u7ebf");
    }

    private void updateChatHeaderForGroup() {
        headerTitleLabel.setText(TEXT_PUBLIC_ROOM);
        headerSubtitleLabel.setText(TEXT_GROUP_SUBTITLE);
    }

    private void refreshCurrentHeaderState() {
        if (groupMode || currentTarget == null || "ALL".equals(currentTarget)) {
            updateChatHeaderForGroup();
            return;
        }
        for (FriendInfo friend : allFriends) {
            if (currentTarget.equals(friend.getUsername())) {
                updateChatHeaderForFriend(friend);
                return;
            }
        }
    }

    private Node createLocalMessageNode(String content, String time, String status) {
        return createChatMessageNode(TEXT_ME, content, time, true, status);
    }

    private Node createRemoteMessageNode(String sender, String content, String time, String status) {
        return createChatMessageNode(sender, content, time == null ? nowString() : time, false, status);
    }

    private Node createChatMessageNode(String sender, String content, String time, boolean own, String status) {
        Label senderLabel = new Label(own ? TEXT_ME : sender);
        senderLabel.getStyleClass().add("message-sender");

        Label contentLabel = new Label(content);
        contentLabel.getStyleClass().add("message-content");
        contentLabel.setWrapText(true);
        contentLabel.setMaxWidth(480);

        String metaText = status == null ? time : time + "  " + status;
        Label metaLabel = new Label(metaText);
        metaLabel.getStyleClass().add("message-meta");

        VBox bubble = new VBox(6, senderLabel, contentLabel, metaLabel);
        bubble.getStyleClass().add(own ? "message-bubble-self" : "message-bubble-other");
        bubble.setMaxWidth(560);

        Label avatar = new Label(initialsForName(own ? nickname : sender));
        avatar.getStyleClass().add(own ? "avatar-circle" : "avatar-circle-muted");
        avatar.setMinSize(42, 42);
        avatar.setPrefSize(42, 42);

        HBox row = own ? new HBox(12, bubble, avatar) : new HBox(12, avatar, bubble);
        row.setAlignment(own ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        row.setFillHeight(false);
        return row;
    }

    private Node createSystemMessageNode(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("message-content");
        label.setWrapText(true);

        StackPane bubble = new StackPane(label);
        bubble.getStyleClass().add("message-bubble-system");
        bubble.setPadding(new Insets(4));

        HBox row = new HBox(bubble);
        row.setAlignment(Pos.CENTER);
        return row;
    }

    private void addMessageNode(Node node) {
        messageListBox.getChildren().add(node);
        scrollMessagesToBottom();
    }

    private void scrollMessagesToBottom() {
        Platform.runLater(() -> messageScrollPane.setVvalue(1.0));
    }

    private Label createPill(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        return label;
    }

    private void setTopStatus(String text, String styleClass) {
        topStatusLabel.setText(text);
        topStatusLabel.getStyleClass().removeAll("top-pill", "status-pill-connected", "status-pill-warning", "status-pill-error");
        topStatusLabel.getStyleClass().add(styleClass);
    }

    private Button createSecondaryButton(String text, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add("secondary-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(event -> action.run());
        return button;
    }

    private Button createGhostButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("ghost-button");
        return button;
    }

    private String initialsForName(String value) {
        if (value == null || value.isBlank()) {
            return "?";
        }
        String trimmed = value.trim();
        if (trimmed.length() == 1) {
            return trimmed.toUpperCase();
        }
        return trimmed.substring(0, 1).toUpperCase();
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

    private void attachStyles(Scene scene) {
        String css = getClass().getResource("/app.css").toExternalForm();
        if (!scene.getStylesheets().contains(css)) {
            scene.getStylesheets().add(css);
        }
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

    private class FriendCell extends ListCell<FriendInfo> {
        @Override
        protected void updateItem(FriendInfo item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setGraphic(null);
                return;
            }

            Label avatar = new Label(initialsForName(item.getDisplayName()));
            avatar.getStyleClass().add("avatar-circle-muted");
            avatar.setMinSize(48, 48);
            avatar.setPrefSize(48, 48);

            Label nameLabel = new Label(item.getDisplayName() + " (" + item.getUsername() + ")");
            nameLabel.getStyleClass().add("friend-name");

            Label dot = new Label("\u25cf");
            dot.getStyleClass().add(item.isOnline() ? "online-dot" : "offline-dot");
            Label statusLabel = new Label(item.isOnline() ? TEXT_ONLINE : TEXT_OFFLINE);
            statusLabel.getStyleClass().add("friend-meta");
            HBox statusBox = new HBox(6, dot, statusLabel);
            statusBox.setAlignment(Pos.CENTER_LEFT);

            VBox textBox = new VBox(6, nameLabel, statusBox);
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            HBox rightBox = new HBox();
            rightBox.setAlignment(Pos.CENTER_RIGHT);
            if (item.getUnreadCount() > 0) {
                Label unreadBadge = new Label(String.valueOf(item.getUnreadCount()));
                unreadBadge.getStyleClass().add("unread-badge");
                rightBox.getChildren().add(unreadBadge);
            }

            HBox row = new HBox(12, avatar, textBox, spacer, rightBox);
            row.setAlignment(Pos.CENTER_LEFT);

            StackPane wrapper = new StackPane(row);
            wrapper.getStyleClass().add(isSelected() ? "friend-cell-card-selected" : "friend-cell-card");
            wrapper.setPadding(new Insets(2));
            setGraphic(wrapper);
        }
    }
}
