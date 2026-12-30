package app.southstar21.extension.instagram.liquidglass;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.SystemClock;
import android.text.Layout;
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
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.SystemColors;
import app.southstar21.extension.shared.settings.Tr;

import java.util.HashMap;
import java.util.Map;
import java.util.function.IntConsumer;

/**
 * The three styles side by side, each a close-up of the start of its bar over a picture, the one
 * in use ringed. The bars are the real ones: drawn until they've settled, then kept as pictures.
 */
@SuppressLint({"ViewConstructor", "RtlHardcoded"})
public final class StyleChips extends LinearLayout {
    private final Activity activity;
    private final float density;
    private final boolean dark;
    private final Chip[] chips = new Chip[InstagramStyle.NAMES.length];
    private final TextView[] names = new TextView[InstagramStyle.NAMES.length];
    private Fluid.Palette palette;
    private int chosen = -1;

    /** Small ones without names, for a row that opens the page; touches go to the row. */
    public static StyleChips small(Activity activity, Fluid.Palette palette) {
        StyleChips chips = new StyleChips(activity, palette, 48, 48, 15, 0.42f, false);
        chips.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        return chips;
    }

    /** With names, to pick from. */
    public static StyleChips choice(Activity activity, Fluid.Palette palette, IntConsumer onPick) {
        StyleChips chips = new StyleChips(activity, palette, 0, 78, 20, 0.72f, true);
        for (int i = 0; i < chips.chips.length; i++) {
            int style = i;
            View column = (View) chips.chips[i].getParent();
            column.setOnClickListener(v -> onPick.accept(style));
            Fluid.press(column, 0.97f, 0.97f);
        }
        return chips;
    }

    private StyleChips(Activity activity, Fluid.Palette palette, int widthDp, int heightDp, int radiusDp, float scale,
                       boolean named) {
        super(activity);
        this.activity = activity;
        this.palette = palette;
        dark = palette.dark;
        density = activity.getResources().getDisplayMetrics().density;
        for (int i = 0; i < chips.length; i++) {
            LinearLayout column = new LinearLayout(activity);
            column.setOrientation(VERTICAL);
            column.setGravity(Gravity.CENTER_HORIZONTAL);
            chips[i] = new Chip(i, radiusDp * density, scale, named ? 3 : 2);
            int room = 2 * Dims.dp(density, Chip.ROOM_DP);
            column.addView(chips[i], new LayoutParams(widthDp == 0 ? ViewGroup.LayoutParams.MATCH_PARENT
                    : Dims.dp(density, widthDp) + room, Dims.dp(density, heightDp) + room));
            if (named) {
                TextView name = names[i] = Fluid.text(activity, InstagramStyle.NAMES[i], 15, palette.text, Fluid.REGULAR);
                name.setGravity(Gravity.CENTER);
                name.setMaxLines(3);
                name.setBreakStrategy(Layout.BREAK_STRATEGY_BALANCED);
                name.setMinHeight(Dims.dp(density, 44));
                LayoutParams nameLp = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                nameLp.topMargin = Dims.dp(density, 4);
                column.addView(name, nameLp);
            }
            LayoutParams lp = new LayoutParams(widthDp == 0 ? 0 : ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, widthDp == 0 ? 1f : 0f);
            addView(column, lp);
        }
    }

    /** Rings the style in use; {@code animate}: the ring goes over to it. */
    public void setChosen(int style, boolean animate) {
        for (int i = 0; i < chips.length; i++) {
            chips[i].ring(i == style, animate && chosen >= 0);
            if (names[i] == null) continue;
            names[i].setTypeface(i == style ? Fluid.BOLD : Fluid.REGULAR);
            View column = (View) chips[i].getParent();
            column.setContentDescription(Tr.f("%s style", InstagramStyle.name(i)) + (i == style ? Tr.t(", chosen") : ""));
        }
        chosen = style;
    }

    /** The menu's color changed with the style. */
    public void setPalette(Fluid.Palette now) {
        palette = now;
        for (Chip chip : chips) chip.invalidate();
    }

    /** The picture behind the bars, which come with it. */
    public void setPicture(Bitmap picture) {
        for (Chip chip : chips) chip.setPicture(picture);
    }

    /** Another number whenever a setting changed, and with it perhaps how the bars look. */
    public static int looks() {
        return NavbarStyle.get().version;
    }

    private static NavbarStyle look(int style) {
        Map<String, Integer> look = new HashMap<>();
        look.put(LiquidGlassNavBarPatch.SOLID.key, style == InstagramStyle.GLASS ? 0 : 1);
        look.put(LiquidGlassNavBarPatch.EXPRESSIVE.key, style == InstagramStyle.EXPRESSIVE ? 1 : 0);
        return NavbarStyle.withOverrides(look);
    }

    private final class Chip extends FrameLayout {
        /** Between the picture and the view's edge: the ring and the gap inside it. */
        static final int ROOM_DP = 6;

        private final int style;
        private final float radius, scale, ringDp;
        private final FrameLayout inner;
        private final ImageView under;
        private NavbarPreview preview;
        private Bitmap picture;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float ring;
        private ValueAnimator anim;
        private final float[] at = new float[2];
        private final Rect seen = new Rect();
        private boolean queued;

        Chip(int style, float radius, float scale, float ringDp) {
            super(activity);
            this.style = style;
            this.radius = radius;
            this.scale = scale;
            this.ringDp = ringDp;
            setWillNotDraw(false);
            inner = new FrameLayout(activity) {
                @Override
                public boolean onInterceptTouchEvent(MotionEvent ev) {
                    return true;
                }

                @Override
                public boolean onTouchEvent(MotionEvent event) {
                    return false;
                }
            };
            inner.setBackgroundColor(dark ? SystemColors.PREVIEW_DARK : 0xFFE3E5EC);
            inner.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            inner.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
                }
            });
            inner.setClipToOutline(true);
            under = new ImageView(activity);
            under.setScaleType(ImageView.ScaleType.CENTER_CROP);
            inner.addView(under, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            // Kept as a picture: the page scrolls it without drawing the glass again.
            inner.setLayerType(LAYER_TYPE_HARDWARE, null);
            LayoutParams lp = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            int room = Dims.dp(density, ROOM_DP);
            lp.setMargins(room, room, room, room);
            addView(inner, lp);
        }

        void ring(boolean on, boolean animate) {
            float to = on ? 1f : 0f;
            if (anim != null) anim.cancel();
            if (!animate) {
                ring = to;
                invalidate();
                return;
            }
            anim = ValueAnimator.ofFloat(ring, to);
            anim.setDuration(200);
            anim.setInterpolator(Motion.EASE);
            anim.addUpdateListener(a -> {
                ring = (float) a.getAnimatedValue();
                invalidate();
            });
            anim.start();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (ring <= 0f) return;
            float stroke = ringDp * density, half = stroke / 2f;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(stroke);
            paint.setColor(palette.accent);
            paint.setAlpha(Math.round(255 * ring));
            float r = radius + ROOM_DP * density - half;
            canvas.drawRoundRect(half, half, getWidth() - half, getHeight() - half, r, r, paint);
        }

        void setPicture(Bitmap bitmap) {
            picture = bitmap;
            under.setImageBitmap(bitmap);
            watch();
        }

        // Built once it can be seen and the page has come to rest, one a frame.
        private final ViewTreeObserver.OnPreDrawListener watch = this::beforeDraw;

        private boolean beforeDraw() {
            if (preview == null && !queued && picture != null && inner.getWidth() > 0 && getGlobalVisibleRect(seen)) {
                queued = true;
                postDelayed(() -> Builds.enqueue(this::build),
                        Math.max(0, BarCard.slideEndsAt - SystemClock.uptimeMillis()) + 60);
            } else if (preview != null) {
                place();
            }
            return true;
        }

        private boolean watching;

        private void watch() {
            if (watching || !isAttachedToWindow()) return;
            watching = true;
            getViewTreeObserver().addOnPreDrawListener(watch);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            watch();
        }

        @Override
        protected void onDetachedFromWindow() {
            getViewTreeObserver().removeOnPreDrawListener(watch);
            watching = false;
            super.onDetachedFromWindow();
        }

        private void build() {
            queued = false;
            if (preview != null || !isAttachedToWindow()) return;
            preview = NavbarPreview.pictured(activity, look(style), picture);
            preview.setClipToOutline(false);
            preview.setPivotX(0);
            preview.setPivotY(0);
            preview.setScaleX(scale);
            preview.setScaleY(scale);
            // Room under the bar, so it can stand in the middle of the chip.
            ((LayoutParams) preview.bar.getLayoutParams()).bottomMargin = Math.round(inner.getHeight() / scale / 2f);
            preview.setAlpha(0f);
            // Placed by its left edge (see place), whichever way the page runs.
            inner.addView(preview, new LayoutParams(Dims.dp(density, Builds.barWidthDp(activity)),
                    Math.round(inner.getHeight() / scale * 1.8f), Gravity.TOP | Gravity.LEFT));
            preview.animate().alpha(1f).setDuration(Motion.SHORT).start();
        }

        /** The first tab a little to its side of the chip's middle, and the picture never short of an edge. */
        private void place() {
            View tab = preview.bar.getChildAt(0);
            if (tab == null || tab.getWidth() == 0) return;
            View v = ((ViewGroup) tab).getChildAt(0);
            at[0] = v.getWidth() / 2f;
            at[1] = v.getHeight() / 2f;
            while (v != preview) {
                v.getMatrix().mapPoints(at);
                at[0] += v.getLeft();
                at[1] += v.getTop();
                v = (View) v.getParent();
            }
            float side = getLayoutDirection() == LAYOUT_DIRECTION_RTL ? 0.61f : 0.39f;
            float x = inner.getWidth() * side - at[0] * scale, y = inner.getHeight() * 0.51f - at[1] * scale;
            x = Math.min(0f, Math.max(inner.getWidth() - preview.getWidth() * scale, x));
            y = Math.min(0f, Math.max(inner.getHeight() - preview.getHeight() * scale, y));
            if (Math.abs(preview.getTranslationX() - x) > 0.5f) preview.setTranslationX(x);
            if (Math.abs(preview.getTranslationY() - y) > 0.5f) preview.setTranslationY(y);
        }
    }
}
