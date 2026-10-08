package com.twitter.api.infrastructure.cassandra;

import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.config.DefaultDriverOption;
import com.datastax.oss.driver.api.core.config.DriverConfigLoader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import java.net.InetSocketAddress;
import java.time.Duration;

@Configuration
@Profile("cassandra")
public class CassandraConfiguration {
    @Bean(destroyMethod = "close")
    CqlSession cqlSession(@Value("${app.cassandra.contact-points}") String hosts,
                         @Value("${app.cassandra.port}") int port,
                         @Value("${app.cassandra.datacenter}") String datacenter,
                         @Value("${app.cassandra.keyspace}") String keyspace,
                         @Value("${app.cassandra.username:}") String username,
                         @Value("${app.cassandra.password:}") String password,
                         @Value("${app.cassandra.local-forward:false}") boolean localForward) {
        if (hosts.isBlank() || datacenter.isBlank() || keyspace.isBlank()) {
            throw new IllegalArgumentException("Cassandra requiere contact-points, datacenter y keyspace");
        }
        if (username.isBlank() != password.isBlank()) {
            throw new IllegalArgumentException("Configurar usuario y contraseña Cassandra juntos");
        }
        var config = DriverConfigLoader.programmaticBuilder()
                .withDuration(DefaultDriverOption.REQUEST_TIMEOUT, Duration.ofSeconds(10))
                .withString(DefaultDriverOption.REQUEST_CONSISTENCY, "LOCAL_QUORUM")
                .withString(DefaultDriverOption.REQUEST_SERIAL_CONSISTENCY, "LOCAL_SERIAL");
        if (localForward) {
            // kubectl forwards one pod; discovered pod IPs are unreachable from localhost.
            config.withStringList(DefaultDriverOption.CONTACT_POINTS, java.util.Arrays.stream(hosts.split(",")).map(h -> h.trim() + ":" + port).toList())
                    .withBoolean(DefaultDriverOption.METADATA_TOKEN_MAP_ENABLED, false)
                    .withBoolean(DefaultDriverOption.METADATA_SCHEMA_ENABLED, false)
                    .withDuration(DefaultDriverOption.METADATA_TOPOLOGY_WINDOW, Duration.ZERO)
                    .withString(DefaultDriverOption.LOAD_BALANCING_POLICY_CLASS,
                            "com.twitter.api.infrastructure.cassandra.ContactPointPolicy");
        }
        var builder = CqlSession.builder().withConfigLoader(config.build())
                .withLocalDatacenter(datacenter).withKeyspace(keyspace);
        for (String host : hosts.split(",")) {
            builder.addContactPoint(new InetSocketAddress(host.trim(), port));
        }
        if (!username.isBlank()) builder.withAuthCredentials(username, password);
        return builder.build();
    }
}
