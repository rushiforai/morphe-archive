package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.TextView;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Utils;

/**
 * Maps' zoom buttons, + and − beside the map (patch "Zoom buttons", switch "zoom_buttons"): hidden unless the owner
 * shows them in the "Zoom buttons" row in Maps' Settings. Two fingers zoom the map either way.
 * <p>
 * Maps shows the buttons' group while its own zoom button mode is ENABLED, and this build never turns that off. The
 * group reads the mode through {@link #shown}, so Maps itself lays its button column out without the group. A new
 * choice applies at once: Maps binds the views of the column's model again ({@link Model}, which the patch adds).
 * <p>
 * While they are hidden, Maps' trip card takes their place at the edge ({@link TripCardEdge}); the row can leave it in
 * Maps' place.
 */
@SuppressWarnings("unused")
public final class ZoomButtons {
    private static final String TAG = "MorpheZoomButtons";
    private static final String PREFERENCES = "morphe_zoom_buttons", KEY_SHOWN = "shown", KEY_CARD_EDGE = "card_edge";

    /** The model of Maps' button column. The patch makes Maps' class implement it. */
    public interface Model {
        /** Maps binds the views of this model again. Main thread. */
        void morpheRefreshZoom();
    }

    /** The models seen, one per Maps screen with a map; a closed screen's is dropped when collected. */
    private static final Set<Model> models = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    /** The owner's choice, null before it is read. */
    private static volatile Boolean chosen, cardEdge;
    /** The last answer to Maps, null before Maps asked. */
    private static volatile Boolean answered;
    /** Whether the owner's choice hides them, as told to Maps. */
    private static volatile boolean hidden;

    private ZoomButtons() {
    }

    /** Injection point: the start of MapsActivity's onCreate. */
    public static void install(Activity activity) {
        try {
            TripCardEdge.install(activity);
        } catch (Throwable error) {
            ReportLog.w(TAG, "trip card not followed", error);
        }
    }

    /** Injection point: where the zoom buttons' group reads whether it shows. [maps] is Maps' own answer. */
    public static boolean shown(Model model, boolean maps) {
        try {
            if (model != null) models.add(model);
            boolean on = SafeMode.on(SafeMode.ZOOM_BUTTONS);
            boolean show = !on || chosen(Utils.getContext());
            boolean answer = maps && show;
            hidden = !show;
            Boolean before = answered;
            if (before == null || before != answer) {
                answered = answer;
                ReportLog.i(TAG, "zoom buttons " + (answer ? "shown" : "hidden") + (on ? "" : " (switched off)")
                        + (maps ? "" : ", by Maps"));
            }
            return answer;
        } catch (Throwable error) {
            ReportLog.w(TAG, "choice not read, zoom buttons as Maps has them", error);
            return maps;
        }
    }

    /** The owner's choice: whether the buttons show. Hidden by default. */
    static boolean chosen(Context context) {
        Boolean choice = chosen;
        if (choice == null) {
            choice = preferences(context).getBoolean(KEY_SHOWN, false);
            chosen = choice;
        }
        return choice;
    }

    /** The owner's choice: whether the trip card goes to the edge while the buttons are hidden. It does by default. */
    static boolean cardEdge(Context context) {
        Boolean choice = cardEdge;
        if (choice == null) {
            choice = preferences(context).getBoolean(KEY_CARD_EDGE, true);
            cardEdge = choice;
        }
        return choice;
    }

    /** Whether the trip card may take the hidden buttons' place now. */
    static boolean cardMayMove(Context context) {
        return hidden && cardEdge(context);
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    // Main thread. Every open Maps screen; one that fails does not stop the others.
    private static void refresh() {
        List<Model> open;
        synchronized (models) {
            open = new ArrayList<>(models);
        }
        int done = 0;
        for (Model model : open) {
            try {
                model.morpheRefreshZoom();
                done++;
            } catch (Throwable error) {
                ReportLog.w(TAG, "a Maps screen was not refreshed", error);
            }
        }
        ReportLog.i(TAG, "Maps' screens refreshed, " + done + " of " + open.size());
    }

    // ---- Settings row ----

    /** Injection point: the row title. */
    public static String getSettingsTitle(Context context) {
        return UiDensityPatch.language(context).choose("Zoom buttons", "ปุ่มซูม", "Botones de zoom");
    }

    /** Injection point: the row subtitle, the current choice. */
    public static String getSettingsSummary(Context context) {
        AppLanguage.Language language = UiDensityPatch.language(context);
        if (!SafeMode.on(context, SafeMode.ZOOM_BUTTONS)) {
            return language.choose("Shown for now (back on in ", "แสดงชั่วคราว (เปิดคืนใน ", "Mostrados por ahora (se reactiva en ")
                    + ReportPatch.reportPlace(context, language) + ")";
        }
        return label(chosen(context), cardEdge(context), language);
    }

    private static String label(boolean shown, boolean edge, AppLanguage.Language language) {
        if (shown) return language.choose("Shown", "แสดง", "Mostrados");
        if (edge) return language.choose("Hidden, with the arrival time card at the edge",
                "ซ่อน และเลื่อนการ์ดเวลาถึงไปชิดขอบ", "Ocultos, con la tarjeta de hora de llegada al borde");
        return language.choose("Hidden", "ซ่อน", "Ocultos");
    }

    /** Injection point: the row's click action. */
    public static Runnable getSettingsAction(Context context, View container) {
        // Built right after the subtitle: the text the row shows, by which the row is found to change it in place.
        String[] subtitle = {getSettingsSummary(context)};
        return () -> showChooser(context, container, subtitle);
    }

    private static void showChooser(Context context, View container, String[] subtitle) {
        Activity activity = UiDensityPatch.findActivity(context);
        if (activity == null && container != null) activity = UiDensityPatch.findActivity(container.getContext());
        if (activity == null || activity.isFinishing()) {
            ReportLog.w(TAG, "No activity for the zoom buttons chooser: " + context);
            return;
        }
        Activity host = activity;
        AppLanguage.Language language = UiDensityPatch.language(host);
        int current = chosen(host) ? 2 : cardEdge(host) ? 0 : 1;
        String[] labels = {label(false, true, language), label(false, false, language), label(true, false, language)};
        new M3.Builder(host)
                .setTitle(getSettingsTitle(host))
                .setMessage(language.choose("Two fingers always zoom the map.", "ใช้สองนิ้วซูมแผนที่ได้เสมอ",
                        "Dos dedos siempre hacen zoom en el mapa."))
                .setSingleChoiceItems(labels, current, (dialog, which) -> {
                    dialog.dismiss();
                    if (which != current) choose(host, which == 2, which == 0, container, subtitle);
                })
                .setNegativeButton(language.choose("Cancel", "ยกเลิก", "Cancelar"), null)
                .show();
    }

    private static void choose(Activity activity, boolean shown, boolean edge, View container, String[] subtitle) {
        boolean saved = preferences(activity).edit().putBoolean(KEY_SHOWN, shown).putBoolean(KEY_CARD_EDGE, edge).commit();
        boolean before = chosen(activity);
        chosen = shown;
        cardEdge = edge;
        ReportLog.i(TAG, "zoom buttons set to " + (shown ? "shown" : edge ? "hidden, trip card at the edge" : "hidden") + " (saved " + saved + ")");
        if (shown != before) refresh();
        TripCardEdge.refresh();
        // Maps keeps its Settings screen, so the row's subtitle is changed in place.
        String now = getSettingsSummary(activity);
        View title = PositionArrow.findText(container != null ? container : activity.getWindow().getDecorView(), getSettingsTitle(activity));
        TextView row = subtitleBeside(title, subtitle[0]);
        if (row != null) {
            row.setText(now);
            subtitle[0] = now;
        }
        ReportBuilder.saveSnapshot(activity.getApplicationContext(), true);
    }

    // The subtitle in the row of [title]: "Shown" or "Hidden" alone could be another row's text.
    static TextView subtitleBeside(View title, String text) {
        for (Object parent = title != null ? title.getParent() : null; parent instanceof View; parent = ((View) parent).getParent()) {
            TextView found = PositionArrow.findText((View) parent, text);
            if (found != null) return found;
        }
        return null;
    }

    /** For the problem report (main process). */
    static JSONObject report(Context context) throws JSONException {
        Boolean last = answered;
        return new JSONObject()
                .put("chosen", chosen(context) ? "shown" : "hidden")
                .put("shown", last != null ? last : JSONObject.NULL)
                .put("screens", models.size())
                .put("card_edge", cardEdge(context))
                .put("card", TripCardEdge.report());
    }
}
