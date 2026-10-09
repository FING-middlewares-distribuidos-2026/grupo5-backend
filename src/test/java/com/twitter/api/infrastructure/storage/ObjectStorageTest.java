package com.twitter.api.infrastructure.storage;
import com.twitter.api.business.logic.error.ErrorServiceException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.core.sync.RequestBody;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class ObjectStorageTest {
    @Test void uploadsToConfiguredBucketAndAllowsReadByAnotherUser() {
        var s3 = mock(S3Client.class);
        var service = new ObjectStorageService(s3, "configured-bucket");
        var file = new MockMultipartFile("file", "foto.png", "image/png", new byte[]{1, 2, 3});
        var stored = service.upload("user", file, true);
        assertThat(stored.refS3()).startsWith("uploads/user/");
        verify(s3).putObject(argThat((PutObjectRequest r) -> r.bucket().equals("configured-bucket")
                && r.key().equals(stored.refS3()) && r.contentType().equals("image/png")), any(RequestBody.class));
        ResponseInputStream<GetObjectResponse> stream = mock(ResponseInputStream.class);
        when(s3.getObject(any(GetObjectRequest.class))).thenReturn(stream);
        assertThat(service.read("another", stored.refS3())).isSameAs(stream);
        verify(s3).getObject(argThat((GetObjectRequest r) -> r.bucket().equals("configured-bucket")
                && r.key().equals(stored.refS3())));
    }
    @Test void rejectsSvgBeforeSendingAndMapsMissingObject() {
        var s3 = mock(S3Client.class);
        var service = new ObjectStorageService(s3, "bucket");
        assertThatThrownBy(() -> service.upload("user", new MockMultipartFile("file", "a.svg",
                "image/svg+xml", new byte[]{1}), true)).isInstanceOf(ErrorServiceException.class);
        verify(s3, never()).putObject(any(PutObjectRequest.class), any(RequestBody.class));
        when(s3.getObject(any(GetObjectRequest.class))).thenThrow(S3Exception.builder().statusCode(404).build());
        assertThatThrownBy(() -> service.read("user", "uploads/user/missing"))
                .isInstanceOf(ErrorServiceException.class).hasMessage("El archivo no existe.");
    }
}
