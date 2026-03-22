# enterprise-private-rag

单机企业私有 RAG：Spring Boot 3 + Java 21 + LangChain4j，向量库 **Milvus**，推理与向量 **Ollama**，元数据与对话记忆 **H2/JPA**。

本仓库包含：

- **后端**：多模块 Maven 工程，入口模块 `rag-app`
- **前端**：`rag-web-ui`（Vue 3 + Vite + TypeScript + Ant Design Vue），用于调用对话与文档入库 API
- **基础设施**：`docker-compose.yml` 启动 Milvus（etcd + MinIO + standalone）、后端镜像 `rag-api`、前端 Nginx `rag-web`

## 前置条件

| 组件 | 说明 |
|------|------|
| **Ollama** | 在**宿主机**运行（默认 `http://127.0.0.1:11434`）。Docker 内的后端通过 `host.docker.internal` 访问宿主机 Ollama。请提前 `pull` 配置中的对话模型与向量模型（见 `rag-app/src/main/resources/application.yml`）。 |
| **Docker** | 用于 Compose 编排与镜像构建（Docker Desktop 或兼容的 Docker Engine + Compose V2）。 |
| **本机开发前端（可选）** | Node.js 20+、`npm`，仅在使用 `npm run dev` 时需要。 |

## 一键启动（推荐）

在项目根目录：

```bash
docker compose up -d --build
```

- **Web 控制台**：<http://localhost>（Nginx 将 `/api` 转发到后端）
- **后端直连**（调试）：<http://localhost:8080>
- **Milvus gRPC**：`localhost:19530`

查看日志：

```bash
docker compose logs -f rag-api rag-web standalone
```

停止：

```bash
docker compose down
```

### Docker 说明

- **Milvus**：由 Compose 中的 `etcd`、`minio`、`standalone` 组成，与原先一致，已加入统一网络 `rag-net`。
- **后端 `rag-api`**：根目录 `Dockerfile` 多阶段构建，**不要求本机安装 Maven**；激活 Spring Profile `docker`，读取 `application-docker.yml`（Ollama 走 `host.docker.internal`，Milvus 主机名为 `standalone`）。
- **前端 `rag-web`**：`rag-web-ui` 构建为静态资源，由 Nginx 提供页面并反向代理 `/api`。
- **文档入库路径**：接口要求服务器可见的**绝对路径**。若后端在容器内运行，宿主机文件需**挂载**进容器（见 `docker-compose.yml` 中 `rag-api` 的注释示例），并在页面中填写**容器内路径**（例如 `/data/docs/xxx.pdf`）。

## 本地开发（不构建 Docker）

1. 启动 Milvus：`docker compose up -d etcd minio standalone`（或沿用完整 Compose，仅调试时关注 Milvus 端口即可）。
2. 宿主机启动 Ollama，并按 `application.yml` 准备模型。
3. 后端：在项目根目录执行 `mvn -pl rag-app spring-boot:run`（需本机 **JDK 21** 与 **Maven**）。
4. 前端：

```bash
cd rag-web-ui
npm install
npm run dev
```

开发服务器默认 <http://localhost:5173>，已将 `/api` 代理到 `http://127.0.0.1:8080`。

## API 摘要

| 方法 | 路径 | 说明 |
|------|------|------|
| `POST` | `/api/v1/chat` | Body: `{ "conversationId", "message" }` |
| `POST` | `/api/v1/documents/ingest` | Body: `{ "absolutePath" }` |

统一响应：`{ "code": 0, "message": "ok", "data": ... }`（`code !== 0` 表示失败）。

## 目录结构（节选）

```
├── Dockerfile                 # 后端镜像构建
├── docker-compose.yml         # Milvus + rag-api + rag-web
├── pom.xml
├── rag-app/                   # 应用入口
├── rag-module-common/
├── rag-module-milvus/
├── rag-module-ollama/
├── rag-module-chat-memory-jpa/
└── rag-web-ui/                # 前端工程
```

## 常见问题

- **MinIO 健康检查失败**：部分 MinIO 镜像不含 `curl`，用 `curl` 做 `healthcheck` 会一直失败。当前 `docker-compose.yml` 已改为不依赖该检查，仅按启动顺序依赖 `minio` 容器。
- **容器内连不上 Ollama**：确认宿主机 Ollama 已监听 `0.0.0.0:11434` 或至少可被 Docker 访问；macOS/Windows 一般可使用 `host.docker.internal`（Compose 中已配置 `extra_hosts`）。
- **Milvus 启动慢**：后端已配置启动阶段等待 Milvus；若仍失败，可先单独 `docker compose up -d etcd minio standalone`，待就绪后再启动 `rag-api`。
