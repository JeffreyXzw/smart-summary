# SmartSummary - GitLab 提交记录智能汇总工具

基于 Spring AI 的 GitLab 提交记录汇总工具，自动生成日报和周报。

## 功能特性

- 🔄 自动从 GitLab 获取指定用户的提交记录
- 🤖 使用 DeepSeek AI 生成智能日报/周报
- 📊 支持按日期查询日报
- 📈 支持自定义天数查询周报
- 🎯 智能过滤用户提交记录
- 📝 格式化输出，适合团队汇报

## 技术栈

- Java 21
- Spring Boot 3.2.0
- Spring AI 1.0.0-M6
- GitLab4J API 6.2.0
- DeepSeek AI (兼容 OpenAI API)
- Lombok
- Maven

## 环境要求

- JDK 21+
- Maven 3.8+
- GitLab Personal Access Token
- DeepSeek API Key

## 快速开始

### 1. 克隆项目

```bash
git clone <repository-url>
cd smartSummary
```

### 2. 配置环境变量

在 PowerShell 中设置环境变量：

```powershell
$env:GITLAB_TOKEN="your-gitlab-personal-access-token"
$env:GITLAB_USERNAME="your-gitlab-username"
$env:DEEPSEEK_API_KEY="your-deepseek-api-key"
```

或在 application.yml 中配置：

```yaml
gitlab:
  url: https://gitlab.com
  token: your-gitlab-access-token
  username: your-gitlab-username

spring:
  ai:
    openai:
      api-key: your-deepseek-api-key
      base-url: https://api.deepseek.com
      chat:
        options:
          model: deepseek-chat
          temperature: 0.7
```

### 3. 获取 GitLab Token

1. 登录 GitLab
2. 进入 Settings > Access Tokens
3. 创建新的 Access Token，勾选以下权限：
   - `read_user`
   - `read_api`
   - `read_repository`

### 4. 获取 DeepSeek API Key

1. 访问 [DeepSeek 开放平台](https://platform.deepseek.com/)
2. 注册并登录
3. 在 API Keys 页面创建新的 API Key

### 5. 编译并运行

```bash
mvn clean install
mvn spring-boot:run
```

或直接运行：

```bash
mvn spring-boot:run
```

## API 接口

### 获取日报

**请求：**

```bash
GET /api/summary/daily
```

**参数：**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| date | String | 否 | 日期，格式：yyyy-MM-dd，默认为今天 |
| username | String | 否 | GitLab 用户名，覆盖配置文件中的默认值 |

**示例：**

```bash
# 获取今日日报
curl http://localhost:8080/api/summary/daily

# 获取指定日期日报
curl "http://localhost:8080/api/summary/daily?date=2026-05-27"

# 指定用户获取日报
curl "http://localhost:8080/api/summary/daily?username=john"
```

**响应示例：**

```json
{
  "type": "DAILY",
  "periodStart": "2026-05-27T00:00:00",
  "periodEnd": "2026-05-28T00:00:00",
  "commitCount": 5,
  "projectCount": 2,
  "summary": "【日报】2026-05-27\n\n一、完成事项\n- 用户模块：修复登录接口异常处理\n- 订单模块：优化查询性能\n...",
  "commitMessages": [
    "[user-service] fix: 修复登录异常处理",
    "[order-service] perf: 优化订单查询"
  ]
}
```

### 获取周报

**请求：**

```bash
GET /api/summary/weekly
```

**参数：**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| days | Integer | 否 | 天数，默认为 7 天 |
| username | String | 否 | GitLab 用户名，覆盖配置文件中的默认值 |

**示例：**

```bash
# 获取过去7天周报
curl http://localhost:8080/api/summary/weekly

# 获取过去14天周报
curl "http://localhost:8080/api/summary/weekly?days=14"

# 指定用户获取周报
curl "http://localhost:8080/api/summary/weekly?username=john"
```

**响应示例：**

```json
{
  "type": "WEEKLY",
  "periodStart": "2026-05-20T00:00:00",
  "periodEnd": "2026-05-27T00:00:00",
  "commitCount": 25,
  "projectCount": 3,
  "summary": "【周报】2026-05-20 ~ 2026-05-27\n\n一、本周工作完成情况\n按项目分类，分点列出完成的工作内容\n...",
  "commitMessages": [
    "[user-service] feat: 新增用户注册功能",
    "[order-service] fix: 修复订单状态更新问题"
  ]
}
```

## 项目结构

```
smartSummary/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/example/smartsummary/
│       │       ├── SmartSummaryApplication.java      # 主启动类
│       │       ├── config/
│       │       │   └── GitLabConfig.java             # GitLab 配置类
│       │       ├── controller/
│       │       │   └── SummaryController.java        # REST 控制器
│       │       ├── dto/
│       │       │   ├── request/
│       │       │   │   └── SummaryRequest.java       # 请求 DTO
│       │       │   └── response/
│       │       │       └── SummaryResponse.java      # 响应 DTO
│       │       ├── entity/
│       │       │   └── GitCommit.java                # 提交实体类
│       │       └── service/
│       │           ├── GitLabService.java            # GitLab 服务
│       │           └── AISummaryService.java         # AI 汇总服务
│       └── resources/
│           └── application.yml                      # 应用配置文件
├── pom.xml                                           # Maven 配置文件
└── README.md                                         # 项目说明文档
```

## 配置说明

### application.yml 配置项

```yaml
server:
  port: 8080                    # 服务端口

gitlab:
  url: https://gitlab.com       # GitLab 服务器地址
  token: ${GITLAB_TOKEN}        # GitLab 访问令牌
  username: ${GITLAB_USERNAME}  # 默认 GitLab 用户名

spring:
  ai:
    openai:
      api-key: ${DEEPSEEK_API_KEY}      # DeepSeek API Key
      base-url: https://api.deepseek.com # DeepSeek API 端点
      chat:
        options:
          model: deepseek-chat          # 使用的模型
          temperature: 0.7              # 温度参数（0-1）
```

## 常见问题

### 1. Maven 依赖下载失败

如果遇到依赖下载失败，请检查 Maven 配置：

```bash
# 查看当前 Maven 配置
mvn help:effective-settings

# 强制更新依赖
mvn clean install -U
```

### 2. GitLab 连接失败

- 确认 GitLab Token 权限正确
- 确认 GitLab 服务器地址配置正确
- 检查网络连接

### 3. DeepSeek API 调用失败

- 确认 API Key 正确
- 确认 API 端点地址正确
- 检查 API Key 余额和配额

## 开发指南

### 添加新的汇总类型

1. 在 `AISummaryService` 中添加新的方法
2. 在 `SummaryController` 中添加新的接口
3. 更新 API 文档

### 自定义汇总模板

修改 `AISummaryService` 中的 `template` 字符串，调整输出格式和内容要求。

## 许可证

MIT License

## 贡献

欢迎提交 Issue 和 Pull Request！

## 联系方式

如有问题，请提交 Issue。
