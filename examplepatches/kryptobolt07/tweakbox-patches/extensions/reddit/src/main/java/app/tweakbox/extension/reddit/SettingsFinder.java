package app.tweakbox.extension.reddit;

import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Search over every settings page. The pages build their own rows, so nothing is listed twice; a row matches by its
 * own words, its section's title and its page's title.
 *
 * <p>Typing must never wait for Compose. The rows are read page by page when the field is tapped, each one joins the
 * results once, and from then on a letter only shows or hides what is already there.
 */
final class SettingsFinder {
    /** A page to read: where it is and what fills it. */
    static final class Source {
        final String place;
        final SettingsPage.Content content;

        Source(String place, SettingsPage.Content content) {
            this.place = place;
            this.content = content;
        }
    }

    /** One row: the words it matches, the live row and the slot that keeps its place among the results. */
    private static final class Entry {
        final String place, words;
        final View view;
        final ViewGroup.LayoutParams params;
        final LinearLayout slot;

        Entry(String place, String words, View view) {
            this.place = place;
            this.words = normalize(words);
            this.view = view;
            this.params = view.getLayoutParams();
            slot = new LinearLayout(view.getContext());
            slot.setOrientation(LinearLayout.VERTICAL);
            slot.setVisibility(View.GONE);
        }

        /** Rows a page hides until another switch is on stay hidden in search too. */
        boolean available() { return view.getVisibility() != View.GONE; }

        void attach() {
            if (view.getParent() == slot) return;
            slot.addView(view, params != null ? params : new LinearLayout.LayoutParams(-1, -2));
        }
    }

    /** One reading of all pages, with its section titles once shown. */
    private static final class Reading {
        final List<Entry> entries = new ArrayList<>();
        final List<View> sections = new ArrayList<>();
        final List<Source> left;
        final SettingsPage.Mark start;

        Reading(List<Source> sources, SettingsPage.Mark start) {
            left = new ArrayList<>(sources);
            this.start = start;
        }
    }

    /** Rows Compose draws right away; about one screen. The rest follow a few per frame. */
    private static final int FIRST_ROWS = 10, ROWS_PER_FRAME = 2;

    private final SettingsPage page;
    private final LinearLayout areas, results;
    private final View empty;
    private final List<Source> sources;
    private final Runnable readOn = this::readOn, attachMore = this::attachMore, searchNow = this::search;
    private final List<Entry> waiting = new ArrayList<>();
    /** What the results show, and a newer reading that replaces it once complete. */
    private Reading shown, next;
    private String query = "";

    SettingsFinder(SettingsPage page, LinearLayout areas, LinearLayout results, List<Source> sources) {
        this.page = page;
        this.areas = areas;
        this.results = results;
        this.sources = sources;
        empty = SettingsSearch.empty(page.activity);
        page.onReturn(this::returned);
        page.onFinish(this::stop);
    }

    /** The field was tapped: read the pages while the keyboard slides in. */
    void prepare() {
        if (shown != null || next != null) return;
        start();
    }

    /** Fast typing asks once: only the last text is searched. */
    void type(String text) {
        query = text;
        results.removeCallbacks(searchNow);
        if (text.trim().isEmpty()) search();
        else results.postDelayed(searchNow, 40);
    }

    /** A page closed and may have changed any row. */
    private void returned() {
        if (shown == null && next == null) return;
        start();
    }

    private void start() {
        next = new Reading(sources, page.mark());
        results.removeCallbacks(readOn);
        results.postOnAnimation(readOn);
    }

    private void stop() {
        results.removeCallbacks(readOn);
        results.removeCallbacks(attachMore);
        results.removeCallbacks(searchNow);
        waiting.clear();
    }

    private void readOn() {
        if (next == null) return;
        readPage();
        if (!next.left.isEmpty()) {
            results.postOnAnimation(readOn);
            return;
        }
        replace();
        if (!query.trim().isEmpty()) search();
    }

    private void readPage() {
        if (next.left.isEmpty()) return;
        Source source = next.left.remove(0);
        read(source.place, source.content, 0);
    }

    private void read(String place, SettingsPage.Content content, int depth) {
        LinearLayout scratch = new LinearLayout(page.activity);
        scratch.setOrientation(LinearLayout.VERTICAL);
        try {
            content.fill(page, scratch);
        } catch (RuntimeException failure) {
            android.util.Log.w("Tweakbox", "Could not read a settings page for search", failure);
            return;
        }
        String section = "";
        List<View> rows = new ArrayList<>();
        for (int i = 0; i < scratch.getChildCount(); i++) rows.add(scratch.getChildAt(i));
        for (View row : rows) {
            if (SettingsPage.isSection(row)) {
                section = SettingsPage.title(row);
                continue;
            }
            String where = section.isEmpty() ? place : place + " › " + section;
            next.entries.add(new Entry(where, where + " " + SettingsPage.searchText(row), row));
            SettingsPage.Content inner = SettingsPage.opens(row);
            if (inner != null && depth < 2) read(place + " › " + SettingsPage.title(row), inner, depth + 1);
        }
        scratch.removeAllViews();
    }

    /** Lays out the slots of a complete reading, all hidden, and lets go of the one before. */
    private void replace() {
        results.removeCallbacks(attachMore);
        waiting.clear();
        results.removeAllViews();
        String place = null;
        for (Entry entry : next.entries) {
            if (!entry.place.equals(place)) {
                place = entry.place;
                page.section(results, place);
                View title = results.getChildAt(results.getChildCount() - 1);
                title.setVisibility(View.GONE);
                next.sections.add(title);
            } else {
                next.sections.add(null);
            }
            results.addView(entry.slot, new LinearLayout.LayoutParams(-1, -2));
        }
        empty.setVisibility(View.GONE);
        results.addView(empty, new LinearLayout.LayoutParams(-1, -2));
        if (shown != null) page.release(shown.start, next.start);
        shown = next;
        next = null;
    }

    /** Shows the rows whose page, section, title or description contain every word typed, or the areas again. */
    private void search() {
        results.removeCallbacks(searchNow);
        results.removeCallbacks(attachMore);
        waiting.clear();
        String text = normalize(query.trim());
        boolean searching = !text.isEmpty();
        areas.setVisibility(searching ? View.GONE : View.VISIBLE);
        results.setVisibility(searching ? View.VISIBLE : View.GONE);
        if (!searching) return;
        if (shown == null) {
            // Typed before the pages were read: finish now, there is nothing to show yet.
            if (next == null) next = new Reading(sources, page.mark());
            results.removeCallbacks(readOn);
            while (!next.left.isEmpty()) readPage();
            replace();
        }
        String[] words = text.split("\\s+");
        View section = null;
        boolean any = false, sectionUsed = false;
        int drawn = 0;
        for (int i = 0; i < shown.entries.size(); i++) {
            Entry entry = shown.entries.get(i);
            View title = shown.sections.get(i);
            if (title != null) {
                show(section, sectionUsed);
                section = title;
                sectionUsed = false;
            }
            boolean match = entry.available() && matches(words, entry.words);
            show(entry.slot, match);
            if (!match) continue;
            any = sectionUsed = true;
            if (drawn++ < FIRST_ROWS) entry.attach();
            else if (entry.view.getParent() != entry.slot) waiting.add(entry);
            SettingsToggle.refresh(entry.view);
        }
        show(section, sectionUsed);
        show(empty, !any);
        if (!waiting.isEmpty()) results.postOnAnimation(attachMore);
    }

    private void attachMore() {
        for (int i = 0; i < ROWS_PER_FRAME && !waiting.isEmpty(); i++) waiting.remove(0).attach();
        if (!waiting.isEmpty()) results.postOnAnimation(attachMore);
    }

    private static void show(View view, boolean visible) {
        int value = visible ? View.VISIBLE : View.GONE;
        if (view != null && view.getVisibility() != value) view.setVisibility(value);
    }

    static String normalize(String text) { return text.toLowerCase(Locale.getDefault()); }

    /** @param text already normalized, as the words are */
    static boolean matches(String[] words, String text) {
        for (String word : words) if (!text.contains(word)) return false;
        return true;
    }
}
