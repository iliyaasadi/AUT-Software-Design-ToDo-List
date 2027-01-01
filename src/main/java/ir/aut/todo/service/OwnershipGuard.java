package ir.aut.todo.service;

import ir.aut.todo.domain.model.ListId;
import ir.aut.todo.domain.model.Task;
import ir.aut.todo.domain.model.TaskId;
import ir.aut.todo.domain.model.TodoList;
import ir.aut.todo.domain.model.UserId;
import ir.aut.todo.repository.TaskRepository;
import ir.aut.todo.repository.TodoListRepository;

/**
 * Loads lists and tasks only if they belong to the given user (shared constraint of
 * stories 4 to 12). Missing and foreign items both end in {@link NotFoundException}.
 */
public class OwnershipGuard {
    private final TodoListRepository lists;
    private final TaskRepository tasks;

    public OwnershipGuard(TodoListRepository lists, TaskRepository tasks) {
        this.lists = lists;
        this.tasks = tasks;
    }

    public TodoList ownedList(long listId, UserId userId) {
        return lists.findById(new ListId(listId))
                .filter(list -> list.isOwnedBy(userId))
                .orElseThrow(NotFoundException::new);
    }

    public Task ownedTask(long taskId, UserId userId) {
        Task task = tasks.findById(new TaskId(taskId)).orElseThrow(NotFoundException::new);
        boolean owned = lists.findById(task.getListId()).map(list -> list.isOwnedBy(userId)).orElse(false);
        if (!owned) {
            throw new NotFoundException();
        }
        return task;
    }
}
