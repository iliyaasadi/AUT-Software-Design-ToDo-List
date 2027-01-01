package ir.aut.todo.domain.model;

import ir.aut.todo.domain.exception.BusinessRuleException;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/** A piece of work inside a to-do list. */
public final class Task {
    private final TaskId id;
    private final ListId listId;
    private TaskTitle title;
    private Priority priority;
    private Deadline deadline;
    private TaskStatus status;

    /** Rebuilds a task with a known state (used by repositories). */
    public Task(TaskId id, ListId listId, TaskTitle title, Priority priority, Deadline deadline, TaskStatus status) {
        this.id = Objects.requireNonNull(id);
        this.listId = Objects.requireNonNull(listId);
        this.title = Objects.requireNonNull(title);
        this.priority = Objects.requireNonNull(priority);
        this.deadline = deadline;
        this.status = Objects.requireNonNull(status);
    }

    /** Creates a new task; its initial status is {@link TaskStatus#UNDONE}. */
    public static Task create(TaskId id, ListId listId, TaskTitle title, Priority priority, Deadline deadline) {
        return new Task(id, listId, title, priority, deadline, TaskStatus.UNDONE);
    }

    public TaskId getId() {
        return id;
    }

    public ListId getListId() {
        return listId;
    }

    public TaskTitle getTitle() {
        return title;
    }

    public Priority getPriority() {
        return priority;
    }

    public Optional<Deadline> getDeadline() {
        return Optional.ofNullable(deadline);
    }

    public TaskStatus getStatus() {
        return status;
    }

    public boolean isDone() {
        return status == TaskStatus.DONE;
    }

    /** Throws if this task may not be edited any more. */
    public void ensureEditable() {
        if (isDone()) {
            throw new BusinessRuleException("Only tasks that are not done can be edited.");
        }
    }

    /** Replaces title, priority and deadline together ({@code deadline} may be null). */
    public void edit(TaskTitle newTitle, Priority newPriority, Deadline newDeadline) {
        ensureEditable();
        this.title = Objects.requireNonNull(newTitle);
        this.priority = Objects.requireNonNull(newPriority);
        this.deadline = newDeadline;
    }

    /** Sets a new status; asking for the current status is rejected. */
    public void changeStatus(TaskStatus newStatus) {
        if (status == newStatus) {
            throw new BusinessRuleException(newStatus == TaskStatus.DONE
                    ? "Task is already done." : "Task is already not done.");
        }
        this.status = newStatus;
    }

    /** A task is overdue when it is not done and its deadline is before {@code today}. */
    public boolean isOverdue(LocalDate today) {
        return !isDone() && deadline != null && deadline.isBefore(today);
    }

    /** Independent copy, so stored tasks only change through a repository save. */
    public Task copy() {
        return new Task(id, listId, title, priority, deadline, status);
    }
}
