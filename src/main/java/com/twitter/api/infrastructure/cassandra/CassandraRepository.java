package com.twitter.api.infrastructure.cassandra;

import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.PreparedStatement;
import com.twitter.api.business.domain.entity.*;
import com.twitter.api.business.persistence.repository.BaseRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.DeserializationFeature;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;

/** Single canonical row per aggregate: no cross-table pseudo-transactions. */
abstract class CassandraRepository<T extends BaseEntity> implements BaseRepository<T> {
    protected final CqlSession session;
    private final ObjectMapper mapper;
    private final Class<T> type;
    private final PreparedStatement get, all, put, insert;
    CassandraRepository(CqlSession session, ObjectMapper mapper, Class<T> type, String table) {
        this.session = session; this.mapper = mapper; this.type = type;
        get = session.prepare("SELECT payload FROM " + table + " WHERE id = ?");
        all = session.prepare("SELECT payload FROM " + table);
        put = session.prepare("INSERT INTO " + table + " (id, payload) VALUES (?, ?)");
        insert = session.prepare("INSERT INTO " + table + " (id, payload) VALUES (?, ?) IF NOT EXISTS");
    }
    private void initialize(T entity) {
        if (entity.getId() == null) entity.setId(UUID.randomUUID().toString());
        if (entity instanceof Imagen image && image.getCreado() == null)
            image.setCreado(LocalDateTime.now(ZoneOffset.UTC));
        if (entity instanceof Publicacion post) {
            if (post.getCreado() == null) post.setCreado(LocalDateTime.now(ZoneOffset.UTC));
            if (post.getImagen() != null) initializeImage(post.getImagen());
        }
    }
    private void initializeImage(Imagen image) {
        if (image.getId() == null) image.setId(UUID.randomUUID().toString());
        if (image.getCreado() == null) image.setCreado(LocalDateTime.now(ZoneOffset.UTC));
    }
    @Override public <S extends T> S save(S entity) {
        initialize(entity);
        session.execute(put.bind(entity.getId(), mapper.writeValueAsString(entity)));
        return entity;
    }
    @Override public <S extends T> S saveAndFlush(S entity) {
        initialize(entity);
        if (!session.execute(insert.bind(entity.getId(), mapper.writeValueAsString(entity))).wasApplied())
            throw new DataIntegrityViolationException("La entidad ya existe");
        return entity;
    }
    private T decode(String payload) {
        return mapper.readerFor(type).without(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).readValue(payload);
    }
    @Override public Optional<T> findById(String id) {
        var row = session.execute(get.bind(id)).one();
        return row == null ? Optional.empty() : Optional.of(decode(row.getString("payload")));
    }
    @Override public List<T> findAll() {
        List<T> result = new ArrayList<>();
        session.execute(all.bind()).forEach(row -> result.add(decode(row.getString("payload"))));
        return result;
    }
    @Override public Page<T> findByEliminadoFalse(Pageable pageable) {
        var active = new ArrayList<>(findAll().stream().filter(e -> !e.isEliminado()).toList());
        if (type == Publicacion.class) active.sort(Comparator
                .comparing((T e) -> ((Publicacion)e).getCreado()).thenComparing(BaseEntity::getId).reversed());
        int from = (int)Math.min(pageable.getOffset(), active.size());
        int to = (int)Math.min((long)from + pageable.getPageSize(), active.size());
        return new PageImpl<>(active.subList(from, to), pageable, active.size());
    }
}
