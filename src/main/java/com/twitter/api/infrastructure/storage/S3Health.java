package com.twitter.api.infrastructure.storage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.health.contributor.*;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.S3Client;
@Component("s3HealthIndicator")
@ConditionalOnProperty(name = "storage.s3.enabled", havingValue = "true")
public class S3Health implements HealthIndicator {
    private final S3Client client;
    private final String bucket;
    public S3Health(S3Client client, @Value("${storage.s3.bucket}") String bucket) {
        this.client = client; this.bucket = bucket;
    }
    @Override public Health health() {
        try {
            client.headBucket(b -> b.bucket(bucket));
            return Health.up().build();
        } catch (Exception exception) { return Health.down().build(); }
    }
}
