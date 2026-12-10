package com.algaworks.algashop.ordering.domain.model.repository;

import com.algaworks.algashop.ordering.domain.model.entity.AggregateRoot;

import java.util.Optional;

public interface Repository<T extends AggregateRoot<Id>, Id> {

    Optional<T> ofId(Id id);

    boolean exists(Id id);

    void add(T aggregateRoot);

    int count();
}
