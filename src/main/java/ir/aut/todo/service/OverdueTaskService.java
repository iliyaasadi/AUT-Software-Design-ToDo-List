package ir.aut.todo.service;

import ir.aut.todo.domain.model.TodoList;
import ir.aut.todo.domain.model.UserId;
import ir.aut.todo.repository.TaskRepository;
import ir.aut.todo.repository.TodoListRepository;
import ir.aut.todo.service.dto.OverdueTaskView;
import ir.aut.todo.service.dto.TaskDetails;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/** Story 12: not-done tasks with a deadline before today, from all own lists. */
public class OverdueTaskService {
    private final TodoListRepository lists;
    private final TaskRepository tasks;
    private final CurrentUserProvider currentUser;
    private final Clock clock;

    public OverdueTaskService(TodoListRepository lists, TaskRepository tasks,
                              CurrentUserProvider currentUser, Clock clock) {
        this.lists = lists;
        this.tasks = tasks;
        this.currentUser = currentUser;
        this.clock = clock;
    }

    /** Ordered by deadline (oldest first) and then by ascending id. */
    public List<OverdueTaskView> overdueTasks() {
        UserId owner = currentUser.requireUserId();
        LocalDate today = LocalDate.now(clock);
        return lists.findByOwner(owner).stream()
                .flatMap((TodoList list) -> tasks.findByList(list.getId()).stream()
                        .filter(task -> task.isOverdue(today))
                        .map(task -> new OverdueTaskView(TaskDetails.from(task), list.getName().value())))
                .sorted(Comparator.comparing((OverdueTaskView v) -> v.task().deadline().orElseThrow())
                        .thenComparingLong(v -> v.task().id()))
                .toList();
    }
}
