package app.kidsfilter.extension;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.TextView;

/**
 * "Close" button for the car screen, where a parked app covers everything and the car may have
 * no Home or Back key. It sits next to the bottom bar, so it only shows on the home screens and
 * never over a video. On the phone's own screen it is not shown.
 */
@SuppressWarnings("unused")
public final class ExitButton implements ViewTreeObserver.OnGlobalLayoutListener {

    private static final String TAG = "KidsExitButton";
    private static final int COLOR_CONTENT = Color.parseColor("#212121");
    private static final int COLOR_BACKGROUND = Color.parseColor("#F2FFFFFF");

    private final Activity activity;
    private FrameLayout container;
    private View bottomBar;
    private View button;

    private ExitButton(Activity activity) {
        this.activity = activity;
    }

    /**
     * Injection point: start of MainActivity.onCreate. Waits until onCreate is done, because asking
     * for the decor view earlier would create it before the app has set its theme. The button is
     * added on a later layout. The listener lives as long as the activity's window.
     */
    public static void init(Activity activity) {
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                ExitButton exit = new ExitButton(activity);
                activity.getWindow().getDecorView().getViewTreeObserver().addOnGlobalLayoutListener(exit);
                exit.onGlobalLayout();
            } catch (Throwable t) {
                Log.e(TAG, "init failed", t);
            }
        });
    }

    @Override
    public void onGlobalLayout() {
        try {
            boolean show = isOnCarScreen() && isBottomBarShown();
            if (button == null) {
                if (!show || !(find("fragment_container") instanceof FrameLayout)) return;
                container = (FrameLayout) find("fragment_container");
                button = createButton();
                container.addView(button, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, 0, Gravity.BOTTOM | Gravity.START));
            }
            if (show) alignWithBottomBar();
            if ((button.getVisibility() == View.VISIBLE) != show) {
                button.setVisibility(show ? View.VISIBLE : View.GONE);
            }
        } catch (Throwable t) {
            Log.e(TAG, "update failed", t);
        }
    }

    /** Android Auto puts a parked app on a display of its own. The app can move between displays. */
    @SuppressWarnings("deprecation")
    private boolean isOnCarScreen() {
        return activity.getWindowManager().getDefaultDisplay().getDisplayId() != Display.DEFAULT_DISPLAY;
    }

    /** The bottom bar is hidden while a video is open. */
    private boolean isBottomBarShown() {
        if (bottomBar == null) bottomBar = find("pivot_bar");
        if (bottomBar == null || !bottomBar.isShown() || bottomBar.getHeight() == 0) return false;
        View player = find("watch_player");
        return player == null || !player.isShown();
    }

    private View find(String name) {
        int id = activity.getResources().getIdentifier(name, "id", activity.getPackageName());
        return id == 0 ? null : activity.findViewById(id);
    }

    /** The app keeps its bottom bar clear of the system bars, so follow it. */
    private void alignWithBottomBar() {
        int[] barPosition = new int[2];
        int[] containerPosition = new int[2];
        bottomBar.getLocationInWindow(barPosition);
        container.getLocationInWindow(containerPosition);
        int belowBar = containerPosition[1] + container.getHeight() - container.getPaddingBottom()
                - barPosition[1] - bottomBar.getHeight();
        int height = bottomBar.getHeight() - 2 * dp(4);
        int bottom = belowBar + dp(4);
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) button.getLayoutParams();
        // Only when something moved: this runs on every layout and causes another one.
        if (params.height == height && params.bottomMargin == bottom) return;
        params.height = height;
        params.bottomMargin = bottom;
        params.setMarginStart(dp(16));
        button.setLayoutParams(params);
    }

    private View createButton() {
        TextView view = new TextView(activity);
        view.setText(closeLabel());
        view.setTextColor(COLOR_CONTENT);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        view.setSingleLine(true);
        view.setGravity(Gravity.CENTER);
        view.setPadding(dp(16), 0, dp(20), 0);
        view.setCompoundDrawablePadding(dp(8));
        Drawable cross = new CrossDrawable(dp(2));
        cross.setBounds(0, 0, dp(16), dp(16));
        view.setCompoundDrawablesRelative(cross, null, null, null);
        GradientDrawable background = new GradientDrawable();
        background.setColor(COLOR_BACKGROUND);
        background.setCornerRadius(dp(16));
        view.setBackground(background);
        view.setFocusable(true);
        // Ends the app, and with it any playback, so the car returns to its own home screen.
        view.setOnClickListener(v -> activity.finishAndRemoveTask());
        return view;
    }

    /** The app's own translation of "Close" (androidx.mediarouter). */
    private CharSequence closeLabel() {
        int id = activity.getResources().getIdentifier(
                "mr_controller_close_description", "string", activity.getPackageName());
        return id == 0 ? "Close" : activity.getText(id);
    }

    private int dp(int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }

    private static final class CrossDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        CrossDrawable(float stroke) {
            paint.setColor(COLOR_CONTENT);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(stroke);
        }

        @Override
        public void draw(Canvas canvas) {
            float inset = paint.getStrokeWidth();
            float left = getBounds().left + inset;
            float top = getBounds().top + inset;
            float right = getBounds().right - inset;
            float bottom = getBounds().bottom - inset;
            canvas.drawLine(left, top, right, bottom, paint);
            canvas.drawLine(left, bottom, right, top, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
