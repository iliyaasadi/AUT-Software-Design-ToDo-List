package ir.aut.todo.model;

public enum Priority {
    LOW("Low"), MEDIUM("Medium"), HIGH("High");

    private final String label;

    Priority(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
