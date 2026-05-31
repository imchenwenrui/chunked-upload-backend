package com.example.chunkupload.controller;

import com.example.chunkupload.dto.CheckUploadResponse;
import com.example.chunkupload.dto.ChunkUploadResponse;
import com.example.chunkupload.dto.MergeRequest;
import com.example.chunkupload.dto.UploadResponse;
import com.example.chunkupload.service.UploadService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 文件上传接口控制器，提供普通上传、分片检查、分片上传和合并接口。
 */
@RestController
@RequestMapping("/api/upload")
public class UploadController {

    private final UploadService uploadService;

    /**
     * 创建上传控制器。
     *
     * @param uploadService 上传业务服务
     */
    public UploadController(UploadService uploadService) {
        this.uploadService = uploadService;
    }

    /**
     * 处理普通文件上传。
     *
     * @param file 上传的文件
     * @return 上传完成后的文件访问地址
     * @throws IOException 文件保存失败时抛出
     */
    @PostMapping("/normal")
    public UploadResponse normalUpload(@RequestParam("file") MultipartFile file) throws IOException {
        return uploadService.normalUpload(file);
    }

    /**
     * 检查文件是否已上传，并返回已上传的分片序号。
     *
     * @param fileHash 文件哈希标识
     * @param filename 原始文件名
     * @return 文件上传状态和已上传分片信息
     * @throws IOException 读取分片目录失败时抛出
     */
    @GetMapping("/check")
    public CheckUploadResponse checkUpload(@RequestParam("hash") String fileHash,
                                           @RequestParam("filename") String filename) throws IOException {
        return uploadService.checkUpload(fileHash, filename);
    }

    /**
     * 上传单个文件分片。
     *
     * @param file 上传的分片文件
     * @param fileHash 文件哈希标识
     * @param chunkIndex 当前分片序号
     * @param chunkCount 分片总数
     * @param filename 原始文件名
     * @return 当前分片上传结果
     * @throws IOException 分片保存失败时抛出
     */
    @PostMapping("/chunk")
    public ChunkUploadResponse uploadChunk(@RequestParam("file") MultipartFile file,
                                           @RequestParam("fileHash") String fileHash,
                                           @RequestParam("chunkIndex") int chunkIndex,
                                           @RequestParam("chunkCount") int chunkCount,
                                           @RequestParam("filename") String filename) throws IOException {
        return uploadService.uploadChunk(file, fileHash, chunkIndex, chunkCount, filename);
    }

    /**
     * 合并指定文件的所有分片。
     *
     * @param request 分片合并请求
     * @return 合并完成后的文件访问地址
     * @throws IOException 分片读取、合并或清理失败时抛出
     */
    @PostMapping("/merge")
    public UploadResponse mergeChunks(@RequestBody MergeRequest request) throws IOException {
        return uploadService.mergeChunks(request);
    }
}
