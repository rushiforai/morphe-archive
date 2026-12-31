package app.morphe.ytmconnect.extension.connect;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.FrameLayout;
import android.widget.TextView;

/** Draggable Connect button inside YouTube Music. Not a system overlay, so it needs no permission. */
public final class ConnectFloatingButtonService {

    private static final String TAG = "ytm-connect-button";

    public static void start(Activity activity) {
        // Posted so it runs after onCreate has set the content view.
        new Handler(Looper.getMainLooper()).post(() -> attach(activity));
    }

    private static void attach(Activity activity) {
        FrameLayout content = activity.findViewById(android.R.id.content);
        if (content == null || content.findViewWithTag(TAG) != null) return;

        float dp = activity.getResources().getDisplayMetrics().density;
        int size = (int) (52 * dp);
        int margin = (int) (12 * dp);
        SharedPreferences prefs = activity.getSharedPreferences("app.morphe.ytmconnect.button", 0);

        TextView button = new TextView(activity);
        button.setTag(TAG);
        button.setText("\u21C6");
        button.setTextSize(24);
        button.setTextColor(0xFFFFFFFF);
        button.setGravity(Gravity.CENTER);
        button.setContentDescription("YT Music Connect");
        button.setElevation(8 * dp);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(0xE6212121);
        circle.setStroke((int) (1.5f * dp), 0xFFFF0033);
        button.setBackground(circle);
        button.setOnClickListener(v ->
                activity.startActivity(new Intent(activity, ConnectActivity.class)));

        int slop = ViewConfiguration.get(activity).getScaledTouchSlop();
        button.setOnTouchListener(new View.OnTouchListener() {
            float downX, downY, startX, startY;
            boolean dragging;

            @Override
            public boolean onTouch(View v, MotionEvent e) {
                float dx = e.getRawX() - downX, dy = e.getRawY() - downY;
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = e.getRawX();
                        downY = e.getRawY();
                        startX = v.getX();
                        startY = v.getY();
                        dragging = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        dragging |= Math.hypot(dx, dy) > slop;
                        if (dragging) {
                            v.setX(clamp(startX + dx, content.getWidth() - size));
                            v.setY(clamp(startY + dy, content.getHeight() - size));
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (!dragging) {
                            v.performClick();
                            return true;
                        }
                        // fall through: snap after a drag
                    case MotionEvent.ACTION_CANCEL:
                        boolean left = v.getX() + size / 2f < content.getWidth() / 2f;
                        v.animate().x(left ? margin : content.getWidth() - size - margin).setDuration(150);
                        int range = content.getHeight() - size;
                        prefs.edit().putBoolean("left", left)
                                .putFloat("y", range > 0 ? v.getY() / range : 0.7f).apply();
                        return true;
                    default:
                        return false;
                }
            }
        });

        button.setVisibility(View.INVISIBLE);
        activity.addContentView(button, new FrameLayout.LayoutParams(size, size, Gravity.TOP | Gravity.LEFT));
        content.post(() -> {
            button.setX(prefs.getBoolean("left", false) ? margin : content.getWidth() - size - margin);
            button.setY(clamp(prefs.getFloat("y", 0.7f) * (content.getHeight() - size), content.getHeight() - size));
            button.setVisibility(View.VISIBLE);
        });
    }

    private static float clamp(float value, float max) {
        return Math.max(0, Math.min(value, max));
    }
}
