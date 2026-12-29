# denali-invoice

发票查验、发票 OCR 识别与接入 Key 管理服务。基于 Spring Boot 2.3.8、Java 8、Spring Security、MyBatis、MySQL 和 Thymeleaf 构建。

> 本仓库为脱敏后的开源快照，不包含原内部仓库的提交历史，也不包含任何生产凭据。

## 模块与目录结构

- `denali-invoice-api`：对外接口请求/响应 DTO 定义。
- `denali-invoice`：Web 管理后台、鉴权、发票查验、OCR 识别及统计服务。
- `denali-invoice/libs/`：随附的两个二进制 JAR（发票服务供应商 SDK `neon-1.7.32.jar`、可选配置加解密组件 `custom.config.crypto-0.1.0.jar`），构建时会通过 `fileTree` 自动打入可执行包，无需内部 Maven 私服。
- `denali-invoice/src/main/resources/sql/init_denali_invoice.sql`：一键初始化数据库与全部表结构脚本。
- `doc/API.md`：HTTP 接口说明。

## 环境要求

- JDK 8（构建与运行）
- MySQL 5.7+/8.x（或兼容的 MariaDB，已在 MariaDB 10.6 实测）
- Gradle 无需预装：仓库已内置 Gradle 6.9 Wrapper（Linux/macOS 用 `./gradlew`，Windows 用 `gradlew.bat`）

默认关闭 Nacos 配置中心与服务注册、关闭配置加解密；未安装 Redis 也可正常启动后台并完成登录与 Key 管理。内部 Maven 依赖（`wx-parent`、`basic-client`、`wave-client` 等）均已移除或以本地实现替代。

## 快速开始

### 1. 初始化数据库

创建并导入数据库表（脚本内已包含 `CREATE DATABASE IF NOT EXISTS denali_invoice`）：

```bash
mysql -uroot -p < denali-invoice/src/main/resources/sql/init_denali_invoice.sql
```

> `sql/` 目录下原有的 `dev.*` / `release.*` 文件是历史版本增量脚本，全新部署直接执行上面的 `init_denali_invoice.sql` 即可，不要重复执行两套脚本。

### 2. 打包

```bash
# Linux / macOS
./gradlew clean bootJar

# Windows
gradlew.bat clean bootJar
```

产物路径：`denali-invoice/build/libs/denali-invoice.jar`。

### 3. 配置并启动

仓库不含任何默认明文凭据。其中 `ADMIN_PASSWORD` 和 `REMEMBER_ME_KEY` 留空会拒绝启动：

| 环境变量 | 说明 |
|---|---|
| `ADMIN_PASSWORD` | 必填，Web 管理后台登录密码（内存中以 BCrypt 哈希保存） |
| `REMEMBER_ME_KEY` | 必填，Remember-Me Cookie 签名密钥（建议 32 位以上随机字符串） |
| `SPRING_DATASOURCE_PASSWORD` | MySQL 密码（默认为空；数据库设置了密码时必须配置） |

常用可选环境变量：`ADMIN_USERNAME`（默认 `admin`）、`SPRING_DATASOURCE_URL`（默认 `jdbc:mysql://127.0.0.1:3306/denali_invoice?characterEncoding=utf-8&serverTimezone=UTC`）、`SPRING_DATASOURCE_USERNAME`（默认 `root`）。

Linux/macOS 启动示例：

```bash
export SPRING_DATASOURCE_URL='jdbc:mysql://127.0.0.1:3306/denali_invoice?characterEncoding=utf-8&serverTimezone=UTC'
export SPRING_DATASOURCE_USERNAME='root'
export SPRING_DATASOURCE_PASSWORD='<你的数据库密码>'
export ADMIN_USERNAME='admin'
export ADMIN_PASSWORD='<后台登录密码>'
export REMEMBER_ME_KEY='<随机长密钥>'

java -jar denali-invoice/build/libs/denali-invoice.jar
```

启动后访问 `http://localhost:9089/login` 登录管理后台（端口可通过 `server.port` 修改）。在后台「接入 Key 管理」页面创建业务 `accessKey` 后，调用方凭该 `accessKey` 调用 `/invoice/**` 接口。

## 配置商业查验 / OCR 账号

代码内置两条上游通道（调用前都需要在后台创建本系统的 `accessKey` 给调用方鉴权）：

1. **发票服务供应商通道（`/invoice/check`、`/invoice/ocr`）**：使用 `neon` SDK，生产接口地址由 SDK 内置（`https://ivs.fapiao.com`），你需要向渠道方申请自己的 `clientId` 和 `clientSecret`。
2. **合合通道（`/invoice/hehe/check`、`/invoice/hehe/ocr`、`/invoice/async/ocr`）**：HTTP 直连合合接口，需要你自己的合合 `appId`、`secretCode` 以及接口 URL。

以下 6 个参数均**默认为空值**，不配置时后台可正常启动、登录和管理 Key，只有调用对应上游接口才会失败。填入你自己的商业账号后无需改代码即可查验：

| 配置键 | 说明 |
|---|---|
| `denali.invoice.clientId` | 发票服务供应商平台分配的 clientId |
| `denali.invoice.secret` | 发票服务供应商平台分配的 clientSecret |
| `denali.hehe.ocr.url` | 合合 OCR 接口地址 |
| `denali.hehe.chk.url` | 合合发票验真接口地址 |
| `denali.hehe.appId` | 合合分配的 appId |
| `denali.hehe.secretCode` | 合合分配的 secretCode |

支持以下三种注入方式（任选其一）：

- **方式一：JVM `-D` 参数（最简单直接；注意 `-D` 参数必须写在 `-jar` 之前）**
  ```bash
  java \
    -Ddenali.invoice.clientId='你的clientId' \
    -Ddenali.invoice.secret='你的clientSecret' \
    -Ddenali.hehe.ocr.url='https://你的合合OCR地址' \
    -Ddenali.hehe.chk.url='https://你的合合查验地址' \
    -Ddenali.hehe.appId='你的appId' \
    -Ddenali.hehe.secretCode='你的secretCode' \
    -jar denali-invoice/build/libs/denali-invoice.jar
  ```
- **方式二：写入本地配置文件**（在 `application.yml` 同级或外部 `application.yml` 中追加，注意点号 key 名与上表一致，含大小写）：
  ```yaml
  denali:
    invoice:
      clientId: "你的clientId"
      secret: "你的clientSecret"
    hehe:
      ocr:
        url: "https://你的合合OCR地址"
      chk:
        url: "https://你的合合查验地址"
      appId: "你的appId"
      secretCode: "你的secretCode"
  ```
- **方式三：Nacos 配置中心**：设置 JVM 参数 `-Dnacos-config-enabled=true` 和 `-Dnacos-server-addr=<地址>`（可选 `-Dnacos-namespace`、`-Dnacos-group`、`-Dnacos-file-extension`），在 Nacos 中发布上述 `denali.*` 配置（注意 `bootstrap.yml` 中 `nacos-file-extension` 默认为 `properties`，若用 YAML 格式需指定 `-Dnacos-file-extension=yaml`）。更新 `clientId`/`secret` 会触发客户端自动刷新，无需重启。

## 其他可选配置

| 参数（JVM `-D` 或 `application.yml`） | 默认值 | 说明 |
|---|---|---|
| `nacos-discovery-enabled` | `false` | 是否注册到 Nacos 服务发现 |
| `nacos-namespace` / `nacos-group` | 空 / `DEFAULT_GROUP` | Nacos 命名空间与分组 |
| `crypto-enabled` | `false` | 是否启用 `{ENC}` 配置密文解密组件（jar 已在 `libs/` 中） |
| `crypto-password` | 空 | 配置加解密口令（启用 `crypto-enabled` 时必须提供） |
| `endPointInclude` | `health,metrics,prometheus` | Actuator 暴露的端点列表 |
| `ruban-server-url` | `http://127.0.0.1:8899` | 网关兼容参数地址 |

## 安全提示

- 原项目代码保留了部分宽放行的 HTTP 配置（如 CSRF 关闭、部分路径 `permitAll`、Swagger/Actuator 放行）。部署到非可信网络前，请结合业务需求收紧 [SecurityConfig.java](denali-invoice/src/main/java/com/wxbc/denali/invoice/config/SecurityConfig.java) 的访问控制。
- 严禁将真实数据库口令、商业平台 `clientSecret` 或服务器密码提交到仓库。

## 许可证与第三方组件版权

- 本项目的 Java 源代码、SQL 脚本与说明文档基于 [Apache License 2.0](LICENSE) 开源。
- 第三方前端依赖位于 `denali-invoice/src/main/resources/static/vendors/`，遵循各自原有许可证（目录内附带了对应 LICENSE 文件）。
- `denali-invoice/libs/` 下的 `neon-1.7.32.jar`（发票渠道供应商闭源 SDK）与 `custom.config.crypto-0.1.0.jar` 的版权归原权利方所有，**不自动适用 Apache-2.0**。它们随仓库分发仅用于编译与运行本项目，商业使用、修改或再分发前请确认已取得原权利方授权。
