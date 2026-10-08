package com.twitter.api.infrastructure.cassandra;
import com.datastax.oss.driver.api.core.CqlSession;
import com.twitter.api.business.persistence.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Answers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import javax.sql.DataSource;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {"app.cassandra.contact-points=localhost", "app.cassandra.datacenter=test",
        "app.cassandra.keyspace=test", "JWT_SECRET=test-secret-with-at-least-32-characters"})
@ActiveProfiles({"prod", "cassandra"})
class CassandraProfileTest {
    @MockitoBean(name = "cqlSession", answers = Answers.RETURNS_DEEP_STUBS) CqlSession session;
    @Autowired ApplicationContext context;
    @Autowired UsuarioRepository users;
    @Test void clusterProfileStartsWithoutSqlDatasource() {
        assertThat(context.getBeansOfType(DataSource.class)).isEmpty();
        assertThat(users).isInstanceOf(CassandraUsuarioRepository.class);
    }
}
