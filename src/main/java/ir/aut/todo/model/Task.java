package ir.aut.todo.model;

import java.time.LocalDate;

public class Task {
    private final long id;
    private final long listId;
    private String title;
    private Priority priority;
    private LocalDate deadline;
    private TaskStatus status;

    public Task(long id, long listId, String title, Priority priority, LocalDate deadline) {
        this.id = id;
        this.listId = listId;
        this.title = title;
        this.priority = priority;
        this.deadline = deadline;
        this.status = TaskStatus.UNDONE;
    }

    public long getId() {
        return id;
    }

    public long getListId() {
        return listId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}
