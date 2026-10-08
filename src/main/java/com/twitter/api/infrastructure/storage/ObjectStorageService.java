package com.twitter.api.infrastructure.storage;

import com.twitter.api.business.logic.error.ErrorServiceException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import java.io.IOException;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
@ConditionalOnProperty(name = "storage.s3.enabled", havingValue = "true")
public class ObjectStorageService {
    private static final Set<String> IMAGES = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");
    private final S3Client s3;
    private final String bucket;
    public ObjectStorageService(S3Client s3, @Value("${storage.s3.bucket}") String bucket) {
        this.s3 = s3; this.bucket = bucket;
    }
    public record StoredObject(String refS3, String contentType, long size) { }
    public StoredObject upload(String userId, MultipartFile file, boolean image) {
        if (file.isEmpty()) throw new ErrorServiceException(HttpStatus.BAD_REQUEST, "empty_file", "El archivo está vacío.");
        String type = file.getContentType() == null ? "application/octet-stream"
                : file.getContentType().trim().toLowerCase(Locale.ROOT);
        if (image && !IMAGES.contains(type)) throw new ErrorServiceException(HttpStatus.BAD_REQUEST,
                "invalid_image_type", "La imagen debe ser JPG, PNG, WEBP o GIF.");
        String key = "uploads/" + userId + "/" + UUID.randomUUID();
        try (var stream = file.getInputStream()) {
            s3.putObject(PutObjectRequest.builder().bucket(bucket).key(key).contentType(type).build(),
                    RequestBody.fromInputStream(stream, file.getSize()));
            return new StoredObject(key, type, file.getSize());
        } catch (IOException | software.amazon.awssdk.core.exception.SdkException exception) {
            throw unavailable();
        }
    }
    public ResponseInputStream<GetObjectResponse> read(String userId, String key) {
        if (!key.startsWith("uploads/" + userId + "/")) throw new ErrorServiceException(
                HttpStatus.FORBIDDEN, "not_file_owner", "Sólo el autor puede leer el archivo.");
        try {
            return s3.getObject(GetObjectRequest.builder().bucket(bucket).key(key).build());
        } catch (S3Exception exception) {
            if (exception.statusCode() == 404) throw new ErrorServiceException(HttpStatus.NOT_FOUND,
                    "file_not_found", "El archivo no existe.");
            throw unavailable();
        } catch (software.amazon.awssdk.core.exception.SdkException exception) {
            throw unavailable();
        }
    }
    private ErrorServiceException unavailable() {
        return new ErrorServiceException(HttpStatus.SERVICE_UNAVAILABLE, "storage_unavailable",
                "No se pudo acceder al almacenamiento de archivos.");
    }
}
