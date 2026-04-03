# MinIO Spring Boot Application (replicate-query-data)

A Spring Boot application that provides file upload/download capabilities with MinIO object storage and PostgreSQL metadata persistence. Replicates functionality from the Go-based minio-go-ast repository.

## Features

- Single file upload (< 10MB)
- Multipart chunked file uploads for large files
- Presigned URL generation for secure access and direct uploads
- PostgreSQL metadata storage with full file history
- CORS support for cross-origin requests
- RESTful API endpoints with comprehensive error handling
- Health check endpoint
- Interactive web UI for testing all endpoints
- Environment variable configuration via .env file

## Technology Stack

- **Java**: OpenJDK 21.0.10 LTS
- **Framework**: Spring Boot 3.2.3
- **Build Tool**: Maven 3.9.14
- **Database**: PostgreSQL 18.1
- **Object Storage**: MinIO (external or Docker)
- **Port**: 8080 (Tomcat embedded)

## Prerequisites

- Java 21 LTS (or compatible JDK)
- Maven 3.9+
- PostgreSQL 15+ (running)
- MinIO server (running)
- curl or similar HTTP client (optional, for testing)

## Project Structure

```
replicate-query-data/
├── src/
│   ├── main/
│   │   ├── java/com/minio/app/
│   │   │   ├── controller/FileController.java      # REST API endpoints
│   │   │   ├── service/
│   │   │   │   ├── FileService.java               # Business logic
│   │   │   │   └── MinioService.java              # MinIO integration
│   │   │   ├── model/FileRecord.java              # JPA entity
│   │   │   ├── dto/                               # Data Transfer Objects
│   │   │   ├── repository/FileRepository.java     # Data access layer
│   │   │   ├── config/
│   │   │   │   ├── MinioConfig.java              # MinIO configuration
│   │   │   │   └── EnvironmentConfig.java        # .env file loading
│   │   │   └── MinioSpringBootApplication.java   # Main entry point
│   │   └── resources/
│   │       ├── application.yml                    # Spring configuration
│   │       └── static/test.html                   # Testing UI
│   └── test/
├── pom.xml                                         # Maven dependencies
├── .env                                            # Environment variables (git ignored)
├── docker-compose.yml                             # Docker services definition
└── README.md                                       # This file
```

## Quick Start

### 1. Setup Project Location

```bash
cd /www/wwwroot/default/replicate-query-data
```

### 2. Configure Environment Variables

Create or update `.env` file in the project root:

```bash
# MinIO Configuration
MINIO_ENDPOINT=https://storage.example.com
MINIO_ACCESS_KEY=your_access_key
MINIO_SECRET_KEY=your_secret_key
MINIO_BUCKET=product-images
MINIO_USE_SSL=true

# Database Configuration
DATABASE_URL=jdbc:postgresql://172.18.0.3:5432/minio_app?sslmode=disable
DB_USER=postgres
DB_PASSWORD=your_db_password
```

### 3. Build the Project

```bash
mvn clean package -DskipTests
```

### 4. Run the Application

```bash
java -jar target/replicate-query-data-1.0.0.jar
```

The application will start on `http://localhost:8080`

### 5. Verify Application

```bash
# Health check
curl http://localhost:8080/api/v1/health

# Expected response
{"status":"healthy"}

# Access test UI
open http://localhost:8080/test.html
```

## Configuration

### Via Environment Variables (.env file)

Create a `.env` file in the project root with these settings:

```env
# MinIO Configuration
MINIO_ENDPOINT=https://storage.example.com
MINIO_ACCESS_KEY=your_access_key_here
MINIO_SECRET_KEY=your_secret_key_here
MINIO_BUCKET=product-images
MINIO_USE_SSL=true

# PostgreSQL Configuration
DATABASE_URL=jdbc:postgresql://localhost:5432/minio_app?sslmode=disable
DB_USER=postgres
DB_PASSWORD=your_password_here
```

### Via application.yml

The application automatically substitutes environment variables:

```yaml
spring:
  datasource:
    url: ${DATABASE_URL:jdbc:postgresql://localhost:5432/minio_app}
    username: ${DB_USER:postgres}
    password: ${DB_PASSWORD:password}
    
minio:
  url: ${MINIO_ENDPOINT:http://localhost:9000}
  access-key: ${MINIO_ACCESS_KEY:minioadmin}
  secret-key: ${MINIO_SECRET_KEY:minioadmin}
  bucket-name: ${MINIO_BUCKET:product-images}
  use-ssl: ${MINIO_USE_SSL:false}
```

**Note**: Variables loaded from `.env` take precedence over `application.yml` defaults.

## REST API Endpoints

### Health Check
```
GET /api/v1/health
Response: {"status":"healthy"}
```

### File Upload - Single File
```
POST /api/v1/upload
Content-Type: multipart/form-data
Body: file=@/path/to/file

Response:
{
  "file": {
    "id": 1,
    "objectName": "1712182934000-document.pdf",
    "originalName": "document.pdf",
    "contentType": "application/pdf",
    "size": 1024000,
    "etag": "abc123def456",
    "uploadedBy": "system",
    "createdAt": "2026-04-04T10:15:34",
    "updatedAt": "2026-04-04T10:15:34"
  }
}
```

### File Upload - Initiate Multipart
```
POST /api/v1/upload/multipart
Content-Type: application/json
Body:
{
  "file_name": "large-video.mp4",
  "total_size": 104857600,
  "part_size": 5242880,
  "content_type": "video/mp4"
}

Response:
{
  "uploadId": "upload-1712182934000",
  "partSize": 5242880,
  "totalParts": 20,
  "presignedUrls": ["https://storage.example.com/...", ...]
}
```

### File Upload - Complete Multipart
```
POST /api/v1/upload/complete/{objectName}
Content-Type: application/json
Body:
{
  "upload_id": "upload-1712182934000",
  "parts": [
    {"part_number": 1, "etag": "abc123"},
    {"part_number": 2, "etag": "def456"}
  ]
}

Response: FileDTO (same as single upload response)
```

### Presigned URL Generation
```
POST /api/v1/presigned
Content-Type: application/json
Body:
{
  "object_name": "1712182934000-document.pdf",
  "method": "GET",
  "expiry": 1800
}

Response:
{
  "url": "https://storage.example.com/product-images/1712182934000-document.pdf?...",
  "expiry": "2026-04-04T10:45:34"
}
```

**Methods**: 
- `GET` - Generate signed download URL
- `PUT` - Generate signed upload URL

**Expiry**: Duration in seconds (default: 3600 seconds / 1 hour)

### File Operations
```
# List all files
GET /api/v1/files
Response: [FileDTO, FileDTO, ...]

# Get file metadata by ID
GET /api/v1/files/{id}
Response: FileDTO

# Get presigned download URL (1 hour expiry)
GET /api/v1/download/{objectName}
Response:
{
  "url": "https://storage.example.com/product-images/...",
  "expiry": "2026-04-04T11:15:34"
}

# Get presigned upload URL (15 minutes expiry)
GET /api/v1/presigned/upload/{objectName}
Response:
{
  "url": "https://storage.example.com/product-images/...",
  "expiry": "2026-04-04T10:30:34"
}

# Delete file
DELETE /api/v1/files/{objectName}
Response: {"message": "File deleted successfully"}
```

## Usage Examples

### Testing with Web UI

Access the interactive test page at `http://localhost:8080/test.html` which provides buttons to test all endpoints.

### Using curl

**Upload a file**
```bash
curl -X POST -F "file=@document.pdf" \
  http://localhost:8080/api/v1/upload
```

**List all files**
```bash
curl http://localhost:8080/api/v1/files
```

**Generate presigned download URL**
```bash
curl -X POST http://localhost:8080/api/v1/presigned \
  -H "Content-Type: application/json" \
  -d '{
    "object_name": "1712182934000-document.pdf",
    "method": "GET",
    "expiry": 3600
  }'
```

**Delete a file**
```bash
curl -X DELETE \
  http://localhost:8080/api/v1/files/1712182934000-document.pdf
```

### Direct Download

Once you have a presigned URL, download the file directly:

```bash
curl https://storage.example.com/product-images/1712182934000-document.pdf?... \
  -o document.pdf
```

## Database Schema

The application automatically creates the following table using Hibernate JPA:

```sql
CREATE TABLE files (
    id SERIAL PRIMARY KEY,
    object_name VARCHAR(255) NOT NULL UNIQUE,
    original_name VARCHAR(255) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    size BIGINT NOT NULL,
    etag VARCHAR(255) NOT NULL,
    uploaded_by VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_files_created_at ON files(created_at DESC);
CREATE INDEX idx_files_uploaded_by ON files(uploaded_by);
CREATE INDEX idx_files_object_name ON files(object_name);
```

## Integration with External MinIO

The application supports external MinIO servers (like `storage.example.com`):

1. **HTTPS Support**: The endpoint URL automatically strips the `https://` protocol prefix
2. **Credentials**: Access keys loaded from environment variables
3. **SSL**: Configure `MINIO_USE_SSL=true` when using HTTPS endpoints
4. **Bucket**: Automatically uses the configured bucket name

Example with external MinIO:
```env
MINIO_ENDPOINT=https://storage.example.com
MINIO_USE_SSL=true
```

## Troubleshooting

### Application Won't Start

**Port 8080 already in use**
```bash
# Kill existing process
kill -9 $(lsof -t -i:8080)

# Or start on different port
java -Dserver.port=8081 -jar target/replicate-query-data-1.0.0.jar
```

### Database Connection Failed

```bash
# Verify PostgreSQL is running
sudo service postgresql status

# Check connection string
echo $DATABASE_URL

# Test connection directly
psql "$DATABASE_URL" -U "$DB_USER" -c "SELECT 1"
```

### MinIO Connection Failed

```bash
# Check if MinIO is reachable
curl -I "$(echo $MINIO_ENDPOINT | sed 's|https://||')"

# Verify credentials are loaded
grep "MinIO Configuration:" /path/to/logs
```

### Presigned URL Returns "Access Denied"

This indicates:
- ✅ Credentials are correctly loaded
- ⚠️ User/role lacks permission on MinIO server
- Solution: Check MinIO IAM policies or use credentials with higher privileges

### Build Failures

```bash
# Clean rebuild with all dependencies
mvn clean package -DskipTests -U

# Check Java version
java -version
# Expected: JDK 21 or compatible

# Check Maven version
mvn -version
# Expected: 3.9+
```

## Performance Considerations

- **File Size Limits**: Single upload recommended < 10MB (use multipart for larger files)
- **Part Size**: Default 5MB, adjust `part_size` based on network conditions
- **Presigned URL Expiry**: Default 1 hour for downloads, 15 minutes for uploads
- **Database Indexes**: Created automatically on `created_at`, `uploaded_by`, `object_name`
- **Connection Pooling**: HikariCP configured by default

## Security Best Practices

1. **Environment Variables**: Never commit `.env` file to git (already in .gitignore)
2. **Presigned URLs**: Use appropriate expiry times based on use case
3. **MinIO Policies**: Implement IAM policies for access control
4. **HTTPS**: Always use `MINIO_USE_SSL=true` for external MinIO servers
5. **Authentication**: Frontend should implement proper user authentication
6. **CORS**: Currently enabled for all origins (`*`) - restrict in production

## Development

### Running Tests

```bash
mvn test
```

### Building Without Tests

```bash
mvn clean package -DskipTests
```

### Adding Logging

The application uses SLF4J. To see detailed logs:

```bash
java -jar target/replicate-query-data-1.0.0.jar --debug
```

## Docker Deployment

Using Docker Compose (if available):

```bash
docker-compose up --build
```

Or manually build and run:

```bash
docker build -t replicate-query-data .
docker run -p 8080:8080 \
  -e MINIO_ENDPOINT=... \
  -e MINIO_ACCESS_KEY=... \
  -e MINIO_SECRET_KEY=... \
  -e DATABASE_URL=... \
  replicate-query-data
```

## Production Deployment

### Systemd Service

Create `/etc/systemd/system/replicate-query-data.service`:

```ini
[Unit]
Description=MinIO Spring Boot Application
After=network.target

[Service]
Type=simple
User=www-data
WorkingDirectory=/www/wwwroot/default/replicate-query-data
EnvironmentFile=/www/wwwroot/default/replicate-query-data/.env
ExecStart=/usr/bin/java -jar target/replicate-query-data-1.0.0.jar
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

Then enable and start:

```bash
systemctl enable replicate-query-data
systemctl start replicate-query-data
```

### Nginx Reverse Proxy

```nginx
upstream spring_app {
    server localhost:8080;
}

server {
    listen 80;
    server_name api.example.com;
    client_max_body_size 100M;

    location / {
        proxy_pass http://spring_app;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

## Response Status Codes

| Code | Meaning |
|------|---------|
| 200 | Success |
| 201 | Created |
| 400 | Bad Request - Invalid parameters |
| 404 | Not Found - File doesn't exist |
| 500 | Server Error - Check logs |

## File Size Recommendations

| Upload Type | Max Size | Method |
|------------|----------|--------|
| Single Upload | 50MB | POST /api/v1/upload |
| Optimal Single | <10MB | POST /api/v1/upload |
| Large Files | >100MB | POST /api/v1/upload/multipart |
| Recommended Part | - | 5-10MB per part |

## Support & Issues

- Check application logs for detailed error messages
- Verify all environment variables are set correctly
- Ensure PostgreSQL and MinIO are accessible
- Test endpoints with `test.html` or curl first

## License

MIT License
