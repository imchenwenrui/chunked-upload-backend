package com.example.chunkupload.dto;

/**
 * 分片合并接口的请求数据。
 */
public class MergeRequest {

    private String fileHash;
    private String filename;
    private int chunkCount;

    /**
     * 返回文件哈希标识。
     *
     * @return 文件哈希标识
     */
    public String getFileHash() {
        return fileHash;
    }

    /**
     * 设置文件哈希标识。
     *
     * @param fileHash 文件哈希标识
     */
    public void setFileHash(String fileHash) {
        this.fileHash = fileHash;
    }

    /**
     * 返回原始文件名。
     *
     * @return 原始文件名
     */
    public String getFilename() {
        return filename;
    }

    /**
     * 设置原始文件名。
     *
     * @param filename 原始文件名
     */
    public void setFilename(String filename) {
        this.filename = filename;
    }

    /**
     * 返回分片总数。
     *
     * @return 分片总数
     */
    public int getChunkCount() {
        return chunkCount;
    }

    /**
     * 设置分片总数。
     *
     * @param chunkCount 分片总数
     */
    public void setChunkCount(int chunkCount) {
        this.chunkCount = chunkCount;
    }
}
