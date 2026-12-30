package app.morphe.extension.syncforreddit.ui.expressive;

import app.morphe.extension.syncforreddit.ui.Ids;
import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.SeekBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * The viewer's controls in the Expressive style, where chosen: the video's position as
 * Material 3 Expressive's slider (a 16dp track, a 4dp handle standing 6dp clear of it at each
 * side), and its round buttons as icon buttons that change shape when pressed.
 */
final class Viewer {
    private Viewer() {}

    private static final String SEEK = "image_gif_seek";
    private static final String[] BUTTONS = {
            "image_options_button", "image_gif_back", "image_gif_volume", "image_hd",
            "image_gif_controls", "image_options_alt_download_button",
            "image_action_comments", "image_action_external", "image_action_copy",
            "image_action_share", "image_action_save",
    };
    /** The details sheet the viewer's three dots pull up. */
    private static final String DETAILS = "image_bottomsheet_content";

    /** Each seek bar's own track and thumb, given back where the style is off. */
    private static final Map<SeekBar, Drawable[]> had = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** The strip the slider sits in, and the padding Sync gave it, given back where the style is off. */
    private static final String SEEK_STRIP = "image_gif_seek_wrapper";
    private static final Map<View, int[]> strips = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** The row of buttons the details sheet peeks with, and its padding before the style. */
    private static final String PEEK = "image_bottomsheet_peek_area";
    private static final Map<View, int[]> rows = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    static boolean nothingWorn() {
        return had.isEmpty() && strips.isEmpty() && rows.isEmpty() && bars.isEmpty() && scales.isEmpty();
    }

    /** An album's overview: each picture's frame, which Sync paints a flat gray square. */
    private static final String TILE = "image_view_wrapper";
    /** The viewer's ground, in the picture's color where *Use colorful backgrounds* is on. */
    private static final String GROUND = "activity_image_root";
    /** Each viewer window's navigation bar color before the style, given back where it is off. */
    private static final Map<View, Integer> bars = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    /** Each album tile's picture and how Sync scaled it. */
    /** The details' bottom padding before the style, given back where it is off. */
    private static final Map<View, Integer> feet = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private static final Map<View, android.widget.ImageView.ScaleType> scales =
            new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    static void dress(Activity activity, View root, boolean on, boolean dark, float density) {
        boolean shown = on && ExpressiveConfig.viewer;
        footInTheGround(activity, root, shown);
        // The album's overview: rounded tiles on the dark container, as the details panel is,
        // where every picture stood on a flat gray square with square corners.
        for (View tile : ExpressiveLook.all(root, TILE)) {
            if (shown) {
                ExpressiveLook.wear(tile, () -> {
                    android.graphics.drawable.GradientDrawable made =
                            new android.graphics.drawable.GradientDrawable();
                    made.setColor(Colors.containerHigh(true));
                    made.setCornerRadius(12 * density);
                    return made;
                });
                if (!tile.getClipToOutline()) {
                    tile.setOutlineProvider(android.view.ViewOutlineProvider.BACKGROUND);
                    tile.setClipToOutline(true);
                }
                // The picture in the middle of its tile, where Sync set it at the top and left
                // the whole of the empty part below it.
                View picture = tile instanceof android.view.ViewGroup
                        && ((android.view.ViewGroup) tile).getChildCount() > 0
                        ? ((android.view.ViewGroup) tile).getChildAt(0) : null;
                if (picture instanceof android.widget.ImageView) {
                    android.widget.ImageView image = (android.widget.ImageView) picture;
                    if (!scales.containsKey(image)) scales.put(image, image.getScaleType());
                    if (image.getScaleType() != android.widget.ImageView.ScaleType.FIT_CENTER) {
                        image.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
                    }
                }
            } else if (ExpressiveLook.wearing(tile)) {
                ExpressiveLook.giveBack(tile);
                tile.setClipToOutline(false);
                View picture = tile instanceof android.view.ViewGroup
                        && ((android.view.ViewGroup) tile).getChildCount() > 0
                        ? ((android.view.ViewGroup) tile).getChildAt(0) : null;
                if (picture instanceof android.widget.ImageView && scales.containsKey(picture)) {
                    ((android.widget.ImageView) picture).setScaleType(scales.remove(picture));
                }
            }
        }
        for (String name : BUTTONS) {
            for (View button : ExpressiveLook.all(root, name)) {
                // Light over the picture: the viewer is dark whatever the app's mode.
                Press.press(button, shown, true, density);
            }
        }
        // No panel under the controls while the sheet is down: they float over the picture, as a
        // player's do. Pulled up for the details, the container fades in as a floating panel
        // rounded all round and inset from the edges, so it never runs into the band Sync leaves
        // above the navigation bar, which read as the panel being cut off.
        float up = 0f;
        for (View sheet : ExpressiveLook.all(root, DETAILS)) {
            if (shown) {
                ExpressiveLook.wear(sheet, () -> new Pane(density));
                up = Math.max(up, pulledUp(sheet));
                if (sheet.getBackground() instanceof Pane) {
                    ((Pane) sheet.getBackground()).show(pulledUp(sheet));
                }
                // Room under the row of actions at the panel's foot, which sat 8dp from the
                // panel's edge against the 24dp the panel keeps everywhere else.
                if (!feet.containsKey(sheet)) feet.put(sheet, sheet.getPaddingBottom());
                int foot = feet.get(sheet) + Math.round(16 * density);
                if (sheet.getPaddingBottom() != foot) {
                    sheet.setPadding(sheet.getPaddingLeft(), sheet.getPaddingTop(),
                            sheet.getPaddingRight(), foot);
                }
            } else {
                ExpressiveLook.giveBack(sheet);
                Integer was = feet.remove(sheet);
                if (was != null) {
                    sheet.setPadding(sheet.getPaddingLeft(), sheet.getPaddingTop(),
                            sheet.getPaddingRight(), was);
                }
            }
        }
        // The slider stands just clear of the buttons: Sync centers its strip on the sheet's top
        // edge with most of its padding above the bar, which put the track inside the row of
        // buttons. Most of that padding is taken away, which lifts the bar to just over them.
        for (View wrapper : ExpressiveLook.all(root, SEEK_STRIP)) {
            if (shown) {
                if (!strips.containsKey(wrapper)) {
                    strips.put(wrapper, new int[] {wrapper.getPaddingLeft(), wrapper.getPaddingTop(),
                            wrapper.getPaddingRight(), wrapper.getPaddingBottom()});
                }
                int[] was = strips.get(wrapper);
                // The strip is centered on the sheet's edge, so padding moves the bar half as
                // far. A little above it brings the bar's foot about 12dp over the buttons'
                // icons: 28dp below left a gap that read as the two being unrelated.
                int above = Math.round(6 * density);
                int below = 0;
                // Its ends in line with the row of buttons, which is brought in from the edges.
                int left = was[0] + Math.round(6 * density);
                int right = was[2] + Math.round(6 * density);
                if (wrapper.getPaddingTop() != above || wrapper.getPaddingBottom() != below
                        || wrapper.getPaddingLeft() != left || wrapper.getPaddingRight() != right) {
                    wrapper.setPadding(left, above, right, below);
                }
                // Sync centers the slider on the sheet's top edge, which is where the panel's
                // edge comes in as the details are pulled up, so the track ran along the
                // panel's border. It rises clear of the panel as the panel fades in: from its
                // middle to the handle's foot 8dp above the edge.
                View bar = wrapper instanceof android.view.ViewGroup
                        && ((android.view.ViewGroup) wrapper).getChildCount() > 0
                        ? ((android.view.ViewGroup) wrapper).getChildAt(0) : null;
                float middle = bar != null ? bar.getTop() + bar.getHeight() / 2f
                        : wrapper.getHeight() / 2f;
                float lift = Math.max(0f, middle + 14 * density - wrapper.getHeight() / 2f
                        + 8 * density);
                float y = -lift * up;
                if (Math.abs(wrapper.getTranslationY() - y) > 0.5f) wrapper.setTranslationY(y);
            } else {
                int[] was = strips.remove(wrapper);
                if (was != null) {
                    wrapper.setPadding(was[0], was[1], was[2], was[3]);
                    wrapper.setTranslationY(0f);
                }
            }
        }
        // The row of buttons, brought in from the screen's edges so the first and last stand
        // inside the details panel rather than against its edge.
        for (View row : ExpressiveLook.all(root, PEEK)) {
            if (shown) {
                if (!rows.containsKey(row)) {
                    rows.put(row, new int[] {row.getPaddingLeft(), row.getPaddingRight()});
                }
                int[] was = rows.get(row);
                int side = Math.round(12 * density);
                if (row.getPaddingLeft() != was[0] + side || row.getPaddingRight() != was[1] + side) {
                    row.setPadding(was[0] + side, row.getPaddingTop(), was[1] + side,
                            row.getPaddingBottom());
                }
            } else {
                int[] was = rows.remove(row);
                if (was != null) {
                    row.setPadding(was[0], row.getPaddingTop(), was[1], row.getPaddingBottom());
                }
            }
        }
        for (View view : ExpressiveLook.all(root, SEEK)) {
            if (!(view instanceof SeekBar)) continue;
            SeekBar seek = (SeekBar) view;
            if (shown) {
                if (seek.getProgressDrawable() instanceof Track) continue;
                if (!had.containsKey(seek)) {
                    had.put(seek, new Drawable[] {seek.getProgressDrawable(), seek.getThumb()});
                }
                Track track = new Track(density);
                Handle handle = new Handle(density);
                track.handle = handle;
                seek.setProgressTintList(null);
                seek.setProgressBackgroundTintList(null);
                seek.setThumbTintList(null);
                seek.setSplitTrack(false);
                seek.setProgressDrawable(track);
                seek.setThumb(handle);
                seek.setThumbOffset(Math.round(2 * density));
            } else {
                Drawable[] was = had.remove(seek);
                if (was != null) {
                    seek.setProgressDrawable(was[0]);
                    seek.setThumb(was[1]);
                }
            }
        }
    }

    /**
     * The navigation bar in the viewer's own ground. Sync clears it for a single picture, and
     * leaves an album's black, which read as a band cut across the foot of the picture's color.
     * Asked each frame, since the ground follows the picture being looked at.
     */
    @SuppressWarnings("deprecation")
    private static void footInTheGround(Activity activity, View root, boolean shown) {
        android.view.Window window = activity.getWindow();
        if (window == null || !Ids.className(activity).startsWith("MultiImage")) return;
        View decor = window.getDecorView();
        if (!shown) {
            Integer was = bars.remove(decor);
            if (was != null) window.setNavigationBarColor(was);
            return;
        }
        View ground = root.findViewById(ExpressiveLook.id(GROUND));
        if (ground == null || !(ground.getBackground() instanceof android.graphics.drawable.ColorDrawable)) return;
        int color = ((android.graphics.drawable.ColorDrawable) ground.getBackground()).getColor() | 0xFF000000;
        if (!bars.containsKey(decor)) bars.put(decor, window.getNavigationBarColor());
        if (window.getNavigationBarColor() != color) window.setNavigationBarColor(color);
    }

    /**
     * How far the details sheet has been pulled up past its row of controls, 0 to 1, reaching
     * 1 well before the top so the panel is there by the time there is anything to read on it.
     */
    private static float pulledUp(View content) {
        if (!(content.getParent() instanceof View) || !(content instanceof android.view.ViewGroup)) return 0;
        View sheet = (View) content.getParent();
        if (!(sheet.getParent() instanceof View)) return 0;
        View holder = (View) sheet.getParent();
        android.view.ViewGroup group = (android.view.ViewGroup) content;
        int peek = group.getChildCount() > 0 ? group.getChildAt(0).getHeight() : 0;
        int travel = sheet.getHeight() - peek;
        if (travel <= 0) return 0;
        float up = (holder.getHeight() - sheet.getTop() - peek) / (float) travel;
        return Math.max(0f, Math.min(1f, up * 3f));
    }

    /** The details' container: nothing while the sheet is down, a floating panel as it comes up. */
    private static final class Pane extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final float density;
        private float shown = -1f;

        Pane(float density) {
            this.density = density;
        }

        void show(float shown) {
            if (Math.abs(shown - this.shown) < 0.004f) return;
            this.shown = shown;
            invalidateSelf();
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            if (shown <= 0f) return;
            Rect bounds = getBounds();
            float inset = 8 * density;
            int color = Colors.containerLow(true);
            paint.setColor(color);
            paint.setAlpha(Math.round(((color >>> 24) & 0xFF) * shown));
            rect.set(bounds.left + inset, bounds.top, bounds.right - inset, bounds.bottom - inset);
            float corner = 28 * density;
            canvas.drawRoundRect(rect, corner, corner, paint);
        }

        @Override
        public void setAlpha(int alpha) {}

        @Override
        public void setColorFilter(@Nullable ColorFilter filter) {}

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** The slider's track: the part played and the rest, each rounded, parted by the handle. */
    private static final class Track extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final float density;
        @Nullable
        Handle handle;

        Track(float density) {
            this.density = density;
        }

        /*
         * Sync moves the slider from a timer about every 30ms, and a GIF's slider counts frames,
         * so a short clip's position arrives in steps a screen drawing 120 times a second shows
         * as jumps. The track is drawn moving at the pace the clip has played since it last
         * started or was moved, worked out over that whole stretch so one late position does not
         * change it, and eases toward each position Sync gives rather than jumping to it. The
         * handle is drawn here at the same place. A step back or a large step forward (a seek or
         * a loop) starts it again from the position given, at the pace it had, and no new
         * position for three times as long as they have been taking (a pause) settles it back on
         * the position given. While playing on it never steps back, and while the slider is held
         * it is drawn exactly where the slider is.
         */
        private int lastLevel = -1;
        private double lastAt;
        private int fromLevel;
        private double fromAt;
        private double gap;
        private float drawnLast = -1;
        private double drawnAt;
        /** The pace worked out before the last seek or loop, which neither of them changes. */
        private double pace;

        private static double now() {
            return System.nanoTime() / 1e6;
        }

        @Override
        protected boolean onLevelChange(int level) {
            double now = now();
            int step = level - lastLevel;
            double took = now - lastAt;
            if (lastLevel < 0 || step < 0 || step > 1500 || took > 500) {
                if (lastAt - fromAt >= 100 && lastLevel > fromLevel) {
                    pace = (lastLevel - fromLevel) / (lastAt - fromAt);
                }
                fromLevel = level;
                fromAt = now;
                gap = 0;
                drawnLast = -1;
            } else {
                gap = gap > 0 ? gap * 0.8 + took * 0.2 : took;
            }
            lastLevel = level;
            lastAt = now;
            invalidateSelf();
            return true;
        }

        /** Where the track is drawn to, as a level out of 10000. */
        private float shown() {
            double now = now();
            Callback holder = getCallback();
            boolean held = holder instanceof android.view.View
                    && ((android.view.View) holder).isPressed();
            double span = lastAt - fromAt;
            double perMs = span >= 100 && lastLevel > fromLevel
                    ? (lastLevel - fromLevel) / span : pace;
            if (held || lastLevel < 0 || perMs <= 0) {
                // Being dragged, or nothing to go on: exactly where the slider is.
                drawnLast = -1;
                return getLevel();
            }
            double since = now - lastAt;
            double patience = Math.max(90, gap * 3);
            double drawn;
            if (since <= patience) {
                double target = lastLevel + perMs * since;
                if (drawnLast < 0) {
                    drawn = target;
                } else {
                    drawn = drawnLast + perMs * (now - drawnAt);
                    drawn += (target - drawn) * 0.12;
                    drawn = Math.max(drawn, drawnLast);
                }
                invalidateSelf();
            } else {
                // Paused: settle back on the position the video stopped at.
                drawn = drawnLast < 0 ? lastLevel : drawnLast + (lastLevel - drawnLast) * 0.25;
                if (Math.abs(drawn - lastLevel) > 1) invalidateSelf();
                else drawn = lastLevel;
            }
            drawnLast = (float) Math.min(10000, drawn);
            drawnAt = now;
            return drawnLast;
        }

        /** The handle, drawn at the track's own position rather than at the step Sync gave. */
        private void drawHandle(Canvas canvas, float at) {
            if (handle == null) return;
            float wide = handle.getIntrinsicWidth();
            float tall = handle.getIntrinsicHeight();
            float middle = getBounds().exactCenterY();
            rect.set(at - wide / 2f, middle - tall / 2f, at + wide / 2f, middle + tall / 2f);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xFFFFFFFF);
            canvas.drawRoundRect(rect, wide / 2f, wide / 2f, paint);
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            float level = shown();
            if (ExpressiveConfig.wavySeek) {
                drawWave(canvas, level);
                return;
            }
            Rect bounds = getBounds();
            float tall = Math.min(16 * density, bounds.height());
            float top = bounds.exactCenterY() - tall / 2f;
            float at = bounds.left + bounds.width() * level / 10000f;
            float clear = 2 * density + 6 * density;
            float round = tall / 2f;
            float inner = 2 * density;
            // Played: round at the start, nearly square where it meets the handle.
            if (at - clear > bounds.left) {
                paint.setColor(0xFFFFFFFF);
                rect.set(bounds.left, top, at - clear, top + tall);
                drawRounded(canvas, rect, round, inner);
            }
            if (at + clear < bounds.right) {
                paint.setColor(0x4DFFFFFF);
                rect.set(at + clear, top, bounds.right, top + tall);
                drawRounded(canvas, rect, inner, round);
            }
            drawHandle(canvas, at);
        }

        private final android.graphics.Path wave = new android.graphics.Path();

        /**
         * Material 3 Expressive's wavy progress: the part played as a wave 4dp thick, moving
         * along as it plays, and the rest as a flat line of the same thickness, parted by the
         * handle as the flat track is. Sync moves the slider every 30ms while a video plays, so
         * the wave moves on its own and stands still while the video is paused (issue #88).
         */
        private void drawWave(Canvas canvas, float level) {
            Rect bounds = getBounds();
            float stroke = 4 * density;
            float amplitude = 3 * density;
            float length = 24 * density;
            float middle = bounds.exactCenterY();
            float at = bounds.left + bounds.width() * level / 10000f;
            float clear = 2 * density + 6 * density;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(stroke);
            paint.setStrokeCap(Paint.Cap.ROUND);
            float start = bounds.left + stroke / 2f;
            float end = at - clear;
            if (end > start) {
                float phase = (android.os.SystemClock.uptimeMillis() % 1200) / 1200f * length;
                wave.reset();
                // The wave eases in from the start, so it leaves the rounded end flat.
                for (float x = start; x <= end; x += density) {
                    float ease = Math.min(1f, (x - start) / length);
                    float y = middle + (float) Math.sin((x - start + phase) / length
                            * 2 * Math.PI) * amplitude * ease;
                    if (x == start) wave.moveTo(x, y);
                    else wave.lineTo(x, y);
                }
                paint.setColor(0xFFFFFFFF);
                canvas.drawPath(wave, paint);
            }
            if (at + clear < bounds.right - stroke / 2f) {
                paint.setColor(0x4DFFFFFF);
                canvas.drawLine(at + clear, middle, bounds.right - stroke / 2f, middle, paint);
            }
            paint.setStyle(Paint.Style.FILL);
            drawHandle(canvas, at);
        }

        private void drawRounded(Canvas canvas, RectF rect, float left, float right) {
            android.graphics.Path path = new android.graphics.Path();
            float l = Math.min(left, rect.width() / 2f);
            float r = Math.min(right, rect.width() / 2f);
            path.addRoundRect(rect, new float[] {l, l, r, r, r, r, l, l},
                    android.graphics.Path.Direction.CW);
            canvas.drawPath(path, paint);
        }

        @Override
        public int getIntrinsicHeight() {
            return Math.round(16 * density);
        }

        @Override
        public void setAlpha(int alpha) {}

        @Override
        public void setColorFilter(@Nullable ColorFilter filter) {}

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** The slider's handle: a bar 4dp wide, taller than the track. */
    private static final class Handle extends Drawable {
        private final float density;

        Handle(float density) {
            this.density = density;
        }

        /**
         * Nothing: the track draws the handle where it draws the position, which moves more
         * smoothly than the slider places its thumb. The thumb is still there to be held.
         */
        @Override
        public void draw(@NonNull Canvas canvas) {}

        @Override
        public int getIntrinsicWidth() {
            return Math.round(4 * density);
        }

        @Override
        public int getIntrinsicHeight() {
            return Math.round(28 * density);
        }

        @Override
        public void setAlpha(int alpha) {}

        @Override
        public void setColorFilter(@Nullable ColorFilter filter) {}

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
