/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.network;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.net.ConnectivityManager;
import android.view.Gravity;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketUiKit;
import me.toidicakhia.extension.shared.reflect.Reflect;

/**
 * Holds video Lockets on mobile data and hotspots. The player is built as usual but not told to
 * load, so only the still picture shows until the play button is tapped.
 */
public final class LocketLowData {
    private static final String TAG = "LocketLowData";

    private LocketLowData() {}

    static boolean isMetered(Context context) {
        ConnectivityManager manager =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        return manager != null && manager.isActiveNetworkMetered();
    }

    /** Hook: {@code Lj7a;}, before prepare. True means the caller must not start {@code player}. */
    public static boolean hold(Object player, TextureView texture) {
        try {
            if (!LocketSettings.LOW_DATA.isActive() || !isMetered(texture.getContext())) {
                return false;
            }
            Activity activity = findActivity(texture.getContext());
            ViewGroup content = activity == null ? null : activity.findViewById(android.R.id.content);
            if (content == null) {
                return false;
            }
            new PlayButton(activity, content, player, texture).attach();
            return true;
        } catch (Throwable error) {
            LocketLogger.w(TAG, "video started normally", error);
            return false;
        }
    }

    /** Follows the video on screen, and goes away with it. */
    private static final class PlayButton implements ViewTreeObserver.OnPreDrawListener,
            View.OnAttachStateChangeListener {
        private final ViewGroup content;
        private final WeakReference<Object> player;
        private final TextureView texture;
        private final TextView button;
        private ViewTreeObserver observer;

        PlayButton(Activity activity, ViewGroup content, Object player, TextureView texture) {
            this.content = content;
            this.player = new WeakReference<>(player);
            this.texture = texture;
            button = new TextView(activity);
            button.setText("\u25B6  " + LocketStrings.t("locket.low_data_play"));
            button.setTextSize(13f);
            button.setTextColor(LocketUiKit.COLOR_TEXT_PRIMARY);
            button.setTypeface(LocketFonts.brandBold(activity));
            button.setGravity(Gravity.CENTER);
            button.setSingleLine(true);
            button.setMinimumHeight(LocketUiKit.dp(activity, LocketUiKit.TOUCH_TARGET_DP));
            button.setPadding(LocketUiKit.dp(activity, 18), 0, LocketUiKit.dp(activity, 18), 0);
            button.setBackground(LocketUiKit.roundedRect(0xD91A1A1D, LocketUiKit.dp(activity, 24),
                    LocketUiKit.dp(activity, 1), 0x44FFFFFF));
            LocketUiKit.setButtonRole(button);
            button.setVisibility(View.INVISIBLE);
            button.setOnClickListener(view -> play());
        }

        void attach() {
            // One player per texture: a restarted one replaces the button of the one before.
            Object old = texture.getTag();
            if (old instanceof PlayButton) {
                ((PlayButton) old).detach();
            }
            texture.setTag(this);
            content.addView(button, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            texture.addOnAttachStateChangeListener(this);
            observer = content.getViewTreeObserver();
            observer.addOnPreDrawListener(this);
        }

        private void detach() {
            texture.removeOnAttachStateChangeListener(this);
            if (texture.getTag() == this) {
                texture.setTag(null);
            }
            if (observer.isAlive()) {
                observer.removeOnPreDrawListener(this);
            } else {
                content.getViewTreeObserver().removeOnPreDrawListener(this);
            }
            // Never change the view tree in the middle of a draw pass.
            content.post(() -> content.removeView(button));
        }

        private void play() {
            Object target = player.get();
            detach();
            if (target == null) {
                return;
            }
            try {
                Reflect.method(target.getClass(), "t").invoke(target);
                Reflect.method(target.getClass(), "C", boolean.class).invoke(target, true);
            } catch (Throwable error) {
                LocketLogger.w(TAG, "video could not start", error);
            }
        }

        @Override
        public boolean onPreDraw() {
            if (player.get() == null) {
                detach();
                return true;
            }
            int[] at = new int[2];
            int[] base = new int[2];
            texture.getLocationInWindow(at);
            content.getLocationInWindow(base);
            float x = centered(at[0] - base[0], texture.getWidth(), button.getWidth());
            float y = centered(at[1] - base[1], texture.getHeight(), button.getHeight());
            boolean visible = texture.getWidth() > 0 && button.getWidth() > 0 && isOnScreen(x, button.getWidth(),
                    content.getWidth()) && isOnScreen(y, button.getHeight(), content.getHeight())
                    && content.hasWindowFocus();
            button.setTranslationX(x);
            button.setTranslationY(y);
            int wanted = visible ? View.VISIBLE : View.INVISIBLE;
            if (button.getVisibility() != wanted) {
                button.setVisibility(wanted);
            }
            return true;
        }

        @Override
        public void onViewAttachedToWindow(View view) {}

        @Override
        public void onViewDetachedFromWindow(View view) {
            detach();
        }
    }

    private static Activity findActivity(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            current = ((ContextWrapper) current).getBaseContext();
        }
        return null;
    }

    static float centered(int start, int size, int button) {
        return start + (size - button) / 2f;
    }

    /** The middle of the button has to be on screen; a neighbouring page is not. */
    static boolean isOnScreen(float start, int size, int limit) {
        float middle = start + size / 2f;
        return middle > 0 && middle < limit;
    }
}
