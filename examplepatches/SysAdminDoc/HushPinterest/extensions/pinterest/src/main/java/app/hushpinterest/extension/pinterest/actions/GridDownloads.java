/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Picture;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckedTextView;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.annotation.Nullable;
import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.HushDialogs;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/** One explicit, bounded selection from currently visible native cells. No adapter or network discovery. */
final class GridDownloads {
    private GridDownloads() {}
    private static final AtomicBoolean RUNNING = new AtomicBoolean();

    static ViewGroup grid(View origin) {
        if (origin == null || !origin.isAttachedToWindow()) return null;
        View current = origin;
        for (int depth = 0; current != null && depth < 64; depth++) {
            if (isList(current)) return (ViewGroup) current;
            ViewParent parent = current.getParent();
            current = parent instanceof View ? (View) parent : null;
        }
        return null;
    }

    /** Whether [view] is one of the lists Pinterest shows its grids in, found by its kept class name. */
    static boolean isList(View view) {
        if (!(view instanceof ViewGroup)) return false;
        for (Class<?> type = view.getClass(); type != null; type = type.getSuperclass()) {
            if (type.getName().equals("androidx.recyclerview.widget.RecyclerView")) return true;
        }
        return false;
    }

    /** Native overflow data can omit originView. Match one visible grid by its already bound pin. */
    static ViewGroup grid(View origin, Object pin) {
        ViewGroup direct = grid(origin);
        String id = PinMedia.id(pin);
        if (id != null && direct != null) {
            for (Object visible : snapshot(direct)) if (id.equals(PinMedia.id(visible))) return direct;
            return null;
        }
        Activity activity = Utils.getActivity();
        if (id == null || activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        ArrayDeque<View> pending = new ArrayDeque<>();
        pending.add(activity.getWindow().getDecorView());
        ViewGroup match = null;
        int examined = 0;
        while (!pending.isEmpty()) {
            if (++examined > 512) return null;
            View view = pending.removeFirst();
            if (!view.isAttachedToWindow() || !view.isShown()) continue;
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                if (grid(group) == group) {
                    for (Object visible : snapshot(group)) if (id.equals(PinMedia.id(visible))) {
                        if (match != null && match != group) return null;
                        match = group;
                        break;
                    }
                }
                if (pending.size() + group.getChildCount() + examined > 512) return null;
                for (int i = 0; i < group.getChildCount(); i++) pending.addLast(group.getChildAt(i));
            }
        }
        return match;
    }

    static List<Object> snapshot(ViewGroup grid) {
        return snapshot(grid, null);
    }

    /** The visible pins, and into [cells] when it's given, the cell each one was read from. */
    static List<Object> snapshot(ViewGroup grid, Map<String, View> cells) {
        LinkedHashMap<String, Object> pins = new LinkedHashMap<>();
        Rect bounds = new Rect(), visible = new Rect();
        if (grid == null || !grid.isAttachedToWindow() || !grid.isShown() || !grid.getGlobalVisibleRect(bounds)) return new ArrayList<>();
        for (int i = 0; i < grid.getChildCount() && pins.size() < DownloadLedger.LIMIT; i++) {
            View cell = grid.getChildAt(i);
            if (!cell.isAttachedToWindow() || !cell.isShown() || !cell.getGlobalVisibleRect(visible) || !visible.intersect(bounds)) continue;
            Object pin = PinDownloads.cellPin(cell);
            String id = PinMedia.id(pin);
            if (id != null && pins.putIfAbsent(id, pin) == null && cells != null) cells.put(id, cell);
        }
        return new ArrayList<>(pins.values());
    }

    static boolean show(View origin) {
        if (!PinDownloads.active()) return false;
        try {
            Activity activity = Utils.getActivity();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
            if (RUNNING.get()) {
                Utils.showToastLong(L10n.t("A pin selection is still being saved."));
                return false;
            }
            Map<String, View> cells = new HashMap<>();
            List<Object> pins = snapshot(grid(origin), cells);
            if (pins.isEmpty()) {
                Utils.showToastLong(L10n.t("No visible pins. Open a pin menu in the grid and try again."));
                return false;
            }
            int box = dp(activity, THUMBNAIL_DP);
            PinChoices choices = new PinChoices();
            for (Object pin : pins) choices.add(pin, thumbnail(cells.get(PinMedia.id(pin)), box));
            choices.show(Filter.ALL);
            AlertDialog.Builder builder = HushDialogs.builder(activity);
            Context themed = builder.getContext();
            String heading = L10n.f("Select visible pins (up to %d)", DownloadLedger.LIMIT);
            // The filters and the count go above the list as the dialog's title. A list and a view of
            // its own both in the middle make AlertDialogLayout measure them one after the other, so
            // a long list pushed them and the buttons off the bottom. Up top they always show.
            LinearLayout controls = new LinearLayout(themed);
            controls.setOrientation(LinearLayout.VERTICAL);
            controls.setPaddingRelative(dp(activity, 24), dp(activity, 18), dp(activity, 24), 0);
            TextView title = new TextView(themed);
            title.setText(heading);
            title.setAccessibilityHeading(true);
            controls.addView(title);
            RadioGroup filters = new RadioGroup(themed);
            filters.setOrientation(LinearLayout.HORIZONTAL);
            for (Filter filter : Filter.values()) {
                RadioButton option = new RadioButton(themed);
                option.setId(View.generateViewId());
                option.setTag(filter);
                int count = choices.count(filter);
                option.setText(filter.label(count));
                option.setEnabled(filter == Filter.ALL || count > 0);
                filters.addView(option);
                if (filter == Filter.ALL) filters.check(option.getId());
            }
            // A row of filters scrolls rather than cutting off at large text sizes.
            HorizontalScrollView row = new HorizontalScrollView(themed);
            row.addView(filters);
            controls.addView(row);
            TextView count = new TextView(themed);
            count.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            controls.addView(count);
            AlertDialog picker = builder
                    .setCustomTitle(controls)
                    .setAdapter(choices, null)
                    .setPositiveButton(L10n.t("Queue selected"), (dialog, which) -> {
                        // Off while nothing chosen can be saved, and a tap that gets here anyway queues nothing.
                        if (choices.queueable()) {
                            queue(activity, choices.chosen(), L10n.t("Download visible pins"), null, Collections.emptyList(), true);
                        }
                    })
                    .setNeutralButton(L10n.t("Save list"),
                            (dialog, which) -> PinManifest.choose(activity, PinManifest.entries(choices.chosen()), false))
                    .setNegativeButton(L10n.t("Cancel"), null).create();
            ListView list = picker.getListView();
            list.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
            Runnable counted = () -> {
                count.setText(L10n.f("Selected: %1$d (unsupported: %2$d)", choices.selected(false), choices.selected(true)));
                // A list has room for pins that can't be saved, so only Queue waits for one that can.
                Button queue = picker.getButton(AlertDialog.BUTTON_POSITIVE);
                if (queue != null) queue.setEnabled(choices.queueable());
                Button save = picker.getButton(AlertDialog.BUTTON_NEUTRAL);
                if (save != null) save.setEnabled(choices.selected(false) > 0);
            };
            list.setOnItemClickListener((parent, view, position, id) -> {
                choices.select(position, list.isItemChecked(position));
                counted.run();
            });
            filters.setOnCheckedChangeListener((group, checked) -> {
                View option = group.findViewById(checked);
                if (option == null || !(option.getTag() instanceof Filter)) return;
                choices.show((Filter) option.getTag());
                // The rows changed, so their checks are set again from each pin's own choice.
                list.clearChoices();
                for (int position = 0; position < choices.getCount(); position++) {
                    list.setItemChecked(position, choices.selected(position));
                }
                counted.run();
            });
            counted.run();
            HushDialogs.prepareChoices(picker);
            // The window's title, which TalkBack reads; the shown one is the custom title.
            picker.setTitle(heading);
            HushDialogs.paintControls(controls);
            HushDialogs.paintTitle(title);
            picker.show();
            HushDialogs.paint(picker);
            picker.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
            picker.getButton(AlertDialog.BUTTON_NEUTRAL).setEnabled(false);
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DOWNLOAD_PINS, "select visible pins", failure);
            Utils.showToastLong(L10n.t("Couldn't open the pin selection. Try again from the grid."));
            return false;
        }
    }

    /** How big a row's picture is at most, on its longer side. */
    private static final int THUMBNAIL_DP = 48;

    private static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics()));
    }

    /** Which pins a batch chooser shows: all of them, or only those Pinterest supplied as images or as videos. */
    enum Filter {
        ALL, IMAGES, VIDEOS;

        boolean shows(PinMedia.Kind kind) {
            return this == ALL || kind == (this == IMAGES ? PinMedia.Kind.IMAGE : PinMedia.Kind.VIDEO);
        }

        String label(int count) {
            switch (this) {
                case IMAGES: return L10n.f("Images (%d)", count);
                case VIDEOS: return L10n.f("Videos (%d)", count);
                default: return L10n.f("All (%d)", count);
            }
        }
    }

    /**
     * A small copy of the largest picture an attached cell already shows, or null when it shows
     * none. Nothing is fetched. Pinterest's grid cells paint their picture themselves rather than
     * through an ImageView, so without one the cell's largest view is drawn into the copy. The
     * copy is the chooser's own, so the grid can reuse or release its bitmap while the chooser is open.
     */
    static Bitmap thumbnail(View cell, int box) {
        return thumbnail(cell, box, false, null);
    }

    /**
     * The same copy with only the picture in it, for View to open on. A cell that paints itself
     * paints the pin's title and its three-dot button under the picture too (#48), so that drawing
     * is cut to the cell's width at the pin's own proportions [size], from the top. Without a size
     * there's no telling where the picture ends, so such a cell gives null.
     */
    static Bitmap picture(View cell, int box, @Nullable int[] size) {
        return thumbnail(cell, box, true, size);
    }

    private static Bitmap thumbnail(View cell, int box, boolean pictureOnly, @Nullable int[] size) {
        if (cell == null || box <= 0) return null;
        Drawable shown = null;
        View painter = null;
        int largest = 0, largestPainter = 0, examined = 0;
        ArrayDeque<View> pending = new ArrayDeque<>();
        pending.add(cell);
        while (!pending.isEmpty() && ++examined <= 64) {
            View view = pending.removeFirst();
            if (!view.isShown()) continue;
            Drawable picture = view instanceof ImageView ? ((ImageView) view).getDrawable() : null;
            int area = view.getWidth() * view.getHeight();
            if (picture != null && picture.getIntrinsicWidth() > 0 && picture.getIntrinsicHeight() > 0 && area > largest) {
                shown = picture;
                largest = area;
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) pending.addLast(group.getChildAt(i));
            } else if (area > largestPainter) {
                painter = view;
                largestPainter = area;
            }
        }
        if (shown != null) return copyOf(shown, cell.getResources(), box);
        if (painter == null) return null;
        if (!pictureOnly) return drawn(painter, box, painter.getHeight());
        if (size == null || size.length != 2 || size[0] <= 0 || size[1] <= 0) return null;
        return drawn(painter, box, Math.round(painter.getWidth() * (float) size[1] / size[0]));
    }

    /**
     * A copy of the picture [shown] draws, at most [box] on its longer side, or null when it can't be
     * read. The copy is the caller's own, so a picture the app releases later doesn't take it along.
     */
    static Bitmap copyOf(Drawable shown, android.content.res.Resources resources, int box) {
        if (shown == null || box <= 0) return null;
        try {
            if (shown instanceof BitmapDrawable) {
                Bitmap source = ((BitmapDrawable) shown).getBitmap();
                if (source == null || source.isRecycled()) return null;
                float scale = Math.min(1f, (float) box / Math.max(source.getWidth(), source.getHeight()));
                // Scaling copies a hardware bitmap too, which a software canvas can't draw. At its
                // own size Android hands back the same bitmap, so that one is copied.
                Bitmap small = Bitmap.createScaledBitmap(source, Math.max(1, Math.round(source.getWidth() * scale)),
                        Math.max(1, Math.round(source.getHeight() * scale)), true);
                return small == source ? source.copy(source.getConfig(), false) : small;
            }
            Drawable.ConstantState state = shown.getConstantState();
            if (state == null || shown.getIntrinsicWidth() <= 0 || shown.getIntrinsicHeight() <= 0) return null;
            float scale = Math.min(1f, (float) box / Math.max(shown.getIntrinsicWidth(), shown.getIntrinsicHeight()));
            int width = Math.max(1, Math.round(shown.getIntrinsicWidth() * scale));
            int height = Math.max(1, Math.round(shown.getIntrinsicHeight() * scale));
            Drawable copy = state.newDrawable(resources).mutate();
            Bitmap small = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            copy.setBounds(0, 0, width, height);
            copy.draw(new Canvas(small));
            return small;
        } catch (RuntimeException unreadable) {
            // A released bitmap, or one only the GPU can draw: the row keeps its text.
            return null;
        }
    }

    /**
     * The view's top [tall] pixels drawn small (all of it when it's shorter), or null when they
     * draw nothing. It's recorded first, so a picture only the GPU can draw comes along too:
     * Android renders such a recording on the GPU and reads it back.
     */
    private static Bitmap drawn(View view, int box, int tall) {
        int width = view.getWidth(), height = Math.min(view.getHeight(), tall);
        if (width <= 0 || height <= 0) return null;
        try {
            Picture recorded = new Picture();
            Canvas canvas = recorded.beginRecording(width, height);
            canvas.clipRect(0, 0, width, height);
            view.draw(canvas);
            recorded.endRecording();
            float scale = Math.min(1f, (float) box / Math.max(width, height));
            Bitmap small = Bitmap.createBitmap(recorded, Math.max(1, Math.round(width * scale)),
                    Math.max(1, Math.round(height * scale)), Bitmap.Config.ARGB_8888);
            int[] pixels = new int[small.getWidth() * small.getHeight()];
            small.getPixels(pixels, 0, small.getWidth(), 0, 0, small.getWidth(), small.getHeight());
            for (int pixel : pixels) if (Color.alpha(pixel) != 0) return small;
            return null;
        } catch (RuntimeException undrawable) {
            return null;
        }
    }

    /** A row's text: the pin's title when it has one, its id, and what kind of media it is. */
    private static CharSequence label(Object pin, String id, PinMedia.Resolution media) {
        Object title = PinMedia.field(pin, "title");
        String text = title instanceof String ? ((String) title).replaceAll("[\\p{Cntrl}]", " ").trim() : "";
        if (text.length() > 120) text = text.substring(0, 120);
        boolean video = PinMedia.kind(media) == PinMedia.Kind.VIDEO;
        String kind = media != null && media.source != null ? (video ? L10n.t("Video") : L10n.t("Image"))
                : (video ? L10n.t("Unsupported video") : L10n.t("Unsupported image"));
        return (text.isEmpty() ? "" : L10n.isolate(text) + "\n") + L10n.f("Pin %s", L10n.isolate(id)) + "\n" + kind;
    }

    /**
     * The visible pins as checkable rows, filtered by kind. A row's id is its pin's place in the
     * snapshot, so a choice stays with its pin while the filter changes which rows show.
     */
    static final class PinChoices extends BaseAdapter {
        private static final class Choice {
            final int index;
            final Object pin;
            final String id;
            final PinMedia.Kind kind;
            final boolean supported;
            final CharSequence label;
            final Bitmap thumbnail;
            boolean selected;

            Choice(int index, Object pin, Bitmap thumbnail) {
                this.index = index;
                this.pin = pin;
                id = PinMedia.id(pin);
                PinMedia.Resolution media = PinMedia.resolve(pin);
                kind = PinMedia.kind(media);
                supported = media != null && media.source != null;
                label = label(pin, id, media);
                this.thumbnail = thumbnail;
            }
        }

        private final List<Choice> all = new ArrayList<>();
        private final List<Choice> shown = new ArrayList<>();

        void add(Object pin, Bitmap thumbnail) {
            all.add(new Choice(all.size(), pin, thumbnail));
        }

        void show(Filter filter) {
            shown.clear();
            for (Choice choice : all) if (filter.shows(choice.kind)) shown.add(choice);
            notifyDataSetChanged();
        }

        int count(Filter filter) {
            int count = 0;
            for (Choice choice : all) if (filter.shows(choice.kind)) count++;
            return count;
        }

        /** How many pins are chosen, whatever the filter shows, or only those that can't be saved. */
        int selected(boolean unsupported) {
            int count = 0;
            for (Choice choice : all) if (choice.selected && !(unsupported && choice.supported)) count++;
            return count;
        }

        boolean selected(int position) {
            return shown.get(position).selected;
        }

        /** True when a chosen pin, whatever the filter shows, still names its row's pin and has media that can be saved. */
        boolean queueable() {
            for (Choice choice : all) {
                if (choice.selected && choice.supported && choice.id.equals(PinMedia.id(choice.pin))) return true;
            }
            return false;
        }

        void select(int position, boolean selected) {
            shown.get(position).selected = selected;
        }

        /** The chosen pins in grid order, each still the pin its row named. */
        List<Object> chosen() {
            List<Object> pins = new ArrayList<>();
            for (Choice choice : all) if (choice.selected && choice.id.equals(PinMedia.id(choice.pin))) pins.add(choice.pin);
            return pins;
        }

        @Override public int getCount() { return shown.size(); }
        @Override public CharSequence getItem(int position) { return shown.get(position).label; }
        @Override public long getItemId(int position) { return shown.get(position).index; }
        @Override public boolean hasStableIds() { return true; }

        /** Android's own checkbox row with the checkbox at its start and the pin's picture, if any, at its end. */
        @Override public View getView(int position, View recycled, ViewGroup parent) {
            Choice choice = shown.get(position);
            CheckedTextView row;
            if (recycled instanceof CheckedTextView) {
                row = (CheckedTextView) recycled;
            } else {
                row = new CheckedTextView(parent.getContext());
                row.setId(android.R.id.text1);
                row.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
                TypedArray theme = parent.getContext().obtainStyledAttributes(new int[]{android.R.attr.listChoiceIndicatorMultiple});
                try {
                    Drawable box = theme.getDrawable(0);
                    if (box != null) box.setBounds(0, 0, box.getIntrinsicWidth(), box.getIntrinsicHeight());
                    row.setCompoundDrawablesRelative(box, null, null, null);
                } finally {
                    theme.recycle();
                }
            }
            row.setText(choice.label);
            Drawable picture = null;
            if (choice.thumbnail != null) {
                picture = new BitmapDrawable(row.getResources(), choice.thumbnail);
                picture.setBounds(0, 0, choice.thumbnail.getWidth(), choice.thumbnail.getHeight());
            }
            row.setCompoundDrawablesRelative(row.getCompoundDrawablesRelative()[0], null, picture, null);
            return row;
        }
    }

    /** True while a batch, from the grid or a board, is still working through its pins. */
    static boolean running() {
        return RUNNING.get();
    }

    /**
     * Starts one batch through {@link PinDownloads} unless another one is running. [known] pins were
     * left out before the batch because Download history already has them: they count as skipped
     * and the summary says so. [note] is shown under the summary, or nothing when it's null. A batch
     * that doesn't [recordStops] leaves pins it never started out of Download history, so a long
     * board stopped early doesn't push real downloads out of the history's 32 entries.
     */
    static boolean queue(Activity activity, List<Object> pins, String title, String note, List<Object> known,
            boolean recordStops) {
        return queue(activity, pins, title, note, known, recordStops, null);
    }

    /** The same, with every pin saved in [folder], or for null in the folder downloads go to. */
    static boolean queue(Activity activity, List<Object> pins, String title, String note, List<Object> known,
            boolean recordStops, @Nullable String folder) {
        if (activity == null || pins.isEmpty() || !RUNNING.compareAndSet(false, true)) return false;
        new Batch(activity, pins, title, note, known, recordStops, folder).begin();
        return true;
    }

    /**
     * The results of the last batch whose dialog offered Save results, until that dialog closes or
     * the next batch starts. Never more than one, and only in memory: they go with the process.
     */
    private static final AtomicReference<PinManifest.Results> LATEST = new AtomicReference<>();

    /** For tests: the results Save results would write now, or null. */
    static PinManifest.Results latestResults() {
        return LATEST.get();
    }

    /** [pin]'s id and title for a batch's results, or a nameless entry when it isn't a pin anymore, so it still counts. */
    private static PinManifest.Entry named(Object pin) {
        PinManifest.Entry entry = PinManifest.entry(pin);
        return entry != null ? new PinManifest.Entry(entry.id, entry.title, null, PinManifest.LinkStatus.MISSING)
                : new PinManifest.Entry(null, null, null, PinManifest.LinkStatus.MISSING);
    }

    private static PinManifest.Results.Outcome outcome(PinDownloads.Result result) {
        switch (result) {
            case QUEUED: return PinManifest.Results.Outcome.QUEUED;
            case QUEUED_UNTRACKED: return PinManifest.Results.Outcome.QUEUED_UNTRACKED;
            // Stopped, paused, or a pin that couldn't be read: nothing was started for it.
            case SKIPPED: return PinManifest.Results.Outcome.STOPPED_UNSTARTED;
            case UNSUPPORTED: return PinManifest.Results.Outcome.UNSUPPORTED;
            default: return PinManifest.Results.Outcome.FAILED;
        }
    }

    private static final class Batch {
        final WeakReference<Activity> activity;
        final Context app;
        final List<Object> pins;
        final String title, note;
        final int known;
        final boolean recordStops;
        /** The folder every pin of the batch goes to, or null for the one downloads go to. */
        final String folder;
        /** Every pin the batch was given, those Download history already had first, and what became of each. */
        final PinManifest.Entry[] named;
        final PinManifest.Results.Outcome[] outcomes;
        AlertDialog progress;
        boolean stopped;
        /** Set once the batch is over with its dialog still showing, for Save results. */
        PinManifest.Results results;
        int position, queued, skipped, unsupported, failed, untracked;

        Batch(Activity activity, List<Object> pins, String title, String note, List<Object> known, boolean recordStops,
                @Nullable String folder) {
            this.activity = new WeakReference<>(activity);
            app = activity.getApplicationContext();
            this.pins = pins;
            this.title = title;
            this.note = note;
            this.known = known.size();
            this.recordStops = recordStops;
            this.folder = folder;
            skipped = this.known;
            named = new PinManifest.Entry[this.known + pins.size()];
            outcomes = new PinManifest.Results.Outcome[named.length];
            for (int i = 0; i < this.known; i++) {
                named[i] = named(known.get(i));
                outcomes[i] = PinManifest.Results.Outcome.SKIPPED_KNOWN;
            }
        }

        void begin() {
            // A new batch replaces the last one's results, saved or not.
            LATEST.set(null);
            try {
                AlertDialog shown = HushDialogs.builder(activity.get())
                        .setTitle(title)
                        .setMessage(summary())
                        .setNeutralButton(L10n.t("Save results"), null)
                        .setNegativeButton(L10n.t("Stop selection"), (dialog, which) -> stopped = true).create();
                progress = shown;
                // Back still stops the batch. A stray tap beside the dialog shouldn't end a queue of pins.
                shown.setCanceledOnTouchOutside(false);
                shown.setOnCancelListener(dialog -> {
                    stopped = true;
                    forget();
                });
                shown.show();
                // Stop keeps the dialog open until the pins left are let go, so it can show how the
                // batch ended and offer its results. Once it's over, the same button closes it.
                shown.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener(view -> {
                    if (results != null) {
                        forget();
                        shown.dismiss();
                        return;
                    }
                    stopped = true;
                    view.setEnabled(false);
                });
                Button save = shown.getButton(AlertDialog.BUTTON_NEUTRAL);
                save.setVisibility(View.GONE);
                save.setOnClickListener(this::save);
                HushDialogs.paint(shown);
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.DOWNLOAD_PINS, "show batch progress", failure);
                stopped = true;
            }
            next();
        }

        /** Lets this batch's results go, unless a newer batch's already took their place. */
        private void forget() {
            PinManifest.Results kept = results;
            if (kept != null) LATEST.compareAndSet(kept, null);
        }

        /** Save results: opens the picker for this batch's results while they're still the latest. */
        private void save(View button) {
            PinManifest.Results kept = LATEST.get();
            if (kept == null || kept != results) {
                button.setVisibility(View.GONE);
                Utils.showToastLong(L10n.t("A newer batch replaced these results."));
                return;
            }
            PinManifest.exportResults(activity.get(), kept);
        }

        String summary() {
            return counts() + details()
                    + "\n\n" + L10n.t("Stopping keeps downloads already started. Unstarted selections end when Pinterest closes.")
                    + (untracked == 0 ? "" : "\n\n" + untrackedNote());
        }

        /** What the batch says beside its counts: pins it skipped up front, a folder of its own, and its [note]. */
        private String details() {
            return (known == 0 ? "" : "\n\n" + L10n.f("Skipped because they're already in Download history: %d", known))
                    + (folder == null ? "" : "\n\n" + L10n.f("The files go to %s.", L10n.isolate(folder)))
                    + (note == null ? "" : "\n\n" + note);
        }

        private String counts() {
            return L10n.f("Queued: %d\nSkipped: %d\nUnsupported: %d\nFailed: %d", queued, skipped, unsupported, failed);
        }

        private String untrackedNote() {
            String folder = this.folder != null ? this.folder : DownloadFolder.current();
            return folder != null
                    ? L10n.quantity(untracked, "Couldn't save history for one result. Check %2$s.",
                            "Couldn't save history for %1$d results. Check %2$s.", untracked, folder)
                    : L10n.quantity(untracked, "Couldn't save history for one result. Check Downloads.",
                            "Couldn't save history for %1$d results. Check Downloads.", untracked);
        }

        /** Goes on to the next pin. A failure ends the batch, so the next selection isn't refused as still running. */
        void next() {
            try {
                step();
            } catch (Throwable failure) {
                end("continue batch", failure);
            }
        }

        /** Ends the batch after a failure: clears the running flag and closes the progress dialog. */
        private void end(String what, Throwable failure) {
            HookStatus.threw(FamilyNames.DOWNLOAD_PINS, what, failure);
            RUNNING.set(false);
            AlertDialog shown = progress;
            progress = null;
            try {
                if (shown != null) shown.dismiss();
            } catch (RuntimeException gone) {
                // Its window already went with the screen.
            }
        }

        private void step() {
            if (progress != null && progress.isShowing()) progress.setMessage(summary());
            Activity host = activity.get();
            if ((host == null || host.isFinishing() || host.isDestroyed()) && progress != null) {
                progress.dismiss();
                progress = null;
            }
            if (position == pins.size()) {
                RUNNING.set(false);
                if (progress != null && progress.isShowing()) {
                    // The dialog keeps the result until it's closed, so nothing repeats it.
                    progress.setMessage(summary());
                    Button close = progress.getButton(AlertDialog.BUTTON_NEGATIVE);
                    close.setText(L10n.t("Close"));
                    close.setEnabled(true);
                    results = new PinManifest.Results(Arrays.asList(named), Arrays.asList(outcomes), stopped);
                    LATEST.set(results);
                    progress.getButton(AlertDialog.BUTTON_NEUTRAL).setVisibility(View.VISIBLE);
                } else {
                    // With the dialog gone, toasts are all that say how the batch went. Android 12 and
                    // later cut a toast at two lines, so the counts are one short sentence and each
                    // note gets its own toast.
                    String said = L10n.f("%1$s: queued %2$d, skipped %3$d, unsupported %4$d, failed %5$d.",
                            title, queued, skipped, unsupported, failed);
                    if (skipped + unsupported + failed == 0) Utils.showToastShort(said);
                    else Utils.showToastLong(said);
                    if (known > 0) Utils.showToastLong(L10n.f("Skipped because they're already in Download history: %d", known));
                    if (untracked > 0) Utils.showToastLong(untrackedNote());
                }
                return;
            }
            Object pin = pins.get(position);
            String id = PinMedia.id(pin);
            // Named before the batch lets go of it, so its results say which pin it was.
            named[known + position] = named(pin);
            if (stopped || host == null || host.isFinishing() || host.isDestroyed()) {
                result(id, PinDownloads.Result.SKIPPED, recordStops);
            } else PinDownloads.startEvery(pin, host, folder, outcome -> result(id, outcome, true));
        }

        void result(String id, PinDownloads.Result outcome, boolean record) {
            try {
                switch (outcome) {
                    case QUEUED: queued++; break;
                    case QUEUED_UNTRACKED: queued++; untracked++; break;
                    case SKIPPED: skipped++; break;
                    case UNSUPPORTED: unsupported++; break;
                    default: failed++;
                }
                outcomes[known + position] = outcome(outcome);
                pins.set(position++, null);
                // next() refreshes the summary inside its own guard.
                Runnable advance = this::next;
                if (!record || outcome == PinDownloads.Result.QUEUED || outcome == PinDownloads.Result.QUEUED_UNTRACKED) {
                    Utils.runOnMainThread(advance);
                } else {
                    boolean scheduled = Utils.runOnBackgroundThread(() -> {
                        boolean recorded = DownloadLedger.recordResult(app, id, DownloadLedger.State.valueOf(outcome.name()));
                        Utils.runOnMainThread(() -> { if (!recorded) untracked++; advance.run(); });
                    });
                    if (!scheduled) {
                        untracked++;
                        Utils.runOnMainThread(advance);
                    }
                }
            } catch (Throwable failure) {
                end("record batch result", failure);
            }
        }
    }
}
