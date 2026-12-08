package dev.jason.gboardpatches.extension.applanguage;

import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.util.Log;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodSubtype;

import java.util.Map;

import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/**
 * Switches the keyboard to the language last used in the app being typed in. Gboard reports
 * its current language to Android as the input method subtype and follows a subtype switch
 * made through Android, so only public APIs are needed. Called on the main thread from the
 * typing suggestions lifecycle hooks; never throws.
 */
public final class GboardAppLanguageRuntime {
    private static final String TAG = "GboardAppLanguage";
    private static Boolean patched;
    // The app the keyboard was last shown in; a language changed there is remembered for it.
    private static String lastPackage;

    private GboardAppLanguageRuntime() { }

    public static void onInputViewStarted(InputMethodService ime) {
        try {
            SharedPreferences preferences = preferences(ime);
            String packageName = packageOf(ime);
            if (preferences == null || packageName == null) return;
            InputMethodManager manager = ime.getSystemService(InputMethodManager.class);
            InputMethodSubtype current = manager == null ? null
                    : manager.getCurrentInputMethodSubtype();
            if (current == null) return;
            String previous = lastPackage;
            lastPackage = packageName;
            Map<String, GboardAppLanguageSettings.Entry> apps =
                    GboardAppLanguageSettings.apps(preferences);
            GboardAppLanguageSettings.Entry saved = apps.get(packageName);
            // Still in the same app, or a new one: the language shown now is the one to keep.
            if (saved == null || packageName.equals(previous)) {
                remember(ime, preferences, apps, packageName, current);
                return;
            }
            if (saved.subtype == current.hashCode()) return;
            InputMethodInfo self = self(ime, manager);
            InputMethodSubtype target = self == null ? null : find(manager, self, saved.subtype);
            // Switching to a subtype needs Android 9; older phones keep the language.
            if (target != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ime.switchInputMethod(self.getId(), target);
            }
        } catch (Throwable error) {
            Log.w(TAG, "Per-app language switch failed", error);
        }
    }

    /** The language the person ended with in an app is the one to come back to. */
    public static void onWindowHidden(InputMethodService ime) {
        try {
            SharedPreferences preferences = preferences(ime);
            String packageName = lastPackage;
            if (preferences == null || packageName == null) return;
            InputMethodManager manager = ime.getSystemService(InputMethodManager.class);
            InputMethodSubtype current = manager == null ? null
                    : manager.getCurrentInputMethodSubtype();
            if (current != null) {
                remember(ime, preferences, GboardAppLanguageSettings.apps(preferences),
                        packageName, current);
            }
        } catch (Throwable error) {
            Log.w(TAG, "Per-app language save failed", error);
        }
    }

    /** Null when the patch is missing, the switch is off or the phone is still locked. */
    private static SharedPreferences preferences(InputMethodService ime) {
        if (ime == null) return null;
        if (patched == null) {
            patched = GboardPatchesFeatureAvailability.hasFeature(ime,
                    GboardPatchesFeatureAvailability.FEATURE_APP_LANGUAGE);
        }
        if (!patched || !GboardPatchesSettings.isUserUnlocked(ime)) return null;
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(ime);
        return GboardAppLanguageSettings.enabled(preferences) ? preferences : null;
    }

    private static String packageOf(InputMethodService ime) {
        EditorInfo editor = ime.getCurrentInputEditorInfo();
        String packageName = editor == null ? null : editor.packageName;
        // Gboard's own settings and search boxes are not an app to remember.
        return packageName == null || packageName.equals(ime.getPackageName()) ? null
                : packageName;
    }

    private static void remember(InputMethodService ime, SharedPreferences preferences,
            Map<String, GboardAppLanguageSettings.Entry> apps, String packageName,
            InputMethodSubtype current) {
        GboardAppLanguageSettings.Entry saved = apps.get(packageName);
        if (saved != null && saved.subtype == current.hashCode()) return;
        String appLabel = saved != null ? saved.appLabel : appLabel(ime, packageName);
        CharSequence language = current.getDisplayName(ime, ime.getPackageName(),
                ime.getApplicationInfo());
        GboardAppLanguageSettings.Entry entry = new GboardAppLanguageSettings.Entry(
                current.hashCode(), appLabel,
                language == null ? current.getLanguageTag() : language.toString());
        preferences.edit().putString(GboardAppLanguageSettings.APPS,
                GboardAppLanguageSettings.encode(
                        GboardAppLanguageSettings.with(apps, packageName, entry)))
                .apply();
    }

    private static String appLabel(InputMethodService ime, String packageName) {
        try {
            PackageManager packages = ime.getPackageManager();
            return String.valueOf(packages.getApplicationLabel(
                    packages.getApplicationInfo(packageName, 0)));
        } catch (PackageManager.NameNotFoundException hidden) {
            return packageName;
        }
    }

    /** This keyboard's entry among the enabled input methods, or null. */
    public static InputMethodInfo self(InputMethodService ime, InputMethodManager manager) {
        for (InputMethodInfo info : manager.getEnabledInputMethodList()) {
            if (ime.getPackageName().equals(info.getPackageName())) return info;
        }
        return null;
    }

    /** A language the person removed from Gboard is no longer offered, so nothing happens. */
    private static InputMethodSubtype find(InputMethodManager manager, InputMethodInfo self,
            int subtype) {
        for (InputMethodSubtype candidate
                : manager.getEnabledInputMethodSubtypeList(self, true)) {
            if (candidate.hashCode() == subtype) return candidate;
        }
        return null;
    }
}
