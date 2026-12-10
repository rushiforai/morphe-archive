package app.variablenine.archive.gql;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Replaces parts of a text and leaves the rest exactly as it was. */
final class Splice {

    private static final class Part implements Comparable<Part> {
        final int start;
        final int end;
        final CharSequence replacement;

        Part(int start, int end, CharSequence replacement) {
            this.start = start;
            this.end = end;
            this.replacement = replacement;
        }

        @Override
        public int compareTo(Part other) {
            return Integer.compare(start, other.start);
        }
    }

    private final String text;
    private final List<Part> parts = new ArrayList<>();

    Splice(String text) {
        this.text = text;
    }

    /** @param range {@code [start, end)} in the original text */
    Splice put(int[] range, CharSequence replacement) {
        parts.add(new Part(range[0], range[1], replacement));
        return this;
    }

    String done() {
        Collections.sort(parts);
        StringBuilder out = new StringBuilder(text.length() + 1024);
        int at = 0;
        for (Part part : parts) {
            if (part.start < at || part.end < part.start || part.end > text.length()) {
                throw new JsonText.Malformed("ranges");
            }
            out.append(text, at, part.start).append(part.replacement);
            at = part.end;
        }
        return out.append(text, at, text.length()).toString();
    }
}
