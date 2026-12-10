package com.algaworks.algashop.ordering.domain.model.repository;

import com.algaworks.algashop.ordering.domain.model.entity.AggregateRoot;

public interface RemoveCapableRepository<T extends AggregateRoot<Id>, Id>
        extends Repository<T, Id> {

    void remove(T t);

    void remove(Id id);


}
