package dev.jason.gboardpatches.extension.prefs;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;

/**
 * Gboard's own default preference file, resolved the way Gboard resolves it.
 *
 * <p>The ported hotkeys write into Gboard's store rather than a file of their own, so the settings
 * screen and the emitted toolbar readers open the same file and cannot disagree.
 *
 * <p>Gboard's store ({@code Lqhy;} in 18.8.1) is constructed with a null name, which resolves to
 * {@code PreferenceManager.getDefaultSharedPreferences}, and it does this first:
 *
 * <pre>
 *   v5 = context.getApplicationContext()
 *   if (!v5.isDeviceProtectedStorage()) v5 = v5.createDeviceProtectedStorageContext()
 *   PreferenceManager.getDefaultSharedPreferences(v5)
 * </pre>
 *
 * <p>A device-protected context stores under {@code /data/user_de/…}, an ordinary Activity context
 * under {@code /data/user/…} — same {@code <packageName>_preferences} name, two unrelated files.
 * Gboard needs the keyboard to work before the device is unlocked, which is why it keeps its
 * preferences in direct-boot storage.
 *
 * <p>Mirrored line for line rather than paraphrased, including the {@code getApplicationContext}
 * call, so the two sides cannot drift. The file name comes from {@link Context#getPackageName()}
 * at runtime, so it follows whichever package the build actually is.
 */
public final class Preferences {

    private static final String SUFFIX = "_preferences";

    private Preferences() {}

    /**
     * Gboard's default preference file, opened against the context Gboard itself would use.
     *
     * <p>Memoised, because {@code createDeviceProtectedStorageContext()} builds a fresh
     * {@code ContextImpl} on every call rather than returning a cached one, and Gboard's own
     * application context is not device-protected, so that branch runs every time. The toolbar
     * emission reads two values per shown slot, and the hotkey refresh is spliced into the
     * start-input path, so this repeats every time the keyboard is raised for a new editor.
     *
     * <p>Unsynchronised on purpose. Two threads racing here both end up calling
     * {@code getSharedPreferences} for the same file, and the framework returns a process-wide
     * singleton per file, so the loser of the race stores an object identical to the winner's.
     */
    public static SharedPreferences of(Context context) {
        SharedPreferences local = cached;
        if (local != null) {
            return local;
        }
        Context storage = deviceProtected(context);
        local = storage.getSharedPreferences(
                storage.getPackageName() + SUFFIX, Context.MODE_PRIVATE);
        cached = local;
        return local;
    }

    private static volatile SharedPreferences cached;

    @SuppressLint("NewApi") // Both methods are API 24; Gboard's minSdkVersion is 26.
    private static Context deviceProtected(Context context) {
        Context application = context.getApplicationContext();
        if (application.isDeviceProtectedStorage()) {
            return application;
        }
        Context storage = application.createDeviceProtectedStorageContext();
        if (storage == null) {
            // No fallback, deliberately: the credential-encrypted context's preferences are
            // unavailable before first unlock, so falling back would be a keyboard that cannot
            // start on a device whose unlock needs a keyboard.
            throw new IllegalStateException(
                "no device-protected storage context; refusing to read credential-encrypted "
                    + "preferences, which are unavailable before first unlock");
        }
        return storage;
    }
}