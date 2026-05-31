package com.example.chunkupload.dto;

/**
 * 单个分片上传接口的响应数据。
 */
public class ChunkUploadResponse {

    private boolean success;
    private int chunkIndex;

    /**
     * 创建空的分片上传响应。
     */
    public ChunkUploadResponse() {
    }

    /**
     * 创建分片上传响应。
     *
     * @param success 分片是否上传成功
     * @param chunkIndex 当前分片序号
     */
    public ChunkUploadResponse(boolean success, int chunkIndex) {
        this.success = success;
        this.chunkIndex = chunkIndex;
    }

    /**
     * 返回分片是否上传成功。
     *
     * @return 上传成功时返回 true
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * 设置分片是否上传成功。
     *
     * @param success 分片是否上传成功
     */
    public void setSuccess(boolean success) {
        this.success = success;
    }

    /**
     * 返回当前分片序号。
     *
     * @return 当前分片序号
     */
    public int getChunkIndex() {
        return chunkIndex;
    }

    /**
     * 设置当前分片序号。
     *
     * @param chunkIndex 当前分片序号
     */
    public void setChunkIndex(int chunkIndex) {
        this.chunkIndex = chunkIndex;
    }
}
