package ir.aut.todo.ui;

import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.service.ListSummary;
import ir.aut.todo.service.OverdueTask;
import ir.aut.todo.service.ServiceException;
import ir.aut.todo.service.TodoService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Locale;

/** Menu based command line interface. */
public class ConsoleUI {
    private final TodoService service;
    private final BufferedReader in;
    private final PrintStream out;

    public ConsoleUI(TodoService service, BufferedReader in, PrintStream out) {
        this.service = service;
        this.in = in;
        this.out = out;
    }

    public void start() {
        out.println("=== To Do List ===");
        while (true) {
            printMenu();
            String choice = prompt("Choose an option: ");
            if (choice == null || choice.strip().equals("0")) {
                out.println("Goodbye.");
                return;
            }
            try {
                handle(choice.strip());
            } catch (ServiceException e) {
                out.println("Error: " + e.getMessage());
            } catch (EndOfInputException e) {
                out.println();
                out.println("Goodbye.");
                return;
            }
        }
    }

    private void printMenu() {
        out.println();
        out.println(service.isLoggedIn() ? "[Logged in as " + service.currentUsername() + "]" : "[Guest]");
        out.println(" 1. Register");
        out.println(" 2. Login");
        out.println(" 3. Logout");
        out.println(" 4. Create list");
        out.println(" 5. View lists");
        out.println(" 6. Delete list");
        out.println(" 7. Add task");
        out.println(" 8. View tasks of a list");
        out.println(" 9. Edit task");
        out.println("10. Change task status");
        out.println("11. Delete task");
        out.println("12. View overdue tasks");
        out.println(" 0. Exit");
    }

    private void handle(String choice) {
        switch (choice) {
            case "1" -> register();
            case "2" -> login();
            case "3" -> logout();
            case "4" -> { if (requireLogin()) createList(); }
            case "5" -> { if (requireLogin()) viewLists(); }
            case "6" -> { if (requireLogin()) deleteList(); }
            case "7" -> { if (requireLogin()) addTask(); }
            case "8" -> { if (requireLogin()) viewTasks(); }
            case "9" -> { if (requireLogin()) editTask(); }
            case "10" -> { if (requireLogin()) changeStatus(); }
            case "11" -> { if (requireLogin()) deleteTask(); }
            case "12" -> { if (requireLogin()) viewOverdue(); }
            default -> out.println("Invalid option.");
        }
    }

    private boolean requireLogin() {
        if (!service.isLoggedIn()) {
            out.println("Error: You must log in first.");
            return false;
        }
        return true;
    }

    private void register() {
        if (service.isLoggedIn()) {
            out.println("Error: You are already logged in. Log out first.");
            return;
        }
        String username = ask("Username: ");
        String password = ask("Password: ");
        service.register(username, password);
        out.println("Account created successfully. You can now log in.");
    }

    private void login() {
        if (service.isLoggedIn()) {
            out.println("Error: You are already logged in. Log out first.");
            return;
        }
        String username = ask("Username: ");
        String password = ask("Password: ");
        String name = service.login(username, password);
        out.println("Welcome, " + name + "!");
    }

    private void logout() {
        service.logout();
        out.println("You have been logged out.");
    }

    private void createList() {
        String name = ask("List name: ");
        long id = service.createList(name);
        out.println("List created with ID " + id + ".");
    }

    private void viewLists() {
        List<ListSummary> lists = service.getLists();
        if (lists.isEmpty()) {
            out.println("You have no lists.");
            return;
        }
        out.printf("%-5s | %-40s | %s%n", "ID", "Name", "Remaining");
        for (ListSummary list : lists) {
            out.printf("%-5d | %-40s | %d%n", list.id(), list.name(), list.remainingTasks());
        }
    }

    private void deleteList() {
        Long id = askId("List ID: ");
        if (id == null) {
            return;
        }
        service.deleteList(id);
        out.println("List deleted.");
    }

    private void addTask() {
        Long listId = askId("List ID: ");
        if (listId == null) {
            return;
        }
        service.getList(listId);
        String title = ask("Title: ");
        String priority = ask("Priority (low/medium/high): ");
        String deadline = ask("Deadline (yyyy-MM-dd, empty for none): ");
        long id = service.addTask(listId, title, priority, deadline);
        out.println("Task added with ID " + id + ".");
    }

    private void viewTasks() {
        Long listId = askId("List ID: ");
        if (listId == null) {
            return;
        }
        List<Task> tasks = service.getTasks(listId);
        if (tasks.isEmpty()) {
            out.println("This list has no tasks.");
            return;
        }
        out.printf("%-5s | %-30s | %-8s | %-11s | %s%n", "ID", "Title", "Priority", "Deadline", "Status");
        for (Task task : tasks) {
            out.printf("%-5d | %-30s | %-8s | %-11s | %s%n", task.getId(), task.getTitle(),
                    task.getPriority().label(), deadlineText(task), task.getStatus().label());
        }
    }

    private void editTask() {
        Long taskId = askId("Task ID: ");
        if (taskId == null) {
            return;
        }
        Task task = service.getEditableTask(taskId);
        out.println("Current: title='" + task.getTitle() + "', priority=" + task.getPriority().label()
                + ", deadline=" + deadlineText(task));
        String title = ask("New title (empty = keep): ");
        String priority = ask("New priority low/medium/high (empty = keep): ");
        String deadline = ask("New deadline yyyy-MM-dd (empty = keep, '-' = remove): ");
        service.editTask(taskId, title, priority, deadline);
        out.println("Task updated.");
    }

    private void changeStatus() {
        Long taskId = askId("Task ID: ");
        if (taskId == null) {
            return;
        }
        service.getTask(taskId);
        String status = ask("New status (done/undone): ");
        TaskStatus result = service.changeStatus(taskId, status);
        out.println(result == TaskStatus.DONE ? "Task marked as done." : "Task marked as not done.");
    }

    private void deleteTask() {
        Long taskId = askId("Task ID: ");
        if (taskId == null) {
            return;
        }
        Task task = service.getTask(taskId);
        String answer = ask("Are you sure you want to delete task '" + task.getTitle() + "'? (y/n): ");
        String value = answer.strip().toLowerCase(Locale.ROOT);
        if (value.equals("y") || value.equals("yes")) {
            service.deleteTask(taskId);
            out.println("Task deleted.");
        } else {
            out.println("Deletion cancelled.");
        }
    }

    private void viewOverdue() {
        List<OverdueTask> overdue = service.getOverdueTasks();
        if (overdue.isEmpty()) {
            out.println("You have no overdue tasks.");
            return;
        }
        out.printf("%-5s | %-30s | %-8s | %-11s | %s%n", "ID", "Title", "Priority", "Deadline", "List");
        for (OverdueTask item : overdue) {
            Task task = item.task();
            out.printf("%-5d | %-30s | %-8s | %-11s | %s%n", task.getId(), task.getTitle(),
                    task.getPriority().label(), task.getDeadline(), item.listName());
        }
    }

    private static String deadlineText(Task task) {
        return task.getDeadline() == null ? "No deadline" : task.getDeadline().toString();
    }

    private Long askId(String label) {
        String raw = ask(label).strip();
        try {
            return Long.parseLong(raw);
        } catch (NumberFormatException e) {
            out.println("Error: Invalid ID. Please enter a number.");
            return null;
        }
    }

    private String ask(String label) {
        String line = prompt(label);
        if (line == null) {
            throw new EndOfInputException();
        }
        return line;
    }

    private String prompt(String label) {
        out.print(label);
        out.flush();
        try {
            return in.readLine();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static final class EndOfInputException extends RuntimeException {
    }
}
