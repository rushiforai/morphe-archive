package app.template.extension.truecaller.glass;

import android.annotation.TargetApi;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/**
 * The round search button beside the floating bar (#279). FloatingNavigationView lays it out, draws
 * its glass (a second GlassSurface with the bar's look) and moves it with the bar, so it hides and
 * returns with Hide on scroll and with the stock bar. This view only draws the magnifier icon and
 * takes the touch; the click opens the search screen named in GlassConfig.
 */
@TargetApi(32) // only the glass bar creates it, and FloatingNavigationBar.install returns below 32
final class GlassSearchButton extends View {

    static final String DESCRIPTION = "Search";

    private static final float ICON_DP = 24f;

    private static final float STROKE_DP = 2f;

    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final float icon;

    GlassSearchButton(Context context) {
        super(context);
        this.icon = GlassUnits.dpExact(context, ICON_DP);
        this.ink.setStyle(Paint.Style.STROKE);
        this.ink.setStrokeCap(Paint.Cap.ROUND);
        this.ink.setStrokeWidth(GlassUnits.dpExact(context, STROKE_DP));
        setContentDescription(DESCRIPTION);
        setClickable(true);
        setFocusable(true);
        setVisibility(View.GONE);
    }

    void setInk(int color) {
        if (this.ink.getColor() != color) {
            this.ink.setColor(color);
            invalidate();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        // A magnifier in a 24dp box: lens circle up and to the left, handle down to the right.
        final float unit = this.icon / 24f;
        final float left = (getWidth() - this.icon) / 2f;
        final float top = (getHeight() - this.icon) / 2f;
        canvas.drawCircle(left + 10f * unit, top + 10f * unit, 6.5f * unit, this.ink);
        canvas.drawLine(left + 14.8f * unit, top + 14.8f * unit, left + 20f * unit, top + 20f * unit, this.ink);
    }

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        // The pressed glow is drawn by the bar, outside this view's display list.
        if (getParent() instanceof View parent) {
            parent.invalidate();
        }
    }
}
