package app.southstar21.extension.youtubemusic.liquidglass;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Tr;
import app.southstar21.extension.youtubemusic.settings.PatchIcons;

/**
 * The bar and the docked mini player drawn by the app's own glass code, from any look, over
 * generated artwork: nothing of the listener's is on it. A garage's stage, and the picture on its
 * entry card. It draws nothing while at rest.
 *
 * <p>Set the source's {@link NavbarStyle}s anew for a change and call {@link #refresh}; a change to
 * the stored look or the glass style is picked up by itself.
 */
@SuppressLint("ViewConstructor")
final class LookStage extends FrameLayout implements ViewTreeObserver.OnPreDrawListener {
    /** Where the looks come from: the stored one, or a draft. */
    interface Looks {
        NavbarStyle bar();

        NavbarStyle miniPlayer();
    }

    static final Looks STORED = new Looks() {
        @Override
        public NavbarStyle bar() {
            return NavbarStyle.get();
        }

        @Override
        public NavbarStyle miniPlayer() {
            return NavbarStyle.miniPlayer();
        }
    };

    /** Below the pill, as a gesture bar's room is: a swelled drop and its shadow stay in the picture. */
    private static final int NAV_DP = 40;
    private static final int RADIUS_DP = 22;
    private static final String[] TABS = {"Home", "Samples", "Explore", "Library"};
    private static final String[] ICONS = {"home", "reels", "compass", "list"};

    private final float density;
    private final Looks looks;
    private final Artwork artwork;
    private final FrameLayout bar;
    private final LiquidGlassController controller;
    private final TouchRouter router;
    private final Chip chip;
    private final LiquidGlassDrawable chipGlass;
    private final Art art;
    private final LiquidGlassDrawable artGlass;
    private NavbarStyle drawnBar, drawnMini;
    private boolean drawnLightweight;
    private int drawnDock = -1;

    LookStage(Context context, Looks looks) {
        super(context);
        this.looks = looks;
        this.density = context.getResources().getDisplayMetrics().density;
        setClipChildren(false);
        setClipToPadding(false);
        // The tabs and the player keep their sides, as in the app.
        setLayoutDirection(LAYOUT_DIRECTION_LTR);

        artwork = new Artwork(context);
        addView(artwork, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        bar = new FrameLayout(context);
        bar.setPadding(0, 0, 0, dp(NAV_DP));
        LinearLayout strip = new LinearLayout(context);
        for (int i = 0; i < TABS.length; i++) {
            strip.addView(tab(context, Tr.t(TABS[i]), ICONS[i]), new LinearLayout.LayoutParams(0, dp(48), 1f));
        }
        strip.getChildAt(0).setSelected(true);
        bar.addView(strip, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        addView(bar, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));

        controller = new LiquidGlassController(bar, null, false, looks::bar);
        controller.previewDockDp = dockDp();
        controller.install(true);
        // Full glass's blur along the bottom keeps the picture's round corners.
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child instanceof EdgeBlurView) roundBottom(child);
        }
        router = new TouchRouter(super::dispatchTouchEvent, controller.lens());

        chip = new Chip(context);
        chipGlass = new LiquidGlassDrawable(chip, density, looks::miniPlayer);
        chip.setBackground(chipGlass);
        art = new Art(context);
        artGlass = new LiquidGlassDrawable(art, density, looks::miniPlayer);
        art.setBackground(artGlass);
        for (LiquidGlassDrawable g : new LiquidGlassDrawable[]{chipGlass, artGlass}) {
            g.setDark(true);
            g.setSouthstar21(looks.miniPlayer().southstar21);
            g.exclude(bar);
            g.exclude(controller.lens());
        }
        addView(chip, new LayoutParams(0, 0));
        addView(art, new LayoutParams(dp(Dock.WIDTH_DP), dp(Dock.WIDTH_DP)));
    }

    /** A bright picture behind the glass instead of the dark one. */
    void setBright(boolean bright) {
        if (artwork.bright == bright) return;
        artwork.bright = bright;
        artwork.invalidate();
        refresh();
    }

    /** The looks changed: lay out and draw again. */
    void refresh() {
        controller.previewDockDp = dockDp();
        requestLayout();
        controller.look();
        chipGlass.refreshBackdrop();
        artGlass.refreshBackdrop();
        invalidateAll(this);
    }

    /** The chosen look's tile is marked selected: that's the tile's, or every tab here would be. */
    @Override
    public void dispatchSetSelected(boolean selected) {
    }

    private static void invalidateAll(View view) {
        view.invalidate();
        if (view.getBackground() != null) view.getBackground().invalidateSelf();
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) invalidateAll(group.getChildAt(i));
        }
    }

    private void roundBottom(View view) {
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View v, Outline outline) {
                int radius = dp(RADIUS_DP);
                outline.setRoundRect(0, -radius, v.getWidth(), v.getHeight(), radius);
            }
        });
        view.setClipToOutline(true);
    }

    static int dockDp() {
        return Dock.widthDp() > 0 ? Dock.widthDp() + Dock.gapDp() : 0;
    }

    /** As tall as the look needs: the song bar above the pill, the pill, and the room below it. */
    static int heightDp(int barHeightDp, int bottomGapDp, int songHeightDp) {
        return NAV_DP + contentDp(barHeightDp, bottomGapDp, songHeightDp) + 16;
    }

    private static int contentDp(int barHeightDp, int bottomGapDp, int songHeightDp) {
        return bottomGapDp + barHeightDp + 8 + songHeightDp;
    }

    /** How far down from the top the garage's buttons reach, in px; 0 outside a garage. */
    int room;

    /** The least room below the pill, in px, for the swelled drop and its shadow. */
    private int leastNav() {
        NavbarStyle style = looks.bar();
        int swell = LiquidGlassLens.extraTopDp(style.heightDp, style.selectionInsetDp, style.dropScale) / 2 + 8;
        return dp(Math.max(0, swell - style.bottomGapDp));
    }

    /** The least height, in px, of the two rows and the room below them. */
    int solidHeight() {
        return neededHeight() - dp(8) + leastNav();
    }

    /** The two rows and a little room above them, in px, with nothing below the pill's own gap. */
    int neededHeight() {
        NavbarStyle style = looks.bar();
        return dp(contentDp(style.heightDp, style.bottomGapDp, looks.miniPlayer().songHeightDp) + 8);
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        NavbarStyle style = looks.bar();
        int height = dp(heightDp(style.heightDp, style.bottomGapDp, looks.miniPlayer().songHeightDp));
        // A stage given a fixed height keeps it, so it doesn't move under the finger.
        if (MeasureSpec.getMode(heightSpec) == MeasureSpec.EXACTLY) {
            height = MeasureSpec.getSize(heightSpec);
            // In a small picture the look goes in the middle. Else the room below the pill shrinks
            // to keep the garage's buttons clear, but never under what a swelled drop needs.
            int below = height - (neededHeight() - dp(8));
            int top = Math.max(room, dp(8));
            int nav = room == 0 && below > dp(2 * NAV_DP) ? below / 2
                    : Math.max(leastNav(), Math.min(dp(NAV_DP), below - top));
            nav = Math.max(0, Math.min(nav, below - top));
            if (bar.getPaddingBottom() != nav) bar.setPadding(0, 0, 0, nav);
        }
        super.onMeasure(widthSpec, MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnPreDrawListener(this);
    }

    @Override
    protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnPreDrawListener(this);
        glide(false);
        super.onDetachedFromWindow();
    }

    /** Puts the song bar and the art where the pill ended up, and notices a changed look. */
    @Override
    public boolean onPreDraw() {
        NavbarStyle barStyle = looks.bar(), mini = looks.miniPlayer();
        if (barStyle != drawnBar || mini != drawnMini || barStyle.lightweight() != drawnLightweight
                || dockDp() != drawnDock) {
            boolean first = drawnBar == null;
            drawnBar = barStyle;
            drawnMini = mini;
            drawnLightweight = barStyle.lightweight();
            drawnDock = dockDp();
            if (!first) refresh();
        }
        if (!(bar.getBackground() instanceof LiquidGlassDrawable)) return true;
        RectF pill = ((LiquidGlassDrawable) bar.getBackground()).getPill();
        if (pill.width() <= 0 || pill.height() <= 0) return true;

        float pillTop = bar.getTop() + pill.top;
        float left = bar.getLeft() + pill.left;
        float right = bar.getLeft() + pill.right;
        boolean docked = dockDp() > 0;
        if (docked) right += dp(dockDp());
        art.setVisibility(docked ? VISIBLE : GONE);
        place(art, Math.round(right) - dp(Dock.WIDTH_DP),
                Math.round(bar.getTop() + pill.centerY()) - dp(Dock.WIDTH_DP) / 2,
                dp(Dock.WIDTH_DP), dp(Dock.WIDTH_DP));
        int height = dp(mini.songHeightDp);
        place(chip, Math.round(left), Math.round(pillTop) - dp(8) - height, Math.round(right - left), height);
        chip.setVisibility(docked ? VISIBLE : GONE);
        return true;
    }

    /** Places a child directly: it is laid out here, not by the stage's own pass. */
    private void place(View view, int x, int y, int width, int height) {
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        if (lp.width != width || lp.height != height) {
            lp.width = width;
            lp.height = height;
            view.setLayoutParams(lp);
        }
        if (view.getTranslationX() != x - view.getLeft()) view.setTranslationX(x - view.getLeft());
        if (view.getTranslationY() != y - view.getTop()) view.setTranslationY(y - view.getTop());
    }

    private ViewGroup strip() {
        return (ViewGroup) bar.getChildAt(0);
    }

    /** Selects the tab {@code place} along the bar, from 0 (the first) to 1 (the last). */
    void selectTab(float place) {
        select(strip().getChildAt(tabAt(place)));
    }

    private static int tabAt(float place) {
        return Math.max(0, Math.min(TABS.length - 1, Math.round(place * (TABS.length - 1))));
    }

    private void select(View tab) {
        ViewGroup strip = strip();
        for (int i = 0; i < strip.getChildCount(); i++) strip.getChildAt(i).setSelected(strip.getChildAt(i) == tab);
        invalidate();
    }

    /** The pill (with the docked art) in the stage's coordinates; empty before it is laid out. */
    void bar(RectF into) {
        into.setEmpty();
        if (!(bar.getBackground() instanceof LiquidGlassDrawable)) return;
        into.set(((LiquidGlassDrawable) bar.getBackground()).getPill());
        into.offset(bar.getLeft(), bar.getTop());
        into.right += dp(dockDp());
    }

    private static final long GLIDE_CYCLE_MS = 2200;
    private long glideStart;
    private boolean gliding, pressed;
    private float glideX;

    /** Acts out a press and a glide along the bar, over and over, until told to stop. */
    void glide(boolean on) {
        if (gliding == on) return;
        gliding = on;
        removeCallbacks(glideStep);
        if (on) {
            glideStart = android.os.SystemClock.uptimeMillis();
            post(glideStep);
        } else if (pressed) {
            pressed = false;
            controller.lens().endDrag(glideX);
        }
    }

    private final Runnable glideStep = new Runnable() {
        @Override
        public void run() {
            if (!gliding) return;
            long time = android.os.SystemClock.uptimeMillis() - glideStart;
            boolean back = time / GLIDE_CYCLE_MS % 2 == 1;
            long at = time % GLIDE_CYCLE_MS;
            float from = centerOf(tabAt(back ? 0.7f : 0.3f)), to = centerOf(tabAt(back ? 0.3f : 0.7f));
            // Pressed for a moment, a glide, a moment held at the end, then let go.
            if (at >= 200 && at < 1400) {
                float t = Math.max(0f, Math.min(1f, (at - 450) / 700f));
                glideX = from + (to - from) * t * t * (3 - 2 * t);
                if (!pressed) {
                    pressed = true;
                    controller.lens().beginPress(from);
                } else if (t > 0f) {
                    controller.lens().dragTo(glideX);
                }
            } else if (pressed) {
                pressed = false;
                controller.lens().endDrag(glideX);
            }
            postDelayed(this, 16);
        }
    };

    /** A tab's middle, in the lens's coordinates (the bar's). */
    private float centerOf(int index) {
        View tab = strip().getChildAt(index);
        return strip().getLeft() + tab.getLeft() + tab.getWidth() / 2f;
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN && getParent() != null
                && event.getY() >= bar.getTop() && event.getY() <= bar.getBottom() - bar.getPaddingBottom()) {
            // A drag along the bar is the lens's, not the page's scroll.
            getParent().requestDisallowInterceptTouchEvent(true);
        }
        return router.dispatchTouchEvent(event);
    }

    private View tab(Context context, String label, String icon) {
        LinearLayout tab = new LinearLayout(context);
        tab.setOrientation(LinearLayout.VERTICAL);
        tab.setGravity(Gravity.CENTER);
        ImageView image = new ImageView(context);
        image.setImageDrawable(PatchIcons.line(icon, Color.WHITE, density, 22, 1.8f));
        tab.addView(image, new LinearLayout.LayoutParams(dp(24), dp(24)));
        TextView text = new TextView(context);
        text.setText(label);
        text.setSingleLine(true);
        text.setEllipsize(TextUtils.TruncateAt.END);
        text.setTextColor(Color.WHITE);
        text.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10.5f);
        text.setIncludeFontPadding(false);
        text.setGravity(Gravity.CENTER);
        tab.addView(text);
        tab.setSoundEffectsEnabled(false);
        tab.setOnClickListener(this::select);
        return tab;
    }

    private int dp(int value) {
        return Dims.dp(density, value);
    }

    /** The song bar: a made-up title and the three buttons, on its glass. */
    private final class Chip extends LinearLayout {
        Chip(Context context) {
            super(context);
            setGravity(Gravity.CENTER_VERTICAL);
            setPadding(0, 0, dp(4), 0);
            TextView title = new TextView(context);
            title.setText("Night drive \u2022 Paper Lanterns");
            title.setSingleLine(true);
            title.setEllipsize(TextUtils.TruncateAt.END);
            title.setIncludeFontPadding(false);
            title.setPadding(dp(16), 0, dp(8), 0);
            title.setTextColor(Color.WHITE);
            // In dp: the song bar's height is fixed, so large text mustn't outgrow it here.
            title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            addView(title, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
            for (int kind : new int[]{MiniPlayerGlyph.PREVIOUS, MiniPlayerGlyph.PLAY, MiniPlayerGlyph.NEXT}) {
                ImageView button = new ImageView(context);
                button.setImageDrawable(new MiniPlayerGlyph(density, kind));
                button.setScaleType(ImageView.ScaleType.CENTER);
                addView(button, new LayoutParams(dp(48), dp(48)));
            }
        }
    }

    /** The docked art: a generated cover, round, with the progress ring. */
    private final class Art extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF ring = new RectF();

        Art(Context context) {
            super(context);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float cx = getWidth() / 2f, cy = getHeight() / 2f, r = 28 * density;
            paint.setShader(new LinearGradient(cx - r, cy - r, cx + r, cy + r,
                    0xFFFFB86B, 0xFF7B4DD8, Shader.TileMode.CLAMP));
            canvas.drawCircle(cx, cy, r, paint);
            paint.setShader(null);
            paint.setColor(0x66FFFFFF);
            canvas.drawCircle(cx + r * 0.25f, cy - r * 0.2f, r * 0.32f, paint);
            paint.setColor(Color.BLACK);
            float out = r + MiniPlayerGlass.RING_GAP_DP * density;
            ring.set(cx - out, cy - out, cx + out, cy + out);
            MiniPlayerBackground.drawRing(canvas, ringPaint, ring, density, looks.miniPlayer().ring, 0.36f, 1f);
        }
    }

    /** What the glass looks through: hills under a sun and a few album-like shapes, drawn. */
    private final class Artwork extends View {
        boolean bright;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        Artwork(Context context) {
            super(context);
            setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), RADIUS_DP * density);
                }
            });
            // Only the picture has round corners: the glass over it may swell past them.
            setClipToOutline(true);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            paint.setShader(new LinearGradient(0, 0, w * 0.6f, h,
                    bright ? 0xFFBDE8FF : 0xFF1B1F4B, bright ? 0xFFFFE3C2 : 0xFF5A1E5C, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(null);
            paint.setColor(bright ? 0xFFFF8A5B : 0xFFFF6F91);
            canvas.drawCircle(w * 0.74f, h * 0.36f, h * 0.19f, paint);
            hill(canvas, bright ? 0xFF4FB0A5 : 0xFF274C77, h * 0.62f, h * 0.20f);
            hill(canvas, bright ? 0xFF2F7D7A : 0xFF142E4E, h * 0.78f, -h * 0.14f);
            int[] tiles = {0xFFFFD166, 0xFFEF476F, 0xFF06D6A0, 0xFF4CC9F0, 0xFFB388FF};
            float size = w / 7f;
            for (int i = 0; i < tiles.length; i++) {
                paint.setColor(tiles[i]);
                float x = size * 0.35f + i * (size * 1.32f);
                float y = h - size * 1.25f - (i % 2) * size * 0.35f;
                canvas.drawRoundRect(x, y, x + size, y + size, size * 0.18f, size * 0.18f, paint);
            }
        }

        private void hill(Canvas canvas, int color, float base, float rise) {
            float w = getWidth(), h = getHeight();
            path.rewind();
            path.moveTo(0, base);
            path.cubicTo(w * 0.3f, base - rise, w * 0.6f, base + rise, w, base - rise / 2);
            path.lineTo(w, h);
            path.lineTo(0, h);
            path.close();
            paint.setColor(color);
            canvas.drawPath(path, paint);
        }
    }
}
