package ir.aut.todo.unit;

import ir.aut.todo.domain.exception.BusinessRuleException;
import ir.aut.todo.domain.exception.ValidationException;
import ir.aut.todo.domain.model.Deadline;
import ir.aut.todo.domain.model.ListId;
import ir.aut.todo.domain.model.ListName;
import ir.aut.todo.domain.model.Priority;
import ir.aut.todo.domain.model.TaskStatus;
import ir.aut.todo.domain.model.TaskTitle;
import ir.aut.todo.domain.model.TodoList;
import ir.aut.todo.domain.model.UserId;
import ir.aut.todo.domain.model.Username;
import ir.aut.todo.infrastructure.Pbkdf2PasswordHasher;
import ir.aut.todo.repository.DataAccessException;
import ir.aut.todo.repository.inmemory.InMemoryTaskRepository;
import ir.aut.todo.repository.inmemory.InMemoryTodoListRepository;
import ir.aut.todo.repository.inmemory.InMemoryUserRepository;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.AuthenticationException;
import ir.aut.todo.service.NotFoundException;
import ir.aut.todo.service.OverdueTaskService;
import ir.aut.todo.service.OwnershipGuard;
import ir.aut.todo.service.ServiceException;
import ir.aut.todo.service.Session;
import ir.aut.todo.service.TaskService;
import ir.aut.todo.service.TodoListService;
import ir.aut.todo.service.dto.NewTask;
import ir.aut.todo.service.dto.TaskChanges;
import ir.aut.todo.service.dto.TaskDetails;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Dependency-free unit tests (no external test library is needed).
 * Run: java -cp out/test ir.aut.todo.unit.UnitTests
 */
public final class UnitTests {
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 10);
    private static int passed;
    private static final List<String> failures = new ArrayList<>();

    // system under test, rebuilt for every test
    private InMemoryUserRepository users;
    private InMemoryTodoListRepository lists;
    private InMemoryTaskRepository tasks;
    private Session session;
    private AuthService auth;
    private TodoListService listService;
    private TaskService taskService;
    private OverdueTaskService overdueService;

    public static void main(String[] args) {
        UnitTests t = new UnitTests();
        t.run("username is trimmed and must be unique", t::usernameTrimmedAndUnique);
        t.run("password needs 8 characters and is stored hashed", t::passwordRules);
        t.run("failed login keeps the person a guest", t::failedLogin);
        t.run("logout blocks list operations", t::logoutBlocksOperations);
        t.run("list name length and per-user uniqueness", t::listNameRules);
        t.run("list summaries count only not-done tasks", t::listSummaries);
        t.run("only empty lists can be deleted", t::deleteOnlyEmptyList);
        t.run("task validation and initial status", t::addTaskRules);
        t.run("edit is all or nothing", t::editAllOrNothing);
        t.run("done tasks cannot be edited", t::doneTaskNotEditable);
        t.run("status change rejects the current status", t::statusChange);
        t.run("delete works in both statuses", t::deleteTask);
        t.run("overdue tasks are filtered and ordered", t::overdueOrdering);
        t.run("foreign and missing ids are reported as not found", t::ownership);
        t.run("repository: empty result is not an error", t::repositoryEmptyResult);
        t.run("repository returns copies", t::repositoryCopies);
        t.run("data access error is not swallowed and changes nothing", t::dataAccessError);
        t.run("value objects", t::valueObjects);

        System.out.printf("%d passed, %d failed%n", passed, failures.size());
        failures.forEach(f -> System.out.println("FAILED: " + f));
        if (!failures.isEmpty()) {
            System.exit(1);
        }
    }

    private void run(String name, Runnable test) {
        setUp(Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC));
        try {
            test.run();
            passed++;
        } catch (AssertionError | RuntimeException e) {
            failures.add(name + " -> " + e);
        }
    }

    private void setUp(Clock clock) {
        users = new InMemoryUserRepository();
        lists = new InMemoryTodoListRepository();
        tasks = new InMemoryTaskRepository();
        wire(clock);
    }

    private void wire(Clock clock) {
        session = new Session();
        OwnershipGuard guard = new OwnershipGuard(lists, tasks);
        auth = new AuthService(users, new Pbkdf2PasswordHasher(), session);
        listService = new TodoListService(lists, tasks, session, guard);
        taskService = new TaskService(tasks, session, guard, Clock.fixed(
                TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC));
        overdueService = new OverdueTaskService(lists, tasks, session, clock);
    }

    private void loginAs(String name) {
        if (!users.existsByUsername(Username.of(name))) {
            auth.register(name, "password123");
        }
        auth.login(name, "password123");
    }

    // ----- tests -----

    private void usernameTrimmedAndUnique() {
        auth.register("  ali ", "password123");
        check(users.findByUsername(new Username("ali")).isPresent(), "stored trimmed");
        expect(ServiceException.class, "Username is already taken.", () -> auth.register("ali", "password456"));
        expect(ValidationException.class, "Username is required.", () -> auth.register("   ", "password123"));
        expect(ServiceException.class, "Password is required.", () -> auth.register("bob", ""));
    }

    private void passwordRules() {
        expect(ServiceException.class, "Password must be at least 8 characters.", () -> auth.register("ali", "1234567"));
        auth.register("ali", "12345678");
        String stored = users.findByUsername(new Username("ali")).orElseThrow().getPasswordHash().value();
        check(!stored.contains("12345678"), "password is not stored in plain text");
    }

    private void failedLogin() {
        auth.register("ali", "password123");
        expect(AuthenticationException.class, "Invalid username or password.", () -> auth.login("ali", "wrong-pass"));
        check(!auth.isLoggedIn(), "still guest");
        check(auth.login(" ali ", "password123").equals("ali"), "login with trimmed name");
    }

    private void logoutBlocksOperations() {
        loginAs("ali");
        auth.logout();
        expect(AuthenticationException.class, "You must log in first.", () -> listService.createList("Work"));
        expect(AuthenticationException.class, "You must log in first.", () -> overdueService.overdueTasks());
        expect(ServiceException.class, "You are not logged in.", () -> auth.logout());
    }

    private void listNameRules() {
        loginAs("ali");
        expect(ValidationException.class, null, () -> listService.createList(" "));
        expect(ValidationException.class, null, () -> listService.createList("x".repeat(41)));
        listService.createList("x".repeat(40));
        listService.createList(" Work ");
        expect(BusinessRuleException.class, "You already have a list named 'Work'.", () -> listService.createList("Work"));
        auth.logout();
        loginAs("sara");
        listService.createList("Work");
        check(lists.findByOwner(new UserId(2)).size() == 1, "other user may reuse name");
    }

    private void listSummaries() {
        loginAs("ali");
        long work = listService.createList("Work");
        listService.createList("Empty");
        long a = taskService.addTask(work, new NewTask("A", "low", ""));
        taskService.addTask(work, new NewTask("B", "low", ""));
        taskService.changeStatus(a, "done");
        var summaries = listService.listSummaries();
        check(summaries.get(0).remainingTasks() == 1, "one remaining");
        check(summaries.get(1).remainingTasks() == 0, "empty list shows zero");
    }

    private void deleteOnlyEmptyList() {
        loginAs("ali");
        long work = listService.createList("Work");
        long t = taskService.addTask(work, new NewTask("A", "low", ""));
        taskService.changeStatus(t, "done");
        expect(BusinessRuleException.class, null, () -> listService.deleteList(work));
        check(lists.findById(new ListId(work)).isPresent(), "list kept");
        taskService.deleteTask(t);
        listService.deleteList(work);
        check(lists.findById(new ListId(work)).isEmpty(), "list deleted");
    }

    private void addTaskRules() {
        loginAs("ali");
        long work = listService.createList("Work");
        expect(ValidationException.class, null, () -> taskService.addTask(work, new NewTask(" ", "low", "")));
        expect(ValidationException.class, null, () -> taskService.addTask(work, new NewTask("x".repeat(81), "low", "")));
        expect(ValidationException.class, null, () -> taskService.addTask(work, new NewTask("A", "urgent", "")));
        expect(ValidationException.class, "Deadline cannot be before today.",
                () -> taskService.addTask(work, new NewTask("A", "low", "2027-01-09")));
        expect(ValidationException.class, "Deadline must be a valid date in yyyy-MM-dd format.",
                () -> taskService.addTask(work, new NewTask("A", "low", "2027-02-29")));
        check(taskService.tasksOfList(work).isEmpty(), "nothing stored after failures");
        long id = taskService.addTask(work, new NewTask("A", "HIGH", "2027-01-10"));
        long id2 = taskService.addTask(work, new NewTask("A", "low", ""));
        check(id != id2, "unique ids, duplicate titles allowed");
        check(taskService.getTask(id).status() == TaskStatus.UNDONE, "initial status");
    }

    private void editAllOrNothing() {
        loginAs("ali");
        long work = listService.createList("Work");
        long id = taskService.addTask(work, new NewTask("A", "low", "2027-01-20"));
        expect(ValidationException.class, null,
                () -> taskService.editTask(id, new TaskChanges("B", "high", "2020-01-01")));
        TaskDetails unchanged = taskService.getTask(id);
        check(unchanged.title().equals("A") && unchanged.priority() == Priority.LOW, "nothing changed");
        taskService.editTask(id, new TaskChanges("B", "", "-"));
        TaskDetails edited = taskService.getTask(id);
        check(edited.title().equals("B") && edited.priority() == Priority.LOW && edited.deadline().isEmpty(),
                "title changed, priority kept, deadline removed");
    }

    private void doneTaskNotEditable() {
        loginAs("ali");
        long work = listService.createList("Work");
        long id = taskService.addTask(work, new NewTask("A", "low", ""));
        taskService.changeStatus(id, "done");
        expect(BusinessRuleException.class, "Only tasks that are not done can be edited.",
                () -> taskService.editTask(id, new TaskChanges("B", "", "")));
    }

    private void statusChange() {
        loginAs("ali");
        long work = listService.createList("Work");
        long id = taskService.addTask(work, new NewTask("A", "low", ""));
        expect(BusinessRuleException.class, "Task is already not done.", () -> taskService.changeStatus(id, "undone"));
        taskService.changeStatus(id, "done");
        expect(BusinessRuleException.class, "Task is already done.", () -> taskService.changeStatus(id, "done"));
        taskService.changeStatus(id, "undone");
        check(taskService.getTask(id).status() == TaskStatus.UNDONE, "back to not done");
    }

    private void deleteTask() {
        loginAs("ali");
        long work = listService.createList("Work");
        long a = taskService.addTask(work, new NewTask("A", "low", ""));
        long b = taskService.addTask(work, new NewTask("B", "low", ""));
        taskService.changeStatus(b, "done");
        taskService.deleteTask(a);
        taskService.deleteTask(b);
        check(taskService.tasksOfList(work).isEmpty(), "both deleted");
    }

    private void overdueOrdering() {
        loginAs("ali");
        long work = listService.createList("Work");
        long home = listService.createList("Home");
        long t1 = taskService.addTask(work, new NewTask("late 15", "low", "2027-01-15"));
        long t2 = taskService.addTask(home, new NewTask("late 12", "low", "2027-01-12"));
        long t3 = taskService.addTask(work, new NewTask("late 12 b", "low", "2027-01-12"));
        long done = taskService.addTask(work, new NewTask("done", "low", "2027-01-11"));
        taskService.addTask(work, new NewTask("no deadline", "low", ""));
        taskService.addTask(work, new NewTask("today", "low", "2027-01-16"));
        taskService.changeStatus(done, "done");
        setClockForOverdue(LocalDate.of(2027, 1, 16));
        var result = overdueService.overdueTasks();
        check(result.size() == 3, "three overdue, got " + result.size());
        check(result.get(0).task().id() == t2 && result.get(1).task().id() == t3 && result.get(2).task().id() == t1,
                "ordered by deadline then id");
        check(result.get(0).listName().equals("Home"), "list name shown");
    }

    private void setClockForOverdue(LocalDate day) {
        Session current = session;
        overdueService = new OverdueTaskService(lists, tasks, current,
                Clock.fixed(day.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC));
    }

    private void ownership() {
        loginAs("ali");
        long work = listService.createList("Work");
        long task = taskService.addTask(work, new NewTask("A", "low", ""));
        auth.logout();
        loginAs("sara");
        expect(NotFoundException.class, "Item not found.", () -> listService.deleteList(work));
        expect(NotFoundException.class, "Item not found.", () -> taskService.tasksOfList(work));
        expect(NotFoundException.class, "Item not found.", () -> taskService.changeStatus(task, "done"));
        expect(NotFoundException.class, "Item not found.", () -> taskService.deleteTask(task));
        expect(NotFoundException.class, "Item not found.", () -> taskService.getTask(999));
        check(tasks.findById(new ir.aut.todo.domain.model.TaskId(task)).orElseThrow().getStatus() == TaskStatus.UNDONE,
                "foreign task unchanged");
    }

    private void repositoryEmptyResult() {
        check(users.findByUsername(new Username("nobody")).isEmpty(), "empty optional");
        check(lists.findByOwner(new UserId(42)).isEmpty(), "empty list, not null");
        check(tasks.findByList(new ListId(42)).isEmpty(), "empty list, not null");
        check(!tasks.deleteById(new ir.aut.todo.domain.model.TaskId(42)), "delete of missing id returns false");
    }

    private void repositoryCopies() {
        loginAs("ali");
        long work = listService.createList("Work");
        long id = taskService.addTask(work, new NewTask("A", "low", ""));
        var loaded = tasks.findById(new ir.aut.todo.domain.model.TaskId(id)).orElseThrow();
        loaded.changeStatus(TaskStatus.DONE);
        check(taskService.getTask(id).status() == TaskStatus.UNDONE, "change is not stored without save");
    }

    private void dataAccessError() {
        loginAs("ali");
        long work = listService.createList("Work");
        // a list repository whose storage is broken
        lists = new InMemoryTodoListRepository() {
            @Override
            public Optional<TodoList> findById(ListId id) {
                throw new DataAccessException("storage offline");
            }
        };
        Session keep = session;
        OwnershipGuard guard = new OwnershipGuard(lists, tasks);
        TaskService broken = new TaskService(tasks, keep, guard, Clock.systemUTC());
        expect(DataAccessException.class, "storage offline", () -> broken.addTask(work, new NewTask("A", "low", "")));
        check(tasks.countByList(new ListId(work)) == 0, "nothing stored");
    }

    private void valueObjects() {
        check(ListName.of("  کارهای خانه ").value().equals("کارهای خانه"), "trim Persian name");
        check(TaskTitle.of("😀".repeat(80)).value().codePointCount(0, 160) == 80, "counts code points");
        check(Priority.parse("زیاد") == Priority.HIGH && Priority.parse("2") == Priority.MEDIUM, "priority aliases");
        check(Deadline.parse("2027-01-10", TODAY).isBefore(TODAY.plusDays(1)), "today allowed");
        expect(ValidationException.class, null, () -> TaskStatus.parse("finished"));
    }

    // ----- assertions -----

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void expect(Class<? extends RuntimeException> type, String message, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            if (!type.isInstance(e)) {
                throw new AssertionError("expected " + type.getSimpleName() + " but got " + e);
            }
            if (message != null && !message.equals(e.getMessage())) {
                throw new AssertionError("expected message '" + message + "' but got '" + e.getMessage() + "'");
            }
            return;
        }
        throw new AssertionError("expected " + type.getSimpleName() + " but nothing was thrown");
    }
}
