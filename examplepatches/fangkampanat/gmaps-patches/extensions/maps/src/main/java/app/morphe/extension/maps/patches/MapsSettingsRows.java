package app.morphe.extension.maps.patches;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.util.Log;
import android.util.TypedValue;
import android.view.ContextThemeWrapper;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.function.Function;

/**
 * Rows that opt-in patches add to the main Maps Settings screens. The shared Settings hook calls {@link #attach}
 * once per screen; each owning patch makes its row switch below return true.
 */
@SuppressWarnings("unused")
public final class MapsSettingsRows {
    private static final String TAG = "MorpheSettings";

    private MapsSettingsRows() {
    }

    public static void attach(Object fragment, String schema) {
        // Each row catches its own failures, so one row cannot hide another.
        if (pictureInPictureRow()) PictureInPicturePatch.attach(fragment, schema);
        if (bydBatteryRow()) BydBatterySettings.attach(fragment, schema);
    }

    // Row switches: the owning patch rewrites the constant to true (enableSettingsRow).
    private static boolean pictureInPictureRow() {
        return false;
    }

    private static boolean bydBatteryRow() {
        return false;
    }

    /** A row on a Settings screen, to change its second line. */
    static final class Row {
        private final Object preference;
        private final Method summary;

        private Row(Object preference, Method summary) {
            this.preference = preference;
            this.summary = summary;
        }

        void summary(String text) {
            try {
                summary.invoke(preference, text);
            } catch (ReflectiveOperationException error) {
                Log.w(TAG, "entry_summary_unavailable", error);
            }
        }
    }

    /** Opens a row's dialog; {@code mapsContext} carries the row's theme for {@link #dialogContext}. */
    interface Click {
        void open(Activity activity, Context mapsContext, Row row);
    }

    /**
     * Adds a row unless the screen has it; {@code summary} gives its second line, or null where the row does not belong.
     * The resolver supplies only names whose public APIs and register flows were proven in the APK.
     */
    static void add(Object fragment, String schema, String key, String title, Function<Activity, String> summary, Click click) {
        if (fragment == null || schema == null) return;
        try {
            String[] d = schema.split("\\|", -1);
            if (d.length != 12 || !fragment.getClass().getName().equals(d[0]))
                throw new IllegalArgumentException("settings entry schema");
            Object screen = fragment.getClass().getMethod(d[1]).invoke(fragment);
            Object host = fragment.getClass().getMethod(d[2]).invoke(fragment);
            if (!(host instanceof Activity) || screen == null) return;
            Activity activity = (Activity) host;
            if (activity.isFinishing() || activity.isDestroyed()) return;
            String text = summary.apply(activity);
            if (text == null) return;
            ClassLoader loader = fragment.getClass().getClassLoader();
            Class<?> preference = Class.forName("androidx.preference.Preference", false, loader);
            Class<?> group = Class.forName("androidx.preference.PreferenceGroup", false, loader);
            if (!group.isInstance(screen)) throw new IllegalArgumentException("settings screen type");
            if (group.getMethod(d[11], CharSequence.class).invoke(screen, key) != null) return;
            Context context = (Context) preference.getField(d[3]).get(screen);
            Object row = preference.getConstructor(Context.class).newInstance(context);
            Method setSummary = preference.getMethod(d[6], CharSequence.class);
            preference.getMethod(d[4], String.class).invoke(row, key);
            preference.getMethod(d[5], CharSequence.class).invoke(row, title);
            setSummary.invoke(row, text);
            WeakReference<Activity> owner = new WeakReference<>(activity);
            Class<?> listenerClass = Class.forName(d[8], false, loader);
            Object listener = Proxy.newProxyInstance(loader, new Class<?>[]{listenerClass}, (proxy, method, args) -> {
                if (method.getName().equals(d[9]) && args != null && args.length == 1 && preference.isInstance(args[0])) {
                    Activity current = owner.get();
                    if (current != null) {
                        // Follow the clicked row's theme.
                        Context selected = current;
                        try {
                            Object value = preference.getField(d[3]).get(args[0]);
                            if (value instanceof Context) selected = (Context) value;
                        } catch (ReflectiveOperationException error) {
                            Log.w(TAG, "entry_theme_unavailable", error);
                        }
                        click.open(current, selected, new Row(args[0], setSummary));
                    }
                    return true;
                }
                if (method.getDeclaringClass() == Object.class) {
                    if (method.getName().equals("hashCode")) return System.identityHashCode(proxy);
                    if (method.getName().equals("equals")) return args != null && args.length == 1 && proxy == args[0];
                    if (method.getName().equals("toString")) return "Morphe setting " + key;
                }
                return false;
            });
            preference.getMethod(d[7], listenerClass).invoke(row, listener);
            group.getMethod(d[10], preference).invoke(screen, row);
            Log.i(TAG, "entry_attached;key=" + key + ";screen=" + fragment.getClass().getName());
        } catch (Throwable error) {
            // A settings-entry failure must leave the original Maps screen usable.
            Log.w(TAG, "entry_unavailable;key=" + key, error);
        }
    }

    /** The Maps row's day/night theme on a platform dialog theme. */
    static Context dialogContext(Activity owner, Context mapsContext) {
        Boolean dark = themedDark(mapsContext);
        if (dark == null && mapsContext != owner) dark = themedDark(owner);
        if (dark == null) {
            dark = (mapsContext.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                    == Configuration.UI_MODE_NIGHT_YES;
        }
        return new ContextThemeWrapper(owner, dark
                ? android.R.style.Theme_Material_Dialog_Alert : android.R.style.Theme_Material_Light_Dialog_Alert);
    }

    private static Boolean themedDark(Context context) {
        try {
            int attribute = context.getResources().getIdentifier("isLightTheme", "attr", context.getPackageName());
            TypedValue value = new TypedValue();
            if (attribute != 0 && context.getTheme().resolveAttribute(attribute, value, true)
                    && value.type == TypedValue.TYPE_INT_BOOLEAN) return value.data == 0;
            TypedArray colors = context.obtainStyledAttributes(new int[]{android.R.attr.colorBackground});
            try {
                if (colors.hasValue(0)) {
                    int background = colors.getColor(0, Color.TRANSPARENT);
                    if (Color.alpha(background) == 255) return Color.luminance(background) < 0.5f;
                }
            } finally {
                colors.recycle();
            }
        } catch (RuntimeException error) {
            Log.w(TAG, "theme_attribute_unavailable", error);
        }
        return null;
    }
}
