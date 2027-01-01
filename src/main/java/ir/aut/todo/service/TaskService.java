package ir.aut.todo.service;

import ir.aut.todo.domain.model.Deadline;
import ir.aut.todo.domain.model.Priority;
import ir.aut.todo.domain.model.Task;
import ir.aut.todo.domain.model.TaskStatus;
import ir.aut.todo.domain.model.TaskTitle;
import ir.aut.todo.domain.model.TodoList;
import ir.aut.todo.domain.model.UserId;
import ir.aut.todo.repository.TaskRepository;
import ir.aut.todo.service.dto.NewTask;
import ir.aut.todo.service.dto.TaskChanges;
import ir.aut.todo.service.dto.TaskDetails;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Stories 7 to 11: add, view, edit, change status of and delete tasks. */
public class TaskService {
    private final TaskRepository tasks;
    private final CurrentUserProvider currentUser;
    private final OwnershipGuard guard;
    private final Clock clock;

    public TaskService(TaskRepository tasks, CurrentUserProvider currentUser, OwnershipGuard guard, Clock clock) {
        this.tasks = tasks;
        this.currentUser = currentUser;
        this.guard = guard;
        this.clock = clock;
    }

    /** Story 7. All values are validated before anything is stored. */
    public long addTask(long listId, NewTask input) {
        TodoList list = guard.ownedList(listId, currentUser.requireUserId());
        TaskTitle title = TaskTitle.of(input.title());
        Priority priority = Priority.parse(input.priority());
        Deadline deadline = isBlank(input.deadline()) ? null : Deadline.parse(input.deadline(), today());
        Task task = Task.create(tasks.nextId(), list.getId(), title, priority, deadline);
        tasks.save(task);
        return task.getId().value();
    }

    /** Story 8: tasks ordered by id; an empty list when the list has no tasks. */
    public List<TaskDetails> tasksOfList(long listId) {
        TodoList list = guard.ownedList(listId, currentUser.requireUserId());
        return tasks.findByList(list.getId()).stream().map(TaskDetails::from).toList();
    }

    public TaskDetails getTask(long taskId) {
        return TaskDetails.from(guard.ownedTask(taskId, currentUser.requireUserId()));
    }

    /** Returns the task if it may be edited; throws if it is missing, foreign or done. */
    public TaskDetails getEditableTask(long taskId) {
        Task task = guard.ownedTask(taskId, currentUser.requireUserId());
        task.ensureEditable();
        return TaskDetails.from(task);
    }

    /** Story 9: either every change is stored or none. */
    public void editTask(long taskId, TaskChanges changes) {
        Task task = guard.ownedTask(taskId, currentUser.requireUserId());
        task.ensureEditable();
        TaskTitle title = changes.title() == null || changes.title().isEmpty()
                ? task.getTitle() : TaskTitle.of(changes.title());
        Priority priority = isBlank(changes.priority()) ? task.getPriority() : Priority.parse(changes.priority());
        Deadline deadline = task.getDeadline().orElse(null);
        if (!isBlank(changes.deadline())) {
            deadline = changes.deadline().strip().equals(TaskChanges.REMOVE_DEADLINE)
                    ? null : Deadline.parse(changes.deadline(), today());
        }
        task.edit(title, priority, deadline);
        tasks.save(task);
    }

    /** Story 10: the current status cannot be requested again. */
    public TaskStatus changeStatus(long taskId, String rawStatus) {
        Task task = guard.ownedTask(taskId, currentUser.requireUserId());
        TaskStatus status = TaskStatus.parse(rawStatus);
        task.changeStatus(status);
        tasks.save(task);
        return status;
    }

    /** Story 11: allowed in both statuses; the CLI asks for confirmation first. */
    public void deleteTask(long taskId) {
        Task task = guard.ownedTask(taskId, currentUser.requireUserId());
        tasks.deleteById(task.getId());
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
