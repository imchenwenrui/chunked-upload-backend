# 仓库指南

## 项目结构与模块组织

这是一个基于 Java 8 和 Spring Boot 2.7 的后端项目，用于普通上传和分片上传。源码位于 `src/main/java/com/example/chunkupload`：

- `ChunkUploadDemoApplication.java`：应用启动入口。
- `controller/`：提供 `/api/upload` 下的 REST 接口。
- `service/`：包含上传、分片合并、文件名清理和存储逻辑。
- `dto/`：请求和响应对象。
- `config/`：Web 和静态资源配置。

运行配置位于 `src/main/resources/application.yml`。上传文件和分片写入 `upload/`，构建产物写入 `target/`。

## 构建、测试与本地开发命令

- `mvn spring-boot:run`：在本地 `18080` 端口启动 API。
- `mvn test`：运行 Maven 测试生命周期。
- `mvn clean package`：构建应用 jar，输出到 `target/`。
- `mvn clean`：清理生成的构建产物。

如果后续添加 Maven Wrapper，请优先使用它；当前仓库有 `.mvn/` 元数据，但没有 `mvnw` 脚本。

## 编码风格与命名约定

遵循现有 Java 风格：4 空格缩进，左花括号与声明同行，Spring Bean 使用构造器注入，方法名保持清晰，例如 `normalUpload`、`uploadChunk`、`mergeChunks`。包名保持在 `com.example.chunkupload` 下。类名使用 `PascalCase`，方法和字段使用 `camelCase`，DTO 按用途使用 `Request` 或 `Response` 后缀。

优先使用项目中已有的 Spring 注解（如 `@RestController`、`@Service`、`@RequestMapping`）。除非能解决明确需求，否则不要引入新框架。

## 测试指南

当前尚无测试源码。新增测试应放在 `src/test/java/com/example/chunkupload`，并镜像生产代码的包结构。使用 `spring-boot-starter-test`、JUnit 和 Spring MVC 测试工具。测试类以 `Test` 结尾，例如 `UploadServiceTest` 或 `UploadControllerTest`。

重点覆盖分片顺序、缺失分片、文件名和 token 清理、重复分片上传，以及 `/api/upload` 接口契约。提交前运行 `mvn test`。

## 提交与 Pull Request 规范

当前工作目录不包含 Git 历史，因此无法推断仓库专属提交规范。提交信息应简洁并使用祈使句，例如 `Add chunk upload validation` 或 `Fix merge path sanitization`。

Pull Request 应包含问题说明、变更摘要、测试结果（`mvn test` 输出或未运行原因），以及 API 或配置变更。涉及上传行为变化时，请附上示例请求参数或 curl 命令。

## 安全与配置提示

不要提交 `upload/`、`target/`、日志和 IDE 元数据。不要削弱 `UploadService` 中的路径校验；所有用户提供的文件名、哈希值和解析后的路径都必须经过清理，并限制在配置的上传目录内。
