package com.twitter.api.infrastructure.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.*;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation;
import software.amazon.awssdk.core.checksums.ResponseChecksumValidation;
import java.net.URI;
import java.time.Duration;

@Configuration
@ConditionalOnProperty(name = "storage.s3.enabled", havingValue = "true")
public class S3Configuration {
    @Bean(destroyMethod = "close")
    S3Client s3Client(@Value("${storage.s3.endpoint}") URI endpoint,
                      @Value("${storage.s3.region}") String region,
                      @Value("${storage.s3.access-key:}") String accessKey,
                      @Value("${storage.s3.secret-key:}") String secretKey,
                      @Value("${storage.s3.bucket}") String bucket) {
        if (!java.util.Set.of("http", "https").contains(endpoint.getScheme()) || endpoint.getHost() == null
                || bucket.isBlank() || region.isBlank()) {
            throw new IllegalArgumentException("S3 requiere endpoint HTTP(S), region y bucket");
        }
        if (accessKey.isBlank() != secretKey.isBlank())
            throw new IllegalArgumentException("Configurar access-key y secret-key S3 juntos");
        AwsCredentialsProvider credentials = accessKey.isBlank() ? DefaultCredentialsProvider.create()
                : StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey));
        return S3Client.builder().endpointOverride(endpoint).region(Region.of(region))
                .credentialsProvider(credentials).forcePathStyle(true)
                .requestChecksumCalculation(RequestChecksumCalculation.WHEN_REQUIRED)
                .responseChecksumValidation(ResponseChecksumValidation.WHEN_REQUIRED)
                .overrideConfiguration(c -> c.apiCallTimeout(Duration.ofSeconds(60))
                        .apiCallAttemptTimeout(Duration.ofSeconds(20)))
                .build();
    }
}
