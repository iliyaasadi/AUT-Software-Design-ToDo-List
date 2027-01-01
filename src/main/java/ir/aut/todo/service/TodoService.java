package ir.aut.todo.service;

import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.model.TodoList;
import ir.aut.todo.model.User;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Initial implementation: one service that keeps all data in memory and
 * implements every user story (accounts, lists and tasks).
 */
public class TodoService {
    public static final String NOT_FOUND = "Item not found.";
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
    private static final int ITERATIONS = 65_536;

    private final Clock clock;
    private final SecureRandom random = new SecureRandom();

    private final Map<Long, User> users = new LinkedHashMap<>();
    private final Map<Long, TodoList> lists = new LinkedHashMap<>();
    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private long nextUserId = 1;
    private long nextListId = 1;
    private long nextTaskId = 1;
    private User currentUser;

    public TodoService(Clock clock) {
        this.clock = clock;
    }

    // ----- account (stories 1-3) -----

    public void register(String username, String password) {
        String name = username == null ? "" : username.strip();
        if (name.isEmpty()) {
            throw new ServiceException("Username is required.");
        }
        if (password == null || password.isBlank()) {
            throw new ServiceException("Password is required.");
        }
        for (User user : users.values()) {
            if (user.getUsername().equals(name)) {
                throw new ServiceException("Username is already taken.");
            }
        }
        if (password.codePointCount(0, password.length()) < 8) {
            throw new ServiceException("Password must be at least 8 characters.");
        }
        User user = new User(nextUserId++, name, hash(password));
        users.put(user.getId(), user);
    }

    public String login(String username, String password) {
        String name = username == null ? "" : username.strip();
        for (User user : users.values()) {
            if (user.getUsername().equals(name) && password != null && verify(password, user.getPasswordHash())) {
                currentUser = user;
                return user.getUsername();
            }
        }
        throw new ServiceException("Invalid username or password.");
    }

    public void logout() {
        if (currentUser == null) {
            throw new ServiceException("You are not logged in.");
        }
        currentUser = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public String currentUsername() {
        return currentUser == null ? null : currentUser.getUsername();
    }

    // ----- lists (stories 4-6) -----

    public long createList(String rawName) {
        User user = requireUser();
        String name = rawName == null ? "" : rawName.strip();
        int length = name.codePointCount(0, name.length());
        if (length < 1 || length > 40) {
            throw new ServiceException("List name must be between 1 and 40 characters.");
        }
        for (TodoList list : lists.values()) {
            if (list.getOwnerId() == user.getId() && list.getName().equals(name)) {
                throw new ServiceException("You already have a list named '" + name + "'.");
            }
        }
        TodoList list = new TodoList(nextListId++, user.getId(), name);
        lists.put(list.getId(), list);
        return list.getId();
    }

    public List<ListSummary> getLists() {
        User user = requireUser();
        List<ListSummary> result = new ArrayList<>();
        for (TodoList list : lists.values()) {
            if (list.getOwnerId() == user.getId()) {
                long remaining = 0;
                for (Task task : tasks.values()) {
                    if (task.getListId() == list.getId() && task.getStatus() == TaskStatus.UNDONE) {
                        remaining++;
                    }
                }
                result.add(new ListSummary(list.getId(), list.getName(), remaining));
            }
        }
        result.sort(Comparator.comparingLong(ListSummary::id));
        return result;
    }

    public TodoList getList(long listId) {
        User user = requireUser();
        TodoList list = lists.get(listId);
        if (list == null || list.getOwnerId() != user.getId()) {
            throw new ServiceException(NOT_FOUND);
        }
        return list;
    }

    public void deleteList(long listId) {
        TodoList list = getList(listId);
        long count = 0;
        for (Task task : tasks.values()) {
            if (task.getListId() == list.getId()) {
                count++;
            }
        }
        if (count > 0) {
            throw new ServiceException("Cannot delete list: it still contains " + count
                    + " task(s). Only empty lists can be deleted.");
        }
        lists.remove(list.getId());
    }

    // ----- tasks (stories 7-12) -----

    public long addTask(long listId, String rawTitle, String rawPriority, String rawDeadline) {
        TodoList list = getList(listId);
        String title = checkTitle(rawTitle);
        Priority priority = checkPriority(rawPriority);
        LocalDate deadline = null;
        if (rawDeadline != null && !rawDeadline.isBlank()) {
            deadline = checkDeadline(rawDeadline);
        }
        Task task = new Task(nextTaskId++, list.getId(), title, priority, deadline);
        tasks.put(task.getId(), task);
        return task.getId();
    }

    public List<Task> getTasks(long listId) {
        TodoList list = getList(listId);
        List<Task> result = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (task.getListId() == list.getId()) {
                result.add(task);
            }
        }
        result.sort(Comparator.comparingLong(Task::getId));
        return result;
    }

    public Task getTask(long taskId) {
        User user = requireUser();
        Task task = tasks.get(taskId);
        if (task == null) {
            throw new ServiceException(NOT_FOUND);
        }
        TodoList list = lists.get(task.getListId());
        if (list == null || list.getOwnerId() != user.getId()) {
            throw new ServiceException(NOT_FOUND);
        }
        return task;
    }

    /** Throws if the task cannot be edited (missing, not owned, or already done). */
    public Task getEditableTask(long taskId) {
        Task task = getTask(taskId);
        if (task.getStatus() == TaskStatus.DONE) {
            throw new ServiceException("Only tasks that are not done can be edited.");
        }
        return task;
    }

    /**
     * Edits a task. A null or blank argument keeps the current value;
     * a deadline of "-" removes the deadline. Either every change is applied or none.
     */
    public void editTask(long taskId, String rawTitle, String rawPriority, String rawDeadline) {
        Task task = getEditableTask(taskId);
        String title = task.getTitle();
        Priority priority = task.getPriority();
        LocalDate deadline = task.getDeadline();
        if (rawTitle != null && !rawTitle.isEmpty()) {
            title = checkTitle(rawTitle);
        }
        if (rawPriority != null && !rawPriority.isBlank()) {
            priority = checkPriority(rawPriority);
        }
        if (rawDeadline != null && !rawDeadline.isBlank()) {
            deadline = rawDeadline.strip().equals("-") ? null : checkDeadline(rawDeadline);
        }
        task.setTitle(title);
        task.setPriority(priority);
        task.setDeadline(deadline);
    }

    public TaskStatus changeStatus(long taskId, String rawStatus) {
        Task task = getTask(taskId);
        String value = rawStatus == null ? "" : rawStatus.strip().toLowerCase(Locale.ROOT);
        TaskStatus status;
        if (value.equals("done")) {
            status = TaskStatus.DONE;
        } else if (value.equals("undone") || value.equals("not done")) {
            status = TaskStatus.UNDONE;
        } else {
            throw new ServiceException("Status must be 'done' or 'undone'.");
        }
        if (task.getStatus() == status) {
            throw new ServiceException(status == TaskStatus.DONE
                    ? "Task is already done." : "Task is already not done.");
        }
        task.setStatus(status);
        return status;
    }

    public void deleteTask(long taskId) {
        Task task = getTask(taskId);
        tasks.remove(task.getId());
    }

    public List<OverdueTask> getOverdueTasks() {
        User user = requireUser();
        LocalDate today = LocalDate.now(clock);
        List<OverdueTask> result = new ArrayList<>();
        for (Task task : tasks.values()) {
            TodoList list = lists.get(task.getListId());
            if (list != null && list.getOwnerId() == user.getId()
                    && task.getStatus() == TaskStatus.UNDONE
                    && task.getDeadline() != null && task.getDeadline().isBefore(today)) {
                result.add(new OverdueTask(task, list.getName()));
            }
        }
        result.sort(Comparator.comparing((OverdueTask o) -> o.task().getDeadline())
                .thenComparingLong(o -> o.task().getId()));
        return result;
    }

    // ----- helpers -----

    private User requireUser() {
        if (currentUser == null) {
            throw new ServiceException("You must log in first.");
        }
        return currentUser;
    }

    private String checkTitle(String rawTitle) {
        String title = rawTitle == null ? "" : rawTitle.strip();
        int length = title.codePointCount(0, title.length());
        if (length < 1 || length > 80) {
            throw new ServiceException("Title must be between 1 and 80 characters.");
        }
        return title;
    }

    private Priority checkPriority(String rawPriority) {
        String value = rawPriority == null ? "" : rawPriority.strip().toLowerCase(Locale.ROOT);
        switch (value) {
            case "low", "1", "کم":
                return Priority.LOW;
            case "medium", "2", "متوسط":
                return Priority.MEDIUM;
            case "high", "3", "زیاد":
                return Priority.HIGH;
            default:
                throw new ServiceException("Priority must be one of: low, medium, high.");
        }
    }

    private LocalDate checkDeadline(String rawDeadline) {
        LocalDate date;
        try {
            date = LocalDate.parse(rawDeadline.strip(), DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new ServiceException("Deadline must be a valid date in yyyy-MM-dd format.");
        }
        if (date.isBefore(LocalDate.now(clock))) {
            throw new ServiceException("Deadline cannot be before today.");
        }
        return date;
    }

    private String hash(String password) {
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        byte[] digest = pbkdf2(password, salt, ITERATIONS);
        Base64.Encoder encoder = Base64.getEncoder();
        return ITERATIONS + ":" + encoder.encodeToString(salt) + ":" + encoder.encodeToString(digest);
    }

    private boolean verify(String password, String stored) {
        String[] parts = stored.split(":");
        int iterations = Integer.parseInt(parts[0]);
        byte[] salt = Base64.getDecoder().decode(parts[1]);
        byte[] expected = Base64.getDecoder().decode(parts[2]);
        return MessageDigest.isEqual(expected, pbkdf2(password, salt, iterations));
    }

    private byte[] pbkdf2(String password, byte[] salt, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing is not available", e);
        }
    }
}
