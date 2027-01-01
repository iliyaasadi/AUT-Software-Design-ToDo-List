package ir.aut.todo.service;

import ir.aut.todo.domain.exception.BusinessRuleException;
import ir.aut.todo.domain.model.ListName;
import ir.aut.todo.domain.model.TaskStatus;
import ir.aut.todo.domain.model.TodoList;
import ir.aut.todo.domain.model.UserId;
import ir.aut.todo.repository.TaskRepository;
import ir.aut.todo.repository.TodoListRepository;
import ir.aut.todo.service.dto.ListSummary;

import java.util.List;

/** Stories 4 to 6: create, view and delete lists. */
public class TodoListService {
    private final TodoListRepository lists;
    private final TaskRepository tasks;
    private final CurrentUserProvider currentUser;
    private final OwnershipGuard guard;

    public TodoListService(TodoListRepository lists, TaskRepository tasks,
                           CurrentUserProvider currentUser, OwnershipGuard guard) {
        this.lists = lists;
        this.tasks = tasks;
        this.currentUser = currentUser;
        this.guard = guard;
    }

    /** Story 4. */
    public long createList(String rawName) {
        UserId owner = currentUser.requireUserId();
        ListName name = ListName.of(rawName);
        if (lists.existsByOwnerAndName(owner, name)) {
            throw new BusinessRuleException("You already have a list named '" + name.value() + "'.");
        }
        TodoList list = new TodoList(lists.nextId(), owner, name);
        lists.save(list);
        return list.getId().value();
    }

    /** Story 5: every own list with its number of not-done tasks (0 for empty lists). */
    public List<ListSummary> listSummaries() {
        UserId owner = currentUser.requireUserId();
        return lists.findByOwner(owner).stream()
                .map(list -> new ListSummary(list.getId().value(), list.getName().value(),
                        tasks.countByListAndStatus(list.getId(), TaskStatus.UNDONE)))
                .toList();
    }

    /** Checks that the list exists and belongs to the current user (used before asking for task data). */
    public void ensureAccessible(long listId) {
        guard.ownedList(listId, currentUser.requireUserId());
    }

    /** Story 6: only a list without any task (done or not) can be deleted. */
    public void deleteList(long listId) {
        TodoList list = guard.ownedList(listId, currentUser.requireUserId());
        long count = tasks.countByList(list.getId());
        if (count > 0) {
            throw new BusinessRuleException("Cannot delete list: it still contains " + count
                    + " task(s). Only empty lists can be deleted.");
        }
        lists.deleteById(list.getId());
    }
}
