package app.morphe.extension.ghome.events;

import static app.morphe.extension.shared.StringRef.str;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;

import app.morphe.extension.ghome.settings.CameraSettings;
import app.morphe.extension.ghome.settings.MorpheSettingsActivity;

/**
 * Over the camera player, for an event saved on this device without its clip (Google no longer has
 * it): says so instead of a blurred or other video, with a button to the camera's settings.
 */
final class ExpiredPanel {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static WeakReference<View> panel;
    private static String shownId;
    /** The player the panel covers, and its listeners (removed with the panel). */
    private static WeakReference<View> following;
    private static View.OnLayoutChangeListener layoutListener;
    private static View.OnAttachStateChangeListener attachListener;

    /**
     * Shows the panel for the event (any thread). The camera screen is found from a list row. The
     * player view doesn't lay out views added to it, so the panel goes in the screen's content
     * view, placed over the player.
     */
    static void show(SavedEvent event) {
        MAIN.post(() -> {
            View root = EventMarker.anyRowRoot();
            View player = root == null ? null : playerView(root);
            ViewGroup content = root == null ? null : root.findViewById(android.R.id.content);
            if (player == null || content == null) return;
            View current = panel == null ? null : panel.get();
            if (current != null && current.getParent() == content && event.sessionId.equals(shownId)) return;
            hideNow();
            shownId = event.sessionId;
            View view = build(content.getContext(), event);
            content.addView(view, new FrameLayout.LayoutParams(player.getWidth(), player.getHeight()));
            layoutListener = (v, l, t, r, b, ol, ot, or, ob) -> place(view, player, content);
            // Leaving the camera screen: the panel goes with it.
            attachListener = new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    hideNow();
                }
            };
            player.addOnLayoutChangeListener(layoutListener);
            player.addOnAttachStateChangeListener(attachListener);
            place(view, player, content);
            panel = new WeakReference<>(view);
            following = new WeakReference<>(player);
        });
    }

    /** Puts the panel over the player. */
    private static void place(View view, View player, ViewGroup content) {
        int[] at = new int[2];
        int[] origin = new int[2];
        player.getLocationInWindow(at);
        content.getLocationInWindow(origin);
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) view.getLayoutParams();
        int left = at[0] - origin[0], top = at[1] - origin[1];
        if (params.width == player.getWidth() && params.height == player.getHeight()
                && params.leftMargin == left && params.topMargin == top) return;
        params.width = player.getWidth();
        params.height = player.getHeight();
        params.leftMargin = left;
        params.topMargin = top;
        view.setLayoutParams(params);
    }

    static void hide() {
        MAIN.post(ExpiredPanel::hideNow);
    }

    private static void hideNow() {
        View view = panel == null ? null : panel.get();
        if (view != null && view.getParent() instanceof ViewGroup) ((ViewGroup) view.getParent()).removeView(view);
        View player = following == null ? null : following.get();
        if (player != null) {
            player.removeOnLayoutChangeListener(layoutListener);
            player.removeOnAttachStateChangeListener(attachListener);
        }
        panel = null;
        following = null;
        layoutListener = null;
        attachListener = null;
        shownId = null;
    }

    private static View build(Context context, SavedEvent event) {
        LinearLayout view = new LinearLayout(context);
        view.setOrientation(LinearLayout.VERTICAL);
        view.setGravity(Gravity.CENTER);
        view.setBackgroundColor(0xFF101014);
        // Above the player's own error message, which has elevation.
        view.setElevation(dp(context, 64));
        view.setClickable(true);
        int pad = dp(context, 16);
        view.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(context);
        title.setText(str("morphe_ghome_clip_expired"));
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        view.addView(title, centered());

        TextView line = new TextView(context);
        line.setText(CameraSettings.saveEventVideos(event.deviceId)
                ? str("morphe_ghome_clips_saved_for", CameraSettings.eventVideoHours(event.deviceId))
                : str("morphe_ghome_clips_not_saved"));
        line.setTextColor(0xCCFFFFFF);
        line.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        line.setGravity(Gravity.CENTER);
        line.setPadding(0, dp(context, 4), 0, dp(context, 8));
        view.addView(line, centered());

        Button change = new Button(context, null, android.R.attr.borderlessButtonStyle);
        change.setText(str("morphe_ghome_change"));
        change.setAllCaps(false);
        change.setTextColor(0xFFA8C7FA);
        // The player is short: no minimum height, so the text isn't clipped off center.
        change.setMinHeight(0);
        change.setMinimumHeight(0);
        change.setGravity(Gravity.CENTER);
        change.setPadding(dp(context, 20), dp(context, 8), dp(context, 20), dp(context, 8));
        android.graphics.drawable.GradientDrawable pill = new android.graphics.drawable.GradientDrawable();
        pill.setCornerRadius(dp(context, 20));
        pill.setColor(0x33A8C7FA);
        change.setBackground(pill);
        change.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), MorpheSettingsActivity.class);
            intent.putExtra(MorpheSettingsActivity.EXTRA_DEVICE_ID, event.deviceId);
            v.getContext().startActivity(intent);
        });
        // A vertical LinearLayout's default child width is the full width.
        view.addView(change, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return view;
    }

    /** The player: the parent of the largest video surface on the screen. */
    private static View playerView(View root) {
        View best = largestSurface(root, null);
        return best != null && best.getParent() instanceof View ? (View) best.getParent() : null;
    }

    private static View largestSurface(View view, View best) {
        if ((view instanceof TextureView || view instanceof SurfaceView) && view.isShown()
                && (best == null || area(view) > area(best))) {
            best = view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) best = largestSurface(group.getChildAt(i), best);
        }
        return best;
    }

    private static long area(View view) {
        return (long) view.getWidth() * view.getHeight();
    }

    private static LinearLayout.LayoutParams centered() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.gravity = Gravity.CENTER_HORIZONTAL;
        return params;
    }

    private static int dp(Context context, float value) {
        return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f);
    }
}
