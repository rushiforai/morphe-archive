package app.voidhack.extension.applemusic.lyrics;

import app.voidhack.extension.applemusic.diagnostics.PatchLog;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.StateListDrawable;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.text.Collator;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

import app.voidhack.extension.applemusic.library.MusicLibrary;
import app.voidhack.extension.applemusic.lyrics.LrclibModels.OverrideMode;
import app.voidhack.extension.applemusic.lyrics.LrclibModels.TrackOverride;
import app.voidhack.extension.applemusic.lyrics.LrclibModels.TrackQuery;

final class PredeterminedTrackPicker {
    private final Activity activity;
    private final LrclibUi.Page page;
    private final Executor executor;
    private final AtomicBoolean cancelled = new AtomicBoolean();
    private final TracksAdapter adapter = new TracksAdapter();
    private final List<TrackQuery> recent = new ArrayList<>();
    private final List<TrackQuery> shown = new ArrayList<>();
    private final Map<String, TrackQuery> selected = new LinkedHashMap<>();
    private final TrackQuery current = LrclibController.getCurrentTrackQuery(null);
    private final TextView libraryTab, recentTab, count, select, toggle, footer;
    private final EditText search;
    private final FrameLayout body;
    private final ListView list;
    private final NumberFormat numbers;
    private List<TrackQuery> library = new ArrayList<>();
    private Map<String, TrackOverride> overrides;
    private boolean libraryActive = true, multi, loading, modified;
    private String filter = "";

    PredeterminedTrackPicker(Activity activity, Executor executor, Runnable onChanged) {
        this.activity = activity;
        this.executor = executor;
        page = new LrclibUi.Page(activity, label("add_track"));
        numbers = NumberFormat.getIntegerInstance(activity.getResources().getConfiguration().getLocales().get(0));
        overrides = LrclibPrefs.loadAllOverrides(activity);
        Set<String> seen = new HashSet<>();
        if (current != null && !current.title.isEmpty()) {
            recent.add(current);
            seen.add(current.assignmentKey);
        }
        for (TrackQuery q : LrclibPrefs.listRecentTracks(activity)) {
            if (!q.title.isEmpty() && seen.add(q.assignmentKey)) recent.add(q);
        }

        LinearLayout header = new LinearLayout(activity);
        header.setPadding(dp(20), dp(12), dp(20), 0);
        header.setOrientation(LinearLayout.VERTICAL);
        page.root.addView(header);
        LinearLayout tabs = new LinearLayout(activity);
        tabs.setPadding(dp(3), dp(3), dp(3), dp(3));
        tabs.setBackground(page.round(page.cardFill, 11));
        header.addView(tabs);
        libraryTab = tab(tabs, "library_tab", true);
        recentTab = tab(tabs, "recent_tracks", false);

        LinearLayout bar = new LinearLayout(activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackground(page.round(page.cardFill, 10));
        LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(-1, dp(44));
        barParams.topMargin = dp(12);
        header.addView(bar, barParams);
        ImageView icon = new ImageView(activity);
        icon.setImageResource(LrclibStrings.id(activity, "drawable", "ic_search_magnifyingglass"));
        icon.setImageTintList(ColorStateList.valueOf(page.secondary));
        icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        icon.setPadding(dp(9), dp(9), dp(5), dp(9));
        bar.addView(icon, new LinearLayout.LayoutParams(dp(39), dp(44)));
        search = page.input(label("filter_tracks"), "");
        search.setTextSize(17);
        search.setBackgroundColor(Color.TRANSPARENT);
        search.setPadding(0, 0, dp(4), 0);
        bar.addView(search, new LinearLayout.LayoutParams(0, dp(44), 1));
        TextView clear = page.text("×", 23, false, page.secondary);
        clear.setContentDescription(label("clear_filter"));
        clear.setGravity(Gravity.CENTER);
        clear.setBackground(page.ripple(null));
        clear.setOnClickListener(v -> search.setText(""));
        clear.setVisibility(View.GONE);
        bar.addView(clear, dp(44), dp(44));
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void afterTextChanged(Editable s) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter = s.toString().trim().toLowerCase(Locale.ROOT);
                clear.setVisibility(s.length() == 0 ? View.GONE : View.VISIBLE);
                render();
                list.setSelection(0);
            }
        });

        LinearLayout tools = new LinearLayout(activity);
        tools.setGravity(Gravity.CENTER_VERTICAL);
        tools.setMinimumHeight(dp(44));
        header.addView(tools);
        count = page.text("", 13, false, page.secondary);
        tools.addView(count, new LinearLayout.LayoutParams(0, -2, 1));
        select = action(tools, this::selectVisible);
        toggle = action(tools, () -> {
            multi = !multi;
            selected.clear();
            render();
        });

        body = new FrameLayout(activity);
        page.setBody(body);
        list = new ListView(activity);
        list.setDivider(new ColorDrawable(page.separator));
        list.setDividerHeight(1);
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, row, position, id) -> {
            TrackQuery q = shown.get(position);
            if (multi) {
                if (selected.remove(q.assignmentKey) == null) selected.put(q.assignmentKey, q);
                updateTools();
                adapter.notifyDataSetChanged();
            } else {
                page.hideKeyboard();
                LrclibUi.openPredeterminedTrackConfigPage(activity, q, this::updated);
            }
        });
        body.addView(list);
        footer = page.addFooterButton("", false, this::chooseSource);
        page.dialog.setOnDismissListener(dialog -> {
            cancelled.set(true);
            if (modified) onChanged.run();
        });
        load();
    }

    private int dp(int value) { return page.dp(value); }
    private String label(String key, Object... args) { return LrclibStrings.text(activity, key, args); }

    private TextView tab(LinearLayout tabs, String key, boolean library) {
        TextView tab = page.text(label(key), 15, true, page.primary);
        tab.setGravity(Gravity.CENTER);
        tab.setOnClickListener(v -> switchTab(library));
        tabs.addView(tab, new LinearLayout.LayoutParams(0, dp(36), 1));
        return tab;
    }

    private void switchTab(boolean toLibrary) {
        if (libraryActive == toLibrary) return;
        libraryActive = toLibrary;
        multi = false;
        selected.clear();
        render();
        list.setSelection(0);
    }

    private TextView action(LinearLayout row, Runnable click) {
        TextView text = page.text("", 14, true, page.accent);
        text.setPadding(dp(8), 0, 0, 0);
        text.setGravity(Gravity.CENTER);
        text.setMinHeight(dp(44));
        text.setBackground(page.ripple(null));
        text.setOnClickListener(v -> click.run());
        row.addView(text);
        return text;
    }

    private void load() {
        loading = true;
        render();
        Locale locale = activity.getResources().getConfiguration().getLocales().get(0);
        executor.execute(() -> {
            List<TrackQuery> tracks = new ArrayList<>();
            try {
                Set<String> seen = new HashSet<>();
                for (Object item : MusicLibrary.readSongs(cancelled)) {
                    if (cancelled.get()) return;
                    TrackQuery q = PlaybackTrackReader.readLibrarySong(item);
                    if (q != null && !q.title.isEmpty() && seen.add(q.assignmentKey)) tracks.add(q);
                }
                Collator collator = Collator.getInstance(locale);
                tracks.sort(Comparator.comparing((TrackQuery q) -> q.title, collator)
                        .thenComparing(q -> q.artist, collator));
            } catch (Exception | LinkageError e) {
                if (cancelled.get()) return;
                PatchLog.w("AppleMusicLrclib", "Could not read the local music library", e);
                tracks.clear();
            }
            activity.runOnUiThread(() -> {
                if (cancelled.get()) return;
                library = tracks;
                loading = false;
                render();
            });
        });
    }

    private void render() {
        libraryTab.setSelected(libraryActive);
        recentTab.setSelected(!libraryActive);
        libraryTab.setBackground(page.ripple(libraryActive ? page.round(page.background, 8) : null));
        recentTab.setBackground(page.ripple(libraryActive ? null : page.round(page.background, 8)));
        shown.clear();
        for (TrackQuery q : libraryActive ? library : recent) {
            if (TrackPickerModel.matches(q, filter)) shown.add(q);
        }
        adapter.notifyDataSetChanged();
        updateTools();
        if (body.getChildCount() > 1) body.removeViewAt(1);
        list.setVisibility(shown.isEmpty() ? View.GONE : View.VISIBLE);
        if (!shown.isEmpty()) return;
        if (libraryActive && loading) {
            body.addView(page.loadingBlock(label("library_loading")),
                    new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER));
            return;
        }
        LinearLayout empty = new LinearLayout(activity);
        empty.setOrientation(LinearLayout.VERTICAL);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(dp(24), 0, dp(24), 0);
        boolean unavailable = libraryActive && library.isEmpty();
        empty.addView(page.emptyMessage(label(unavailable ? "library_empty"
                : (recent.isEmpty() && !libraryActive ? "recent_empty" : "no_tracks_found"))));
        if (unavailable) {
            action(empty, this::load).setText(label("library_retry"));
            action(empty, () -> switchTab(false)).setText(label("recent_tracks"));
        }
        body.addView(empty, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER));
    }

    private boolean allVisibleSelected() {
        if (shown.isEmpty()) return false;
        for (TrackQuery q : shown) if (!selected.containsKey(q.assignmentKey)) return false;
        return true;
    }

    private void selectVisible() {
        boolean clear = allVisibleSelected();
        for (TrackQuery q : shown) {
            if (clear) selected.remove(q.assignmentKey);
            else selected.put(q.assignmentKey, q);
        }
        updateTools();
        adapter.notifyDataSetChanged();
    }

    private void updateTools() {
        int total = libraryActive ? library.size() : recent.size();
        count.setText(libraryActive && loading ? "" : (filter.isEmpty()
                ? label(total == 1 ? "picker_one_song" : "picker_song_count", numbers.format(total))
                : label("picker_filtered_count", numbers.format(shown.size()), numbers.format(total))));
        boolean automatic = LyricsFeatures.lrclib() || (LyricsFeatures.localLyrics() && LrclibPrefs.hasLocalFolder(activity));
        toggle.setVisibility(libraryActive && automatic && !library.isEmpty() ? View.VISIBLE : View.GONE);
        toggle.setText(label(multi ? "picker_cancel" : "picker_multiple"));
        select.setVisibility(multi ? View.VISIBLE : View.GONE);
        if (multi) select.setText(label(allVisibleSelected() ? "picker_clear" : "picker_select_all"));
        ((View) footer.getParent()).setVisibility(multi ? View.VISIBLE : View.GONE);
        footer.setEnabled(!selected.isEmpty());
        footer.setAlpha(selected.isEmpty() ? 0.45f : 1f);
        footer.setText(label(selected.size() == 1 ? "picker_add_one" : "picker_add", numbers.format(selected.size())));
    }

    private void chooseSource() {
        boolean folder = LyricsFeatures.localLyrics() && LrclibPrefs.hasLocalFolder(activity);
        if (folder && LyricsFeatures.lrclib()) {
            new AlertDialog.Builder(activity).setTitle(label("picker_source"))
                    .setItems(new String[]{label("auto_external"), label("override_lrclib_auto")},
                            (dialog, which) -> save(which == 0 ? OverrideMode.FORCE_EXTERNAL_AUTO : OverrideMode.FORCE_LRCLIB_AUTO))
                    .show();
        } else if (folder || LyricsFeatures.lrclib()) {
            save(folder ? OverrideMode.FORCE_EXTERNAL_AUTO : OverrideMode.FORCE_LRCLIB_AUTO);
        }
    }

    private void save(OverrideMode mode) {
        Set<String> changed = LrclibPrefs.saveAutomaticTracks(activity, new ArrayList<>(selected.values()), mode);
        LrclibController.onTrackAssignmentsChanged(activity, changed);
        selected.clear();
        multi = false;
        updated();
    }

    private void updated() {
        modified = true;
        overrides = LrclibPrefs.loadAllOverrides(activity);
        render();
    }

    private final class TracksAdapter extends BaseAdapter {
        public int getCount() { return shown.size(); }
        public TrackQuery getItem(int position) { return shown.get(position); }
        public long getItemId(int position) { return position; }

        public View getView(int position, View recycled, ViewGroup parent) {
            TrackRow row = recycled == null ? new TrackRow() : (TrackRow) recycled;
            TrackQuery q = getItem(position);
            row.title.setText(q.title);
            String detail = q.artist.isEmpty() ? q.album : q.album.isEmpty() ? q.artist : q.artist + " · " + q.album;
            row.detail.setText(detail);
            row.detail.setVisibility(detail.isEmpty() ? View.GONE : View.VISIBLE);
            row.nowPlaying.setVisibility(!libraryActive && q == current ? View.VISIBLE : View.GONE);
            row.badge.setVisibility(LrclibPrefs.isPredeterminedOverride(LrclibMatcher.findOverride(overrides, q))
                    ? View.VISIBLE : View.GONE);
            row.check.setVisibility(multi ? View.VISIBLE : View.GONE);
            row.check.setChecked(selected.containsKey(q.assignmentKey));
            row.chevron.setVisibility(multi ? View.GONE : View.VISIBLE);
            return row;
        }
    }

    private final class TrackRow extends LinearLayout {
        final TextView title, detail, nowPlaying, badge, chevron;
        final CheckBox check;
        TrackRow() {
            super(activity);
            setGravity(Gravity.CENTER_VERTICAL);
            setPadding(dp(20), dp(12), dp(20), dp(12));
            setBackground(page.ripple(null));
            check = new CheckBox(activity);
            int on = LrclibStrings.id(activity, "drawable", "ic_checked_checkbox");
            int off = LrclibStrings.id(activity, "drawable", "ic_unchecked_checkbox");
            if (on != 0 && off != 0) {
                Drawable checked = activity.getDrawable(on).mutate();
                Drawable unchecked = activity.getDrawable(off).mutate();
                StateListDrawable states = new StateListDrawable();
                states.addState(new int[]{android.R.attr.state_checked}, checked);
                states.addState(new int[]{}, unchecked);
                check.setButtonDrawable(states);
            }
            check.setButtonTintList(new ColorStateList(
                    new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                    new int[]{page.accent, page.secondary}));
            check.setClickable(false);
            check.setFocusable(false);
            check.setBackground(null);
            addView(check, dp(40), -2);
            LinearLayout names = new LinearLayout(activity);
            names.setOrientation(VERTICAL);
            title = singleLine("", 16, true, page.primary);
            detail = singleLine("", 13, false, page.secondary);
            detail.setPadding(0, dp(3), 0, 0);
            names.addView(title);
            names.addView(detail);
            addView(names, new LayoutParams(0, -2, 1));
            nowPlaying = singleLine(label("currently_playing"), 11, true, page.secondary);
            nowPlaying.setPadding(dp(8), dp(3), dp(8), dp(3));
            nowPlaying.setBackground(page.round(page.cardFill, 9));
            LayoutParams nowParams = new LayoutParams(-2, -2);
            nowParams.setMarginStart(dp(8));
            addView(nowPlaying, nowParams);
            badge = singleLine(label("already_set"), 12, true, page.accent);
            badge.setPadding(dp(8), dp(3), dp(8), dp(3));
            badge.setBackground(page.round((page.accent & 0x00ffffff) | 0x22000000, 9));
            LayoutParams badgeParams = new LayoutParams(-2, -2);
            badgeParams.setMarginStart(dp(8));
            addView(badge, badgeParams);
            chevron = page.text("›", 23, false, page.secondary);
            chevron.setPadding(dp(10), 0, 0, 0);
            addView(chevron);
        }

        private TextView singleLine(String label, int size, boolean bold, int color) {
            TextView text = page.text(label, size, bold, color);
            text.setSingleLine();
            text.setEllipsize(TextUtils.TruncateAt.END);
            return text;
        }
    }
}
