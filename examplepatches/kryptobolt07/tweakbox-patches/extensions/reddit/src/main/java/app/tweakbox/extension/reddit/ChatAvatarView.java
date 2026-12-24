package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.icon;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ImageView;

/**
 * Single-slot chat avatar view matching Reddit's native chat avatar presentation:
 * - Peeking Snoovatar ({@code /snoovatar/} without {@code -headshot}): a close-up that is wider than its
 *   circle. The circle cuts it off at the waist, and hats and ears peek out above. Sizes are Reddit's own
 *   for a 40dp avatar: artwork 48dp wide over a 36dp circle. Reddit lets the artwork spill past its 40dp
 *   slot, so the sides are never cut: antennas and hair at the edges stay whole.
 * - Circular avatar (profile icon or {@code avatar_default_N.png}): crisp bottom-aligned circle
 *   matching the peeking circle diameter so every row's circles align vertically.
 * - Missing/group fallback: clean circular backing with a centered muted vector icon.
 */
final class ChatAvatarView extends ImageView {
    static final int ROW_WIDTH_DP = 48;
    static final int ROW_HEIGHT_DP = 58;
    /** The community icon under a picture in Reddit's own search. */
    static final int SMALL_DP = 16;
    /** In a small circle the artwork is a little wider than it, so the face fills it. */
    private static final float SMALL_ART = 1.2f;
    /** Native Medium dimensions. */
    private static final float PEEK_ART = 48f, PEEK_CIRCLE = 36f;
    /** The circle only cuts the lowest part, so arms and hair beside it stay visible. */
    private static final float PEEK_CUT = 0.3f;

    enum Mode { CIRCLE, PEEKING_SNOOVATAR, PLACEHOLDER }

    private final Paint circlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clipPath = new Path();
    private final Path circlePath = new Path();
    private final RectF circleRect = new RectF();
    private final RectF imageFrame = new RectF();
    private final Matrix drawMatrix = new Matrix();
    private final int circleSizePx;
    private final int placeholderIconPx;
    private final int metaColor;
    private final boolean light;
    private Mode mode = Mode.CIRCLE;
    private boolean small;
    private Drawable placeholderDrawable;

    ChatAvatarView(Context context) {
        super(context);
        this.circleSizePx = dp(context, 40);
        this.placeholderIconPx = dp(context, 20);
        this.metaColor = color(context, "rdt_meta_text_color");
        this.light = android.graphics.Color.red(color(context, "rdt_body_color")) >= 128;
        this.circlePaint.setColor(color(context, "rdt_ds_color_tone5"));
        this.circlePaint.setStyle(Paint.Style.FILL);
        setBackground(null);
        setClipToOutline(false);
        setScaleType(ScaleType.FIT_CENTER);
        setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        setClickable(false);
    }

    /** Fills its slot with one plain circle. At this size a hat reaching out of it would touch the picture above. */
    void setSmall() { small = true; }

    void setPeekingSnoovatarMode() {
        mode = Mode.PEEKING_SNOOVATAR;
        placeholderDrawable = null;
        // Keep Glide from fitting the tall artwork into the slot before it is cut.
        setScaleType(ScaleType.CENTER);
        rebuildGeometry(getWidth(), getHeight());
        invalidate();
    }

    void setCircleMode() {
        mode = Mode.CIRCLE;
        placeholderDrawable = null;
        // Keep FIT_CENTER so Glide never pre-crops square icons to the non-square peeking slot.
        setScaleType(ScaleType.FIT_CENTER);
        rebuildGeometry(getWidth(), getHeight());
        invalidate();
    }

    void setPlaceholderMode(boolean group) {
        mode = Mode.PLACEHOLDER;
        setImageDrawable(null);
        Drawable d = getContext().getDrawable(icon(getContext(), group ? "icon_chat_group" : "icon_user_fill"));
        if (d != null) {
            d = d.mutate();
            d.setTint(metaColor);
        }
        placeholderDrawable = d;
        rebuildGeometry(getWidth(), getHeight());
        invalidate();
    }

    @Override public void setImageDrawable(Drawable drawable) {
        super.setImageDrawable(drawable);
        if (mode == Mode.PEEKING_SNOOVATAR) rebuildGeometry(getWidth(), getHeight());
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        rebuildGeometry(w, h);
    }

    private void rebuildGeometry(int w, int h) {
        clipPath.reset();
        if (w <= 0 || h <= 0) return;

        float cx = w * 0.5f;
        circlePaint.setShader(null);
        boolean compact = h <= w;
        float unit = Math.min(circleSizePx / 40f, Math.min(w / PEEK_ART, h / (compact ? 52f : ROW_HEIGHT_DP)));
        float center = h * 0.5f + (compact ? 0 : 5f * unit);
        if (mode == Mode.PEEKING_SNOOVATAR) {
            Drawable art = getDrawable();
            float ratio = art == null || art.getIntrinsicWidth() <= 0 || art.getIntrinsicHeight() <= 0
                    ? 1f : (float) art.getIntrinsicHeight() / art.getIntrinsicWidth();
            float artWidth = small ? w * SMALL_ART : PEEK_ART * unit;
            float height = artWidth * (ratio > 1f ? ratio - 0.35f : ratio);
            if (!small) height = Math.min(h, height);
            float radius = small ? w / 2f : PEEK_CIRCLE * unit / 2f;
            float bottom = small ? h : Math.min(h, Math.max(height, center + radius));
            circleRect.set(cx - radius, bottom - 2 * radius, cx + radius, bottom);
            imageFrame.set(cx - artWidth / 2f, bottom - height, cx + artWidth / 2f, bottom);
            circlePaint.setShader(new android.graphics.LinearGradient(cx, bottom, cx, bottom - radius * 1.5f,
                    light ? 0xffd6d6d6 : 0xff434343, light ? 0xffffffff : 0xff131313,
                    android.graphics.Shader.TileMode.CLAMP));
            // Cut only at the waist. The full artwork width stays visible, as in Reddit's own rows.
            if (!small) clipPath.addRect(imageFrame.left, imageFrame.top, imageFrame.right,
                    bottom - PEEK_CUT * 2 * radius, Path.Direction.CW);
            circlePath.reset();
            circlePath.addOval(circleRect, Path.Direction.CW);
            clipPath.op(circlePath, Path.Op.UNION);
        } else {
            float radius = compact ? Math.min(circleSizePx, Math.min(w, h)) * 0.5f : 20f * unit;
            float cy = Math.min(h - radius, center);
            circleRect.set(cx - radius, cy - radius, cx + radius, cy + radius);
            clipPath.addOval(circleRect, Path.Direction.CW);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        if (circleRect.isEmpty()) rebuildGeometry(w, h);

        canvas.drawOval(circleRect, circlePaint);

        if (mode == Mode.PLACEHOLDER) {
            if (placeholderDrawable != null) {
                int half = Math.round(Math.min(placeholderIconPx, circleRect.width() * 0.6f) / 2);
                int cx = Math.round(circleRect.centerX());
                int cy = Math.round(circleRect.centerY());
                placeholderDrawable.setBounds(cx - half, cy - half, cx + half, cy + half);
                placeholderDrawable.draw(canvas);
            }
            return;
        }

        Drawable drawable = getDrawable();
        if (drawable == null) return;
        int dw = drawable.getIntrinsicWidth();
        int dh = drawable.getIntrinsicHeight();
        if (dw <= 0 || dh <= 0) {
            int save = canvas.save();
            canvas.clipPath(clipPath);
            drawable.setBounds(
                    Math.round(circleRect.left), Math.round(circleRect.top),
                    Math.round(circleRect.right), Math.round(circleRect.bottom));
            drawable.draw(canvas);
            canvas.restoreToCount(save);
            return;
        }

        int save = canvas.save();
        canvas.clipPath(clipPath);
        drawMatrix.reset();

        if (mode == Mode.PEEKING_SNOOVATAR) {
            float scale = imageFrame.width() / dw;
            drawMatrix.setScale(scale, scale);
            drawMatrix.postTranslate((w - dw * scale) * 0.5f, imageFrame.top);
        } else {
            // Center-crop cleanly inside the 40dp circle.
            float cw = circleRect.width();
            float ch = circleRect.height();
            float scale = Math.max(cw / dw, ch / dh);
            float dx = circleRect.left + (cw - dw * scale) * 0.5f;
            float dy = circleRect.top + (ch - dh * scale) * 0.5f;
            drawMatrix.setScale(scale, scale);
            drawMatrix.postTranslate(dx, dy);
        }

        canvas.concat(drawMatrix);
        drawable.setBounds(0, 0, dw, dh);
        drawable.draw(canvas);
        canvas.restoreToCount(save);
    }
}
