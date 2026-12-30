package app.southstar21.extension.instagram.liquidglass;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;

import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.SystemColors;

/**
 * A look as a small picture: the whole bar, the real one, over the garage's picture, with a ring
 * when it's the one in the garage. The bar is built once it can be seen, one a frame, draws until
 * it has settled and is kept as a picture after that.
 */
@SuppressLint({"ViewConstructor", "RtlHardcoded"})
final class GarageTile extends FrameLayout {
    /** Between the picture and the view's edge: the ring and the gap inside it. */
    static final int ROOM_DP = 6;
    private static final int RADIUS_DP = 20;

    private final Activity activity;
    private final Fluid.Palette pal;
    private final NavbarStyle style;
    private final float density;
    private final FrameLayout inner;
    private final ImageView under;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Rect seen = new Rect();
    private NavbarPreview preview;
    private Bitmap picture;
    private boolean queued, set;
    private float ring;
    private ValueAnimator anim;

    GarageTile(Activity activity, Fluid.Palette pal, NavbarStyle style) {
        super(activity);
        this.activity = activity;
        this.pal = pal;
        this.style = style;
        density = activity.getResources().getDisplayMetrics().density;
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
        inner.setBackgroundColor(pal.dark ? SystemColors.PREVIEW_DARK : 0xFFE3E5EC);
        inner.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        inner.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), RADIUS_DP * density);
            }
        });
        inner.setClipToOutline(true);
        inner.setLayerType(LAYER_TYPE_HARDWARE, null);
        under = new ImageView(activity);
        under.setScaleType(ImageView.ScaleType.CENTER_CROP);
        inner.addView(under, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LayoutParams lp = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        int room = Dims.dp(density, ROOM_DP);
        lp.setMargins(room, room, room, room);
        addView(inner, lp);
    }

    void setPicture(Bitmap bitmap) {
        picture = bitmap;
        under.setImageBitmap(bitmap);
        if (preview != null) preview.setPicture(bitmap);
        invalidate();
    }

    void ring(boolean on) {
        if (set && isSelected() == on) return;
        boolean animate = set;
        set = true;
        setSelected(on);
        if (anim != null) anim.cancel();
        if (!animate) {
            ring = on ? 1f : 0f;
            invalidate();
            return;
        }
        anim = ValueAnimator.ofFloat(ring, on ? 1f : 0f);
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
        float stroke = 3 * density, half = stroke / 2f, r = (RADIUS_DP + ROOM_DP) * density - half;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(stroke);
        paint.setColor(pal.accent);
        paint.setAlpha(Math.round(255 * ring));
        canvas.drawRoundRect(half, half, getWidth() - half, getHeight() - half, r, r, paint);
    }

    private final ViewTreeObserver.OnPreDrawListener watch = this::beforeDraw;

    private boolean beforeDraw() {
        if (preview == null && !queued && picture != null && inner.getWidth() > 0 && getGlobalVisibleRect(seen)) {
            queued = true;
            Builds.enqueue(this::build);
        }
        return true;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnPreDrawListener(watch);
    }

    @Override
    protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnPreDrawListener(watch);
        super.onDetachedFromWindow();
    }

    private void build() {
        queued = false;
        if (preview != null || !isAttachedToWindow()) return;
        int wide = Dims.dp(density, Builds.barWidthDp(activity));
        float scale = inner.getWidth() / (float) wide;
        int tall = (int) Math.ceil(inner.getHeight() / scale);
        preview = NavbarPreview.pictured(activity, style, picture);
        preview.setClipToOutline(false);
        preview.garageTheme(pal.dark);
        preview.setPivotX(0);
        preview.setPivotY(0);
        preview.setScaleX(scale);
        preview.setScaleY(scale);
        if (!style.docked()) {
            // In the middle of the tile, whatever its gap to the screen's edge is.
            ((LayoutParams) preview.bar.getLayoutParams()).bottomMargin = Math.round(tall / 2f
                    - (style.heightDp / 2f + style.bottomGapDp) * density);
        }
        preview.setAlpha(0f);
        inner.addView(preview, new LayoutParams(wide, tall, Gravity.TOP | Gravity.LEFT));
        preview.animate().alpha(1f).setDuration(Motion.SHORT).start();
    }
}
