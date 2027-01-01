package ir.aut.todo.repository;

import ir.aut.todo.domain.model.User;
import ir.aut.todo.domain.model.UserId;
import ir.aut.todo.domain.model.Username;

import java.util.Optional;

/**
 * Stores user accounts.
 *
 * <p>General contract for every method: arguments must not be null (otherwise
 * {@link NullPointerException}); if the storage cannot be accessed a
 * {@link DataAccessException} is thrown and nothing is changed.</p>
 */
public interface UserRepository {

    /**
     * Returns a new identity that has never been returned before.
     *
     * @return a unique user id
     * @throws DataAccessException if the storage cannot be accessed
     */
    UserId nextId();

    /**
     * Inserts the user, or replaces the stored user with the same id.
     *
     * @param user the user to store
     * @throws DataAccessException if the storage cannot be accessed
     */
    void save(User user);

    /**
     * Finds a user by id.
     *
     * @param id the id to look for
     * @return the user, or {@link Optional#empty()} when no user has this id (not an error)
     * @throws DataAccessException if the storage cannot be accessed
     */
    Optional<User> findById(UserId id);

    /**
     * Finds a user by the exact (already trimmed) user name.
     *
     * @param username the user name to look for
     * @return the user, or {@link Optional#empty()} when the name is not registered (not an error)
     * @throws DataAccessException if the storage cannot be accessed
     */
    Optional<User> findByUsername(Username username);

    /**
     * Checks whether a user name is already registered.
     *
     * @param username the user name to check
     * @return {@code true} if a user with exactly this name exists
     * @throws DataAccessException if the storage cannot be accessed
     */
    boolean existsByUsername(Username username);
}
