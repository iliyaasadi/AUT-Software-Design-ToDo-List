package ir.aut.todo.domain.model;

/** Shared helpers for text based value objects. */
final class TextRules {
    private TextRules() {
    }

    static String trim(String raw) {
        return raw == null ? "" : raw.strip();
    }

    /** Length in characters (code points), so Persian and emoji text is counted correctly. */
    static int length(String value) {
        return value.codePointCount(0, value.length());
    }
}
