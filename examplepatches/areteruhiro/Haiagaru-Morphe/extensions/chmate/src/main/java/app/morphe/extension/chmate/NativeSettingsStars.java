package app.morphe.extension.chmate;

import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Objects;

/** Marks standard ChMate preferences whose saved value differs from their declared default. */
public final class NativeSettingsStars {
    public static void bind191(Object preference, Object holder) { bindAfterNativeBind(preference, holder, true); }
    public static void bind226(Object preference, Object holder) { bindAfterNativeBind(preference, holder, false); }

    private static void bindAfterNativeBind(Object preference, Object holder, boolean oldBuild) {
        try {
            if (preference == null || holder == null) return;
            // AndroidX binds the title after entering onBindViewHolder. Post the
            // marker update on the main queue so it sees the new title. Use the
            // main Handler instead of View.post: 226 can bind preference rows
            // before their itemView is attached, leaving View.post queued until
            // attachment and never marking those rows during the current screen.
            new Handler(Looper.getMainLooper()).post(() -> bind(preference, holder, oldBuild));
        } catch (Throwable ignored) {
            // Keep native settings usable if a ChMate holder layout changes.
        }
    }

    private static void bind(Object preference, Object holder, boolean oldBuild) {
        try {
            if (preference == null || holder == null) return;
            Field itemViewField = field(holder.getClass(), "itemView");
            if (itemViewField == null) return;
            itemViewField.setAccessible(true);
            Object rawItem = itemViewField.get(holder);
            if (!(rawItem instanceof View)) return;
            TextView title = ((View) rawItem).findViewById(android.R.id.title);
            if (title == null || title.getText() == null) return;

            // The obfuscated accessor differs by ChMate release: 191's key is
            // l(), while 226's key is k() (l() is null and n() is an order).
            Method keyGetter = preference.getClass().getMethod(oldBuild ? "l" : "k");
            Object rawKey = keyGetter.invoke(preference);
            if (!(rawKey instanceof String) || ((String) rawKey).isEmpty()) return;
            String key = (String) rawKey;

            Method sharedGetter = preference.getClass().getMethod(oldBuild ? "HJ_" : "t");
            Object rawPreferences = sharedGetter.invoke(preference);
            if (!(rawPreferences instanceof SharedPreferences)) return;
            SharedPreferences preferences = (SharedPreferences) rawPreferences;
            Map<String, ?> savedValues = preferences.getAll();
            if (!savedValues.containsKey(key)) {
                setMarked(title, false);
                return;
            }

            Object current = savedValues.get(key);
            Object initial = defaultValue(preference);
            if (initial == null && current instanceof Boolean && isTwoState(preference.getClass())) initial = Boolean.FALSE;
            setMarked(title, initial == null ? current != null : !same(current, initial));
        } catch (Throwable ignored) {
            // Some native preferences use a custom data store; keep their normal title.
        }
    }

    private static Object defaultValue(Object preference) throws ReflectiveOperationException {
        Field value = field(preference.getClass(), "g");
        if (value == null) return null;
        value.setAccessible(true);
        return value.get(preference);
    }

    private static Field field(Class<?> type, String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try { return current.getDeclaredField(name); }
            catch (NoSuchFieldException ignored) { }
        }
        return null;
    }

    private static boolean isTwoState(Class<?> type) {
        for (Class<?> current = type; current != null; current = current.getSuperclass())
            if ("androidx.preference.TwoStatePreference".equals(current.getName())) return true;
        return false;
    }

    private static boolean same(Object left, Object right) {
        if (left instanceof Number && right instanceof Number)
            return Double.compare(((Number) left).doubleValue(), ((Number) right).doubleValue()) == 0;
        return Objects.equals(left, right);
    }

    private static void setMarked(TextView title, boolean marked) {
        CharSequence current = title.getText();
        String text = current == null ? "" : current.toString();
        if (text.endsWith(" *")) text = text.substring(0, text.length() - 2);
        if (marked) text += " *";
        if (!text.contentEquals(current)) title.setText(text);
    }

    private NativeSettingsStars() { }
}
