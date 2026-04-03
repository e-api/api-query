package com.minio.app.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

public class PresignedURLResponse {
    @JsonProperty("url")
    private String url;
    
    @JsonProperty("expiry")
    private LocalDateTime expiry;
    
    @JsonProperty("method")
    private String method;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public LocalDateTime getExpiry() {
        return expiry;
    }

    public void setExpiry(LocalDateTime expiry) {
        this.expiry = expiry;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String url;
        private LocalDateTime expiry;
        private String method;

        public Builder url(String url) {
            this.url = url;
            return this;
        }

        public Builder expiry(LocalDateTime expiry) {
            this.expiry = expiry;
            return this;
        }

        public Builder method(String method) {
            this.method = method;
            return this;
        }

        public PresignedURLResponse build() {
            PresignedURLResponse response = new PresignedURLResponse();
            response.url = this.url;
            response.expiry = this.expiry;
            response.method = this.method;
            return response;
        }
    }
}
