package app.tweakbox.extension.reddit;

import android.content.Context;
import android.graphics.Color;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.BackgroundColorSpan;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/** One observable for visible Compose bubbles. Keep cached annotations only during navigation. */
public final class ChatSearchHighlight {
    private static Object state;
    private static Active active;

    private ChatSearchHighlight() {}

    private static final class Active {
        final List<String> terms;
        final String selected;
        final int normal, strong;
        final Set<String> ids;
        final IdentityHashMap<Object, Object> cache = new IdentityHashMap<>();

        Active(Context context, List<String> terms, Set<String> ids, String selected) {
            this.terms = terms;
            this.ids = ids;
            this.selected = selected;
            normal = color(context, false);
            strong = color(context, true);
        }
    }

    static void setQuery(Context context, List<String> terms, Set<String> ids, String selected) {
        if (ids == null || ids.isEmpty() || terms == null || terms.isEmpty()) {
            clear();
            return;
        }
        active = new Active(context, terms, ids, selected);
        if (state != null) publish(state, active);
    }

    static void clear() {
        if (active == null) return;
        active = null;
        if (state != null) publish(state, null);
    }

    static int color(Context context, boolean strong) {
        int brand = ChatSearchUi.accent(context);
        return Color.argb(strong ? 0x66 : 0x33, Color.red(brand), Color.green(brand), Color.blue(brand));
    }

    static CharSequence mark(String value, String needle, int color) {
        if (value == null || needle == null || needle.isEmpty()) return value;
        return markAll(value, Collections.singletonList(needle), color);
    }

    /** Highlights all matching positive terms while preserving UTF-16 surrogate/emoji boundaries. */
    static CharSequence markAll(String value, List<String> needles, int color) {
        if (value == null || value.isEmpty() || needles == null || needles.isEmpty()) return value;
        String folded = ChatSearchIndex.fold(value);
        SpannableString result = null;
        for (String needle : needles) {
            if (needle == null || needle.isEmpty()) continue;
            int start = folded.indexOf(needle);
            while (start >= 0) {
                int end = start + needle.length();
                if (end <= value.length()
                        && !(start > 0 && Character.isLowSurrogate(value.charAt(start)))
                        && !(end < value.length() && Character.isLowSurrogate(value.charAt(end)))) {
                    if (result == null) result = new SpannableString(value);
                    result.setSpan(new BackgroundColorSpan(color), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
                start = folded.indexOf(needle, end);
            }
        }
        return result == null ? value : result;
    }

    public static Object highlight(Object message, Object original) {
        try {
            if (state == null) state = create(active);
            Active search = (Active) observe(state);
            if (search == null || original == null) return original;
            Object cached = search.cache.get(original);
            if (cached != null) return cached;
            String id = eventId(message);
            if (id == null || !search.ids.contains(id)) return original;
            String text = original.toString();
            String value = ChatSearchIndex.fold(text);
            Object builder = null;
            int bgColor = id.equals(search.selected) ? search.strong : search.normal;
            Object style = null;
            for (String term : search.terms) {
                if (term == null || term.isEmpty()) continue;
                int position = value.indexOf(term);
                while (position >= 0) {
                    int end = position + term.length();
                    if (end <= text.length()
                            && !(position > 0 && Character.isLowSurrogate(text.charAt(position)))
                            && !(end < text.length() && Character.isLowSurrogate(text.charAt(end)))) {
                        if (builder == null) {
                            builder = copy(original);
                            style = background(((long) bgColor) << 32);
                        }
                        add(builder, style, position, end);
                    }
                    position = value.indexOf(term, end);
                }
            }
            if (builder == null) return original;
            Object decorated = build(builder);
            if (search.cache.size() >= 64) search.cache.clear();
            search.cache.put(original, decorated);
            return decorated;
        } catch (RuntimeException exception) {
            ChatSearch.logFailure("Could not highlight a chat bubble", exception);
            return original;
        }
    }

    private static Object create(Object value) { throw new IllegalStateException(); }
    private static Object observe(Object state) { throw new IllegalStateException(); }
    private static void publish(Object state, Object value) { throw new IllegalStateException(); }
    private static String eventId(Object message) { throw new IllegalStateException(); }
    private static Object copy(Object original) { throw new IllegalStateException(); }
    private static Object background(long color) { throw new IllegalStateException(); }
    private static void add(Object builder, Object style, int start, int end) { throw new IllegalStateException(); }
    private static Object build(Object builder) { throw new IllegalStateException(); }
}
