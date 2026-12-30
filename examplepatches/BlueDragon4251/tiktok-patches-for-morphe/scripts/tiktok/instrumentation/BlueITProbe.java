package dev.blueit.smoke;

import android.app.Activity;
import android.app.Application;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import android.app.Fragment;
import android.app.FragmentManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.SystemClock;
import android.preference.Preference;
import android.preference.PreferenceFragment;
import android.preference.PreferenceScreen;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Disposable CI emulator only. No logins, remote actions, or user content. */
@SuppressWarnings("deprecation")
public final class BlueITProbe {
    private static final String TAG = "BlueITProbe";
    private static boolean started;
    private final Context target;

    private BlueITProbe(Context target) { this.target = target; }

    public static synchronized void boot(Activity entry) {
        if (started) return;
        started = true;
        final Context app = entry.getApplicationContext();
        Log.i(TAG, "BOOT");
        new Handler(Looper.getMainLooper()).postDelayed(() ->
                new Thread(() -> new BlueITProbe(app).runTests(), "BlueIT-Tests").start(), 10000);
    }

    private void runOnMainSync(Runnable work) {
        java.util.concurrent.FutureTask<Void> task = new java.util.concurrent.FutureTask<>(work, null);
        new Handler(Looper.getMainLooper()).post(task);
        try { task.get(12, TimeUnit.SECONDS); }
        catch (Exception failure) { throw new AssertionError(failure); }
    }

    private void finish(int code, Bundle result) {
        for (String key : result.keySet()) {
            Log.i(TAG, "RESULT " + key + "=" + result.getString(key));
        }
        Log.i(TAG, "CODE " + code);
    }
    private static final String ACTIVITY =
            "com.bytedance.ies.ugc.aweme.commercialize.compliance.personalization.AdPersonalizationActivity";
    private static final String SETTINGS = "app.morphe.extension.tiktok.settings.";
    private static final String FRAGMENT = SETTINGS + "preference.BlueITPreferenceFragment";
    private static final String[] FLAGS = {
        "feedFilter", "seenVideoFilter", "advancedFeedFilter", "featureGateRecorder",
        "feedNavigation", "commentTranslation", "hideCommentQuickReactions",
        "copyCommentsWithoutUsername", "download", "advancedDownloads",
        "originalPhotoModeDownloader", "simSpoof", "captchaPopupSuppression",
        "promotionalBanners", "automaticClearDisplay", "themeEngine", "gestureRemapper",
        "longPressSpeedLock", "disableLongPressQuickShare", "nonPersonalizedSearch",
        "liveSearch", "seekbarThumbnail", "stopVideoLooping", "resumeVideoAfterScroll",
        "externalBrowser", "alwaysShowPublishDate", "diagnostics"
    };
    private static final List<String> OPT_IN = Arrays.asList(
            "automaticClearDisplay", "themeEngine", "diagnostics");
    private static final String[] SECTIONS = {
        "Feed filter", "Feed navigation", "Interface", "Comments and translation",
        "Downloads", "Bypass regional restriction", "App behavior", "Diagnostics"
    };
    private final Bundle report = new Bundle();
    private final String profile = "all";
    private String stage = "launch";
    private Activity activity;

    // The setup flow may start another activity while we're checking a section.
    // Ask Android to bring the existing settings instance back. Never interact with
    // the other window, accept consent, or send an action to a remote service.
    private void restoreSettings() {
        Intent show = new Intent("blueit_service_settings")
                .setClassName(target, ACTIVITY)
                .putExtra("blueit_service", true)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        target.startActivity(show);
    }

    private void mark(String next) {
        stage = next;
        Log.i(TAG, "phase=" + next);
    }

    private static String detail(Throwable error) {
        Throwable cause = error.getCause() == null ? error : error.getCause();
        for (StackTraceElement frame : error.getStackTrace()) {
            if (frame.getClassName().startsWith("dev.blueit.smoke.") && !"require".equals(frame.getMethodName())) {
                return cause.getClass().getSimpleName() + "_" + frame.getLineNumber();
            }
        }
        return cause.getClass().getSimpleName();
    }

    private void startSettings(Intent intent) throws Exception {
        CountDownLatch resumed = new CountDownLatch(1);
        Application app = (Application) target.getApplicationContext();
        Application.ActivityLifecycleCallbacks events = new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(Activity a) {
                if (ACTIVITY.equals(a.getClass().getName())) {
                    activity = a;
                    resumed.countDown();
                }
            }
            @Override public void onActivityCreated(Activity a, Bundle b) {}
            @Override public void onActivityStarted(Activity a) {}
            @Override public void onActivityPaused(Activity a) {}
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            @Override public void onActivityDestroyed(Activity a) {}
        };
        app.registerActivityLifecycleCallbacks(events);
        try {
            app.startActivity(intent);
            mark("await_resume");
            require(resumed.await(25, TimeUnit.SECONDS));
        } finally {
            app.unregisterActivityLifecycleCallbacks(events);
        }
    }

    private void runTests() {
        try {
            boolean all = "all".equals(profile);
            require(all || "default".equals(profile));
            mark("launch");
            Intent intent = new Intent("blueit_service_settings")
                    .setClassName(target, ACTIVITY)
                    .putExtra("blueit_service", true)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startSettings(intent);
            mark("created");
            require(activity != null && ACTIVITY.equals(activity.getClass().getName()));
            mark("master");
            inspect(() -> {
                PreferenceFragment root = current();
                require(hasHeading(root.getView(), "BlueIT Service"));
                require(find(root, "Feature Gate Lab") != null);
                require((find(root, "BlueIT tools") != null) == all);
                require((find(root, "Diagnostics") != null) == all);
            });
            mark("flags");
            checkFlags(activity.getClassLoader(), all);
            if (all) {
                mark("blueit_tools");
                checkBlueTools(activity.getClassLoader());
            }
            int count = all ? SECTIONS.length : SECTIONS.length - 1;
            for (int i = 0; i < count; i++) {
                String title = SECTIONS[i];
                mark("section_" + i);
                inspect(() -> {
                    Preference row = find(current(), title);
                    require(row != null && row.isEnabled() && row.getOnPreferenceClickListener() != null);
                    require(row.getOnPreferenceClickListener().onPreferenceClick(row));
                });
                mark("child_" + i);
                inspect(() -> {
                    PreferenceFragment child = current();
                    require(hasHeading(child.getView(), title));
                    require(child.getPreferenceScreen().getPreferenceCount() > 2);
                    require(activity.getFragmentManager().popBackStackImmediate());
                });
            }
            mark("return");
            inspect(() -> require(hasHeading(current().getView(), "BlueIT Service")));
            report.putString("sections", Integer.toString(count));
            mark("functions");
            runOnMainSync(activity::finish);
            SystemClock.sleep(350);
            new Functions(target).run(report);
            report.putString("probe", "PASS");
            finish(Activity.RESULT_OK, report);
        } catch (Throwable failure) {
            // Only emit our own labels. Exception messages may contain runtime data.
            report.putString("probe", "FAIL");
            report.putString("stage", stage);
            report.putString("failureType", detail(failure));
            if (!"functions".equals(stage)) {
                // A failed screen must not prevent independent code checks or turn the run green.
                try {
                    mark("functions_after_ui_error");
                    new Functions(target).run(report);
                } catch (Throwable ignored) {
                    report.putString("fallback", "FAIL");
                }
            }
            finish(Activity.RESULT_CANCELED, report);
        }
    }

    // The activity has already created its settings menu. Verify the injected
    // selections and exercise every opt-in separately on this disposable AVD.
    private void checkBlueTools(ClassLoader loader) throws ReflectiveOperationException {
        Class<?> tools = Class.forName("app.morphe.extension.tiktok.plus.BlueTools", true, loader);
        Method enabled = tools.getMethod("enabled", String.class);
        Method selected = tools.getDeclaredMethod("selected", String.class);
        Method refresh = tools.getDeclaredMethod("refresh");
        selected.setAccessible(true);
        refresh.setAccessible(true);
        String[] keys = {"share", "search", "guard", "series", "comments", "editor"};
        for (String key : keys) {
            require(Boolean.TRUE.equals(selected.invoke(null, key)));
            require(Boolean.FALSE.equals(enabled.invoke(null, key)));
        }
        android.content.SharedPreferences prefs = target.getSharedPreferences("blueit.tools.v1", Context.MODE_PRIVATE);
        try {
            for (String choice : keys) {
                prefs.edit().clear().putBoolean(choice, true).apply();
                refresh.invoke(null);
                for (String key : keys) require(Boolean.valueOf(key.equals(choice)).equals(enabled.invoke(null, key)));
            }
        } finally {
            prefs.edit().clear().apply();
            refresh.invoke(null);
        }
        for (String key : keys) require(Boolean.FALSE.equals(enabled.invoke(null, key)));
        report.putString("tools", keys.length + "/" + keys.length);
    }

    // The target activity must have called SettingsStatus.load() itself.
    // Never set the flags or call any enable method from the test.
    private void checkFlags(ClassLoader loader, boolean all) throws ReflectiveOperationException {
        Class<?> status = Class.forName(SETTINGS + "SettingsStatus", false, loader);
        List<String> incorrect = new ArrayList<>();
        for (String id : FLAGS) {
            try {
                Field field = status.getField(id + "Enabled");
                boolean expected = all || !OPT_IN.contains(id);
                if (field.getType() != boolean.class || !Modifier.isStatic(field.getModifiers())
                        || field.getBoolean(null) != expected) incorrect.add(id);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                incorrect.add(id);
            }
        }
        report.putString("flags", (FLAGS.length - incorrect.size()) + "/" + FLAGS.length);
        if (!incorrect.isEmpty()) report.putString("mismatch", String.join(",", incorrect));
        require(incorrect.isEmpty());
    }

    private void inspect(Runnable check) throws Throwable {
        SystemClock.sleep(250);
        for (int attempt = 0; attempt < 48; attempt++) {
            final boolean[] ready = new boolean[1];
            final Throwable[] error = new Throwable[1];
            runOnMainSync(() -> {
                if (!activity.hasWindowFocus() || activity.isFinishing() || activity.isDestroyed()) return;
                try {
                    current(); // Require an attached, resumed and visible BlueIT fragment.
                    ready[0] = true;
                } catch (AssertionError notReady) {
                    return;
                }
                try { check.run(); } catch (Throwable failure) { error[0] = failure; }
            });
            if (error[0] != null) throw error[0];
            if (ready[0]) return;
            if (attempt == 6 || attempt == 20 || attempt == 34) {
                Log.i(TAG, "phase=refocus_" + stage);
                restoreSettings();
            }
            SystemClock.sleep(175);
        }
        throw new AssertionError("Settings screen did not regain focus");
    }

    private PreferenceFragment current() {
        FragmentManager manager = activity.getFragmentManager();
        manager.executePendingTransactions();
        for (Fragment fragment : manager.getFragments()) {
            if (fragment != null && FRAGMENT.equals(fragment.getClass().getName())
                    && fragment.isResumed() && fragment.isVisible()) {
                PreferenceFragment screen = (PreferenceFragment) fragment;
                require(screen.getPreferenceScreen() != null);
                return screen;
            }
        }
        throw new AssertionError();
    }

    private static Preference find(PreferenceFragment fragment, String title) {
        PreferenceScreen screen = fragment.getPreferenceScreen();
        for (int i = 0; i < screen.getPreferenceCount(); i++) {
            Preference row = screen.getPreference(i);
            if (title.equals(row.getTitle())) return row;
        }
        return null;
    }

    private static boolean hasHeading(View view, String title) {
        if (view instanceof TextView && view.isShown()
                && title.contentEquals(((TextView) view).getText())) return true;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++)
                if (hasHeading(group.getChildAt(i), title)) return true;
        }
        return false;
    }

    private static void require(boolean valid) {
        if (!valid) throw new AssertionError();
    }

    /** Calls real extension code with synthetic inputs. These are not end-to-end hook tests. */
    static final class Functions {
        private static final String BASE = "app.morphe.extension.tiktok.";
        private static final String CONTROL = "featurecontrols.FeatureControls";
        private static final String GESTURE = "interaction.gesture.GestureRemapper";
        private static final String FILES = "download.DownloadFilenameFormatter";
        private static final String SPEED = "speed.PlaybackSpeedPatch";
        private static final String OFFLINE = "offline.CustomOfflineVideosLimitPatch";
        private final Context context;
        private final Map<Object, Object> originals = new LinkedHashMap<>();
        private final List<String> passed = new ArrayList<>(), failed = new ArrayList<>();

        Functions(Context context) { this.context = context; }

        private interface Test { void run() throws Exception; }

        private void check(String name, Test test) {
            boolean ok = true;
            try {
                test.run();
            } catch (Exception | AssertionError | LinkageError error) {
                name += "_" + detail(error);
                ok = false;
            } finally {
                for (Map.Entry<Object, Object> entry : originals.entrySet()) {
                    try { save(entry.getKey(), entry.getValue()); }
                    catch (Exception | AssertionError | LinkageError error) { ok = false; }
                }
                originals.clear();
            }
            (ok ? passed : failed).add(name);
        }

        private Class<?> type(String name) throws Exception {
            return Class.forName(BASE + name, true, context.getClassLoader());
        }

        private Object call(String owner, String method, Object... args) throws Exception {
            Class<?>[] params = new Class<?>[args.length];
            for (int i = 0; i < args.length; i++) {
                Object value = args[i];
                params[i] = value instanceof Boolean ? boolean.class : value instanceof Integer ? int.class
                        : value instanceof Float ? float.class : value instanceof List ? List.class
                        : value instanceof MotionEvent ? MotionEvent.class : value.getClass();
            }
            return type(owner).getMethod(method, params).invoke(null, args);
        }

        private static Object read(Object setting) throws Exception {
            return setting.getClass().getMethod("get").invoke(setting);
        }

        private static void save(Object setting, Object value) throws Exception {
            setting.getClass().getMethod("save", Object.class).invoke(setting, value);
            require(value.equals(read(setting)));
        }

        private Object set(String key, Object value) throws Exception {
            String owner = key.equals("BLOCKED_KEYWORDS") ? "settings.AdvancedFeedSettings" : "settings.Settings";
            Object setting = type(owner).getField(key).get(null);
            if (!originals.containsKey(setting)) originals.put(setting, read(setting));
            save(setting, value);
            return setting;
        }

        public static final class StoryFixture {
            int type = 106, reads;
            public int getType() { return type; }
            public StoryFixture getUrlLinkSticker() { return this; }
            // Return a non-URL, even if an unexpected caller supplies a Context.
            public String getFullURL() { reads++; return null; }
        }

        void run(Bundle report) {
            check("preferences", () -> {
                SharedPreferences prefs = context.getSharedPreferences("morphe_prefs", Context.MODE_PRIVATE);
                for (String value : new String[]{"probe_{media_id}", "fixture_{index}"}) {
                    set("DOWNLOAD_COMMENT_MEDIA_FILENAME_TEMPLATE", value);
                    require(prefs.edit().commit());
                    require(value.equals(prefs.getString("download_comment_media_filename_template", null)));
                }
            });
            check("share_query", () -> {
                String base = "https://example.invalid/video/42", url = base + "?token=a&other=b";
                for (boolean active : new boolean[]{false, true}) {
                    set("SANITIZE_SHARING_LINKS", active);
                    require((active ? base : url).equals(call("share.ShareUrlSanitizer", "stripAllQueryParams", url)));
                    require(base.equals(call("share.ShareUrlSanitizer", "stripAllQueryParams", base)));
                }
            });
            check("copy_comment", () -> {
                for (boolean active : new boolean[]{false, true}) {
                    set("COPY_COMMENTS_WITHOUT_USERNAME", active);
                    require((active ? "Sample" : "@A: Sample").equals(call("comment.CommentCopySanitizer",
                            "sanitizeCopiedCommentText", "@A: Sample", "Sample")));
                }
            });
            check("comment_filename", () -> {
                set("DOWNLOAD_COMMENT_MEDIA_FILENAME_TEMPLATE", "media_{media_id}_{index}");
                require("media_test_42_1.gif".equals(call(FILES, "formatCommentMediaName", ".GIF", "test/42")));
            });
            check("video_filename", () -> rename("VIDEO", "mp4"));
            check("photo_filename", () -> rename("PHOTO", "jpg"));
            check("offline_limit", () -> {
                set("CUSTOM_OFFLINE_VIDEOS", false);
                require(call(OFFLINE, "getCustomOfflineVideoLimitOrOriginal", 100).equals(100));
                set("CUSTOM_OFFLINE_VIDEOS", true);
                set("CUSTOM_OFFLINE_VIDEO_LIMIT", 7);
                require(call(OFFLINE, "getCustomOfflineVideoLimit").equals(201));
                set("CUSTOM_OFFLINE_VIDEO_LIMIT", 900);
                require(call(OFFLINE, "getCustomOfflineVideoLimit").equals(500));
                set("CUSTOM_OFFLINE_VIDEO_LIMIT", 321);
                List<Integer> expected = Arrays.asList(100, 200, 321);
                require(expected.equals(call(OFFLINE, "getOfflineVideoOptions", Arrays.asList(100, 200))));
                require(expected.equals(call(OFFLINE, "getOfflineVideoOptions", expected)));
            });
            check("feed_bounds", () -> {
                for (String key : new String[]{"MIN_MAX_VIEWS", "MIN_MAX_LIKES"}) {
                    Object setting = set(key, "25-80");
                    Method parser = type("Utils").getMethod("parseMinMax", setting.getClass());
                    require(Arrays.equals((long[]) parser.invoke(null, setting), new long[]{25, 80}));
                    set(key, "80-25");
                    require(Arrays.equals((long[]) parser.invoke(null, setting), new long[]{0, Long.MAX_VALUE}));
                    require(("0-" + Long.MAX_VALUE).equals(read(setting)));
                }
            });
            check("feed_keywords", this::feed);
            check("playback_speed", () -> {
                Object old = read(type("settings.Settings").getField("REMEMBERED_SPEED").get(null));
                try {
                    for (float speed : new float[]{0.75f, 1.5f}) {
                        call(SPEED, "rememberPlaybackSpeed", speed);
                        require(call(SPEED, "getPlaybackSpeed").equals(speed));
                        require(read(type("settings.Settings").getField("REMEMBERED_SPEED").get(null)).equals(speed));
                    }
                } finally { call(SPEED, "rememberPlaybackSpeed", old); }
            });
            check("stop_loop", () -> {
                for (boolean active : new boolean[]{false, true}) {
                    set("STOP_VIDEO_LOOPING", active);
                    require(call("interaction.StopVideoLoopingPatch", "overrideLooping", true).equals(!active));
                }
            });
            check("seekbar", () -> {
                for (boolean active : new boolean[]{false, true}) {
                    set("SHOW_SEEKBAR", active);
                    require(call("seekbar.SeekbarPatch", "overrideSeekbarShowType", 4).equals(active ? 0 : 4));
                    require(call("seekbar.SeekbarPatch", "overrideSeekbarShowType", 2).equals(2));
                }
            });
            check("seek_preview", () -> {
                for (boolean active : new boolean[]{false, true}) {
                    set("SHOW_SEEKBAR_THUMBNAIL", active);
                    require(call("seekbar.SeekbarPatch", "overrideThumbnailGate",
                            "seekbar_show_thumbnail_when_drag", 0).equals(active ? 1 : 0));
                    require(call("seekbar.SeekbarPatch", "overrideThumbnailGate", "unrelated", 0).equals(0));
                }
            });
            check("gestures", () -> {
                set("GESTURE_SINGLE_TAP_ACTION", "play_pause");
                require(call(GESTURE, "singleTapAction").equals(2));
                set("GESTURE_SINGLE_TAP_ACTION", "none");
                require(call(GESTURE, "singleTapAction").equals(1));
                set("GESTURE_LONG_PRESS_ACTION", "speed_2x");
                require(call(GESTURE, "longPressAction").equals(2));
                set("GESTURE_DOUBLE_TAP_LEFT_ACTION", "seek_back_10");
                set("GESTURE_DOUBLE_TAP_RIGHT_ACTION", "seek_forward_10");
                int width = Resources.getSystem().getDisplayMetrics().widthPixels;
                require(width > 1);
                for (int x : new int[]{0, width - 1}) {
                    MotionEvent event = MotionEvent.obtain(0, 0, MotionEvent.ACTION_DOWN, x, 20, 0);
                    try { require(call(GESTURE, "doubleTapAction", event).equals(x == 0 ? 6 : 9)); }
                    finally { event.recycle(); }
                }
            });
            check("speed_lock", () -> {
                set("ENABLE_LONG_PRESS_SPEED_LOCK", false);
                require(call(CONTROL, "overrideLongPressSpeedUpLockDistance", 0).equals(0));
                set("ENABLE_LONG_PRESS_SPEED_LOCK", true);
                require(call(CONTROL, "overrideLongPressSpeedUpLockDistance", 0).equals(140));
                require(call(CONTROL, "overrideLongPressSpeedUpLockDistance", 70).equals(70));
            });
            check("quick_share", () -> {
                set("GESTURE_LONG_PRESS_ACTION", "default");
                for (boolean active : new boolean[]{false, true}) {
                    set("DISABLE_LONG_PRESS_QUICK_SHARE", active);
                    require(call(CONTROL, "overrideLongPressQuickShare", true).equals(!active));
                    require(call(CONTROL, "overrideLongPressQuickShare", 2).equals(active ? 0 : 2));
                }
            });
            check("promotions", () -> {
                Object token = new Object();
                set("HIDE_HOMEPAGE_COIN", false);
                require(call(CONTROL, "filterNormalPendant", token) == token);
                set("HIDE_HOMEPAGE_COIN", true);
                require(call(CONTROL, "filterNormalPendant", token) == null);
            });
            check("comment_reactions", () -> toggle("HIDE_COMMENT_QUICK_REACTIONS", "overrideHideQuickCommentEmoji"));
            check("live_search", () -> toggle("ENABLE_LIVE_SEARCH", "enableLiveSearch"));
            check("search_mode", () -> toggle("ENABLE_NON_PERSONALIZED_SEARCH", "enableNonPersonalizedSearch"));

            check("publish_date_gate", () -> {
                for (boolean active : new boolean[]{false, true}) {
                    set("ALWAYS_SHOW_PUBLISH_DATE", active);
                    require(call("publishdate.AlwaysShowPublishDatePatch",
                            "showPostTimeForMainFeeds", true).equals(!active));
                    require(call("publishdate.AlwaysShowPublishDatePatch",
                            "showPostTimeForMainFeeds", false).equals(false));
                }
            });
            check("resume_policy", () -> {
                for (boolean active : new boolean[]{false, true}) {
                    set("RESUME_VIDEO_AFTER_SCROLL", active);
                    require(call("interaction.ResumeVideoAfterScrollPatch",
                            "shouldResumeVideoAfterScroll").equals(active));
                }
            });
            check("remember_clear", () -> {
                String owner = "cleardisplay.RememberClearDisplayPatch";
                set("AUTOMATIC_CLEAR_DISPLAY", false);
                set("CLEAR_DISPLAY", false);
                for (boolean state : new boolean[]{true, false}) {
                    call(owner, "rememberClearDisplayState", state);
                    require(call(owner, "getClearDisplayState").equals(state));
                }
            });
            check("automatic_clear_policy", () -> {
                boolean installed = type("settings.SettingsStatus")
                        .getField("automaticClearDisplayEnabled").getBoolean(null);
                String owner = "cleardisplay.AutomaticClearDisplayController";
                set("CLEAR_DISPLAY", true);
                for (boolean active : new boolean[]{false, true}) {
                    set("AUTOMATIC_CLEAR_DISPLAY", active);
                    require(call(owner, "isEnabled").equals(installed && active));
                    require(call(owner, "shouldRestoreRememberedState").equals(!(installed && active)));
                    require(call("cleardisplay.RememberClearDisplayPatch",
                            "getClearDisplayState").equals(!(installed && active)));
                }
            });
            check("tab_selection", () -> {
                String owner = "navigation.BottomNavigationTabOptions";
                Object keys = call(owner, "parseEnabledKeys", "INBOX,INBOX");
                require(keys instanceof java.util.Set && ((java.util.Set<?>) keys).size() == 3);
                require(((java.util.Set<?>) keys).containsAll(Arrays.asList("HOME", "PROFILE", "INBOX")));
                Object observed = call(owner, "parseObservedKeys", "INBOX,INBOX");
                require(java.util.Collections.singleton("INBOX").equals(observed));
            });
            check("gate_passthrough", () -> {
                String owner = "featuregatelab.FeatureGateLabRuntime";
                require(call(owner, "isInstalled").equals(true));
                for (int value : new int[]{0, 42}) {
                    require(call(owner, "overrideInt", "blueit_fixture_unknown", value).equals(value));
                }
            });
            check("native_feed_getter", this::nativeFeed);
            check("readonly_fyp_getter", () -> readOnlyFeed(false));
            check("readonly_follow_getter", () -> readOnlyFeed(true));
            check("native_follow_getter", () -> {
                ClassLoader loader = context.getClassLoader();
                String prefix = "com.ss.android.ugc.aweme.follow.presenter.";
                Class<?> list = loader.loadClass(prefix + "FollowFeedList");
                Class<?> row = loader.loadClass(prefix + "FollowFeed");
                Class<?> post = loader.loadClass("com.ss.android.ugc.aweme.feed.model.Aweme");
                Method get = list.getMethod("getItems");
                Method put = list.getMethod("setItems", List.class);
                Object batch = list.getConstructor().newInstance();
                set("REMOVE_ADS", false);
                set("HIDE_SEEN_VIDEOS", false);
                set("BLOCKED_KEYWORDS", "blueitfollowfixture");

                // A fresh response may have no list yet. Neither this nor an empty page may crash.
                List<?> initial = (List<?>) get.invoke(batch);
                require(initial == null || initial.isEmpty());
                put.invoke(batch, new ArrayList<>());
                List<?> empty = (List<?>) get.invoke(batch);
                require(empty == null || empty.isEmpty());

                // Prefer the known wrapper slot, otherwise require an unambiguous model field.
                Field content = null;
                int matches = 0;
                for (Class<?> owner = row; owner != null; owner = owner.getSuperclass()) {
                    for (Field field : owner.getDeclaredFields()) {
                        if (Modifier.isStatic(field.getModifiers()) || field.getType() != post) continue;
                        matches++;
                        if (content == null || "aweme".equals(field.getName())) content = field;
                    }
                }
                require(content != null && (matches == 1 || "aweme".equals(content.getName())));
                content.setAccessible(true);
                Object drop = post.getConstructor().newInstance(), keep = post.getConstructor().newInstance();
                try { post.getMethod("setDesc", String.class).invoke(drop, "A BLUEITFOLLOWFIXTURE sample"); }
                catch (NoSuchMethodException absent) { post.getField("desc").set(drop, "A BLUEITFOLLOWFIXTURE sample"); }
                java.lang.reflect.Constructor<?> ctor = row.getDeclaredConstructor();
                ctor.setAccessible(true);
                Object rejected = ctor.newInstance(), retained = ctor.newInstance();
                content.set(rejected, drop);
                content.set(retained, keep);
                set("BLOCKED_KEYWORDS", "");
                put.invoke(batch, new ArrayList<>(Arrays.asList(rejected, retained)));
                List<?> before = (List<?>) get.invoke(batch);
                require(before != null && before.size() == 2 && before.get(0) == rejected && before.get(1) == retained);

                // Re-read the same batch. Only TikTok's hooked getter may apply the changed rule.
                set("BLOCKED_KEYWORDS", "blueitfollowfixture");
                List<?> after = (List<?>) get.invoke(batch);
                require(after != null && after.size() == 1 && after.get(0) == retained);
                set("BLOCKED_KEYWORDS", "");
                put.invoke(batch, new ArrayList<>(Arrays.asList(rejected, retained)));
                List<?> restored = (List<?>) get.invoke(batch);
                require(restored != null && restored.size() == 2 && restored.get(0) == rejected && restored.get(1) == retained);
            });

            check("native_video_quality", this::nativeQuality);
            check("seen_threshold", this::seenThreshold);

            check("theme_palette", () -> {
                Class<?> store = type("theme.ThemeStateStore");
                Method choose = store.getMethod("saveUserPreset", Context.class, String.class);
                Method current = store.getMethod("currentPreset", Context.class);
                Object old = current.invoke(null, context);
                Class<?> engine = type("theme.ThemeEngine");
                Method background = engine.getMethod("backgroundColor", Context.class);
                Method accent = engine.getMethod("accentColor", Context.class);
                try {
                    // A null context changes the in-process preset without seeding the dedicated store.
                    choose.invoke(null, null, "midnight_neon");
                    require("midnight_neon".equals(current.invoke(null, context)));
                    require(background.invoke(null, context).equals(0xFF03050B));
                    require(accent.invoke(null, context).equals(0xFF00E5FF));
                    choose.invoke(null, null, "rose_noir");
                    require(background.invoke(null, context).equals(0xFF090407));
                    require(accent.invoke(null, context).equals(0xFFFF4F91));
                } finally { choose.invoke(null, null, old); }
            });
            check("compose_palette", () -> {
                class Palette {
                    public long accent = 0xFFFE2C5500000000L;
                    public long semantic = 0xFF00FF0000000000L;
                    public long extended = 0xFFFE2C5500000001L;
                }
                Palette palette = new Palette();
                Class<?> store = type("theme.ThemeStateStore");
                Method choose = store.getMethod("saveUserPreset", Context.class, String.class);
                Object old = store.getMethod("currentPreset", Context.class).invoke(null, context);
                Class<?> compose = type("theme.ThemeComposeColorResolver");
                Method map = compose.getMethod("mapPalette", Object.class);
                Method color = compose.getMethod("mapColor", long.class);
                try {
                    choose.invoke(null, null, "midnight_neon");
                    require(map.invoke(null, palette) == palette);
                    require(palette.accent == 0xFF00E5FF00000000L);
                    require(color.invoke(null, 0x7FFE2C5500000000L).equals(0x7F00E5FF00000000L));
                    choose.invoke(null, null, "rose_noir");
                    map.invoke(null, palette);
                    require(palette.accent == 0xFFFF4F9100000000L);
                    require(palette.semantic == 0xFF00FF0000000000L && palette.extended == 0xFFFE2C5500000001L);
                    choose.invoke(null, null, "default");
                    map.invoke(null, palette);
                    require(palette.accent == 0xFFFE2C5500000000L);
                } finally { choose.invoke(null, null, old); }
            });
            check("diagnostic_buffer", () -> {
                Class<?> logs = context.getClassLoader().loadClass(
                        "app.morphe.extension.shared.settings.preference.LogBufferManager");
                Method snapshot = logs.getMethod("snapshotForCrash", int.class);
                String marker = "probe-" + java.util.UUID.randomUUID();
                logs.getMethod("appendToLogBuffer", String.class).invoke(null, marker);
                String tail = (String) snapshot.invoke(null, 8192);
                require(tail.contains(marker) && tail.length() <= 8192);
                require("".equals(snapshot.invoke(null, 1)));
            });
            check("diagnostic_categories", () -> {
                String prefix = "app.morphe.extension.shared.";
                Class<?> logs = context.getClassLoader().loadClass(prefix + "settings.preference.LogBufferManager");
                Class<?> category = context.getClassLoader().loadClass(prefix + "diagnostics.DiagnosticCategory");
                Method add = logs.getMethod("appendEvent", category, String.class, String.class, String.class);
                Method build = logs.getMethod("buildExportText");
                String id = java.util.UUID.randomUUID().toString();
                String a = "download-" + id, b = "setting-" + id;
                add.invoke(null, category.getField("DOWNLOADS").get(null), "Probe", "INFO", a);
                add.invoke(null, category.getField("SETTINGS").get(null), "Probe", "INFO", b);
                set("DEBUG_LOG_FILTERS", "downloads");
                String downloads = (String) build.invoke(null);
                require(downloads.contains(a) && !downloads.contains(b));
                set("DEBUG_LOG_FILTERS", "settings");
                String settings = (String) build.invoke(null);
                require(settings.contains(b) && !settings.contains(a));
            });
            check("feature_recorder_delta", () -> {
                String recorder = "featuregatelab.FeatureGateLearnMode";
                Method observe = type("featuregatelab.FeatureGateLabRuntime").getMethod(
                        "overridePlayerValue", String.class, java.lang.reflect.Type.class, Object.class);
                String key = "probe_" + java.util.UUID.randomUUID();
                String previous = key + "_before";
                require(Boolean.FALSE.equals(call(recorder, "isRecording")));
                require(observe.invoke(null, previous, Integer.class, 11).equals(11));
                try {
                    call(recorder, "begin");
                    require(Boolean.TRUE.equals(call(recorder, "isRecording")));
                    require(observe.invoke(null, key, Integer.class, 42).equals(42));
                    String text = (String) call(recorder, "stopAndBuildReport");
                    require(new org.json.JSONObject(text).getString("target")
                            .equals("TikTok " + installedVersion() + " / com.zhiliaoapp.musically"));
                    org.json.JSONObject delta = new org.json.JSONObject(text)
                            .getJSONObject("new_or_changed_player_values");
                    require(!delta.has(previous) && delta.getJSONObject(key).isNull("before"));
                    require("42".equals(delta.getJSONObject(key).getString("after")));
                    require(Boolean.FALSE.equals(call(recorder, "isRecording")));
                    require((Integer) call(recorder, "lastCandidateCount") >= 1);
                } finally { call(recorder, "cancel"); }
            });
            check("story_link_selection", () -> {
                Method select = type("externalbrowser.ExternalBrowserPatch")
                        .getMethod("openStoryLink", Object.class, Object.class);
                StoryFixture story = new StoryFixture();
                set("OPEN_EXTERNAL_LINKS", false);
                require(Boolean.FALSE.equals(select.invoke(null, null, story)) && story.reads == 0);
                set("OPEN_EXTERNAL_LINKS", true);
                story.type = 105;
                require(Boolean.FALSE.equals(select.invoke(null, null, story)) && story.reads == 0);
                story.type = 106;
                require(Boolean.FALSE.equals(select.invoke(null, null, story)) && story.reads == 1);
            });


            report.putString("functions", passed.size() + "/" + (passed.size() + failed.size()));
            report.putString("functionChecks", String.join(",", passed));
            if (!failed.isEmpty()) report.putString("functionFailures", String.join(",", failed));
            require(failed.isEmpty() && !passed.isEmpty());
        }

        private void toggle(String key, String method) throws Exception {
            for (boolean active : new boolean[]{false, true}) {
                set(key, active);
                require(call(CONTROL, method, false).equals(active));
                require(call(CONTROL, method, true).equals(true));
            }
        }

        public static final class Media {
            public String getAid() { return "42"; }
            public Media getAuthor() { return this; }
            public String getUniqueId() { return "test/creator"; }
        }

        private void rename(String kind, String extension) throws Exception {
            set("DOWNLOAD_" + kind + "_FILENAME_TEMPLATE", kind + "_{creator}_{video_id}_{index}");
            Method rename = type(FILES).getMethod("renameDownloadedMedia", String.class, Object.class);
            File dir = Files.createTempDirectory(context.getCacheDir().toPath(), "probe-").toFile();
            File input = new File(dir, "in." + extension);
            File occupied = new File(dir, kind + "_test_creator_42_1." + extension);
            File expected = new File(dir, kind + "_test_creator_42_2." + extension);
            try {
                require(occupied.createNewFile());
                try (FileOutputStream stream = new FileOutputStream(input)) { stream.write(42); }
                require(expected.getAbsolutePath().equals(rename.invoke(null, input.getAbsolutePath(), new Media())));
                require(expected.length() == 1 && !input.exists() && occupied.isFile() && occupied.length() == 0);
            } finally {
                File[] files = dir.listFiles();
                if (files != null) for (File file : files) require(file.delete());
                require(dir.delete());
            }
        }

        // Run the patched TikTok getter itself. No network, player or UI actions.
        // A hook must return the new list on its first call, even if the native getter
        // read the original reference into a local variable before invoking the filter.
        private void readOnlyFeed(boolean following) throws Exception {
            ClassLoader loader = context.getClassLoader();
            String prefix = "com.ss.android.ugc.aweme.";
            Class<?> post = loader.loadClass(prefix + "feed.model.Aweme");
            Class<?> model = loader.loadClass(prefix + (following
                    ? "follow.presenter.FollowFeedList" : "feed.model.FeedItemList"));
            Method getter = model.getMethod("getItems");
            Object blocked = post.getConstructor().newInstance(), kept = post.getConstructor().newInstance();
            try { post.getMethod("setDesc", String.class).invoke(blocked, "BLUEITREADONLY sample"); }
            catch (NoSuchMethodException absent) { post.getField("desc").set(blocked, "BLUEITREADONLY sample"); }
            if (following) {
                Class<?> row = loader.loadClass(prefix + "follow.presenter.FollowFeed");
                Field content = null;
                int matches = 0;
                for (Class<?> c = row; c != null; c = c.getSuperclass()) {
                    for (Field field : c.getDeclaredFields()) {
                        if (Modifier.isStatic(field.getModifiers()) || field.getType() != post) continue;
                        matches++;
                        if (content == null || "aweme".equals(field.getName())) content = field;
                    }
                }
                require(content != null && (matches == 1 || "aweme".equals(content.getName())));
                content.setAccessible(true);
                java.lang.reflect.Constructor<?> ctor = row.getDeclaredConstructor();
                ctor.setAccessible(true);
                Object first = ctor.newInstance(), second = ctor.newInstance();
                content.set(first, blocked);
                content.set(second, kept);
                blocked = first;
                kept = second;
            }
            Field slot = null;
            for (String name : new String[]{"items", "mItems"}) {
                for (Class<?> c = model; c != null && slot == null; c = c.getSuperclass()) {
                    try {
                        Field f = c.getDeclaredField(name);
                        if (!Modifier.isStatic(f.getModifiers()) && List.class.isAssignableFrom(f.getType())) slot = f;
                    } catch (NoSuchFieldException absent) { /* Check the inherited or legacy slot. */ }
                }
            }
            require(slot != null);
            slot.setAccessible(true);
            set("REMOVE_ADS", false);
            set("HIDE_SEEN_VIDEOS", false);
            for (boolean fixedSize : new boolean[]{false, true}) {
                Object batch = model.getConstructor().newInstance();
                List<Object> source = fixedSize ? Arrays.asList(blocked, kept)
                        : java.util.Collections.unmodifiableList(new ArrayList<>(Arrays.asList(blocked, kept)));
                set("BLOCKED_KEYWORDS", "");
                slot.set(batch, source);
                if (!following) type("feedfilter.ForYouFeedGuard")
                        .getMethod("markAndFilter", model).invoke(null, batch);
                List<?> before = (List<?>) getter.invoke(batch);
                require(before != null && before.size() == 2 && before.get(0) == blocked && before.get(1) == kept);
                require(slot.get(batch) == source);
                set("BLOCKED_KEYWORDS", "blueitreadonly");
                List<?> result = (List<?>) getter.invoke(batch);
                require(result != null && result != source && result.size() == 1 && result.get(0) == kept);
                List<?> again = (List<?>) getter.invoke(batch);
                require(again != null && again.size() == 1 && again.get(0) == kept);
                require(source.size() == 2 && source.get(0) == blocked && source.get(1) == kept);
            }
        }

        private void nativeFeed() throws Exception {
            String prefix = "com.ss.android.ugc.aweme.feed.model.";
            Class<?> item = context.getClassLoader().loadClass(prefix + "Aweme");
            Class<?> list = context.getClassLoader().loadClass(prefix + "FeedItemList");
            Method getter = list.getMethod("getItems");
            Object drop = item.getConstructor().newInstance(), keep = item.getConstructor().newInstance();
            try { item.getMethod("setDesc", String.class).invoke(drop, "A BLUEITFIXTURE sample"); }
            catch (NoSuchMethodException missing) { item.getField("desc").set(drop, "A BLUEITFIXTURE sample"); }
            Object batch = list.getConstructor().newInstance();
            List<Object> items = new ArrayList<>(Arrays.asList(drop, keep));
            list.getField("items").set(batch, items);
            set("REMOVE_ADS", false);
            set("BLOCKED_KEYWORDS", "no_match_314159");
            type("feedfilter.ForYouFeedGuard").getMethod("markAndFilter", list).invoke(null, batch);
            require(items.size() == 2);
            set("BLOCKED_KEYWORDS", "blueitfixture");
            List<?> result = (List<?>) getter.invoke(batch);
            require(result.size() == 1 && result.get(0) == keep);
        }

        private Object stream(Field slot, int resolution) throws Exception {
            Object url = slot.getType().getConstructor().newInstance();
            List<String> urls = new ArrayList<>();
            urls.add("https://example.invalid/fixture/" + resolution + "p/video.mp4");
            try { url.getClass().getMethod("setUrlList", List.class).invoke(url, urls); }
            catch (NoSuchMethodException absent) { url.getClass().getField("urlList").set(url, urls); }
            require(urls.equals(url.getClass().getMethod("getUrlList").invoke(url)));
            return url;
        }

        private String installedVersion() throws Exception {
            String name = context.getPackageName();
            require("com.zhiliaoapp.musically".equals(name));
            String version = context.getPackageManager().getPackageInfo(name, 0).versionName;
            require("46.7.3".equals(version) || "48.4.2".equals(version));
            return version;
        }

        private void nativeQuality() throws Exception {
            String prefix = "com.ss.android.ugc.aweme.feed.model.";
            Class<?> item = context.getClassLoader().loadClass(prefix + "Aweme");
            Class<?> video = context.getClassLoader().loadClass(prefix + "Video");
            Field target = video.getField("downloadNoWatermarkAddr");
            String suffix = "46.7.3".equals(installedVersion()) ? "" : "Value";
            Field variant = video.getDeclaredField("h264PlayAddr" + suffix);
            Field play = video.getDeclaredField("playAddr" + suffix);
            variant.setAccessible(true);
            play.setAccessible(true);
            set("DOWNLOAD_VIDEO_SOURCE", "auto");
            for (String quality : new String[]{"highest", "720"}) {
                Object post = item.getConstructor().newInstance();
                Object clip = video.getConstructor().newInstance();
                // Both stream variants are VideoUrlModel instances. The result accepts the UrlModel base.
                Object low = stream(variant, 720), high = stream(variant, 1080);
                set("DOWNLOAD_VIDEO_QUALITY", quality);
                boolean highest = "highest".equals(quality);
                target.set(clip, highest ? low : high);
                variant.set(clip, highest ? high : low);
                try { item.getMethod("setVideo", video).invoke(post, clip); }
                catch (NoSuchMethodException absent) { item.getField("video").set(post, clip); }
                require(target.get(clip) == (highest ? low : high));
                require(item.getMethod("getVideo").invoke(post) == clip);
                require(target.get(clip) == (highest ? high : low));
            }
            set("DOWNLOAD_VIDEO_QUALITY", "auto");
            for (String source : new String[]{"h264", "play"}) {
                Object post = item.getConstructor().newInstance();
                Object clip = video.getConstructor().newInstance();
                Object h264 = stream(variant, 720), standard = stream(play, 1080);
                set("DOWNLOAD_VIDEO_SOURCE", source);
                variant.set(clip, h264);
                play.set(clip, standard);
                try { item.getMethod("setVideo", video).invoke(post, clip); }
                catch (NoSuchMethodException absent) { item.getField("video").set(post, clip); }
                require(item.getMethod("getVideo").invoke(post) == clip);
                require(target.get(clip) == ("h264".equals(source) ? h264 : standard));
            }
        }

        private void seenThreshold() throws Exception {
            // Use one synthetic ID in the disposable emulator. Never clear pre-existing history.
            String id = "blueit-fixture-" + java.util.UUID.randomUUID();
            String owner = "seen.SeenVideoHistory";
            Method progress = type(owner).getMethod("onPlayProgressChange", String.class, long.class, long.class);
            set("HIDE_SEEN_VIDEOS", true);
            progress.invoke(null, id, 999L, 10000L);
            progress.invoke(null, id + "-next", 0L, 10000L);
            require(call(owner, "shouldHide", id).equals(false));
            progress.invoke(null, id, 1000L, 10000L);
            require(call(owner, "shouldHide", id).equals(false));
            progress.invoke(null, id + "-next", 0L, 10000L);
            require(call(owner, "shouldHide", id).equals(true));
            set("HIDE_SEEN_VIDEOS", false);
            require(call(owner, "shouldHide", id).equals(false));
        }

        private void feed() throws Exception {
            String model = "com.ss.android.ugc.aweme.feed.model.";
            Class<?> item = context.getClassLoader().loadClass(model + "Aweme");
            Class<?> list = context.getClassLoader().loadClass(model + "FeedItemList");
            Object drop = item.getConstructor().newInstance(), keep = item.getConstructor().newInstance();
            try { item.getMethod("setDesc", String.class).invoke(drop, "A BLUEITFIXTURE sample"); }
            catch (NoSuchMethodException missing) { item.getField("desc").set(drop, "A BLUEITFIXTURE sample"); }
            Object batch = list.getConstructor().newInstance();
            List<Object> items = new ArrayList<>(Arrays.asList(drop, keep));
            list.getField("items").set(batch, items);
            Method filter = type("feedfilter.AdvancedFeedFilter").getMethod("filter", list);
            set("BLOCKED_KEYWORDS", "");
            filter.invoke(null, batch);
            require(items.size() == 2);
            set("BLOCKED_KEYWORDS", "blueitfixture");
            filter.invoke(null, batch);
            require(items.size() == 1 && items.get(0) == keep);
        }
    }
}
