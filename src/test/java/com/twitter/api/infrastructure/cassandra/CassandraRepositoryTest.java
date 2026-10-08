package com.twitter.api.infrastructure.cassandra;
import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.*;
import com.twitter.api.business.domain.entity.*;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import tools.jackson.databind.json.JsonMapper;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class CassandraRepositoryTest {
    @Test void publicationRoundTripKeepsRelationsTimestampsAndDeletion() {
        var session = mock(CqlSession.class);
        var statement = mock(PreparedStatement.class);
        var bound = mock(BoundStatement.class);
        when(session.prepare(anyString())).thenReturn(statement);
        when(statement.bind(any(Object[].class))).thenReturn(bound);
        var mapper = JsonMapper.builder().build();
        var repo = new CassandraPublicacionRepository(session, mapper);
        var user = new Usuario("Ana", "ana@example.com", "bcrypt-hash"); user.setId("user");
        var post = new Publicacion("hola", user, new Imagen("uploads/user/a", "image/png"));
        repo.save(post);
        assertThat(post.getId()).isNotNull();
        assertThat(post.getCreado()).isNotNull();
        assertThat(post.getImagen().getId()).isNotNull();
        var row = mock(Row.class);
        var result = mock(ResultSet.class);
        when(session.execute(bound)).thenReturn(result);
        when(result.one()).thenReturn(row);
        when(row.getString("payload")).thenReturn(mapper.writeValueAsString(post));
        var restored = repo.findById(post.getId()).orElseThrow();
        assertThat(restored.getCreado()).isEqualTo(post.getCreado());
        assertThat(restored.getUsuario().getEmail()).isEqualTo(user.getEmail());
        assertThat(restored.getImagen().getRefS3()).isEqualTo("uploads/user/a");
        restored.setEliminado(true);
        repo.save(restored);
        when(row.getString("payload")).thenReturn(mapper.writeValueAsString(restored));
        assertThat(repo.findByIdAndEliminadoFalse(post.getId())).isEmpty();
    }
    @Test void conditionalRegistrationRejectsDuplicateEmail() {
        var session = mock(CqlSession.class);
        var statement = mock(PreparedStatement.class);
        var bound = mock(BoundStatement.class);
        var result = mock(ResultSet.class);
        when(session.prepare(anyString())).thenReturn(statement);
        when(statement.bind(any(Object[].class))).thenReturn(bound);
        when(session.execute(bound)).thenReturn(result);
        when(result.wasApplied()).thenReturn(true, false);
        var repo = new CassandraUsuarioRepository(session, JsonMapper.builder().build());
        var first = repo.saveAndFlush(new Usuario("Ana", "ana@example.com", "hash"));
        var second = new Usuario("Otra", "ANA@example.com", "otro-hash");
        assertThatThrownBy(() -> repo.saveAndFlush(second)).isInstanceOf(DataIntegrityViolationException.class);
        assertThat(second.getId()).isEqualTo(first.getId());
    }
}
