/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 * Ported & fixed for Melo from crimera/piko#2432 by vippium.
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches.feed.rounded;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.lang.ref.WeakReference;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.settings.Settings;

public final class StoryCorners {
    static final String FRAME = "reel_viewer_media_container";
    static final int MAX_VIEWS = 12000;
    static final float RADIUS_DP = 16f;

    private static final RoundedFrames rounded = new RoundedFrames();
    private static volatile int cachedId;
    private static WeakReference<ViewGroup> cachedHost = new WeakReference<>(null);

    private StoryCorners() {
    }

    static boolean wanted() {
        return Boolean.TRUE.equals(SharedPref.getBooleanPref(Settings.ROUNDED_STORY_CORNERS));
    }

    static float radiusDp() {
        return RoundedFrames.radiusDp(Settings.ROUNDED_STORY_CORNER_RADIUS);
    }

    public static void refreshRadius() {
        try {
            if (!wanted()) return;
            rounded.updateAll(radiusDp());
        } catch (Throwable ignored) {
        }
    }

    static boolean isEmpty() {
        return rounded.isEmpty();
    }

    public static void register() {
        RoundedViewWatcher.register(MEMBER);
    }

    static void watch(Activity activity) {
        try {
            if (!RoundedViewWatcher.joined(activity, MEMBER)) {
                RoundedViewWatcher.join(activity, MEMBER);
            }
        } catch (Throwable ignored) {
        }
    }

    static void unwatch(Activity activity) {
        try {
            RoundedViewWatcher.leave(activity, MEMBER);
        } catch (Throwable ignored) {
        }
    }

    private static final RoundedViewWatcher.Member MEMBER = new RoundedViewWatcher.Member() {
        @Override
        public boolean active() {
            return wanted() || !rounded.isEmpty();
        }

        @Override
        public boolean preDraw(Activity activity, boolean laidOut) {
            try {
                if (!wanted()) {
                    if (!rounded.isEmpty()) rounded.putBack();
                    cachedHost = new WeakReference<>(null);
                    RoundedViewWatcher.leave(activity, this);
                    return false;
                }
                if (!laidOut) return false;
                int id = resolveId(activity);
                if (id == 0) return false;
                ViewGroup host = cachedHost.get();
                if (host != null && host.isAttachedToWindow() && host.isShown()) {
                    if (walk(host, id, new int[]{MAX_VIEWS})) return false;
                }
                walk(activity.getWindow().getDecorView(), id, new int[]{MAX_VIEWS});
            } catch (Throwable ignored) {
            }
            return false;
        }

        private int resolveId(Activity activity) {
            if (cachedId != 0) return cachedId;
            int id = activity.getResources().getIdentifier(FRAME, "id", activity.getPackageName());
            if (id != 0) cachedId = id;
            return id;
        }

        private boolean walk(View view, int id, int[] budget) {
            if (budget[0]-- <= 0) return false;
            if (view.getId() == id) {
                rounded.round(view, radiusDp() * view.getResources().getDisplayMetrics().density);
                cacheHost(view);
                return true;
            }
            boolean found = false;
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) {
                    found |= walk(group.getChildAt(i), id, budget);
                }
            }
            return found;
        }

        private void cacheHost(View frame) {
            ViewParent parent = frame.getParent();
            if (parent instanceof ViewGroup && parent.getParent() instanceof ViewGroup) {
                cachedHost = new WeakReference<>((ViewGroup) parent.getParent());
            } else if (parent instanceof ViewGroup) {
                cachedHost = new WeakReference<>((ViewGroup) parent);
            }
        }
    };

    static void idForTests(int id) {
        cachedId = id;
    }

    static void resetForTests() {
        cachedId = 0;
        cachedHost = new WeakReference<>(null);
        rounded.putBack();
    }
}
