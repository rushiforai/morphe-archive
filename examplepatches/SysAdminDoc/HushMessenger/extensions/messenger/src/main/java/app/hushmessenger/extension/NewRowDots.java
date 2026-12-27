package app.hushmessenger.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * A small dot after a switch this build added since settings were last opened, after the heading of the section it's
 * in and on the tab of its page, so a long list shows what's new (#149). HushFacebook's dots, on these hand-built rows.
 *
 * <p>There is no list of which release added what. The keys of the switches already shown are kept in a file of their
 * own, apart from the settings, so a backup neither exports nor imports them. The first time settings open with none
 * stored, every switch built then counts as seen: a fresh install never shows a dot. A switch whose key isn't in the
 * set is new. A switch on show when its section closes, the page changes, the search changes or settings close counts
 * as seen, so its dot stays for the visit that reveals it and is gone by the next.
 *
 * <p>Mark new settings (#373, HushFacebook's) can keep a dot for some days instead: the first time a new switch is on
 * show as its page is left, the time goes in the same file, and it stays new until that many days have passed, then
 * joins the set. Off shows no dot, and every switch it builds joins the set, so turning it back on doesn't mark
 * everything an update brought while it was off. The choice lives in this file too, so a backup leaves it alone.
 *
 * <p>A switch for a chat that called lately comes and goes on its own and would read as new each time, so it never
 * counts. Anything that goes wrong shows no dot.
 */
final class NewRowDots {
    static final String FILE = "hushmessenger_new_dots";
    static final String SEEN = "seen";
    /** Mark new settings: how long a dot stays, one of [MARKS]. */
    static final String MARK = "mark";
    static final String OFF = "off", VISIT = "visit", THREE_DAYS = "3d", SEVEN_DAYS = "7d";
    /** In the order the choices are listed. Until the page is left is how the dot always worked, so it's the default. */
    static final String[] MARKS = {OFF, VISIT, THREE_DAYS, SEVEN_DAYS};
    /** Before a switch's key: when it was first on show, still new, as its page was left. */
    static final String FOUND = "found_";
    static final long DAY = 24L * 60 * 60 * 1000;
    /** The time for a test to read instead of the phone's clock; 0 reads the clock. */
    static long nowForTests;

    private final SharedPreferences store;
    private final Set<String> seen = new HashSet<>();
    private final boolean first;
    /** Days a dot stays from its first visit: 0 for that visit alone, below 0 for no dot. */
    private final int days;
    /** Found times to write, and found times of switches that have joined the set, to take out. */
    private final Map<String, Long> found = new HashMap<>();
    private final Set<String> forget = new HashSet<>();
    /** Each new switch's title and key, so leaving it on show marks it seen. A rebuilt row lets its old title go. */
    private final Map<TextView, String> titles = new WeakHashMap<>();
    private boolean dirty;

    NewRowDots(Context context) {
        store = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
        Set<String> stored = null;
        try {
            stored = store.getStringSet(SEEN, null);
        } catch (RuntimeException unreadable) {
            // A value of another kind is no set: start again, as on a first open.
        }
        first = stored == null;
        if (stored != null) seen.addAll(stored);
        days = days(mark(store));
        // A first open stores its set even with nothing in it, so the next open isn't a first one too.
        dirty = first;
    }

    static boolean counts(String key) {
        return key != null && !key.startsWith(QuietCalls.CHAT_PREFIX) && !key.startsWith(AutoReply.CHAT_PREFIX)
            && !key.startsWith(ReadReceiptChats.CHAT_PREFIX);
    }

    /** The Mark new settings choice in [store], or Until I leave the page when it holds none this build knows. */
    static String mark(SharedPreferences store) {
        try {
            String mark = store.getString(MARK, VISIT);
            for (String known : MARKS) if (known.equals(mark)) return known;
        } catch (RuntimeException unreadable) {
            // Another kind of value: the default.
        }
        return VISIT;
    }

    static String mark(Context context) {
        try {
            return mark(context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE));
        } catch (RuntimeException unavailable) {
            return VISIT;
        }
    }

    /** Saves [mark] as the Mark new settings choice. It holds from the next time settings open. */
    static void pick(Context context, String mark) {
        context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putString(MARK, mark).apply();
    }

    static int days(String mark) {
        switch (mark) {
            case OFF: return -1;
            case THREE_DAYS: return 3;
            case SEVEN_DAYS: return 7;
            default: return 0;
        }
    }

    private static long now() {
        return nowForTests != 0 ? nowForTests : System.currentTimeMillis();
    }

    /** When [key]'s switch was first on show while new, or 0. */
    private long foundAt(String key) {
        Long pending = found.get(key);
        if (pending != null) return pending;
        try {
            return store.getLong(FOUND + key, 0);
        } catch (RuntimeException notATime) {
            return 0;
        }
    }

    /** [key]'s switch is no longer new. */
    private void join(String key) {
        if (seen.add(key)) dirty = true;
        found.remove(key);
        if (store.contains(FOUND + key)) {
            forget.add(FOUND + key);
            dirty = true;
        }
    }

    /** Whether [key]'s switch is new. On a first open, or with Mark new settings off, it counts as seen instead. */
    boolean fresh(String key) {
        if (!counts(key)) return false;
        if (first || days < 0) {
            join(key);
            return false;
        }
        if (seen.contains(key)) return false;
        if (days == 0) return true;
        long at = foundAt(key), now = now();
        // Never on show yet, its days still running, or the clock went back past its start: new.
        if (at == 0 || at > now || now - at < days * DAY) return true;
        join(key);
        return false;
    }

    /** Puts the dot after a new switch's [title], which counts as seen once it has been on show. */
    void mark(TextView title, String key, int accent) {
        paint(title, ColorStateList.valueOf(accent));
        titles.put(title, key);
    }

    /**
     * The new switches on show now are seen. Their dots stay for this visit. With some days picked, a switch's days
     * start the first time, and it's seen once they have passed.
     */
    void markShown() {
        long now = now();
        for (Map.Entry<TextView, String> entry : titles.entrySet()) {
            if (!entry.getKey().isShown()) continue;
            String key = entry.getValue();
            if (days <= 0) {
                join(key);
                continue;
            }
            long at = foundAt(key);
            if (at == 0 || at > now) {
                found.put(key, now);
                dirty = true;
            } else if (now - at >= days * DAY) {
                join(key);
            }
        }
    }

    void save() {
        if (!dirty) return;
        try {
            SharedPreferences.Editor edit = store.edit().putStringSet(SEEN, new HashSet<>(seen));
            for (String gone : forget) edit.remove(gone);
            for (Map.Entry<String, Long> entry : found.entrySet()) edit.putLong(FOUND + entry.getKey(), entry.getValue());
            edit.apply();
            forget.clear();
            dirty = false;
        } catch (RuntimeException ignored) {
            // The dot comes back next time.
        }
    }

    /**
     * The dot after [view]'s text, in [color] (a tab's changes with its selection). Part of the text's line, so it
     * follows the reading direction and grows nothing but the line.
     */
    static void paint(TextView view, ColorStateList color) {
        try {
            float density = view.getResources().getDisplayMetrics().density;
            int size = Math.round(8 * density);
            Dot dot = new Dot();
            dot.setShape(GradientDrawable.OVAL);
            dot.setColor(color);
            dot.setBounds(0, 0, size, size);
            view.setCompoundDrawablesRelative(null, null, dot, null);
            view.setCompoundDrawablePadding(Math.round(8 * density));
        } catch (RuntimeException ignored) {
            // No dot.
        }
    }

    /** The dot's own kind, which says a view has one without taking its tag (the tabs and rows are found by theirs). */
    static final class Dot extends GradientDrawable {}

    static boolean dotted(View view) {
        if (!(view instanceof TextView)) return false;
        android.graphics.drawable.Drawable end = ((TextView) view).getCompoundDrawablesRelative()[2];
        // A row's "?" shares the title's end with the dot (DescriptionInfo.Beside).
        return end instanceof Dot || end instanceof DescriptionInfo.Beside && ((DescriptionInfo.Beside) end).first instanceof Dot;
    }

    /** Whether a dot is anywhere under [view]. */
    static boolean anyDot(View view) {
        if (dotted(view)) return true;
        if (!(view instanceof ViewGroup)) return false;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) if (anyDot(group.getChildAt(i))) return true;
        return false;
    }

    static NewRowDots create(Context context) {
        try {
            return new NewRowDots(context);
        } catch (RuntimeException unavailable) {
            return null;
        }
    }
}
