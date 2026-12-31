package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Point;
import android.hardware.display.DisplayManager;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

import app.morphe.extension.shared.Utils;

/**
 * App-only display density, chosen in Maps' Settings (row "UI density").
 * <p>
 * The AAOS layout expects windows of 930 dp or more. In split screen on the DiLink 3 head unit
 * (240 dpi) Maps gets 635 dp. A lower density for this app only makes its UI smaller and its
 * windows wider in dp, without changing other apps or the system.
 * <p>
 * The choice is stored in this app's preferences and read when the Application and each activity
 * attach their base context, so a new choice applies after the app restarts. Without a choice, 200
 * dpi applies only on the screen it was chosen on (1920x1080 at 240 dpi, the Dolphin's); other
 * screens keep the system density until the user picks one (from 0.1.1).
 * <p>
 * From 0.3.1 the choice is a number set with - and +, in steps of 5 dpi counted from the system's density (before: the
 * system's, 200, 180 or 160).
 * <p>
 * On another display, such as a launcher's virtual display (from 0.1.8): a density the display's owner set (any
 * other than the system's) is kept, so a launcher's density setting works; a display left at the system density gets
 * the chosen density, as the main display does. The language applies on every display. A move between displays of
 * different densities recreates the activity, so the rule follows the new display.
 */
@SuppressWarnings("unused")
public final class UiDensityPatch {
    private static final String TAG = "MorpheUiDensity";
    private static final String PREFERENCES = "morphe_ui_density";
    private static final String KEY_DENSITY_DPI = "density_dpi";
    /** Chosen on the Dolphin after trying 160 and 180; the default on that screen only. */
    private static final int DEFAULT_DENSITY_DPI = 200;
    /** The Dolphin's screen, in either orientation, at its system density. */
    private static final int TESTED_LONG_PX = 1920, TESTED_SHORT_PX = 1080, TESTED_SYSTEM_DPI = 240;
    private static volatile int defaultDpi = -1;
    /** One tap on - or +. */
    static final int STEP_DPI = 5;
    /** The smallest choice until 0.3.0, still the smallest at 240 dpi; and how far above the system's a choice may go. */
    private static final int SMALLEST_DPI = 160, ABOVE_SYSTEM_DPI = 40;
    /** The choices until 0.3.0: a stored one stays valid on every screen. */
    private static final int[] EARLIER_CHOICES = {200, 180, 160};
    /** While - or + is held down. */
    private static final int REPEAT_MS = 120;
    /** The dialog's line of text, about the size of Maps' turn card text. */
    private static final int SAMPLE_SP = 22;
    private static boolean logged;
    /** The display of the last activity wrapped, for a log line when it changes; -1 before the first. */
    private static int lastDisplayId = -1;

    private UiDensityPatch() {
    }

    /** The stored choice, the default when nothing is stored, 0 for the system density. */
    static int getTargetDensityDpi(Context context) {
        try {
            SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
            if (!preferences.contains(KEY_DENSITY_DPI)) return defaultDensityDpi(context);
            int value = preferences.getInt(KEY_DENSITY_DPI, DEFAULT_DENSITY_DPI);
            if (value >= 0) return kept(value, systemDpi());
            ReportLog.w(TAG, "Ignoring unknown stored density " + value);
        } catch (RuntimeException exception) {
            ReportLog.w(TAG, "Could not read the UI density choice", exception);
        }
        return defaultDensityDpi(context);
    }

    private static int systemDpi() {
        return Resources.getSystem().getConfiguration().densityDpi;
    }

    /** The smallest choice: 160 dpi or two thirds of the system's, the lower one, on a whole step from the system's. */
    static int minDpi(int systemDpi) {
        return systemDpi - (systemDpi - Math.min(SMALLEST_DPI, systemDpi * 2 / 3)) / STEP_DPI * STEP_DPI;
    }

    static int maxDpi(int systemDpi) {
        return systemDpi + ABOVE_SYSTEM_DPI;
    }

    /**
     * A stored choice as used: 0 (the system's) and the choices until 0.3.0 as they are; another one within the range,
     * which moves when the system's density changes.
     */
    static int kept(int densityDpi, int systemDpi) {
        if (densityDpi == 0) return 0;
        for (int choice : EARLIER_CHOICES) {
            if (choice == densityDpi) return densityDpi;
        }
        return Math.max(minDpi(systemDpi), Math.min(maxDpi(systemDpi), densityDpi));
    }

    /**
     * The next density up or down: the steps count from the system's, so a choice between two of them (200 on a 213 dpi
     * screen) moves to the nearest one that way. Unchanged at the end of the range.
     */
    static int stepped(int densityDpi, boolean up, int systemDpi) {
        int min = minDpi(systemDpi), max = maxDpi(systemDpi);
        if (up ? densityDpi >= max : densityDpi <= min) return densityDpi;
        int offset = densityDpi - systemDpi;
        int steps = up ? Math.floorDiv(offset, STEP_DPI) + 1 : -Math.floorDiv(-offset, STEP_DPI) - 1;
        return Math.max(min, Math.min(max, systemDpi + steps * STEP_DPI));
    }

    /** Without a stored choice: 200 on the tested screen, else 0 (the system density). */
    static int defaultDensityDpi(Context context) {
        int value = defaultDpi;
        if (value >= 0) return value;
        int system = Resources.getSystem().getConfiguration().densityDpi;
        Point size = new Point();
        try {
            DisplayManager displays = (DisplayManager) context.getSystemService(Context.DISPLAY_SERVICE);
            Display display = displays == null ? null : displays.getDisplay(Display.DEFAULT_DISPLAY);
            if (display != null) display.getRealSize(size);
        } catch (RuntimeException exception) {
            ReportLog.w(TAG, "Could not read the screen size", exception);
        }
        value = testedScreen(size.x, size.y, system) ? DEFAULT_DENSITY_DPI : 0;
        defaultDpi = value;
        ReportLog.i(TAG, "Default UI density " + (value > 0 ? value + " dpi" : "system") + " (screen " + size.x + "x"
                + size.y + " at " + system + " dpi" + (value > 0 ? ", the tested screen)" : ", not the tested 1920x1080 at 240 dpi)"));
        return value;
    }

    static boolean testedScreen(int width, int height, int systemDpi) {
        return Math.max(width, height) == TESTED_LONG_PX && Math.min(width, height) == TESTED_SHORT_PX
                && systemDpi == TESTED_SYSTEM_DPI;
    }

    /** For the problem report: the stored choice, 0 for the system density, null when nothing is stored. */
    static Integer storedDensityDpi(Context context) {
        try {
            SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
            return preferences.contains(KEY_DENSITY_DPI) ? preferences.getInt(KEY_DENSITY_DPI, DEFAULT_DENSITY_DPI) : null;
        } catch (RuntimeException exception) {
            return null;
        }
    }

    /**
     * Injection point: attachBaseContext of the Application; {@link #wrapActivity} for the activities.
     * <p>
     * The override sets densityDpi and, with a language chosen ({@link AppLanguage}), the locale. The
     * framework keeps such a delta when it updates the configuration (MapsActivity handles screen-size
     * changes, such as entering split screen, without being recreated). Screen sizes in dp are left to the
     * system, so they stay current.
     */
    public static Context wrap(Context base) {
        return wrap(base, true);
    }

    // [density] false: the language only (an activity on another display).
    private static Context wrap(Context base, boolean density) {
        if (base == null) return null;
        int target = density && SafeMode.on(base, SafeMode.UI_DENSITY) ? getTargetDensityDpi(base) : 0;
        // The chosen language rides in the same override; null keeps the system's.
        Locale locale = AppLanguage.locale(base);
        if (target <= 0 && locale == null) return base;
        try {
            int system = base.getResources().getConfiguration().densityDpi;
            boolean change = target > 0 && system != target;
            if (!change && locale == null) return base;
            Configuration override = new Configuration();
            if (change) override.densityDpi = target;
            if (locale != null) override.setLocale(locale);
            Context wrapped = base.createConfigurationContext(override);
            if (change && !logged) {
                logged = true;
                ReportLog.i(TAG, "UI density " + target + " dpi (system " + system + " dpi)");
            }
            return wrapped;
        } catch (RuntimeException exception) {
            ReportLog.w(TAG, "Could not apply UI density " + target + (locale == null ? "" : " and language " + locale), exception);
            return base;
        }
    }

    /**
     * Injection point: attachBaseContext of AppCompatActivity, the first in MapsActivity's hierarchy.
     * <p>
     * As {@link #wrap}, but the activity keeps its own context as its base and takes only the resources, assets
     * and theme of the configuration context. A display change reaches the activity's context through that base
     * (Activity.dispatchMovedToDisplay, ContextWrapper.updateDisplay), and the activity's window manager uses that
     * context's display. With the configuration context as the base, it kept the old display: a tooltip added after
     * Maps moved from a hosted display to the default one, and the hosted display went away, failed with
     * InvalidDisplayException (seen in a problem report).
     */
    public static Context wrapActivity(Context base) {
        Context configured = wrap(base, base == null || densityApplies(base));
        if (configured == base || configured == null) return configured;
        return new ConfiguredContext(base, configured);
    }

    /**
     * Whether the chosen density applies on a display: always on the main display; on another only while it is at the
     * system density, since another density was set by the display's owner (a launcher's setting).
     */
    static boolean appliesOn(int displayId, int displayDpi, int systemDpi) {
        return displayId == Display.DEFAULT_DISPLAY || displayDpi == systemDpi;
    }

    /**
     * {@link #appliesOn} for an activity's base context, before its window exists; true when unknown. Logs when the
     * display differs from the last activity's.
     */
    private static boolean densityApplies(Context base) {
        try {
            Display display = ApiCompat.getDisplay(base);
            int id = display != null ? display.getDisplayId() : Display.DEFAULT_DISPLAY;
            int dpi = base.getResources().getConfiguration().densityDpi;
            int system = Resources.getSystem().getConfiguration().densityDpi;
            boolean applies = appliesOn(id, dpi, system);
            if (id != lastDisplayId) {
                boolean first = lastDisplayId < 0;
                lastDisplayId = id;
                if (id != Display.DEFAULT_DISPLAY) {
                    ReportLog.i(TAG, "Display " + id + " at " + dpi + " dpi: " + (applies
                            ? "the system density, UI density applies"
                            : "set by its owner (system " + system + " dpi), kept"));
                } else if (!first) {
                    ReportLog.i(TAG, "Main display again: UI density applies");
                }
            }
            return applies;
        } catch (RuntimeException error) {
            ReportLog.w(TAG, "Could not read the activity's display, UI density applies", error);
            return true;
        }
    }

    /** The density of [context]'s display when UI density does not apply there (another display, set by its owner), else 0. */
    private static int ownerDensity(Context context) {
        try {
            Display display = ApiCompat.getDisplay(context);
            if (display == null) return 0;
            android.util.DisplayMetrics metrics = new android.util.DisplayMetrics();
            display.getMetrics(metrics);
            int system = Resources.getSystem().getConfiguration().densityDpi;
            return appliesOn(display.getDisplayId(), metrics.densityDpi, system) ? 0 : metrics.densityDpi;
        } catch (RuntimeException error) {
            return 0;
        }
    }

    /** The activity's own context with the resources of a configuration context. */
    private static final class ConfiguredContext extends ContextWrapper {
        private final Context configured;

        ConfiguredContext(Context base, Context configured) {
            super(base);
            this.configured = configured;
        }

        @Override
        public Resources getResources() {
            return configured.getResources();
        }

        @Override
        public AssetManager getAssets() {
            return configured.getAssets();
        }

        @Override
        public Resources.Theme getTheme() {
            return configured.getTheme();
        }
    }

    // Settings row. The patch adds it to Maps' Settings list, before About & help.

    /** Injection point: the row title. */
    public static String getSettingsTitle(Context context) {
        return language(context).choose("Display size", "ขนาดการแสดงผล", "Tamaño de pantalla");
    }

    /** Injection point: the row subtitle, the current choice. */
    public static String getSettingsSummary(Context context) {
        AppLanguage.Language language = language(context);
        if (!SafeMode.on(context, SafeMode.UI_DENSITY)) {
            return language.choose("System size for now (back on in ", "ใช้ขนาดของระบบชั่วคราว (เปิดคืนใน ", "Tamaño del sistema por ahora (se reactiva en ")
                    + ReportPatch.reportPlace(context, language) + ")";
        }
        String label = describedLabel(context, getTargetDensityDpi(context));
        // Settings shown on a display whose owner set its density (a launcher's): the choice does not apply there.
        int other = ownerDensity(context);
        if (other <= 0) return label;
        return label + language.choose(" · this screen uses its own " + other + " dpi",
                " · จอนี้ใช้ " + other + " dpi ของจอเอง",
                " · esta pantalla usa sus propios " + other + " dpi");
    }

    /**
     * Injection point: the row's click action. The container view of the Settings screen, if the
     * patch found one, gives the activity when the given context is not one.
     */
    public static Runnable getSettingsAction(Context context, View container) {
        return () -> showChooser(context, container);
    }

    private static void showChooser(Context context, View container) {
        Activity activity = findActivity(context);
        if (activity == null && container != null) activity = findActivity(container.getContext());
        if (activity == null || activity.isFinishing()) {
            ReportLog.w(TAG, "No activity for the UI density chooser: " + context);
            return;
        }
        new Chooser(activity).show();
    }

    /** The current choice for the Settings row, against the system's density as in the dialog. */
    private static String describedLabel(Context context, int densityDpi) {
        AppLanguage.Language language = language(context);
        int system = systemDpi(), dpi = densityDpi > 0 ? densityDpi : system;
        String label = dpi == system ? language.choose("System (", "ตามระบบ (", "Sistema (") + system + " dpi)" : dpi + " dpi";
        if (dpi == defaultDpi(context, system)) return label + language.choose(" · default", " · ค่าเริ่มต้น", " · predeterminado");
        if (dpi == system) return label;
        return label + " · " + (dpi < system
                ? language.choose("smaller than the system by ", "เล็กกว่าระบบ ", "menor que el sistema en ") + (system - dpi)
                : language.choose("larger than the system by ", "ใหญ่กว่าระบบ ", "mayor que el sistema en ") + (dpi - system));
    }

    /** The density in use without a stored choice. */
    private static int defaultDpi(Context context, int systemDpi) {
        int value = defaultDensityDpi(context);
        return value > 0 ? value : systemDpi;
    }

    /**
     * The dialog: - and + around the density, what it is against the system's, and a line of text at its size. Nothing is
     * stored until Restart: the density is applied when contexts are created, so the app restarts to use a new one.
     * While the switch in the report screen is off, this process keeps the system's density whatever is stored: the
     * choice is saved for later, without a restart.
     */
    private static final class Chooser {
        private final Activity activity;
        private final AppLanguage.Language language;
        private final boolean on;
        private final int system, standard, current;
        private final M3.Dialog dialog;
        private final TextView value, hint, sample, cards;
        private final Button smaller, larger;
        private int chosen;

        Chooser(Activity activity) {
            this.activity = activity;
            language = language(activity);
            on = SafeMode.on(activity, SafeMode.UI_DENSITY);
            system = systemDpi();
            standard = defaultDpi(activity, system);
            int target = getTargetDensityDpi(activity);
            current = target > 0 ? target : system;
            chosen = current;

            M3.Builder builder = new M3.Builder(activity).setTitle(getSettingsTitle(activity));
            Context themed = builder.getContext();
            M3.Colors colors = builder.colors();

            value = M3.text(themed, 28, colors.onSurface, true);
            value.setGravity(Gravity.CENTER);
            value.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            smaller = stepButton(themed, colors, false);
            larger = stepButton(themed, colors, true);
            LinearLayout row = new LinearLayout(themed);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.addView(smaller);
            row.addView(value, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            row.addView(larger);

            hint = M3.text(themed, 14, colors.onSurfaceVariant, false);
            hint.setGravity(Gravity.CENTER);
            hint.setPadding(0, M3.px(themed, 4), 0, M3.px(themed, 16));

            // One line in a box with room for the largest text, so the buttons stay where they are.
            sample = M3.text(themed, SAMPLE_SP, colors.onSurface, false);
            sample.setText(language.choose("In 300 m, turn right", "อีก 300 ม. เลี้ยวขวา", "En 300 m, gira a la derecha"));
            sample.setGravity(Gravity.CENTER);
            sample.setSingleLine(true);
            sample.setPadding(M3.px(themed, 16), 0, M3.px(themed, 16), 0);
            sample.setHeight(Math.round(sampleSize(maxDpi(system)) * 2));
            M3.card(sample, colors);

            TextView after = M3.text(themed, 14, colors.onSurfaceVariant, false);
            after.setText(on ? language.choose("Maps restarts to use this size. Active navigation stops.",
                    "Maps จะเริ่มใหม่เพื่อใช้ขนาดนี้ การนำทางที่กำลังทำงานจะหยุด",
                    "Maps se reiniciará para usar este tamaño. La navegación activa se detendrá.")
                    : language.choose("Display size is off now. This size is used once it is switched on again in "
                    + ReportPatch.reportPlace(activity, language) + ".",
                    "ตอนนี้ขนาดการแสดงผลปิดอยู่ จะใช้ขนาดนี้เมื่อเปิดอีกครั้งใน " + ReportPatch.reportPlace(activity, language),
                    "Tamaño de pantalla está desactivado ahora. Este tamaño se usará cuando se vuelva a activar en "
                    + ReportPatch.reportPlace(activity, language) + "."));
            after.setLineSpacing(0, 1.2f);
            after.setPadding(0, M3.px(themed, 12), 0, 0);

            // Keeps its place while hidden, for the same reason.
            cards = M3.text(themed, 14, colors.onSurface, false);
            cards.setText(language.choose("At this size cards may not fit in split screen.",
                    "ขนาดนี้การ์ดอาจล้นเมื่อแบ่งจอ", "Con este tamaño las tarjetas pueden no caber en pantalla dividida."));
            cards.setPadding(0, M3.px(themed, 4), 0, 0);

            LinearLayout content = new LinearLayout(themed);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(M3.px(themed, 24), 0, M3.px(themed, 24), 0);
            for (View view : new View[]{row, hint, sample, after, cards}) {
                content.addView(view, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));
            }
            dialog = builder.setView(content)
                    .setPositiveButton(on ? language.choose("Restart", "เริ่มใหม่", "Reiniciar") : language.choose("Save", "บันทึก", "Guardar"), (shown, which) -> save())
                    .setNegativeButton(language.choose("Cancel", "ยกเลิก", "Cancelar"), null)
                    .setNeutralButton(language.choose("System size", "ตามระบบ", "Tamaño del sistema"), null)
                    .create();
            // In place of the dialog's own listener, which closes it.
            dialog.getButton(M3.Dialog.BUTTON_NEUTRAL).setOnClickListener(view -> choose(system));
            choose(current);
        }

        void show() {
            dialog.show();
        }

        // A tap moves one step; held down, it goes on until released or at the end of the range.
        private Button stepButton(Context themed, M3.Colors colors, boolean up) {
            Button button = M3.button(themed, colors, up ? "+" : "−", M3.OUTLINED);
            button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
            button.setMinWidth(M3.px(themed, 88));
            button.setMinHeight(M3.px(themed, 56));
            button.setContentDescription(up ? language.choose("Larger", "ใหญ่ขึ้น", "Más grande") : language.choose("Smaller", "เล็กลง", "Más pequeño"));
            button.setOnClickListener(view -> choose(stepped(chosen, up, system)));
            Runnable repeat = new Runnable() {
                @Override
                public void run() {
                    if (!button.isPressed() || !button.isEnabled() || !button.isAttachedToWindow()) return;
                    choose(stepped(chosen, up, system));
                    button.postDelayed(this, REPEAT_MS);
                }
            };
            button.setOnLongClickListener(view -> {
                // The first step here, so an accessibility service's long click (not pressed) moves one step too.
                choose(stepped(chosen, up, system));
                button.postDelayed(repeat, REPEAT_MS);
                return true;
            });
            return button;
        }

        private void choose(int densityDpi) {
            chosen = densityDpi;
            value.setText(densityDpi + " dpi");
            String text = densityDpi == system ? language.choose("Same as the system", "เท่ากับระบบ", "Igual que el sistema")
                    : language.choose("System ", "ระบบ ", "Sistema ") + system + " dpi · " + (densityDpi < system
                    ? language.choose("smaller by ", "เล็กลง ", "menor en ") + (system - densityDpi)
                    : language.choose("larger by ", "ใหญ่ขึ้น ", "mayor en ") + (densityDpi - system));
            hint.setText(densityDpi == standard ? text + language.choose(" · default", " · ค่าเริ่มต้น", " · predeterminado") : text);
            sample.setTextSize(TypedValue.COMPLEX_UNIT_PX, sampleSize(densityDpi));
            // Above the default: 200 on the tested screen, the system's on the others.
            cards.setVisibility(densityDpi > standard ? View.VISIBLE : View.INVISIBLE);
            smaller.setEnabled(stepped(densityDpi, false, system) != densityDpi);
            larger.setEnabled(stepped(densityDpi, true, system) != densityDpi);
            dialog.getButton(M3.Dialog.BUTTON_NEUTRAL).setEnabled(densityDpi != system);
            dialog.getButton(M3.Dialog.BUTTON_POSITIVE).setEnabled(densityDpi != current);
        }

        // SAMPLE_SP in pixels at [densityDpi], whatever density this dialog is shown at.
        private float sampleSize(int densityDpi) {
            return SAMPLE_SP * densityDpi / 160f * activity.getResources().getConfiguration().fontScale;
        }

        private void save() {
            int stored = chosen == system ? 0 : chosen;
            // commit, not apply: the process exits right after.
            boolean saved = activity.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
                    .edit().putInt(KEY_DENSITY_DPI, stored).commit();
            ReportLog.i(TAG, "UI density set to " + stored + " (system " + system + ", saved " + saved + ")"
                    + (on ? ", restarting" : " while switched off, no restart"));
            if (on) Utils.restartApp(activity);
            else ReportBuilder.saveSnapshot(activity.getApplicationContext(), true);
        }
    }

    /** The language for the extension's own texts: the language chosen in Settings, else the context's. */
    public static AppLanguage.Language language(Context context) {
        AppLanguage.Language chosen = AppLanguage.language(context);
        if (chosen != null) return chosen;
        try {
            String tag = context.getResources().getConfiguration().getLocales().get(0).getLanguage();
            if ("th".equals(tag)) return AppLanguage.Language.THAI;
            if ("es".equals(tag)) return AppLanguage.Language.SPANISH;
        } catch (RuntimeException exception) {
            // English below.
        }
        return AppLanguage.Language.ENGLISH;
    }

    /** Whether the extension's own texts are Thai. */
    public static boolean isThai(Context context) {
        return language(context) == AppLanguage.Language.THAI;
    }

    static Activity findActivity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}
