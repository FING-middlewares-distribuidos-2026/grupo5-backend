package com.plaza.api.business.persistence.repository;

import com.plaza.api.business.domain.entity.BaseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface BaseRepository<T extends BaseEntity>
        extends JpaRepository<T, String>, JpaSpecificationExecutor<T> {

    Page<T> findByEliminadoFalse(Pageable pageable);
}
