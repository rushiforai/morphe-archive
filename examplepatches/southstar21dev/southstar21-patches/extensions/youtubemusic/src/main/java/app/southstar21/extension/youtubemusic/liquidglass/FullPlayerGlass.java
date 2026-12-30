package app.southstar21.extension.youtubemusic.liquidglass;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import app.southstar21.extension.shared.liquidglass.Spring;
import java.util.ArrayList;

import app.southstar21.extension.youtubemusic.Res;
import app.southstar21.extension.youtubemusic.player.PlaybackSpeed;
import app.southstar21.extension.youtubemusic.player.PlayerTweaksPatch;

/**
 * The full player in glass: the collapse, cast, Ask Music and menu buttons and the previous,
 * play/pause and next buttons as two rows of liquid glass ({@link JellyGlass}: drops that
 * swell, stretch, wobble and melt together under the finger; a white play icon instead of
 * YouTube Music's white disc), a glass sheen over the like / lyrics / comments chips and the
 * song/video switch, and a queue sheet with rounded glass edges. The blurred album art behind
 * it all is drawn by the page's background (see {@link MiniPlayerGlass}).
 * <p>
 * YouTube Music builds the player's views once and keeps them, but may set their backgrounds
 * again; {@link #apply(boolean, long)} runs every frame the full player shows and puts ours back.
 */
final class FullPlayerGlass implements TouchRouter.Watcher {
    private static final ColorStateList WHITE = ColorStateList.valueOf(Color.WHITE);
    private final ViewGroup page;
    private final float density;
    private final int collapseId, menuId, castId, askId, toggleId, previousId, nextId, playId;
    private final int actionBarId, sheetId, topControlsId, controlsId;
    /** The action bar's chips, and the hosts that have a sheen. */
    private final ArrayList<View> chips = new ArrayList<>();
    private final ArrayList<View> sheened = new ArrayList<>();
    private final java.util.HashMap<View, Glass> sheens = new java.util.HashMap<>();
    private final int[] location = new int[2];
    private final FullScreenCover cover;
    private final JellyGlass topRow, controlsRow, switchGlass;
    private final SwitchThumb thumb;
    private final int songIconId, videoIconId, songTextId, videoTextId;
    /** Found views, looked up again after a layout pass (each lookup walks the page). */
    private View top, controls, toggle, sheet, bar;
    private boolean active;
    private long lastFind;

    FullPlayerGlass(Activity activity, ViewGroup page, JellyGlass.Backdrop backdrop, FullScreenCover cover) {
        this.page = page;
        this.cover = cover;
        this.density = page.getResources().getDisplayMetrics().density;
        collapseId = Res.id(activity, "player_collapse_button");
        menuId = Res.id(activity, "contextual_menu");
        castId = Res.id(activity, "cast_button_container");
        // Ask Music, the sparkle between cast and the menu (newer versions).
        askId = Res.firstId(activity, "ask_music_global_entry_button", "ask_music_global_entry_button_container");
        toggleId = Res.id(activity, "audio_video_switch_toggle");
        previousId = Res.id(activity, "player_control_previous_button");
        nextId = Res.id(activity, "player_control_next_button");
        playId = Res.id(activity, "player_control_play_pause_replay_button");
        actionBarId = Res.id(activity, "video_action_bar");
        sheetId = Res.id(activity, "player_bottom_sheet");
        topControlsId = Res.id(activity, "player_top_controls");
        controlsId = Res.id(activity, "music_playback_controls");
        float d = density;
        topRow = new JellyGlass(page, d, backdrop,
                new JellyGlass.Drop(collapseId, 40 * d, 0.06f),
                new JellyGlass.Drop(castId, 40 * d, 0.06f),
                new JellyGlass.Drop(askId, 40 * d, 0.06f),
                new JellyGlass.Drop(menuId, 40 * d, 0.06f),
                new JellyGlass.Drop(PlaybackSpeed.BUTTON_ID, 40 * d, 0.06f));
        controlsRow = new JellyGlass(page, d, backdrop,
                new JellyGlass.Drop(previousId, 56 * d, 0.06f),
                new JellyGlass.Drop(playId, 72 * d, 0.12f),
                new JellyGlass.Drop(nextId, 56 * d, 0.06f)).melting();
        songIconId = Res.id(activity, "song_icon");
        videoIconId = Res.id(activity, "video_icon");
        // The switch's words, in place of its icons (some of YouTube Music 9.35.54's players).
        songTextId = Res.id(activity, "song_text");
        videoTextId = Res.id(activity, "video_text");
        thumb = new SwitchThumb();
        // The song/video switch: its pill liquid glass in place of YouTube Music's dark one, and
        // a brighter glass thumb under the chosen icon.
        switchGlass = new JellyGlass(page, d, backdrop, JellyGlass.Drop.filling(toggleId, 0.04f))
                .decor(thumb).replacingOriginal();
        TouchRouter.watch(this);
    }

    /** The full player is closing: the drops stop listening to touches. */
    void hide() {
        if (active) page(0f);
        active = false;
        topRow.release();
        controlsRow.release();
    }

    @Override
    public void onTouch(android.view.MotionEvent event) {
        if (!active) return;
        // The queue sheet, pulled up, covers the buttons.
        View s = sheet;
        if (s != null && s.isShown()) {
            s.getLocationOnScreen(location);
            if (event.getRawY() >= location[1] && event.getActionMasked() == android.view.MotionEvent.ACTION_DOWN) {
                return;
            }
        }
        topRow.onTouch(event);
        controlsRow.onTouch(event);
        // Not the switch: it stays still under the finger, only its thumb slides.
    }

    /** The page's backdrop was redrawn: the glass shows it. */
    void backdropChanged() {
        topRow.backdropChanged();
        controlsRow.backdropChanged();
        switchGlass.backdropChanged();
    }

    /** How far up the player is, 0..1: in Jelly mode its buttons part as it opens. */
    void page(float progress) {
        controlsRow.page(progress);
    }

    /** Puts the glass on the full player's parts; cheap when it's all in place already. */
    void apply(boolean relayout, long now) {
        active = true;
        boolean toggleLost = (toggle == null || !toggle.isShown()) && now - lastFind > 500;
        if (relayout || top == null || !top.isAttachedToWindow() || toggleLost) {
            lastFind = now;
            // YouTube Music keeps hidden copies of these buttons elsewhere on the page (the video
            // overlay), found first by id: look inside the visible bars.
            top = find(topControlsId);
            controls = find(controlsId);
            toggle = findShown(page, toggleId);
            sheet = find(sheetId);
            bar = find(actionBarId);
            relayout = true;
        }
        topRow.apply(top instanceof ViewGroup ? (ViewGroup) top : null, relayout);
        controlsRow.size(PlayerTweaksPatch.buttonScale());
        controlsRow.apply(controls instanceof ViewGroup ? (ViewGroup) controls : null, relayout);
        View play = find(controls, playId);
        if (play instanceof ImageView) {
            // YouTube Music's icon is dark, for its white disc: white on the glass.
            ImageView image = (ImageView) play;
            if (image.getImageTintList() != WHITE) image.setImageTintList(WHITE);
        }
        switchGlass.apply(toggle instanceof ViewGroup ? (ViewGroup) toggle : null, relayout);
        if (toggle != null) {
            // The rim of earlier versions: the switch is glass itself now.
            if (toggle.getForeground() instanceof Glass) toggle.setForeground(null);
            hideOwnThumb(toggle);
            thumb.update((ViewGroup) toggle);
        }
        sheet(sheet);
        chips(bar);
    }

    /** YouTube Music's own thumb, made clear, and the switch it belongs to. */
    private Drawable ownThumb;
    private View ownThumbOf;

    /**
     * The switch paints its grey thumb itself, from a GradientDrawable it keeps (and slides with
     * an animator), not from its background: found by type and made clear, under the glass one.
     */
    private void hideOwnThumb(View toggle) {
        if (toggle != ownThumbOf) {
            ownThumbOf = toggle;
            ownThumb = null;
            try {
                for (java.lang.reflect.Field f : toggle.getClass().getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
                            || !Drawable.class.isAssignableFrom(f.getType())) continue;
                    f.setAccessible(true);
                    Object value = f.get(toggle);
                    if (value instanceof android.graphics.drawable.GradientDrawable) {
                        ownThumb = (Drawable) value;
                        break;
                    }
                }
            } catch (Throwable ignored) {
                // Another version: its thumb shows under the glass one.
            }
        }
        if (ownThumb != null && ownThumb.getAlpha() != 0) {
            ownThumb.setAlpha(0);
            toggle.invalidate();
        }
    }

    /** The view with {@code id} that's on screen: YouTube Music keeps hidden copies of some. */
    private static View findShown(View view, int id) {
        if (id == 0) return null;
        if (view.getId() == id && view.isShown()) return view;
        if (!(view instanceof ViewGroup) || view.getVisibility() != View.VISIBLE) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View found = findShown(group.getChildAt(i), id);
            if (found != null) return found;
        }
        return null;
    }

    private View find(int id) {
        return id == 0 ? null : page.findViewById(id);
    }

    private static View find(View parent, int id) {
        return parent == null || id == 0 ? null : parent.findViewById(id);
    }

    /**
     * The queue sheet keeps YouTube Music's color, with rounded tops and a glass rim; with the album
     * art across the screen, the page's blurred cover goes on in it.
     */
    private void sheet(View sheet) {
        if (sheet == null) return;
        Drawable bg = sheet.getBackground();
        if (!(bg instanceof SheetBackground)) {
            int color = 0xFF1C1B1F;
            if (bg instanceof ColorDrawable) {
                color = ((ColorDrawable) bg).getColor();
            } else if (bg instanceof android.graphics.drawable.GradientDrawable
                    && ((android.graphics.drawable.GradientDrawable) bg).getColor() != null) {
                color = ((android.graphics.drawable.GradientDrawable) bg).getColor().getDefaultColor();
            }
            sheet.setBackground(bg = new SheetBackground(color, 28 * density, density, cover));
        }
        ((SheetBackground) bg).at(Math.round(sheet.getTop() + sheet.getTranslationY()));
        // Its tab strip paints the same color square over the rounded corners.
        if (sheet instanceof ViewGroup) clearTabStrip((ViewGroup) sheet, 0);
    }

    private void clearTabStrip(ViewGroup group, int depth) {
        if (depth > 3) return;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getClass().getName().endsWith("TabLayout")) {
                if (child.getBackground() instanceof ColorDrawable) child.setBackground(null);
                return;
            }
            if (child instanceof ViewGroup) clearTabStrip((ViewGroup) child, depth + 1);
        }
    }

    /**
     * YouTube Music draws its chips itself (Litho), with no view background to replace: the
     * sheen is in each chip host's own overlay, so it moves, scrolls and shrinks on press with
     * the chip in the same frame (drawn over the row, following the chips, it lagged a frame:
     * a loose outline). Litho reuses hosts as the row scrolls, so the chips are checked every
     * frame (a handful of views): a host that's no longer a chip loses its sheen at once, and
     * a new one gets it at once, with no flashing.
     */
    private void chips(View bar) {
        if (!(bar instanceof ViewGroup) || bar.getWidth() == 0) return;
        chips.clear();
        findChips((ViewGroup) bar, 0);
        for (int i = sheened.size() - 1; i >= 0; i--) {
            View old = sheened.get(i);
            if (!chips.contains(old)) {
                Glass g = sheens.remove(old);
                if (g != null) old.getOverlay().remove(g);
                sheened.remove(i);
            }
        }
        for (View chip : chips) {
            Glass g = sheens.get(chip);
            if (g == null) {
                g = new Glass(Glass.CAPSULE, 0, 0);
                sheens.put(chip, g);
                sheened.add(chip);
                chip.getOverlay().add(g);
            }
            Rect b = g.getBounds();
            if (b.width() != chip.getWidth() || b.height() != chip.getHeight()) {
                g.setBounds(0, 0, chip.getWidth(), chip.getHeight());
            }
            // Earlier versions put it in the foreground.
            if (chip.getForeground() instanceof Glass) chip.setForeground(null);
        }
    }

    /** A chip: a component host inside another, pill sized (30 to 48dp tall). */
    private void findChips(ViewGroup group, int depth) {
        if (depth > 8) return;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE) continue;
            float h = child.getHeight() / density;
            if (child.getClass().getSimpleName().equals("ComponentHost")
                    && group.getClass().getSimpleName().equals("ComponentHost")
                    && h >= 30 && h <= 48 && child.getWidth() > child.getHeight()) {
                chips.add(child);
                continue;
            }
            if (child instanceof ViewGroup) findChips((ViewGroup) child, depth + 1);
        }
    }

    /**
     * The switch's thumb: a brighter glass capsule under the chosen icon or word (the one YouTube
     * Music's own thumb is on), sliding to the other without overshoot or wobble.
     */
    private final class SwitchThumb extends Drawable {
        private final Spring x = new Spring(420f, 1f, 0.3f);
        private final Glass glass = new Glass(Glass.CAPSULE, 0, Glass.STRONG_FILL);
        private float width, height;
        private boolean placed;
        private long last;
        private View host;

        /** Follows YouTube Music's choice; moves the spring on a frame. */
        void update(ViewGroup toggle) {
            host = toggle;
            View chosen = chosen(toggle);
            if (chosen == null) return;
            float target = chosen.getLeft() + chosen.getWidth() / 2f;
            width = chosen.getWidth();
            height = toggle.getHeight();
            long now = System.nanoTime();
            if (!placed) {
                placed = true;
                x.snap(target);
                last = now;
                toggle.invalidate();
                return;
            }
            x.target = target;
            if (x.isAtRest()) {
                last = now;
                return;
            }
            x.step(Math.min(1f / 30f, (now - last) / 1e9f));
            last = now;
            toggle.invalidate();
        }

        /** The chosen icon or word, or null while that can't be told. */
        private View chosen(ViewGroup toggle) {
            View song = find(toggle, songIconId), video = find(toggle, videoIconId);
            boolean icons = song instanceof ImageView && video instanceof ImageView;
            if (!icons) {
                song = find(toggle, songTextId);
                video = find(toggle, videoTextId);
            }
            if (song == null || video == null || song.getWidth() == 0 || video.getWidth() == 0) return null;
            Drawable own = toggle == ownThumbOf ? ownThumb : null;
            if (own == null || own.getBounds().isEmpty()) {
                // The full-screen look tints both: no telling them apart by that.
                if (!icons) return null;
                boolean songTinted = ((ImageView) song).getImageTintList() != null;
                boolean videoTinted = ((ImageView) video).getImageTintList() != null;
                return songTinted == videoTinted ? null : songTinted ? video : song;
            }
            float center = own.getBounds().exactCenterX();
            float toSong = Math.abs(center - (song.getLeft() + song.getRight()) / 2f);
            float toVideo = Math.abs(center - (video.getLeft() + video.getRight()) / 2f);
            return toVideo < toSong ? video : song;
        }

        @Override
        public void draw(Canvas canvas) {
            if (!placed || width <= 0f || host == null) return;
            float inset = 4 * density;
            float w = width - 2 * inset, h = height - 2 * inset;
            glass.setBounds(Math.round(x.value - w / 2f), Math.round((height - h) / 2f),
                    Math.round(x.value + w / 2f), Math.round((height + h) / 2f));
            glass.draw(canvas);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /**
     * Glass on the player's dark, album tinted background: a light translucent fill (none for
     * a sheen), a rim bright at the top and fading down, and a soft highlight across the top.
     */
    static final class Glass extends Drawable {
        static final int CIRCLE = 0, CAPSULE = 1;
        /** TINTED: the dark glass material, for a pill that must read over light covers too. */
        static final int NONE = 0, FILL = 1, STRONG_FILL = 2, TINTED = 3;
        private final int shape;
        /** CIRCLE: the disc's diameter in px, centered (0 = the bounds' smaller side). */
        private final int size;
        private final int fill;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint shinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private int shaderTop = Integer.MIN_VALUE, shaderHeight, shaderLeft;
        /** Bright where the edge faces the light (top left), fainter opposite. */
        static final int[] RIM_COLORS = {0x99FFFFFF, 0x12FFFFFF, 0x12FFFFFF, 0x5CFFFFFF};
        static final float[] RIM_STOPS = {0f, 0.4f, 0.6f, 1f};

        /** The rim's width for glass {@code height} px tall. */
        static float stroke(float height) {
            return Math.max(1f, Math.min(2.5f, 0.9f * Math.max(1f, height / 40f)));
        }

        /** How strong the painted fill is of a button whose full glass has {@code fill}, 0..1. */
        static float fillOf(float fill) {
            return (fill > 0.1f ? 0x24 : 0x14) / 255f;
        }

        Glass(int shape, int size, int fill) {
            this.shape = shape;
            this.size = size;
            this.fill = fill;
            fillPaint.setColor(fill == TINTED ? 0x730C0E11 : fill == STRONG_FILL ? 0x24FFFFFF : fill == FILL ? 0x14FFFFFF : 0);
            rimPaint.setStyle(Paint.Style.STROKE);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            if (shape == CIRCLE) {
                float d = size > 0 ? Math.min(size, Math.min(b.width(), b.height())) : Math.min(b.width(), b.height());
                rect.set(b.exactCenterX() - d / 2f, b.exactCenterY() - d / 2f, b.exactCenterX() + d / 2f, b.exactCenterY() + d / 2f);
            } else {
                rect.set(b);
            }
            float stroke = stroke(rect.height());
            rimPaint.setStrokeWidth(stroke);
            int top = Math.round(rect.top), h = Math.max(1, Math.round(rect.height()));
            int left = Math.round(rect.left);
            if (top != shaderTop || h != shaderHeight || left != shaderLeft) {
                shaderLeft = left;
                shaderTop = top;
                shaderHeight = h;
                float span = Math.min(rect.width(), rect.height());
                rimPaint.setShader(new LinearGradient(rect.left, rect.top, rect.left + span, rect.top + span,
                        RIM_COLORS, RIM_STOPS, Shader.TileMode.CLAMP));
                shinePaint.setShader(new LinearGradient(0, rect.top, 0, rect.top + rect.height() * 0.55f,
                        0x1FFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
            }
            float r = rect.height() / 2f;
            if (fill != NONE) canvas.drawRoundRect(rect, r, r, fillPaint);
            canvas.drawRoundRect(rect, r, r, shinePaint);
            rect.inset(stroke / 2f, stroke / 2f);
            canvas.drawRoundRect(rect, r, r, rimPaint);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** The queue sheet: YouTube Music's color with rounded top corners and a glass rim along the top. */
    private static final class SheetBackground extends Drawable {
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float radius;
        private final RectF rect = new RectF();
        private final android.graphics.Path path = new android.graphics.Path();
        private final FullScreenCover cover;
        private int top, version = -1;

        SheetBackground(int color, float radius, float density, FullScreenCover cover) {
            this.cover = cover;
            this.radius = radius;
            fillPaint.setColor(color);
            rimPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setStrokeWidth(Math.max(1f, density));
        }

        /** The sheet is {@code top} down the page: drawn again if what it shows of the cover changed. */
        void at(int top) {
            if (version == cover.sheetVersion() && (this.top == top || !cover.inSheet())) return;
            this.top = top;
            version = cover.sheetVersion();
            invalidateSelf();
        }

        @Override
        protected void onBoundsChange(Rect bounds) {
            rect.set(bounds);
            path.reset();
            float[] radii = {radius, radius, radius, radius, 0, 0, 0, 0};
            path.addRoundRect(rect, radii, android.graphics.Path.Direction.CW);
            rimPaint.setShader(new LinearGradient(0, bounds.top, 0, bounds.top + radius * 1.5f,
                    0x55FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        }

        @Override
        public void draw(Canvas canvas) {
            canvas.drawPath(path, fillPaint);
            cover.drawSheet(canvas, path, top);
            canvas.drawPath(path, rimPaint);
        }

        @Override
        public void setAlpha(int alpha) {
            fillPaint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }

        @Override
        public boolean getPadding(Rect padding) {
            padding.set(0, 0, 0, 0);
            return false;
        }
    }
}
