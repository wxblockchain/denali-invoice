# denali-invoice

发票查验、发票 OCR 识别与接入 Key 管理服务。基于 Spring Boot 2.3.8、Java 8、Spring Security、MyBatis、MySQL 和 Thymeleaf 构建。

> 本仓库为脱敏后的开源快照，不包含原内部仓库的提交历史，也不包含任何生产凭据。

## 模块结构

- `denali-invoice-api`：对外接口请求/响应 DTO 定义。
- `denali-invoice`：Web 管理后台、鉴权、发票查验、OCR 识别及统计服务。
- `denali-invoice/src/main/resources/sql`：数据库表结构 SQL。
- `doc/API.md`：接口说明。

## 构建前置条件（重要）

当前代码仍保留以下外部依赖，**在脱离原公司网络的环境中无法直接完整编译**，请先自行准备或替换：

1. **发票服务供应商 SDK（`com.fapiao.neon`）**  
   开源仓库不分发第三方闭源 JAR。取得供应商提供的 `neon` SDK 后，放入 `denali-invoice/libs/` 目录（该目录下的 `*.jar` 已被 `.gitignore` 忽略，请勿提交到仓库）。
2. **内部 Maven 依赖**  
   `com.wxbc:wx-parent`、`com.wxbc:framework.common.definition`、`com.wxbc:custom.config.crypto`、`com.wxbc.ruban:basic-client`、`com.wxbc:wx-context`、`com.wxbc:wave-client` 等依赖来自内部仓库。如需在公网环境构建，请自行在 `gradle.properties` 的 `repo_path` 配置可用的私服镜像，或替换相关内部组件实现。
3. **运行环境**  
   JDK 8、Gradle 6.x（仓库未包含 Gradle Wrapper）、MySQL 5.7+/8.x、Redis；如需注册发现与配置中心，可启用 Nacos。

## 配置与安全项

所有口令与密钥均通过环境变量（或 JVM `-D` 参数）注入，仓库中不设明文默认密码。

### 启动必填项

| 环境变量 | 说明 |
|---|---|
| `ADMIN_PASSWORD` | Web 管理后台登录密码（非空，内存中以 BCrypt 哈希保存） |
| `REMEMBER_ME_KEY` | Remember-Me Cookie 签名密钥（非空，建议使用足够长度的随机字符串） |
| `SPRING_DATASOURCE_PASSWORD` | MySQL 密码（如数据库无密码可为空） |

### 常用可选项

| 环境变量 / 占位参数 | 默认值 | 说明 |
|---|---|---|
| `ADMIN_USERNAME` | `admin` | Web 管理后台用户名 |
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://127.0.0.1:3306/denali_invoice?...` | MySQL JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | `root` | MySQL 用户名 |
| `nacos-config-enabled` | `false` | 是否启用 Nacos 配置中心（作为 JVM `-D` 参数或属性覆盖） |
| `nacos-discovery-enabled` | `false` | 是否启用 Nacos 服务注册 |
| `nacos-server-addr` | `127.0.0.1:8848` | Nacos 地址 |
| `nacos-namespace` | 空 | Nacos 命名空间 |
| `crypto-enabled` | `false` | 是否启用配置加解密组件 |
| `crypto-password` | 空 | 配置加解密口令（仅通过环境安全注入，切勿写死） |
| `ruban-server-url` | `http://127.0.0.1:8899` | 网关地址 |

启用 Nacos 时，还需在配置中提供业务所需的参数（原项目通过 `NacosConfigPara` 读取）：`denali.invoice.clientId`、`denali.invoice.secret`、`denali.hehe.ocr.url`、`denali.hehe.chk.url`、`denali.hehe.appId`、`denali.hehe.secretCode`。

### 数据库初始化

按版本选择 `denali-invoice/src/main/resources/sql/` 下的建表与增量 SQL 脚本导入 `denali_invoice` 数据库（包含 `access_key`、`invoice_check_record`、`persistent_logins`、`ocr_record` 等表）。

### 构建与运行

```bash
gradle clean build

export SPRING_DATASOURCE_URL='jdbc:mysql://127.0.0.1:3306/denali_invoice?characterEncoding=utf-8&serverTimezone=UTC'
export SPRING_DATASOURCE_USERNAME='root'
export SPRING_DATASOURCE_PASSWORD='<数据库密码>'
export ADMIN_USERNAME='admin'
export ADMIN_PASSWORD='<后台登录密码>'
export REMEMBER_ME_KEY='<随机长密钥>'

java -jar denali-invoice/build/libs/denali-invoice-0.0.1.jar
```

启动后访问 `http://localhost:9089/login` 登录管理后台。

## 安全提示

- 原项目代码保留了部分宽放行的 HTTP 配置（如 CSRF 关闭、部分路径 `permitAll`、Swagger/Actuator 放行）。部署到非可信网络前，请结合业务需求收紧访问控制。
- 严禁将真实数据库口令、第三方 `clientSecret`、AK/SK 或服务器地址账密写入仓库。
- 本地 `.env` 文件及 `denali-invoice/libs/*.jar` 已被 `.gitignore` 忽略。

## 许可证说明

第三方前端依赖位于 `denali-invoice/src/main/resources/static/vendors/`，遵循各自原有许可证（目录内附带了对应 LICENSE 文件）。

本项目自身的开源许可证（如 Apache-2.0 / MIT）需由代码版权所有方确认后补充根目录 `LICENSE` 文件。第三方财税平台的接口文档与 SDK 版权归原供应商所有，未包含在本仓库中。
