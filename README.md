# 校园即时通信与文件传输系统

## 1. 项目简介

这是一个适合课程设计演示的校园即时通信系统，采用 C/S 架构：

- `server`：Spring Boot 服务端
- `client`：JavaFX 桌面客户端

系统支持预置用户登录、好友列表、在线状态、私聊、公共聊天室、历史记录、私聊已读未读、文件上传下载等核心功能。

---

## 2. 技术栈

### 服务端

- Java 17
- Spring Boot
- Spring Web
- Spring WebSocket
- MyBatis-Plus
- MySQL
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

## 3. 功能列表

- 预置账号登录
- WebSocket 在线状态广播
- 好友列表查询与添加好友
- 私聊消息发送与离线保存
- 公共聊天室群聊
- 私聊与群聊历史记录查询
- 私聊已读 / 未读
- HTTP 文件上传
- HTTP 文件下载
- 上传 / 下载进度条
- 基础异常提示

---

## 4. 数据库初始化步骤

1. 启动 MySQL。
2. 打开 `server/init.sql`。
3. 直接执行整个 SQL 脚本。
4. 脚本会自动：
   - 创建数据库 `campus_im`
   - 创建 `users`、`friendships`、`messages`、`file_records` 四张表
   - 插入预置用户和默认好友关系

---

## 5. 修改 `application.yml` 数据库账号密码的方法

服务端数据库配置文件在：

- [application.yml](/D:/kcsj/server/src/main/resources/application.yml)

需要修改这几项：

```yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/campus_im?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: 123456
```

如果你的 MySQL 端口、用户名或密码不同，改成自己的实际值即可。

---

## 6. 启动 server 的命令

在项目根目录打开终端后执行：

```powershell
cd server
mvn spring-boot:run
```

服务端默认端口：

```text
http://localhost:8080
```

WebSocket 地址：

```text
ws://localhost:8080/ws
```

---

## 7. 启动 client 的命令

在另一个终端执行：

```powershell
cd client
mvn javafx:run
```

---

## 8. 如何打开多个客户端

为了测试双人聊天，至少打开两个客户端窗口。

方法一：打开两个终端窗口，分别执行：

```powershell
cd client
mvn javafx:run
```

方法二：第一个客户端启动后，再开一个新的终端重复执行同样命令。

---

## 9. 预置账号

- `alice / 123456`
- `bob / 123456`
- `tom / 123456`
- `jack / 123456`

---

## 10. 私聊测试步骤

1. 启动服务端。
2. 打开两个客户端。
3. 分别登录 `alice` 和 `bob`。
4. 在 `alice` 左侧好友列表点击 `bob`。
5. 输入消息后点击“发送私聊”。
6. `bob` 选中 `alice` 后可以看到消息。
7. 如果 `bob` 不在线，服务端仍会保存消息，之后查看历史可以看到。

---

## 11. 群聊测试步骤

1. 登录至少两个客户端。
2. 点击左侧“公共聊天室”。
3. 输入消息并点击“发送群聊”。
4. 所有在线客户端都能收到群聊消息。

---

## 12. 好友列表测试步骤

1. 登录客户端。
2. 左侧可看到默认好友。
3. 好友条目会显示：
   - 用户名
   - 备注或昵称
   - 在线 / 离线
   - 未读数量
4. 点击“刷新好友”可重新拉取好友列表。
5. 点击“添加好友”可输入用户名添加。

---

## 13. 已读未读测试步骤

1. 用 `alice` 给 `bob` 发送私聊。
2. `alice` 发送后的聊天记录会显示 `[未读]`。
3. `bob` 点击与 `alice` 的聊天窗口。
4. 客户端会自动调用：

```text
POST /api/messages/mark-read?currentUser=bob&friendUsername=alice
```

5. 服务端更新数据库中对应私聊消息的 `is_read`。
6. 如果 `alice` 在线，会收到 `READ_NOTICE` 提示。
7. `alice` 重新查看与 `bob` 的聊天记录时可看到 `[已读]`。

---

## 14. 文件传输测试步骤

1. `alice` 选择 `bob` 私聊窗口。
2. 点击“发送文件”。
3. 选择本地文件后开始上传，界面会显示进度条。
4. 上传成功后，如果 `bob` 在线，会收到文件通知弹窗。
5. `bob` 点击确认后开始下载，界面显示下载进度条。
6. 下载文件默认保存到：

```text
client/downloads/当前用户名/
```

---

## 15. 历史记录测试步骤

1. 私聊历史：
   - 点击某个好友时自动加载最近 50 条私聊记录
2. 群聊历史：
   - 点击“公共聊天室”时自动加载最近 50 条群聊记录
3. 也可以点击“查看历史”按钮手动刷新当前会话历史

---

## 16. 常见问题

### Q1：服务端启动报数据库连接错误怎么办？

检查：

- MySQL 是否启动
- `campus_im` 是否已初始化
- `application.yml` 中用户名和密码是否正确

### Q2：客户端登录失败怎么办？

检查：

- 服务端是否已经启动
- 是否使用了预置账号
- 账号密码是否为 `123456`

### Q3：WebSocket 连接失败怎么办？

检查：

- 服务端是否正常运行在 `8080`
- 是否成功登录后再进入聊天窗口
- 本机防火墙是否阻止本地连接

### Q4：文件下载不到哪里？

默认下载目录为：

```text
client/downloads/当前用户名/
```

客户端会自动创建该目录。

---

## 17. 已知问题

- 客户端界面以课程设计演示为主，样式较简单。
- 同一账号重复登录时，旧连接不会主动踢下线。
- 文件下载默认按原文件名保存，如果同名文件重复下载会被覆盖。
- 当前没有做消息撤回、断点续传、复杂权限控制等扩展功能。

---

## 项目结构

```text
server/
client/
README.md
```

### 服务端重点文件

- [CampusImServerApplication.java](/D:/kcsj/server/src/main/java/com/example/im/CampusImServerApplication.java)
- [ChatWebSocketHandler.java](/D:/kcsj/server/src/main/java/com/example/im/websocket/ChatWebSocketHandler.java)
- [FileController.java](/D:/kcsj/server/src/main/java/com/example/im/controller/FileController.java)
- [init.sql](/D:/kcsj/server/init.sql)

### 客户端重点文件

- [CampusImClientApplication.java](/D:/kcsj/client/src/main/java/com/example/imclient/CampusImClientApplication.java)
- [LoginView.java](/D:/kcsj/client/src/main/java/com/example/imclient/ui/LoginView.java)
- [ChatView.java](/D:/kcsj/client/src/main/java/com/example/imclient/ui/ChatView.java)
- [ApiClient.java](/D:/kcsj/client/src/main/java/com/example/imclient/net/ApiClient.java)
