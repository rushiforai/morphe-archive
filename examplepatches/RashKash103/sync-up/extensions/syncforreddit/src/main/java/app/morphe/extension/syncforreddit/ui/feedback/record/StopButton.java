package app.morphe.extension.syncforreddit.ui.feedback.record;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.Chronometer;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * A floating Done button, drawn inside the app's own screens for as long as a recording runs.
 *
 * <p><b>It needs no permission</b> because it is not a window of its own: it is a view added to
 * each of the app's screens as that screen comes to the front, and taken off them all when the
 * recording stops. Drawing over other apps would take the "display over other apps" permission,
 * which is far more than stopping a recording is worth asking for. The cost is that the button
 * is only there while the app is; elsewhere the notification is the way back.
 *
 * <p>It can be dragged anywhere on the screen, and keeps where it was put from one screen to the
 * next. A press that moves less than the system's touch slop is a tap.
 */
public final class StopButton {
    /** The button on each screen it was added to, so all of them can be taken off again. */
    private static final Map<Activity, View> shown = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Where the reader left it, as a share of the room, or below zero for the starting place. */
    private static float across = -1f;

    private static float down = -1f;

    /** How far down the room a button starts, before the reader has moved one. */
    private static final float STARTS_DOWN = 0.66f;

    private StopButton() {}

    /** Puts the button on this screen if a recording is running and it is not there yet. */
    public static void showOn(@Nullable Activity activity) {
        if (activity == null || !Recording.isRecording() || shown.containsKey(activity)) {
            return;
        }
        try {
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) {
                return;
            }
            View button = build(activity);
            ((ViewGroup) decor).addView(button, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.START));
            shown.put(activity, button);
            button.setVisibility(View.INVISIBLE);
            button.post(() -> {
                place(button, (View) button.getParent());
                button.setVisibility(View.VISIBLE);
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "record: could not show the Done button: " + ex);
        }
    }

    /** Takes the button off every screen it was put on. */
    static void hideEverywhere() {
        for (View button : new ArrayList<>(shown.values())) {
            try {
                if (button.getParent() instanceof ViewGroup) {
                    ((ViewGroup) button.getParent()).removeView(button);
                }
            } catch (Throwable ignored) {
                // The screen has gone, and the button with it.
            }
        }
        shown.clear();
    }

    /**
     * Draws the button again on every screen it is on, once the video has stopped and the log
     * has not, so that it stops looking like a video is still being recorded. Where the reader
     * left it is kept, since that is remembered apart from the button.
     */
    static void screenStopped() {
        List<Activity> on = new ArrayList<>(shown.keySet());
        hideEverywhere();
        for (Activity activity : on) {
            showOn(activity);
        }
    }

    /** Forgets a screen that has gone. */
    static void gone(Activity activity) {
        shown.remove(activity);
    }

    @SuppressLint("ClickableViewAccessibility")
    private static View build(Activity activity) {
        Context context = activity;
        int height = dp(context, 44);

        boolean logOnly = Recording.screenCut() != null;
        boolean finishing = Recording.finishing();
        // A line above the clock and the button, in smaller words, for what the reader should
        // know about the recording now: that only the last minute is being kept, and once Done
        // has been tapped, that it is about to stop.
        String above = finishing ? "Finishing up\u2026"
                : !logOnly && Recording.rolling() ? "Last minute kept" : null;

        LinearLayout pill = new LinearLayout(context);
        pill.setOrientation(LinearLayout.VERTICAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setMinimumHeight(height);
        pill.setPadding(dp(context, 14), above == null ? 0 : dp(context, 6), dp(context, 18),
                above == null ? 0 : dp(context, 6));
        pill.setElevation(dp(context, 6));

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        pill.setContentDescription(Recording.finishing() ? "Stop recording now"
                : "Done recording");

        int background = colour(true);
        int words = colour(false);
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(height / 2f);
        shape.setColor(background);
        pill.setBackground(shape);

        if (above != null) {
            TextView note = new TextView(context);
            note.setText(above);
            note.setTextColor(words);
            note.setAlpha(0.75f);
            note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            // In line with the dot beneath it, so the two read as one button.
            pill.addView(note);
        }
        pill.addView(row);

        View dot = new View(context);
        GradientDrawable red = new GradientDrawable();
        red.setShape(GradientDrawable.OVAL);
        // Red while the video runs, as a recording light is; grey once only the log is.
        red.setColor(logOnly ? 0xFF9E9E9E : 0xFFE53935);
        dot.setBackground(red);
        LinearLayout.LayoutParams dotSize = new LinearLayout.LayoutParams(dp(context, 10),
                dp(context, 10));
        dotSize.setMarginEnd(dp(context, 8));
        row.addView(dot, dotSize);

        if (logOnly) {
            TextView only = new TextView(context);
            only.setText("Log only");
            only.setTextColor(words);
            only.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            LinearLayout.LayoutParams after = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            after.setMarginEnd(dp(context, 8));
            row.addView(only, after);
        }

        Chronometer clock = new Chronometer(context);
        clock.setTextColor(words);
        clock.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        clock.setBase(SystemClock.elapsedRealtime()
                - (System.currentTimeMillis() - Recording.startedAt()));
        clock.start();
        row.addView(clock);

        // One button: Done marks the moment and records a few seconds more, and once it
        // has been tapped the same button stops at once for anyone who will not wait. The
        // video only keeps the last minute or so, so a Stop beside it would do the same thing
        // without saying when the problem happened.
        TextView action = new TextView(context);
        action.setText(finishing ? "Stop now" : "Done");
        action.setTextColor(words);
        action.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        action.setTypeface(action.getTypeface(), android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams gap = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        gap.setMarginStart(dp(context, 12));
        row.addView(action, gap);

        int slop = ViewConfiguration.get(context).getScaledTouchSlop();
        float[] start = new float[4];
        boolean[] dragging = new boolean[1];
        pill.setOnTouchListener((view, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    start[0] = event.getRawX();
                    start[1] = event.getRawY();
                    start[2] = view.getX();
                    start[3] = view.getY();
                    dragging[0] = false;
                    view.setAlpha(0.85f);
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = event.getRawX() - start[0];
                    float dy = event.getRawY() - start[1];
                    if (!dragging[0] && Math.hypot(dx, dy) > slop) {
                        dragging[0] = true;
                    }
                    if (dragging[0]) {
                        moveTo(view, start[2] + dx, start[3] + dy, true);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    view.setAlpha(1f);
                    if (!dragging[0]) {
                        view.performClick();
                    }
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    view.setAlpha(1f);
                    return true;
                default:
                    return false;
            }
        });
        pill.setOnClickListener(view -> {
            Context app = view.getContext().getApplicationContext();
            if (finishing) {
                Logger.printInfo(() -> "record: stopped now from the floating button");
                Recording.stop(app);
            } else {
                Logger.printInfo(() -> "record: saving, from the floating button");
                Recording.happened(app);
            }
        });
        return pill;
    }

    /**
     * Puts a new button where the last one was left, or on the starting side two thirds of the
     * way down: low enough to be out of the way of what is being read, and clear of the bottom
     * bar and the floating button, which a place against the bottom edge was not.
     */
    private static void place(View button, View parent) {
        Room room = roomIn(button, parent);
        if (across < 0f || down < 0f) {
            moveTo(button, room.left, room.top + STARTS_DOWN * (room.bottom - room.top), false);
        } else {
            moveTo(button, room.left + across * (room.right - room.left),
                    room.top + down * (room.bottom - room.top), false);
        }
    }

    /** Moves the button, kept clear of the system bars, and remembers where it went. */
    private static void moveTo(View button, float x, float y, boolean remember) {
        if (!(button.getParent() instanceof View)) {
            return;
        }
        Room room = roomIn(button, (View) button.getParent());
        float clampedX = Math.max(room.left, Math.min(room.right, x));
        float clampedY = Math.max(room.top, Math.min(room.bottom, y));
        button.setX(clampedX);
        button.setY(clampedY);
        if (remember) {
            across = room.right > room.left ? (clampedX - room.left) / (room.right - room.left) : 0f;
            down = room.bottom > room.top ? (clampedY - room.top) / (room.bottom - room.top) : 1f;
        }
    }

    /** Where the button's top-left corner may go: the window, less its bars and a margin. */
    @SuppressWarnings("deprecation")
    private static Room roomIn(View button, View parent) {
        int margin = dp(button.getContext(), 16);
        int top = 0;
        int bottom = 0;
        int left = 0;
        int right = 0;
        WindowInsets insets = parent.getRootWindowInsets();
        if (insets != null) {
            top = insets.getSystemWindowInsetTop();
            bottom = insets.getSystemWindowInsetBottom();
            left = insets.getSystemWindowInsetLeft();
            right = insets.getSystemWindowInsetRight();
        }
        Room room = new Room();
        room.left = left + margin;
        room.top = top + margin;
        room.right = Math.max(room.left, parent.getWidth() - right - margin - button.getWidth());
        room.bottom = Math.max(room.top, parent.getHeight() - bottom - margin - button.getHeight());
        return room;
    }

    private static final class Room {
        float left;
        float top;
        float right;
        float bottom;
    }

    /** Sync's own callout colours, which follow its theme and Monet; plain ones otherwise. */
    private static int colour(boolean background) {
        try {
            return background ? gb.i.m() : gb.i.z();
        } catch (Throwable ex) {
            return background ? 0xFF2B2B2B : Color.WHITE;
        }
    }

    private static int dp(Context context, int dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }
}
