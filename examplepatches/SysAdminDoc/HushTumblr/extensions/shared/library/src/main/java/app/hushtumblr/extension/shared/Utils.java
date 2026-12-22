/*
 * Forked from https://github.com/SysAdminDoc/HushPinterest at debdac4 (GPL-3.0),
 * modified for HushTumblr (Tumblr), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Modified for Hushfacebook (Facebook), 2026.
 * Forked from MorpheApp/morphe-patches (GPL-3.0), by way of
 * icysymmetra/tiktok-patches-for-morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Imported carrying no notice of its own. Morphe hard forked ReVanced, so parts of
 * this file may originate there.
 */
package app.hushtumblr.extension.shared;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.app.DialogFragment;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.PersistableBundle;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.preference.Preference;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.util.Pair;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.io.FileInputStream;
import java.text.Collator;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.shared.ui.Dim;

public class Utils {
    private static WeakReference<Activity> activityRef = new WeakReference<>(null);

    @SuppressLint("StaticFieldLeak")
    static volatile Context context;

    private static volatile String versionName;
    private static volatile long versionCode = -1;
    private static volatile String processName;

    @ColorInt
    private static int darkColor = Color.BLACK;
    @ColorInt
    private static int lightColor = Color.WHITE;

    private static boolean appIsUsingBoldIcons;

    // Cached Collator instance with its locale.
    @Nullable
    private static Locale cachedCollatorLocale;
    @Nullable
    private static Collator cachedCollator;

    private static final Pattern PUNCTUATION_PATTERN = Pattern.compile("\\p{P}+");
    private static final Pattern DIACRITICS_PATTERN = Pattern.compile("\\p{M}");

    private Utils() {
    } // utility class

    /**
     * Injection point.
     *
     * @return The manifest 'Version' entry of the patches.jar used during patching.
     */
    @SuppressWarnings("SameReturnValue")
    public static String getPatchesReleaseVersion() {
        return ""; // Value is replaced during patching.
    }

    private static PackageInfo getPackageInfo() throws PackageManager.NameNotFoundException {
        final var packageName = Objects.requireNonNull(getContext()).getPackageName();

        PackageManager packageManager = context.getPackageManager();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(0)
            );
        }

        return packageManager.getPackageInfo(
                packageName,
                0
        );
    }

    /**
     * @return The version name of the app, such as 20.13.41
     */
    public static String getAppVersionName() {
        if (versionName == null) {
            try {
                versionName = getPackageInfo().versionName;
            } catch (Exception ex) {
                Logger.printException(() -> "Failed to get package info", ex);
                versionName = "Unknown";
            }
        }

        return versionName;
    }

    /**
     * The host's version code, or -1 when the package manager can't say. Tumblr ships several
     * builds under one version name, and the code is what tells them apart in a report. Before
     * Android 9 there's no long code to ask for, and the int field holds the whole code.
     */
    @SuppressWarnings("deprecation")
    public static long getAppVersionCode() {
        long code = versionCode;
        if (code < 0) {
            try {
                PackageInfo info = getPackageInfo();
                code = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P ? info.getLongVersionCode() : info.versionCode;
                versionCode = code;
            } catch (Exception ex) {
                Logger.printException(() -> "Failed to get package info", ex);
            }
        }
        return code;
    }

    private static final java.util.concurrent.atomic.AtomicInteger workerNumber =
            new java.util.concurrent.atomic.AtomicInteger();

    /**
     * General purpose pool for network calls and other background tasks. Its threads run at normal
     * priority and carry HushTumblr's name, so a thread dump or a diagnostic event says whose they
     * are. All of them, the three core ones too, end after ten idle seconds: work comes in bursts,
     * and idle threads kept for the life of Tumblr's process held memory for nothing.
     */
    private static final ThreadPoolExecutor backgroundThreadPool = newBackgroundThreadPool();

    private static ThreadPoolExecutor newBackgroundThreadPool() {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                3,
                6,
                10,
                TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(32),
                r -> { // ThreadFactory
                    Thread t = new Thread(r, "HushTumblr-Worker-" + workerNumber.incrementAndGet());
                    t.setPriority(Thread.NORM_PRIORITY);
                    t.setDaemon(true);
                    return t;
                },
                new ThreadPoolExecutor.AbortPolicy());
        pool.allowCoreThreadTimeOut(true);
        return pool;
    }

    private static final java.util.concurrent.atomic.AtomicInteger backgroundTasksInFlight =
            new java.util.concurrent.atomic.AtomicInteger();

    /**
     * @return true when the task was accepted, or false when the bounded worker queue was full.
     *         Stateful callers must unwind any busy state when this returns false.
     */
    public static boolean runOnBackgroundThread(Runnable task) {
        backgroundTasksInFlight.incrementAndGet();
        try {
            backgroundThreadPool.execute(() -> {
                try {
                    runAndLogFailure(task);
                } finally {
                    backgroundTasksInFlight.decrementAndGet();
                }
            });
            return true;
        } catch (RejectedExecutionException error) {
            backgroundTasksInFlight.decrementAndGet();
            Logger.printException(() -> "Background task queue is full", error);
            return false;
        }
    }

    public static <T> Future<T> submitOnBackgroundThread(Callable<T> call) {
        backgroundTasksInFlight.incrementAndGet();
        try {
            return backgroundThreadPool.submit(() -> {
                try {
                    return call.call();
                } finally {
                    backgroundTasksInFlight.decrementAndGet();
                }
            });
        } catch (RejectedExecutionException error) {
            backgroundTasksInFlight.decrementAndGet();
            throw error;
        }
    }

    /** Waits until background work submitted before this call has finished. */
    public static void awaitBackgroundTasksForTests() throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
        while (true) {
            long remaining = deadline - System.nanoTime();
            if (remaining <= 0) throw new TimeoutException("Background tasks did not finish");
            backgroundThreadPool.submit(() -> { }).get(remaining, TimeUnit.NANOSECONDS);
            if (backgroundTasksInFlight.get() == 0 && backgroundThreadPool.getQueue().isEmpty()) {
                return;
            }
        }
    }

    public interface MatchFilter<T> {
        boolean matches(T object);
    }

    public static void restartApp(Context context) {
        String packageName = context.getPackageName();
        Intent intent = Objects.requireNonNull(context.getPackageManager().getLaunchIntentForPackage(packageName));
        Intent mainIntent = Intent.makeRestartActivityTask(intent.getComponent());
        // Required for API 34 and later
        // Ref: https://developer.android.com/about/versions/14/behavior-changes-14#safer-intents
        mainIntent.setPackage(packageName);
        context.startActivity(mainIntent);
        System.exit(0);
    }

    public static Resources getResources() {
        return getResources(true);
    }

    public static Resources getResources(boolean useContext) {
        if (useContext) {
            if (context != null) {
                return context.getResources();
            }
            Activity mActivity = activityRef.get();
            if (mActivity != null) {
                return mActivity.getResources();
            }
        }

        return Resources.getSystem();
    }

    public static Activity getActivity() {
        return activityRef.get();
    }

    public static void setActivity(Activity mainActivity) {
        Logger.printInfo(() -> "Set activity: " + mainActivity);
        activityRef = new WeakReference<>(mainActivity);
    }

    public static Context getContext() {
        if (context == null) {
            Logger.printException(() -> "Context is not set by extension hook, returning null");
        }
        return context;
    }

    /**
     * Set by {@link #setContext} once the context is stored and the pause for this process is
     * decided. Package-visible so a test can take it back.
     */
    static volatile boolean settingsReady;

    /**
     * Whether a hook may read a setting yet. A hook that can run before the application's onCreate
     * asks this first, and takes the host's own path until it's true.
     *
     * <p>Before the context is set, a read fails Setting's static initialiser, which needs the
     * context. The class then stays unusable for the rest of the process, and the next read, the one
     * {@link #setContext} makes to decide the pause, throws NoClassDefFoundError out of the start.
     * After the context but before the pause is decided, a read answers the saved value, so a
     * paused or safe-mode start would still run the hook's own path. Hence a flag, not a check
     * of the context.
     */
    public static boolean settingsReady() {
        return settingsReady;
    }

    /**
     * Waits up to [timeoutMillis] for {@link #settingsReady()}, for a hook that a library's own
     * startup reaches on a worker thread before the application's onCreate: Firebase's init
     * provider opens its first Installations request that way. Answers at once on the main
     * thread, the thread setContext runs on, where waiting could only time out.
     */
    public static boolean awaitSettingsReady(long timeoutMillis) {
        if (settingsReady) return true;
        if (Looper.myLooper() == Looper.getMainLooper()) return false;
        long deadline = System.nanoTime() + timeoutMillis * 1_000_000L;
        while (!settingsReady) {
            long left = deadline - System.nanoTime();
            if (left <= 0) return false;
            try {
                // A short poll rather than a notify, so setContext stays as it is.
                Thread.sleep(Math.max(1L, Math.min(10L, left / 1_000_000L)));
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return settingsReady;
            }
        }
        return true;
    }

    /** Persistent preference writes are owned by the package's main process. */
    public static boolean isMainProcess() {
        Context appContext = context;
        if (appContext == null) return true;
        String packageName = appContext.getPackageName();
        String declared = appContext.getApplicationInfo().processName;
        if (declared != null && declared.startsWith(packageName + ":")) return false;
        String actual = currentProcessName();
        if (actual == null || actual.isEmpty() || packageName.equals(actual)) return true;
        return !actual.startsWith(packageName + ":");
    }

    private static String currentProcessName() {
        String cached = processName;
        if (cached != null) return cached;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            cached = Application.getProcessName();
        } else {
            cached = processNameFromCmdline();
            if (cached == null) return null;
        }
        if (cached != null && !cached.isEmpty()) processName = cached;
        return cached;
    }

    /**
     * Before Android 9 the name is only in /proc. Read in one go: it used to be one read() call,
     * each a trip into the kernel, per character.
     */
    @Nullable
    static String processNameFromCmdline() {
        byte[] buffer = new byte[128];
        int length = 0;
        try (FileInputStream input = new FileInputStream("/proc/" + Process.myPid() + "/cmdline")) {
            int read;
            while (length < buffer.length && (read = input.read(buffer, length, buffer.length - length)) > 0) {
                length += read;
            }
        } catch (Exception ignored) {
            return null;
        }
        // The arguments are separated by NUL bytes, and the name is the first of them.
        int end = 0;
        while (end < length && buffer[end] != 0) end++;
        return new String(buffer, 0, end, java.nio.charset.StandardCharsets.ISO_8859_1);
    }

    public static void setContext(Context appContext) {
        // Intentionally use logger before context is set,
        // to expose any bugs in the 'no context available' logger code.
        Logger.printInfo(() -> "Set context: " + appContext);
        // Set first: reading a setting needs it.
        context = appContext;

        // Before any hook reads a setting: whether this process runs with HushTumblr paused, and
        // the record that lets three crashed starts in a row turn safe mode on.
        HushTumblrPause.onProcessStart(appContext);

        setThemeLightColor(getThemeColor(getThemeLightColorResourceName(), Color.WHITE));
        setThemeDarkColor(getThemeColor(getThemeDarkColorResourceName(), Color.BLACK));
        // Only now may a hook read one, with the theme's colors already set: a hook that saw the
        // flag first used to draw with the default colors. See settingsReady().
        settingsReady = true;

        // Follow the activity rather than keeping the first one. The host recreates its main
        // activity on a configuration change it does not swallow, and this hook runs again for
        // the new one; holding the old instance left every overlay attaching to a window nobody
        // is looking at, which isFinishing() does not report because a recreated activity is
        // destroyed rather than finishing.
        if (appContext instanceof Activity activity && getActivity() != activity) {
            setActivity(activity);
        }
    }

    public static void setClipboard(CharSequence text) {
        setClipboard(context, "Morphe", text);
    }

    /** Copies a labeled clip through a caller-owned Context with the shared sensitive-data policy. */
    public static void setClipboard(Context clipboardContext, CharSequence label, CharSequence text) {
        ClipboardManager clipboard = (ClipboardManager) clipboardContext
                .getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText(label, text);
        PersistableBundle extras = new PersistableBundle();
        // Use the literal so API 30 through 32 can carry the flag before the constant was added
        // to the SDK. Android 13 and newer recognize the same key.
        extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
        clip.getDescription().setExtras(extras);
        clipboard.setPrimaryClip(clip);
    }

    public static boolean isNotEmpty(@Nullable String str) {
        return str != null && !str.isEmpty();
    }

    /**
     * Ignore this class. It must be public to satisfy Android requirements.
     */
    @SuppressWarnings("deprecation")
    public static final class DialogFragmentWrapper extends DialogFragment {

        private Dialog dialog;
        @Nullable
        private DialogFragmentOnStartAction onStartAction;

        @Override
        public void onSaveInstanceState(Bundle outState) {
            // Do not call super method to prevent state saving.
        }

        @NonNull
        @Override
        public Dialog onCreateDialog(Bundle savedInstanceState) {
            return dialog;
        }

        @Override
        public void onStart() {
            try {
                super.onStart();

                if (onStartAction != null) {
                    onStartAction.onStart(dialog);
                }
            } catch (Exception ex) {
                Logger.printException(() -> "onStart failure: " + dialog.getClass().getSimpleName(), ex);
            }
        }
    }

    /**
     * Interface for {@link #showDialog(Activity, Dialog, boolean, DialogFragmentOnStartAction)}.
     */
    @FunctionalInterface
    public interface DialogFragmentOnStartAction {
        void onStart(Dialog dialog);
    }

    public static void showDialog(Activity activity, Dialog dialog) {
        showDialog(activity, dialog, true, null);
    }

    /**
     * Utility method to allow showing a Dialog on top of other dialogs.
     * Calling this will always display the dialog on top of all other dialogs
     * previously called using this method.
     * <p>
     * Be aware the on start action can be called multiple times for some situations,
     * such as the user switching apps without dismissing the dialog then switching back to this app.
     * <p>
     * This method is only useful during app startup and multiple patches may show their own dialog,
     * and the most important dialog can be called last (using a delay) so it's always on top.
     * <p>
     * For all other situations it's better to not use this method and
     * call {@link Dialog#show()} on the dialog.
     */
    @SuppressWarnings("deprecation")
    public static void showDialog(Activity activity,
                                  Dialog dialog,
                                  boolean isCancelable,
                                  @Nullable DialogFragmentOnStartAction onStartAction) {
        verifyOnMainThread();

        DialogFragmentWrapper fragment = new DialogFragmentWrapper();
        fragment.dialog = dialog;
        fragment.onStartAction = onStartAction;
        fragment.setCancelable(isCancelable);

        fragment.show(activity.getFragmentManager(), null);
    }

    /**
     * Safe to call from any thread.
     */
    public static void showToastShort(String messageToToast) {
        showToast(messageToToast, Toast.LENGTH_SHORT);
    }

    /**
     * Safe to call from any thread.
     */
    public static void showToastLong(String messageToToast) {
        showToast(messageToToast, Toast.LENGTH_LONG);
    }

    /**
     * Safe to call from any thread.
     *
     * @param messageToToast Message to show.
     * @param toastDuration Either {@link Toast#LENGTH_SHORT} or {@link Toast#LENGTH_LONG}.
     */
    public static void showToast(String messageToToast, int toastDuration) {
        Objects.requireNonNull(messageToToast);
        runOnMainThreadNowOrLater(() -> {
            Context currentContext = context;

            if (currentContext == null) {
                Logger.printException(() -> "Cannot show toast (context is null): " + messageToToast);
            } else {
                Logger.printDebug(() -> "Showing toast: " + messageToToast);
                Toast.makeText(currentContext, messageToToast, toastDuration).show();
            }
        });
    }

    /**
     * @return The system's dark mode status.
     */
    public static boolean isDarkModeEnabled() {
        Configuration config = Resources.getSystem().getConfiguration();
        final int currentNightMode = config.uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return currentNightMode == Configuration.UI_MODE_NIGHT_YES;
    }

    /**
     * Automatically logs any exceptions the runnable throws.
     *
     * @see #runOnMainThreadNowOrLater(Runnable)
     */
    public static void runOnMainThread(Runnable runnable) {
        runOnMainThreadDelayed(runnable, 0);
    }

    /**
     * Automatically logs any exceptions the runnable throws.
     */
    public static void runOnMainThreadDelayed(Runnable runnable, long delayMillis) {
        MainHandler.INSTANCE.postDelayed(() -> runAndLogFailure(runnable), delayMillis);
    }

    /** One Handler for every post: a new one per call was an allocation on every hook that posts. */
    private static final class MainHandler {
        static final Handler INSTANCE = new Handler(Looper.getMainLooper());
    }

    /**
     * If called from the main thread, the code is run immediately.
     * If called off the main thread, this is the same as {@link #runOnMainThread(Runnable)}.
     */
    public static void runOnMainThreadNowOrLater(Runnable runnable) {
        if (isCurrentlyOnMainThread()) {
            runAndLogFailure(runnable);
        } else {
            runOnMainThread(runnable);
        }
    }

    /** Keeps a fire-and-forget callback from escaping into Tumblr's process. */
    private static void runAndLogFailure(Runnable runnable) {
        try {
            runnable.run();
        } catch (Throwable failure) {
            Logger.printException(
                    () -> runnable.getClass().getSimpleName() + ": " + failure.getMessage(),
                    failure
            );
        }
    }

    /**
     * @return if the calling thread is on the main thread.
     */
    public static boolean isCurrentlyOnMainThread() {
        return Looper.getMainLooper().isCurrentThread();
    }

    /**
     * @throws IllegalStateException if the calling thread is _off_ the main thread.
     */
    public static void verifyOnMainThread() throws IllegalStateException {
        if (!isCurrentlyOnMainThread()) {
            throw new IllegalStateException("Must call _on_ the main thread");
        }
    }

    public static void openLink(String url) {
        try {
            Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(url));
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            Logger.printInfo(() -> "Opening link with external browser: " + intent);
            getContext().startActivity(intent);
        } catch (Exception ex) {
            Logger.printException(() -> "openLink failure", ex);
        }
    }

    /**
     * Configures the parameters of a dialog window, including its width, gravity, vertical offset and background dimming.
     * The width is calculated as a percentage of the screen's portrait width and the vertical offset is specified in DIP.
     * The default dialog background is removed to allow for custom styling.
     *
     * @param window The {@link Window} object to configure.
     * @param gravity The gravity for positioning the dialog (e.g., {@link Gravity#BOTTOM}).
     * @param yOffsetDip The vertical offset from the gravity position in DIP.
     * @param widthPercentage The width of the dialog as a percentage of the screen's portrait width (0-100).
     * @param dimAmount If true, sets the background dim amount to 0 (no dimming); if false, leaves the default dim amount.
     */
    public static void setDialogWindowParameters(Window window, int gravity, int yOffsetDip, int widthPercentage, boolean dimAmount) {
        WindowManager.LayoutParams params = window.getAttributes();

        params.width = Dim.pctPortraitWidth(widthPercentage);
        params.height = WindowManager.LayoutParams.WRAP_CONTENT;
        params.gravity = gravity;
        params.y = yOffsetDip > 0 ? Dim.dp(yOffsetDip) : 0;
        if (dimAmount) {
            params.dimAmount = 0f;
        }

        window.setAttributes(params); // Apply window attributes.
        window.setBackgroundDrawable(null); // Remove default dialog background
    }

    /**
     * @return If the unpatched app is currently using bold icons.
     */
    public static boolean appIsUsingBoldIcons() {
        return appIsUsingBoldIcons;
    }

    /**
     * Sets the theme light color used by the app.
     */
    public static void setThemeLightColor(@ColorInt int color) {
        Logger.printDebug(() -> "Setting theme light color: " + getColorHexString(color));
        lightColor = color;
    }

    /**
     * Sets the theme dark used by the app.
     */
    public static void setThemeDarkColor(@ColorInt int color) {
        Logger.printDebug(() -> "Setting theme dark color: " + getColorHexString(color));
        darkColor = color;
    }

    /**
     * Returns the themed light color, or {@link Color#WHITE} if no theme was set using
     * {@link #setThemeLightColor(int).
     */
    @ColorInt
    public static int getThemeLightColor() {
        return lightColor;
    }

    /**
     * Returns the themed dark color, or {@link Color#BLACK} if no theme was set using
     * {@link #setThemeDarkColor(int)}.
     */
    @ColorInt
    public static int getThemeDarkColor() {
        return darkColor;
    }

    /**
     * Injection point.
     */
    @SuppressWarnings("SameReturnValue")
    private static String getThemeLightColorResourceName() {
        // Value is changed by Settings patch.
        return "#FFFFFFFF";
    }

    /**
     * Injection point.
     */
    @SuppressWarnings("SameReturnValue")
    private static String getThemeDarkColorResourceName() {
        // Value is changed by Settings patch.
        return "#FF000000";
    }

    @ColorInt
    private static int getThemeColor(String resourceName, int defaultColor) {
        try {
            return getColorFromString(resourceName);
        } catch (Exception ex) {
            // This code can never be reached since a bad custom color will
            // fail during resource compilation. So no localized strings are needed here.
            Logger.printException(() -> "Invalid custom theme color: " + resourceName, ex);
            return defaultColor;
        }
    }


    @ColorInt
    public static int getDialogBackgroundColor() {
        if (isDarkModeEnabled()) {
            final int darkColor = getThemeDarkColor();
            return darkColor == Color.BLACK
                    // Lighten the background a little if using AMOLED dark theme
                    // as the dialogs are almost invisible.
                    ? 0xFF080808 // 3%
                    : darkColor;
        }
        return getThemeLightColor();
    }

    /**
     * @return The current app foreground color.
     */
    @ColorInt
    public static int getAppForegroundColor() {
        return isDarkModeEnabled()
                ? getThemeLightColor()
                : getThemeDarkColor();
    }

    @ColorInt
    public static int getOkButtonBackgroundColor() {
        return isDarkModeEnabled()
                // Must be inverted color.
                ? Color.WHITE
                : Color.BLACK;
    }

    @ColorInt
    public static int getCancelOrNeutralButtonBackgroundColor() {
        return isDarkModeEnabled()
                ? adjustColorBrightness(getDialogBackgroundColor(), 1.10f)
                : adjustColorBrightness(getThemeLightColor(), 0.95f);
    }

    @ColorInt
    public static int getEditTextBackground() {
        return isDarkModeEnabled()
                ? adjustColorBrightness(getDialogBackgroundColor(), 1.05f)
                : adjustColorBrightness(getThemeLightColor(), 0.97f);
    }

    public static String getColorHexString(@ColorInt int color) {
        return String.format("#%06X", (0x00FFFFFF & color));
    }

    /**
     * {@link PreferenceScreen} and {@link PreferenceGroup} sorting styles.
     */
    private enum Sort {
        /**
         * Sort by the localized preference title.
         */
        BY_TITLE("_sort_by_title"),

        /**
         * Sort by the preference keys.
         */
        BY_KEY("_sort_by_key"),

        /**
         * Unspecified sorting.
         */
        UNSORTED("_sort_by_unsorted");

        final String keySuffix;

        Sort(String keySuffix) {
            this.keySuffix = keySuffix;
        }

        static Sort fromKey(@Nullable String key, Sort defaultSort) {
            if (key != null) {
                for (Sort sort : values()) {
                    if (key.endsWith(sort.keySuffix)) {
                        return sort;
                    }
                }
            }
            return defaultSort;
        }
    }

    /**
     * Removes punctuation and converts text to lowercase. Returns an empty string if input is null.
     */
    public static String removePunctuationToLowercase(@Nullable CharSequence original) {
        if (original == null) return "";
        return PUNCTUATION_PATTERN.matcher(original).replaceAll("")
                .toLowerCase(Locale.getDefault());
    }

    /**
     * Normalizes text for search: applies NFD, removes diacritics, and lowercases (locale-neutral).
     * Returns an empty string if input is null.
     */
    public static String normalizeTextToLowercase(@Nullable CharSequence original) {
        if (original == null) return "";
        return DIACRITICS_PATTERN.matcher(Normalizer.normalize(original, Normalizer.Form.NFD))
                .replaceAll("").toLowerCase(Locale.ROOT);
    }

    /**
     * Returns a cached Collator for the current locale, or creates a new one if locale changed.
     */
    private static Collator getCollator() {
        Locale currentLocale = Locale.getDefault();

        if (cachedCollator == null || !currentLocale.equals(cachedCollatorLocale)) {
            cachedCollatorLocale = currentLocale;
            cachedCollator = Collator.getInstance(currentLocale);
            cachedCollator.setStrength(Collator.SECONDARY); // Case-insensitive, diacritic-insensitive.
        }

        return cachedCollator;
    }

    /**
     * Sorts a {@link PreferenceGroup} and all nested subgroups by title or key.
     * <p>
     * The sort order is controlled by the {@link Sort} suffix present in the preference key.
     * Preferences without a key or without a {@link Sort} suffix remain in their original order.
     * <p>
     * Sorting is performed using {@link Collator} with the current user locale,
     * ensuring correct alphabetical ordering for all supported languages
     * (e.g., Ukrainian "і", German "ß", French accented characters, etc.).
     *
     * @param group the {@link PreferenceGroup} to sort
     */
    @SuppressWarnings("deprecation")
    public static void sortPreferenceGroups(PreferenceGroup group) {
        Sort groupSort = Sort.fromKey(group.getKey(), Sort.UNSORTED);
        List<Pair<String, Preference>> preferences = new ArrayList<>();

        // Get cached Collator for locale-aware string comparison.
        Collator collator = getCollator();

        for (int i = 0, prefCount = group.getPreferenceCount(); i < prefCount; i++) {
            Preference preference = group.getPreference(i);

            final Sort preferenceSort;
            if (preference instanceof PreferenceGroup subGroup) {
                sortPreferenceGroups(subGroup);
                preferenceSort = groupSort; // Sort value for groups is for it's content, not itself.
            } else {
                // Allow individual preferences to set a key sorting.
                // Used to force a preference to the top or bottom of a group.
                preferenceSort = Sort.fromKey(preference.getKey(), groupSort);
            }

            final String sortValue;
            switch (preferenceSort) {
                case BY_TITLE:
                    sortValue = removePunctuationToLowercase(preference.getTitle());
                    break;
                case BY_KEY:
                    sortValue = preference.getKey();
                    break;
                case UNSORTED:
                    continue; // Keep original sorting.
                default:
                    throw new IllegalStateException();
            }

            preferences.add(new Pair<>(sortValue, preference));
        }

        // Sort the list using locale-specific collation rules.
        Collections.sort(preferences, (pair1, pair2)
                -> collator.compare(pair1.first, pair2.first));

        // Reassign order values to reflect the new sorted sequence
        int index = 0;
        for (Pair<String, Preference> pair : preferences) {
            int order = index++;
            Preference pref = pair.second;

            // Move any screens and intents to the top. The About preference this also named was
            // never built here and its class is gone.
            if (pref instanceof PreferenceScreen || pref.getIntent() != null) {
                // Any arbitrary large number.
                order -= 1000;
            }

            pref.setOrder(order);
        }
    }

    /**
     * Set all preferences to multiline titles if the device is not using an English variant.
     * The English strings are heavily scrutinized and all titles fit on screen
     * except 2 or 3 preference strings and those do not affect readability.
     * <p>
     * Allowing multiline for those 2 or 3 English preferences looks weird and out of place,
     * and visually it looks better to clip the text and keep all titles 1 line.
     */
    @SuppressWarnings("deprecation")
    public static void setPreferenceTitlesToMultiLineIfNeeded(PreferenceGroup group) {
        String morpheLocale = Utils.getContext().getResources().getConfiguration().locale.getLanguage();
        if (morpheLocale.equals(Locale.ENGLISH.getLanguage())) {
            return;
        }

        for (int i = 0, prefCount = group.getPreferenceCount(); i < prefCount; i++) {
            Preference pref = group.getPreference(i);
            pref.setSingleLineTitle(false);

            if (pref instanceof PreferenceGroup subGroup) {
                setPreferenceTitlesToMultiLineIfNeeded(subGroup);
            }
        }
    }

    /**
     * Parse a color resource or hex code to an int representation of the color.
     */
    @ColorInt
    public static int getColorFromString(String colorString) throws IllegalArgumentException, Resources.NotFoundException {
        if (colorString.startsWith("#")) {
            return Color.parseColor(colorString);
        }
        return ResourceUtils.getColor(colorString);
    }

    /**
     * Uses {@link #adjustColorBrightness(int, float)} depending if light or dark mode is active.
     */
    @ColorInt
    public static int adjustColorBrightness(@ColorInt int baseColor, float lightThemeFactor, float darkThemeFactor) {
        return isDarkModeEnabled()
                ? adjustColorBrightness(baseColor, darkThemeFactor)
                : adjustColorBrightness(baseColor, lightThemeFactor);
    }

    /**
     * Adjusts the brightness of a color by lightening or darkening it based on the given factor.
     * <p>
     * If the factor is greater than 1, the color is lightened by interpolating toward white (#FFFFFF).
     * If the factor is less than or equal to 1, the color is darkened by scaling its RGB components toward black (#000000).
     * The alpha channel remains unchanged.
     *
     * @param color  The input color to adjust, in ARGB format.
     * @param factor The adjustment factor. Use values > 1.0f to lighten (e.g., 1.11f for slight lightening)
     *               or values <= 1.0f to darken (e.g., 0.95f for slight darkening).
     * @return The adjusted color in ARGB format.
     */
    @ColorInt
    public static int adjustColorBrightness(@ColorInt int color, float factor) {
        final int alpha = Color.alpha(color);
        int red = Color.red(color);
        int green = Color.green(color);
        int blue = Color.blue(color);

        if (factor > 1.0f) {
            // Lighten: Interpolate toward white (255).
            final float t = 1.0f - (1.0f / factor); // Interpolation parameter.
            red = Math.round(red + (255 - red) * t);
            green = Math.round(green + (255 - green) * t);
            blue = Math.round(blue + (255 - blue) * t);
        } else {
            // Darken or no change: Scale toward black.
            red = Math.round(red * factor);
            green = Math.round(green * factor);
            blue = Math.round(blue * factor);
        }

        // Ensure values are within [0, 255].
        red = clamp(red, 0, 255);
        green = clamp(green, 0, 255);
        blue = clamp(blue, 0, 255);

        return Color.argb(alpha, red, green, blue);
    }

    public static int clamp(int value, int lower, int upper) {
        return Math.max(lower, Math.min(value, upper));
    }

    public static float clamp(float value, float lower, float upper) {
        return Math.max(lower, Math.min(value, upper));
    }

}
