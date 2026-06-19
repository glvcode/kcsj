# AGENTS.md

## 项目名称

校园即时通信与文件传输系统

## 项目目标

本项目是一个课程设计项目，要求实现一个基于 C/S 架构的校园即时通信与文件传输系统。

系统由两个独立 Maven 项目组成：

- `server`：Spring Boot 服务端
- `client`：JavaFX 桌面客户端

项目应尽量简单、清晰、容易运行和演示。优先保证功能完整、代码可运行、结构清楚，不追求复杂架构。

---

## 技术栈

### 服务端

- Java 17
- Spring Boot
- Spring Web
- Spring WebSocket
- MySQL
- MyBatis-Plus
- Maven
- Jackson

### 客户端

- Java 17
- JavaFX
- Java-WebSocket
- OkHttp
- Jackson
- Maven

---

## 明确不要使用的技术

为了降低复杂度，本项目不要使用以下技术：

- 不使用 Vue
- 不使用 Spring Security
- 不使用 JWT
- 不使用 Redis
- 不使用 FXML
- 不使用 Lombok
- 不使用复杂 UI 皮肤
- 不使用 WebSocket 直接传输文件内容
- 不实现群聊已读未读
- 不实现多群聊房间
- 不实现文件断点续传
- 不实现复杂权限系统

---

## 总体架构

系统采用 C/S 架构：

```text
JavaFX 桌面客户端  <---- WebSocket / HTTP ---->  Spring Boot 服务端  <---->  MySQL
```

通信方式：

- WebSocket：在线状态、私聊、群聊、文件通知、已读通知、错误提示
- HTTP：登录、好友列表、添加好友、聊天记录、标记已读、文件上传、文件下载
- MySQL：保存用户、好友关系、聊天记录、文件记录

---

## 功能要求

必须实现以下功能。

### 1. 用户登录

- 使用预置用户登录，不需要注册。
- 预置用户：
  - `alice / 123456`
  - `bob / 123456`
  - `tom / 123456`
  - `jack / 123456`
- 登录接口：
  - `POST /api/auth/login`
- 登录成功后客户端再连接 WebSocket：
  - `ws://localhost:8080/ws?username=alice`

### 2. 在线状态

- 服务端维护在线用户 Map。
- 用户 WebSocket 连接成功后加入在线列表。
- 用户断开或异常退出后从在线列表移除。
- 在线状态变化后广播 `ONLINE_USERS` 消息。
- 客户端好友列表中显示好友在线/离线状态。

### 3. 好友列表

- 使用 `friendships` 表保存好友关系。
- 客户端左侧显示好友列表。
- 好友列表显示：
  - 好友用户名
  - 昵称或备注
  - 在线/离线状态
  - 未读消息数量
- 查询好友列表接口：
  - `GET /api/friends?username=alice`
- 添加好友接口：
  - `POST /api/friends/add?username=alice&friendUsername=bob`

### 4. 私聊

- 用户选中好友后可以发送私聊。
- WebSocket 消息类型为 `PRIVATE`。
- 服务端收到私聊消息后保存到 `messages` 表。
- 如果接收者在线，立即转发给接收者。
- 如果接收者离线，也保存消息，等对方查看历史时可以看到。
- 客户端聊天区显示私聊内容。
- 发送方发出的私聊消息显示 `[未读]` 或 `[已读]`。

### 5. 群聊

- 只实现一个公共聊天室。
- WebSocket 消息类型为 `GROUP`。
- 群聊消息的 `receiver` 统一保存为 `ALL`。
- 服务端收到群聊消息后保存到 `messages` 表，并广播给所有在线用户。
- 客户端可以点击“公共聊天室”进入群聊模式。
- 群聊不需要实现已读未读。

### 6. 聊天记录

- 私聊历史接口：
  - `GET /api/history/private?user1=alice&user2=bob`
  - 查询两人之间最近 50 条私聊记录，按时间升序返回。
- 群聊历史接口：
  - `GET /api/history/group`
  - 查询最近 50 条群聊记录，按时间升序返回。
- 客户端点击好友时自动加载私聊历史。
- 客户端点击公共聊天室时自动加载群聊历史。

### 7. 已读/未读

只要求私聊消息支持已读/未读。

规则：

- 私聊消息刚发送时 `is_read = 0`。
- 接收方打开与某个好友的聊天窗口时，自动调用标记已读接口。
- 标记已读接口：
  - `POST /api/messages/mark-read?currentUser=bob&friendUsername=alice`
- 服务端将以下消息标记为已读：
  - `sender = alice`
  - `receiver = bob`
  - `type = PRIVATE`
  - `is_read = 0`
- 标记已读后，如果发送方在线，通过 WebSocket 发送 `READ_NOTICE` 消息。
- 客户端收到 `READ_NOTICE` 后，在聊天区显示：
  - `[系统] bob 已读了你的消息`
- 好友列表中的未读数量要刷新。

### 8. 文件传输

文件传输使用 HTTP 上传和下载，不使用 WebSocket 传文件内容。

上传接口：

```text
POST /api/files/upload
```

参数：

```text
sender
receiver
file
```

要求：

- 文件保存到 `server/upload/` 目录。
- 文件记录保存到 `file_records` 表。
- 上传成功后，如果接收方在线，服务端通过 WebSocket 发送 `FILE_NOTICE` 消息。
- 下载接口：
  - `GET /api/files/download/{id}`
- 客户端点击“发送文件”按钮后选择本地文件并上传。
- 上传时显示 ProgressBar 进度。
- 接收方收到 `FILE_NOTICE` 后弹窗提示是否下载。
- 下载文件保存到：
  - `client/downloads/当前用户名/`
- 下载时显示 ProgressBar 进度。
- 文件不存在、上传失败、下载失败时要显示错误提示，程序不能崩溃。

### 9. 异常处理

必须处理以下异常情况：

- 登录失败不能崩溃。
- WebSocket 连接失败要提示。
- 未选择好友时点击发送私聊，要提示。
- 给离线好友发消息时可以保存消息，并提示对方当前离线。
- 客户端关闭后服务端要更新在线用户列表。
- 单个客户端异常断开不能影响其他客户端。
- 文件不存在时不能上传。
- 文件上传失败要提示。
- 文件下载失败要提示。
- 数据库连接失败时服务端启动要有明显报错。

---

## 数据库设计

请在 `server/init.sql` 中创建数据库和表。

数据库名：

```sql
campus_im
```

### users 表

字段：

- `id`
- `username`
- `password`
- `nickname`
- `create_time`

### friendships 表

字段：

- `id`
- `username`
- `friend_username`
- `remark`
- `create_time`

要求：

- `username + friend_username` 唯一。

### messages 表

字段：

- `id`
- `sender`
- `receiver`
- `type`
- `content`
- `is_read`
- `read_time`
- `create_time`

### file_records 表

字段：

- `id`
- `sender`
- `receiver`
- `original_name`
- `saved_name`
- `file_size`
- `file_path`
- `create_time`

### 初始化数据

插入用户：

```text
alice / 123456
bob / 123456
tom / 123456
jack / 123456
```

插入默认好友关系，例如：

```text
alice -> bob
alice -> tom
alice -> jack
bob -> alice
bob -> tom
tom -> alice
tom -> bob
jack -> alice
```

---

## 服务端目录结构

服务端项目目录为 `server`。

建议结构：

```text
server/src/main/java/com/example/im/
├── CampusImServerApplication.java
├── config/
│   └── WebSocketConfig.java
├── websocket/
│   └── ChatWebSocketHandler.java
├── controller/
│   ├── AuthController.java
│   ├── FriendController.java
│   ├── HistoryController.java
│   ├── MessageController.java
│   └── FileController.java
├── service/
│   ├── OnlineUserService.java
│   ├── UserService.java
│   ├── FriendService.java
│   ├── MessageService.java
│   └── FileService.java
├── mapper/
│   ├── UserMapper.java
│   ├── FriendshipMapper.java
│   ├── MessageMapper.java
│   └── FileRecordMapper.java
├── entity/
│   ├── User.java
│   ├── Friendship.java
│   ├── Message.java
│   └── FileRecord.java
└── dto/
    ├── ApiResponse.java
    ├── WsMessage.java
    └── FriendDTO.java
```

服务端要求：

- 使用 MyBatis-Plus。
- 可以使用注解 SQL，例如 `@Select`、`@Update`。
- 不使用 XML Mapper。
- 不使用 Lombok。
- 使用 Jackson 处理 JSON。
- 服务端端口为 `8080`。
- WebSocket 地址为 `/ws`。
- 在启动类中配置 Mapper 扫描。

---

## 客户端目录结构

客户端项目目录为 `client`。

建议结构：

```text
client/src/main/java/com/example/imclient/
├── CampusImClientApplication.java
├── ui/
│   ├── LoginView.java
│   └── ChatView.java
├── net/
│   ├── ApiClient.java
│   └── WebSocketClientManager.java
└── model/
    ├── ChatMessage.java
    └── FriendInfo.java
```

客户端要求：

- JavaFX 不使用 FXML。
- 所有界面直接用 Java 代码创建。
- 登录窗口包括：
  - 用户名输入框
  - 密码输入框
  - 登录按钮
  - 提示文本
- 聊天窗口包括：
  - 左侧好友列表
  - 公共聊天室入口
  - 中间聊天内容区域
  - 底部消息输入框
  - 发送私聊按钮
  - 发送群聊按钮
  - 发送文件按钮
  - 添加好友按钮
  - 刷新好友按钮
  - 查看历史按钮
- 登录成功进入聊天窗口后自动连接 WebSocket。
- 选择好友时自动加载私聊历史，并调用标记已读接口。
- 选择公共聊天室时自动加载群聊历史。
- 收到 WebSocket 消息后必须用 `Platform.runLater` 更新 JavaFX 界面，避免线程错误。

---

## WebSocket 消息格式

统一使用 JSON。

### PRIVATE

```json
{
  "type": "PRIVATE",
  "sender": "alice",
  "receiver": "bob",
  "content": "你好"
}
```

### GROUP

```json
{
  "type": "GROUP",
  "sender": "alice",
  "receiver": "ALL",
  "content": "大家好"
}
```

### ONLINE_USERS

```json
{
  "type": "ONLINE_USERS",
  "users": ["alice", "bob"]
}
```

### FILE_NOTICE

```json
{
  "type": "FILE_NOTICE",
  "sender": "alice",
  "receiver": "bob",
  "content": "alice 给你发送了文件 test.txt",
  "fileId": 1,
  "fileName": "test.txt"
}
```

### READ_NOTICE

```json
{
  "type": "READ_NOTICE",
  "sender": "bob",
  "receiver": "alice",
  "content": "bob 已读了你的消息"
}
```

### ERROR

```json
{
  "type": "ERROR",
  "content": "错误信息"
}
```

---

## 客户端依赖建议

JavaFX：

```text
org.openjfx:javafx-controls
```

WebSocket 客户端：

```text
org.java-websocket:Java-WebSocket
```

HTTP 上传下载：

```text
com.squareup.okhttp3:okhttp
```

JSON：

```text
com.fasterxml.jackson.core:jackson-databind
```

---

## README 要求

请生成完整 `README.md`，内容包括：

1. 项目简介
2. 技术栈
3. 功能列表
4. 数据库初始化步骤
5. 修改 `application.yml` 数据库账号密码的方法
6. 启动 server 的命令
7. 启动 client 的命令
8. 如何打开多个客户端
9. 预置账号
10. 私聊测试步骤
11. 群聊测试步骤
12. 好友列表测试步骤
13. 已读未读测试步骤
14. 文件传输测试步骤
15. 历史记录测试步骤
16. 常见问题
17. 已知问题

---

## 运行要求

请保证：

- `server` 可以通过 Maven 启动。
- `client` 可以通过 Maven 启动。
- MySQL 初始化后，登录功能可直接测试。
- 至少能同时打开两个客户端测试 alice 和 bob。
- 项目根目录下要有总 README。
- `server` 目录下要有 `init.sql`。
- 文件上传目录如果不存在，要自动创建。
- 客户端下载目录如果不存在，要自动创建。

---

## 编码风格

- 代码尽量简单，适合课程设计。
- 不要过度封装。
- 类名、方法名清楚即可。
- 关键代码要有简单注释。
- 不要生成没用的空类。
- 不要生成复杂设计模式。
- 不要引入过多依赖。
- 优先保证功能完整和可运行。

---

## 完成后的自检

生成代码后，请检查：

1. `server/pom.xml` 是否依赖完整。
2. `client/pom.xml` 是否依赖完整。
3. `server/init.sql` 是否可以直接执行。
4. `application.yml` 是否有 MySQL 配置。
5. WebSocket 地址是否为 `/ws`。
6. 登录接口是否为 `/api/auth/login`。
7. 好友接口是否正常。
8. 私聊、群聊是否保存到数据库。
9. 已读未读是否能更新。
10. 文件上传下载是否能运行。
11. README 是否写清楚运行步骤。
