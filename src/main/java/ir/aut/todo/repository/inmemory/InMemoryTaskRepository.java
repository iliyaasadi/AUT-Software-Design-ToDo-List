package ir.aut.todo.repository.inmemory;

import ir.aut.todo.domain.model.ListId;
import ir.aut.todo.domain.model.Task;
import ir.aut.todo.domain.model.TaskId;
import ir.aut.todo.domain.model.TaskStatus;
import ir.aut.todo.repository.TaskRepository;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** {@link TaskRepository} kept in a map; stores and returns copies of tasks. */
public class InMemoryTaskRepository implements TaskRepository {
    private final Map<TaskId, Task> tasks = new LinkedHashMap<>();
    private long lastId;

    @Override
    public TaskId nextId() {
        return new TaskId(++lastId);
    }

    @Override
    public void save(Task task) {
        Objects.requireNonNull(task);
        tasks.put(task.getId(), task.copy());
    }

    @Override
    public Optional<Task> findById(TaskId id) {
        Objects.requireNonNull(id);
        return Optional.ofNullable(tasks.get(id)).map(Task::copy);
    }

    @Override
    public List<Task> findByList(ListId listId) {
        Objects.requireNonNull(listId);
        return tasks.values().stream()
                .filter(task -> task.getListId().equals(listId))
                .sorted(Comparator.comparingLong(task -> task.getId().value()))
                .map(Task::copy)
                .toList();
    }

    @Override
    public long countByList(ListId listId) {
        Objects.requireNonNull(listId);
        return tasks.values().stream().filter(task -> task.getListId().equals(listId)).count();
    }

    @Override
    public long countByListAndStatus(ListId listId, TaskStatus status) {
        Objects.requireNonNull(listId);
        Objects.requireNonNull(status);
        return tasks.values().stream()
                .filter(task -> task.getListId().equals(listId) && task.getStatus() == status)
                .count();
    }

    @Override
    public boolean deleteById(TaskId id) {
        Objects.requireNonNull(id);
        return tasks.remove(id) != null;
    }
}
