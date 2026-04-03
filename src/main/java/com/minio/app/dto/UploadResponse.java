package com.minio.app.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class UploadResponse {
    @JsonProperty("file")
    private FileDTO file;
    
    @JsonProperty("message")
    private String message;

    public FileDTO getFile() {
        return file;
    }

    public void setFile(FileDTO file) {
        this.file = file;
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
        private FileDTO file;
        private String message;

        public Builder file(FileDTO file) {
            this.file = file;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public UploadResponse build() {
            UploadResponse response = new UploadResponse();
            response.file = this.file;
            response.message = this.message;
            return response;
        }
    }
}
