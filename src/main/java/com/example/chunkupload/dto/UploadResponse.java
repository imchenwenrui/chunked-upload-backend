package com.example.chunkupload.dto;

/**
 * 文件上传或分片合并完成后的响应数据。
 */
public class UploadResponse {

    private String url;

    /**
     * 创建空的上传响应。
     */
    public UploadResponse() {
    }

    /**
     * 创建上传响应。
     *
     * @param url 文件访问地址
     */
    public UploadResponse(String url) {
        this.url = url;
    }

    /**
     * 返回文件访问地址。
     *
     * @return 文件访问地址
     */
    public String getUrl() {
        return url;
    }

    /**
     * 设置文件访问地址。
     *
     * @param url 文件访问地址
     */
    public void setUrl(String url) {
        this.url = url;
    }
}
