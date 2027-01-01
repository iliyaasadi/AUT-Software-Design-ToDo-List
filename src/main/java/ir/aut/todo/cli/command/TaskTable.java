package ir.aut.todo.cli.command;

import ir.aut.todo.service.dto.TaskDetails;

/** Shared text formats of the task tables. */
final class TaskTable {
    static final String ROW = "%-5s | %-30s | %-8s | %-11s | %s%n";

    private TaskTable() {
    }

    static String deadline(TaskDetails task) {
        return task.deadline().map(Object::toString).orElse("No deadline");
    }
}
