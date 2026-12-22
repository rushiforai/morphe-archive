/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.util.TypedValue;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import app.hushpinterest.extension.pinterest.actions.CopyImage.Result;
import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.pinterest.ui.ArrowMark;
import app.hushpinterest.extension.pinterest.ui.PinPageArrows;
import app.hushpinterest.extension.pinterest.ui.VolumeKeys;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Long-press View (#37, #48): a pin's full-size picture full screen over Pinterest, without opening
 * the pin. The screen opens at once on the picture Pinterest already shows (the grid cell's, or the
 * pinched copy), and the full-size one takes its place where it sits when it lands. That one is
 * fetched the way Copy image fetches it, into its own cache folder, decoded no larger than
 * {@link #MAX_SIDE} on a side, and its file is deleted as soon as it's decoded, so nothing of it
 * stays on the disk. Pinch or double-tap to zoom. Swiping sideways moves to the pin before or after
 * it in the grid it was opened from, or on the pin page it was opened over, and swiping up or down
 * closes it, as do Back and the X. Open pin opens the pin's own page. A picture that lands after the
 * screen closed, or after it moved on, is dropped quietly.
 */
final class PinViewer {
    private PinViewer() {}

    /** The longest side a decoded picture may have. Android won't draw a much larger bitmap. */
    static final int MAX_SIDE = 4096;

    /** The longest side of the picture copied off the screen to show while the full one loads. */
    static final int PREVIEW_SIDE = 2048;

    /** How many times the viewer scrolls the grid under it to reach a pin past the ones it read. */
    static final int FEED_SCROLLS = 2;

    /** One fetch at a time: a second tap while the first fetches is told so. */
    private static final AtomicBoolean RUNNING = new AtomicBoolean();

    /** True when [media] is a picture View can show. Videos aren't. */
    static boolean offered(@Nullable PinMedia.Resolution media) {
        return media != null && media.source != null && media.source.mime != null
                && !media.source.mime.startsWith("video/");
    }

    /** True when the viewer shows its previous and next arrows. They start off. */
    static boolean arrows() {
        try {
            return Utils.settingsReady() && PatchFamily.Capability.LONG_PRESS_VIEW.installed()
                    && Settings.VIEWER_ARROWS.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "viewer arrows switch read", failure);
            return false;
        }
    }

    /**
     * What Pinterest showed of the picture when the viewer was asked for: a copy of it, and where
     * it sat on the screen. Either can be missing.
     */
    static final class Start {
        @Nullable final Bitmap preview;
        @Nullable final RectF at;

        Start(@Nullable Bitmap preview, @Nullable RectF at) {
            this.preview = preview;
            this.at = at;
        }
    }

    /**
     * Opens the screen for the picture [pin] carries, read again now, and starts fetching it. True
     * when the screen opened. The grid [pin] sits in gives the screen its first picture and the pins
     * a swipe moves to. A first fetch that fails with nothing on the screen closes it and says why
     * in a toast.
     */
    static boolean open(@Nullable Object pin, @Nullable Context context) {
        return openScreen(pin, context, null, null);
    }

    /**
     * Opens the screen from a pinch on the pin's own page: it starts on [start], the copy Pinterest
     * zoomed, at its size and place. There's no grid to move through there, and no pin to open.
     */
    static boolean pinched(@Nullable Object pin, @Nullable Start start) {
        return openScreen(pin, null, start == null ? new Start(null, null) : start, null);
    }

    /**
     * Opens the screen from the full screen button on the pin's own page: it starts on [preview], a
     * copy of what the page shows, and a swipe moves through [pins], the pins of that page.
     */
    static boolean fromPage(@Nullable Object pin, @Nullable Context context, @Nullable Bitmap preview, Pins pins) {
        return openScreen(pin, context, new Start(preview, null), pins);
    }

    private static boolean openScreen(@Nullable Object pin, @Nullable Context context, @Nullable Start start,
                                      @Nullable Pins pins) {
        try {
            PinMedia.Resolution media = PinMedia.resolve(pin);
            if (!offered(media)) return false;
            Activity activity = activity(context);
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
            if (RUNNING.get()) {
                report(Result.BUSY);
                return false;
            }
            boolean fromGrid = start == null;
            Feed feed = fromGrid ? Feed.around(pin) : null;
            Bitmap preview = fromGrid ? (feed == null ? null : feed.preview(pin)) : start.preview;
            Screen screen = new Screen(activity, fromGrid ? feed : pins, fromGrid);
            screen.show();
            if (!screen.begin(pin, media, preview, fromGrid ? null : start.at)) {
                screen.dismiss();
                report(Result.FAILED);
                return false;
            }
            if (preview != null) HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "viewer opened on the picture already shown");
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "open viewed picture", failure);
            report(Result.FAILED);
            return false;
        }
    }

    /** The decoded picture, or null with why not. */
    private static final class Loaded {
        @Nullable final Bitmap bitmap;
        final Result result;

        Loaded(@Nullable Bitmap bitmap, Result result) {
            this.bitmap = bitmap;
            this.result = result;
        }
    }

    /** Fetches and decodes the picture. Worker threads only. The fetched file never outlives this. */
    private static Loaded load(Context app, PinMedia.Resolution media) {
        CopyImage.Fetch fetched;
        try {
            fetched = CopyImage.fetch(media, CopiedImages.viewDir(app));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "fetch viewed picture", failure);
            return new Loaded(null, Result.FAILED);
        }
        File file = fetched.file;
        if (file == null) return new Loaded(null, fetched.result == Result.COPIED ? Result.FAILED : fetched.result);
        try {
            Bitmap bitmap = decode(file);
            return new Loaded(bitmap, bitmap == null ? Result.NOT_IMAGE : Result.COPIED);
        } catch (OutOfMemoryError tooBig) {
            return new Loaded(null, Result.TOO_LARGE);
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "decode viewed picture", failure);
            return new Loaded(null, Result.NOT_IMAGE);
        } finally {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }

    /** The picture in [file], sampled down by {@link #sampleSize}, or null when it isn't one. */
    @Nullable
    static Bitmap decode(File file) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getPath(), bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight);
        return BitmapFactory.decodeFile(file.getPath(), options);
    }

    /** The smallest power of two that brings both sides to {@link #MAX_SIDE} or less. */
    static int sampleSize(int width, int height) {
        int sample = 1;
        while (sample < (1 << 30) && (sides(width, sample) > MAX_SIDE || sides(height, sample) > MAX_SIDE)) {
            sample *= 2;
        }
        return sample;
    }

    private static long sides(int side, int sample) {
        return ((long) side + sample - 1) / sample;
    }

    /** The activity [context] belongs to, or the one in front. */
    @Nullable
    private static Activity activity(@Nullable Context context) {
        Context at = context;
        for (int depth = 0; depth < 16 && at != null; depth++) {
            if (at instanceof Activity) return (Activity) at;
            at = at instanceof ContextWrapper ? ((ContextWrapper) at).getBaseContext() : null;
        }
        return Utils.getActivity();
    }

    private static void report(Result result) {
        switch (result) {
            case TOO_LARGE:
                HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "view picture too large");
                Utils.showToastLong(L10n.t("That image is too big to open."));
                break;
            case NOT_IMAGE:
                HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "view picture not an image");
                Utils.showToastLong(L10n.t("Pinterest didn't send a usable image."));
                break;
            case TIMED_OUT:
                HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "view picture timed out");
                Utils.showToastLong(L10n.t("Getting the image took too long. Try again."));
                break;
            case BUSY:
                Utils.showToastShort(L10n.t("Still getting the last image ready."));
                break;
            case FAILED:
                HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "view picture failed");
                Utils.showToastLong(L10n.t("Couldn't open the image. Check your connection and try again."));
                break;
            default:
                break;
        }
    }

    /** Where the screen gets the pins a swipe moves to. Main thread only. */
    interface Pins {
        /**
         * Looks for the pin with a picture after the one with [id], or before it for a negative
         * [step], and hands it to [found], now or later. Null means there's none that way.
         */
        void next(String id, int step, Found found);

        /** A copy of what's on the screen under the viewer for [pin], or null with nothing to copy. */
        @Nullable
        Bitmap preview(@Nullable Object pin);

        /** The screen closed, so a pin still being looked for isn't wanted. */
        void left();
    }

    /** Takes the pin {@link Pins#next} came to. */
    interface Found {
        void found(@Nullable Object pin);
    }

    /**
     * The pins of the grid the viewer opened from, in the grid's order, read off the cells it shows.
     * Nothing is fetched for it. When a swipe runs past the last pin read, the grid under the
     * viewer scrolls on and is read again, so the pins Pinterest loads next come along too.
     */
    static final class Feed implements Pins {
        private final WeakReference<ViewGroup> grid;
        private final List<String> ids = new ArrayList<>();
        private final List<Object> pins = new ArrayList<>();
        private final Map<String, WeakReference<View>> cells = new HashMap<>();

        Feed(ViewGroup grid) {
            this.grid = new WeakReference<>(grid);
        }

        /** The grid on the screen that shows [pin], or null when there's none or more than one. */
        @Nullable
        static Feed around(@Nullable Object pin) {
            String id = PinMedia.id(pin);
            if (id == null) return null;
            try {
                ViewGroup grid = GridDownloads.grid(null, pin);
                if (grid == null) return null;
                Feed feed = new Feed(grid);
                feed.read(true);
                return feed.ids.contains(id) ? feed : null;
            } catch (RuntimeException failure) {
                HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "read the viewer's grid", failure);
                return null;
            }
        }

        /** The ids read so far, in the grid's order. */
        List<String> ids() {
            return new ArrayList<>(ids);
        }

        /** Reads the cells the grid shows now into the order known so far. */
        private void read(boolean forward) {
            ViewGroup at = grid.get();
            if (at == null) return;
            Map<String, View> seen = new LinkedHashMap<>();
            merge(GridDownloads.snapshot(at, seen), forward);
            for (Map.Entry<String, View> cell : seen.entrySet()) cells.put(cell.getKey(), new WeakReference<>(cell.getValue()));
        }

        /**
         * Puts [visible], pins in the grid's order, into the order known so far. A pin already known
         * keeps its place, a new one goes right after the known pin before it, and new pins ahead of
         * the first known one go in front of it. With nothing in common, they go on the end a
         * [forward] scroll reached.
         */
        void merge(List<Object> visible, boolean forward) {
            List<Object> ahead = new ArrayList<>();
            int cursor = -1;
            for (Object pin : visible) {
                String id = PinMedia.id(pin);
                if (id == null) continue;
                int known = ids.indexOf(id);
                if (known < 0) {
                    if (cursor < 0) {
                        ahead.add(pin);
                    } else {
                        cursor++;
                        ids.add(cursor, id);
                        pins.add(cursor, pin);
                    }
                    continue;
                }
                if (cursor < 0) {
                    for (Object early : ahead) {
                        ids.add(known, PinMedia.id(early));
                        pins.add(known, early);
                        known++;
                    }
                    ahead.clear();
                }
                pins.set(known, pin);
                cursor = known;
            }
            int at = forward ? ids.size() : 0;
            for (Object pin : ahead) {
                ids.add(at, PinMedia.id(pin));
                pins.add(at, pin);
                at++;
            }
        }

        @Override
        public void next(String id, int step, Found found) {
            found.found(next(id, step));
        }

        /** Nothing is ever looked for past the call that asked. */
        @Override
        public void left() {}

        /**
         * The next pin with a picture after the one with [id], or before it for a negative [step].
         * Videos are passed over. Null at the end of the grid.
         */
        @Nullable
        Object next(String id, int step) {
            int direction = step < 0 ? -1 : 1;
            for (int scrolls = 0; ; scrolls++) {
                int at = ids.indexOf(id);
                if (at < 0) return null;
                for (int i = at + direction; i >= 0 && i < ids.size(); i += direction) {
                    if (offered(PinMedia.resolve(pins.get(i)))) return pins.get(i);
                }
                if (scrolls >= FEED_SCROLLS || !scroll(direction)) return null;
            }
        }

        /** Scrolls the grid half a screen on, or back, and reads it again. False when it can't move. */
        private boolean scroll(int direction) {
            ViewGroup at = grid.get();
            if (at == null || !at.isAttachedToWindow() || !at.canScrollVertically(direction)) return false;
            at.scrollBy(0, direction * Math.max(1, at.getHeight() / 2));
            read(direction > 0);
            return true;
        }

        /**
         * A copy of the picture [pin]'s cell shows now, without the title and three-dot button the
         * cell paints under it, or null when its cell is gone or shows another pin.
         */
        @Override
        @Nullable
        public Bitmap preview(@Nullable Object pin) {
            String id = PinMedia.id(pin);
            WeakReference<View> held = id == null ? null : cells.get(id);
            View cell = held == null ? null : held.get();
            if (cell == null || !cell.isAttachedToWindow() || !id.equals(PinMedia.id(PinDownloads.cellPin(cell)))) return null;
            return GridDownloads.picture(cell, PREVIEW_SIDE, PinFacts.imageSize(pin));
        }
    }

    /**
     * The full-screen window: the picture, a spinner while there's none, an X to close, Open pin,
     * and with their switch on, arrows to the pins before and after it.
     */
    static final class Screen extends Dialog implements ZoomView.Moves {
        final ZoomView picture;
        final ProgressBar spinner;
        final View close;
        /** Null over a pin's own page. */
        @Nullable final TextView openPin;
        /** Null with their switch off, or with no pins to move through. */
        @Nullable final View previous;
        @Nullable final View next;
        @Nullable private final Pins pins;
        @Nullable private Object pin;
        @Nullable private PinMedia.Resolution media;
        /** Where the full picture goes when it lands with nothing on the screen yet. */
        @Nullable private RectF landAt;
        /** Bumps with each pin shown, so a picture fetched for an earlier one is dropped. */
        private int shown;
        /** The shown pin's fetch waits for an earlier pin's to land. */
        private boolean waiting;
        /** The screen has left the pin it opened on. */
        private boolean moved;
        /** The volume button whose press moved the screen, so its release goes nowhere; 0 for none. */
        private int heldKey;
        /** A swipe asked for a pin that hasn't come yet, so another swipe waits its turn. */
        private boolean asking;
        /** The spinner turns for that ask alone, so its answer stops it. */
        private boolean spinning;

        Screen(Activity activity, @Nullable Pins pins, boolean offerPin) {
            super(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
            this.pins = pins;
            float density = activity.getResources().getDisplayMetrics().density;
            FrameLayout root = new FrameLayout(activity);
            root.setBackgroundColor(Color.BLACK);
            root.setLayoutDirection(L10n.layoutDirection());

            picture = new ZoomView(activity);
            picture.setContentDescription(L10n.t("Pin image"));
            picture.setMoves(this);
            root.addView(picture, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            spinner = new ProgressBar(activity);
            spinner.setIndeterminate(true);
            root.addView(spinner, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));

            int side = Math.round(48 * density);
            int margin = Math.round(8 * density);
            close = new CloseMark(activity, density);
            close.setContentDescription(L10n.t("Close"));
            close.setOnClickListener(clicked -> dismiss());
            FrameLayout.LayoutParams corner = new FrameLayout.LayoutParams(side, side, Gravity.TOP | Gravity.END);
            corner.setMargins(margin, margin, margin, margin);
            root.addView(close, corner);

            if (offerPin) {
                openPin = new TextView(activity);
                openPin.setText(L10n.t("Open pin"));
                openPin.setTextColor(Color.WHITE);
                openPin.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                openPin.setGravity(Gravity.CENTER);
                openPin.setMinHeight(side);
                openPin.setPadding(Math.round(20 * density), 0, Math.round(20 * density), 0);
                GradientDrawable pill = new GradientDrawable();
                pill.setColor(0x99000000);
                pill.setCornerRadius(side / 2f);
                openPin.setBackground(pill);
                openPin.setClickable(true);
                openPin.setFocusable(true);
                openPin.setOnClickListener(clicked -> openPin());
                FrameLayout.LayoutParams bottom = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
                bottom.setMargins(margin, margin, margin, margin * 3);
                root.addView(openPin, bottom);
            } else {
                openPin = null;
            }

            if (pins != null && arrows()) {
                // `Plain arrows` draws these the way it draws a pin page's (#67).
                boolean plain = PinPageArrows.plain();
                ArrowMark before = new ArrowMark(activity, density, false);
                before.setPlain(plain);
                previous = before;
                previous.setContentDescription(L10n.t("Previous pin"));
                previous.setOnClickListener(clicked -> step(-1));
                root.addView(previous, edge(side, margin, Gravity.START));
                ArrowMark after = new ArrowMark(activity, density, true);
                after.setPlain(plain);
                next = after;
                next.setContentDescription(L10n.t("Next pin"));
                next.setOnClickListener(clicked -> step(1));
                root.addView(next, edge(side, margin, Gravity.END));
            } else {
                previous = null;
                next = null;
            }

            // Pinterest's windows are edge to edge, and a cutout or the navigation bar can sit
            // where the buttons go.
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                int left, top, right, bottom;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    android.graphics.Insets bars = insets.getInsets(
                            WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                    left = bars.left;
                    top = bars.top;
                    right = bars.right;
                    bottom = bars.bottom;
                } else {
                    left = insets.getSystemWindowInsetLeft();
                    top = insets.getSystemWindowInsetTop();
                    right = insets.getSystemWindowInsetRight();
                    bottom = insets.getSystemWindowInsetBottom();
                }
                inset(close, margin + left, margin + top, margin + right, margin);
                if (openPin != null) inset(openPin, margin + left, margin, margin + right, margin * 3 + bottom);
                if (previous != null) inset(previous, margin + left, margin, margin + right, margin);
                if (next != null) inset(next, margin + left, margin, margin + right, margin);
                return insets;
            });

            setContentView(root);
            setCancelable(true);
            Window window = getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            }
        }

        private static FrameLayout.LayoutParams edge(int side, int margin, int gravity) {
            FrameLayout.LayoutParams at = new FrameLayout.LayoutParams(side, side, Gravity.CENTER_VERTICAL | gravity);
            at.setMargins(margin, margin, margin, margin);
            return at;
        }

        private static void inset(View view, int left, int top, int right, int bottom) {
            FrameLayout.LayoutParams at = (FrameLayout.LayoutParams) view.getLayoutParams();
            at.setMargins(left, top, right, bottom);
            view.setLayoutParams(at);
        }

        /** The pin shown now. */
        @Nullable
        Object pin() {
            return pin;
        }

        /**
         * Shows [pin], on [preview] when there is one, and starts fetching its full picture. With
         * no preview, the full picture lands [at] that place on the screen. False when the fetch
         * couldn't start.
         */
        boolean begin(Object pin, PinMedia.Resolution media, @Nullable Bitmap preview, @Nullable RectF at) {
            this.pin = pin;
            this.media = media;
            shown++;
            if (preview != null) {
                picture.setPicture(preview, at);
                spinner.setVisibility(View.GONE);
                landAt = null;
            } else {
                landAt = at;
            }
            return fetch();
        }

        /** Starts the shown pin's fetch, or leaves it waiting for the one in flight. False when it couldn't start. */
        private boolean fetch() {
            PinMedia.Resolution wanted = media;
            if (wanted == null) return false;
            if (!RUNNING.compareAndSet(false, true)) {
                waiting = true;
                return true;
            }
            waiting = false;
            int mine = shown;
            Context app = getContext().getApplicationContext();
            boolean queued = Utils.runOnBackgroundThread(() -> {
                Loaded made = load(app, wanted);
                Utils.runOnMainThread(() -> {
                    RUNNING.set(false);
                    try {
                        landed(mine, made);
                    } catch (Throwable failure) {
                        HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "show viewed picture", failure);
                    }
                });
            });
            if (!queued) RUNNING.set(false);
            return queued;
        }

        /**
         * A fetch is done. A closed screen drops it, and so does one that moved on, which fetches
         * the pin it shows now instead. A missing picture keeps a preview that's showing; with none,
         * the first pin closes the screen and says why, and a later one says why and stays.
         */
        private void landed(int mine, Loaded made) {
            if (!isShowing()) return;
            if (mine != shown) {
                if (waiting && !fetch()) failed(Result.FAILED);
                return;
            }
            if (made.bitmap != null) {
                spinner.setVisibility(View.GONE);
                if (picture.bitmap() == null) picture.setPicture(made.bitmap, landAt);
                else picture.replacePicture(made.bitmap);
                landAt = null;
                return;
            }
            failed(made.result);
        }

        private void failed(Result result) {
            spinner.setVisibility(View.GONE);
            if (picture.bitmap() != null) {
                HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "viewer kept the picture already shown");
                return;
            }
            if (!moved) dismiss();
            report(result);
        }

        /**
         * With `Volume buttons change pins` on and pins to move through, volume down shows the next
         * pin and volume up the one before, and the volume stays as it was.
         */
        @Override
        public boolean onKeyDown(int keyCode, KeyEvent event) {
            int direction = VolumeKeys.direction(keyCode);
            if (direction == 0) return super.onKeyDown(keyCode, event);
            if (event != null && event.getRepeatCount() > 0) return keyCode == heldKey || super.onKeyDown(keyCode, event);
            if (keyCode == heldKey) heldKey = 0;
            if (pins == null || !VolumeKeys.on()) return super.onKeyDown(keyCode, event);
            heldKey = keyCode;
            step(direction);
            HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "volume button moved the viewer");
            return true;
        }

        @Override
        public boolean onKeyUp(int keyCode, KeyEvent event) {
            if (keyCode != 0 && keyCode == heldKey) {
                heldKey = 0;
                return true;
            }
            return super.onKeyUp(keyCode, event);
        }

        /**
         * Moves to the pin after the shown one, or before it for a negative [direction]. A pin the
         * page under the screen still has to load turns the spinner meanwhile.
         */
        @Override
        public void step(int direction) {
            if (asking) return;
            try {
                String id = PinMedia.id(pin);
                if (pins == null || id == null) {
                    moveTo(null);
                    return;
                }
                asking = true;
                pins.next(id, direction, to -> {
                    asking = false;
                    if (!isShowing()) return;
                    if (spinning) spinner.setVisibility(View.GONE);
                    spinning = false;
                    moveTo(to);
                });
                if (asking && spinner.getVisibility() != View.VISIBLE) {
                    spinning = true;
                    spinner.setVisibility(View.VISIBLE);
                }
            } catch (Throwable failure) {
                asking = false;
                HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "move the viewer", failure);
            }
        }

        /** Shows [to], or stays on the shown pin when there's none that way. */
        private void moveTo(@Nullable Object to) {
            try {
                PinMedia.Resolution resolved = PinMedia.resolve(to);
                if (pins == null || to == null || !offered(resolved)) {
                    HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "viewer at the end of its pins");
                    return;
                }
                moved = true;
                Bitmap preview = pins.preview(to);
                if (preview == null) {
                    picture.clearPicture();
                    spinner.setVisibility(View.VISIBLE);
                }
                if (!begin(to, resolved, preview, null)) failed(Result.FAILED);
                HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "viewer moved to another pin");
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "move the viewer", failure);
            }
        }

        /** However the screen closes, the pins it moved through hear of it. */
        @Override
        protected void onStop() {
            super.onStop();
            try {
                if (pins != null) pins.left();
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "leave the viewer", failure);
            }
        }

        /** A swipe up or down. */
        @Override
        public void close() {
            HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "viewer closed by a swipe");
            dismiss();
        }

        /** Opens the shown pin's page in Pinterest, and the screen closes for it. */
        void openPin() {
            String url = PinMedia.pinUrl(pin);
            if (url == null) return;
            Context context = getContext();
            try {
                context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        .addCategory(Intent.CATEGORY_BROWSABLE).setPackage(context.getPackageName())
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            } catch (RuntimeException failure) {
                HookStatus.threw(FamilyNames.LONG_PRESS_DOWNLOAD, "open the viewed pin", failure);
                Utils.showToastLong(L10n.t("Couldn't open this pin."));
                return;
            }
            HookStatus.counted(FamilyNames.LONG_PRESS_DOWNLOAD, "viewer opened the pin");
            dismiss();
        }
    }

    /** A drawn X on a dark disc, so it shows over a white picture too. */
    private static final class CloseMark extends View {
        private final Paint disc = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint cross = new Paint(Paint.ANTI_ALIAS_FLAG);

        CloseMark(Context context, float density) {
            super(context);
            disc.setColor(0x99000000);
            cross.setColor(Color.WHITE);
            cross.setStrokeWidth(2.5f * density);
            cross.setStrokeCap(Paint.Cap.ROUND);
            setClickable(true);
            setFocusable(true);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            canvas.drawCircle(w / 2, h / 2, Math.min(w, h) / 2, disc);
            float inset = Math.min(w, h) * 0.32f;
            canvas.drawLine(inset, inset, w - inset, h - inset, cross);
            canvas.drawLine(w - inset, inset, inset, h - inset, cross);
        }
    }

    /**
     * The picture, fitted and centered, or started where Pinterest showed it. Pinching zooms up to
     * {@link #MOST} times fitted, a drag pans without pulling an edge into the screen, and a double
     * tap zooms in or fits it again. While it's fitted, a sideways swipe asks for another pin and a
     * swipe up or down closes.
     */
    static final class ZoomView extends ImageView {
        static final float MOST = 6f;
        static final float DOUBLE_TAP = 2.5f;
        /** How far a finger has to travel, in dp, for a fling to count as a swipe. */
        static final int SWIPE_DP = 48;

        /** What a swipe on a fitted picture asks of the screen. */
        interface Moves {
            /** The pin after the shown one, or before it for a negative [direction]. */
            void step(int direction);

            void close();
        }

        private final Matrix matrix = new Matrix();
        private final float[] values = new float[9];
        private final ScaleGestureDetector pinch;
        private final GestureDetector gestures;
        @Nullable private Bitmap bitmap;
        /** Where on the screen the picture starts, until it's laid out there. */
        @Nullable private RectF startAt;
        @Nullable private Moves moves;
        private float fit = 1f;
        /** Two fingers touched since the last finger came down, so the lift isn't a swipe. */
        private boolean pinched;

        ZoomView(Context context) {
            super(context);
            setScaleType(ScaleType.MATRIX);
            pinch = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                @Override
                public boolean onScale(ScaleGestureDetector detector) {
                    zoomBy(detector.getScaleFactor(), detector.getFocusX(), detector.getFocusY());
                    return true;
                }
            });
            gestures = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onDown(MotionEvent e) {
                    return true;
                }

                @Override
                public boolean onScroll(@Nullable MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
                    if (pinch.isInProgress()) return false;
                    panBy(-distanceX, -distanceY);
                    return true;
                }

                @Override
                public boolean onDoubleTap(MotionEvent e) {
                    toggle(e.getX(), e.getY());
                    return true;
                }

                @Override
                public boolean onFling(@Nullable MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                    if (pinched || e1 == null) return false;
                    return swiped(e2.getX() - e1.getX(), e2.getY() - e1.getY(), velocityX, velocityY);
                }
            });
        }

        void setMoves(@Nullable Moves moves) {
            this.moves = moves;
        }

        void setPicture(Bitmap picture) {
            setPicture(picture, null);
        }

        /** Shows [picture], laid over [onScreen] when that's given, or fitted. */
        void setPicture(Bitmap picture, @Nullable RectF onScreen) {
            bitmap = picture;
            startAt = onScreen == null || onScreen.isEmpty() ? null : new RectF(onScreen);
            setImageBitmap(picture);
            fitPicture();
        }

        /** Shows nothing, as while the next pin's picture loads. */
        void clearPicture() {
            bitmap = null;
            startAt = null;
            setImageDrawable(null);
        }

        /**
         * Swaps in [larger], the same picture with more pixels. A fitted picture stays fitted; a
         * zoomed one keeps its size and center on the screen, so it only gets sharper.
         */
        void replacePicture(Bitmap larger) {
            Bitmap was = bitmap;
            if (was == null || startAt != null || getWidth() <= 0 || getHeight() <= 0 || !zoomed()) {
                RectF at = startAt;
                setPicture(larger, at);
                return;
            }
            RectF now = shown();
            bitmap = larger;
            setImageBitmap(larger);
            fitPicture();
            float scale = Math.max(fit, Math.min(fit * MOST, now.width() / larger.getWidth()));
            matrix.reset();
            matrix.postScale(scale, scale);
            matrix.postTranslate(now.centerX() - larger.getWidth() * scale / 2f, now.centerY() - larger.getHeight() * scale / 2f);
            keepInside();
        }

        @Nullable
        Bitmap bitmap() {
            return bitmap;
        }

        /** Where the picture sits on the screen now. */
        RectF shown() {
            Bitmap at = bitmap;
            if (at == null) return new RectF();
            RectF rect = new RectF(0, 0, at.getWidth(), at.getHeight());
            matrix.mapRect(rect);
            return rect;
        }

        /** True when the picture is larger than fitted. */
        boolean zoomed() {
            return bitmap != null && scale() > fit * 1.01f;
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            fitPicture();
        }

        private void fitPicture() {
            Bitmap at = bitmap;
            int w = getWidth(), h = getHeight();
            if (at == null || w <= 0 || h <= 0 || at.getWidth() <= 0 || at.getHeight() <= 0) return;
            float scale = Math.min((float) w / at.getWidth(), (float) h / at.getHeight());
            matrix.reset();
            matrix.postScale(scale, scale);
            matrix.postTranslate((w - at.getWidth() * scale) / 2f, (h - at.getHeight() * scale) / 2f);
            fit = scale;
            setImageMatrix(matrix);
            RectF onScreen = startAt;
            if (onScreen != null) {
                startAt = null;
                placeAt(onScreen);
            }
        }

        /**
         * Lays the picture over [onScreen], a place in screen pixels: its width sets the zoom, kept
         * between fitted and {@link #MOST} times that, and its center stays where it was.
         */
        private void placeAt(RectF onScreen) {
            Bitmap at = bitmap;
            if (at == null) return;
            int[] origin = new int[2];
            getLocationOnScreen(origin);
            float scale = Math.max(fit, Math.min(fit * MOST, onScreen.width() / at.getWidth()));
            matrix.reset();
            matrix.postScale(scale, scale);
            matrix.postTranslate(onScreen.centerX() - origin[0] - at.getWidth() * scale / 2f,
                    onScreen.centerY() - origin[1] - at.getHeight() * scale / 2f);
            keepInside();
        }

        private float scale() {
            matrix.getValues(values);
            return values[Matrix.MSCALE_X];
        }

        /** Zooms by [factor] about the point (x, y), kept between fitted and {@link #MOST} times that. */
        void zoomBy(float factor, float x, float y) {
            if (bitmap == null || getWidth() <= 0 || getHeight() <= 0) return;
            float now = scale();
            if (now <= 0) return;
            float target = Math.max(fit, Math.min(fit * MOST, now * factor));
            float by = target / now;
            if (by != 1f) matrix.postScale(by, by, x, y);
            keepInside();
        }

        /** A double tap: fits a zoomed picture again, or zooms a fitted one in about (x, y). */
        void toggle(float x, float y) {
            if (bitmap == null) return;
            if (scale() > fit * 1.01f) fitPicture();
            else zoomBy(DOUBLE_TAP, x, y);
        }

        void panBy(float dx, float dy) {
            if (bitmap == null || getWidth() <= 0 || getHeight() <= 0) return;
            matrix.postTranslate(dx, dy);
            keepInside();
        }

        /**
         * A fling that moved the finger (dx, dy) pixels. On a picture that isn't zoomed, a mostly
         * sideways one moves to the next pin the way it went, mirrored right to left, and a mostly
         * upright one closes. True when it did either.
         */
        boolean swiped(float dx, float dy, float velocityX, float velocityY) {
            Moves to = moves;
            if (to == null || zoomed()) return false;
            float least = SWIPE_DP * getResources().getDisplayMetrics().density;
            if (Math.abs(dx) >= least && Math.abs(dx) > Math.abs(dy) * 1.5f && Math.abs(velocityX) > Math.abs(velocityY)) {
                int direction = dx < 0 ? 1 : -1;
                if (getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) direction = -direction;
                to.step(direction);
                return true;
            }
            if (Math.abs(dy) >= least && Math.abs(dy) > Math.abs(dx) * 1.5f && Math.abs(velocityY) > Math.abs(velocityX)) {
                to.close();
                return true;
            }
            return false;
        }

        /** Centers a side smaller than the screen, and closes any gap at the edges of a larger one. */
        private void keepInside() {
            RectF at = shown();
            float w = getWidth(), h = getHeight();
            float dx = 0, dy = 0;
            if (at.width() <= w) dx = (w - at.width()) / 2f - at.left;
            else if (at.left > 0) dx = -at.left;
            else if (at.right < w) dx = w - at.right;
            if (at.height() <= h) dy = (h - at.height()) / 2f - at.top;
            else if (at.top > 0) dy = -at.top;
            else if (at.bottom < h) dy = h - at.bottom;
            if (dx != 0 || dy != 0) matrix.postTranslate(dx, dy);
            setImageMatrix(matrix);
        }

        @SuppressLint("ClickableViewAccessibility")
        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) pinched = false;
            if (event.getPointerCount() > 1) pinched = true;
            pinch.onTouchEvent(event);
            gestures.onTouchEvent(event);
            return true;
        }
    }
}
