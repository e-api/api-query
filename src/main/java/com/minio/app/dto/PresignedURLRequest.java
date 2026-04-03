package com.minio.app.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public class PresignedURLRequest {
    @NotBlank(message = "Object name is required")
    @JsonProperty("object_name")
    private String objectName;
    
    @JsonProperty("method")
    private String method;
    
    @JsonProperty("expiry")
    private Integer expiry;

    public String getObjectName() {
        return objectName;
    }

    public void setObjectName(String objectName) {
        this.objectName = objectName;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public Integer getExpiry() {
        return expiry;
    }

    public void setExpiry(Integer expiry) {
        this.expiry = expiry;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String objectName;
        private String method;
        private Integer expiry;

        public Builder objectName(String objectName) {
            this.objectName = objectName;
            return this;
        }

        public Builder method(String method) {
            this.method = method;
            return this;
        }

        public Builder expiry(Integer expiry) {
            this.expiry = expiry;
            return this;
        }

        public PresignedURLRequest build() {
            PresignedURLRequest request = new PresignedURLRequest();
            request.objectName = this.objectName;
            request.method = this.method;
            request.expiry = this.expiry;
            return request;
        }
    }
}
