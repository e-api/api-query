package com.minio.app.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public class MultipartUploadRequest {
    @NotBlank(message = "File name is required")
    @JsonProperty("file_name")
    private String fileName;
    
    @NotBlank(message = "Content type is required")
    @JsonProperty("content_type")
    private String contentType;
    
    @JsonProperty("total_size")
    private Long totalSize;
    
    @JsonProperty("part_size")
    private Long partSize;

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public Long getTotalSize() {
        return totalSize;
    }

    public void setTotalSize(Long totalSize) {
        this.totalSize = totalSize;
    }

    public Long getPartSize() {
        return partSize;
    }

    public void setPartSize(Long partSize) {
        this.partSize = partSize;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String fileName;
        private String contentType;
        private Long totalSize;
        private Long partSize;

        public Builder fileName(String fileName) {
            this.fileName = fileName;
            return this;
        }

        public Builder contentType(String contentType) {
            this.contentType = contentType;
            return this;
        }

        public Builder totalSize(Long totalSize) {
            this.totalSize = totalSize;
            return this;
        }

        public Builder partSize(Long partSize) {
            this.partSize = partSize;
            return this;
        }

        public MultipartUploadRequest build() {
            MultipartUploadRequest request = new MultipartUploadRequest();
            request.fileName = this.fileName;
            request.contentType = this.contentType;
            request.totalSize = this.totalSize;
            request.partSize = this.partSize;
            return request;
        }
    }
}
