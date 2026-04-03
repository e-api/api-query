package com.minio.app.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class CompleteMultipartUploadRequest {
    @JsonProperty("upload_id")
    private String uploadId;
    
    @JsonProperty("parts")
    private List<PartInfo> parts;

    public String getUploadId() {
        return uploadId;
    }

    public void setUploadId(String uploadId) {
        this.uploadId = uploadId;
    }

    public List<PartInfo> getParts() {
        return parts;
    }

    public void setParts(List<PartInfo> parts) {
        this.parts = parts;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String uploadId;
        private List<PartInfo> parts;

        public Builder uploadId(String uploadId) {
            this.uploadId = uploadId;
            return this;
        }

        public Builder parts(List<PartInfo> parts) {
            this.parts = parts;
            return this;
        }

        public CompleteMultipartUploadRequest build() {
            CompleteMultipartUploadRequest request = new CompleteMultipartUploadRequest();
            request.uploadId = this.uploadId;
            request.parts = this.parts;
            return request;
        }
    }

    public static class PartInfo {
        @JsonProperty("part_number")
        private Integer partNumber;
        
        @JsonProperty("etag")
        private String etag;

        public Integer getPartNumber() {
            return partNumber;
        }

        public void setPartNumber(Integer partNumber) {
            this.partNumber = partNumber;
        }

        public String getEtag() {
            return etag;
        }

        public void setEtag(String etag) {
            this.etag = etag;
        }

        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            private Integer partNumber;
            private String etag;

            public Builder partNumber(Integer partNumber) {
                this.partNumber = partNumber;
                return this;
            }

            public Builder etag(String etag) {
                this.etag = etag;
                return this;
            }

            public PartInfo build() {
                PartInfo partInfo = new PartInfo();
                partInfo.partNumber = this.partNumber;
                partInfo.etag = this.etag;
                return partInfo;
            }
        }
    }
}
