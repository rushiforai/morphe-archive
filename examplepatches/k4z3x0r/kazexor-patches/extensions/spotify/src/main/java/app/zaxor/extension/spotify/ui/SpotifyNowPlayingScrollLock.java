// extensions/spotify/src/main/java/app/zaxor/extension/spotify/ui/SpotifyNowPlayingScrollLock.java
// Java / Android API 26+ / Live-toggleable Now Playing vertical scroll lock with draggable padlock button
// Derived from sujaan13/spotify-scroll-lock-patches (GPL-3.0).

package app.zaxor.extension.spotify.ui;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.zaxor.extension.spotify.SpotifyI18n;
import app.zaxor.extension.spotify.SpotifySettings;

@SuppressWarnings("unused")
public final class SpotifyNowPlayingScrollLock {

    private static final String PREFS_NAME = "zaxor_spotify_scroll_lock";
    private static final String KEY_LOCKED = "locked";
    private static final String KEY_OFFSET_X = "offset_x";
    private static final String KEY_OFFSET_Y = "offset_y";
    private static final int BUTTON_SIZE_DP = 40;
    private static final int RIGHT_MARGIN_DP = 16;
    private static final int DEFAULT_OFFSET_Y_DP = 76;

    private static final Set<View> TARGETS = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<View, TextView> BUTTONS = new WeakHashMap<>();

    private static SharedPreferences prefs;
    private static boolean locked;
    private static String targetName;

    private SpotifyNowPlayingScrollLock() {
    }

    /** Body replaced at patch time with Now Playing scroll container class name. */
    public static String targetClassName() {
        return "com.spotify.nowplaying.scroll.view.PeekScrollView";
    }

    private static boolean isTarget(View view) {
        if (view == null) return false;
        if (targetName == null) targetName = targetClassName();
        return view.getClass().getName().equals(targetName);
    }

    public static void onScrollViewAttached(View view) {
        try {
            if (!isTarget(view)) return;
            loadPrefs(view.getContext());
            if (!SpotifySettings.isActive("now_playing_scroll_lock")) {
                removeButton(view);
                return;
            }
            if (TARGETS.add(view)) {
                view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                    @Override public void onViewAttachedToWindow(View v) {}
                    @Override public void onViewDetachedFromWindow(View v) {
                        removeButton(v);
                    }
                });
            }
            view.post(() -> attachButton(view));
        } catch (Throwable ignored) {
        }
    }

    /** Entry guard for onInterceptTouchEvent / onTouchEvent / onStartNestedScroll (zero allocation, reentrant-safe). */
    public static boolean shouldBlock(View view) {
        return locked && SpotifySettings.isActive("now_playing_scroll_lock") && isTarget(view);
    }

    /** Immediately attaches or removes padlock buttons when the user toggles the switch live. */
    public static void refresh() {
        boolean active = SpotifySettings.isActive("now_playing_scroll_lock");
        for (View target : new java.util.ArrayList<>(TARGETS)) {
            if (target == null) continue;
            if (!active) {
                removeButton(target);
            } else if (target.isAttachedToWindow()) {
                target.post(() -> attachButton(target));
            }
        }
    }

    private static void loadPrefs(Context context) {
        if (prefs != null || context == null) return;
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        locked = prefs.getBoolean(KEY_LOCKED, false);
    }

    private static void setLocked(boolean value) {
        locked = value;
        if (prefs != null) prefs.edit().putBoolean(KEY_LOCKED, value).apply();
        for (Map.Entry<View, TextView> e : BUTTONS.entrySet()) {
            styleButton(e.getValue());
            if (value && e.getKey().canScrollVertically(-1)) {
                try {
                    e.getKey().scrollTo(e.getKey().getScrollX(), 0);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static void styleButton(TextView btn) {
        btn.setText(locked ? "🔒" : "🔓");
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(locked ? Color.argb(225, 30, 215, 96) : Color.argb(150, 14, 18, 16));
        btn.setBackground(bg);
        btn.setContentDescription(locked
                ? SpotifyI18n.t("Now Playing scroll locked", "Đã khóa cuộn màn hình Đang phát")
                : SpotifyI18n.t("Now Playing scroll unlocked", "Đã mở khóa cuộn màn hình Đang phát"));
    }

    @SuppressLint("ClickableViewAccessibility")
    private static void attachButton(View target) {
        try {
            if (!SpotifySettings.isActive("now_playing_scroll_lock")) return;
            if (BUTTONS.containsKey(target) || !target.isAttachedToWindow()) return;
            View root = target.getRootView();
            View content = root.findViewById(android.R.id.content);
            ViewGroup container = content instanceof FrameLayout
                    ? (ViewGroup) content
                    : (root instanceof FrameLayout ? (ViewGroup) root : null);
            if (container == null) return;

            Context ctx = target.getContext();
            float density = ctx.getResources().getDisplayMetrics().density;
            int size = Math.round(BUTTON_SIZE_DP * density);
            int rightMargin = Math.round(RIGHT_MARGIN_DP * density);
            int defaultY = Math.round(DEFAULT_OFFSET_Y_DP * density);

            TextView btn = new TextView(ctx);
            btn.setGravity(Gravity.CENTER);
            btn.setTextSize(16f);
            btn.setElevation(8f * density);
            styleButton(btn);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size);
            lp.gravity = Gravity.TOP | Gravity.END;
            lp.rightMargin = rightMargin;
            lp.topMargin = defaultY;
            container.addView(btn, lp);
            BUTTONS.put(target, btn);

            if (prefs != null) {
                btn.setTranslationX(prefs.getFloat(KEY_OFFSET_X, 0f));
                btn.setTranslationY(prefs.getFloat(KEY_OFFSET_Y, 0f));
            }

            final int touchSlop = ViewConfiguration.get(ctx).getScaledTouchSlop();
            final float[] down = new float[4];
            final boolean[] dragging = {false};
            btn.setOnTouchListener((v, ev) -> {
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        down[0] = ev.getRawX();
                        down[1] = ev.getRawY();
                        down[2] = v.getTranslationX();
                        down[3] = v.getTranslationY();
                        dragging[0] = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = ev.getRawX() - down[0];
                        float dy = ev.getRawY() - down[1];
                        if (!dragging[0] && Math.hypot(dx, dy) > touchSlop) dragging[0] = true;
                        if (dragging[0]) {
                            v.setTranslationX(down[2] + dx);
                            v.setTranslationY(down[3] + dy);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (dragging[0]) {
                            if (prefs != null) {
                                prefs.edit()
                                        .putFloat(KEY_OFFSET_X, v.getTranslationX())
                                        .putFloat(KEY_OFFSET_Y, v.getTranslationY())
                                        .apply();
                            }
                        } else {
                            setLocked(!locked);
                        }
                        return true;
                    default:
                        return false;
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static void removeButton(View target) {
        TextView btn = BUTTONS.remove(target);
        if (btn != null && btn.getParent() instanceof ViewGroup) {
            ((ViewGroup) btn.getParent()).removeView(btn);
        }
    }
}
