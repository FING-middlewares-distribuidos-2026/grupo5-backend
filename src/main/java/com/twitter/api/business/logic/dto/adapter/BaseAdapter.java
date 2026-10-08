package com.twitter.api.business.logic.dto.adapter;

import java.util.List;

public abstract class BaseAdapter<E, D> {

    public abstract E toEntity(D dto);

    public abstract D toDTO(E entidad);

    public List<D> listDTO(List<E> entidades) {
        return entidades == null ? List.of() : entidades.stream().map(this::toDTO).toList();
    }

    public List<E> listEntity(List<D> dtos) {
        return dtos == null ? List.of() : dtos.stream().map(this::toEntity).toList();
    }
}
