package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * The "Position and arrow" row in Maps' Settings: one switch per included patch among Smooth arrow, Tunnel arrow,
 * Tunnel rhythm, Position priority and Location in the background (each the owner's choice, on by default). A
 * feature that safe mode or its report-screen switch turns off shows that and does not switch.
 */
@SuppressWarnings("unused")
public final class PositionArrow {
    static final String TAG = "MorphePositionArrow";
    private static final int ANDROID_10 = 29;
    /** In the dialog's order. */
    private static final String[] FEATURES = {SafeMode.SMOOTH_ARROW, SafeMode.TUNNEL_ARROW, SafeMode.TUNNEL_RHYTHM,
            SafeMode.PIPELINE_PRIORITY, SafeMode.LOCATION_KEEPER};

    private PositionArrow() {
    }

    private static List<String> included() {
        List<String> features = new ArrayList<>();
        for (String feature : FEATURES) if (SafeMode.included(feature)) features.add(feature);
        return features;
    }

    static boolean chosen(Context context, String feature) {
        switch (feature) {
            case SafeMode.SMOOTH_ARROW: return SmoothArrow.chosen(context);
            case SafeMode.TUNNEL_ARROW: return TunnelArrow.chosen(context);
            case SafeMode.TUNNEL_RHYTHM: return TunnelRhythm.chosen(context);
            case SafeMode.PIPELINE_PRIORITY: return PipelinePriority.chosen(context);
            default: return LocationKeeper.chosen(context);
        }
    }

    private static void setChosen(Context context, String feature, boolean on) {
        switch (feature) {
            case SafeMode.SMOOTH_ARROW: SmoothArrow.setChosen(context, on); break;
            case SafeMode.TUNNEL_ARROW: TunnelArrow.setChosen(context, on); break;
            case SafeMode.TUNNEL_RHYTHM: TunnelRhythm.setChosen(context, on); break;
            case SafeMode.PIPELINE_PRIORITY: PipelinePriority.setChosen(context, on); break;
            default: LocationKeeper.setChosen(context, on); break;
        }
    }

    /** Why [feature] cannot switch here, or null. */
    private static String unavailable(Context context, String feature, AppLanguage.Language language) {
        if (!SafeMode.on(context, feature)) {
            return language.choose("Off for now (back on in ", "ปิดชั่วคราว (เปิดคืนใน ", "Desactivado por ahora (se reactiva en ")
                    + ReportPatch.reportPlace(context, language) + ")";
        }
        if (SafeMode.LOCATION_KEEPER.equals(feature) && Build.VERSION.SDK_INT != ANDROID_10) {
            return language.choose("Android 10 only", "ใช้ได้เฉพาะ Android 10", "Solo Android 10");
        }
        return null;
    }

    private static String title(String feature, AppLanguage.Language language) {
        switch (feature) {
            case SafeMode.SMOOTH_ARROW: return language.choose("Smooth arrow", "ลูกศรไม่กระตุกถอยหลัง", "Flecha suave");
            case SafeMode.TUNNEL_ARROW: return language.choose("Normal arrow in tunnels", "ลูกศรปกติในอุโมงค์", "Flecha normal en túneles");
            case SafeMode.TUNNEL_RHYTHM: return language.choose("A position every second in tunnels", "ตำแหน่งทุกวินาทีในอุโมงค์",
                    "Una posición por segundo en túneles");
            case SafeMode.PIPELINE_PRIORITY: return language.choose("Position first on a busy head unit", "ให้ตำแหน่งได้ CPU ก่อน",
                    "Posición primero en una unidad ocupada");
            default: return language.choose("Location while another app covers Maps", "ตำแหน่งเมื่อแอปอื่นบัง Maps",
                    "Ubicación mientras otra app cubre Maps");
        }
    }

    private static String explanation(String feature, AppLanguage.Language language) {
        switch (feature) {
            case SafeMode.SMOOTH_ARROW:
                return language.choose("The arrow follows the car without jumping back while driving or stopping",
                        "ลูกศรวิ่งตามรถ ไม่เด้งถอยหลังตอนขับหรือตอนหยุด",
                        "La flecha sigue al coche sin retroceder al conducir o detenerse");
            case SafeMode.TUNNEL_ARROW:
                return language.choose("While Maps gets the car's speed: no grey arrow or GPS search, for up to 3 minutes",
                        "เมื่อ Maps ได้ความเร็วจากรถ ลูกศรไม่เป็นสีเทาและไม่ขึ้นค้นหา GPS นานสูงสุด 3 นาที",
                        "Mientras Maps obtiene la velocidad del coche: sin flecha gris ni búsqueda de GPS, hasta 3 minutos");
            case SafeMode.TUNNEL_RHYTHM:
                return language.choose("Without GPS the arrow moves as often as with GPS", "เมื่อไม่มี GPS ลูกศรขยับถี่เท่าตอนมี GPS",
                        "Sin GPS, la flecha se mueve con la misma frecuencia que con GPS");
            case SafeMode.PIPELINE_PRIORITY:
                return language.choose("The arrow keeps up while another app keeps the head unit busy. Applies the next time Maps starts",
                        "ลูกศรไม่ช้ากว่ารถเมื่อแอปอื่นใช้เครื่องหนัก มีผลเมื่อเปิด Maps ครั้งถัดไป",
                        "La flecha sigue el ritmo aunque otra app sature la unidad. Se aplica la próxima vez que se inicie Maps");
            default:
                return language.choose("GPS keeps working during guidance, or with Maps in a launcher's frame",
                        "GPS ทำงานต่อระหว่างนำทาง หรือเมื่อ Maps อยู่ในกรอบของ launcher",
                        "El GPS sigue funcionando durante la navegación, o con Maps en un marco del lanzador");
        }
    }

    // ---- Settings row ----

    /** Injection point: the row title. */
    public static String getSettingsTitle(Context context) {
        return UiDensityPatch.language(context).choose("Position and arrow", "ตำแหน่งและลูกศร", "Posición y flecha");
    }

    /** Injection point: the row subtitle, how many of the switches are on. */
    public static String getSettingsSummary(Context context) {
        return summary(context, UiDensityPatch.language(context));
    }

    // The row's own text (the row is found by it to change it in place).
    private static String summary(Context context, AppLanguage.Language language) {
        List<String> features = included();
        int on = 0;
        for (String feature : features) {
            if (unavailable(context, feature, language) == null && chosen(context, feature)) on++;
        }
        return language.choose(on + " of " + features.size() + " on", "เปิด " + on + " จาก " + features.size(),
                on + " de " + features.size() + " activadas");
    }

    /** Injection point: the row's click action. */
    public static Runnable getSettingsAction(Context context, View container) {
        return () -> show(context, container);
    }

    private static void show(Context context, View container) {
        Activity activity = UiDensityPatch.findActivity(context);
        if (activity == null && container != null) activity = UiDensityPatch.findActivity(container.getContext());
        if (activity == null || activity.isFinishing()) {
            ReportLog.w(TAG, "No activity for the position and arrow dialog: " + context);
            return;
        }
        Activity host = activity;
        AppLanguage.Language language = UiDensityPatch.language(host);
        String before = summary(host, language);
        M3.Builder builder = new M3.Builder(host).setTitle(getSettingsTitle(host));
        // The builder's context and colors (Maps' night or day), so the views match the dialog.
        Context themed = builder.getContext();
        M3.Colors colors = builder.colors();
        LinearLayout content = new LinearLayout(themed);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(M3.px(themed, 24), M3.px(themed, 8), M3.px(themed, 24), M3.px(themed, 8));
        ScrollView root = new ScrollView(themed);
        root.addView(content);
        for (String feature : included()) content.addView(switchRow(host, themed, colors, feature, language));
        builder.setView(root)
                .setPositiveButton(language.choose("Close", "ปิดหน้าต่าง", "Cerrar"), null)
                .setOnDismissListener(dialog -> {
                    TextView row = findText(container != null ? container : host.getWindow().getDecorView(), before);
                    if (row != null) row.setText(summary(host, language));
                })
                .show();
    }

    // One feature: its title, what it does (or why it cannot switch) and a switch; the whole row is the touch target.
    private static View switchRow(Activity host, Context themed, M3.Colors colors, String feature, AppLanguage.Language language) {
        LinearLayout row = new LinearLayout(themed);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(M3.px(themed, 64));
        row.setPadding(0, M3.px(themed, 8), 0, M3.px(themed, 8));
        M3.selectable(row, colors);
        LinearLayout texts = new LinearLayout(themed);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView title = M3.text(themed, 18, colors.onSurface, false);
        title.setText(title(feature, language));
        texts.addView(title);
        TextView status = M3.text(themed, 14, colors.onSurfaceVariant, false);
        status.setLineSpacing(0, 1.2f);
        texts.addView(status);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        M3.Switch toggle = new M3.Switch(themed, colors);
        toggle.setClickable(false);
        toggle.setFocusable(false);
        row.addView(toggle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        String why = unavailable(host, feature, language);
        row.setEnabled(why == null);
        toggle.setEnabled(why == null);
        toggle.setChecked(why == null && chosen(host, feature));
        status.setText(why != null ? why : explanation(feature, language));
        row.setOnClickListener(view -> {
            if (!row.isEnabled()) return;
            boolean on = !chosen(host, feature);
            setChosen(host, feature, on);
            toggle.setChecked(on);
            ReportLog.i(TAG, feature + " -> " + (on ? "on" : "off"));
            ReportBuilder.saveSnapshot(host.getApplicationContext(), true);
        });
        return row;
    }

    /** The first TextView under [view] showing exactly [text]. */
    static TextView findText(View view, String text) {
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
