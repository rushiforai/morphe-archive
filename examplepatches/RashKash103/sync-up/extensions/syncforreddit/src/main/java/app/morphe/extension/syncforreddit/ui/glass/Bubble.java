package app.morphe.extension.syncforreddit.ui.glass;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * A round pane of glass centered in whatever it is drawn behind, as wide as the narrower side.
 * A plain oval stretches to the view's shape, and Sync's buttons are not square.
 */
final class Bubble extends Drawable {
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float inset;
    private final float largest;

    Bubble(int fill, int edge, float edgeWidth, float inset, float largest) {
        this.largest = largest;
        this.fill.setColor(fill);
        this.edge.setColor(edge);
        this.edge.setStyle(Paint.Style.STROKE);
        this.edge.setStrokeWidth(edgeWidth);
        this.inset = inset;
    }

    private float radius() {
        Rect bounds = getBounds();
        return Math.max(0f, Math.min(largest,
                Math.min(bounds.width(), bounds.height()) / 2f - inset));
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        Rect bounds = getBounds();
        float radius = radius();
        canvas.drawCircle(bounds.exactCenterX(), bounds.exactCenterY(), radius, fill);
        canvas.drawCircle(bounds.exactCenterX(), bounds.exactCenterY(),
                radius - edge.getStrokeWidth() / 2f, edge);
    }

    @Override
    public void getOutline(@NonNull Outline outline) {
        Rect bounds = getBounds();
        float radius = radius();
        outline.setOval(Math.round(bounds.exactCenterX() - radius),
                Math.round(bounds.exactCenterY() - radius),
                Math.round(bounds.exactCenterX() + radius),
                Math.round(bounds.exactCenterY() + radius));
    }

    @Override
    public void setAlpha(int alpha) {
        fill.setAlpha(alpha);
        edge.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter filter) {}

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
