package com.twitter.api.business.persistence.repository;

import com.twitter.api.business.domain.entity.BaseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface BaseRepository<T extends BaseEntity> {
    <S extends T> S save(S entity);
    <S extends T> S saveAndFlush(S entity);
    Optional<T> findById(String id);
    List<T> findAll();
    Page<T> findByEliminadoFalse(Pageable pageable);
}
