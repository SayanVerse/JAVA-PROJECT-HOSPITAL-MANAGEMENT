package hospital.repository;

import hospital.exceptions.DuplicateRecordException;
import hospital.exceptions.RecordNotFoundException;
import hospital.interfaces.IRepository;
import java.util.*;
import java.util.function.Function;

/** Reusable generic repository backed by insertion-ordered memory storage. */
public class InMemoryRepository<T, ID> implements IRepository<T, ID> {
    // Keep records by ID and preserve the order they were added.
    private final Map<ID, T> records = new LinkedHashMap<>();
    // Use this function to get an ID from any supported entity type.
    private final Function<T, ID> idExtractor;

    public InMemoryRepository(Function<T, ID> idExtractor) {
        // Save the entity-specific ID lookup for later repository operations.
        this.idExtractor = idExtractor;
    }

    @Override
    public void save(T entity) {
        // Read the ID so the repository can check for duplicates.
        ID id = idExtractor.apply(entity);
        // Do not allow two records with the same ID
        if (records.containsKey(id))
            throw new DuplicateRecordException("ID " + id + " already exists.");
        // Store the new entity under its ID
        records.put(id, entity);
    }

    @Override
    public List<T> findAll() {
        // Return a list copy so callers cannot change the stored map.
        return new ArrayList<>(records.values());
    }

    @Override
    public Optional<T> findById(ID id) {
        // Optional represents either the matching entity or no ret.
        return Optional.ofNullable(records.get(id));
    }

    @Override
    public void update(ID id, T entity) {
        // An update is only allowed when the requested ID already exists.
        if (!records.containsKey(id))
            throw new RecordNotFoundException("No record found with ID " + id + ".");
        // Prevent replacing one record with an entity carrying a different ID.
        if (!id.equals(idExtractor.apply(entity)))
            throw new IllegalArgumentException("Entity ID must match searched ID.");
        // Replace the existing entity with the updated one.
        records.put(id, entity);
    }

    @Override
    public void delete(ID id) {
        // Remove the record
        if (records.remove(id) == null)
            throw new RecordNotFoundException("No record found with ID " + id + ".");
    }
}
