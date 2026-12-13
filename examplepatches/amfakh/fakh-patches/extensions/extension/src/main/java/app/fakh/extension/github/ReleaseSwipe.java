/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.accounts.AuthenticatorDescription;
import android.accounts.AuthenticatorException;
import android.accounts.OperationCanceledException;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.ContextWrapper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.fakh.extension.shared.Features;

/**
 * Lets a swipe on a release open the next or previous release of the list it was opened from. The list screen hands
 * over the tags it shows through {@link #remember}, and the release screen calls {@link #attach}, which listens to the
 * touches of its window while the screen is shown.
 */
@SuppressWarnings("unused")
public final class ReleaseSwipe {
    private static final String KEY = "fakh_release_swipe";

    /** A swipe shorter than this, in dp, is not one. */
    private static final int MIN_DISTANCE = 80;

    /** A touch starting this close to a side edge, in dp, belongs to the system's Back gesture. */
    private static final int EDGE = 28;

    private static final long MAX_DURATION = 700;

    /** How old, in ms, the saved tags of a repository get before they are fetched again. */
    private static final long CACHE_AGE = 3600000;

    /** How far a release slides, as a share of the screen width, and how long it takes out and in, in ms. */
    private static final float SLIDE = 0.3f;
    private static final long OUT = 130;
    private static final long IN = 220;

    /** How long, in ms, a slide waits for the release to load. */
    private static final long LOAD_LIMIT = 4000;


    /** The release screen being shown and the view the swipe is read on. */
    private static final class Target {
        final Object fragment;
        final View view;

        Target(Object fragment, View view) {
            this.fragment = fragment;
            this.view = view;
        }
    }

    private static String repository = "";
    private static List<String> tags = new ArrayList<>();
    private static String fetching = "";
    private static int incoming;
    private static long incomingAt;
    private static Target target;
    private static float downX;
    private static float downY;
    private static long downTime;
    private static boolean tracking;

    private ReleaseSwipe() {
    }

    /** Filled by the patch with the call of the release screen's owner, repository and tag getter. */
    public static String[] info(Object fragment) {
        return null;
    }

    /** Filled by the patch with the call that opens the release [tag] of the screen's repository. */
    public static void open(Object fragment, String tag) {
    }

    /**
     * Called by the release list screen when a release is opened.
     *
     * @param owner    the owner of the repository
     * @param name     the name of the repository
     * @param state    the state of the list, which holds the latest release and the others
     * @param tagField the name of the field that holds the tag of a release
     */
    public static void remember(String owner, String name, Object state, String tagField) {
        try {
            if (!Features.on(KEY) || state == null) return;
            Object holder = null;
            List<?> others = null;
            for (Object value : values(state)) {
                List<?> list = value == null ? null : listOf(value);
                if (list != null && !list.isEmpty()) {
                    holder = value;
                    others = list;
                }
            }
            if (holder == null) return;
            Class<?> type = others.get(0).getClass();
            Field field = type.getDeclaredField(tagField);
            field.setAccessible(true);
            List<String> found = new ArrayList<>();
            for (Object value : values(holder)) {
                if (value != null && value.getClass() == type) add(found, (String) field.get(value));
            }
            for (Object release : others) add(found, (String) field.get(release));
            synchronized (ReleaseSwipe.class) {
                repository = owner + "/" + name;
                tags = found;
            }
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w("FakhPatches", "Release swipe", error);
        }
    }

    private static void add(List<String> found, String tag) {
        if (tag != null && !found.contains(tag)) found.add(tag);
    }

    /** The values of the fields of [object], static ones left out. */
    private static List<Object> values(Object object) throws IllegalAccessException {
        List<Object> values = new ArrayList<>();
        for (Field field : object.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            values.add(field.get(object));
        }
        return values;
    }

    /** The list in a field of [object], or null when it has none. */
    private static List<?> listOf(Object object) {
        try {
            for (Object value : values(object)) if (value instanceof List) return (List<?>) value;
        } catch (IllegalAccessException error) {
            Log.w("FakhPatches", "Release swipe", error);
        }
        return null;
    }

    /**
     * Injected at the start of ReleaseFragment.onViewCreated.
     *
     * @param fragment the release screen
     * @param view     the root view of the screen
     */
    public static void attach(Object fragment, View view) {
        try {
            if (view == null || !Features.on(KEY)) return;
            view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View attached) {
                    show(fragment, attached);
                }

                @Override
                public void onViewDetachedFromWindow(View detached) {
                    if (target != null && target.view == detached) target = null;
                }
            });
            if (view.isAttachedToWindow()) show(fragment, view);
        } catch (RuntimeException error) {
            Log.w("FakhPatches", "Release swipe", error);
        }
    }

    private static void show(Object fragment, View view) {
        target = new Target(fragment, view);
        slideIn(view);
        fetchIfMissing(fragment, view.getContext().getApplicationContext());
        Window window = windowOf(view.getContext());
        if (window == null) return;
        Window.Callback callback = window.getCallback();
        if (callback == null) return;
        if (Proxy.isProxyClass(callback.getClass()) && Proxy.getInvocationHandler(callback) instanceof Listener) return;
        window.setCallback((Window.Callback) Proxy.newProxyInstance(
            Window.Callback.class.getClassLoader(), new Class<?>[] {Window.Callback.class}, new Listener(callback)));
    }

    /**
     * Fetches the tags of the repository when the list the release was opened from has not been seen, such as for a
     * release opened from a link. Only public repositories answer; for others swipes stay off.
     */
    private static void fetchIfMissing(Object fragment, Context context) {
        String[] release = info(fragment);
        if (release == null || release.length < 3) return;
        String key = release[0] + "/" + release[1];
        SharedPreferences saved = context.getSharedPreferences("fakh_release_swipe", Context.MODE_PRIVATE);
        synchronized (ReleaseSwipe.class) {
            if (key.equals(repository) && tags.contains(release[2])) return;
            if (key.equals(fetching)) return;
            // The anonymous API allows 60 requests an hour per address, so the tags of a repository are kept on the
            // device and fetched again only once they are an hour old.
            String kept = saved.getString("tags:" + key, "");
            if (!kept.isEmpty() && Arrays.asList(kept.split("\n")).contains(release[2])) {
                repository = key;
                tags = new ArrayList<>(Arrays.asList(kept.split("\n")));
                if (System.currentTimeMillis() - saved.getLong("at:" + key, 0) < CACHE_AGE) return;
            }
            fetching = key;
        }
        new Thread(() -> {
            try {
                HttpURLConnection connection = (HttpURLConnection) new URL(
                    "https://api.github.com/repos/" + key + "/releases?per_page=100").openConnection();
                connection.setConnectTimeout(8000);
                connection.setReadTimeout(8000);
                connection.setRequestProperty("Accept", "application/vnd.github+json");
                // The token goes only to this host, so a redirect is never followed.
                connection.setInstanceFollowRedirects(false);
                String token = token(context);
                if (token != null) connection.setRequestProperty("Authorization", "token " + token);
                int status = connection.getResponseCode();
                if (status != 200) {
                    Log.w("FakhPatches", "Release swipe: " + key + " answered " + status);
                    return;
                }
                StringBuilder body = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                    for (String line; (line = reader.readLine()) != null; ) body.append(line);
                }
                JSONArray releases = new JSONArray(body.toString());
                List<String> found = new ArrayList<>();
                for (int i = 0; i < releases.length(); i++) {
                    JSONObject item = releases.getJSONObject(i);
                    if (!item.optBoolean("draft")) add(found, item.optString("tag_name", null));
                }
                synchronized (ReleaseSwipe.class) {
                    repository = key;
                    tags = found;
                }
                saved.edit().putString("tags:" + key, TextUtils.join("\n", found))
                    .putLong("at:" + key, System.currentTimeMillis()).apply();
            } catch (IOException | JSONException | RuntimeException error) {
                Log.w("FakhPatches", "Release swipe", error);
            } finally {
                synchronized (ReleaseSwipe.class) {
                    if (key.equals(fetching)) fetching = "";
                }
            }
        }, "FakhReleaseSwipe").start();
    }

    /**
     * The token the app itself signs in with, which also lets private repositories answer and raises the limit of the
     * API from 60 to 5000 requests an hour. Read off the main thread; null when the app holds none.
     */
    private static String token(Context context) {
        try {
            AccountManager accounts = AccountManager.get(context);
            for (AuthenticatorDescription type : accounts.getAuthenticatorTypes()) {
                if (!type.packageName.equals(context.getPackageName())) continue;
                Account[] owned = accounts.getAccountsByType(type.type);
                if (owned.length > 0) return accounts.blockingGetAuthToken(owned[0], "GitHub OAuth", false);
            }
        } catch (IOException | AuthenticatorException | OperationCanceledException | RuntimeException error) {
            Log.w("FakhPatches", "Release swipe: no token, " + error.getClass().getSimpleName());
        }
        return null;
    }

    private static Window windowOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return ((Activity) context).getWindow();
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    /** Hands every call to the window's own callback, and reads the touches on the way. */
    private static final class Listener implements InvocationHandler {
        private final Window.Callback original;

        Listener(Window.Callback original) {
            this.original = original;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if ("dispatchTouchEvent".equals(method.getName()) && args != null && args.length == 1
                && args[0] instanceof MotionEvent) {
                try {
                    touch((MotionEvent) args[0]);
                } catch (RuntimeException error) {
                    Log.w("FakhPatches", "Release swipe", error);
                }
            }
            try {
                return method.invoke(original, args);
            } catch (InvocationTargetException error) {
                throw error.getCause();
            }
        }
    }

    private static void touch(MotionEvent event) {
        Target shown = target;
        if (shown == null || !Features.on(KEY)) {
            tracking = false;
            return;
        }
        float density = shown.view.getResources().getDisplayMetrics().density;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                int width = shown.view.getResources().getDisplayMetrics().widthPixels;
                tracking = shown.view.isShown() && event.getRawX() > EDGE * density
                    && event.getRawX() < width - EDGE * density
                    && !scrollsSideways(shown.view, (int) event.getRawX(), (int) event.getRawY());
                downX = event.getRawX();
                downY = event.getRawY();
                downTime = event.getEventTime();
                break;
            case MotionEvent.ACTION_POINTER_DOWN:
            case MotionEvent.ACTION_CANCEL:
                tracking = false;
                break;
            case MotionEvent.ACTION_UP:
                if (!tracking) break;
                tracking = false;
                float dx = event.getRawX() - downX;
                float dy = event.getRawY() - downY;
                if (Math.abs(dx) < MIN_DISTANCE * density || Math.abs(dx) < 2 * Math.abs(dy)) break;
                if (event.getEventTime() - downTime > MAX_DURATION) break;
                move(shown, dx < 0 ? 1 : -1);
                break;
            default:
                break;
        }
    }

    /** Whether a view under the point scrolls sideways, such as a wide code block, which keeps its own swipe. */
    private static boolean scrollsSideways(View view, int x, int y) {
        if (view.getVisibility() != View.VISIBLE) return false;
        int[] at = new int[2];
        view.getLocationOnScreen(at);
        if (x < at[0] || x >= at[0] + view.getWidth() || y < at[1] || y >= at[1] + view.getHeight()) return false;
        if (view.canScrollHorizontally(1) || view.canScrollHorizontally(-1)) return true;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (scrollsSideways(group.getChildAt(i), x, y)) return true;
            }
        }
        return false;
    }

    /** Opens the release [step] places after the shown one in the list, which is ordered from newest to oldest. */
    private static void move(Target shown, int step) {
        String[] release = info(shown.fragment);
        if (release == null || release.length < 3 || !(release[0] + "/" + release[1]).equals(repository)) return;
        int next = tags.indexOf(release[2]) + step;
        if (next < 0 || next >= tags.size() || tags.indexOf(release[2]) < 0) return;
        String tag = tags.get(next);
        View view = shown.view;
        float distance = view.getResources().getDisplayMetrics().widthPixels * SLIDE;
        // The shown release slides out the way the finger went, and the next one slides in from the other side.
        view.animate().translationX(-step * distance).alpha(0f).setDuration(OUT)
            .setInterpolator(new AccelerateInterpolator()).withEndAction(() -> {
                incoming = step;
                incomingAt = SystemClock.uptimeMillis();
                try {
                    open(shown.fragment, tag);
                } catch (RuntimeException error) {
                    incoming = 0;
                    view.setTranslationX(0f);
                    view.setAlpha(1f);
                    Log.w("FakhPatches", "Release swipe", error);
                }
            }).start();
    }

    /**
     * Slides the content of the release screen that was just opened in, when a swipe opened it. The release loads
     * first, so the slide waits for the list that holds its text, and the toolbar and the spinner stay where they are.
     */
    private static void slideIn(View view) {
        int step = incoming;
        incoming = 0;
        view.setTranslationX(0f);
        view.setAlpha(1f);
        if (step == 0 || SystemClock.uptimeMillis() - incomingAt > 2000) return;
        float distance = view.getResources().getDisplayMetrics().widthPixels * SLIDE;
        waitForContent(view, step, distance, SystemClock.uptimeMillis());
    }

    private static void waitForContent(View root, int step, float distance, long since) {
        View content = loading(root) ? null : content(root);
        if (content != null) {
            // Only the position moves; the app fades the text in itself.
            content.setTranslationX(step * distance);
            content.animate().translationX(0f).setDuration(IN).setInterpolator(new DecelerateInterpolator()).start();
        } else if (SystemClock.uptimeMillis() - since < LOAD_LIMIT && root.isAttachedToWindow()) {
            root.postOnAnimation(() -> waitForContent(root, step, distance, since));
        }
    }

    /** Whether a spinner is showing under [view]. */
    private static boolean loading(View view) {
        String name = view.getClass().getName();
        if (view.getVisibility() == View.VISIBLE && (name.contains("Progress") || name.contains("Indicator"))) return true;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) if (loading(group.getChildAt(i))) return true;
        }
        return false;
    }

    /** Whether a web view that is on screen and has a size sits under [view], which is where the release text is. */
    private static boolean hasText(View view) {
        if (view instanceof android.webkit.WebView) return view.isShown() && view.getHeight() > 0;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) if (hasText(group.getChildAt(i))) return true;
        }
        return false;
    }

    /** The first list under [view] that shows the release text, or null while the release is still loading. */
    private static View content(View view) {
        if (view.getVisibility() != View.VISIBLE) return null;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            if (view.getClass().getName().endsWith("RecyclerView") && hasText(view)) return view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = content(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }
}
