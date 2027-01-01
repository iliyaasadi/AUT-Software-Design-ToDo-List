package ir.aut.todo.bootstrap;

import ir.aut.todo.cli.CommandLineApp;
import ir.aut.todo.cli.ConsoleIO;
import ir.aut.todo.cli.command.AddTaskCommand;
import ir.aut.todo.cli.command.ChangeStatusCommand;
import ir.aut.todo.cli.command.CreateListCommand;
import ir.aut.todo.cli.command.DeleteListCommand;
import ir.aut.todo.cli.command.DeleteTaskCommand;
import ir.aut.todo.cli.command.EditTaskCommand;
import ir.aut.todo.cli.command.LoginCommand;
import ir.aut.todo.cli.command.LogoutCommand;
import ir.aut.todo.cli.command.RegisterCommand;
import ir.aut.todo.cli.command.ViewListsCommand;
import ir.aut.todo.cli.command.ViewOverdueCommand;
import ir.aut.todo.cli.command.ViewTasksCommand;
import ir.aut.todo.infrastructure.Pbkdf2PasswordHasher;
import ir.aut.todo.repository.TaskRepository;
import ir.aut.todo.repository.TodoListRepository;
import ir.aut.todo.repository.UserRepository;
import ir.aut.todo.repository.inmemory.InMemoryTaskRepository;
import ir.aut.todo.repository.inmemory.InMemoryTodoListRepository;
import ir.aut.todo.repository.inmemory.InMemoryUserRepository;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.OverdueTaskService;
import ir.aut.todo.service.OwnershipGuard;
import ir.aut.todo.service.Session;
import ir.aut.todo.service.TaskService;
import ir.aut.todo.service.TodoListService;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

/**
 * Composition root: the only place that knows concrete classes. It creates the
 * repositories, injects them into the services through constructors, and the services
 * into the CLI commands.
 */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        run(new InputStreamReader(System.in, StandardCharsets.UTF_8), out, createClock());
    }

    /** Runs the application on the given streams; also used by the scenario tests. */
    public static void run(Reader input, PrintStream out, Clock clock) {
        // repository layer
        UserRepository users = new InMemoryUserRepository();
        TodoListRepository lists = new InMemoryTodoListRepository();
        TaskRepository tasks = new InMemoryTaskRepository();

        // service layer
        Session session = new Session();
        OwnershipGuard guard = new OwnershipGuard(lists, tasks);
        AuthService authService = new AuthService(users, new Pbkdf2PasswordHasher(), session);
        TodoListService listService = new TodoListService(lists, tasks, session, guard);
        TaskService taskService = new TaskService(tasks, session, guard, clock);
        OverdueTaskService overdueService = new OverdueTaskService(lists, tasks, session, clock);

        // presentation layer
        ConsoleIO io = new ConsoleIO(new BufferedReader(input), out);
        new CommandLineApp(io, authService, List.of(
                new RegisterCommand(authService),
                new LoginCommand(authService),
                new LogoutCommand(authService),
                new CreateListCommand(listService),
                new ViewListsCommand(listService),
                new DeleteListCommand(listService),
                new AddTaskCommand(listService, taskService),
                new ViewTasksCommand(taskService),
                new EditTaskCommand(taskService),
                new ChangeStatusCommand(taskService),
                new DeleteTaskCommand(taskService),
                new ViewOverdueCommand(overdueService)
        )).start();
    }

    /** Uses the system clock, or a fixed day when -Dtodo.today=yyyy-MM-dd is given. */
    static Clock createClock() {
        String fixedDay = System.getProperty("todo.today");
        if (fixedDay == null || fixedDay.isBlank()) {
            return Clock.systemDefaultZone();
        }
        ZoneId zone = ZoneId.systemDefault();
        return Clock.fixed(LocalDate.parse(fixedDay).atStartOfDay(zone).toInstant(), zone);
    }
}
