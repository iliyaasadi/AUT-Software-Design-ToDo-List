package ir.aut.todo.service;

import ir.aut.todo.model.Task;

public record OverdueTask(Task task, String listName) {
}
