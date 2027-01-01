package ir.aut.todo.repository.inmemory;

import ir.aut.todo.domain.model.ListId;
import ir.aut.todo.domain.model.ListName;
import ir.aut.todo.domain.model.TodoList;
import ir.aut.todo.domain.model.UserId;
import ir.aut.todo.repository.TodoListRepository;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** {@link TodoListRepository} kept in a map; data lives as long as the process. */
public class InMemoryTodoListRepository implements TodoListRepository {
    private final Map<ListId, TodoList> lists = new LinkedHashMap<>();
    private long lastId;

    @Override
    public ListId nextId() {
        return new ListId(++lastId);
    }

    @Override
    public void save(TodoList list) {
        Objects.requireNonNull(list);
        lists.put(list.getId(), list);
    }

    @Override
    public Optional<TodoList> findById(ListId id) {
        Objects.requireNonNull(id);
        return Optional.ofNullable(lists.get(id));
    }

    @Override
    public List<TodoList> findByOwner(UserId ownerId) {
        Objects.requireNonNull(ownerId);
        return lists.values().stream()
                .filter(list -> list.isOwnedBy(ownerId))
                .sorted(Comparator.comparingLong(list -> list.getId().value()))
                .toList();
    }

    @Override
    public boolean existsByOwnerAndName(UserId ownerId, ListName name) {
        Objects.requireNonNull(name);
        return findByOwner(ownerId).stream().anyMatch(list -> list.getName().equals(name));
    }

    @Override
    public boolean deleteById(ListId id) {
        Objects.requireNonNull(id);
        return lists.remove(id) != null;
    }
}
