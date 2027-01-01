package app.voidhack.extension.applemusic.smartplaylist;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.LruCache;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistCollage.Song;
import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistIcon.Symbol;

final class SmartPlaylistCollagePicker extends SmartPlaylistPage {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private final Context app = activity.getApplicationContext();
    private final ExecutorService images = Executors.newFixedThreadPool(3);
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final AtomicBoolean closed = new AtomicBoolean();
    private final LruCache<String, Bitmap> cache = new LruCache<>(6 * 1024 * 1024) {
        @Override protected int sizeOf(String key, Bitmap bitmap) { return bitmap.getByteCount(); }
    };
    private final Map<String, Set<ImageView>> pending = new HashMap<>();
    private final Set<String> missing = new HashSet<>();
    private final SmartPlaylist rule;
    private final Runnable changed;
    private final SmartPlaylistCollage selection = new SmartPlaylistCollage();
    private final ImageView[] tiles = new ImageView[4];
    private final TextView[] numbers = new TextView[4];
    private final TextView auto = text(label("cover_collage_auto"), 14, true, ui.link);
    private final TextView apply = text(label("cover_apply"), 16, true, Color.WHITE);
    private final TextView message = text("", 15, false, ui.secondary);
    private final EditText search = new EditText(activity);
    private final ListView list = new ListView(activity);
    private final Rows rows = new Rows();
    private final TextView playlist, library;
    private final View check;
    private List<Song> playlistSongs, librarySongs, visible = Collections.emptyList();
    private AtomicBoolean cancelled = new AtomicBoolean();
    private boolean all, applying, failed;

    static void show(Activity activity, SmartPlaylist rule, Runnable changed) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        new SmartPlaylistCollagePicker(activity, rule, changed);
    }

    private SmartPlaylistCollagePicker(Activity activity, SmartPlaylist rule, Runnable changed) {
        super(activity, "cover_collage_title");
        this.rule = rule;
        this.changed = changed;
        new SmartPlaylistDialog(activity, dialog, null, this::dispose);
        check = coverToolbar("cover_collage_title", this::apply);

        var screen = activity.getResources().getConfiguration();
        boolean wide = screen.screenWidthDp >= 600 && screen.screenWidthDp > screen.screenHeightDp;
        LinearLayout body = ui.group(!wide);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.setPadding(dp(16), 0, dp(16), 0);
        root.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout preview = ui.group(true);
        preview.setGravity(Gravity.CENTER);
        int edge = dp(Math.min(232, Math.max(112, screen.screenHeightDp / (wide ? 3 : 5))));
        body.addView(preview, new LinearLayout.LayoutParams(wide ? edge + dp(32) : -1, wide ? -1 : -2));
        grid(preview, edge);
        auto.setGravity(Gravity.CENTER);
        auto.setBackground(ui.button(ui.card, 20, 0));
        auto.setPadding(dp(18), 0, dp(18), 0);
        auto.setOnClickListener(v -> {
            if (applying) return;
            selection.autoPick(visible);
            refresh();
        });
        LinearLayout.LayoutParams pill = new LinearLayout.LayoutParams(-2, dp(38));
        pill.setMargins(0, dp(10), 0, dp(12));
        preview.addView(auto, pill);

        LinearLayout browser = ui.group(true);
        body.addView(browser, wide ? new LinearLayout.LayoutParams(0, -1, 1)
                : new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout track = segments(browser, false);
        playlist = segment(track, "cover_collage_playlist", null, () -> source(false));
        library = segment(track, "cover_collage_library", null, () -> source(true));
        search.setSingleLine();
        search.setHint(label("cover_collage_search"));
        search.setTextColor(ui.primary);
        search.setHintTextColor(ui.secondary);
        search.setTextSize(15);
        search.setBackground(ui.shape(ui.card, 12, 0));
        search.setPadding(dp(12), 0, dp(12), 0);
        search.setCompoundDrawablesRelative(new SmartPlaylistIcon(Symbol.SEARCH, ui.secondary, dp(18)), null, null, null);
        search.setCompoundDrawablePadding(dp(8));
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { filter(); }
        });
        LinearLayout.LayoutParams field = new LinearLayout.LayoutParams(-1, dp(42));
        field.setMargins(0, dp(10), 0, dp(6));
        browser.addView(search, field);
        message.setGravity(Gravity.CENTER);
        browser.addView(message, new LinearLayout.LayoutParams(-1, 0, 1));
        list.setDivider(null);
        list.setEmptyView(message);
        list.setAdapter(rows);
        list.setOnItemClickListener((parent, view, position, id) -> {
            if (applying) return;
            selection.toggle(visible.get(position));
            refresh();
        });
        browser.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        apply.setGravity(Gravity.CENTER);
        apply.setBackground(ui.button(ui.accent, 24, 0));
        apply.setOnClickListener(v -> apply());
        LinearLayout.LayoutParams button = new LinearLayout.LayoutParams(-1, dp(48));
        button.setMargins(dp(16), dp(8), dp(16), dp(12));
        root.addView(apply, button);
        root.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            int available = b - t - v.getPaddingTop() - v.getPaddingBottom();
            preview.setVisibility(available < (wide ? dp(140) : dp(352)) + edge ? View.GONE : View.VISIBLE);
        });
        refresh();
        source(false);
    }

    private void grid(LinearLayout parent, int edge) {
        LinearLayout grid = ui.group(true);
        grid.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        grid.setBackground(ui.shape(ui.card, 16, 0));
        grid.setClipToOutline(true);
        grid.setElevation(dp(3));
        parent.addView(grid, new LinearLayout.LayoutParams(edge, edge));
        for (int row = 0; row < 2; row++) {
            LinearLayout line = ui.group(false);
            grid.addView(line, new LinearLayout.LayoutParams(-1, 0, 1));
            for (int col = 0; col < 2; col++) {
                int i = row * 2 + col;
                FrameLayout tile = new FrameLayout(activity);
                tiles[i] = new ImageView(activity);
                tile.addView(tiles[i]);
                numbers[i] = text("+  " + (i + 1), 18, true, ui.secondary);
                numbers[i].setGravity(Gravity.CENTER);
                numbers[i].setBackgroundColor((row == col) ? ui.card : ui.rim);
                tile.addView(numbers[i], new FrameLayout.LayoutParams(-1, -1));
                tile.setForeground(ui.button(Color.TRANSPARENT, 0, 0));
                tile.setFocusable(true);
                tile.setOnClickListener(v -> {
                    if (applying) return;
                    selection.tapSlot(i);
                    refresh();
                });
                line.addView(tile, new LinearLayout.LayoutParams(0, -1, 1));
            }
        }
    }

    private void source(boolean fromLibrary) {
        failed = false;
        all = fromLibrary;
        select(playlist, !all, true);
        select(library, all, true);
        cancelled.set(true);
        filter();
        if ((all ? librarySongs : playlistSongs) != null) return;
        AtomicBoolean stop = cancelled = new AtomicBoolean();
        worker.execute(() -> {
            if (stop.get()) return;
            try {
                List<Song> songs = SmartPlaylistCollageRenderer.songs(app, fromLibrary ? null : rule, stop);
                MAIN.post(() -> {
                    if (!active() || stop.get()) return;
                    if (fromLibrary) librarySongs = songs;
                    else playlistSongs = songs;
                    filter();
                });
            } catch (IOException | ReflectiveOperationException | RuntimeException | LinkageError error) {
                MAIN.post(() -> {
                    if (active() && !stop.get()) {
                        failed = true;
                        message.setText(label("failed"));
                    }
                });
            }
        });
    }

    private void filter() {
        List<Song> songs = all ? librarySongs : playlistSongs;
        String query = search.getText().toString().trim().toLowerCase(Locale.ROOT);
        if (songs == null) visible = Collections.emptyList();
        else if (query.isEmpty()) visible = songs;
        else {
            visible = new ArrayList<>();
            for (Song song : songs) if (song.search.contains(query)) visible.add(song);
        }
        message.setText(label(failed ? "failed" : songs == null ? "loading" : "cover_collage_empty"));
        auto.setEnabled(!visible.isEmpty());
        auto.setAlpha(visible.isEmpty() ? .45f : 1);
        rows.notifyDataSetChanged();
        list.setSelection(0);
    }

    private void refresh() {
        for (int i = 0; i < 4; i++) {
            Song song = selection.at(i);
            numbers[i].setVisibility(song == null ? View.VISIBLE : View.GONE);
            View tile = (View) tiles[i].getParent();
            tile.setContentDescription(song == null ? label("cover_collage_add", i + 1)
                    : label("cover_collage_remove", song.title, i + 1));
            if (song != null) bind(tiles[i], song);
            else {
                tiles[i].setTag(null);
                tiles[i].setImageDrawable(null);
            }
        }
        boolean enabled = !applying && !selection.selected().isEmpty();
        for (View v : new View[]{check, apply}) {
            v.setEnabled(enabled);
            v.setAlpha(enabled ? 1 : .45f);
        }
        apply.setTextColor(Color.WHITE);
        apply.setText(label(applying ? "saving" : "cover_apply"));
        rows.notifyDataSetChanged();
    }

    private void bind(ImageView view, Song song) {
        String key = song.key;
        view.setTag(key);
        Bitmap cached = cache.get(key);
        if (cached != null) {
            show(view, cached);
            return;
        }
        ui.placeholder(view, dp(46));
        if (missing.contains(key) || closed.get()) return;
        Set<ImageView> targets = pending.computeIfAbsent(key, ignored -> new HashSet<>());
        if (!targets.add(view) || targets.size() > 1) return;
        images.execute(() -> {
            if (closed.get()) return;
            Bitmap loaded;
            try {
                loaded = SmartPlaylistCollageRenderer.load(app, song, 256);
            } catch (RuntimeException | OutOfMemoryError unavailable) {
                loaded = null;
            }
            Bitmap bitmap = loaded;
            MAIN.post(() -> {
                if (!active()) {
                    if (bitmap != null) bitmap.recycle();
                    return;
                }
                Set<ImageView> views = pending.remove(key);
                if (bitmap == null) {
                    missing.add(key);
                    return;
                }
                cache.put(key, bitmap);
                for (ImageView target : views) if (key.equals(target.getTag())) show(target, bitmap);
            });
        });
    }

    private void show(ImageView view, Bitmap image) {
        view.setPadding(0, 0, 0, 0);
        view.setScaleType(ImageView.ScaleType.CENTER_CROP);
        view.setImageBitmap(image);
    }

    private void apply() {
        List<Song> songs = selection.selected();
        if (applying || songs.isEmpty() || !active()) return;
        applying = true;
        cancelled.set(true);
        refresh();
        worker.execute(() -> {
            try {
                Bitmap bitmap = SmartPlaylistCollageRenderer.render(app, songs, closed);
                if (bitmap == null) return;
                MAIN.post(() -> {
                    if (!active()) {
                        bitmap.recycle();
                        return;
                    }
                    SmartPlaylistArtwork.publishBitmap(activity, rule.id, bitmap, null, true, changed);
                    dialog.dismiss();
                });
            } catch (RuntimeException | OutOfMemoryError error) {
                MAIN.post(() -> {
                    if (!active()) return;
                    applying = false;
                    refresh();
                    Toast.makeText(activity, label("cover_failed"), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private boolean active() {
        return !closed.get() && dialog.isShowing() && !activity.isFinishing() && !activity.isDestroyed();
    }

    private void dispose() {
        closed.set(true);
        cancelled.set(true);
        worker.shutdownNow();
        images.shutdownNow();
        pending.clear();
        cache.evictAll();
    }

    private final class Rows extends BaseAdapter {
        @Override public int getCount() { return visible.size(); }
        @Override public Song getItem(int position) { return visible.get(position); }
        @Override public long getItemId(int position) { return position; }

        @Override public View getView(int position, View convert, ViewGroup parent) {
            Row row = convert == null ? new Row() : (Row) convert;
            Song song = getItem(position);
            bind(row.art, song);
            row.title.setText(song.title);
            row.subtitle.setText(song.subtitle);
            int slot = selection.indexOf(song);
            row.badge.setText(slot < 0 ? "" : Integer.toString(slot + 1));
            row.badge.setBackground(ui.shape(slot < 0 ? Color.TRANSPARENT : ui.accent, 13, slot < 0 ? ui.divider : 0));
            return row;
        }
    }

    private final class Row extends LinearLayout {
        final ImageView art = new ImageView(activity);
        final TextView title = text("", 16, false, ui.primary);
        final TextView subtitle = text("", 13, false, ui.secondary);
        final TextView badge = text("", 14, true, Color.WHITE);

        Row() {
            super(activity);
            setGravity(Gravity.CENTER_VERTICAL);
            setPadding(0, dp(7), dp(4), dp(7));
            art.setBackground(ui.shape(ui.card, 7, 0));
            art.setClipToOutline(true);
            addView(art, new LayoutParams(dp(46), dp(46)));
            LinearLayout labels = ui.group(true);
            labels.setPadding(dp(12), 0, dp(10), 0);
            for (TextView label : new TextView[]{title, subtitle}) {
                label.setSingleLine();
                label.setEllipsize(TextUtils.TruncateAt.END);
                labels.addView(label);
            }
            addView(labels, new LayoutParams(0, -2, 1));
            badge.setGravity(Gravity.CENTER);
            addView(badge, new LayoutParams(dp(26), dp(26)));
        }
    }
}
