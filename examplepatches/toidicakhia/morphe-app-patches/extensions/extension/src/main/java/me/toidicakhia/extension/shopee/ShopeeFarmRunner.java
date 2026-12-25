/*
 * Copyright (C) 2026 Nityanantan (https://github.com/nityanantan23/nity-mods)
 * Copyright (C) 2026 toidicakhia
 * Modified 2026-12-20 by toidicakhia (https://github.com/toidicakhia/morphe-app-patches): adapted for Shopee VN (com.shopee.vn), in-app Farm & daily check-in scope, Vietnam time (Asia/Ho_Chi_Minh).
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.shopee;

import android.app.Activity;
import android.app.Application;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TimeZone;
import java.util.UUID;

/** Foreground runner operating solely on resumed Shopee VN/PH views and the allowlisted Farm WebView. */
public final class ShopeeFarmRunner implements Application.ActivityLifecycleCallbacks {
    private static final String FARM_SCRIPT_ASSET = "shopee-farm/shopee-farm-runner.js";
    private static final String OPTIONS_PLACEHOLDER = "__FARM_OPTIONS__";
    private static final String PREF_STATUS = "inAppStatus";
    private static final String PREF_LAST_AUTO_DATE = "inAppLastAutoDate";

    private static final long SESSION_TIMEOUT_MS = 90_000L;
    private static final long COLD_START_GRACE_OFFSET_MS = 55_000L;
    private static final long AWAY_STOP_MS = 2_500L;
    private static final long ACTION_INTERVAL_MS = 1_100L;
    private static final long TICK_INTERVAL_MS = 750L;
    private static final long DAILY_TICK_MS = 30_000L;
    private static final long RESUME_DELAY_MS = 1_600L;
    private static final int MAX_ACTIONS_BASE = 8;
    private static final int MAX_ACTIONS_FRIENDS = 16;
    private static final int MAX_WALK_DEPTH = 32;
    private static final int MAX_WALK_NODES = 2_500;
    private static final int MAX_DESC_DEPTH = 8;
    private static final int MAX_DESC_NODES = 64;
    private static final int COINS_STABLE_TICKS = 3;

    private static final List<String> WAITING_STATUSES = Arrays.asList(
            "loading",
            "waiting_for_reward",
            "waiting_for_picker",
            "waiting_for_plant",
            "watering_busy",
            "waiting_for_water",
            "waiting_for_rain",
            "waiting_for_friends"
    );

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());
    private static ShopeeFarmRunner instance;
    private static WeakReference<Activity> current = new WeakReference<>(null);
    private static WeakReference<TextView> stopViewRef = new WeakReference<>(null);
    private static Context appContext;

    private static boolean running;
    private static boolean busy;
    private static boolean farmOpened;
    private static boolean checkinTapped;
    private static boolean checkinConfirmedNoted;
    private static long generation;
    private static long deadline;
    private static long lastAction;
    private static long awaySince;
    private static int actions;
    private static int coinsStable;
    private static String session;
    private static String cachedScript;

    private static final Runnable TICK = ShopeeFarmRunner::step;
    private static final Runnable DAILY_TICK = new Runnable() {
        @Override
        public void run() {
            Activity activity = current.get();
            if (activity != null) {
                maybeDaily(activity);
                HANDLER.postDelayed(this, DAILY_TICK_MS);
            }
        }
    };

    private ShopeeFarmRunner() {
    }

    public static void install(Context context) {
        if (context == null || instance != null || !ShopeeFarmFeatures.isFarmEnabled(context)) {
            return;
        }
        Context app = context.getApplicationContext();
        if (!(app instanceof Application)) {
            return;
        }
        appContext = app;
        instance = new ShopeeFarmRunner();
        ((Application) app).registerActivityLifecycleCallbacks(instance);
    }

    public static String status(Context context) {
        if (context == null) return "Ready — no Accessibility needed";
        return ShopeeFarmActivity.prefs(context)
                .getString(PREF_STATUS, "Ready — no Accessibility needed");
    }

    private static void note(String value) {
        if (appContext != null) {
            ShopeeFarmActivity.prefs(appContext).edit().putString(PREF_STATUS, value).apply();
        }
        try {
            Log.i("ShopeeFarm", value);
        } catch (Throwable ignored) {
        }
    }

    public static void begin(Activity activity, boolean openCoinsFirst) {
        if (activity == null) return;
        install(activity);
        if (!ShopeeFarmFeatures.isFarmEnabled(activity)) return;

        running = false;
        busy = false;
        HANDLER.removeCallbacks(TICK);
        removeStop();

        running = true;
        actions = 0;
        coinsStable = 0;
        busy = false;
        farmOpened = !openCoinsFirst;
        checkinTapped = false;
        checkinConfirmedNoted = false;
        awaySince = 0L;
        lastAction = 0L;
        session = UUID.randomUUID().toString();
        generation++;
        deadline = SystemClock.elapsedRealtime() + SESSION_TIMEOUT_MS;

        if (openCoinsFirst) {
            note("Opening Shopee Coins — Farm runner");
            if (!ShopeeFarmActivity.openCoins(activity)) {
                stop("Could not open Shopee Coins");
                return;
            }
        } else {
            note("Waiting for open Shopee Farm WebView...");
            activity.finish();
        }
        HANDLER.postDelayed(TICK, RESUME_DELAY_MS);
    }

    public static void stop(String reason) {
        running = false;
        generation++;
        busy = false;
        HANDLER.removeCallbacks(TICK);
        removeStop();
        if (reason != null) note(reason);
        HANDLER.postDelayed(() -> {
            Activity activity = current.get();
            if (!running && activity != null) {
                showEntry(activity);
            }
        }, 600L);
    }

    private static void removeStop() {
        TextView view = stopViewRef.get();
        stopViewRef.clear();
        if (view != null) {
            try {
                if (view.getParent() instanceof ViewGroup) {
                    ((ViewGroup) view.getParent()).removeView(view);
                }
            } catch (Exception ignored) {
            }
        }
    }

    private static void showStop(Activity activity) {
        showControl(activity, true);
    }

    private static void showEntry(Activity activity) {
        if (activity != null
                && !(activity instanceof ShopeeFarmActivity)
                && !activity.isFinishing()
                && !activity.isDestroyed()
                && activity.hasWindowFocus()) {
            showControl(activity, false);
        }
    }

    private static void showControl(Activity activity, boolean active) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        TextView existing = stopViewRef.get();
        if (existing != null
                && existing.getContext() == activity
                && Boolean.valueOf(active).equals(existing.getTag())) {
            existing.bringToFront();
            return;
        }
        removeStop();
        View root = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(root instanceof FrameLayout)) return;

        TextView button = new TextView(activity);
        button.setElevation(100f);
        button.setTag(active);
        button.setText(active ? "STOP · Farm" : "FARM");
        button.setTextColor(0xffffffff);
        button.setBackgroundColor(0xee183224);
        button.setPadding(22, 14, 22, 14);
        button.setOnClickListener(v -> {
            if (active) {
                stop("Stopped by you");
                showEntry(activity);
            } else {
                try {
                    activity.startActivity(new Intent(activity, ShopeeFarmActivity.class));
                } catch (Exception ignored) {
                }
            }
        });

        int topMargin = 24;
        int statusBarResId = activity.getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (statusBarResId > 0) {
            topMargin += activity.getResources().getDimensionPixelSize(statusBarResId);
        }
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END
        );
        params.topMargin = topMargin;
        ((FrameLayout) root).addView(button, params);
        stopViewRef = new WeakReference<>(button);
    }

    private static void walk(View view, List<View> out, int depth) {
        if (view == null || depth > MAX_WALK_DEPTH || out.size() >= MAX_WALK_NODES) return;
        if (view.isShown()) out.add(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                walk(group.getChildAt(i), out, depth + 1);
            }
        }
    }

    private static String text(View view) {
        return view instanceof TextView ? String.valueOf(((TextView) view).getText()).trim() : "";
    }

    private static String descendantText(View view) {
        if (view == null) return "";
        StringBuilder out = new StringBuilder();
        int[] visited = {0};
        collectDescendantText(view, out, 0, visited);
        return out.toString().replaceAll("\\s+", " ").trim();
    }

    private static void collectDescendantText(View view, StringBuilder out, int depth, int[] visited) {
        if (view == null || depth > MAX_DESC_DEPTH || visited[0] >= MAX_DESC_NODES || !view.isShown()) {
            return;
        }
        visited[0]++;
        String value = text(view);
        if (!value.isEmpty()) {
            if (out.length() > 0) out.append(' ');
            out.append(value);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collectDescendantText(group.getChildAt(i), out, depth + 1, visited);
            }
        }
    }

    private static boolean click(Activity activity, View target) {
        if (!running
                || current.get() != activity
                || !activity.hasWindowFocus()
                || !target.isShown()
                || !target.isEnabled()) {
            return false;
        }
        Rect rect = new Rect();
        if (!target.getGlobalVisibleRect(rect) || rect.isEmpty()) return false;
        if (target.isClickable() && target.performClick()) return true;
        // React Native Pressability listens to the activity's normal touch stream.
        View root = activity.getWindow().getDecorView();
        int[] origin = new int[2];
        root.getLocationOnScreen(origin);
        long now = SystemClock.uptimeMillis();
        float x = rect.exactCenterX() - origin[0];
        float y = rect.exactCenterY() - origin[1];
        MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, x, y, 0);
        MotionEvent up = MotionEvent.obtain(now, now + 80L, MotionEvent.ACTION_UP, x, y, 0);
        boolean accepted = root.dispatchTouchEvent(down);
        root.dispatchTouchEvent(up);
        down.recycle();
        up.recycle();
        return accepted;
    }

    private static void next() {
        if (running) {
            HANDLER.postDelayed(TICK, TICK_INTERVAL_MS);
        }
    }

    private static void step() {
        if (!running) return;
        try {
            long now = SystemClock.elapsedRealtime();
            Context limitContext = appContext != null ? appContext : current.get();
            int maxActions = ShopeeFarmFeatures.isFriendsEnabled(limitContext)
                    ? MAX_ACTIONS_FRIENDS
                    : MAX_ACTIONS_BASE;
            if (now > deadline || actions >= maxActions) {
                stop("Session limit reached");
                return;
            }
            if (appContext != null) {
                KeyguardManager keyguard = (KeyguardManager) appContext.getSystemService(Context.KEYGUARD_SERVICE);
                if (keyguard != null && keyguard.isKeyguardLocked()) {
                    stop("Stopped: phone locked");
                    return;
                }
            }
            Activity activity = current.get();
            if (activity == null || activity.isFinishing() || activity.isDestroyed() || !activity.hasWindowFocus()) {
                if (awaySince == 0L) awaySince = now;
                if (now - awaySince > AWAY_STOP_MS) {
                    stop("Stopped: Shopee is not in front");
                    return;
                }
                next();
                return;
            }
            awaySince = 0L;
            if (activity instanceof ShopeeFarmActivity) {
                next();
                return;
            }
            showStop(activity);
            if (busy || now - lastAction < ACTION_INTERVAL_MS) {
                next();
                return;
            }
            if (ShopeeFarmPolicy.isCaptchaActivityClass(activity.getClass().getName())) {
                stop("Needs your attention: captcha or verification");
                return;
            }

            View root = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            ArrayList<View> nodes = new ArrayList<>();
            walk(root, nodes, 0);

            StringBuilder combined = new StringBuilder();
            for (View node : nodes) {
                String value = text(node);
                if (!value.isEmpty()) {
                    combined.append(value).append('\n');
                }
            }
            String page = combined.toString();
            if (ShopeeFarmPolicy.needsAttention(page)) {
                stop("Needs your attention: sign-in or verification");
                return;
            }

            for (View node : nodes) {
                if (node instanceof WebView) {
                    WebView webView = (WebView) node;
                    Rect visible = new Rect();
                    String url = webView.getUrl();
                    if (webView.getGlobalVisibleRect(visible)
                            && !visible.isEmpty()
                            && ShopeeFarmPolicy.isAllowedFarmUrl(url)) {
                        farmOpened = true;
                        runFarmJs(webView, activity);
                        return;
                    }
                }
            }

            if (!farmOpened && ShopeeFarmPolicy.isCoinsPage(page)) {
                if (ShopeeFarmFeatures.isCheckinEnabled(activity) && !checkinTapped) {
                    View testIdButton = findCheckinTestIdNode(nodes);
                    String testIdLabel = testIdButton != null ? descendantText(testIdButton) : "";
                    if (ShopeeFarmPolicy.isCheckinAlreadyClaimed(page)
                            || (!testIdLabel.isEmpty() && ShopeeFarmPolicy.isCheckinButtonAlreadyClaimed(testIdLabel))) {
                        checkinTapped = true;
                        note("Daily check-in already claimed today; opening Farm");
                    } else {
                        View checkinTarget = findCheckinTarget(nodes, testIdButton, testIdLabel);
                        if (checkinTarget != null && click(activity, checkinTarget)) {
                            checkinTapped = true;
                            actions++;
                            lastAction = now;
                            note("Pressed daily check-in once; waiting for Shopee state");
                            next();
                            return;
                        }
                    }
                }
                if (checkinTapped && !checkinConfirmedNoted && ShopeeFarmPolicy.isCheckinConfirmed(page)) {
                    checkinConfirmedNoted = true;
                    note("Check-in confirmed by Shopee; opening Farm");
                }
                if (++coinsStable < COINS_STABLE_TICKS) {
                    next();
                    return;
                }
                for (View node : nodes) {
                    if (ShopeeFarmPolicy.isFarmTileText(text(node))) {
                        if (click(activity, node)) {
                            farmOpened = true;
                            actions++;
                            lastAction = now;
                            note("Opened Farm from its live Coins view");
                            next();
                            return;
                        }
                    }
                }
            }

            if (now > deadline - COLD_START_GRACE_OFFSET_MS && !farmOpened) {
                stop("No Shopee Coins or Farm view found — open Shopee Farm and try again");
                return;
            }
            next();
        } catch (Exception ignored) {
            stop("Stopped: unsupported app state");
        }
    }

    private static View findCheckinTestIdNode(List<View> nodes) {
        for (View node : nodes) {
            if (!node.isShown()) continue;
            if (ShopeeFarmPolicy.isCheckinTestId(node.getTag())
                    || ShopeeFarmPolicy.isCheckinTestId(node.getContentDescription())) {
                return node;
            }
        }
        return null;
    }

    private static View findCheckinTarget(List<View> nodes, View testIdButton, String testIdLabel) {
        if (testIdButton != null) {
            if (!testIdLabel.isEmpty()
                    && !ShopeeFarmPolicy.needsAttention(testIdLabel)
                    && !ShopeeFarmPolicy.isCheckinButtonAlreadyClaimed(testIdLabel)
                    && ShopeeFarmPolicy.isCheckinControlText(testIdLabel)) {
                return testIdButton;
            }
            return null;
        }
        for (View node : nodes) {
            if (ShopeeFarmPolicy.isCheckinControlText(text(node))) {
                return node;
            }
        }
        return null;
    }

    private static void runFarmJs(WebView webView, Activity activity) throws Exception {
        if (cachedScript == null) {
            Context assetContext = appContext != null ? appContext : activity.getApplicationContext();
            try (InputStream in = assetContext.getAssets().open(FARM_SCRIPT_ASSET)) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int read;
                while ((read = in.read(buffer)) > 0) {
                    out.write(buffer, 0, read);
                }
                cachedScript = out.toString("UTF-8");
            }
        }
        Context featureContext = appContext != null ? appContext : activity;
        JSONObject options = new JSONObject()
                .put("session", session)
                .put("farm", true)
                .put("rain", ShopeeFarmFeatures.isRainEnabled(featureContext))
                .put("friends", ShopeeFarmFeatures.isFriendsEnabled(featureContext));
        final long token = generation;
        busy = true;
        webView.evaluateJavascript(cachedScript.replace(OPTIONS_PLACEHOLDER, options.toString()), raw -> {
            if (!running || token != generation) return;
            busy = false;
            try {
                Log.i("ShopeeFarm", "JS: " + raw);
            } catch (Throwable ignored) {
            }
            if (current.get() != activity || !activity.hasWindowFocus()) {
                next();
                return;
            }
            if (raw == null || "null".equals(raw)) {
                stop("Farm adapter returned an unsupported state");
                return;
            }
            try {
                JSONObject result = new JSONObject(raw);
                String state = result.optString("status");
                if ("action".equals(state)) {
                    actions++;
                    lastAction = SystemClock.elapsedRealtime();
                    note("Farm: " + result.optString("action"));
                } else if ("reward_confirmation".equals(state)) {
                    stop("Shopee confirmed Farm reward: " + result.optString("reward") + ". Check Shopee "
                            + ShopeeFarmPolicy.regionFor(activity.getPackageName()).currency + " for credit.");
                    return;
                } else if ("needs_attention".equals(state)) {
                    stop("Needs your attention: captcha, sign-in, or unusual activity");
                    return;
                } else if (!WAITING_STATUSES.contains(state)) {
                    stop("Farm: " + state.replace('_', ' '));
                    return;
                }
            } catch (Exception ignored) {
                stop("Farm adapter returned an unsupported state");
                return;
            }
            next();
        });
    }

    private static void maybeDaily(Activity activity) {
        if (running
                || activity == null
                || activity instanceof ShopeeFarmActivity
                || !ShopeeFarmFeatures.isDailyScheduleEnabled(activity)) {
            return;
        }
        if (!ShopeeFarmActivity.prefs(activity).getBoolean("autoDaily", false)) {
            return;
        }
        long now = System.currentTimeMillis();
        TimeZone zone = ShopeeFarmDailyPolicy.zoneFor(activity.getPackageName());
        int hour = ShopeeFarmActivity.prefs(activity).getInt("autoHour", 9);
        int minute = ShopeeFarmActivity.prefs(activity).getInt("autoMinute", 0);
        String lastDate = ShopeeFarmActivity.prefs(activity).getString(PREF_LAST_AUTO_DATE, "");
        if (!ShopeeFarmDailyPolicy.due(now, lastDate, hour, minute, zone)) {
            return;
        }
        KeyguardManager keyguard = (KeyguardManager) activity.getSystemService(Context.KEYGUARD_SERVICE);
        if ((keyguard != null && keyguard.isKeyguardLocked())
                || current.get() != activity
                || !activity.hasWindowFocus()) {
            return;
        }
        ShopeeFarmActivity.prefs(activity)
                .edit()
                .putString(PREF_LAST_AUTO_DATE, ShopeeFarmDailyPolicy.day(now, zone))
                .commit();
        begin(activity, true);
    }

    @Override
    public void onActivityResumed(Activity activity) {
        current = new WeakReference<>(activity);
        HANDLER.removeCallbacks(DAILY_TICK);
        HANDLER.postDelayed(DAILY_TICK, DAILY_TICK_MS);
        HANDLER.postDelayed(() -> {
            if (current.get() == activity) {
                if (running) {
                    HANDLER.removeCallbacks(TICK);
                    HANDLER.post(TICK);
                } else {
                    showEntry(activity);
                    maybeDaily(activity);
                }
            }
        }, RESUME_DELAY_MS);
    }

    @Override
    public void onActivityPaused(Activity activity) {
        if (current.get() == activity) {
            current.clear();
            HANDLER.removeCallbacks(DAILY_TICK);
            removeStop();
        }
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
    }

    @Override
    public void onActivityStarted(Activity activity) {
    }

    @Override
    public void onActivityStopped(Activity activity) {
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        if (current.get() == activity) {
            current.clear();
            removeStop();
        }
    }
}
