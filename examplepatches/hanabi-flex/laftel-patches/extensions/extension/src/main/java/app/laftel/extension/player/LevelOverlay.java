package app.laftel.extension.player;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import java.util.HashSet;
import java.util.Set;

import app.laftel.extension.shared.Utils;

/**
 * Per window: the brightness/volume slider shown during a swipe ({@link SwipeControls}), on its own
 * layer over the activity content, and the watch that sets the player's brightness only while a full
 * screen player is on screen ({@link PlayerBrightness}). Entering and leaving full screen and
 * picture-in-picture always lays the window out, so the layout listener is enough.
 */
final class LevelOverlay {

    private LevelOverlay() {
    }

    /** Called by {@link PlayerOverlay} when a player view is attached to a window. */
    static void install(View player) {
        try {
            if (!SwipeControls.isAvailable() && !AutoBrightness.isAvailable()) return;
            View root = player.getRootView();
            View content = root.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) return;
            Host host = Host.find(root);
            if (host == null) host = new Host((ViewGroup) content, root);
            host.update();
        } catch (Throwable ex) {
            Utils.logException("Level overlay: install failure", ex);
        }
    }

    /** Called when a player view is being detached: checks again once it is gone. */
    static void updateLater(View root) {
        Host host = Host.find(root);
        if (host != null) host.content.post(host::update);
    }

    /** Applies a changed brightness state to all windows with a player. */
    static void updateAll() {
        Set<View> roots = new HashSet<>();
        for (View player : PlayerOverlay.attachedPlayers()) roots.add(player.getRootView());
        for (View root : roots) {
            Host host = Host.find(root);
            if (host != null) host.update();
        }
    }

    static final class Host implements ViewTreeObserver.OnGlobalLayoutListener {

        private static final long FADE_MS = 150;

        private final View root;
        private final ViewGroup content;
        private final FrameLayout layer;
        private final Slider slider;
        private final Runnable fadeOut = this::fadeOut;

        static Host find(View root) {
            View content = root == null ? null : root.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) return null;
            ViewGroup group = (ViewGroup) content;
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                Object tag = group.getChildAt(i).getTag();
                if (tag instanceof Host) return (Host) tag;
            }
            return null;
        }

        Host(ViewGroup content, View root) {
            this.root = root;
            this.content = content;
            Context context = content.getContext();
            layer = new FrameLayout(context);
            layer.setTag(this);
            // Drawing only: every touch passes through.
            layer.setClickable(false);
            layer.setFocusable(false);
            layer.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            layer.setVisibility(View.GONE);
            slider = new Slider(context);
            layer.addView(slider, new FrameLayout.LayoutParams(
                    slider.dp(Slider.WIDTH_DP), slider.dp(Slider.HEIGHT_DP), Gravity.TOP | Gravity.START));
            content.addView(layer, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            root.getViewTreeObserver().addOnGlobalLayoutListener(this);
        }

        @Override
        public void onGlobalLayout() {
            update();
        }

        void update() {
            try {
                Activity activity = PlayerOverlay.activityOf(content.getContext());
                if (layer.getParent() != content || content.getParent() == null) {
                    // The content view was replaced or removed.
                    PlayerBrightness.apply(activity, false, true);
                    root.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    ViewParent parent = layer.getParent();
                    if (parent instanceof ViewGroup) ((ViewGroup) parent).removeView(layer);
                    return;
                }
                boolean pip = isInPictureInPicture(activity);
                boolean active = !pip && PlayerOverlay.Host.findFullScreenPlayer(root) != null;
                PlayerBrightness.apply(activity, active, !active && !pip);
                if (!active) hide();
            } catch (Throwable ex) {
                Utils.logException("Level overlay: update failure", ex);
            }
        }

        /** Shows the slider near the top center of the player, below the app's top bar. */
        void show(View player, int icon, String label, int percent) {
            layer.removeCallbacks(fadeOut);
            layer.animate().cancel();
            layer.setAlpha(1f);
            slider.set(icon, label, percent);
            if (layer.getVisibility() == View.VISIBLE) return;
            int[] layerAt = new int[2];
            // The content view, not the layer: a layer that was GONE has no place yet.
            content.getLocationInWindow(layerAt);
            int[] at = new int[2];
            player.getLocationInWindow(at);
            ViewGroup.LayoutParams size = slider.getLayoutParams();
            float left = at[0] + (player.getWidth() - size.width) / 2f;
            float top = at[1] + Math.min(slider.dp(64), Math.max(0, (player.getHeight() - size.height) / 2f));
            int row = PlayerOverlay.Host.bottomOfLowTopRow(root, left, left + size.width);
            if (row > 0) top = Math.max(top, row + slider.dp(4));
            slider.setTranslationX(left - layerAt[0]);
            slider.setTranslationY(top - layerAt[1]);
            if (PlayerOverlay.needsFront(content, layer)) layer.bringToFront();
            layer.setVisibility(View.VISIBLE);
        }

        void hideAfter(long delayMs) {
            layer.removeCallbacks(fadeOut);
            if (layer.getVisibility() == View.VISIBLE) layer.postDelayed(fadeOut, delayMs);
        }

        private void fadeOut() {
            layer.animate().alpha(0f).setDuration(FADE_MS).withEndAction(() -> layer.setVisibility(View.GONE));
        }

        private void hide() {
            if (layer.getVisibility() == View.GONE) return;
            layer.removeCallbacks(fadeOut);
            layer.animate().cancel();
            layer.setVisibility(View.GONE);
        }
    }

    static boolean isInPictureInPicture(Activity activity) {
        return Build.VERSION.SDK_INT >= 24 && activity != null && activity.isInPictureInPictureMode();
    }

    /** A dark pill: icon, bar, and a text such as "밝기 47%". */
    private static final class Slider extends View {
        static final int WIDTH_DP = 280;
        static final int HEIGHT_DP = 44;

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final LevelIcon icon;
        private String label = "";
        private int percent;

        Slider(Context context) {
            super(context);
            icon = new LevelIcon(LevelIcon.BRIGHTNESS, dp(24));
            text.setColor(0xFFFFFFFF);
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            text.setTextAlign(Paint.Align.RIGHT);
        }

        int dp(float value) {
            return Math.round(value * getResources().getDisplayMetrics().density);
        }

        void set(int kind, String newLabel, int newPercent) {
            icon.setKind(kind);
            label = newLabel;
            percent = newPercent;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float height = getHeight();
            float middle = height / 2f;
            rect.set(0, 0, getWidth(), height);
            paint.setColor(0xB3000000);
            canvas.drawRoundRect(rect, middle, middle, paint);

            int size = dp(24);
            int left = dp(14);
            int top = Math.round(middle - size / 2f);
            icon.setBounds(left, top, left + size, top + size);
            icon.draw(canvas);

            // The bar ends before the widest text ("밝기 100%"), so it does not move with the digits.
            float right = getWidth() - dp(16);
            text.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 14, getResources().getDisplayMetrics()));
            float widest = text.measureText(label + " 100%");
            float room = getWidth() * 0.45f;
            if (widest > room) { // Large system font.
                text.setTextSize(text.getTextSize() * room / widest);
                widest = room;
            }
            canvas.drawText(label + " " + percent + "%", right,
                    middle - (text.ascent() + text.descent()) / 2f, text);

            float half = dp(2);
            float from = left + size + dp(12);
            float to = right - widest - dp(12);
            rect.set(from, middle - half, to, middle + half);
            paint.setColor(0x4DFFFFFF);
            canvas.drawRoundRect(rect, half, half, paint);
            float at = from + (to - from) * percent / 100f;
            rect.right = at;
            paint.setColor(0xFF816BFF);
            canvas.drawRoundRect(rect, half, half, paint);
            paint.setColor(0xFFFFFFFF);
            canvas.drawCircle(at, middle, dp(6), paint);
        }
    }
}
