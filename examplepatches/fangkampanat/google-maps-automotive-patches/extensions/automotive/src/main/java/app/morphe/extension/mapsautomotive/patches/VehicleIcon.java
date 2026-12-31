package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicInteger;

import app.morphe.extension.shared.Utils;

/**
 * A 3D car on the map instead of the arrow (patch "Vehicle icon", switch "vehicle_icon"): Google's car, SUV or truck, or
 * one of the cars that the project's server offers, chosen in the "Vehicle icon" row in Maps' Settings. The arrow is the
 * default.
 * <p>
 * Maps for Android Automotive has the code that shows such an icon, but no screen to choose one, and Google's switch for
 * it is off. The class that shows it ({@link Controller}, which the patch adds) reads the icon's name from Maps' own
 * store, looks it up in a list of models, loads the model and gives it to the map. The list and the model come from the
 * head unit ({@link VehicleModels}, which downloads the model once). When a step fails, Maps keeps the arrow without a
 * word, so the steps are noted here for the problem report.
 * <p>
 * The owner's choice is kept here and copied into Maps' store before Maps reads it. While the arrow is chosen and no icon
 * was used since Maps started, Google's switch keeps its value and Maps runs as without the patch. With an icon chosen the
 * switch is off until its model is there, then on. After a change back to the arrow it stays on until Maps restarts, so
 * that Maps itself takes the icon off the map.
 */
@SuppressWarnings("unused")
public final class VehicleIcon {
    private static final String TAG = "MorpheVehicleIcon";
    private static final String PREFERENCES = "morphe_vehicle_icon", KEY_ICON = "icon";
    /** The last chosen car of the server: its entry in the server's list and its name for Maps. */
    private static final String KEY_MODEL = "model", KEY_MODEL_NAME = "model_name";
    /** Google's names of its models; an empty name is Maps' arrow. */
    static final String ARROW = "", CAR = "car", SUV = "SUV", TRUCK = "truck";
    /** In Maps' name of the marker while it shows a model. */
    private static final String MODEL_MARKER = "CUSTOM_3D_CHEVRON";
    static final String[] GOOGLE_ICONS = {CAR, SUV, TRUCK};

    /** Maps' class that shows the icon. The patch makes it implement this. */
    public interface Controller {
        /** The icon's name in Maps' store, empty for the arrow. */
        String morpheIcon();

        /** Puts a name in Maps' store. */
        void morpheSetIcon(String name);

        /** Maps reads its store and shows the icon or the arrow. Main thread. */
        void morpheShowIcon();

        /** What the map shows now, a constant of Maps' enum of position markers. */
        Object morpheMarker();
    }

    /** What the owner chose: the arrow, one of {@link #GOOGLE_ICONS}, or the server's car [own] with its id as [icon]. */
    static final class Choice {
        final String icon;
        final VehicleModels.Model own;
        /** The name in Maps' store and list. */
        final String mapsName;

        private Choice(String icon, VehicleModels.Model own, String mapsName) {
            this.icon = icon;
            this.own = own;
            this.mapsName = mapsName;
        }

        private static Choice google(String icon) {
            return new Choice(icon, null, icon);
        }

        /** [own] in Maps' other place for the server's cars than the last one, unless it is still that car and file. */
        private static Choice own(Context context, VehicleModels.Model own) {
            SharedPreferences preferences = preferences(context);
            VehicleModels.Model last = savedModel(preferences);
            boolean first = VehicleModels.OWN[0].equals(preferences.getString(KEY_MODEL_NAME, VehicleModels.OWN[0]));
            boolean stays = last == null || VehicleModels.key(last.id, last).equals(VehicleModels.key(own.id, own));
            return new Choice(own.id, own, VehicleModels.OWN[first == stays ? 0 : 1]);
        }

        String label(AppLanguage.Language language) {
            if (own != null) return own.label(language);
            switch (icon) {
                case CAR: return language.choose("Car", "รถเก๋ง", "Coche");
                case SUV: return "SUV";
                case TRUCK: return language.choose("Truck", "รถกระบะ", "Camioneta");
                default: return language.choose("Arrow", "ลูกศร", "Flecha");
            }
        }

        private boolean same(Choice other) {
            return icon.equals(other.icon) && (own == null ? other.own == null : own.same(other.own));
        }
    }

    /** The controllers of the maps that run now. */
    private static final Set<Controller> running = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    /** The owner's choice, null before it is read. */
    private static volatile Choice chosen;
    /** Google's own switch at Maps' last read, null before it. */
    private static volatile Boolean mapsFlag;
    /** Whether Maps was let to show an icon in this process. */
    private static volatile boolean used;
    /** Why Maps gave up since the last start of a map: loading the list or the model, and making the model from the file. */
    private static volatile String loadError, readError;
    /** Whether Maps made the last model, null before the first one since the last choice. */
    private static volatile Boolean lastRead;
    private static final AtomicInteger modelsRead = new AtomicInteger(), noModels = new AtomicInteger();
    /** Maps may have no model because its map is not ready yet, so the maps start again after these times, then no more. */
    private static final long[] RETRY_MS = {5_000, 15_000, 60_000};

    private VehicleIcon() {
    }

    /** Injection point: Google's switch for the vehicle icon, [maps] is its value. */
    public static boolean flag(boolean maps) {
        mapsFlag = maps;
        try {
            if (!SafeMode.on(SafeMode.VEHICLE_ICON)) return maps;
            Context context = Utils.getContext();
            if (!choice(context).icon.isEmpty()) {
                // Maps would load a list of its own and keep it until it restarts.
                if (!VehicleModels.ready(context)) return false;
                used = true;
            }
            return maps || used;
        } catch (Throwable error) {
            ReportLog.w(TAG, "choice not read, Google's switch is kept", error);
            return maps;
        }
    }

    /** Injection point: Maps is about to read its store and show the icon, when a map starts or on {@link #refresh}. */
    public static void started(Controller controller) {
        try {
            running.add(controller);
            loadError = readError = null;
            Context context = Utils.getContext();
            if (wanted(context)) VehicleModels.prepare(context);
            // Without a choice Maps' store stays as Maps has it. Switched off, the arrow comes back.
            if (!preferences(context).contains(KEY_ICON)) return;
            String wanted = SafeMode.on(SafeMode.VEHICLE_ICON) ? choice(context).mapsName : ARROW;
            if (wanted.equals(controller.morpheIcon())) return;
            controller.morpheSetIcon(wanted);
            // One form of Maps' store takes an icon for driving only.
            String stored = controller.morpheIcon();
            ReportLog.i(TAG, "Maps' icon set to " + name(wanted) + (wanted.equals(stored) ? "" : ", but Maps keeps " + name(stored)));
        } catch (Throwable error) {
            ReportLog.w(TAG, "Maps' icon not set", error);
        }
    }

    /** Injection point: a map stops. */
    public static void stopped(Controller controller) {
        running.remove(controller);
    }

    /** Injection point: Maps wants to download [url] to [name] in [directory]. True: the file is there, no download. */
    public static boolean file(String url, String name, File directory) {
        return wanted(Utils.getContext()) && VehicleModels.give(url, name, directory);
    }

    /** Injection point: Maps could not load the list or the model. */
    public static void loadFailed(Throwable error) {
        if (error instanceof CancellationException) return;
        loadError = String.valueOf(error);
        ReportLog.w(TAG, "Maps did not load the icon: " + loadError);
    }

    /** Injection point: Maps could not make the model from its file, or not put it on the map. */
    public static void readFailed(Throwable error) {
        if (error instanceof CancellationException || error instanceof NoModel) return;
        readError = String.valueOf(error);
        ReportLog.w(TAG, "Maps could not show the model", error);
    }

    /**
     * Injection point: Maps made [model] from the file, or [none] when it could not. Maps takes [none] for a model: it
     * changes the marker and loads the file again at once, without end. Thrown here, it is a failed load: the arrow stays.
     */
    public static void read(Object model, Object none) {
        boolean made = model != none;
        lastRead = made;
        if (made) {
            readError = null;
            modelsRead.incrementAndGet();
            ReportLog.i(TAG, "Maps read the model");
            return;
        }
        if (!wanted(Utils.getContext())) return;
        int times = noModels.incrementAndGet();
        ReportLog.w(TAG, "Maps has no model to show (" + times + ")");
        if (times <= RETRY_MS.length) Utils.runOnMainThreadDelayed(VehicleIcon::modelsReady, RETRY_MS[times - 1]);
        throw new NoModel();
    }

    private static final class NoModel extends IllegalStateException {
        NoModel() {
            super("no model to show");
        }
    }

    /** Whether an icon is chosen and the patch is on. */
    static boolean wanted(Context context) {
        return SafeMode.on(SafeMode.VEHICLE_ICON) && !choice(context).icon.isEmpty();
    }

    /** The model is there, or it is time to try again: the running maps start again. Main thread. */
    static void modelsReady() {
        Context context = Utils.getContext();
        if (wanted(context) && VehicleModels.ready(context)) refresh();
    }

    static Choice choice(Context context) {
        Choice choice = chosen;
        if (choice == null) {
            choice = saved(preferences(context));
            chosen = choice;
        }
        return choice;
    }

    private static Choice saved(SharedPreferences preferences) {
        String icon = preferences.getString(KEY_ICON, ARROW);
        for (String google : GOOGLE_ICONS) if (google.equals(icon)) return Choice.google(google);
        if (!icon.isEmpty()) {
            // The server's list may no longer have the car: its entry is kept with the choice.
            VehicleModels.Model own = savedModel(preferences);
            if (own != null && own.id.equals(icon)) return new Choice(icon, own, preferences.getString(KEY_MODEL_NAME, VehicleModels.OWN[0]));
            ReportLog.w(TAG, "the saved vehicle icon is unknown: " + icon);
        }
        return Choice.google(ARROW);
    }

    /** The last chosen car of the server, or null. */
    private static VehicleModels.Model savedModel(SharedPreferences preferences) {
        try {
            return VehicleModels.Model.from(new JSONObject(preferences.getString(KEY_MODEL, "{}")));
        } catch (JSONException damaged) {
            return null;
        }
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    private static List<Controller> controllers() {
        synchronized (running) {
            return new ArrayList<>(running);
        }
    }

    // Main thread. Every map that runs; one that fails does not stop the others.
    private static void refresh() {
        List<Controller> maps = controllers();
        int done = 0;
        for (Controller controller : maps) {
            try {
                controller.morpheShowIcon();
                done++;
            } catch (Throwable error) {
                ReportLog.w(TAG, "a map was not refreshed", error);
            }
        }
        ReportLog.i(TAG, "maps refreshed, " + done + " of " + maps.size());
    }

    // ---- Settings row ----

    /** Injection point: the row title. */
    public static String getSettingsTitle(Context context) {
        return UiDensityPatch.language(context).choose("Vehicle icon", "ไอคอนรถ", "Icono de vehículo");
    }

    /** Injection point: the row subtitle, the current choice. */
    public static String getSettingsSummary(Context context) {
        AppLanguage.Language language = UiDensityPatch.language(context);
        if (!SafeMode.on(context, SafeMode.VEHICLE_ICON)) {
            return language.choose("Arrow for now (back on in ", "ลูกศรชั่วคราว (เปิดคืนใน ", "Flecha por ahora (se reactiva en ")
                    + ReportPatch.reportPlace(context, language) + ")";
        }
        return choice(context).label(language);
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
            ReportLog.w(TAG, "No activity for the vehicle icon chooser: " + context);
            return;
        }
        Activity host = activity;
        Context app = host.getApplicationContext();
        boolean server = VehicleModels.hasServer(), known = !VehicleModels.offered(app).isEmpty();
        Dialog[] shown = {chooser(host, container, subtitle, !server || known ? null : Boolean.TRUE)};
        if (!server) return;
        List<Choice> before = choices(app);
        VehicleModels.askServer(app, answered -> {
            // The chosen car has a new file or name: as if it was chosen again.
            Choice now = choice(app);
            for (VehicleModels.Model model : VehicleModels.offered(app)) {
                if (now.own != null && model.id.equals(now.icon) && !model.same(now.own)) choose(host, Choice.own(app, model), container, subtitle);
            }
            if (!shown[0].isShowing() || host.isFinishing() || host.isDestroyed()) return;
            // The rows as they are now, unless nothing would change.
            if (known && same(before, choices(app))) return;
            shown[0].dismiss();
            shown[0] = chooser(host, container, subtitle, answered || known ? null : Boolean.FALSE);
        });
    }

    /** The rows of the chooser: the arrow, Google's models and the server's cars, also a chosen one that its list lost. */
    private static List<Choice> choices(Context context) {
        List<Choice> choices = new ArrayList<>();
        choices.add(Choice.google(ARROW));
        for (String google : GOOGLE_ICONS) choices.add(Choice.google(google));
        for (VehicleModels.Model model : VehicleModels.offered(context)) choices.add(Choice.own(context, model));
        Choice now = choice(context);
        if (index(choices, now) < 0) choices.add(now);
        return choices;
    }

    private static int index(List<Choice> choices, Choice choice) {
        for (int i = 0; i < choices.size(); i++) if (choices.get(i).icon.equals(choice.icon)) return i;
        return -1;
    }

    private static boolean same(List<Choice> some, List<Choice> others) {
        if (some.size() != others.size()) return false;
        for (int i = 0; i < some.size(); i++) if (!some.get(i).same(others.get(i))) return false;
        return true;
    }

    /** [asking]: the server's cars are not known yet (true) or could not be asked for (false); null: nothing to say. */
    private static Dialog chooser(Activity host, View container, String[] subtitle, Boolean asking) {
        AppLanguage.Language language = UiDensityPatch.language(host);
        List<Choice> choices = choices(host);
        String[] labels = new String[choices.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = choices.get(i).label(language);
        int selected = index(choices, choice(host));
        String message = !VehicleModels.hasServer()
                ? language.choose("An icon is downloaded from Google once (up to 0.3 MB).",
                "ไอคอนโหลดจาก Google ครั้งเดียว (ไม่เกิน 0.3 MB)",
                "El icono se descarga de Google una vez (hasta 0,3 MB).")
                : language.choose("The icon you choose is downloaded once (up to 0.3 MB). Car, SUV and Truck come from Google, other cars from the Maps Car server.",
                "ไอคอนที่เลือกโหลดครั้งเดียว (ไม่เกิน 0.3 MB) รถเก๋ง SUV และรถกระบะมาจาก Google รถรุ่นอื่นมาจากเซิร์ฟเวอร์ของ Maps Car",
                "El icono que elijas se descarga una vez (hasta 0,3 MB). Coche, SUV y Camioneta vienen de Google; los demás coches, del servidor de Maps Car.");
        message += language.choose(" Until then you see the one you have now. If an icon can't be shown, you see the arrow.",
                " ระหว่างโหลดจะเห็นไอคอนเดิมก่อน ถ้าแสดงไอคอนไม่ได้จะเห็นลูกศร",
                " Hasta entonces ves el actual. Si un icono no se puede mostrar, ves la flecha.");
        if (Boolean.TRUE.equals(asking)) message += language.choose("\n\nLooking for other cars…", "\n\nกำลังหารถรุ่นอื่น…",
                "\n\nBuscando otros coches…");
        if (Boolean.FALSE.equals(asking)) {
            message += language.choose("\n\nOther cars can't be listed now. Check the internet, then open this again.",
                    "\n\nยังโหลดรายชื่อรถรุ่นอื่นไม่ได้ เช็กอินเทอร์เน็ตแล้วเปิดหน้านี้ใหม่",
                    "\n\nNo se pueden listar otros coches ahora. Revisa internet y vuelve a abrir esto.");
        }
        return new M3.Builder(host)
                .setTitle(getSettingsTitle(host))
                .setMessage(message)
                .setSingleChoiceItems(labels, selected, (dialog, which) -> {
                    dialog.dismiss();
                    if (which != selected) choose(host, choices.get(which), container, subtitle);
                })
                .setNegativeButton(language.choose("Cancel", "ยกเลิก", "Cancelar"), null)
                .show();
    }

    private static void choose(Activity activity, Choice choice, View container, String[] subtitle) {
        SharedPreferences.Editor editor = preferences(activity).edit().putString(KEY_ICON, choice.icon);
        try {
            if (choice.own != null) editor.putString(KEY_MODEL, choice.own.toJson().toString()).putString(KEY_MODEL_NAME, choice.mapsName);
        } catch (JSONException impossible) {
            ReportLog.w(TAG, "the car's entry is not saved", impossible);
        }
        boolean saved = editor.commit();
        chosen = choice;
        lastRead = null;
        noModels.set(0);
        ReportLog.i(TAG, "vehicle icon set to " + name(choice.icon) + " (saved " + saved + ")");
        // Without the model the maps start again when it is there.
        if (wanted(activity) && !VehicleModels.ready(activity)) VehicleModels.prepare(activity.getApplicationContext());
        else if (SafeMode.on(SafeMode.VEHICLE_ICON)) refresh();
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

    // The subtitle in the row of [title]: "Car" or "Arrow" alone could be another row's text.
    private static TextView subtitleBeside(View title, String text) {
        for (Object parent = title != null ? title.getParent() : null; parent instanceof View; parent = ((View) parent).getParent()) {
            TextView found = PositionArrow.findText((View) parent, text);
            if (found != null) return found;
        }
        return null;
    }

    private static String name(String icon) {
        return icon.isEmpty() ? "arrow" : icon;
    }

    /**
     * For the problem report (main process): the choice, Google's switch, how far the icon got, the files, and per running
     * map Maps' stored icon and marker.
     */
    static JSONObject report(Context context) throws JSONException {
        JSONArray maps = new JSONArray();
        boolean shown = false;
        for (Controller controller : controllers()) {
            JSONObject map = new JSONObject();
            try {
                String marker = String.valueOf(controller.morpheMarker());
                shown |= marker.contains(MODEL_MARKER);
                map.put("stored", name(controller.morpheIcon())).put("marker", marker);
            } catch (Throwable error) {
                map.put("error", error.toString());
            }
            maps.put(map);
        }
        return new JSONObject()
                .put("chosen", name(choice(context).icon))
                .put("maps_flag", mapsFlag != null ? mapsFlag : JSONObject.NULL)
                .put("used", used)
                .put("step", step(context, maps.length() > 0, shown))
                .put("load_error", loadError != null ? loadError : JSONObject.NULL)
                .put("read_error", readError != null ? readError : JSONObject.NULL)
                .put("models_read", modelsRead.get())
                .put("no_models", noModels.get())
                .put("models", VehicleModels.report(context))
                .put("maps", maps);
    }

    /** The first step that is not done, or that the model is on the map. */
    private static String step(Context context, boolean map, boolean shown) {
        if (!wanted(context)) return "arrow";
        if (!VehicleModels.ready(context)) return VehicleModels.unusable() ? "the file can't be used" : "waiting for the file";
        if (!map) return "no map runs";
        // The marker changes only after Maps has the model.
        if (shown) return "model on the map";
        if (loadError != null) return "Maps did not load the files";
        if (VehicleModels.modelsGiven() == 0) return "Maps did not ask for the model";
        if (readError != null || Boolean.FALSE.equals(lastRead)) return "Maps could not read the model";
        return lastRead == null ? "Maps did not read the model" : "Maps has the model, arrow on the map";
    }
}
