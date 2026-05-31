package com.example.chunkupload;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 分片上传示例应用的启动类。
 */
@SpringBootApplication
public class ChunkUploadDemoApplication {

    /**
     * 启动 Spring Boot 应用。
     *
     * @param args 命令行启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(ChunkUploadDemoApplication.class, args);
    }
}
