# 心理健康助手

Spring Boot + Vue 3 全栈项目，提供 AI 心理咨询、情绪日记、知识库等功能。

## 技术栈

- **后端**：Spring Boot 4.1、Spring AI 2.0、MyBatis-Plus、MySQL
- **前端**：Vue 3、Vite、Element Plus、Pinia、Axios
- **模型**：DeepSeek-V4（通过硅基流动 API）

## 快速开始

### 1. 环境准备

- JDK 17+
- Node.js 24+
- MySQL 5.7+
- 硅基流动 API Key（或其他兼容 OpenAI 接口的模型服务）

### 2. 数据库

创建数据库：

```sql
CREATE DATABASE mental_health_assistant DEFAULT CHARACTER SET utf8mb4;
```

项目启动时会自动建表，无需手动导入 SQL。

### 3. 配置

复制 `src/main/resources/application-example.yml` 为 `application-local.yml`，修改以下配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mental_health_assistant?useSSL=false&serverTimezone=UTC
    username: 你的数据库用户名
    password: 你的数据库密码
  ai:
    openai:
      api-key: 你的API Key
      model: deepseek-ai/DeepSeek-V4-Pro
      embedding:
        model: BAAI/bge-m3
      base-url: https://api.siliconflow.cn/v1

jwt:
  secret: 随机生成一个JWT密钥

app:
  storage:
    upload-dir: ./uploads
```

更多配置项见 [运行与配置.md](运行与配置.md)。

### 4. 启动后端

```bash
# Windows
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

后端默认运行在 http://localhost:8080。

### 5. 启动前端

```bash
cd 心理健康助手--前端/ai-vue
npm ci
npm run dev
```

访问 http://localhost:5173，注册账号即可使用。

管理员账号：注册后在数据库中手动将 `user_type` 改为 `2`。

### 6. 上线部署

```bash
# 前端构建
cd 心理健康助手--前端/ai-vue
npm run build

# 后端打包
.\mvnw.cmd package
```

Nginx 配置示例：

```nginx
server {
    listen 80;
    root /path/to/dist;
    index index.html;

    location /api/ {
        proxy_pass http://localhost:8080/api/;
        proxy_buffering off;
        proxy_read_timeout 180s;
    }

    location / {
        try_files $uri /index.html;
    }
}
```

## 项目结构

```
AI-springboot/
├── src/main/java/          # Spring Boot 后端
├── src/main/resources/     # 配置与数据库脚本
├── 心理健康助手--前端/
│   └── ai-vue/            # Vue 3 前端
├── 运行与配置.md            # 详细配置说明
├── 数据库访问说明.md         # 数据库使用指南
└── pom.xml                # Maven 配置
```

## 功能

- 用户注册/登录/退出
- AI 流式聊天（带会话历史和情绪分析）
- 情绪日记（提交、历史、AI 分析）
- 知识库文章（分类、发布、RAG 检索增强）
- 后台管理（数据统计、文章管理、咨询记录、情绪日志）
- 图片上传

## 许可证

MIT
