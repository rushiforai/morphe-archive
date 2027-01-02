package app.template.extension;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;

/**
 * The homepage's search box moving up into the address bar while the search page fades in
 * under it. Drawn over the window, so none of Firefox's own views have to move.
 */
final class SearchFlight extends Drawable {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF from, to, now = new RectF();
    private final int back, card, ink;
    private final float dp;
    private final String hint;
    private float t;

    private SearchFlight(Activity activity, RectF from, RectF to) {
        this.from = from;
        this.to = to;
        back = FirefoxMods.surface(activity);
        card = Cards.color(activity);
        ink = Reflect.night(activity) ? 0xFFC9C5D0 : 0xFF49454F;
        dp = activity.getResources().getDisplayMetrics().density;
        int id = activity.getResources()
                .getIdentifier("search_hint", "string", activity.getPackageName());
        hint = id != 0 ? activity.getString(id) : "Search or enter address";
    }

    static void start(Activity activity, ViewGroup root, View bar, float tappedY) {
        float dp = activity.getResources().getDisplayMetrics().density;
        RectF to = SearchWidget.addressBox(bar, -1);
        int[] place = new int[2];
        bar.getLocationInWindow(place);
        to.offset(place[0], place[1]);
        // A tap on the bar itself still gets a short rise.
        if (Math.abs(tappedY - to.centerY()) < 40 * dp) tappedY = to.centerY() + 40 * dp;
        float half = 28 * dp, side = 16 * dp;
        RectF from = new RectF(side, tappedY - half, root.getWidth() - side, tappedY + half);
        SearchFlight flight = new SearchFlight(activity, from, to);
        flight.setBounds(0, 0, root.getWidth(), root.getHeight());
        root.getOverlay().add(flight);
        ValueAnimator animator = ValueAnimator.ofFloat(0, 1);
        animator.setDuration(300);
        animator.setInterpolator(Motion.EASE);
        animator.addUpdateListener(a -> {
            flight.t = (float) a.getAnimatedValue();
            flight.invalidateSelf();
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator a) {
                root.getOverlay().remove(flight);
            }
        });
        animator.start();
    }

    @Override
    public void draw(Canvas canvas) {
        float width = getBounds().width(), split = to.bottom + 8 * dp;
        // Above the split stays covered until the moving box has nearly arrived.
        float last = Math.max(0, (t - 0.75f) * 4);
        fill(back, 1 - last);
        canvas.drawRect(0, 0, width, split, paint);
        fill(back, 1 - t);
        canvas.drawRect(0, split, width, getBounds().height(), paint);

        now.set(mix(from.left, to.left), mix(from.top, to.top),
                mix(from.right, to.right), mix(from.bottom, to.bottom));
        fill(card, 1 - last);
        float r = now.height() / 2;
        canvas.drawRoundRect(now, r, r, paint);

        fill(ink, 1 - last);
        float x = now.left + 28 * dp, y = now.centerY();
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2 * dp);
        canvas.drawCircle(x - dp, y - dp, 7 * dp, paint);
        canvas.drawLine(x + 4 * dp, y + 4 * dp, x + 9 * dp, y + 9 * dp, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setTextSize(16 * dp);
        canvas.drawText(hint, x + 28 * dp, y - (paint.ascent() + paint.descent()) / 2, paint);
    }

    private float mix(float a, float b) {
        return a + (b - a) * t;
    }

    private void fill(int color, float alpha) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        paint.setAlpha((int) (255 * Math.max(0, Math.min(1, alpha))));
    }

    @Override
    public void setAlpha(int alpha) {}

    @Override
    public void setColorFilter(ColorFilter filter) {}

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
