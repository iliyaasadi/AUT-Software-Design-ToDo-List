package ir.aut.todo.repository;

import ir.aut.todo.domain.model.ListId;
import ir.aut.todo.domain.model.ListName;
import ir.aut.todo.domain.model.TodoList;
import ir.aut.todo.domain.model.UserId;

import java.util.List;
import java.util.Optional;

/**
 * Stores to-do lists.
 *
 * <p>General contract for every method: arguments must not be null (otherwise
 * {@link NullPointerException}); if the storage cannot be accessed a
 * {@link DataAccessException} is thrown and nothing is changed. Ownership is not checked
 * here; that is a rule of the service layer.</p>
 */
public interface TodoListRepository {

    /**
     * @return a list id that has never been returned before
     * @throws DataAccessException if the storage cannot be accessed
     */
    ListId nextId();

    /**
     * Inserts the list, or replaces the stored list with the same id.
     *
     * @throws DataAccessException if the storage cannot be accessed
     */
    void save(TodoList list);

    /**
     * Finds a list by id, whoever owns it.
     *
     * @return the list, or {@link Optional#empty()} when no list has this id (not an error)
     * @throws DataAccessException if the storage cannot be accessed
     */
    Optional<TodoList> findById(ListId id);

    /**
     * Returns all lists of one owner.
     *
     * @return the lists ordered by ascending id; an empty list (never null) when the owner has none
     * @throws DataAccessException if the storage cannot be accessed
     */
    List<TodoList> findByOwner(UserId ownerId);

    /**
     * Checks whether the owner already has a list with exactly this name.
     *
     * @throws DataAccessException if the storage cannot be accessed
     */
    boolean existsByOwnerAndName(UserId ownerId, ListName name);

    /**
     * Removes a list. Tasks are not touched (callers delete only empty lists).
     *
     * @return {@code true} if a list was removed, {@code false} if no list had this id
     * @throws DataAccessException if the storage cannot be accessed
     */
    boolean deleteById(ListId id);
}
