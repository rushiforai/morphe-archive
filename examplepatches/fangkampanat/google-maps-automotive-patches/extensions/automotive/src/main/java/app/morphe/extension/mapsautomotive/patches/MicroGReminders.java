package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

/**
 * The "Morphe MicroG needs a setting" reminder when Maps starts (MicroG not on the battery whitelist), on by
 * default. Where Maps cannot run the whitelist command (a BYD whose ADB cannot be reached, other cars) the
 * reminder has "Don't show again"; this Settings row turns it on or off. The "not running in the background"
 * reminder is not affected: without MicroG-RE running, Maps has no account or location.
 */
public final class MicroGReminders {
    private static final String TAG = "MorpheGmsCore";
    private static final String PREFS = "morphe_microg_reminders", WHITELIST = "whitelist";

    private MicroGReminders() {
    }

    /** Whether the battery whitelist reminder shows when Maps starts (default true). */
    public static boolean whitelistReminder(Context context) {
        try {
            return prefs(context).getBoolean(WHITELIST, true);
        } catch (Throwable error) {
            return true;
        }
    }

    /** Turns the battery whitelist reminder on or off; [source] names where, for the log. */
    public static void setWhitelistReminder(Context context, boolean on, String source) {
        try {
            prefs(context).edit().putBoolean(WHITELIST, on).apply();
            ReportLog.i(TAG, "MicroG-RE whitelist reminder " + (on ? "on" : "off") + " from " + source);
        } catch (Throwable error) {
            ReportLog.w(TAG, "MicroG-RE whitelist reminder not saved", error);
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Another MicroG was installed (MicroG.dropOldState): "Don't show again" was about the one before. */
    static void reset(Context base) {
        SharedPreferences prefs = prefs(base);
        if (prefs.contains(WHITELIST)) prefs.edit().remove(WHITELIST).apply();
    }

    /** For the problem report: whether the battery whitelist reminder is on. */
    static boolean report(Context context) {
        return whitelistReminder(context);
    }

    /** Injection point: the row title. */
    public static String getSettingsTitle(Context context) {
        return UiDensityPatch.language(context).choose("Morphe MicroG reminder", "เตือนตั้งค่า Morphe MicroG",
                "Recordatorio de Morphe MicroG");
    }

    /** Injection point: the row subtitle, the state. */
    public static String getSettingsSummary(Context context) {
        return summary(UiDensityPatch.language(context), whitelistReminder(context));
    }

    // Both texts are this row's alone: the row's subtitle is found by its text among all rows (another row's "Off").
    private static String summary(AppLanguage.Language language, boolean on) {
        return on ? language.choose("Shown when Maps starts", "เตือนตอนเปิด Maps", "Se muestra al abrir Maps")
                : language.choose("Not shown when Maps starts", "ไม่เตือนตอนเปิด Maps", "No se muestra al abrir Maps");
    }

    /** Injection point: the row's click action. */
    public static Runnable getSettingsAction(Context context, View container) {
        return () -> show(context, container);
    }

    private static void show(Context context, View container) {
        Activity activity = UiDensityPatch.findActivity(context);
        if (activity == null && container != null) activity = UiDensityPatch.findActivity(container.getContext());
        if (activity == null || activity.isFinishing()) {
            ReportLog.w(TAG, "No activity for the MicroG-RE reminder setting: " + context);
            return;
        }
        Activity host = activity;
        AppLanguage.Language language = UiDensityPatch.language(host);
        boolean before = whitelistReminder(host);
        String[] labels = {
                language.choose("Show (default) · when Morphe MicroG is not on the battery whitelist",
                        "เตือน (ค่าเริ่มต้น) · เมื่อ Morphe MicroG ไม่อยู่ใน whitelist แบต",
                        "Mostrar (predeterminado) · cuando Morphe MicroG no está en la lista blanca de batería"),
                language.choose("Don't show", "ไม่เตือน", "No mostrar"),
        };
        new M3.Builder(host)
                .setTitle(getSettingsTitle(host))
                .setSingleChoiceItems(labels, before ? 0 : 1, (dialog, which) -> {
                    dialog.dismiss();
                    boolean after = which == 0;
                    if (after == before) return;
                    setWhitelistReminder(host, after, "Settings");
                    // Maps builds the row once per visit: its subtitle is changed in place.
                    TextView row = findText(container != null ? container : host.getWindow().getDecorView(),
                            summary(language, before));
                    if (row != null) row.setText(summary(language, after));
                })
                .setNegativeButton(language.choose("Cancel", "ยกเลิก", "Cancelar"), null)
                .show();
    }

    /** The first TextView under [view] showing exactly [text]. */
    private static TextView findText(View view, String text) {
        if (view instanceof TextView) {
            CharSequence shown = ((TextView) view).getText();
            return shown != null && text.contentEquals(shown) ? (TextView) view : null;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                TextView found = findText(group.getChildAt(index), text);
                if (found != null) return found;
            }
        }
        return null;
    }
}
