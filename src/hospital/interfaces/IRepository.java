package hospital.interfaces;

import java.util.List;
import java.util.Optional;

/** Generic contract for basic in-memory data operations. */
public interface IRepository<T, ID> {
    void save(T entity);
    List<T> findAll();
    Optional<T> findById(ID id);
    void update(ID id, T entity);
    void delete(ID id);
}