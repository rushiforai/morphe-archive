package app.morphe.extension.chmate;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Adds any number of aliases to ChMate's existing gesture preferences. */
public final class ChMateMultiGesture {
    private static final String EXTRA_PREFIX = "haiagaru.multiGesture.";
    public static final String ENABLE_KEY = "multiGestureAssignmentEnabled";
    private static String activeKey;
    private static Context activeContext;
    private static LinearLayout activeItems;
    private static android.widget.HorizontalScrollView activeScroll;
    private static String formatterClass;
    private static String formatterMethod;

    private ChMateMultiGesture() {}

    /** Extends ChMate's decimal direction encoder while preserving its existing values. */
    public static int[] extendDirectionWeights(int[] original) {
        if (original == null || original.length >= 9) return original;
        int[] extended = new int[9];
        long weight = 1L;
        for (int i = 0; i < extended.length; i++) {
            if (weight > Integer.MAX_VALUE) break;
            extended[i] = (int) weight;
            weight *= 10L;
        }
        return extended;
    }

    private static String keyFor(String preferenceKey) {
        return EXTRA_PREFIX + preferenceKey;
    }

    private static Object dialogPreference(Object fragment) {
        try {
            for (Class<?> type = fragment.getClass(); type != null; type = type.getSuperclass()) {
                for (java.lang.reflect.Method method : type.getDeclaredMethods()) {
                    if (method.getParameterTypes().length != 0
                            || !method.getReturnType().getName().endsWith("DialogPreference")) continue;
                    method.setAccessible(true);
                    Object value = method.invoke(fragment);
                    if (value != null && value.getClass().getName().contains("GesturePreference")) return value;
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
        return null;
    }

    public static void configureFormatter(String className, String methodName) {
        formatterClass = className;
        formatterMethod = methodName;
    }

    private static String gestureLabel(Context context, int code) {
        try {
            if (formatterClass == null || formatterClass.isEmpty()) {
                SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(context);
                formatterClass = preferences.getString("haiagaru.multiGesture.formatterClass", null);
                formatterMethod = preferences.getString("haiagaru.multiGesture.formatterMethod", null);
            }
            Class<?> type = Class.forName(formatterClass, false, context.getClassLoader());
            java.lang.reflect.Method method = type.getDeclaredMethod(formatterMethod, int.class);
            method.setAccessible(true);
            Object value = method.invoke(null, code);
            if (value instanceof String && !((String) value).isEmpty()) return (String) value;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
        return "ジェスチャー " + code;
    }

    /** Called after ChMate builds its normal capture dialog. */
    public static void install(Object fragment, View root) {
        if (!(root instanceof ViewGroup) || fragment == null) return;
        try {
            // Keep the visible capture dialog as the target while it is open.
            synchronized (ChMateMultiGesture.class) {
                activeKey = null;
                activeContext = null;
                activeItems = null;
                activeScroll = null;
            }
            Object args = fragment.getClass().getMethod("getArguments").invoke(fragment);
            if (!(args instanceof android.os.Bundle)) return;
            String key = ((android.os.Bundle) args).getString("key");
            if (key == null || key.length() == 0) return;
            Object preference = dialogPreference(fragment);
            if (preference == null) return;
            Context context = root.getContext();
            SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(context);
            if (formatterClass != null && formatterMethod != null) {
                preferences.edit()
                        .putString("haiagaru.multiGesture.formatterClass", formatterClass)
                        .putString("haiagaru.multiGesture.formatterMethod", formatterMethod)
                        .apply();
            }
            LinearLayout controls = new LinearLayout(context);
            controls.setOrientation(LinearLayout.HORIZONTAL);
            android.widget.HorizontalScrollView scroll = new android.widget.HorizontalScrollView(context);
            scroll.setHorizontalScrollBarEnabled(false);
            LinearLayout items = new LinearLayout(context);
            items.setOrientation(LinearLayout.HORIZONTAL);
            populateItems(context, key, preferences, items);
            scroll.addView(items, new android.widget.HorizontalScrollView.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            controls.addView(scroll, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            Switch addMode = new Switch(context);
            addMode.setText("ON/OFF ＋ジェスチャーを追加");
            addMode.setChecked(SettingsProfiles.prefs(context).getBoolean(ENABLE_KEY, false));
            addMode.setOnCheckedChangeListener((button, enabled) -> SettingsProfiles.prefs(context).edit()
                    .putBoolean(ENABLE_KEY, enabled).apply());
            controls.addView(addMode, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            synchronized (ChMateMultiGesture.class) {
                activeKey = key;
                activeContext = context;
                activeItems = items;
                activeScroll = scroll;
            }
            ViewGroup group = (ViewGroup) root;
            int insertAt = Math.max(0, group.getChildCount() - 1);
            LinearLayout section = new LinearLayout(context);
            section.setOrientation(LinearLayout.VERTICAL);
            section.addView(controls, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            TextView hint = new TextView(context);
            hint.setText("オン：描いたジェスチャーを下部の追加一覧へ登録します。オフ：ChMate標準の登録を使います。1本の線で最大9方向まで入力できます。");
            hint.setTextSize(12);
            hint.setPadding(dp(context, 12), dp(context, 2), dp(context, 12), dp(context, 6));
            section.addView(hint, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            ViewGroup.LayoutParams params = group instanceof LinearLayout
                    ? new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                    : new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            group.addView(section, insertAt, params);
        } catch (ReflectiveOperationException | RuntimeException error) {
            android.util.Log.w("Haiagaru", "Could not add multi-gesture control", error);
        }
    }

    private static Object fieldValue(Object target, Class<?> expectedType) {
        if (target == null) return null;
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            for (java.lang.reflect.Field field : type.getDeclaredFields()) {
                if (expectedType != null && !expectedType.isAssignableFrom(field.getType())) continue;
                try {
                    field.setAccessible(true);
                    Object value = field.get(target);
                    if (value != null) return value;
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                }
            }
        }
        return null;
    }

    private static String preferenceKey(Object preference) {
        for (Class<?> type = preference.getClass(); type != null; type = type.getSuperclass()) {
            for (java.lang.reflect.Field field : type.getDeclaredFields()) {
                if (field.getType() != String.class) continue;
                try {
                    field.setAccessible(true);
                    Object value = field.get(preference);
                    if (value instanceof String && ((String) value).startsWith("gesture")) return (String) value;
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                }
            }
        }
        return null;
    }

    /** Appends registered aliases to the summary shown in ChMate's gesture settings list. */
    public static CharSequence appendAliases(Object preference, CharSequence original) {
        try {
            if (preference == null) return original;
            Object rawKey = preferenceKey(preference);
            Object rawContext = fieldValue(preference, Context.class);
            if (!(rawKey instanceof String) || !(rawContext instanceof Context)) return original;
            String key = (String) rawKey;
            if (!key.startsWith("gesture")) return original;
            Context context = (Context) rawContext;
            SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(context);
            Set<String> extras = preferences.getStringSet(keyFor(key), null);
            if (extras == null || extras.isEmpty()) return original;
            ArrayList<String> ordered = new ArrayList<>(extras);
            ordered.sort((left, right) -> Integer.compare(safeInt(left), safeInt(right)));
            StringBuilder summary = new StringBuilder(original == null ? "" : original.toString());
            for (String encoded : ordered) {
                int code;
                try { code = Integer.parseInt(encoded); }
                catch (NumberFormatException ignored) { continue; }
                if (summary.length() > 0) summary.append(" / ");
                summary.append(gestureLabel(context, code));
            }
            return summary.length() == 0 ? original : summary.toString();
        } catch (RuntimeException error) {
            android.util.Log.w("Haiagaru", "Could not append gesture aliases to the setting summary", error);
            return original;
        }
    }

    private static void populateItems(Context context, String key, SharedPreferences preferences, LinearLayout items) {
        items.removeAllViews();
        Set<String> saved = preferences.getStringSet(keyFor(key), null);
        if (saved == null || saved.isEmpty()) return;
        ArrayList<String> ordered = new ArrayList<>(saved);
        ordered.sort((left, right) -> Integer.compare(safeInt(left), safeInt(right)));
        boolean hasPrevious = false;
        for (String encoded : ordered) {
            int code;
            try { code = Integer.parseInt(encoded); }
            catch (NumberFormatException ignored) { continue; }
            if (hasPrevious) {
                TextView slash = new TextView(context);
                slash.setText("/");
                slash.setGravity(android.view.Gravity.CENTER);
                items.addView(slash, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            hasPrevious = true;
            TextView gesture = new TextView(context);
            String label = gestureLabel(context, code);
            gesture.setText(label);
            gesture.setGravity(android.view.Gravity.CENTER);
            gesture.setPadding(dp(context, 8), dp(context, 6), dp(context, 8), dp(context, 6));
            gesture.setClickable(true);
            gesture.setFocusable(true);
            gesture.setContentDescription(label + "、タップして削除");
            gesture.setOnClickListener(view -> {
                if (!removeExact(context, key, encoded)) return;
                populateItems(context, key, preferences, items);
            });
            items.addView(gesture, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
    }

    /** Stores an alias when enabled and returns the primary gesture to keep native settings unchanged. */
    public static int captureRecognized(int gesture) {
        String key;
        Context context;
        LinearLayout items;
        android.widget.HorizontalScrollView scroll;
        synchronized (ChMateMultiGesture.class) {
            if (activeKey == null || activeContext == null || gesture == 0) return gesture;
            key = activeKey;
            context = activeContext;
            items = activeItems;
            scroll = activeScroll;
        }
        if (!SettingsProfiles.prefs(context).getBoolean(ENABLE_KEY, false)) return gesture;
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        int primary = prefs.getInt(key, 0);
        if (primary == 0 || primary == gesture) return gesture;
        String storageKey = keyFor(key);
        Set<String> existing = prefs.getStringSet(storageKey, null);
        Set<String> updated = existing == null ? new HashSet<>() : new HashSet<>(existing);
        updated.add(Integer.toString(gesture));
        prefs.edit().putStringSet(storageKey, updated).apply();
        if (items != null) items.post(() -> {
            populateItems(context, key, prefs, items);
            if (scroll != null) scroll.post(() -> scroll.fullScroll(View.FOCUS_RIGHT));
        });
        return primary;
    }

    private static boolean removeExact(Context context, String key, String encoded) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        Set<String> values = prefs.getStringSet(keyFor(key), null);
        if (values == null || values.isEmpty()) {
            return false;
        }
        Set<String> updated = new HashSet<>(values);
        if (!updated.remove(encoded)) return false;
        prefs.edit().putStringSet(keyFor(key), updated).apply();
        return true;
    }

    private static int safeInt(String value) { try { return Integer.parseInt(value); } catch (NumberFormatException ignored) { return 0; } }
    private static int dp(Context context, int value) {
        return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f);
    }

    /** Retained for compatibility; normal native saves are not intercepted. */
    public static int saveSecondary(Object preference, int gesture) {
        return gesture;
    }

    /** Maps an alias to the native gesture code so ChMate runs its original action. */
    public static int resolveNative(View view, int gesture) {
        if (view == null || gesture == 0) return gesture;
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(view.getContext());
        String owner = null;
        int primary = gesture;
        for (Map.Entry<String, ?> entry : prefs.getAll().entrySet()) {
            String key = entry.getKey();
            if (key.startsWith("gesture") && !"gestureLength".equals(key)
                    && entry.getValue() instanceof Integer && ((Integer) entry.getValue()) == gesture) {
                if (owner != null && !owner.equals(key)) return gesture;
                owner = key;
            }
            if (key.startsWith(EXTRA_PREFIX) && entry.getValue() instanceof Set) {
                String candidate = key.substring(EXTRA_PREFIX.length());
                Object raw = prefs.getAll().get(candidate);
                if (!candidate.startsWith("gesture") || "gestureLength".equals(candidate)
                        || !(raw instanceof Integer)) continue;
                if (((Set<?>) entry.getValue()).contains(Integer.toString(gesture))) {
                    if (owner != null && !owner.equals(candidate)) return gesture;
                    owner = candidate;
                    primary = (Integer) raw;
                }
            }
        }
        return owner == null ? gesture : primary;
    }

    static boolean matches(SharedPreferences preferences, String key, int gesture) {
        if (gesture == 0) return false;
        if (preferences.getInt(key, 0) == gesture) return true;
        Set<String> extras = preferences.getStringSet(keyFor(key), null);
        return extras != null && extras.contains(Integer.toString(gesture));
    }

    static boolean assignedElsewhere(SharedPreferences preferences, String key, int gesture) {
        for (Map.Entry<String, ?> entry : preferences.getAll().entrySet()) {
            String other = entry.getKey();
            if (other.startsWith(EXTRA_PREFIX)) {
                String owner = other.substring(EXTRA_PREFIX.length());
                if (owner.equals(key)) continue;
                if (entry.getValue() instanceof Set
                        && ((Set<?>) entry.getValue()).contains(Integer.toString(gesture))) return true;
            } else if ((other.startsWith("gesture") && !"gestureLength".equals(other)
                    || other.startsWith("haiagaruGesture")) && !other.equals(key)
                    && entry.getValue() instanceof Integer && ((Integer) entry.getValue()) == gesture) {
                return true;
            }
        }
        return false;
    }
}
