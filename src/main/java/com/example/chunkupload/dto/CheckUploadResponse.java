package com.example.chunkupload.dto;

import java.util.List;

/**
 * 文件上传检查接口的响应数据。
 */
public class CheckUploadResponse {

    private boolean uploaded;
    private String url;
    private List<Integer> uploadedChunks;

    /**
     * 创建空的上传检查响应。
     */
    public CheckUploadResponse() {
    }

    /**
     * 创建上传检查响应。
     *
     * @param uploaded 文件是否已完整上传
     * @param url 已上传文件的访问地址
     * @param uploadedChunks 已上传的分片序号列表
     */
    public CheckUploadResponse(boolean uploaded, String url, List<Integer> uploadedChunks) {
        this.uploaded = uploaded;
        this.url = url;
        this.uploadedChunks = uploadedChunks;
    }

    /**
     * 返回文件是否已完整上传。
     *
     * @return 文件已完整上传时返回 true
     */
    public boolean isUploaded() {
        return uploaded;
    }

    /**
     * 设置文件是否已完整上传。
     *
     * @param uploaded 文件是否已完整上传
     */
    public void setUploaded(boolean uploaded) {
        this.uploaded = uploaded;
    }

    /**
     * 返回已上传文件的访问地址。
     *
     * @return 文件访问地址，未完整上传时可为空字符串
     */
    public String getUrl() {
        return url;
    }

    /**
     * 设置已上传文件的访问地址。
     *
     * @param url 文件访问地址
     */
    public void setUrl(String url) {
        this.url = url;
    }

    /**
     * 返回已上传的分片序号列表。
     *
     * @return 已上传分片序号列表
     */
    public List<Integer> getUploadedChunks() {
        return uploadedChunks;
    }

    /**
     * 设置已上传的分片序号列表。
     *
     * @param uploadedChunks 已上传分片序号列表
     */
    public void setUploadedChunks(List<Integer> uploadedChunks) {
        this.uploadedChunks = uploadedChunks;
    }
}
