package freshmart.repository;

import java.util.List;

/**
 * Generic repository interface establishing contracts for data persistence operations.
 * Demonstrates the Repository Pattern and Polymorphism.
 *
 * @param <T> entity type
 * @param <ID> unique identifier type
 * @author Student ID: 2703047
 */
public interface K2703047_IRepository<T, ID> {
    void save(T entity);
    T findById(ID id);
    List<T> findAll();
    boolean deleteById(ID id);
    boolean existsById(ID id);
    int count();
}
