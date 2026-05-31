package com.example.chunkupload.service;

import com.example.chunkupload.dto.CheckUploadResponse;
import com.example.chunkupload.dto.ChunkUploadResponse;
import com.example.chunkupload.dto.MergeRequest;
import com.example.chunkupload.dto.UploadResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * 文件上传业务服务，负责普通上传、分片上传、秒传检查和分片合并。
 */
@Service
public class UploadService {

    private final Path uploadRoot;
    private Path filesDir;
    private Path chunksDir;

    /**
     * 创建上传服务。
     *
     * @param uploadDir 上传文件根目录配置
     */
    public UploadService(@Value("${app.upload-dir:upload}") String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    /**
     * 初始化上传文件目录和分片目录。
     *
     * @throws IOException 目录创建失败时抛出
     */
    @PostConstruct
    public void init() throws IOException {
        filesDir = uploadRoot.resolve("files").normalize();
        chunksDir = uploadRoot.resolve("chunks").normalize();
        Files.createDirectories(filesDir);
        Files.createDirectories(chunksDir);
    }

    /**
     * 保存普通上传文件。
     *
     * @param file 上传的文件
     * @return 上传完成后的文件访问地址
     * @throws IOException 文件读取或保存失败时抛出
     */
    public UploadResponse normalUpload(MultipartFile file) throws IOException {
        String filename = sanitizeFilename(file.getOriginalFilename());
        String storedName = System.currentTimeMillis() + "-" + filename;
        Path target = filesDir.resolve(storedName).normalize();
        assertInside(filesDir, target);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        return new UploadResponse(toPublicUrl(storedName));
    }

    /**
     * 检查文件是否已完成上传，并返回已存在的分片序号。
     *
     * @param fileHash 文件哈希标识
     * @param filename 原始文件名
     * @return 文件上传状态和已上传分片列表
     * @throws IOException 分片目录读取失败时抛出
     */
    public CheckUploadResponse checkUpload(String fileHash, String filename) throws IOException {
        String safeHash = sanitizeToken(fileHash);
        String safeFilename = sanitizeFilename(filename);
        String storedName = buildStoredName(safeHash, safeFilename);
        Path finalFile = filesDir.resolve(storedName).normalize();
        assertInside(filesDir, finalFile);

        if (Files.exists(finalFile)) {
            return new CheckUploadResponse(true, toPublicUrl(storedName), Collections.<Integer>emptyList());
        }

        Path chunkFolder = chunksDir.resolve(safeHash).normalize();
        assertInside(chunksDir, chunkFolder);
        List<Integer> uploadedChunks = new ArrayList<Integer>();

        if (Files.isDirectory(chunkFolder)) {
            try (Stream<Path> chunkFiles = Files.list(chunkFolder)) {
                chunkFiles
                    .filter(Files::isRegularFile)
                    .forEach(path -> {
                        try {
                            uploadedChunks.add(Integer.parseInt(path.getFileName().toString()));
                        } catch (NumberFormatException ignored) {
                        }
                    });
            }
        }

        Collections.sort(uploadedChunks);
        return new CheckUploadResponse(false, "", uploadedChunks);
    }

    /**
     * 保存单个文件分片。
     *
     * @param file 上传的分片文件
     * @param fileHash 文件哈希标识
     * @param chunkIndex 当前分片序号
     * @param chunkCount 分片总数
     * @param filename 原始文件名
     * @return 当前分片上传结果
     * @throws IOException 分片目录创建或分片保存失败时抛出
     */
    public ChunkUploadResponse uploadChunk(MultipartFile file,
                                           String fileHash,
                                           int chunkIndex,
                                           int chunkCount,
                                           String filename) throws IOException {
        if (chunkIndex < 0 || chunkIndex >= chunkCount) {
            throw new IllegalArgumentException("Invalid chunk index");
        }

        String safeHash = sanitizeToken(fileHash);
        sanitizeFilename(filename);
        Path chunkFolder = chunksDir.resolve(safeHash).normalize();
        assertInside(chunksDir, chunkFolder);
        Files.createDirectories(chunkFolder);

        Path chunkFile = chunkFolder.resolve(String.valueOf(chunkIndex)).normalize();
        assertInside(chunkFolder, chunkFile);

        if (!Files.exists(chunkFile)) {
            Files.copy(file.getInputStream(), chunkFile, StandardCopyOption.REPLACE_EXISTING);
        }

        return new ChunkUploadResponse(true, chunkIndex);
    }

    /**
     * 按分片序号合并文件分片并清理临时分片目录。
     *
     * @param request 分片合并请求
     * @return 合并完成后的文件访问地址
     * @throws IOException 分片读取、写入或目录清理失败时抛出
     */
    public UploadResponse mergeChunks(MergeRequest request) throws IOException {
        if (request.getChunkCount() <= 0) {
            throw new IllegalArgumentException("Invalid chunk count");
        }

        String safeHash = sanitizeToken(request.getFileHash());
        String safeFilename = sanitizeFilename(request.getFilename());
        String storedName = buildStoredName(safeHash, safeFilename);

        Path chunkFolder = chunksDir.resolve(safeHash).normalize();
        assertInside(chunksDir, chunkFolder);
        if (!Files.isDirectory(chunkFolder)) {
            throw new IllegalArgumentException("Chunk folder does not exist");
        }

        for (int i = 0; i < request.getChunkCount(); i++) {
            Path chunkFile = chunkFolder.resolve(String.valueOf(i)).normalize();
            assertInside(chunkFolder, chunkFile);
            if (!Files.exists(chunkFile)) {
                throw new IllegalArgumentException("Missing chunk: " + i);
            }
        }

        Path finalFile = filesDir.resolve(storedName).normalize();
        assertInside(filesDir, finalFile);

        try (OutputStream outputStream = Files.newOutputStream(finalFile,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE)) {
            for (int i = 0; i < request.getChunkCount(); i++) {
                Path chunkFile = chunkFolder.resolve(String.valueOf(i)).normalize();
                try (InputStream inputStream = Files.newInputStream(chunkFile)) {
                    byte[] buffer = new byte[8192];
                    int length;
                    while ((length = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, length);
                    }
                }
            }
        }

        deleteDirectory(chunkFolder);
        return new UploadResponse(toPublicUrl(storedName));
    }

    /**
     * 清理并校验文件名，防止路径穿越和空文件名。
     *
     * @param filename 原始文件名
     * @return 清理后的安全文件名
     */
    private String sanitizeFilename(String filename) {
        String cleanName = StringUtils.cleanPath(filename == null ? "file" : filename);
        int unixIndex = cleanName.lastIndexOf('/');
        int windowsIndex = cleanName.lastIndexOf('\\');
        int index = Math.max(unixIndex, windowsIndex);
        if (index >= 0) {
            cleanName = cleanName.substring(index + 1);
        }
        cleanName = cleanName.replaceAll("[\\r\\n]", "_");
        if (cleanName.contains("..") || cleanName.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid filename");
        }
        return cleanName;
    }

    /**
     * 清理用户传入的标识字符串，仅保留安全字符。
     *
     * @param token 原始标识字符串
     * @return 清理后的安全标识字符串
     */
    private String sanitizeToken(String token) {
        if (token == null) {
            throw new IllegalArgumentException("Invalid token");
        }
        String safe = token.replaceAll("[^a-zA-Z0-9._-]", "_");
        if (safe.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid token");
        }
        return safe;
    }

    /**
     * 根据文件哈希和文件名生成最终存储文件名。
     *
     * @param fileHash 文件哈希标识
     * @param filename 清理后的文件名
     * @return 最终存储文件名
     */
    private String buildStoredName(String fileHash, String filename) {
        return fileHash + "-" + filename;
    }

    /**
     * 将存储文件名转换为公开访问路径。
     *
     * @param storedName 存储文件名
     * @return 文件公开访问路径
     */
    private String toPublicUrl(String storedName) {
        return "/upload/files/" + storedName;
    }

    /**
     * 校验子路径是否位于指定父目录内。
     *
     * @param parent 允许访问的父目录
     * @param child 待校验的子路径
     */
    private void assertInside(Path parent, Path child) {
        if (!child.normalize().startsWith(parent.normalize())) {
            throw new IllegalArgumentException("Invalid path");
        }
    }

    /**
     * 递归删除目录及其内容。
     *
     * @param directory 待删除目录
     * @throws IOException 目录遍历或文件删除失败时抛出
     */
    private void deleteDirectory(Path directory) throws IOException {
        if (!Files.exists(directory)) {
            return;
        }
        List<Path> paths = new ArrayList<Path>();
        Files.walk(directory).forEach(paths::add);
        paths.sort(Comparator.reverseOrder());
        for (Path path : paths) {
            Files.deleteIfExists(path);
        }
    }
}
