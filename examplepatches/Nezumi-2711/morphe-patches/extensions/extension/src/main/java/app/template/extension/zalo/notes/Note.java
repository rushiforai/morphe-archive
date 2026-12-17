package app.template.extension.zalo.notes;

/**
 * One private note: plain text, the rich-text styles of that text in Zalo's rtf wire format
 * ({@code {"styles":[{"start":S,"len":L,"st":"b,i"}],"ver":0}}, null when the text has no styling) and the
 * time it was last saved, in epoch milliseconds. Android-free, so it is unit tested on the JVM.
 */
public final class Note {
    public final String text;
    /** rtf {@code params} JSON for {@link #text}, or null when the note is plain. */
    public final String styles;
    public final long updatedAt;

    public Note(String text, String styles, long updatedAt) {
        this.text = text == null ? "" : text;
        this.styles = styles == null || styles.isEmpty() ? null : styles;
        this.updatedAt = updatedAt;
    }

    /** True when nothing but whitespace is left; such a note is not stored. */
    public boolean isBlank() {
        return text.trim().isEmpty();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Note)) return false;
        Note note = (Note) other;
        return updatedAt == note.updatedAt && text.equals(note.text)
            && (styles == null ? note.styles == null : styles.equals(note.styles));
    }

    @Override
    public int hashCode() {
        int result = text.hashCode();
        result = 31 * result + (styles == null ? 0 : styles.hashCode());
        return 31 * result + Long.hashCode(updatedAt);
    }

    @Override
    public String toString() {
        return "Note{len=" + text.length() + ", styled=" + (styles != null) + ", updatedAt=" + updatedAt + "}";
    }
}
