package app.template.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.text.InputFilter;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

/**
 * Customizes the My Music title through Samsung Music's own ActionBar title bridge.
 *
 * The My Music fragment layout contains a separate, empty Toolbar. The visible
 * "Samsung Music" title belongs to the host Activity's SupportActionBar. Calling
 * setTitle() on the fragment Toolbar creates a second title; searching the
 * fragment's view tree cannot reach the host Activity's ActionBar.
 *
 * Samsung Music 16.2.46.0 already exposes that host title through:
 * okhttp3.internal.platform.android.g.t(Fragment) -> ui.e.c(String).
 */
@SuppressWarnings({"unused", "WeakerAccess"})
public final class LibraryHeaderCustomizationExtension {
    private static final String TAG = "LibraryHeaderName";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static final String MY_MUSIC_FRAGMENT =
        "com.samsung.android.app.music.main.E";
    private static final String SETTINGS_CATEGORY_KEY = "happy_man_category";
    private static final String SETTINGS_ENTRY_KEY = "happy_man_library_header";
    private static final String SETTINGS_PREFS = "happyman_patches";
    private static final String PREF_CUSTOM_NAME = "library_header_custom_name";

    private static final WeakHashMap<Activity, String> APPLIED_TITLES = new WeakHashMap<>();

    private LibraryHeaderCustomizationExtension() {
    }

    /** Called from the My Music fragment's native tab setup. */
    public static void onMyMusicSetup(Object fragment) {
        scheduleApply(fragment);
    }

    /** Re-apply after Samsung's native Fragment/Activity resume processing. */
    public static void onMyMusicResume(Object fragment) {
        scheduleApply(fragment);
    }

    /** Restore the original app title when My Music is no longer the active page. */
    public static void onMyMusicPause(Object fragment) {
        restoreOriginalTitle(fragment);
    }

    /**
     * Hooks the base Music fragment visibility callbacks, but acts only on
     * Samsung Music's exact My Music fragment class.
     */
    public static void onMyMusicVisibilityChanged(Object fragment, boolean visible) {
        if (!isMyMusicFragment(fragment)) return;
        if (visible) {
            scheduleApply(fragment);
        } else {
            restoreOriginalTitle(fragment);
        }
    }

    private static void scheduleApply(Object fragment) {
        if (!isMyMusicFragment(fragment)) return;
        WeakReference<Object> weakFragment = new WeakReference<>(fragment);
        MAIN.postDelayed(() -> applyCustomTitleIfVisible(weakFragment.get()), 80L);
        MAIN.postDelayed(() -> applyCustomTitleIfVisible(weakFragment.get()), 280L);
        MAIN.postDelayed(() -> applyCustomTitleIfVisible(weakFragment.get()), 700L);
        MAIN.postDelayed(() -> applyCustomTitleIfVisible(weakFragment.get()), 1400L);
    }

    private static void applyCustomTitleIfVisible(Object fragment) {
        if (!isMyMusicFragment(fragment) || !isFragmentVisible(fragment)) return;

        Activity activity = getFragmentActivity(fragment);
        if (activity == null) return;

        String customName = activity.getSharedPreferences(
            SETTINGS_PREFS, Context.MODE_PRIVATE
        ).getString(PREF_CUSTOM_NAME, "");
        if (customName == null) customName = "";
        customName = customName.trim();

        if (customName.isEmpty()) {
            restoreOriginalTitle(fragment);
            return;
        }

        if (setSamsungActionBarTitle(fragment, customName)) {
            APPLIED_TITLES.put(activity, customName);
            Log.i(TAG, "Applied custom name through Samsung's native SupportActionBar bridge");
        }
    }

    private static void restoreOriginalTitle(Object fragment) {
        if (!isMyMusicFragment(fragment)) return;
        Activity activity = getFragmentActivity(fragment);
        if (activity == null || !APPLIED_TITLES.containsKey(activity)) return;

        String originalName = getApplicationLabel(activity);
        if (setSamsungActionBarTitle(fragment, originalName)) {
            APPLIED_TITLES.remove(activity);
            Log.i(TAG, "Restored the original Samsung Music application title");
        }
    }

    /**
     * Uses Samsung's own 16.2.46.0 bridge:
     *   g.t(androidx.fragment.app.G) -> com.samsung...ui.e
     *   ui.e.c(String) -> SupportActionBar title
     *
     * This updates the Activity-owned title instead of creating or searching for
     * another View inside the My Music fragment.
     */
    private static boolean setSamsungActionBarTitle(Object fragment, String title) {
        try {
            Class<?> fragmentBase = Class.forName("androidx.fragment.app.G");
            Class<?> titleBridge = Class.forName("okhttp3.internal.platform.android.g");
            Method obtainController = titleBridge.getDeclaredMethod("t", fragmentBase);
            obtainController.setAccessible(true);
            Object controller = obtainController.invoke(null, fragment);
            if (controller == null) {
                Log.w(TAG, "Samsung title bridge returned no controller");
                return false;
            }

            Method setTitle = findMethod(
                controller.getClass(), "c", new Class<?>[] { String.class }
            );
            if (setTitle == null) {
                Log.w(TAG, "Samsung title controller method was not found");
                return false;
            }
            setTitle.invoke(controller, title);
            return true;
        } catch (Throwable error) {
            Log.e(TAG, "Could not update Samsung's native SupportActionBar title", error);
            return false;
        }
    }

    private static boolean isMyMusicFragment(Object fragment) {
        return fragment != null
            && MY_MUSIC_FRAGMENT.equals(fragment.getClass().getName());
    }

    private static boolean isFragmentVisible(Object fragment) {
        if (!readBooleanMethod(fragment, "isAdded", true)) return false;
        if (!readBooleanMethod(fragment, "isVisible", true)) return false;
        if (!readBooleanMethod(fragment, "isMenuVisible", true)) return false;
        if (!readBooleanMethod(fragment, "getUserVisibleHint", true)) return false;
        return true;
    }

    private static boolean readBooleanMethod(
        Object receiver, String methodName, boolean defaultValue
    ) {
        Object value = invokeNoArg(receiver, methodName);
        return value instanceof Boolean ? (Boolean) value : defaultValue;
    }

    private static Object invokeNoArg(Object receiver, String methodName) {
        if (receiver == null) return null;
        Class<?> type = receiver.getClass();
        while (type != null) {
            try {
                Method method = type.getDeclaredMethod(methodName);
                method.setAccessible(true);
                return method.invoke(receiver);
            } catch (NoSuchMethodException ignored) {
                type = type.getSuperclass();
            } catch (Throwable error) {
                Log.w(TAG, "Could not read Fragment state method " + methodName, error);
                return null;
            }
        }
        return null;
    }

    private static Activity getFragmentActivity(Object fragment) {
        Object activity = invokeNoArg(fragment, "getActivity");
        return activity instanceof Activity ? (Activity) activity : null;
    }

    private static String getApplicationLabel(Context context) {
        try {
            CharSequence label = context.getPackageManager()
                .getApplicationLabel(context.getApplicationInfo());
            return label == null ? "Samsung Music" : label.toString();
        } catch (Throwable ignored) {
            return "Samsung Music";
        }
    }

    private static Method findMethod(
        Class<?> type, String name, Class<?>[] parameterTypes
    ) {
        Class<?> current = type;
        while (current != null) {
            try {
                Method method = current.getDeclaredMethod(name, parameterTypes);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                current = current.getSuperclass();
            } catch (RuntimeException error) {
                return null;
            }
        }
        try {
            Method method = type.getMethod(name, parameterTypes);
            method.setAccessible(true);
            return method;
        } catch (Throwable ignored) {
            return null;
        }
    }

    // ---------------------------------------------------------------------
    // Happy Man settings entry
    // ---------------------------------------------------------------------

    public static void installSettingsEntry(Object fragment, View anchor) {
        if (fragment == null || anchor == null) return;
        Context context = anchor.getContext();
        MAIN.postDelayed(() -> tryInstallSettingsEntry(fragment, context, 0), 520L);
    }

    private static void tryInstallSettingsEntry(
        Object fragment, Context context, int attempt
    ) {
        try {
            Object stateHolder = readObfuscatedField(fragment, "b");
            Object screen = readObfuscatedField(stateHolder, "g");
            if (screen == null) {
                retrySettingsInstall(fragment, context, attempt);
                return;
            }

            Class<?> preferenceClass = Class.forName("androidx.preference.Preference");
            Object category = invokePreferenceMethod(
                screen, "H", new Class<?>[] { CharSequence.class }, SETTINGS_CATEGORY_KEY
            );

            if (category == null) {
                Class<?> categoryClass = Class.forName("androidx.preference.PreferenceCategory");
                category = categoryClass.getConstructor(Context.class).newInstance(context);
                writeObfuscatedField(category, "l", SETTINGS_CATEGORY_KEY);
                writeObfuscatedField(category, "h", "Happy Man");
                writeObfuscatedField(category, "g", Integer.MAX_VALUE - 100);
                invokePreferenceMethod(
                    screen, "G", new Class<?>[] { preferenceClass }, category
                );
            }

            Object entry = invokePreferenceMethod(
                screen, "H", new Class<?>[] { CharSequence.class }, SETTINGS_ENTRY_KEY
            );
            if (entry == null) {
                entry = preferenceClass.getConstructor(Context.class).newInstance(context);
                writeObfuscatedField(entry, "l", SETTINGS_ENTRY_KEY);
                writeObfuscatedField(entry, "h", "Library Header Name");
                writeObfuscatedField(entry, "i",
                    "Set a custom name for the Library toolbar. Leave it empty to keep Samsung Music.");
                writeObfuscatedField(entry, "g", Integer.MAX_VALUE - 97);
                invokePreferenceMethod(
                    category, "G", new Class<?>[] { preferenceClass }, entry
                );
            }

            Log.i(TAG, "Happy Man Library Header Name preference installed");
        } catch (Throwable error) {
            Log.e(TAG, "Could not install the Library Header Name preference", error);
            retrySettingsInstall(fragment, context, attempt);
        }
    }

    private static void retrySettingsInstall(
        Object fragment, Context context, int attempt
    ) {
        if (attempt < 10) {
            MAIN.postDelayed(
                () -> tryInstallSettingsEntry(fragment, context, attempt + 1),
                300L
            );
        } else {
            Log.w(TAG, "Library Header Name preference was not installed after lifecycle retries");
        }
    }

    /** Handles only the custom row; all native Samsung preferences continue normally. */
    public static boolean onPreferenceClicked(Object fragment, Object preference) {
        if (fragment == null || preference == null) return false;
        try {
            Object key = readObfuscatedField(preference, "l");
            if (!SETTINGS_ENTRY_KEY.equals(key)) return false;

            Context context = (Context) readObfuscatedField(preference, "a");
            if (context == null) return true;
            showCustomNameDialog(context);
            return true;
        } catch (Throwable error) {
            Log.e(TAG, "Library Header Name click failed", error);
            return false;
        }
    }

    private static void showCustomNameDialog(Context context) {
        android.content.SharedPreferences prefs = context.getSharedPreferences(
            SETTINGS_PREFS, Context.MODE_PRIVATE
        );
        String savedName = prefs.getString(PREF_CUSTOM_NAME, "");
        if (savedName == null) savedName = "";

        EditText input = new EditText(context);
        input.setSingleLine(true);
        input.setMaxLines(1);
        input.setHint("Happy Man");
        input.setInputType(
            InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | InputType.TYPE_TEXT_FLAG_AUTO_CORRECT
        );
        input.setFilters(new InputFilter[] { new InputFilter.LengthFilter(40) });
        input.setText(savedName);
        input.setSelection(input.length());

        FrameLayout container = new FrameLayout(context);
        container.setPadding(0, dp(context, 8), 0, dp(context, 4));
        FrameLayout.LayoutParams inputParams = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        inputParams.leftMargin = dp(context, 24);
        inputParams.rightMargin = dp(context, 24);
        container.addView(input, inputParams);

        new AlertDialog.Builder(context)
            .setTitle("Library Header Name")
            .setMessage("Leave the field empty to keep the original Samsung Music title.")
            .setView(container)
            .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
            .setPositiveButton("Save & Restart", (dialog, which) -> {
                String customName = input.getText() == null
                    ? "" : input.getText().toString().trim();

                if (customName.isEmpty()) {
                    prefs.edit().remove(PREF_CUSTOM_NAME).apply();
                } else {
                    prefs.edit().putString(PREF_CUSTOM_NAME, customName).apply();
                }
                restartSamsungMusic(context);
            })
            .show();
    }

    private static void restartSamsungMusic(Context context) {
        Activity activity = findActivity(context);
        if (activity == null) {
            Toast.makeText(context,
                "Name saved. Close and reopen Samsung Music to apply it.",
                Toast.LENGTH_LONG).show();
            return;
        }

        try {
            Intent launch = activity.getPackageManager()
                .getLaunchIntentForPackage(activity.getPackageName());
            if (launch == null) {
                Toast.makeText(context,
                    "Name saved. Restart Samsung Music to apply it.",
                    Toast.LENGTH_LONG).show();
                return;
            }
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            activity.startActivity(launch);
            activity.finishAffinity();
        } catch (RuntimeException error) {
            Log.e(TAG, "Could not relaunch Samsung Music after saving the custom title", error);
            Toast.makeText(context,
                "Name saved. Restart Samsung Music to apply it.",
                Toast.LENGTH_LONG).show();
        }
    }

    private static Activity findActivity(Context context) {
        Context current = context;
        for (int depth = 0; current != null && depth < 8; depth++) {
            if (current instanceof Activity) return (Activity) current;
            if (!(current instanceof ContextWrapper)) break;
            Context next = ((ContextWrapper) current).getBaseContext();
            if (next == current) break;
            current = next;
        }
        return null;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static Object readObfuscatedField(Object receiver, String name) throws Exception {
        if (receiver == null) return null;
        Class<?> type = receiver.getClass();
        while (type != null) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(receiver);
            } catch (NoSuchFieldException ignored) {
                type = type.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name + " on " + receiver.getClass().getName());
    }

    private static void writeObfuscatedField(Object receiver, String name, Object value)
        throws Exception {
        if (receiver == null) throw new IllegalArgumentException("Preference receiver is null");
        Class<?> type = receiver.getClass();
        while (type != null) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                field.set(receiver, value);
                return;
            } catch (NoSuchFieldException ignored) {
                type = type.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name + " on " + receiver.getClass().getName());
    }

    private static Object invokePreferenceMethod(
        Object receiver, String name, Class<?>[] parameterTypes, Object... args
    ) throws Exception {
        if (receiver == null) return null;
        Class<?> type = receiver.getClass();
        while (type != null) {
            try {
                Method method = type.getDeclaredMethod(name, parameterTypes);
                method.setAccessible(true);
                return method.invoke(receiver, args);
            } catch (NoSuchMethodException ignored) {
                type = type.getSuperclass();
            }
        }
        Method method = receiver.getClass().getMethod(name, parameterTypes);
        return method.invoke(receiver, args);
    }

}
