package models;

import java.util.List;

public interface Dao<T, ID> {
    List<T> findAll();
    T findById(ID id);
    void save(T entity);
    void update(T entity);
}