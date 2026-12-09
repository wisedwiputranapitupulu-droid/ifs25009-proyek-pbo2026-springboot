package org.delcom.ifs25009springbootplantcare.adapter.repository;

import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import org.delcom.ifs25009springbootplantcare.domain.exception.*;
import org.delcom.ifs25009springbootplantcare.domain.port.*;
import org.delcom.ifs25009springbootplantcare.domain.repository.*;
import java.util.*;
import java.util.function.*;
abstract class InMemoryRepository<T> implements IRepository<T, Integer> {
    private final Map<Integer, T> data = new LinkedHashMap<>();
    private final Function<T, Integer> idOf;
    private final BiFunction<T, Integer, T> withId;
    private int sequence;

    InMemoryRepository(Function<T, Integer> idOf, BiFunction<T, Integer, T> withId) {
        this.idOf = idOf;
        this.withId = withId;
    }
    @Override public T save(T entity) {
        Integer id = idOf.apply(entity);
        if (id == null) {
            id = ++sequence;
            entity = withId.apply(entity, id);
        }
        data.put(id, entity);
        return entity;
    }
    @Override public Optional<T> findById(Integer id) { return Optional.ofNullable(data.get(id)); }
    @Override public List<T> findAll() { return List.copyOf(data.values()); }
    @Override public void deleteById(Integer id) { data.remove(id); }
}
