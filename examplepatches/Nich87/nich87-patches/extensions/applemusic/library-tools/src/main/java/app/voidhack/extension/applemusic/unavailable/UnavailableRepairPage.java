package app.voidhack.extension.applemusic.unavailable;

import app.voidhack.extension.applemusic.shared.LibraryArtwork;
import app.voidhack.extension.applemusic.shared.LibraryStrings;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.LruCache;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import app.voidhack.extension.applemusic.appearance.MaterialYouAccent;
import app.voidhack.extension.applemusic.shared.DialogBack;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.LongSupplier;

final class UnavailableRepairPage {
    private static final LruCache<String, Bitmap> ARTWORK_CACHE = new LruCache<>(64);
    private static final ExecutorService ARTWORK_EXECUTOR = Executors.newFixedThreadPool(3, runnable -> {
        Thread thread = new Thread(runnable, "voidhack-unavail-art");
        thread.setDaemon(true);
        return thread;
    });
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private final Activity activity;
    private final Dialog dialog;
    private final LinearLayout root;
    private final int background, primary, secondary, accent, fill, separator;
    private final Typeface regular, semibold;
    private TextView progress;
    private boolean busy;
    private volatile boolean dismissed;

    UnavailableRepairPage(Activity activity, String title, boolean previewBack, Runnable back) {
        this.activity = activity;
        background = color("background_color");
        primary = color("label_color");
        secondary = color("secondary_label_color");
        accent = color("key_color");
        fill = color("tertiary_fill_color");
        separator = color("separator_color");
        regular = activity.getResources().getFont(id("font", "regular"));
        semibold = activity.getResources().getFont(id("font", "semibold"));
        dialog = new Dialog(activity, id("style", "AppTheme.FullScreenDialog"));
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(background);
        root.setForceDarkAllowed(false);
        root.setFocusableInTouchMode(true);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            android.graphics.Insets safe = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            return insets;
        });

        FrameLayout toolbar = new FrameLayout(activity);
        TextView heading = text(title, 17, true, primary);
        heading.setGravity(Gravity.CENTER);
        heading.setSingleLine(true);
        heading.setEllipsize(TextUtils.TruncateAt.END);
        FrameLayout.LayoutParams headingParams = new FrameLayout.LayoutParams(-1, -1);
        headingParams.setMargins(dp(56), 0, dp(56), 0);
        toolbar.addView(heading, headingParams);

        ImageButton close = new ImageButton(activity);
        close.setImageResource(id("drawable", "sf_chevron_backward_monochrome_medium_medium"));
        close.setImageTintList(ColorStateList.valueOf(accent));
        close.setBackground(ripple(null));
        close.setContentDescription(label("back"));
        close.setOnClickListener(view -> DialogBack.close(dialog, back));
        toolbar.addView(close, new FrameLayout.LayoutParams(dp(52), -1, Gravity.START));
        root.addView(toolbar, new LinearLayout.LayoutParams(-1, dp(52)));
        root.addView(line(), new LinearLayout.LayoutParams(-1, 1));

        dialog.setContentView(root);
        dialog.setOnCancelListener(d -> back.run());
        Window window = dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(background));
        window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_INSET_DECOR);
        window.setDecorFitsSystemWindows(false);
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(background);
        if (previewBack) DialogBack.prepare(dialog);
        dialog.show();
        window.setLayout(-1, -1);
        if (previewBack) DialogBack.attach(dialog, root, () -> !busy);
        boolean light = Color.luminance(background) > 0.5;
        window.getInsetsController().setSystemBarsAppearance(light
                        ? WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS : 0,
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
        root.requestApplyInsets();
    }

    void message(String message, String actionLabel, Runnable action) {
        messageBody(message, null);
        footer(actionLabel, true, action);
    }

    void result(String message, Runnable rescan, Runnable resume, Runnable saveLog) {
        messageBody(message, saveLog);
        if (resume == null) footer(label("rescan"), true, rescan);
        else footer(label("resume"), true, resume, label("rescan"), rescan);
    }

    private void messageBody(String message, Runnable saveLog) {
        ScrollView scroll = new ScrollView(activity);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        TextView body = text(message, 16, false, primary);
        body.setTextIsSelectable(true);
        body.setPadding(dp(24), dp(24), dp(24), dp(24));
        body.setLineSpacing(dp(5), 1);
        content.addView(body);
        if (saveLog != null) content.addView(textAction("save_log", saveLog));
        scroll.addView(content);
        body(scroll);
    }

    private TextView textAction(String name, Runnable callback) {
        TextView button = action(label(name), false);
        button.setTextSize(15);
        button.setOnClickListener(view -> {
            hideKeyboard();
            callback.run();
        });
        return button;
    }

    void progress(String message, Runnable stop) {
        busy = true;
        dialog.setCancelable(false);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        content.setPadding(dp(32), 0, dp(32), 0);
        ProgressBar spinner = new ProgressBar(activity);
        spinner.setIndeterminateTintList(ColorStateList.valueOf(accent));
        content.addView(spinner, new LinearLayout.LayoutParams(dp(28), dp(28)));
        spinner.setVisibility(View.INVISIBLE);
        root.postDelayed(() -> { if (spinner.isAttachedToWindow()) spinner.setVisibility(View.VISIBLE); }, 1000);
        progress = text(message, 17, false, primary);
        progress.setGravity(Gravity.CENTER);
        progress.setPadding(0, dp(20), 0, 0);
        content.addView(progress, new LinearLayout.LayoutParams(-1, -2));
        body(content);
        TextView cancel = footer(label("stop"), true, stop);
        cancel.setOnClickListener(view -> { cancel.setEnabled(false); cancel.setAlpha(0.5f); stop.run(); });
    }

    void setProgress(String value) { if (progress != null) progress.setText(value); }

    void candidates(UnavailableModels.ScanResult scan,
                    Set<Long> selected,
                    Map<Long, String> chosenOptionIds,
                    String query,
                    boolean hideUnmatched,
                    UnavailablePreviewPlayer previewPlayer,
                    Consumer<String> queryChanged,
                    Consumer<Boolean> hideUnmatchedChanged,
                    Runnable resume, Runnable rescan, Runnable saveLog, LongSupplier cooldown,
                    Runnable proceed) {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(dp(20), dp(12), dp(20), 0);

        LinearLayout searchRow = new LinearLayout(activity);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        searchRow.setBackground(round(fill, 10));
        ImageButton searchIcon = new ImageButton(activity);
        searchIcon.setImageResource(id("drawable", "ic_search_magnifyingglass"));
        searchIcon.setImageTintList(ColorStateList.valueOf(secondary));
        searchIcon.setBackgroundColor(Color.TRANSPARENT);
        searchIcon.setClickable(false);
        searchIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        searchRow.addView(searchIcon, new LinearLayout.LayoutParams(dp(40), dp(44)));
        EditText search = new EditText(activity);
        search.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        search.setTypeface(regular);
        search.setTextSize(15);
        search.setTextColor(primary);
        search.setHintTextColor(secondary);
        search.setSingleLine(true);
        search.setBackgroundColor(Color.TRANSPARENT);
        search.setPadding(0, 0, dp(12), 0);
        search.setHint(label("filter_hint"));
        search.setContentDescription(label("filter"));
        search.setText(query);
        searchRow.addView(search, new LinearLayout.LayoutParams(0, dp(44), 1));
        header.addView(searchRow, new LinearLayout.LayoutParams(-1, -2));

        Switch unmatchedToggle = new Switch(activity);
        unmatchedToggle.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        unmatchedToggle.setText(label("hide_unmatched"));
        unmatchedToggle.setTextColor(primary);
        unmatchedToggle.setTextSize(15);
        unmatchedToggle.setTypeface(regular);
        unmatchedToggle.setChecked(hideUnmatched);
        unmatchedToggle.setThumbTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{accent, color("system_gray")}));
        header.addView(unmatchedToggle, new LinearLayout.LayoutParams(-1, dp(46)));

        LinearLayout tools = new LinearLayout(activity);
        tools.setGravity(Gravity.CENTER_VERTICAL);
        TextView count = text("", 13, false, secondary);
        count.setMaxLines(2);
        tools.addView(count, new LinearLayout.LayoutParams(0, -2, 1));
        TextView all = action("", false);
        all.setTextSize(15);
        tools.addView(all, new LinearLayout.LayoutParams(-2, dp(44)));
        header.addView(tools);
        root.addView(header, new LinearLayout.LayoutParams(-1, -2));

        FrameLayout container = new FrameLayout(activity);
        ListView list = new ListView(activity);
        list.setDivider(new ColorDrawable(separator));
        list.setDividerHeight(1);
        list.setClipToPadding(false);
        list.setPadding(dp(16), 0, dp(16), 0);
        list.setSelector(ripple(null));
        list.setScrollBarStyle(View.SCROLLBARS_OUTSIDE_OVERLAY);

        if (scan.pendingCount > 0) {
            LinearLayout banner = new LinearLayout(activity);
            banner.setOrientation(LinearLayout.VERTICAL);
            banner.setBackground(round(fill, 10));
            banner.setPadding(dp(12), dp(10), dp(12), 0);
            boolean limited = scan.pauseReason == UnavailableModels.PauseReason.RATE_LIMITED;
            banner.addView(text(label(limited ? "paused_limited" : "paused_stopped"), 15, true, primary));
            banner.addView(text(label("paused_counts", scan.matchedCount, scan.unmatchedCount, scan.pendingCount),
                    14, false, secondary));
            if (cooldown.getAsLong() > 0) {
                TextView delay = text("", 14, false, secondary);
                banner.addView(delay);
                updateCooldown(delay, cooldown);
            }
            LinearLayout actions = new LinearLayout(activity);
            actions.addView(textAction("rescan", rescan), new LinearLayout.LayoutParams(0, -2, 1));
            if (saveLog != null) {
                actions.addView(textAction("save_log", saveLog), new LinearLayout.LayoutParams(0, -2, 1));
            }
            banner.addView(actions);
            list.addHeaderView(banner, null, false);
        }

        String emptyText = scan.unavailableCount() == 0
                ? label("all_playable", scan.totalLibrarySongs)
                : label("no_matches");
        TextView empty = text(emptyText, 16, false, secondary);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(dp(24), dp(24), dp(24), dp(24));
        container.addView(list, new FrameLayout.LayoutParams(-1, -1));
        container.addView(empty, new FrameLayout.LayoutParams(-1, -1));
        body(container);

        TextView repair = footer(label("selected", selected.size()), !selected.isEmpty(), proceed,
                scan.pendingCount > 0 ? label("resume") : null, resume);
        CandidateRows adapter = new CandidateRows(scan, selected, chosenOptionIds, previewPlayer);
        if (previewPlayer != null) {
            previewPlayer.setListener(() -> { if (!dismissed) adapter.notifyDataSetChanged(); });
        }
        Runnable update = () -> {
            count.setText(label("shown_count", adapter.getCount(), scan.unavailableCount(), scan.totalLibrarySongs));
            int selectableShown = adapter.selectableCount();
            all.setText(label(adapter.allSelectableSelected() ? "clear_selection" : "select_all"));
            all.setEnabled(selectableShown > 0);
            all.setAlpha(selectableShown > 0 ? 1f : 0.45f);
            repair.setText(label("selected", selected.size()));
            repair.setEnabled(!selected.isEmpty());
            repair.setAlpha(selected.isEmpty() ? 0.45f : 1f);
            empty.setVisibility(adapter.getCount() == 0 && scan.pendingCount == 0 ? View.VISIBLE : View.GONE);
        };
        adapter.changed = update;
        adapter.filter(query, hideUnmatched);
        list.setAdapter(adapter);

        all.setOnClickListener(view -> {
            boolean clear = adapter.allSelectableSelected();
            for (UnavailableModels.Candidate item : adapter.shown) {
                if (!item.hasOptions()) continue;
                if (clear) selected.remove(item.track.persistentId);
                else selected.add(item.track.persistentId);
            }
            adapter.notifyDataSetChanged();
            update.run();
        });
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                queryChanged.accept(s.toString());
                adapter.filter(s.toString(), unmatchedToggle.isChecked());
                update.run();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        unmatchedToggle.setOnCheckedChangeListener((button, checked) -> {
            hideUnmatchedChanged.accept(checked);
            adapter.filter(search.getText().toString(), checked);
            update.run();
        });
        update.run();
        root.requestFocus();
    }

    private void updateCooldown(TextView delay, LongSupplier cooldown) {
        if (dismissed) return;
        long ms = cooldown.getAsLong();
        if (ms <= 0) {
            delay.setVisibility(View.GONE);
            return;
        }
        delay.setText(label("cooldown", 1 + (ms - 1) / 1000));
        delay.postDelayed(() -> updateCooldown(delay, cooldown), 1000);
    }

    void review(List<UnavailableModels.Selection> selections,
                boolean removeOriginals,
                UnavailablePreviewPlayer previewPlayer,
                Consumer<Boolean> removeOriginalsChanged,
                Runnable repair) {
        ScrollView scroll = new ScrollView(activity);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(16), dp(20), dp(24));

        Set<Long> uniquePlaylists = new LinkedHashSet<>();
        int favorites = 0;
        for (UnavailableModels.Selection sel : selections) {
            if (sel.track.isFavorited()) favorites++;
            for (UnavailableModels.PlaylistRef ref : sel.track.editablePlaylists) {
                uniquePlaylists.add(ref.persistentId);
            }
        }
        TextView summary = text(label("confirm_summary", selections.size(), uniquePlaylists.size(), favorites),
                15, false, secondary);
        summary.setLineSpacing(dp(3), 1);
        summary.setPadding(0, 0, 0, dp(16));
        content.addView(summary);

        LinearLayout optionBox = new LinearLayout(activity);
        optionBox.setOrientation(LinearLayout.VERTICAL);
        optionBox.setBackground(round(fill, 12));
        optionBox.setPadding(dp(14), dp(10), dp(14), dp(12));
        Switch removeSwitch = new Switch(activity);
        removeSwitch.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        removeSwitch.setText(label("remove_originals_title"));
        removeSwitch.setTextColor(primary);
        removeSwitch.setTextSize(15);
        removeSwitch.setTypeface(semibold);
        removeSwitch.setChecked(removeOriginals);
        removeSwitch.setThumbTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{accent, color("system_gray")}));
        removeSwitch.setOnCheckedChangeListener((button, checked) -> removeOriginalsChanged.accept(checked));
        optionBox.addView(removeSwitch, new LinearLayout.LayoutParams(-1, -2));

        TextView removeNote = text(label("remove_originals_note"), 13, false, secondary);
        removeNote.setLineSpacing(dp(2), 1);
        removeNote.setPadding(0, dp(8), 0, 0);
        optionBox.addView(removeNote);
        LinearLayout.LayoutParams optionParams = new LinearLayout.LayoutParams(-1, -2);
        optionParams.setMargins(0, 0, 0, dp(18));
        content.addView(optionBox, optionParams);

        List<Runnable> previewBinders = new ArrayList<>();
        for (UnavailableModels.Selection sel : selections) {
            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(0, dp(12), 0, dp(12));

            LinearLayout top = new LinearLayout(activity);
            top.setGravity(Gravity.CENTER_VERTICAL);

            // Side-by-side artwork diff: original -> replacement
            ImageView origArt = artworkView(42);
            loadTrackArtwork(origArt, sel.track, 160);
            origArt.setAlpha(0.75f);
            top.addView(origArt, new LinearLayout.LayoutParams(dp(42), dp(42)));

            TextView artArrow = text("→", 14, true, secondary);
            artArrow.setPadding(dp(6), 0, dp(6), 0);
            top.addView(artArrow, new LinearLayout.LayoutParams(-2, -2));

            ImageView newArt = artworkView(42);
            loadArtwork(newArt, sel.replacement.thumbnailUrl(160));
            LinearLayout.LayoutParams newArtParams = new LinearLayout.LayoutParams(dp(42), dp(42));
            newArtParams.setMargins(0, 0, dp(12), 0);
            top.addView(newArt, newArtParams);

            LinearLayout headerText = new LinearLayout(activity);
            headerText.setOrientation(LinearLayout.VERTICAL);
            TextView title = text(sel.track.title, 16, true, primary);
            title.setMaxLines(2);
            title.setEllipsize(TextUtils.TruncateAt.END);
            headerText.addView(title);
            TextView artist = text(sel.replacement.artist.isEmpty() ? sel.track.artist : sel.replacement.artist,
                    14, false, secondary);
            artist.setSingleLine(true);
            artist.setEllipsize(TextUtils.TruncateAt.END);
            artist.setPadding(0, dp(2), 0, 0);
            headerText.addView(artist);
            top.addView(headerText, new LinearLayout.LayoutParams(0, -2, 1));

            if (previewPlayer != null && sel.replacement.hasPreview()) {
                ImageButton playBtn = buildPreviewIconButton(previewPlayer, sel.replacement);
                previewBinders.add(() -> bindPreviewIconButton(playBtn, previewPlayer, sel.replacement));
                LinearLayout.LayoutParams playParams = new LinearLayout.LayoutParams(dp(40), dp(40));
                playParams.setMargins(dp(6), 0, 0, 0);
                top.addView(playBtn, playParams);
            }
            card.addView(top);

            String beforeAlbum = sel.track.album.isEmpty() ? label("blank") : sel.track.album;
            String afterAlbum = formatAlbumWithYear(sel.replacement);
            TextView albumDiff = text(beforeAlbum + "\n→ " + afterAlbum, 14, false, primary);
            albumDiff.setLineSpacing(dp(2), 1);
            albumDiff.setPadding(0, dp(8), 0, 0);
            card.addView(albumDiff);

            String durationInfo = UnavailableModels.formatDurationComparison(
                    sel.track.durationSeconds, sel.replacement.durationMs);
            StringBuilder metaLine = new StringBuilder();
            metaLine.append(sourceBadgeLabel(sel.replacement.source)).append(" · ").append(durationInfo);
            if (sel.replacement.alreadyInLibrary) {
                metaLine.append(" · ").append(label("pill_in_library"));
            }
            if (sel.track.isFavorited()) {
                metaLine.append(" · ").append(label("pill_favorite"));
            }
            TextView meta = text(metaLine.toString(), 13, false, secondary);
            meta.setPadding(0, dp(4), 0, 0);
            card.addView(meta);

            if (!sel.track.editablePlaylists.isEmpty()) {
                TextView plLine = text(label("playlist_replace_line", formatPlaylistNames(sel.track.editablePlaylists)),
                        13, false, accent);
                plLine.setPadding(0, dp(4), 0, 0);
                card.addView(plLine);
            }

            content.addView(card);
            content.addView(line(), new LinearLayout.LayoutParams(-1, 1));
        }
        if (previewPlayer != null) {
            previewPlayer.setListener(() -> {
                if (!dismissed) for (Runnable binder : previewBinders) binder.run();
            });
        }
        scroll.addView(content);
        body(scroll);
        footer(label("repair"), true, repair);
    }

    private final class CandidateRows extends BaseAdapter {
        private final UnavailableModels.ScanResult scan;
        private final Set<Long> selected;
        private final Map<Long, String> chosenOptionIds;
        private final UnavailablePreviewPlayer previewPlayer;
        private final Set<Long> expanded = new HashSet<>();
        final List<UnavailableModels.Candidate> shown = new ArrayList<>();
        Runnable changed = () -> {};

        CandidateRows(UnavailableModels.ScanResult scan,
                      Set<Long> selected,
                      Map<Long, String> chosenOptionIds,
                      UnavailablePreviewPlayer previewPlayer) {
            this.scan = scan;
            this.selected = selected;
            this.chosenOptionIds = chosenOptionIds;
            this.previewPlayer = previewPlayer;
        }

        void filter(String query, boolean hideUnmatched) {
            shown.clear();
            String normalized = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
            for (UnavailableModels.Candidate item : scan.candidates) {
                if (hideUnmatched && !item.hasOptions()) continue;
                if (normalized.isEmpty() || item.searchText().toLowerCase(Locale.ROOT).contains(normalized)) {
                    shown.add(item);
                }
            }
            notifyDataSetChanged();
        }

        int selectableCount() {
            int total = 0;
            for (UnavailableModels.Candidate item : shown) {
                if (item.hasOptions()) total++;
            }
            return total;
        }

        boolean allSelectableSelected() {
            int total = 0;
            for (UnavailableModels.Candidate item : shown) {
                if (!item.hasOptions()) continue;
                total++;
                if (!selected.contains(item.track.persistentId)) return false;
            }
            return total > 0;
        }

        @Override public int getCount() { return shown.size(); }
        @Override public Object getItem(int position) { return shown.get(position); }
        @Override public long getItemId(int position) { return shown.get(position).track.persistentId; }

        @Override public View getView(int position, View recycled, ViewGroup parent) {
            UnavailableModels.Candidate item = shown.get(position);
            UnavailableModels.ReplacementOption active = item.selectedOption(chosenOptionIds.get(item.track.persistentId));
            boolean isExpanded = expanded.contains(item.track.persistentId);

            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(0, dp(12), 0, dp(12));

            LinearLayout entry = new LinearLayout(activity);
            entry.setGravity(Gravity.CENTER_VERTICAL);

            CheckBox check = new CheckBox(activity);
            StateListDrawable box = new StateListDrawable();
            Drawable on = activity.getDrawable(id("drawable", "ic_checked_checkbox")).mutate();
            Drawable off = activity.getDrawable(id("drawable", "ic_unchecked_checkbox")).mutate();
            on.setTint(accent);
            off.setTint(secondary);
            box.addState(new int[]{android.R.attr.state_checked}, on);
            box.addState(new int[]{}, off);
            check.setButtonDrawable(box);
            check.setButtonTintList(null);
            check.setEnabled(item.hasOptions());
            check.setAlpha(item.hasOptions() ? 1f : 0.3f);
            check.setChecked(item.hasOptions() && selected.contains(item.track.persistentId));
            check.setContentDescription(label("select_song", item.track.title));
            check.setOnCheckedChangeListener((button, checked) -> {
                if (!item.hasOptions()) return;
                if (checked) selected.add(item.track.persistentId);
                else selected.remove(item.track.persistentId);
                changed.run();
            });
            entry.addView(check, new LinearLayout.LayoutParams(dp(40), dp(48)));

            ImageView artwork = artworkView(48);
            if (active != null) loadArtwork(artwork, active.thumbnailUrl(160));
            else loadTrackArtwork(artwork, item.track, 160);
            LinearLayout.LayoutParams artParams = new LinearLayout.LayoutParams(dp(48), dp(48));
            artParams.setMargins(0, 0, dp(12), 0);
            entry.addView(artwork, artParams);

            LinearLayout names = new LinearLayout(activity);
            names.setOrientation(LinearLayout.VERTICAL);
            TextView title = text(item.track.title.isEmpty() ? label("blank") : item.track.title, 16, true, primary);
            title.setMaxLines(2);
            title.setEllipsize(TextUtils.TruncateAt.END);
            names.addView(title);

            String subtitleText = item.track.artist;
            if (!item.track.album.isEmpty()) {
                subtitleText = subtitleText.isEmpty() ? item.track.album : subtitleText + " · " + item.track.album;
            }
            TextView subtitle = text(subtitleText, 13, false, secondary);
            subtitle.setSingleLine(true);
            subtitle.setEllipsize(TextUtils.TruncateAt.END);
            subtitle.setPadding(0, dp(2), 0, 0);
            names.addView(subtitle);

            names.setClickable(true);
            names.setOnClickListener(view -> toggleExpand(item.track.persistentId));
            entry.addView(names, new LinearLayout.LayoutParams(0, -2, 1));

            if (previewPlayer != null && active != null && active.hasPreview()) {
                ImageButton playBtn = buildPreviewIconButton(previewPlayer, active);
                entry.addView(playBtn, new LinearLayout.LayoutParams(dp(40), dp(48)));
            }

            ImageButton details = new ImageButton(activity);
            details.setImageResource(id("drawable", "ic_actionsheet_chevron_down"));
            details.setImageTintList(ColorStateList.valueOf(secondary));
            details.setRotation(isExpanded ? 180 : 0);
            details.setBackground(ripple(null));
            details.setContentDescription(label(isExpanded ? "hide_details" : "show_details"));
            details.setOnClickListener(view -> toggleExpand(item.track.persistentId));
            entry.addView(details, new LinearLayout.LayoutParams(dp(40), dp(48)));
            row.addView(entry);

            // Replacement preview & pills bar
            LinearLayout previewRow = new LinearLayout(activity);
            previewRow.setOrientation(LinearLayout.VERTICAL);
            previewRow.setPadding(dp(40), dp(6), dp(8), 0);
            previewRow.setClickable(true);
            previewRow.setOnClickListener(view -> toggleExpand(item.track.persistentId));

            if (active != null) {
                TextView arrow = text("→ " + formatAlbumWithYear(active), 14, false, primary);
                arrow.setMaxLines(2);
                arrow.setEllipsize(TextUtils.TruncateAt.END);
                previewRow.addView(arrow);

                LinearLayout pills = new LinearLayout(activity);
                pills.setOrientation(LinearLayout.HORIZONTAL);
                pills.setGravity(Gravity.CENTER_VERTICAL);
                pills.setPadding(0, dp(5), 0, 0);
                addPill(pills, sourceBadgeLabel(active.source), badgeBg(active.source), badgeFg(active.source));
                if (active.alreadyInLibrary) {
                    addPill(pills, label("pill_in_library"), fill, primary);
                }
                if (!item.track.editablePlaylists.isEmpty()) {
                    addPill(pills, label("pill_playlists", item.track.editablePlaylists.size()), fill, secondary);
                }
                if (item.track.isFavorited()) {
                    addPill(pills, "★ " + label("pill_favorite"), fill, accent);
                }
                if (item.options.size() > 1) {
                    addPill(pills, label("pill_more_albums", item.options.size() - 1), fill, accent);
                }
                previewRow.addView(pills);
            } else {
                TextView none = text(label(item.pending ? "pending" : "no_replacement"), 13, false, secondary);
                previewRow.addView(none);
            }
            row.addView(previewRow);

            if (isExpanded) {
                row.addView(buildComparisonBox(item, active));
            }
            return row;
        }

        private void toggleExpand(long persistentId) {
            if (!expanded.remove(persistentId)) expanded.add(persistentId);
            notifyDataSetChanged();
        }

        private View buildComparisonBox(UnavailableModels.Candidate item, UnavailableModels.ReplacementOption active) {
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setBackground(round(fill, 10));
            box.setPadding(dp(12), dp(12), dp(12), dp(12));
            LinearLayout.LayoutParams boxParams = new LinearLayout.LayoutParams(-1, -2);
            boxParams.setMargins(dp(40), dp(10), dp(4), 0);
            box.setLayoutParams(boxParams);

            // Side-by-side Artwork Diff Strip (Current -> Replacement) + Preview CTA
            if (active != null) {
                LinearLayout artCompare = new LinearLayout(activity);
                artCompare.setOrientation(LinearLayout.HORIZONTAL);
                artCompare.setGravity(Gravity.CENTER_VERTICAL);
                artCompare.setPadding(0, 0, 0, dp(10));

                LinearLayout leftCol = new LinearLayout(activity);
                leftCol.setOrientation(LinearLayout.VERTICAL);
                leftCol.setGravity(Gravity.CENTER_HORIZONTAL);
                ImageView curArt = artworkView(68);
                loadTrackArtwork(curArt, item.track, 200);
                curArt.setAlpha(0.75f);
                leftCol.addView(curArt, new LinearLayout.LayoutParams(dp(68), dp(68)));
                TextView curCap = text(label("artwork_current"), 11, false, secondary);
                curCap.setPadding(0, dp(4), 0, 0);
                leftCol.addView(curCap);
                artCompare.addView(leftCol);

                TextView arrow = text("→", 18, true, secondary);
                arrow.setPadding(dp(12), 0, dp(12), dp(14));
                artCompare.addView(arrow);

                LinearLayout rightCol = new LinearLayout(activity);
                rightCol.setOrientation(LinearLayout.VERTICAL);
                rightCol.setGravity(Gravity.CENTER_HORIZONTAL);
                ImageView newArt = artworkView(68);
                loadArtwork(newArt, active.thumbnailUrl(200));
                rightCol.addView(newArt, new LinearLayout.LayoutParams(dp(68), dp(68)));
                TextView newCap = text(label("artwork_replacement"), 11, true, accent);
                newCap.setPadding(0, dp(4), 0, 0);
                rightCol.addView(newCap);
                artCompare.addView(rightCol);

                if (previewPlayer != null && active.hasPreview()) {
                    LinearLayout spacer = new LinearLayout(activity);
                    artCompare.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1));
                    TextView previewPill = buildPreviewTextPill(previewPlayer, active);
                    artCompare.addView(previewPill, new LinearLayout.LayoutParams(-2, dp(36)));
                }
                box.addView(artCompare);

                View topDiv = line();
                LinearLayout.LayoutParams topDivParams = new LinearLayout.LayoutParams(-1, 1);
                topDivParams.setMargins(0, 0, 0, dp(10));
                box.addView(topDiv, topDivParams);
            }

            // Section 1: Current (unavailable)
            TextView currentHeading = text(label("section_current"), 13, true, secondary);
            box.addView(currentHeading);
            addDetailRow(box, label("field_title"), item.track.title);
            addDetailRow(box, label("field_artist"), item.track.artist);
            addDetailRow(box, label("field_album"), item.track.album);
            addDetailRow(box, label("field_duration"), UnavailableModels.formatDuration(item.track.durationSeconds));
            addDetailRow(box, label("field_scope"), formatScope(item.track));
            if (!item.track.editablePlaylists.isEmpty()) {
                addDetailRow(box, label("field_playlists"), formatPlaylistNames(item.track.editablePlaylists));
            }
            if (!item.track.nonEditablePlaylists.isEmpty()) {
                addDetailRow(box, label("field_readonly_playlists"), String.join(", ", item.track.nonEditablePlaylists));
            }
            if (!item.track.catalogId.isEmpty()) {
                addDetailRow(box, label("field_ids"), item.track.catalogId);
            }

            // Section 2: Replacement (playable)
            if (active != null) {
                View divider = line();
                LinearLayout.LayoutParams divParams = new LinearLayout.LayoutParams(-1, 1);
                divParams.setMargins(0, dp(10), 0, dp(10));
                box.addView(divider, divParams);

                TextView replHeading = text(label("section_replacement"), 13, true, accent);
                box.addView(replHeading);
                TextView explain = text(sourceExplainLabel(active.source), 12, false, secondary);
                explain.setPadding(0, dp(2), 0, dp(4));
                box.addView(explain);

                addDetailRow(box, label("field_title"), active.title);
                addDetailRow(box, label("field_artist"), active.artist);
                addDetailRow(box, label("field_album"), formatAlbumWithYear(active));
                addDetailRow(box, label("field_duration"),
                        UnavailableModels.formatDurationComparison(item.track.durationSeconds, active.durationMs));
                addDetailRow(box, label("field_library_status"),
                        label(active.alreadyInLibrary ? "status_reuse_existing" : "status_add_new"));
                String idAndIsrc = active.isrc.isEmpty() ? active.catalogId : active.catalogId + " · " + active.isrc;
                addDetailRow(box, label("field_ids"), idAndIsrc);
            }

            // Interactive album edition switcher with per-edition audio preview
            if (item.options.size() > 1) {
                View divider = line();
                LinearLayout.LayoutParams divParams = new LinearLayout.LayoutParams(-1, 1);
                divParams.setMargins(0, dp(10), 0, dp(10));
                box.addView(divider, divParams);

                TextView pickerHeading = text(label("switch_album_heading", item.options.size()), 13, true, primary);
                pickerHeading.setPadding(0, 0, 0, dp(8));
                box.addView(pickerHeading);

                for (UnavailableModels.ReplacementOption option : item.options) {
                    boolean isSelected = active != null && option.catalogId.equals(active.catalogId);
                    LinearLayout optRow = new LinearLayout(activity);
                    optRow.setOrientation(LinearLayout.HORIZONTAL);
                    optRow.setGravity(Gravity.CENTER_VERTICAL);
                    optRow.setPadding(dp(8), dp(8), dp(6), dp(8));
                    GradientDrawable bg = round(background, 8);
                    if (isSelected) {
                        bg.setStroke(dp(1), accent);
                    }
                    optRow.setBackground(ripple(bg));
                    optRow.setClickable(true);
                    optRow.setOnClickListener(view -> {
                        chosenOptionIds.put(item.track.persistentId, option.catalogId);
                        notifyDataSetChanged();
                    });

                    ImageView optArt = artworkView(40);
                    loadArtwork(optArt, option.thumbnailUrl(160));
                    LinearLayout.LayoutParams optArtParams = new LinearLayout.LayoutParams(dp(40), dp(40));
                    optArtParams.setMargins(0, 0, dp(10), 0);
                    optRow.addView(optArt, optArtParams);

                    LinearLayout optInfo = new LinearLayout(activity);
                    optInfo.setOrientation(LinearLayout.VERTICAL);
                    TextView optAlbum = text(formatAlbumWithYear(option), 14, isSelected, primary);
                    optAlbum.setMaxLines(2);
                    optAlbum.setEllipsize(TextUtils.TruncateAt.END);
                    optInfo.addView(optAlbum);

                    StringBuilder sub = new StringBuilder(sourceBadgeLabel(option.source));
                    if (!option.artist.isEmpty()) sub.append(" · ").append(option.artist);
                    if (option.durationMs > 0L) sub.append(" · ").append(UnavailableModels.formatDuration(option.durationSeconds()));
                    if (option.alreadyInLibrary) sub.append(" · ").append(label("pill_in_library"));
                    TextView optSub = text(sub.toString(), 12, false, secondary);
                    optSub.setSingleLine(true);
                    optSub.setEllipsize(TextUtils.TruncateAt.END);
                    optSub.setPadding(0, dp(2), 0, 0);
                    optInfo.addView(optSub);
                    optRow.addView(optInfo, new LinearLayout.LayoutParams(0, -2, 1));

                    if (previewPlayer != null && option.hasPreview()) {
                        ImageButton optPlay = buildPreviewIconButton(previewPlayer, option);
                        LinearLayout.LayoutParams pParams = new LinearLayout.LayoutParams(dp(36), dp(36));
                        pParams.setMargins(dp(4), 0, 0, 0);
                        optRow.addView(optPlay, pParams);
                    }

                    if (isSelected) {
                        ImageView checkIcon = new ImageView(activity);
                        checkIcon.setImageResource(id("drawable", "ic_checkmark"));
                        checkIcon.setImageTintList(ColorStateList.valueOf(accent));
                        LinearLayout.LayoutParams ckParams = new LinearLayout.LayoutParams(dp(18), dp(18));
                        ckParams.setMargins(dp(4), 0, dp(2), 0);
                        optRow.addView(checkIcon, ckParams);
                    }

                    LinearLayout.LayoutParams optParams = new LinearLayout.LayoutParams(-1, -2);
                    optParams.setMargins(0, 0, 0, dp(6));
                    box.addView(optRow, optParams);
                }
            }

            return box;
        }
    }

    private ImageButton buildPreviewIconButton(UnavailablePreviewPlayer previewPlayer, UnavailableModels.ReplacementOption option) {
        ImageButton button = new ImageButton(activity);
        button.setBackground(ripple(null));
        button.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int pad = dp(8);
        button.setPadding(pad, pad, pad, pad);
        bindPreviewIconButton(button, previewPlayer, option);
        button.setOnClickListener(view -> previewPlayer.toggle(option.catalogId, option.previewUrl));
        return button;
    }

    private void bindPreviewIconButton(ImageButton button,
                                       UnavailablePreviewPlayer previewPlayer,
                                       UnavailableModels.ReplacementOption option) {
        boolean active = previewPlayer.isActive(option.catalogId);
        int iconId = active
                ? optionalId("drawable", "appwidget_pill_pause")
                : optionalId("drawable", "appwidget_pill_play");
        if (iconId == 0) iconId = optionalId("drawable", "actionsheet_play");
        if (iconId != 0) button.setImageResource(iconId);
        button.setImageTintList(ColorStateList.valueOf(active ? accent : secondary));
        button.setAlpha(previewPlayer.isLoading(option.catalogId) ? 0.55f : 1f);
        button.setContentDescription(label(active ? "preview_stop" : "preview_play"));
    }

    private TextView buildPreviewTextPill(UnavailablePreviewPlayer previewPlayer, UnavailableModels.ReplacementOption option) {
        boolean active = previewPlayer.isActive(option.catalogId);
        boolean loading = previewPlayer.isLoading(option.catalogId);
        String caption = loading ? label("preview_loading")
                : (active ? "■ " + label("preview_stop") : "▶ " + label("preview_play"));
        TextView pill = text(caption, 13, true, active ? MaterialYouAccent.foregroundOnAccent(activity, accent) : accent);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding(dp(12), 0, dp(12), 0);
        pill.setBackground(ripple(round(active ? accent : ((accent & 0x00ffffff) | 0x22000000), 18)));
        pill.setClickable(true);
        pill.setFocusable(true);
        pill.setOnClickListener(view -> previewPlayer.toggle(option.catalogId, option.previewUrl));
        return pill;
    }

    private void addDetailRow(LinearLayout container, String key, String value) {
        String display = (value == null || value.isEmpty()) ? label("blank") : value;
        TextView line = text(key + ": " + display, 13, false, primary);
        line.setTextIsSelectable(true);
        line.setPadding(0, dp(4), 0, 0);
        line.setLineSpacing(dp(2), 1);
        container.addView(line);
    }

    private void addPill(LinearLayout row, String textValue, int bgColor, int fgColor) {
        TextView pill = text(textValue, 11, true, fgColor);
        pill.setPadding(dp(7), dp(3), dp(7), dp(3));
        pill.setBackground(round(bgColor, 6));
        pill.setSingleLine(true);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
        params.setMargins(0, 0, dp(6), 0);
        row.addView(pill, params);
    }

    private int badgeBg(UnavailableModels.MatchSource source) {
        switch (source) {
            case EQUIVALENT: return (accent & 0x00ffffff) | 0x24000000;
            case ISRC: return (primary & 0x00ffffff) | 0x16000000;
            default: return fill;
        }
    }

    private int badgeFg(UnavailableModels.MatchSource source) {
        switch (source) {
            case EQUIVALENT: return accent;
            case ISRC: return primary;
            default: return secondary;
        }
    }

    private String sourceBadgeLabel(UnavailableModels.MatchSource source) {
        switch (source) {
            case EQUIVALENT: return label("badge_equivalent");
            case ISRC: return label("badge_isrc");
            default: return label("badge_search");
        }
    }

    private String sourceExplainLabel(UnavailableModels.MatchSource source) {
        switch (source) {
            case EQUIVALENT: return label("explain_equivalent");
            case ISRC: return label("explain_isrc");
            default: return label("explain_search");
        }
    }

    private String formatScope(UnavailableModels.UnavailableTrack track) {
        if (track.inLibrary && !track.editablePlaylists.isEmpty()) {
            return label("scope_library_and_playlists", track.editablePlaylists.size());
        }
        if (track.inLibrary) return label("scope_library");
        return label("scope_playlists_only", track.editablePlaylists.size());
    }

    private String formatAlbumWithYear(UnavailableModels.ReplacementOption option) {
        String album = option.album.isEmpty() ? label("blank") : option.album;
        String year = option.releaseYear();
        return year.isEmpty() ? album : album + " (" + year + ")";
    }

    private static String formatPlaylistNames(List<UnavailableModels.PlaylistRef> refs) {
        List<String> names = new ArrayList<>(refs.size());
        for (UnavailableModels.PlaylistRef ref : refs) {
            if (!ref.title.isEmpty()) names.add(ref.title);
        }
        return String.join(", ", names);
    }

    private ImageView artworkView(int sizeDp) {
        ImageView view = new ImageView(activity);
        view.setScaleType(ImageView.ScaleType.CENTER_CROP);
        view.setBackground(round(fill, 6));
        view.setClipToOutline(true);
        final int radiusPx = dp(6);
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View v, Outline outline) {
                outline.setRoundRect(0, 0, v.getWidth(), v.getHeight(), radiusPx);
            }
        });
        return view;
    }

    private void loadTrackArtwork(ImageView view, UnavailableModels.UnavailableTrack track, int sizePx) {
        String contentUri = track.contentArtworkUri(activity.getPackageName());
        String httpsUrl = track.thumbnailUrl(sizePx);
        String key = !contentUri.isEmpty() ? contentUri : httpsUrl;
        view.setTag(key);
        if (key == null || key.isEmpty()) {
            setPlaceholderArtwork(view);
            return;
        }
        Bitmap cached = ARTWORK_CACHE.get(key);
        if (cached != null) {
            applyArtworkBitmap(view, cached);
            return;
        }
        setPlaceholderArtwork(view);
        Context appContext = activity.getApplicationContext();
        ARTWORK_EXECUTOR.execute(() -> {
            if (dismissed) return;
            Bitmap bitmap = null;
            if (!contentUri.isEmpty()) {
                bitmap = LibraryArtwork.decodeContentArtwork(appContext, contentUri, sizePx);
            }
            if (bitmap == null && !httpsUrl.isEmpty() && UnavailableCatalog.isAllowedArtworkUrl(httpsUrl)) {
                bitmap = LibraryArtwork.downloadBitmap(httpsUrl);
            }
            if (bitmap == null) return;
            ARTWORK_CACHE.put(key, bitmap);
            Bitmap resolved = bitmap;
            MAIN.post(() -> {
                if (dismissed || !key.equals(view.getTag())) return;
                applyArtworkBitmap(view, resolved);
            });
        });
    }

    private void loadArtwork(ImageView view, String url) {
        view.setTag(url);
        if (url == null || url.isEmpty() || !UnavailableCatalog.isAllowedArtworkUrl(url)) {
            setPlaceholderArtwork(view);
            return;
        }
        Bitmap cached = ARTWORK_CACHE.get(url);
        if (cached != null) {
            applyArtworkBitmap(view, cached);
            return;
        }
        setPlaceholderArtwork(view);
        ARTWORK_EXECUTOR.execute(() -> {
            if (dismissed) return;
            Bitmap bitmap = LibraryArtwork.downloadBitmap(url);
            if (bitmap == null) return;
            ARTWORK_CACHE.put(url, bitmap);
            MAIN.post(() -> {
                if (dismissed || !url.equals(view.getTag())) return;
                applyArtworkBitmap(view, bitmap);
            });
        });
    }

    private void applyArtworkBitmap(ImageView view, Bitmap bitmap) {
        view.setPadding(0, 0, 0, 0);
        view.setImageTintList(null);
        view.setScaleType(ImageView.ScaleType.CENTER_CROP);
        view.setImageBitmap(bitmap);
    }

    private void setPlaceholderArtwork(ImageView view) {
        int pad = dp(12);
        view.setPadding(pad, pad, pad, pad);
        view.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int noteId = optionalId("drawable", "app_icon_music_note_cropped_tight");
        if (noteId != 0) {
            view.setImageResource(noteId);
            view.setImageTintList(ColorStateList.valueOf(secondary));
        } else {
            view.setImageDrawable(null);
        }
    }

    private void body(View body) { root.addView(body, new LinearLayout.LayoutParams(-1, 0, 1)); }

    private TextView footer(String label, boolean enabled, Runnable callback) {
        return footer(label, enabled, callback, null, null);
    }

    private TextView footer(String label, boolean enabled, Runnable callback,
                            String secondaryLabel, Runnable secondaryCallback) {
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.VERTICAL);
        footer.addView(line(), new LinearLayout.LayoutParams(-1, 1));
        if (secondaryLabel != null && secondaryCallback != null) {
            TextView secondaryBtn = action(secondaryLabel, false);
            secondaryBtn.setOnClickListener(view -> {
                hideKeyboard();
                secondaryCallback.run();
            });
            LinearLayout.LayoutParams secondaryParams = new LinearLayout.LayoutParams(-1, dp(44));
            secondaryParams.setMargins(dp(20), dp(8), dp(20), 0);
            footer.addView(secondaryBtn, secondaryParams);
        }
        TextView button = action(label, true);
        button.setEnabled(enabled);
        button.setAlpha(enabled ? 1f : 0.45f);
        button.setOnClickListener(view -> {
            hideKeyboard();
            callback.run();
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(50));
        params.setMargins(dp(20), secondaryLabel != null ? dp(8) : dp(12), dp(20), dp(12));
        footer.addView(button, params);
        root.addView(footer, new LinearLayout.LayoutParams(-1, -2));
        return button;
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null && root.getWindowToken() != null) {
            imm.hideSoftInputFromWindow(root.getWindowToken(), 0);
        }
    }

    private TextView action(String label, boolean filled) {
        TextView text = text(label, 17, true, filled ? MaterialYouAccent.foregroundOnAccent(activity, accent) : accent);
        text.setGravity(Gravity.CENTER);
        text.setPadding(dp(8), 0, dp(8), 0);
        text.setBackground(ripple(filled ? round(accent, 10) : null));
        text.setMinHeight(dp(44));
        text.setClickable(true);
        text.setFocusable(true);
        return text;
    }

    private TextView text(String value, int size, boolean bold, int color) {
        TextView text = new TextView(activity);
        text.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        text.setTypeface(bold ? semibold : regular);
        text.setIncludeFontPadding(false);
        return text;
    }

    private View line() { View view = new View(activity); view.setBackgroundColor(separator); return view; }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    private RippleDrawable ripple(Drawable content) {
        return new RippleDrawable(ColorStateList.valueOf((primary & 0x00ffffff) | 0x18000000),
                content, new ColorDrawable(Color.WHITE));
    }

    private int id(String type, String name) { return LibraryStrings.id(activity, type, name); }
    private int optionalId(String type, String name) {
        return activity.getResources().getIdentifier(name, type, activity.getPackageName());
    }
    private int color(String name) { return activity.getColor(id("color", name)); }
    private int dp(int value) { return Math.round(value * activity.getResources().getDisplayMetrics().density); }
    private String label(String name, Object... args) { return UnavailableStrings.text(activity, name, args); }

    void dismiss() {
        dismissed = true;
        dialog.dismiss();
    }
}
