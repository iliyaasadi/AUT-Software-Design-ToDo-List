package ir.aut.todo.domain.model;

import java.util.Objects;

/** A named group of tasks that belongs to one user. */
public final class TodoList {
    private final ListId id;
    private final UserId ownerId;
    private final ListName name;

    public TodoList(ListId id, UserId ownerId, ListName name) {
        this.id = Objects.requireNonNull(id);
        this.ownerId = Objects.requireNonNull(ownerId);
        this.name = Objects.requireNonNull(name);
    }

    public ListId getId() {
        return id;
    }

    public UserId getOwnerId() {
        return ownerId;
    }

    public ListName getName() {
        return name;
    }

    public boolean isOwnedBy(UserId userId) {
        return ownerId.equals(userId);
    }
}
