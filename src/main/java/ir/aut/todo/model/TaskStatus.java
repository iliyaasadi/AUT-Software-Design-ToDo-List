package ir.aut.todo.model;

public enum TaskStatus {
    UNDONE("Not done"), DONE("Done");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
