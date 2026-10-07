package com.plaza.api.business.logic.service;

import com.plaza.api.business.domain.entity.BaseEntity;
import com.plaza.api.business.logic.dto.adapter.BaseAdapter;
import com.plaza.api.business.logic.error.ErrorServiceException;
import com.plaza.api.business.persistence.repository.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public abstract class BaseService<T extends BaseEntity, D> {

    protected final BaseRepository<T> repository;
    protected final BaseAdapter<T, D> adaptador;

    protected BaseService(BaseRepository<T> repository, BaseAdapter<T, D> adaptador) {
        this.repository = repository;
        this.adaptador = adaptador;
    }

    @Transactional
    public D alta(D dto) {
        T entidad = adaptador.toEntity(dto);
        entidad.setEliminado(false);
        validar(BaseUseCaseService.ALTA, entidad);
        preAlta(entidad);
        T guardado = repository.save(entidad);
        postAlta(guardado);
        return adaptador.toDTO(guardado);
    }

    @Transactional
    public Optional<D> modificar(String id, D dto) {
        T existente = obtenerEntidad(id);
        T nueva = adaptador.toEntity(dto);
        nueva.setId(id);
        nueva.setEliminado(existente.isEliminado());
        validar(BaseUseCaseService.MODIFICACION, nueva);
        preModificacion(nueva);
        return Optional.of(adaptador.toDTO(repository.save(nueva)));
    }

    @Transactional
    public void baja(String id) {
        T entidad = obtenerEntidad(id);
        validar(BaseUseCaseService.BAJA, entidad);
        preBaja(entidad);
        entidad.setEliminado(true);
        repository.save(entidad);
        postBaja(entidad);
    }

    @Transactional(readOnly = true)
    public Optional<D> obtener(String id) {
        return repository.findById(id).filter(entidad -> !entidad.isEliminado()).map(adaptador::toDTO);
    }

    @Transactional(readOnly = true)
    public List<D> listarActivos() {
        return adaptador.listDTO(repository.findAll().stream().filter(entidad -> !entidad.isEliminado()).toList());
    }

    @Transactional(readOnly = true)
    public Page<D> findAll(Pageable pageable) {
        return repository.findByEliminadoFalse(pageable).map(adaptador::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<D> findAllFiltered(Specification<T> specification, Pageable pageable) {
        Specification<T> activos = (root, query, criteriaBuilder) ->
                criteriaBuilder.isFalse(root.get("eliminado"));
        return repository.findAll(Specification.where(specification).and(activos), pageable).map(adaptador::toDTO);
    }

    protected T obtenerEntidad(String id) {
        return repository.findById(id)
                .filter(entidad -> !entidad.isEliminado())
                .orElseThrow(() -> new ErrorServiceException(
                        HttpStatus.NOT_FOUND, "entity_not_found", "Entidad no encontrada o eliminada."));
    }

    protected void validar(BaseUseCaseService useCase, T entidad) {
    }

    protected void preAlta(T entidad) {
    }

    protected void postAlta(T entidad) {
    }

    protected void preModificacion(T entidad) {
    }

    protected void preBaja(T entidad) {
    }

    protected void postBaja(T entidad) {
    }
}
