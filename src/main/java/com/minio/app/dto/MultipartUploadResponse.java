package com.minio.app.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class MultipartUploadResponse {
    @JsonProperty("upload_id")
    private String uploadId;
    
    @JsonProperty("part_size")
    private Long partSize;
    
    @JsonProperty("total_parts")
    private Integer totalParts;
    
    @JsonProperty("presigned_urls")
    private List<String> presignedUrls;
    
    @JsonProperty("message")
    private String message;

    public String getUploadId() {
        return uploadId;
    }

    public void setUploadId(String uploadId) {
        this.uploadId = uploadId;
    }

    public Long getPartSize() {
        return partSize;
    }

    public void setPartSize(Long partSize) {
        this.partSize = partSize;
    }

    public Integer getTotalParts() {
        return totalParts;
    }

    public void setTotalParts(Integer totalParts) {
        this.totalParts = totalParts;
    }

    public List<String> getPresignedUrls() {
        return presignedUrls;
    }

    public void setPresignedUrls(List<String> presignedUrls) {
        this.presignedUrls = presignedUrls;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String uploadId;
        private Long partSize;
        private Integer totalParts;
        private List<String> presignedUrls;
        private String message;

        public Builder uploadId(String uploadId) {
            this.uploadId = uploadId;
            return this;
        }

        public Builder partSize(Long partSize) {
            this.partSize = partSize;
            return this;
        }

        public Builder totalParts(Integer totalParts) {
            this.totalParts = totalParts;
            return this;
        }

        public Builder presignedUrls(List<String> presignedUrls) {
            this.presignedUrls = presignedUrls;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public MultipartUploadResponse build() {
            MultipartUploadResponse response = new MultipartUploadResponse();
            response.uploadId = this.uploadId;
            response.partSize = this.partSize;
            response.totalParts = this.totalParts;
            response.presignedUrls = this.presignedUrls;
            response.message = this.message;
            return response;
        }
    }
}
