package app.template.extension.zalo.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.function.Supplier;

/**
 * A What's new picture that plays by itself on a loop: {@link #screen} is laid out as wide as a phone and shrunk
 * to fit, and a drawn finger taps it. Subclasses call {@link #build} at the end of their constructor.
 */
public abstract class TourScreen extends FrameLayout {
    protected final Context context;
    protected final boolean dark;
    protected final boolean vi;
    protected final FrameLayout screen;
    private final int widthDp;
    private final Handler handler = new Handler(Looper.getMainLooper());
    /** When the next {@link #then} runs, from the start of the round. */
    private long clock;
    private View finger;

    protected TourScreen(Context context, boolean dark, boolean vi, int widthDp) {
        super(context);
        this.context = context;
        this.dark = dark;
        this.vi = vi;
        this.widthDp = widthDp;
        screen = new FrameLayout(context);
        screen.setPivotX(0);
        screen.setPivotY(0);
        addView(screen);
    }

    /** Fills {@link #screen} as at the start of a round, {@link #addFinger} last. */
    protected abstract void build();

    /** Schedules one round with {@link #then} and {@link #tap}, {@link #repeat} last. */
    protected abstract void play();

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        int height = MeasureSpec.getSize(heightSpec);
        setMeasuredDimension(width, height);
        float scale = scale(width);
        screen.setScaleX(scale);
        screen.setScaleY(scale);
        screen.measure(MeasureSpec.makeMeasureSpec(px(widthDp), MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(Math.round(height / scale), MeasureSpec.EXACTLY));
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        screen.layout(0, 0, screen.getMeasuredWidth(), screen.getMeasuredHeight());
    }

    private float scale(int width) {
        return width <= 0 ? 1 : (float) width / px(widthDp);
    }

    /** The pages are to look at: touches go to the carousel, for its swipe. */
    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        return true;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        // "Remove animations" on: a still picture.
        if (Build.VERSION.SDK_INT >= 26 && !ValueAnimator.areAnimatorsEnabled()) return;
        start();
    }

    @Override
    protected void onDetachedFromWindow() {
        handler.removeCallbacksAndMessages(null);
        super.onDetachedFromWindow();
    }

    private void start() {
        clock = 0;
        play();
    }

    /** Runs {@code action} {@code delay} ms after the one before it. */
    protected void then(long delay, Runnable action) {
        clock += delay;
        handler.postDelayed(action, clock);
    }

    /** Fades out {@code delay} ms after the last action and starts over. */
    protected void repeat(long delay) {
        // The next round starts when the fade is really over: on a clock of its own, a late fade would blank it.
        then(delay, () -> screen.animate().alpha(0).setDuration(250).withEndAction(() -> {
            if (!isAttachedToWindow()) return;
            build();
            screen.setAlpha(1);
            start();
        }).start());
    }

    protected void addFinger() {
        finger = new View(context);
        GradientDrawable touch = new GradientDrawable();
        touch.setShape(GradientDrawable.OVAL);
        touch.setColor((ZaloUi.primaryText(context, dark) & 0x00FFFFFF) | 0x40000000);
        finger.setBackground(touch);
        finger.setAlpha(0);
        // On top of pages added later, without the shadow.
        finger.setElevation(px(8));
        finger.setOutlineProvider(null);
        screen.addView(finger, new FrameLayout.LayoutParams(px(38), px(38)));
    }

    /** A finger on the middle of {@code target}, looked up at that moment. */
    protected void tap(Supplier<View> target) {
        press(target, 120);
    }

    /** As {@link #tap}, with the finger down for {@code hold} ms. */
    protected void press(Supplier<View> target, long hold) {
        then(0, () -> {
            View view = target.get();
            // Nothing there (a very small screen, a huge font): go on without the finger.
            if (view == null) return;
            int[] own = new int[2];
            int[] other = new int[2];
            getLocationInWindow(own);
            view.getLocationInWindow(other);
            float scale = scale(getWidth());
            finger.setTranslationX((other[0] - own[0]) / scale + (view.getWidth() - finger.getWidth()) / 2f);
            finger.setTranslationY((other[1] - own[1]) / scale + (view.getHeight() - finger.getHeight()) / 2f);
            finger.setScaleX(0.6f);
            finger.setScaleY(0.6f);
            finger.animate().alpha(1).scaleX(1).scaleY(1).setDuration(180)
                .withEndAction(() -> finger.animate().alpha(0).setStartDelay(hold).setDuration(150)
                    .withEndAction(() -> finger.animate().setStartDelay(0)).start()).start();
        });
        then(300 + hold, () -> { });
    }

    /** {@code size} in dp: the picture does not follow the phone's font size. */
    protected TextView label(String value, float size, int color) {
        TextView text = ZaloUi.text(context, value, dark);
        text.setTextSize(TypedValue.COMPLEX_UNIT_DIP, size);
        text.setTextColor(color);
        text.setIncludeFontPadding(false);
        return text;
    }

    protected ImageView image(String name, int color) {
        ImageView image = new ImageView(context);
        image.setImageDrawable(icon(name, color));
        return image;
    }

    /** One of Zalo's line icons, or null when it is gone. */
    protected Drawable icon(String name, int color) {
        int id = identifier("zds_ic_" + name, "drawable");
        Drawable icon = id == 0 ? null : context.getDrawable(id);
        if (icon == null) return null;
        icon = icon.mutate();
        icon.setTint(color);
        return icon;
    }

    protected String string(String name, String vietnamese, String english) {
        int id = identifier(name, "string");
        return id == 0 ? vi ? vietnamese : english : context.getString(id);
    }

    protected int identifier(String name, String type) {
        return context.getResources().getIdentifier(name, type, context.getPackageName());
    }

    protected GradientDrawable rounded(int color, float radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(px(radius));
        return shape;
    }

    /** In dp, or one of the {@code LayoutParams} constants for a size. */
    protected FrameLayout.LayoutParams at(int left, int top, int width, int height) {
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(width < 0 ? width : px(width), height < 0 ? height : px(height));
        params.leftMargin = px(left);
        params.topMargin = px(top);
        return params;
    }

    protected int px(float dp) {
        return ZaloUi.px(context, dp);
    }
}
