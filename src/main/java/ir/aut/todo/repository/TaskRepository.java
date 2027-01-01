package ir.aut.todo.repository;

import ir.aut.todo.domain.model.ListId;
import ir.aut.todo.domain.model.Task;
import ir.aut.todo.domain.model.TaskId;
import ir.aut.todo.domain.model.TaskStatus;

import java.util.List;
import java.util.Optional;

/**
 * Stores tasks.
 *
 * <p>General contract for every method: arguments must not be null (otherwise
 * {@link NullPointerException}); if the storage cannot be accessed a
 * {@link DataAccessException} is thrown and nothing is changed. Returned tasks are
 * independent copies: changing one has no effect until it is passed to {@link #save(Task)}.</p>
 */
public interface TaskRepository {

    /**
     * @return a task id that has never been returned before
     * @throws DataAccessException if the storage cannot be accessed
     */
    TaskId nextId();

    /**
     * Inserts the task, or replaces the stored task with the same id.
     *
     * @throws DataAccessException if the storage cannot be accessed
     */
    void save(Task task);

    /**
     * Finds a task by id.
     *
     * @return the task, or {@link Optional#empty()} when no task has this id (not an error)
     * @throws DataAccessException if the storage cannot be accessed
     */
    Optional<Task> findById(TaskId id);

    /**
     * Returns every task of one list.
     *
     * @return the tasks ordered by ascending id; an empty list (never null) when the list has no tasks
     * @throws DataAccessException if the storage cannot be accessed
     */
    List<Task> findByList(ListId listId);

    /**
     * Counts all tasks (any status) of one list.
     *
     * @return the number of tasks, 0 when there are none
     * @throws DataAccessException if the storage cannot be accessed
     */
    long countByList(ListId listId);

    /**
     * Counts the tasks of one list that have the given status.
     *
     * @return the number of matching tasks, 0 when there are none
     * @throws DataAccessException if the storage cannot be accessed
     */
    long countByListAndStatus(ListId listId, TaskStatus status);

    /**
     * Removes a task.
     *
     * @return {@code true} if a task was removed, {@code false} if no task had this id
     * @throws DataAccessException if the storage cannot be accessed
     */
    boolean deleteById(TaskId id);
}
