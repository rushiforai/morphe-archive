package app.geminipatch.extension;

import android.content.Context;
import android.content.ComponentName;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.system.ErrnoException;
import android.system.Os;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;

/** Independent app-private controls for Gemini and Google app feedback. */
public final class GeminiHaptics {
    private static final String GEMINI = "geminipatch_haptic_feedback";
    private static final String GOOGLE = "geminipatch_google_haptic_feedback";
    private static final String HIDE_ICON = "geminipatch_hide_google_icon";
    private static final String HIDE_FEED = "geminipatch_hide_google_feed";
    private static final String AMOLED = "geminipatch_amoled_black";
    private static final String GOOGLE_AMOLED = "geminipatch_google_amoled_black";
    private static final String DEVICE_VOICE = "geminipatch_device_voice";
    private static final String[] GOOGLE_SETTINGS = { GOOGLE_AMOLED, DEVICE_VOICE };
    private static final String[] SETTINGS = { GEMINI, GOOGLE, HIDE_ICON, HIDE_FEED, AMOLED };

    // Only the clone's launcher alias can be changed. Never disable its target activity.
    private static ComponentName launcher(Context context) {
        if (!"com.google.android.googlequicksearchbox.morphe".equals(context.getPackageName())) return null;
        ComponentName alias = new ComponentName(context, "app.geminipatch.extension.GoogleLauncher");
        try {
            ActivityInfo info = context.getPackageManager().getActivityInfo(alias, PackageManager.MATCH_DISABLED_COMPONENTS);
            if ("com.google.android.apps.search.googleapp.activity.GoogleAppActivity".equals(info.targetActivity))
                return alias;
        } catch (PackageManager.NameNotFoundException | RuntimeException ignored) {}
        return null;
    }

    private static boolean iconHidden(Context context) {
        ComponentName alias = launcher(context);
        try {
            return alias != null && context.getPackageManager().getComponentEnabledSetting(alias)
                    == PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
        } catch (RuntimeException ignored) { return false; }
    }

    private static boolean setIconHidden(Context context, boolean hidden) {
        ComponentName alias = launcher(context);
        if (alias == null) return false;
        try {
            context.getPackageManager().setComponentEnabledSetting(alias,
                    hidden ? PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                            : PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP);
            return iconHidden(context) == hidden;
        } catch (RuntimeException unavailable) {
            Log.w("GeminiPatch", "Cannot change Google launcher visibility", unavailable);
            return false;
        }
    }
    private static volatile Context application;

    static Context application() {
        return application;
    }

    private GeminiHaptics() {}

    public static void addGooglePreference(Object screen, String names) {
        if (android.app.Application.getProcessName().endsWith(":googleapp")) {
            addPreferences(screen, names, false, GOOGLE_SETTINGS);
        }
    }

    public static void addPreference(Object screen, String names) {
        addPreferences(screen, names, false, SETTINGS);
    }

    /** Both settings builders consume AndroidX preferences, including the Compose list adapter. */
    public static void addListPreference(Object screen, String names) {
        addPreferences(screen, names, true, SETTINGS);
    }

    private static void addPreferences(Object screen, String names, boolean list, String[] settings) {
        if (screen == null) return;
        try {
            String[] member = names.split(",", -1);
            ClassLoader loader = screen.getClass().getClassLoader();
            Class<?> preference = loader.loadClass("androidx.preference.Preference");
            Class<?> group = loader.loadClass("androidx.preference.PreferenceGroup");
            Context context = (Context) readField(preference, "j").get(screen);
            Class<?> switchType = loader.loadClass("androidx.preference.SwitchPreferenceCompat");
            Constructor<?> constructor = switchType.getConstructor(Context.class, AttributeSet.class);
            Method find = group.getMethod(member[0], String.class);
            // These links identify Google's settings index, including when signed out.
            if (settings == GOOGLE_SETTINGS && (find.invoke(screen, "GENERAL_PAGE_LINK") == null
                    || find.invoke(screen, "ABOUT_PAGE_LINK") == null)) return;
            Method setKey = preference.getMethod(member[1], String.class);
            Method setTitle = preference.getMethod(member[2], CharSequence.class);
            Method setIcon = preference.getMethod(member[member.length - 1], Drawable.class);
            Field persistent = readField(preference, member[list ? 6 : 5]);
            Field listener = readField(preference, member[list ? 7 : 4]);
            Method checked = switchType.getMethod(member[list ? 8 : 6], boolean.class);
            Method add = group.getMethod(member[list ? 9 : 3], preference);
            boolean composeList = list && member[3].equals(screen.getClass().getName());
            Field keyField = composeList ? readField(preference, member[5]) : null;
            List<?> rows = composeList ? (List<?>) readField(screen.getClass(), member[4]).get(screen) : null;

            for (String key : settings) {
                if (DEVICE_VOICE.equals(key)) {
                    try {
                        Class.forName("app.geminipatch.extension.DeviceVoiceSearch", false, loader).getMethod("direct");
                    } catch (ReflectiveOperationException absent) {
                        continue;
                    }
                }
                if (HIDE_ICON.equals(key) && launcher(context) == null) continue;
                if (composeList ? containsKey(rows, keyField, key) : find.invoke(screen, key) != null) continue;
                Object toggle = constructor.newInstance(context, null);
                setKey.invoke(toggle, key);
                setTitle.invoke(toggle, title(context, key));
                setIcon.invoke(toggle, settingIcon(context, key));
                persistent.setBoolean(toggle, false);
                checked.invoke(toggle, isEnabled(context, key));
                listener.set(toggle, Proxy.newProxyInstance(loader, new Class<?>[] { listener.getType() },
                        new SaveSwitchValue(context, key)));
                add.invoke(screen, toggle);
            }
            if (settings == GOOGLE_SETTINGS) return;
            String apps = PatchedAppsSettings.KEY;
            if (PatchedApps.choices(context).isEmpty()
                    || (composeList ? containsKey(rows, keyField, apps) : find.invoke(screen, apps) != null)) return;
            Object row = PatchedAppsSettings.preference(preference, context);
            setKey.invoke(row, apps);
            setTitle.invoke(row, title(context, apps));
            setIcon.invoke(row, settingIcon(context, apps));
            persistent.setBoolean(row, false);
            add.invoke(screen, row);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.w("GeminiPatch", "Cannot add patch settings", e);
        }
    }

    private static boolean containsKey(List<?> rows, Field keyField, String key) throws IllegalAccessException {
        for (Object row : rows) {
            if (key.equals(keyField.get(row))) return true;
        }
        return false;
    }

    private static final class SaveSwitchValue implements InvocationHandler {
        private final Context context;
        private final String key;

        SaveSwitchValue(Context context, String key) {
            this.context = context;
            this.key = key;
        }

        @Override public Object invoke(Object proxy, Method method, Object[] args) {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "equals": return proxy == args[0];
                    case "hashCode": return System.identityHashCode(proxy);
                    default: return "Gemini vibration preference listener";
                }
            }
            if (args == null || args.length != 2 || !(args[1] instanceof Boolean)) return false;
            return saveEnabled(context, key, (Boolean) args[1]);
        }
    }

    /** Add a footer to the main Compose settings page. The original view retains its lifecycle. */
    public static View addComposePreference(View content, int titleResource) {
        if (content == null || content.getParent() != null) return content;
        Context context = content.getContext();
        String resourceName;
        try {
            resourceName = context.getResources().getResourceEntryName(titleResource);
        } catch (Resources.NotFoundException e) {
            return content;
        }
        if (!"assistant_ui_settings_settings".equals(resourceName)
                && !"assistant_ui_settings_title".equals(resourceName)) return content;

        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        ViewGroup.LayoutParams params = content.getLayoutParams();
        if (params != null) layout.setLayoutParams(params);
        layout.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        float density = context.getResources().getDisplayMetrics().density;
        int horizontalPadding = Math.round(16 * density);
        for (String key : SETTINGS) {
            if (HIDE_ICON.equals(key) && launcher(context) == null) continue;
            Switch toggle = new Switch(context);
            toggle.setText(title(context, key));
            toggle.setCompoundDrawablesRelativeWithIntrinsicBounds(settingIcon(context, key), null, null, null);
            toggle.setCompoundDrawablePadding(Math.round(12 * density));
            toggle.setChecked(isEnabled(context, key));
            toggle.setMinHeight(Math.round(48 * density));
            toggle.setPaddingRelative(horizontalPadding, 0, horizontalPadding, 0);
            ToggleBinding binding = new ToggleBinding(toggle, horizontalPadding, key);
            toggle.setOnCheckedChangeListener(binding);
            layout.setOnApplyWindowInsetsListener(binding);
            layout.addView(toggle, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        if (!PatchedApps.choices(context).isEmpty()) {
            // Above the switches: the last one keeps the padding for the navigation bar.
            TextView apps = new TextView(context);
            apps.setText(title(context, PatchedAppsSettings.KEY));
            apps.setCompoundDrawablesRelativeWithIntrinsicBounds(settingIcon(context, PatchedAppsSettings.KEY), null, null, null);
            apps.setCompoundDrawablePadding(Math.round(12 * density));
            apps.setGravity(android.view.Gravity.CENTER_VERTICAL);
            apps.setMinHeight(Math.round(48 * density));
            apps.setPaddingRelative(horizontalPadding, 0, horizontalPadding, 0);
            apps.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) { PatchedAppsSettings.show(view.getContext()); }
            });
            layout.addView(apps, 1, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        return layout;
    }

    private static Drawable settingIcon(Context context, String key) {
        Resources resources = context.getResources();
        int size = Math.round(24 * resources.getDisplayMetrics().density);
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        bitmap.setDensity(resources.getDisplayMetrics().densityDpi);

        TypedArray colors = context.obtainStyledAttributes(new int[] { android.R.attr.textColorSecondary });
        int color;
        try {
            color = colors.getColor(0, Color.GRAY);
        } finally {
            colors.recycle();
        }
        Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke.setColor(color);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(2);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);

        Canvas canvas = new Canvas(bitmap);
        canvas.scale(size / 24f, size / 24f);
        if (DEVICE_VOICE.equals(key)) {
            canvas.drawRoundRect(9, 2, 15, 14, 3, 3, stroke);
            canvas.drawArc(5, 4, 19, 18, 0, 180, false, stroke);
            canvas.drawLine(12, 18, 12, 22, stroke);
            return new BitmapDrawable(resources, bitmap);
        }
        if (isBlackKey(key)) {
            // Half-filled dark mode icon.
            canvas.drawCircle(12, 12, 9, stroke);
            Paint fill = new Paint(stroke);
            fill.setStyle(Paint.Style.FILL);
            canvas.drawArc(3, 3, 21, 21, 90, 180, true, fill);
            return new BitmapDrawable(resources, bitmap);
        }
        if (HIDE_FEED.equals(key)) {
            canvas.drawRoundRect(3, 4, 21, 20, 2, 2, stroke);
            canvas.drawLine(7, 9, 17, 9, stroke);
            canvas.drawLine(7, 14, 13, 14, stroke);
            return new BitmapDrawable(resources, bitmap);
        }
        if (HIDE_ICON.equals(key) || PatchedAppsSettings.KEY.equals(key)) {
            stroke.setStrokeWidth(1.8f);
            for (int left : new int[]{4, 14}) {
                for (int top : new int[]{4, 14})
                    canvas.drawRoundRect(left, top, left + 6, top + 6, 1.5f, 1.5f, stroke);
            }
            if (!HIDE_ICON.equals(key)) return new BitmapDrawable(resources, bitmap);
            Paint clear = new Paint(stroke);
            clear.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.CLEAR));
            clear.setStrokeWidth(5);
            canvas.drawLine(3, 3, 21, 21, clear);
            canvas.drawLine(3, 3, 21, 21, stroke);
            return new BitmapDrawable(resources, bitmap);
        }
        canvas.drawRoundRect(7, 3, 17, 21, 2, 2, stroke);

        // Phone outline and mirrored vibration lines from the design proposed in Issue #8.
        Path wave = new Path();
        wave.moveTo(2, 6);
        wave.lineTo(3.06051f, 7.11942f);
        wave.cubicTo(3.58133f, 7.66918f, 3.56352f, 8.53546f, 3.02055f, 9.06335f);
        wave.lineTo(3, 9.08333f);
        wave.cubicTo(2.45233f, 9.61579f, 2.45233f, 10.4953f, 3, 11.0278f);
        wave.cubicTo(3.54767f, 11.5602f, 3.54767f, 12.4398f, 3, 12.9722f);
        wave.cubicTo(2.45233f, 13.5047f, 2.45233f, 14.3842f, 3, 14.9167f);
        wave.lineTo(3.02055f, 14.9366f);
        wave.cubicTo(3.56351f, 15.4645f, 3.58132f, 16.3308f, 3.0605f, 16.8806f);
        wave.lineTo(2, 18);
        canvas.drawPath(wave, stroke);
        canvas.scale(-1, 1, 12, 12);
        canvas.drawPath(wave, stroke);
        return new BitmapDrawable(resources, bitmap);
    }

    private static final class ToggleBinding
            implements CompoundButton.OnCheckedChangeListener, View.OnApplyWindowInsetsListener {
        private final Switch toggle;
        private final int padding;
        private final String key;

        ToggleBinding(Switch toggle, int padding, String key) {
            this.toggle = toggle;
            this.padding = padding;
            this.key = key;
        }

        @Override public void onCheckedChanged(CompoundButton button, boolean enabled) {
            if (!saveEnabled(button.getContext(), key, enabled)) {
                toggle.setOnCheckedChangeListener(null);
                toggle.setChecked(isEnabled(button.getContext(), key));
                toggle.setOnCheckedChangeListener(this);
            }
        }

        @Override public WindowInsets onApplyWindowInsets(View layout, WindowInsets insets) {
            int bottom = insets.getStableInsetBottom();
            if (toggle.getPaddingBottom() != bottom) toggle.setPaddingRelative(padding, 0, padding, bottom);
            return insets;
        }
    }

    private static Field readField(Class<?> owner, String name) throws NoSuchFieldException {
        Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    public static boolean performFeedback(View view, int effect) {
        return isEnabled(view.getContext(), GEMINI) && view.performHapticFeedback(effect);
    }

    public static boolean performGoogleFeedback(View view, int effect) {
        return isEnabled(view.getContext(), GOOGLE) && view.performHapticFeedback(effect);
    }

    public static boolean performGoogleFeedback(View view, int effect, int flags) {
        return isEnabled(view.getContext(), GOOGLE) && view.performHapticFeedback(effect, flags);
    }

    public static void setApplicationContext(Context context) {
        application = context;
        if (context instanceof android.app.Application) BlackTheme.install((android.app.Application) context);
        // Called by the Application constructor before attachBaseContext. Wait until
        // binding finishes. Initialize once per install, never overwrite a user choice.
        new android.os.Handler(android.os.Looper.getMainLooper()).post(new Runnable() {
            @Override public void run() {
                try {
                    ComponentName alias = launcher(context);
                    if (alias != null && context.getPackageManager().getComponentEnabledSetting(alias)
                            == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT) {
                        setIconHidden(context, false);
                    }
                } catch (RuntimeException e) {
                    Log.w("GeminiPatch", "Cannot initialize Google launcher", e);
                }
                PatchedApps.start(context);
            }
        });
    }

    public static void performVibration(Vibrator vibrator, VibrationEffect effect) {
        if (isVibrationEnabled(GEMINI)) vibrator.vibrate(effect);
    }

    public static void performGoogleVibration(Vibrator vibrator, VibrationEffect effect) {
        if (isVibrationEnabled(GOOGLE)) vibrator.vibrate(effect);
    }

    public static void performGoogleVibration(Vibrator vibrator, long duration) {
        if (isVibrationEnabled(GOOGLE)) vibrator.vibrate(duration);
    }

    private static boolean isVibrationEnabled(String key) {
        Context context = application;
        return context == null || isEnabled(context, key);
    }

    private static boolean isBlackKey(String key) {
        return AMOLED.equals(key) || GOOGLE_AMOLED.equals(key);
    }

    static boolean blackEnabled(Context context, boolean gemini) {
        return isEnabled(context, gemini ? AMOLED : GOOGLE_AMOLED);
    }

    static boolean hideFeed(Context context) {
        return isEnabled(context, HIDE_FEED);
    }

    static boolean isEnabled(Context context, String key) {
        if (HIDE_ICON.equals(key)) return iconHidden(context);
        try (FileInputStream input = context.openFileInput(key + ".state")) {
            int state = input.read();
            if (state == 0 || state == 1) return state == 1;
        } catch (FileNotFoundException ignored) {
            // Preserve the user's setting from builds that used SharedPreferences alone.
        } catch (IOException e) {
            Log.w("GeminiPatch", "Cannot read the setting", e);
        }
        return preferences(context).getBoolean(key, !key.startsWith(PatchedApps.KEY) && !HIDE_FEED.equals(key) && !isBlackKey(key) && !DEVICE_VOICE.equals(key));
    }

    static boolean saveEnabled(Context context, String key, boolean enabled) {
        if (HIDE_ICON.equals(key)) return setIconHidden(context, enabled);
        File temporary = null;
        try {
            File destination = context.getFileStreamPath(key + ".state");
            temporary = File.createTempFile("gemini-haptics-", ".tmp", destination.getParentFile());
            try (FileOutputStream output = new FileOutputStream(temporary)) {
                output.write(enabled ? 1 : 0);
                output.getFD().sync();
            }
            // Other processes only open the final path, so they never cache or read a partial value.
            Os.rename(temporary.getAbsolutePath(), destination.getAbsolutePath());
            preferences(context).edit().putBoolean(key, enabled).apply();
            if (isBlackKey(key)) BlackTheme.changed();
            return true;
        } catch (IOException | ErrnoException e) {
            Log.w("GeminiPatch", "Cannot save the setting", e);
            return false;
        } finally {
            if (temporary != null) temporary.delete();
        }
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(context.getPackageName() + "_preferences", Context.MODE_PRIVATE);
    }

    private static String title(Context context, String key) {
        if (DEVICE_VOICE.equals(key)) {
            return "ja".equals(context.getResources().getConfiguration().getLocales().get(0).getLanguage())
                    ? "検索バーで端末の音声入力を使う" : "Use device voice input in the search bar";
        }
        if (GOOGLE_AMOLED.equals(key)) return new HapticText(context).amoledShort;
        if (AMOLED.equals(key)) return new HapticText(context).amoled;
        if (HIDE_FEED.equals(key)) return new HapticText(context).hideFeed;
        if (HIDE_ICON.equals(key)) {
            String title = new HapticText(context).hideIcon;
            CharSequence name = context.getApplicationInfo().loadLabel(context.getPackageManager());
            if (name == null || "Google (Morphe)".contentEquals(name)) return title;
            return title.replace(" (Morphe)", "").replace("（Morphe）", "").replace("Google", name);
        }
        if (PatchedAppsSettings.KEY.equals(key)) return new HapticText(context).apps;
        boolean google = GOOGLE.equals(key);
        String language = context.getResources().getConfiguration().getLocales().get(0).getLanguage();
        if ("ja".equals(language)) return google ? "Googleアプリの振動" : "Geminiの振動";
        if ("en".equals(language)) return google ? "Google app vibration" : "Gemini vibration";
        return (google ? "Google · " : "Gemini · ") + new HapticText(context).vibration;
    }
}
