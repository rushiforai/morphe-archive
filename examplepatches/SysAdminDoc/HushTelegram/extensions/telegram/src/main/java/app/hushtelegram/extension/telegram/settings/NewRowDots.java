/*
 * Forked from https://github.com/SysAdminDoc/HushGram at 9aecf67 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 */
package app.hushtelegram.extension.telegram.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ReplacementSpan;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.settings.Setting;

/**
 * A small dot beside a switch this build added, and beside the main page's row, tile and chip of
 * the category that holds it, so a long page shows what's new (#96).
 *
 * <p>There is no list of which release added what. The keys of the rows the person has already been
 * shown are kept in a file of their own, apart from the settings, so a backup neither exports nor
 * imports them. The first time the settings open with none stored, every row there now counts as
 * seen: a fresh install never shows a dot. A row whose key isn't in the set is new.
 *
 * <p>A new row keeps its dot for three days from the first time this phone showed it (#167), as
 * Hushfacebook's Mark new settings does with three days picked: the time goes in the same file the
 * first time the row is drawn with its dot or its page is left, and once three days have passed the
 * row joins the set. Each row has its own time, so a row first shown later gets three days of its
 * own. Flipping a new switch counts it seen at once. A file from before the days came has the set
 * and no times, so what it calls seen stays seen and only rows it never listed show a dot.
 *
 * <p>Only rows that are a saved setting in one of the sections count. A row that comes and goes on
 * its own would otherwise read as new each time it came back. Anything that goes wrong shows no dot.
 */
final class NewRowDots {
    static final String FILE = "hushtelegram_new_dots";
    static final String SEEN = "seen";
    /** Marks the dot's tag on a title, so a test can find it. */
    static final String TAG = "hushtelegram_new_dot";
    /** Before a row's key: when this phone first showed that row while it was new. */
    static final String FOUND = "found:";
    /** How long a new row keeps its dot from the first time it's shown. */
    static final long DAYS = 3;
    static final long DAY = 24L * 60 * 60 * 1000;
    /** The time for a test to read instead of the phone's clock; 0 reads the clock. */
    static long nowForTests;

    private final SharedPreferences store;
    /** Every key the sections hold, so a row listed nowhere else can't stay new for good. */
    private final Set<String> listed = new HashSet<>();
    /** Each section heading and the category it opens. */
    private final Map<Preference, PreferenceCategory> openers = new IdentityHashMap<>();
    private final Map<PreferenceCategory, List<Preference>> pages;
    /** A search lists rows from every section, so none of them is shown as new there. */
    private boolean searching;

    /**
     * Reads what's been seen, or marks everything in [pages] seen when nothing is stored yet. Rows
     * whose days are over join the set now.
     */
    private NewRowDots(Context context, Map<PreferenceCategory, List<Preference>> pages) {
        this.pages = pages;
        for (List<Preference> rows : pages.values()) {
            for (Preference row : rows) if (counts(row)) listed.add(row.getKey());
        }
        store = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
        Set<String> stored = null;
        try {
            stored = store.getStringSet(SEEN, null);
        } catch (RuntimeException unreadable) {
            // A value of another kind is no set: start again, as on a first open.
        }
        if (stored == null) {
            save(store.edit().putStringSet(SEEN, new HashSet<>(listed)));
            return;
        }
        settle(stored);
    }

    /** The dots for a page built from [pages], or null when that can't be done. */
    @Nullable
    static NewRowDots start(Context context, Map<PreferenceCategory, List<Preference>> pages) {
        try {
            return new NewRowDots(context, pages);
        } catch (RuntimeException unavailable) {
            return null;
        }
    }

    /**
     * The person flipped the switch keyed [key]: it's no longer new, here or on its category's row,
     * tile and chip.
     */
    static void flipped(Context context, @Nullable String key) {
        if (key == null) return;
        try {
            SharedPreferences store = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
            Set<String> seen = store.getStringSet(SEEN, null);
            // No set yet means the settings never opened, so nothing there is new.
            if (seen == null || seen.contains(key)) return;
            Set<String> next = new HashSet<>(seen);
            next.add(key);
            save(store.edit().putStringSet(SEEN, next).remove(FOUND + key));
        } catch (RuntimeException ignored) {
            // The dot keeps its days.
        }
    }

    /** Remembers which category [opener] opens, so it shows a dot while that category has a new row. */
    void opens(Preference opener, PreferenceCategory category) {
        openers.put(opener, category);
    }

    /** Whether a search is on, which shows no dots. */
    void searching(boolean on) {
        searching = on;
    }

    /** The person has had [category] open: its new rows start their days now, if they hadn't. */
    void left(PreferenceCategory category) {
        try {
            List<Preference> rows = pages.get(category);
            if (rows == null) return;
            for (Preference row : rows) if (isNew(row)) shown(row.getKey());
        } catch (RuntimeException ignored) {
            // Their days start on the next visit.
        }
    }

    /** Whether [category] holds a new row, for its row, tile or chip on another page. */
    boolean holdsNew(PreferenceCategory category) {
        if (searching) return false;
        try {
            List<Preference> rows = pages.get(category);
            if (rows == null) return false;
            for (Preference row : rows) if (isNew(row)) return true;
        } catch (RuntimeException failed) {
            // No dot.
        }
        return false;
    }

    private static boolean counts(Preference row) {
        String key = row.getKey();
        return key != null && Setting.getSettingFromPath(key) != null;
    }

    private static long now() {
        return nowForTests != 0 ? nowForTests : System.currentTimeMillis();
    }

    /** Whether a row first shown at [found] has had its days by [now]. A time ahead of the clock hasn't. */
    private static boolean over(long found, long now) {
        return found <= now && now - found >= DAYS * DAY;
    }

    /** When this phone first showed [key] new, or 0. */
    private long foundAt(String key) {
        try {
            return store.getLong(FOUND + key, 0L);
        } catch (RuntimeException notATime) {
            return 0L;
        }
    }

    /** Starts [key]'s days now, unless they've started already. A start ahead of the clock starts again. */
    private void shown(String key) {
        long now = now();
        long found = foundAt(key);
        if (found != 0 && found <= now) return;
        save(store.edit().putLong(FOUND + key, now));
    }

    /**
     * Moves every row whose days are over into [stored]'s set and drops the times nothing needs: a
     * seen row's, and one that isn't a time.
     */
    private void settle(Set<String> stored) {
        long now = now();
        Set<String> seen = new HashSet<>(stored);
        SharedPreferences.Editor edit = store.edit();
        boolean changed = false;
        for (Map.Entry<String, ?> entry : store.getAll().entrySet()) {
            String name = entry.getKey();
            if (!name.startsWith(FOUND)) continue;
            String key = name.substring(FOUND.length());
            Object found = entry.getValue();
            if (found instanceof Long && !seen.contains(key)) {
                if (!over((Long) found, now)) continue;
                seen.add(key);
            }
            edit.remove(name);
            changed = true;
        }
        if (!changed) return;
        if (seen.size() != stored.size()) edit.putStringSet(SEEN, seen);
        save(edit);
    }

    private static void save(SharedPreferences.Editor edit) {
        try {
            edit.apply();
        } catch (RuntimeException ignored) {
            // The dot stays a visit longer.
        }
    }

    private boolean isNew(Preference row) {
        if (!counts(row)) return false;
        String key = row.getKey();
        if (!listed.contains(key)) return false;
        Set<String> seen;
        try {
            seen = store.getStringSet(SEEN, null);
        } catch (RuntimeException unreadable) {
            return false;
        }
        if (seen == null || seen.contains(key)) return false;
        long found = foundAt(key);
        return found == 0 || !over(found, now());
    }

    private boolean fresh(Preference row, boolean open) {
        if (searching) return false;
        PreferenceCategory category = openers.get(row);
        if (category != null) return !open && holdsNew(category);
        return isNew(row);
    }

    /**
     * Paints [row]'s dot, or takes the old one off, as the page that is showing says. [open] is
     * whether [preference], when it's a section heading, has its section open, which moves the dot
     * from the heading to the new rows under it. A new row drawn with its dot starts its days.
     */
    void paint(View row, Preference preference, boolean open, int accent) {
        boolean fresh = false;
        try {
            fresh = fresh(preference, open);
            if (fresh && !openers.containsKey(preference)) shown(preference.getKey());
        } catch (RuntimeException failed) {
            // No dot.
        }
        dot(row, fresh, accent);
    }

    /**
     * Puts the dot right after [row]'s title text when [fresh], and takes any earlier one off. The
     * dot is a character of the title, so it follows the reading direction, wraps with the title at
     * a large text size and can't leave the row. A row's title spans the whole row up to its switch,
     * so a drawable at the title's end stood by the switch, far from a short title (S22, 2026-11-17).
     * A category's tile and chip carry their name in a view with the same id, so they use it too.
     */
    static void dot(View row, boolean fresh, int accent) {
        try {
            TextView title = row.findViewById(android.R.id.title);
            if (title == null) return;
            CharSequence text = plain(title.getText());
            if (!fresh) {
                if (TAG.equals(title.getTag())) {
                    if (text != title.getText()) title.setText(text);
                    title.setTag(null);
                    title.setContentDescription(DescriptionInfo.markAt(text) < 0 ? null : name(text));
                }
                return;
            }
            float density = row.getResources().getDisplayMetrics().density;
            SpannableStringBuilder marked = new SpannableStringBuilder(text);
            // A switch's ? and the dot wrap together, so the dot never stands on a line of its own.
            if (DescriptionInfo.markAt(text) >= 0) marked.append(JOINER);
            int at = marked.length();
            marked.append(HOLDER);
            marked.setSpan(new Dot(accent, Math.round(8 * density), Math.round(6 * density)), at, at + 1,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            title.setText(marked);
            title.setTag(TAG);
            title.setContentDescription(spoken(name(text)));
        } catch (RuntimeException ignored) {
            // No dot.
        }
    }

    /** What a screen reader says for a name with the dot after it. */
    static CharSequence spoken(CharSequence name) {
        return name + ", " + L10n.t("New");
    }

    /** [text] without the ? after it and the space before that, which is a picture and not part of the name. */
    private static CharSequence name(CharSequence text) {
        int mark = DescriptionInfo.markAt(text);
        return mark < 0 ? text : text.subSequence(0, Math.max(0, mark - 1)).toString();
    }

    /** The object replacement character, which the dot and a switch's ? draw over. */
    static final char HOLDER = (char) 0xFFFC;

    /** The word joiner: no width, and no line break on either side. */
    private static final char JOINER = (char) 0x2060;

    /** [text] without the dot an earlier paint put after it. */
    static CharSequence plain(CharSequence text) {
        if (!(text instanceof Spanned)) return text;
        Spanned spanned = (Spanned) text;
        Dot[] dots = spanned.getSpans(0, spanned.length(), Dot.class);
        if (dots.length == 0) return text;
        int end = spanned.length();
        for (Dot each : dots) end = Math.min(end, spanned.getSpanStart(each));
        if (end > 0 && spanned.charAt(end - 1) == JOINER) end--;
        return spanned.subSequence(0, end);
    }

    /** A filled circle [size] wide with [gap] on each side, centred on the text's middle. */
    static final class Dot extends ReplacementSpan {
        final int color;
        private final int size;
        private final int gap;

        Dot(int color, int size, int gap) {
            this.color = color;
            this.size = size;
            this.gap = gap;
        }

        @Override public int getSize(Paint paint, CharSequence text, int start, int end, @Nullable Paint.FontMetricsInt metrics) {
            return gap + size + gap;
        }

        @Override public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, Paint paint) {
            int was = paint.getColor();
            Paint.Style style = paint.getStyle();
            paint.setColor(color);
            paint.setStyle(Paint.Style.FILL);
            Paint.FontMetrics metrics = paint.getFontMetrics();
            float radius = size / 2f;
            canvas.drawCircle(x + gap + radius, y + (metrics.ascent + metrics.descent) / 2f, radius, paint);
            paint.setColor(was);
            paint.setStyle(style);
        }
    }
}
