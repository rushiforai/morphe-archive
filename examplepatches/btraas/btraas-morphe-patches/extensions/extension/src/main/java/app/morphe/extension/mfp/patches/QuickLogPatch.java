package app.morphe.extension.mfp.patches;

import android.app.Activity;
import android.app.Application;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.morphe.extension.mfp.settings.Settings;
import app.morphe.extension.mfp.Reflection;
import app.morphe.extension.shared.Logger;

/**
 * Quick log safeguards for the + buttons that log a food in one tap: search results, history,
 * suggestions and "Yesterday's" meals. They all log through the app's quick log method,
 * logFood(date, time, meal, food id, food version, serving, servings).
 * <p>
 * Prevent double logging: the same food logged the same way again within 2 seconds is ignored.
 * Undo quick log: after a quick log, Undo is shown for a few seconds to delete the entry again.
 */
@SuppressWarnings("unused")
public final class QuickLogPatch {
    private static final long REPEAT_MILLIS = 2000;
    private static final long UNDO_MILLIS = 4000;
    /** Entries added within this time of the first share one Undo. */
    private static final long GROUP_MILLIS = 300;
    /** Longest wait for a new entry to reach the server before Undo deletes it. */
    private static final long SYNC_WAIT_MILLIS = 10000;
    private static final java.util.List<Object[]> pending = new java.util.ArrayList<>();

    private static final Object lock = new Object();
    private static String lastKey;
    private static long lastTime;
    /** Entry id of the last quick log that went through, null until the app returns it. */
    private static Long lastEntryId;
    /** The + button of the last quick log tap, for its haptic feedback. */
    private static WeakReference<Object> lastTapped = new WeakReference<>(null);
    private static long lastTapTime;
    private static Method performHaptic;

    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final ExecutorService undoExecutor = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "QuickLogUndo");
        thread.setDaemon(true);
        return thread;
    });
    private static WeakReference<Activity> resumedActivity = new WeakReference<>(null);
    private static android.content.Context appContext;
    private static WeakReference<View> undoBar = new WeakReference<>(null);

    public static boolean isPreventDoubleLoggingIncluded() {
        return false; // Modified during patching.
    }

    public static boolean isUndoIncluded() {
        return false; // Modified during patching.
    }

    /** The diary day's method that deletes a food entry. Modified during patching. */
    private static String deleteMethod() {
        return "";
    }

    /** The diary service's method that reports a changed day, refreshing the screens. Modified during patching. */
    private static String dayChangedMethod() {
        return "";
    }

    // region Injection points

    /** Injection point. Called when the app starts: follows the screen in front, for Undo. */
    public static void onApplicationCreate(Application application) {
        appContext = application;
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                resumedActivity = new WeakReference<>(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {
                if (resumedActivity.get() == activity) resumedActivity = new WeakReference<>(null);
            }

            @Override public void onActivityCreated(Activity activity, Bundle bundle) {}
            @Override public void onActivityStarted(Activity activity) {}
            @Override public void onActivityStopped(Activity activity) {}
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle bundle) {}
            @Override public void onActivityDestroyed(Activity activity) {}
        });
    }

    /**
     * Injection point. Called before a quick log.
     *
     * @return The previous quick log's entry id to skip a repeat of it (0 if the app has not returned
     *         it yet), or null to log.
     */
    public static Long beforeQuickLog(Object date, Object time, String meal, String foodId, String foodVersion,
                                      int serving, float servings) {
        if (!isPreventDoubleLoggingIncluded() || !Settings.PREVENT_DOUBLE_LOGGING.get()) return null;
        // The time differs for each tap, so it is not part of the key.
        String key = Objects.toString(date) + '|' + meal + '|' + foodId + '|' + foodVersion + '|' + serving + '|' + servings;
        long now = SystemClock.uptimeMillis();
        synchronized (lock) {
            if (key.equals(lastKey) && now - lastTime < REPEAT_MILLIS) {
                Logger.printDebug(() -> "Ignored repeat quick log of " + foodId);
                return lastEntryId != null ? lastEntryId : 0L;
            }
            lastKey = key;
            lastTime = now;
            lastEntryId = null;
        }
        return null;
    }

    /**
     * Injection point. Replaces the haptic feedback of a quick log + button in a list of foods,
     * which the app gives on the tap, before the log. Skipped for an ignored repeat tap.
     */
    public static boolean quickLogHaptic(View button, int feedback) {
        if (isRepeatTap(button)) return false;
        return button.performHapticFeedback(feedback);
    }

    /**
     * Injection point. Replaces the haptic feedback of the "Log Yesterday's meal again" + button,
     * which the app gives on the tap, before the copy: haptics.perform(feedback), then onClick().
     * Skipped for an ignored repeat tap.
     */
    public static void copyMealHaptic(Object haptics, int feedback, Object onClick) {
        if (isRepeatTap(onClick)) return;
        try {
            if (performHaptic == null) {
                // The app's haptic feedback interface has one method, perform(type).
                for (Method method : haptics.getClass().getMethods()) {
                    Class<?>[] parameters = method.getParameterTypes();
                    if (method.getDeclaringClass() != Object.class && parameters.length == 1 && parameters[0] == int.class
                            && method.getReturnType() == void.class) {
                        performHaptic = method;
                        break;
                    }
                }
            }
            performHaptic.invoke(haptics, feedback);
        } catch (Exception ex) {
            Logger.printException(() -> "Copy meal haptic failure", ex);
        }
    }

    /** If this tap repeats the previous tap on the same button within 2 seconds, so its log is ignored. */
    private static boolean isRepeatTap(Object button) {
        if (!isPreventDoubleLoggingIncluded() || !Settings.PREVENT_DOUBLE_LOGGING.get()) return false;
        long now = SystemClock.uptimeMillis();
        synchronized (lock) {
            if (lastTapped.get() == button && now - lastTapTime < REPEAT_MILLIS) return true;
            lastTapped = new WeakReference<>(button);
            lastTapTime = now;
        }
        return false;
    }

    /** Injection point. Called with the entry id the app returns from a quick log. */
    public static void rememberQuickLog(Long entryId) {
        synchronized (lock) {
            lastEntryId = entryId;
        }
    }

    /**
     * Injection point. Called before "Log Yesterday's meal again" copies a meal.
     *
     * @return If this repeats the previous copy within 2 seconds and is skipped.
     */
    public static boolean skipRepeatedCopyMeal(Object fromDate, String fromMeal, Object toDate, String toMeal) {
        if (!isPreventDoubleLoggingIncluded() || !Settings.PREVENT_DOUBLE_LOGGING.get()) return false;
        String key = "copy|" + fromDate + '|' + fromMeal + '|' + toDate + '|' + toMeal;
        long now = SystemClock.uptimeMillis();
        synchronized (lock) {
            if (key.equals(lastKey) && now - lastTime < REPEAT_MILLIS) {
                Logger.printDebug(() -> "Ignored repeat copy of " + fromMeal);
                return true;
            }
            lastKey = key;
            lastTime = now;
        }
        return false;
    }

    /**
     * Injection point. Called after a quick log or a meal copy added an entry to the diary day.
     * Entries added together, such as the items of a copied meal, share one Undo.
     */
    public static void afterQuickLog(Object diaryDay, Object foodEntry) {
        if (!isUndoIncluded() || !Settings.QUICK_LOG_UNDO.get()) return;
        synchronized (pending) {
            pending.add(new Object[]{diaryDay, foodEntry});
            if (pending.size() > 1) return; // Already scheduled.
        }
        main.postDelayed(() -> {
            java.util.List<Object[]> entries;
            synchronized (pending) {
                entries = new java.util.ArrayList<>(pending);
                pending.clear();
            }
            showUndo(entries);
        }, GROUP_MILLIS);
    }

    // endregion

    /** @param entries [diary day, food entry] pairs to delete on Undo. */
    private static void showUndo(java.util.List<Object[]> entries) {
        Activity activity = resumedActivity.get();
        if (activity == null || activity.isFinishing()) return;
        ViewGroup content = activity.findViewById(android.R.id.content);
        if (content == null) return;
        hideUndo();

        float density = activity.getResources().getDisplayMetrics().density;
        LinearLayout bar = new LinearLayout(activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(Math.round(16 * density), Math.round(6 * density), Math.round(8 * density), Math.round(6 * density));
        GradientDrawable background = new GradientDrawable();
        background.setColor(0xFF323232);
        background.setCornerRadius(8 * density);
        bar.setBackground(background);
        bar.setElevation(6 * density);

        TextView message = new TextView(activity);
        message.setText("Logged to diary");
        message.setTextColor(0xFFFFFFFF);
        message.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        bar.addView(message, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView undo = new TextView(activity);
        undo.setText("Undo");
        undo.setAllCaps(true);
        undo.setTextColor(0xFF82B1FF);
        undo.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        undo.setTypeface(undo.getTypeface(), android.graphics.Typeface.BOLD);
        undo.setPadding(Math.round(12 * density), Math.round(10 * density), Math.round(12 * density), Math.round(10 * density));
        undo.setOnClickListener(v -> {
            undo.setEnabled(false);
            hideUndo();
            for (Object[] entry : entries) delete(entry[0], entry[1]);
        });
        bar.addView(undo);

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        int margin = Math.round(12 * density);
        params.setMargins(margin, margin, margin, margin + Math.max(navigationBarInset(content), bottomBarHeight(content)));
        content.addView(bar, params);
        undoBar = new WeakReference<>(bar);
        main.postDelayed(() -> {
            if (undoBar.get() == bar) hideUndo();
        }, UNDO_MILLIS);
    }

    private static int navigationBarInset(View view) {
        android.view.WindowInsets insets = view.getRootWindowInsets();
        return insets == null ? 0 : insets.getInsets(android.view.WindowInsets.Type.navigationBars()).bottom;
    }

    /** Height of a bottom tab bar on the screen, such as the main screen's, to show Undo above it. */
    private static int bottomBarHeight(ViewGroup content) {
        View bar = TabBarView.find(content.getRootView());
        if (bar == null || !bar.isShown()) return 0;
        int[] location = new int[2];
        bar.getLocationInWindow(location);
        return Math.max(0, content.getRootView().getHeight() - location[1]);
    }

    private static void hideUndo() {
        View bar = undoBar.get();
        if (bar != null && bar.getParent() instanceof ViewGroup) ((ViewGroup) bar.getParent()).removeView(bar);
        undoBar = new WeakReference<>(null);
    }

    /**
     * Pauses and resumes the screen in front, so screens that reload on resume show the change.
     * Needed for Today: it does not reload when the day is reported as changed, only on resume.
     */
    private static void reloadScreen() {
        Activity activity = resumedActivity.get();
        if (activity == null || activity.isFinishing()) return;
        try {
            activity.startActivity(new android.content.Intent(activity, QuickLogRefreshActivity.class));
            activity.overridePendingTransition(0, 0);
        } catch (Exception ex) {
            Logger.printException(() -> "Quick log undo reload failure", ex);
        }
    }

    /**
     * Reports the day as changed to the app's diary service, so screens showing it (such as Today)
     * refresh, as the app does after logging.
     */
    private static void reportDayChanged(Object diaryDay) {
        try {
            java.util.Date date = null;
            Object service = null;
            for (Class<?> c = diaryDay.getClass(); c != null; c = c.getSuperclass()) {
                for (java.lang.reflect.Field field : c.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
                    field.setAccessible(true);
                    if (date == null && field.getType() == java.util.Date.class) date = (java.util.Date) field.get(diaryDay);
                    if (service == null && field.getName().equals("diaryService")) service = field.get(diaryDay);
                }
            }
            if (date == null || service == null) {
                Logger.printDebug(() -> "Quick log undo: diary day date or diary service not found, Today may not refresh");
                return;
            }
            service = Reflection.unwrapLazy(service);
            service.getClass().getMethod(dayChangedMethod(), java.util.Date.class).invoke(service, date);
        } catch (Exception ex) {
            Logger.printException(() -> "Quick log undo refresh failure", ex);
        }
    }

    /**
     * Deletes the entry with the diary day's own delete, as deleting it in the diary does. The
     * delete writes to the database, so it runs off the main thread.
     */
    private static void delete(Object diaryDay, Object foodEntry) {
        undoExecutor.execute(() -> {
            try {
                waitForServerId(foodEntry);
                Method delete = Reflection.methodFor(diaryDay.getClass(), deleteMethod(), foodEntry);
                delete.invoke(diaryDay, foodEntry);
                reportDayChanged(diaryDay);
                main.post(QuickLogPatch::reloadScreen);
            } catch (Exception ex) {
                Logger.printException(() -> "Quick log undo failure", ex);
                main.post(() -> {
                    Activity activity = resumedActivity.get();
                    if (activity != null) {
                        Toast.makeText(activity, "Could not undo. Delete the entry in the diary.", Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }

    /**
     * Waits until a new entry has its server id, or up to 10 seconds. The app uploads a new entry
     * in the background. Deleting it before the upload finishes only marks the row as deleted,
     * and the finished upload then clears that mark, so the entry comes back.
     */
    private static void waitForServerId(Object foodEntry) {
        try {
            if (Reflection.field(foodEntry.getClass(), "masterDatabaseId").getLong(foodEntry) > 0 || appContext == null) return;
            long localId = Reflection.field(foodEntry.getClass(), "localId").getLong(foodEntry);
            String[] args = {String.valueOf(localId)};
            try (android.database.sqlite.SQLiteDatabase db = android.database.sqlite.SQLiteDatabase.openDatabase(
                    appContext.getDatabasePath("myfitnesspal.db").getPath(), null,
                    android.database.sqlite.SQLiteDatabase.OPEN_READONLY)) {
                long end = SystemClock.uptimeMillis() + SYNC_WAIT_MILLIS;
                while (SystemClock.uptimeMillis() < end) {
                    try (android.database.Cursor cursor = db.rawQuery(
                            "select master_id from food_entries where id = ?", args)) {
                        if (!cursor.moveToFirst() || cursor.getLong(0) > 0) return;
                    }
                    SystemClock.sleep(250);
                }
                Logger.printDebug(() -> "Quick log undo: entry " + localId + " not uploaded yet, deleting anyway");
            }
        } catch (Exception ex) {
            Logger.printException(() -> "Quick log undo wait failure", ex);
        }
    }
}
