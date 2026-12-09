package org.delcom.ifs25009springbootplantcare.domain.repository;

import java.util.*;
public interface IRepository<T, ID> {
    T save(T entity);
    Optional<T> findById(ID id);
    List<T> findAll();
    void deleteById(ID id);
}
