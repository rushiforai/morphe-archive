package me.toidicakhia.extension.locket.captions;

/** Main-thread, one-shot caption carryover for one camera session. */
public final class LocketCancelledCaption {
    private String pending;

    public void save(String text) {
        pending = null;
        if (text == null) return;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (!Character.isWhitespace(c) && !Character.isSpaceChar(c)) {
                pending = text;
                return;
            }
        }
    }

    public String take(String current) {
        String saved = pending;
        clear();
        return saved != null && (current == null || current.isEmpty()) ? saved : current;
    }

    public void clear() {
        pending = null;
    }
}
