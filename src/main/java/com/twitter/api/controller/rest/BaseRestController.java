package com.twitter.api.controller.rest;

import com.twitter.api.business.domain.entity.BaseEntity;
import com.twitter.api.business.logic.service.BaseService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

public abstract class BaseRestController<T extends BaseEntity, D> {

    protected final BaseService<T, D> baseService;

    protected BaseRestController(BaseService<T, D> baseService) {
        this.baseService = baseService;
    }

    @GetMapping
    public ResponseEntity<List<D>> listarActivos() {
        return ResponseEntity.ok(baseService.listarActivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<D> obtener(@PathVariable String id) {
        return baseService.obtener(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<D> alta(@RequestBody D dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(baseService.alta(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<D> modificar(@PathVariable String id, @RequestBody D dto) {
        return baseService.modificar(id, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> baja(@PathVariable String id) {
        baseService.baja(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/paged")
    public ResponseEntity<?> listarPaginado(Pageable pageable) {
        return ResponseEntity.ok(baseService.findAll(pageable));
    }
}
