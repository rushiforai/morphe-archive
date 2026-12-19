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
    /** Native sizes in dp. The artwork starts {@code PEEK_HEIGHT} above the bottom of the circle. */
    private static final float PEEK_ART = 48f, PEEK_HEIGHT = 47f, PEEK_CIRCLE = 36f;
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
    private Mode mode = Mode.CIRCLE;
    private Drawable placeholderDrawable;

    ChatAvatarView(Context context) {
        super(context);
        this.circleSizePx = dp(context, 40);
        this.placeholderIconPx = dp(context, 20);
        this.metaColor = color(context, "rdt_meta_text_color");
        this.circlePaint.setColor(color(context, "rdt_ds_color_tone5"));
        this.circlePaint.setStyle(Paint.Style.FILL);
        setBackground(null);
        setClipToOutline(false);
        setScaleType(ScaleType.FIT_CENTER);
        setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        setClickable(false);
    }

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

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        rebuildGeometry(w, h);
    }

    private void rebuildGeometry(int w, int h) {
        clipPath.reset();
        if (w <= 0 || h <= 0) return;

        float cx = w * 0.5f;
        if (mode == Mode.PEEKING_SNOOVATAR) {
            // Small slots, such as a filter pill, show the same picture scaled down.
            float unit = Math.min(circleSizePx / 40f, Math.min(w / PEEK_ART, h / PEEK_HEIGHT));
            float radius = PEEK_CIRCLE * unit / 2f;
            // Share the centre with round avatars in a row, where there is room for it.
            float bottom = Math.min(h, Math.max(PEEK_HEIGHT * unit, centerY(h) + radius));
            circleRect.set(cx - radius, bottom - 2 * radius, cx + radius, bottom);
            imageFrame.set(cx - PEEK_ART * unit / 2f, bottom - PEEK_HEIGHT * unit,
                    cx + PEEK_ART * unit / 2f, bottom);
            // Cut only at the waist. The full artwork width stays visible, as in Reddit's own rows.
            clipPath.addRect(imageFrame.left, imageFrame.top, imageFrame.right, bottom - PEEK_CUT * 2 * radius,
                    Path.Direction.CW);
            circlePath.reset();
            circlePath.addOval(circleRect, Path.Direction.CW);
            clipPath.op(circlePath, Path.Op.UNION);
        } else {
            float radius = Math.min(circleSizePx, Math.min(w, h)) * 0.5f;
            float cy = Math.min(h - radius, centerY(h));
            circleRect.set(cx - radius, cy - radius, cx + radius, cy + radius);
            clipPath.addOval(circleRect, Path.Direction.CW);
        }
    }

    /** Rows sit slightly low to leave room for hats. A small chip is simply centred. */
    private float centerY(int h) { return h * 0.5f + (h > circleSizePx ? dp(getContext(), 3) : 0); }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        if (circleRect.isEmpty()) rebuildGeometry(w, h);

        // Always paint the soft native tone5 circle backdrop behind peeking Snoovatars and loading circles.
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
            float scale = Math.max(imageFrame.width() / dw, imageFrame.height() / dh);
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
