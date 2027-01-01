package app.voidhack.extension.applemusic.smartplaylist;

import app.voidhack.extension.applemusic.shared.MusicReflection;
import app.voidhack.extension.applemusic.shared.LibraryStrings;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylist.CoverStyle;

import static app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistCoverPalette.EXPRESSION_ORDER;

final class SmartPlaylistCoverPicker extends SmartPlaylistPage {
    private static final Executor RENDER = Executors.newSingleThreadExecutor();
    private static final Executor TRACKS = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private final SmartPlaylist rule;
    private final Runnable changed;
    private final Context app;
    private final AtomicBoolean closed = new AtomicBoolean();
    private final ImageView preview = new ImageView(activity);
    private final LinearLayout swatches = ui.group(false);
    private final ImageView[] tiles = new ImageView[EXPRESSION_ORDER.length];
    private final Bitmap[] thumbnails = new Bitmap[EXPRESSION_ORDER.length];
    private final TextView apply = text(label("cover_apply"), 16, true, Color.WHITE);
    private final View check;
    private View selectedSwatch;
    private List<String> colors;
    private int expression;
    private volatile int generation;
    private volatile int selection;
    private Bitmap large;
    private boolean applying;

    static void show(Activity activity, SmartPlaylist rule, Runnable changed) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        new SmartPlaylistCoverPicker(activity, rule, changed);
    }

    private SmartPlaylistCoverPicker(Activity activity, SmartPlaylist rule, Runnable changed) {
        super(activity, "cover_title");
        this.rule = rule;
        this.changed = changed;
        app = activity.getApplicationContext();
        colors = rule.cover == null ? SmartPlaylistCoverPalette.DEFAULT_COLORS : rule.cover.colors;
        expression = rule.cover == null ? 0 : rule.cover.expression;
        new SmartPlaylistDialog(activity, dialog, null, this::dispose);
        check = coverToolbar("cover_title", this::apply);

        LinearLayout body = createScrollBody();
        body.setPadding(dp(14), dp(6), dp(14), dp(20));
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        var screen = activity.getResources().getConfiguration();
        int width = Math.min(420, screen.screenWidthDp - 32);
        // Leave room for both source actions on a phone. Short windows can still scroll.
        int gallery = Math.min(width, Math.max(288, (screen.screenHeightDp - 390) * 2 / 3));
        int size = dp(Math.min(gallery / 2, Math.max(112, screen.screenHeightDp - 390 - gallery)));
        preview.setBackground(ui.shape(ui.card, 16, 0));
        preview.setForeground(ui.shape(Color.TRANSPARENT, 16, SmartPlaylistStyle.tint(ui.primary, 26)));
        preview.setClipToOutline(true);
        preview.setElevation(dp(4));
        preview.setContentDescription(rule.name);
        ui.placeholder(preview, size);
        body.addView(preview, new LinearLayout.LayoutParams(size, size));
        File photo = SmartPlaylistArtwork.file(app, rule.id);
        if (expression == 0 && photo != null) loadPhoto(photo);

        HorizontalScrollView strip = new HorizontalScrollView(activity);
        strip.setHorizontalScrollBarEnabled(false);
        strip.setFillViewport(true);
        swatches.setGravity(Gravity.CENTER);
        strip.addView(swatches);
        LinearLayout.LayoutParams stripParams = new LinearLayout.LayoutParams(dp(width), dp(48));
        stripParams.setMargins(0, dp(14), 0, dp(10));
        body.addView(strip, stripParams);
        boolean custom = true;
        for (var preset : SmartPlaylistCoverPalette.PRESETS) {
            swatch(preset.colors, LibraryStrings.text(activity, preset.labelKey), -1);
            if (preset.colors.equals(colors)) custom = false;
        }
        if (custom) swatch(colors, label("cover_palette_custom"), 0);
        TRACKS.execute(this::loadTrackColors);

        int edge = dp(gallery) / 3;
        for (int row = 0; row < 3; row++) {
            LinearLayout line = ui.group(false);
            body.addView(line, new LinearLayout.LayoutParams(edge * 3, edge));
            for (int column = 0; column < 3; column++) tile(line, row * 3 + column, edge);
        }
        apply.setBackground(ui.button(ui.accent, 24, 0));
        apply.setGravity(Gravity.CENTER);
        apply.setMinimumHeight(dp(48));
        apply.setFocusable(true);
        apply.setOnClickListener(v -> apply());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(width), -2);
        params.setMargins(0, dp(16), 0, dp(8));
        body.addView(apply, params);
        action(body, width, "cover_photo", ui.link, this::pickPhoto);
        action(body, width, "cover_collage", ui.link, () -> {
            if (!active() || applying) return;
            dialog.dismiss();
            SmartPlaylistCollagePicker.show(activity, rule, changed);
        });
        if (rule.cover != null || photo != null) action(body, width, "artwork_reset", ui.roseText, this::reset);
        renderGrid();
    }

    private void action(LinearLayout body, int width, String key, int color, Runnable run) {
        TextView row = text(label(key), 16, false, color);
        row.setGravity(Gravity.CENTER);
        row.setMinimumHeight(dp(46));
        row.setBackground(ui.button(Color.TRANSPARENT, 20, 0));
        row.setFocusable(true);
        row.setOnClickListener(v -> run.run());
        body.addView(row, new LinearLayout.LayoutParams(dp(width), -2));
    }

    private void loadPhoto(File photo) {
        RENDER.execute(() -> {
            Bitmap bitmap;
            try {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inSampleSize = 2;
                bitmap = BitmapFactory.decodeFile(photo.getPath(), options);
            } catch (RuntimeException | OutOfMemoryError ignored) {
                return;
            }
            if (bitmap == null) return;
            MAIN.post(() -> {
                if (active() && expression == 0) display(bitmap, true);
                else bitmap.recycle();
            });
        });
    }

    private void loadTrackColors() {
        try {
            if (closed.get()) return;
            var tracks = SmartPlaylistLibrary.read(rule, closed, System.nanoTime());
            if (closed.get() || tracks.isEmpty()) return;
            // Library queries return legacy models. Artwork colors live on the media API entity.
            Object track = tracks.get(0).song;
            String type = Class.forName("com.apple.android.music.model.Song").isInstance(track) ? "Song" : "MusicVideo";
            Object entity = MusicReflection.create("com.apple.android.music.mediaapi.models." + type, track);
            List<String> palette = SmartPlaylistCoverRenderer.extractTrackPalette(entity);
            if (palette == null) return;
            MAIN.post(() -> {
                if (!active()) return;
                swatch(palette, label("cover_palette_tracks"), 0);
            });
        } catch (IOException | ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            // Presets and saved colors remain available while the library is offline.
        }
    }

    private void swatch(List<String> palette, String name, int index) {
        FrameLayout target = new FrameLayout(activity);
        target.setContentDescription(name);
        target.setFocusable(true);
        if (selectedSwatch == null && colors.equals(palette)) selectedSwatch = target;
        GradientDrawable gradient = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                SmartPlaylistCoverPalette.parseArgb(palette));
        gradient.setShape(GradientDrawable.OVAL);
        gradient.setStroke(1, SmartPlaylistStyle.tint(ui.primary, 32));
        View dot = new View(activity);
        dot.setBackground(gradient);
        target.addView(dot, new FrameLayout.LayoutParams(dp(32), dp(32), Gravity.CENTER));
        target.setOnClickListener(v -> {
            if (applying || (v == selectedSwatch && expression != 0)) return;
            selectedSwatch = v;
            colors = palette;
            if (expression == 0) expression = EXPRESSION_ORDER[0];
            renderGrid();
        });
        swatches.addView(target, index, new LinearLayout.LayoutParams(dp(46), dp(46)));
        markSwatch(target);
    }

    private void markSwatch(View target) {
        boolean selected = target == selectedSwatch;
        target.setSelected(selected);
        GradientDrawable ring = ui.shape(Color.TRANSPARENT, 23, 0);
        ring.setStroke(dp(2), ui.accent);
        target.setForeground(selected ? ring : null);
    }

    private void tile(LinearLayout line, int index, int edge) {
        ImageView image = new ImageView(activity);
        tiles[index] = image;
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackground(ui.shape(ui.card, 12, 0));
        image.setClipToOutline(true);
        image.setFocusable(true);
        image.setContentDescription(label("cover_design", index + 1));
        image.setOnClickListener(v -> {
            if (applying || expression == EXPRESSION_ORDER[index] || thumbnails[index] == null) return;
            expression = EXPRESSION_ORDER[index];
            selectTile();
        });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(edge - dp(8), edge - dp(8));
        p.setMargins(dp(4), dp(4), dp(4), dp(4));
        line.addView(image, p);
    }

    private void renderGrid() {
        int token = ++generation;
        for (int i = 0; i < swatches.getChildCount(); i++) markSwatch(swatches.getChildAt(i));
        if (expression != 0) display(null, false);
        clearTiles();
        selectTile();
        List<String> palette = colors;
        RENDER.execute(() -> {
            for (int i = 0; i < tiles.length; i++) {
                if (token != generation) return;
                int index = i;
                Bitmap bitmap = render(app, EXPRESSION_ORDER[index], palette, rule.name, 256);
                if (bitmap == null) continue;
                MAIN.post(() -> {
                    if (!active() || token != generation) {
                        bitmap.recycle();
                        return;
                    }
                    thumbnails[index] = bitmap;
                    tiles[index].setImageBitmap(bitmap);
                    if (expression == EXPRESSION_ORDER[index] && large == null) display(bitmap, false);
                });
            }
        });
    }

    private void selectTile() {
        int token = ++selection;
        updateButtons();
        for (int i = 0; i < tiles.length; i++) {
            boolean selected = expression == EXPRESSION_ORDER[i];
            ImageView tile = tiles[i];
            tile.setSelected(selected);
            GradientDrawable border = ui.shape(Color.TRANSPARENT, 12, 0);
            border.setStroke(selected ? dp(3) : 1, selected ? ui.accent : SmartPlaylistStyle.tint(ui.primary, 24));
            tile.setForeground(border);
            if (selected && thumbnails[i] != null) display(thumbnails[i], false);
        }
        if (expression == 0) return;
        int style = expression;
        List<String> palette = colors;
        RENDER.execute(() -> {
            if (token != selection) return;
            Bitmap bitmap = render(app, style, palette, rule.name, 640);
            if (bitmap == null) return;
            MAIN.post(() -> {
                if (active() && token == selection) display(bitmap, true);
                else bitmap.recycle();
            });
        });
    }

    private void updateButtons() {
        boolean enabled = expression != 0 && !applying;
        check.setEnabled(enabled);
        check.setAlpha(enabled ? 1 : .4f);
        apply.setEnabled(enabled);
        apply.setTextColor(Color.WHITE);
        apply.setAlpha(1f);
        apply.setText(label(applying ? "saving" : "cover_apply"));
    }

    private void display(Bitmap bitmap, boolean owned) {
        preview.setPadding(0, 0, 0, 0);
        preview.setScaleType(ImageView.ScaleType.CENTER_CROP);
        preview.setImageBitmap(bitmap);
        if (large != null) large.recycle();
        large = owned ? bitmap : null;
    }

    private void clearTiles() {
        for (int i = 0; i < tiles.length; i++) {
            tiles[i].setImageDrawable(null);
            if (thumbnails[i] != null) thumbnails[i].recycle();
            thumbnails[i] = null;
        }
    }

    private void dispose() {
        closed.set(true);
        generation++;
        selection++;
        display(null, false);
        clearTiles();
    }

    private boolean active() {
        return !closed.get() && dialog.isShowing() && !activity.isFinishing() && !activity.isDestroyed();
    }

    private void pickPhoto() {
        if (!active() || applying) return;
        dialog.dismiss();
        SmartPlaylistArtwork.pick(activity, rule, changed);
    }

    private void reset() {
        if (!active() || applying) return;
        SmartPlaylistArtwork.remove(app, rule.id);
        SmartPlaylistStore.updateById(app, rule.id, r -> r.withCover(null));
        dialog.dismiss();
        if (changed != null) changed.run();
    }

    private void apply() {
        if (!active() || applying || expression == 0) return;
        applying = true;
        updateButtons();
        CoverStyle cover = new CoverStyle(expression, colors);
        RENDER.execute(() -> {
            if (closed.get()) return;
            Bitmap bitmap = render(app, cover.expression, cover.colors, rule.name, 1024);
            MAIN.post(() -> {
                if (!active()) {
                    if (bitmap != null) bitmap.recycle();
                    return;
                }
                if (bitmap == null) {
                    Toast.makeText(activity, label("cover_failed"), Toast.LENGTH_LONG).show();
                } else {
                    SmartPlaylistArtwork.publishBitmap(activity, rule.id, bitmap, cover, changed);
                    dialog.dismiss();
                    return;
                }
                applying = false;
                updateButtons();
            });
        });
    }

    static void rerenderIfBuiltIn(Context context, SmartPlaylist rule, Runnable changed) {
        if (rule.cover == null) return;
        Context app = context.getApplicationContext();
        long generation = SmartPlaylistArtwork.generation(rule.id);
        File original = SmartPlaylistArtwork.file(app, rule.id);
        RENDER.execute(() -> {
            Bitmap bitmap = render(app, rule.cover.expression, rule.cover.colors, rule.name, 1024);
            if (bitmap == null) return;
            MAIN.post(() -> {
                // Never overwrite a newer photo, reset, restore, or rename.
                for (SmartPlaylist current : SmartPlaylistStore.saved(app)) {
                    if (generation == SmartPlaylistArtwork.generation(rule.id)
                            && current.id.equals(rule.id) && current.name.equals(rule.name) && rule.cover.equals(current.cover)
                            && Objects.equals(original, SmartPlaylistArtwork.file(app, rule.id))) {
                        SmartPlaylistArtwork.publishBitmap(app, rule.id, bitmap, changed);
                        return;
                    }
                }
                bitmap.recycle();
            });
        });
    }

    /** Renders a renamed built-in cover before the replacement rule is saved. */
    static void rerenderBeforeSave(Context context, SmartPlaylist rule, Runnable done, Runnable failed) {
        if (rule.cover == null) {
            done.run();
            return;
        }
        Context app = context.getApplicationContext();
        RENDER.execute(() -> {
            Bitmap bitmap = render(app, rule.cover.expression, rule.cover.colors, rule.name, 1024);
            MAIN.post(() -> {
                if (bitmap == null) {
                    failed.run();
                    return;
                }
                SmartPlaylistArtwork.publishBitmap(app, rule.id, bitmap, done);
            });
        });
    }

    private static Bitmap render(Context app, int expression, List<String> colors, String name, int size) {
        try {
            return SmartPlaylistCoverRenderer.render(app, expression, colors, name, size);
        } catch (RuntimeException | OutOfMemoryError failure) {
            return null;
        }
    }
}
