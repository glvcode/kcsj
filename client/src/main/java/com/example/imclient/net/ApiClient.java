package com.example.imclient.net;

import com.example.imclient.model.ApiResponse;
import com.example.imclient.model.ChatMessage;
import com.example.imclient.model.FriendInfo;
import com.example.imclient.model.LoginRequest;
import com.example.imclient.model.LoginResponse;
import com.example.imclient.model.WsMessage;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ApiClient {

    public interface ProgressListener {
        void onProgress(double progress);
    }

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final String HTTP_STATUS_ERROR = "\u8bf7\u6c42\u5931\u8d25\uff0cHTTP \u72b6\u6001\u7801: ";
    private static final String DOWNLOAD_STATUS_ERROR = "\u4e0b\u8f7d\u5931\u8d25\uff0cHTTP \u72b6\u6001\u7801: ";

    private final String baseUrl;
    private final OkHttpClient okHttpClient;
    private final ObjectMapper objectMapper;

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.okHttpClient = new OkHttpClient();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }

    public LoginResponse login(String username, String password) throws IOException {
        LoginRequest loginRequest = new LoginRequest(username, password);
        RequestBody body = RequestBody.create(objectMapper.writeValueAsBytes(loginRequest), JSON);
        Request request = new Request.Builder()
                .url(baseUrl + "/api/auth/login")
                .post(body)
                .build();
        return execute(request, new TypeReference<ApiResponse<LoginResponse>>() {
        });
    }

    public List<FriendInfo> getFriends(String username) throws IOException {
        Request request = new Request.Builder()
                .url(baseUrl + "/api/friends?username=" + username)
                .get()
                .build();
        return execute(request, new TypeReference<ApiResponse<List<FriendInfo>>>() {
        });
    }

    public String addFriend(String username, String friendUsername) throws IOException {
        Request request = new Request.Builder()
                .url(baseUrl + "/api/friends/add?username=" + username + "&friendUsername=" + friendUsername)
                .post(RequestBody.create(new byte[0], null))
                .build();
        return executeMessage(request);
    }

    public List<ChatMessage> getPrivateHistory(String user1, String user2) throws IOException {
        Request request = new Request.Builder()
                .url(baseUrl + "/api/history/private?user1=" + user1 + "&user2=" + user2)
                .get()
                .build();
        return execute(request, new TypeReference<ApiResponse<List<ChatMessage>>>() {
        });
    }

    public List<ChatMessage> getGroupHistory() throws IOException {
        Request request = new Request.Builder()
                .url(baseUrl + "/api/history/group")
                .get()
                .build();
        return execute(request, new TypeReference<ApiResponse<List<ChatMessage>>>() {
        });
    }

    public String markRead(String currentUser, String friendUsername) throws IOException {
        Request request = new Request.Builder()
                .url(baseUrl + "/api/messages/mark-read?currentUser=" + currentUser + "&friendUsername=" + friendUsername)
                .post(RequestBody.create(new byte[0], null))
                .build();
        return executeMessage(request);
    }

    public void uploadFile(String sender,
                           String receiver,
                           File file,
                           ProgressListener listener,
                           Callback callback) {
        RequestBody fileBody = new ProgressRequestBody(file, listener);
        MultipartBody body = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("sender", sender)
                .addFormDataPart("receiver", receiver)
                .addFormDataPart("file", file.getName(), fileBody)
                .build();
        Request request = new Request.Builder()
                .url(baseUrl + "/api/files/upload")
                .post(body)
                .build();
        okHttpClient.newCall(request).enqueue(callback);
    }

    public ApiResponse<FileUploadResult> parseUploadResponse(Response response) throws IOException {
        String text = response.body() == null ? "" : response.body().string();
        return objectMapper.readValue(text, new TypeReference<ApiResponse<FileUploadResult>>() {
        });
    }

    public void downloadFile(Long fileId, Path targetFile, ProgressListener listener) throws IOException {
        Request request = new Request.Builder()
                .url(baseUrl + "/api/files/download/" + fileId)
                .get()
                .build();
        try (Response response = okHttpClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException(DOWNLOAD_STATUS_ERROR + response.code());
            }
            Files.createDirectories(targetFile.getParent());
            try (ResponseBody body = response.body();
                 InputStream inputStream = body.byteStream();
                 FileOutputStream outputStream = new FileOutputStream(targetFile.toFile())) {
                long total = body.contentLength();
                byte[] buffer = new byte[8192];
                long current = 0;
                int length;
                while ((length = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, length);
                    current += length;
                    if (total > 0 && listener != null) {
                        listener.onProgress((double) current / total);
                    }
                }
            }
        }
    }

    public String toJson(WsMessage message) throws IOException {
        return objectMapper.writeValueAsString(message);
    }

    public WsMessage fromJson(String text) throws IOException {
        return objectMapper.readValue(text, WsMessage.class);
    }

    private <T> T execute(Request request, TypeReference<ApiResponse<T>> typeReference) throws IOException {
        try (Response response = okHttpClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException(HTTP_STATUS_ERROR + response.code());
            }
            String json = response.body().string();
            ApiResponse<T> apiResponse = objectMapper.readValue(json, typeReference);
            if (!apiResponse.isSuccess()) {
                throw new IOException(apiResponse.getMessage());
            }
            return apiResponse.getData();
        }
    }

    private String executeMessage(Request request) throws IOException {
        try (Response response = okHttpClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException(HTTP_STATUS_ERROR + response.code());
            }
            String json = response.body().string();
            ApiResponse<Object> apiResponse = objectMapper.readValue(json, new TypeReference<ApiResponse<Object>>() {
            });
            if (!apiResponse.isSuccess()) {
                throw new IOException(apiResponse.getMessage());
            }
            return apiResponse.getMessage();
        }
    }

    public static class FileUploadResult {
        private Long id;
        private String originalName;
        private String sender;
        private String receiver;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getOriginalName() {
            return originalName;
        }

        public void setOriginalName(String originalName) {
            this.originalName = originalName;
        }

        public String getSender() {
            return sender;
        }

        public void setSender(String sender) {
            this.sender = sender;
        }

        public String getReceiver() {
            return receiver;
        }

        public void setReceiver(String receiver) {
            this.receiver = receiver;
        }
    }

    private static class ProgressRequestBody extends RequestBody {

        private final File file;
        private final ProgressListener listener;

        private ProgressRequestBody(File file, ProgressListener listener) {
            this.file = file;
            this.listener = listener;
        }

        @Override
        public MediaType contentType() {
            return MediaType.parse("application/octet-stream");
        }

        @Override
        public long contentLength() {
            return file.length();
        }

        @Override
        public void writeTo(okio.BufferedSink sink) throws IOException {
            byte[] buffer = new byte[8192];
            long total = file.length();
            long current = 0;
            try (InputStream inputStream = Files.newInputStream(file.toPath())) {
                int length;
                while ((length = inputStream.read(buffer)) != -1) {
                    sink.write(buffer, 0, length);
                    current += length;
                    if (total > 0 && listener != null) {
                        listener.onProgress((double) current / total);
                    }
                }
            }
        }
    }
}
