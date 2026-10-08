package com.twitter.api.infrastructure.cassandra;
import com.datastax.oss.driver.api.core.CqlSession;
import org.springframework.boot.health.contributor.*;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
@Component("cassandraHealthIndicator")
@Profile("cassandra")
public class CassandraHealth implements HealthIndicator {
    private final CqlSession session;
    public CassandraHealth(CqlSession session) { this.session = session; }
    @Override public Health health() {
        try {
            session.execute("SELECT id FROM usuarios LIMIT 1");
            return Health.up().build();
        } catch (Exception exception) { return Health.down().build(); }
    }
}
