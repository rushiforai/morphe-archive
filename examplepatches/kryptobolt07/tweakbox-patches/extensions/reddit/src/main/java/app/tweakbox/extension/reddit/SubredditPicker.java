package app.tweakbox.extension.reddit;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import static app.tweakbox.extension.reddit.ActivityFilters.str;
import static app.tweakbox.extension.reddit.ChatSearchUi.*;

/**
 * Picks several communities, authors or sites from the names a list holds, with their icons and a local search. What is
 * searched for can be chosen itself, for every name that contains it ({@link NamePart}).
 */
final class SubredditPicker extends BaseAdapter {
    private static final int FIRST_SCREEN = 10;
    private static final java.util.Set<String> warming = new java.util.HashSet<>();
    private final Activity host;

    // Glide shares the same size, transformation, memory cache and in-flight job with visible rows.
    static void prepare(List<String> names) {
        Activity a = FeedCalendar.activity();
        if (a == null || names.isEmpty()) return;
        a.runOnUiThread(() -> {
            if (a.isFinishing() || a.isDestroyed() || !ExtraFeatures.read(ExtraFeatures.FEED_FILTERS)
                    && !ExtraFeatures.read(ExtraFeatures.COMMENT_FILTERS)) return;
            int size = dp(a, 32);
            android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
            for (int i = 0; i < Math.min(FIRST_SCREEN, names.size()); i++) {
                String url = iconUrl(names.get(i));
                if (warming.size() >= FIRST_SCREEN) break;
                if (url.isEmpty() || !warming.add(url)) continue;
                NameIcon preview = new NameIcon(a);
                preview.setLayoutParams(new ViewGroup.LayoutParams(size, size));
                preview.bind(url, null);
                main.postDelayed(() -> {
                    warming.remove(url);
                    ChatPeople.cancelImage(preview);
                }, 5000);
            }
        });
    }

    /** What the picker lists: its title, search hint, "all" row, row label and row icon. */
    enum Kind {
        COMMUNITY("filter_community", "Subreddit", "filter_search_communities", "Search subreddits",
                "filter_everywhere", "All subreddits", "filter_no_communities", "No matching subreddits"),
        AUTHOR("filter_author", "Author", "filter_search_authors", "Search authors",
                "filter_any_author", "Anyone", "filter_no_authors", "No matching authors"),
        SITE("filter_site", "Link site", "filter_search_sites", "Search sites",
                "filter_any_site", "Any site", "filter_no_sites", "No matching sites");

        final String title, hint, all, empty;

        Kind(String titleKey, String title, String hintKey, String hint, String allKey, String all,
             String emptyKey, String empty) {
            this.title = str(titleKey, title);
            this.hint = str(hintKey, hint);
            this.all = str(allKey, all);
            this.empty = str(emptyKey, empty);
        }

        String label(String name) {
            if (NamePart.is(name)) return NamePart.label(name);
            switch (this) {
                case COMMUNITY: return ArchiveModel.prefixed(name);
                case AUTHOR: return "u/" + name;
                default: return name;
            }
        }
    }

    private final Kind kind;
    private final java.util.Set<String> picked;
    private final android.graphics.drawable.Drawable missing, everything, part;
    private List<String> visible;
    private boolean reset = true;

    private SubredditPicker(Activity host, Kind kind, java.util.Set<String> picked, List<String> names) {
        this.host = host;
        this.kind = kind;
        missing = kind == Kind.COMMUNITY ? NameIcon.community(host) : NameIcon.plain(host, "icon_link");
        everything = NameIcon.plain(host, "icon_all");
        part = NameIcon.plain(host, "icon_search");
        this.picked = picked;
        visible = names;
    }

    static List<String> match(List<String> names, String raw) {
        String term = NamePart.plain(raw).toLowerCase(Locale.ROOT);
        if (term.isEmpty()) return names;
        List<String> matches = new ArrayList<>();
        for (String name : names) if (name.toLowerCase(Locale.ROOT).contains(term)) matches.add(name);
        return matches;
    }

    /** Pure: the name written in the search field when it could be one and the list does not hold it, or null. */
    static String typedName(Kind kind, List<String> names, String raw) {
        String name = NamePart.plain(raw);
        if (!name.matches(kind == Kind.AUTHOR ? "[A-Za-z0-9_-]{3,20}" : "[A-Za-z0-9][A-Za-z0-9_]{1,20}")) return null;
        for (String known : names) if (known.equalsIgnoreCase(name)) return null;
        return name;
    }

    /** Pure: the rows for what is written: every name that contains it, the name itself, then the names it is in. */
    static List<String> rows(Kind kind, List<String> all, boolean typed, String raw) {
        List<String> matches = match(all, raw);
        if (matches == all) return all;
        List<String> rows = new ArrayList<>();
        String part = NamePart.of(raw), name = typed ? typedName(kind, all, raw) : null;
        if (part != null) rows.add(part);
        if (name != null) rows.add(name);
        for (String match : matches) if (!match.equals(part)) rows.add(match);
        return rows;
    }

    /** Several names at once. Apply hands back the whole choice; Cancel, Back or the scrim change nothing. */
    static void showMany(Kind kind, List<String> names, java.util.Set<String> active,
                         Consumer<java.util.Set<String>> apply) {
        showMany(kind, names, active, false, apply);
    }

    /** {@code typed}: a name written in full can be chosen too, listed or not. */
    static void showMany(Kind kind, List<String> names, java.util.Set<String> active, boolean typed,
                         Consumer<java.util.Set<String>> apply) {
        java.util.Set<String> picked = new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        picked.addAll(FeedFilter.sorted(active));
        java.util.Set<String> before = new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        before.addAll(picked);
        open(kind, names, picked, typed, chosen -> {
            if (!chosen.equals(before)) apply.accept(chosen);
        });
    }

    private static void open(Kind kind, List<String> names, java.util.Set<String> picked, boolean typed,
                             Consumer<java.util.Set<String>> done) {
        Activity a = FeedCalendar.activity();
        if (!FeedCalendar.available() || a == null) return;
        // Chosen names stay listed even when the list no longer holds them, so they can be cleared.
        List<String> all = new ArrayList<>(picked);
        for (String name : names) if (!picked.contains(name)) all.add(name);
        java.util.Collections.sort(all, String.CASE_INSENSITIVE_ORDER);
        SubredditPicker adapter = new SubredditPicker(a, kind, picked, all);
        Dialog dialog = new Dialog(a);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout body = new LinearLayout(a);
        body.setOrientation(LinearLayout.VERTICAL);
        int margin = dp(a, 16), fg = color(a, "rdt_body_text_color"), meta = color(a, "rdt_meta_text_color");
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(color(a, "rdt_body_color"));
        surface.setCornerRadii(new float[]{margin, margin, margin, margin, 0, 0, 0, 0});
        body.setBackground(surface);
        body.addView(header(a, dialog, kind.title), -1, -2);

        LinearLayout bar = new LinearLayout(a);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable field = new GradientDrawable();
        field.setColor(color(a, "rdt_field_color"));
        field.setCornerRadius(dp(a, 24));
        bar.setBackground(field);
        bar.setPaddingRelative(margin, 0, 0, 0);
        LinearLayout.LayoutParams bounds = new LinearLayout.LayoutParams(-1, dp(a, 48));
        bounds.setMargins(margin, margin * 3 / 4, margin, margin / 2);
        body.addView(bar, bounds);
        ImageView lens = new ImageView(a);
        lens.setImageResource(icon(a, "icon_search"));
        lens.setColorFilter(meta);
        bar.addView(lens, dp(a, 20), dp(a, 20));
        EditText input = new EditText(a);
        if (Diagnostics.RECORDING) Diagnostics.watch(input, "community.editor");
        input.setBackground(null);
        input.setSingleLine();
        input.setTextSize(16);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        input.setTextColor(fg);
        input.setHintTextColor(meta);
        input.setHint(kind.hint);
        input.setPaddingRelative(margin / 2, 0, margin / 2, 0);
        bar.addView(input, new LinearLayout.LayoutParams(0, -1, 1));
        ImageView clear = new ImageView(a);
        clear.setPadding(dp(a, 14), dp(a, 10), dp(a, 14), dp(a, 10));
        clear.setImageResource(icon(a, "icon_close"));
        clear.setContentDescription(str("filter_clear_search", "Clear search"));
        clear.setColorFilter(meta);
        clear.setVisibility(View.GONE);
        if (Diagnostics.RECORDING) Diagnostics.watch(clear, "community.clear");
        clear.setOnClickListener(v -> input.getText().clear());
        bar.addView(clear, dp(a, 48), -1);

        ListView list = new ListView(a);
        list.setDivider(null);
        list.setAdapter(adapter);
        body.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        TextView empty = text(a, "Body");
        empty.setTextColor(meta);
        empty.setGravity(Gravity.CENTER);
        empty.setText(kind.empty);
        body.addView(empty, -1, dp(a, 64));
        list.setEmptyView(empty);
        input.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            public void afterTextChanged(Editable s) {
                clear.setVisibility(s.length() == 0 ? View.GONE : View.VISIBLE);
                adapter.visible = rows(kind, all, typed, s.toString());
                adapter.reset = adapter.visible == all;
                adapter.notifyDataSetChanged();
                list.setSelection(0);
            }
        });
        if (Diagnostics.RECORDING) Diagnostics.delegated(list, "community.results");
        list.setOnItemClickListener((parent, view, pos, id) -> {
            String next = adapter.getItem(pos);
            if (next == null) picked.clear();
            else if (!picked.remove(next)) picked.add(next);
            if (next != null && !all.contains(next)) {
                all.add(next);
                java.util.Collections.sort(all, String.CASE_INSENSITIVE_ORDER);
            }
            adapter.notifyDataSetChanged();
        });
        body.addView(footer(a, dialog, () -> {
            java.util.Set<String> copy = new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
            copy.addAll(picked);
            done.accept(copy);
        }), -1, -2);
        dialog.setContentView(body);
        body.getViewTreeObserver().addOnGlobalLayoutListener(() -> aboveKeyboard(body));
        Window window = dialog.getWindow();
        window.setGravity(Gravity.BOTTOM);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        dialog.setOnDismissListener(closed -> adapter.close());
        dialog.show();
        if (kind == Kind.COMMUNITY) adapter.fill();
        window.setLayout(-1, a.getWindow().getDecorView().getHeight() * 2 / 3);
    }

    /** The sheet is taller than what the keyboard leaves, so its end, with Apply, moves up to stay in reach. */
    private static void aboveKeyboard(View body) {
        android.graphics.Rect seen = new android.graphics.Rect();
        body.getWindowVisibleDisplayFrame(seen);
        int[] at = new int[2];
        body.getLocationOnScreen(at);
        int hidden = seen.isEmpty() ? 0 : Math.max(0, at[1] + body.getHeight() - seen.bottom);
        if (hidden >= body.getHeight() / 8 || hidden == 0) {
            if (body.getPaddingBottom() != hidden) body.setPadding(0, 0, 0, hidden);
        }
    }

    /** The title, close button and line on top of Reddit's own filter sheets. */
    private static View header(Activity a, Dialog dialog, String name) {
        LinearLayout column = new LinearLayout(a);
        column.setOrientation(LinearLayout.VERTICAL);
        int margin = dp(a, 16);
        LinearLayout bar = new LinearLayout(a);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPaddingRelative(margin, margin, margin, margin);
        TextView title = text(a, "Body");
        title.setText(name);
        title.setTextSize(18);
        title.setTypeface(title.getTypeface(), android.graphics.Typeface.BOLD);
        title.setTextColor(color(a, "rdt_body_text_color"));
        bar.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        ImageView close = new ImageView(a);
        close.setImageResource(icon(a, "icon_close"));
        close.setColorFilter(color(a, "rdt_body_text_color"));
        close.setContentDescription(a.getString(android.R.string.cancel));
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(color(a, "rdt_field_color"));
        close.setBackground(circle);
        int inset = dp(a, 7);
        close.setPadding(inset, inset, inset, inset);
        close.setOnClickListener(v -> dialog.dismiss());
        bar.addView(close, dp(a, 32), dp(a, 32));
        column.addView(bar, -1, -2);
        View line = new View(a);
        line.setBackgroundColor(color(a, "rdt_field_color"));
        LinearLayout.LayoutParams bounds = new LinearLayout.LayoutParams(-1, dp(a, 1));
        bounds.setMargins(margin, 0, margin, 0);
        column.addView(line, bounds);
        return column;
    }

    /** Cancel and Apply, as the custom date sheet shows them. */
    private static View footer(Activity a, Dialog dialog, Runnable apply) {
        LinearLayout footer = new LinearLayout(a);
        footer.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
        footer.setPaddingRelative(dp(a, 16), dp(a, 10), dp(a, 16), dp(a, 18));
        TextView cancel = text(a, "Body.Small");
        cancel.setText(str("filter_cancel", "Cancel"));
        cancel.setTextColor(color(a, "rdt_meta_text_color"));
        cancel.setTypeface(cancel.getTypeface(), android.graphics.Typeface.BOLD);
        cancel.setGravity(Gravity.CENTER);
        cancel.setMinHeight(dp(a, 48));
        cancel.setPaddingRelative(dp(a, 16), 0, dp(a, 16), 0);
        cancel.setOnClickListener(v -> dialog.dismiss());
        footer.addView(cancel);
        TextView done = text(a, "Body.Small");
        done.setText(str("filter_apply", "Apply"));
        done.setTextColor(Color.WHITE);
        done.setTypeface(done.getTypeface(), android.graphics.Typeface.BOLD);
        done.setGravity(Gravity.CENTER);
        done.setPaddingRelative(dp(a, 24), 0, dp(a, 24), 0);
        GradientDrawable fill = new GradientDrawable();
        fill.setColor(accent(a));
        fill.setCornerRadius(dp(a, 21));
        done.setBackground(fill);
        done.setOnClickListener(v -> {
            dialog.dismiss();
            apply.run();
        });
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(-2, dp(a, 42));
        size.setMarginStart(dp(a, 8));
        footer.addView(done, size);
        return footer;
    }

    static String iconUrl(String name) {
        if (name == null) return "";
        JSONObject record = AuthorIcons.community(name);
        if (record == null) record = Archive.session().knownCommunity(name);
        if (record == null) return "";
        String url = ActivityCards.sanitizeRedditUrl(record.optString("community_icon"));
        return url.isEmpty() ? ActivityCards.sanitizeRedditUrl(record.optString("icon_img")) : url;
    }

    @Override public int getCount() { return visible.size() + (reset ? 1 : 0); }
    @Override public long getItemId(int position) { return position; }
    @Override public String getItem(int position) {
        return reset && position == 0 ? null : visible.get(position - (reset ? 1 : 0));
    }

    @Override public View getView(int position, View convert, ViewGroup parent) {
        LinearLayout row = (LinearLayout) convert;
        if (row == null) {
            row = new LinearLayout(host);
            row.setGravity(Gravity.CENTER_VERTICAL);
            int pad = dp(host, 16), size = dp(host, 32);
            row.setPadding(pad, 0, pad, 0);
            row.setMinimumHeight(dp(host, 52));
            if (kind == Kind.AUTHOR) {
                // Reddit's comment avatars: a Snoovatar rises out of its circle, so its slot is taller than the circle.
                row.setPadding(dp(host, 12), dp(host, 1), pad, dp(host, 1));
                pad = dp(host, 12);
                row.addView(ChatPeople.createAvatarView(host), dp(host, 40), dp(host, 50));
            } else {
                row.addView(new NameIcon(host), size, size);
            }
            TextView label = text(host, "Body");
            label.setTextSize(16);
            label.setTextColor(color(host, "rdt_body_text_color"));
            label.setPaddingRelative(pad, 0, 0, 0);
            row.addView(label, new LinearLayout.LayoutParams(0, -2, 1));
            ImageView tick = new ImageView(host);
            tick.setImageResource(icon(host, "icon_checkmark"));
            row.addView(tick, -2, -2);
        }
        String name = getItem(position);
        bindPicture(row.getChildAt(0), name);
        ((TextView) row.getChildAt(1)).setText(name == null ? kind.all : kind.label(name));
        row.setSelected(name == null ? picked.isEmpty() : picked.contains(name));
        // A name a chosen part takes in is on as well, though not by its own tick.
        boolean covered = name != null && !NamePart.is(name) && NamePart.covers(picked, name);
        ImageView tick = (ImageView) row.getChildAt(2);
        tick.setColorFilter(color(host, row.isSelected() ? "rdt_body_text_color" : "rdt_meta_text_color"));
        tick.setAlpha(row.isSelected() ? 1f : .5f);
        tick.setVisibility(row.isSelected() || covered ? View.VISIBLE : View.INVISIBLE);
        if (Diagnostics.RECORDING) Diagnostics.delegated(row, "community.row");
        return row;
    }

    private void bindPicture(View view, String name) {
        if (kind != Kind.AUTHOR) {
            boolean plain = name == null || kind == Kind.SITE || NamePart.is(name);
            ((NameIcon) view).bind(plain ? "" : iconUrl(name),
                    name == null ? everything : NamePart.is(name) ? part : missing);
            return;
        }
        // Anyone, or everyone a part takes in: the same picture of several people.
        boolean several = name == null || NamePart.is(name);
        // An author not asked about yet keeps the plain silhouette until Reddit answers.
        boolean known = !several && AuthorIcons.asked(name);
        String url = known ? ArchiveModel.avatar(name, AuthorIcons.current()) : "";
        if (!several && !known && unasked.add(name)) fill();
        Object bound = several ? "all" : url;
        if (bound.equals(view.getTag())) return;
        view.setTag(bound);
        ChatPeople.bindAvatar((ChatAvatarView) view, null, url, several);
    }

    /** Rows on screen whose author Reddit has not been asked about. */
    private final java.util.Set<String> unasked = new java.util.LinkedHashSet<>();
    private final android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable lookup = this::look;
    private boolean closed;

    /** Collects the rows of one scroll into one lookup. */
    private void fill() {
        main.removeCallbacks(lookup);
        main.postDelayed(lookup, 80);
    }

    private void look() {
        if (closed) return;
        List<String> names = new ArrayList<>(unasked);
        unasked.clear();
        AuthorIcons.load(names, () -> main.post(() -> {
            if (!closed) notifyDataSetChanged();
        }));
    }

    private void close() {
        closed = true;
        main.removeCallbacks(lookup);
    }
}
