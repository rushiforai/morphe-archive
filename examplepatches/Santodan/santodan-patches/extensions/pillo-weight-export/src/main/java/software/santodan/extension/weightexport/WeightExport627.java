package software.santodan.extension.weightexport;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Fragment;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Injected into Pillo 0.6.27's weight reading-list screen. Renders an "Export" button that is the same native
 * component as "Log weight" (so the styling is identical), stacked just above it, and writes the selected
 * profile's weight records to a JSON file in the interchange format
 * {@code {"weights":[{"date":<epoch_ms>,"weight":<kg|lb>}]}} the Simple Weight Tracker importer reads.
 *
 * <p>Two hooks: the patch stores the host activity in {@code attach} (also adding the file-picker fragment), and
 * redirects the native "Log weight" FAB call to {@link #logButton} which re-invokes the same component for the
 * Export button inside the app's SpacedColumn. The Export button is only added for the WEIGHT tracker (the
 * screen is shared by all trackers). Pillo stores weights as epoch seconds and pounds; the export asks whether
 * to write kilograms or pounds. Every Pillo symbol is reached by reflection.
 */
public final class WeightExport627 {
    static final String TAG = "santodan.weight.export";
    static final double LB_TO_KG = 0.45359237d;
    static final int REQUEST = 0xE2108;

    static WeakReference<Activity> host = new WeakReference<>(null);
    private WeightExport627() {}

    /** Injected at the start of the reading-list activity's onCreate: remember the host and add the picker. */
    public static void attach(Activity activity) {
        if (activity == null) return;
        host = new WeakReference<>(activity);
        try {
            activity.getWindow().getDecorView().post(() -> {
                try {
                    if (!activity.isFinishing() && !activity.isDestroyed()
                        && activity.getFragmentManager().findFragmentByTag(TAG) == null)
                        activity.getFragmentManager().beginTransaction()
                            .add(new ExportFragment(), TAG).commitAllowingStateLoss();
                } catch (Throwable t) { Log.e(TAG, "attach/post", t); }
            });
        } catch (Throwable t) { Log.e(TAG, "attach", t); }
    }

    /**
     * Replaces the native "Log weight" FAB call. On the weight screen it renders an identical Export button
     * above the original (same {@code Ls;->a} component, inside the app's SpacedColumn); on other trackers it
     * just renders the original, unchanged.
     */
    public static void logButton(boolean b0, String label, Object onClick, Object modifier,
            boolean b4, boolean b5, Object composer, int changed, int defaults) {
        try {
            Method logFab = method(Class.forName("s"), "a", 9);
            if (!isWeightScreen()) {
                logFab.invoke(null, b0, label, onClick, modifier, b4, b5, composer, changed, defaults);
                return;
            }
            Class<?> function0 = Class.forName("kotlin.jvm.functions.Function0");
            Class<?> function3 = Class.forName("kotlin.jvm.functions.Function3");
            Object exportClick = Proxy.newProxyInstance(function0.getClassLoader(), new Class<?>[]{function0},
                (proxy, m, args) -> {
                    if (!m.getName().equals("invoke")) return proxyObject(proxy, m.getName(), args);
                    Activity activity = host.get();
                    if (activity != null && !activity.isFinishing()) {
                        Fragment f = activity.getFragmentManager().findFragmentByTag(TAG);
                        if (f instanceof ExportFragment) ((ExportFragment) f).start();
                    }
                    return unit();
                });
            Object content = Proxy.newProxyInstance(function3.getClassLoader(), new Class<?>[]{function3},
                (proxy, m, args) -> {
                    if (!m.getName().equals("invoke")) return proxyObject(proxy, m.getName(), args);
                    Object current = args[1];
                    // Export button on top: the same component with "Export" label. The modifier must stay
                    // non-null (s.a forwards it straight to bouncyClickable), so reuse the native FAB modifier.
                    logFab.invoke(null, b0, "Export", exportClick, modifier, b4, b5, current, 0, defaults);
                    // The original "Log weight" button below, unchanged.
                    logFab.invoke(null, b0, label, onClick, modifier, b4, b5, current, changed, defaults);
                    return unit();
                });
            // Stack them where the FAB sat: the column carries the native positioning modifier (so clear the
            // SpacedColumn "modifier defaulted" bit 0x01, keeping only the alignment-defaulted bit 0x04).
            method(Class.forName("xyz.rtrvr.pillo.ui.components.layout.SpacedColumnKt"), "SpacedColumn-DzVHIIc", 7)
                .invoke(null, modifier, 8f, null, content, composer, 0, 4);
        } catch (Throwable t) {
            Log.e(TAG, "logButton", t);
            // Never lose the native button: fall back to the original render.
            try {
                method(Class.forName("s"), "a", 9)
                    .invoke(null, b0, label, onClick, modifier, b4, b5, composer, changed, defaults);
            } catch (Throwable ignored) { /* nothing more we can do */ }
        }
    }

    /** True when the current reading list is the WEIGHT tracker. */
    private static boolean isWeightScreen() {
        try {
            Activity activity = host.get();
            if (activity == null) return false;
            Object type = call(call(activity, "getVm"), "getLoggableTrackerType");
            Object weight = Class.forName("xyz.rtrvr.pillo.models.entities.tracker.TrackerType")
                .getField("WEIGHT").get(null);
            return type == weight;
        } catch (Throwable t) { return false; }
    }

    public static final class ExportFragment extends Fragment {
        private String profileId;
        private boolean kilograms = true;

        @Override public void onCreate(Bundle state) {
            super.onCreate(state);
            setRetainInstance(true);
            if (state != null) {
                profileId = state.getString("profileId");
                kilograms = state.getBoolean("kilograms", true);
            }
        }

        @Override public void onSaveInstanceState(Bundle state) {
            super.onSaveInstanceState(state);
            state.putString("profileId", profileId);
            state.putBoolean("kilograms", kilograms);
        }

        /** Capture the viewed profile, ask the unit, then open the create-document picker. */
        void start() {
            try {
                Activity activity = getActivity();
                Object profile = fieldValue(activity, "userProfile");
                if (profile == null) { message("Open the weight screen fully, then try again."); return; }
                profileId = (String) call(profile, "getUserProfileId");
                if (profileId == null) { message("Could not read the profile."); return; }
                new AlertDialog.Builder(activity)
                    .setTitle("Export as your Weight Tracker's unit")
                    .setItems(new CharSequence[]{"Kilograms (kg)", "Pounds (lb)"}, (dialog, which) -> {
                        kilograms = which == 0;
                        launchPicker();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            } catch (Throwable t) {
                Log.e(TAG, "start", t);
                message("Could not start the export.");
            }
        }

        private void launchPicker() {
            try {
                Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("application/json");
                intent.putExtra(Intent.EXTRA_TITLE, "pillo-weights-" + (kilograms ? "kg" : "lb") + ".json");
                startActivityForResult(intent, REQUEST);
            } catch (Throwable t) {
                Log.e(TAG, "launchPicker", t);
                message("Could not open the file picker.");
            }
        }

        @Override public void onActivityResult(int request, int result, Intent data) {
            if (request != REQUEST) { super.onActivityResult(request, result, data); return; }
            if (result != Activity.RESULT_OK || data == null || data.getData() == null) return;
            final Uri uri = data.getData();
            final String selectedProfile = profileId;
            final boolean kg = kilograms;
            new Thread(() -> run(selectedProfile, uri, kg), "pillo-weight-export").start();
        }

        private void run(String selectedProfile, Uri uri, boolean kilograms) {
            try {
                if (selectedProfile == null) throw new Exception("No profile selected.");
                List<double[]> rows = read(selectedProfile, kilograms);
                String json = toJson(rows);
                write(uri, json);
                complete("Exported " + rows.size() + " weight" + (rows.size() == 1 ? "" : "s")
                    + " in " + (kilograms ? "kilograms" : "pounds") + ".");
            } catch (ExportException e) {
                complete(e.getMessage());
            } catch (Throwable t) {
                Log.e(TAG, "export", t);
                complete("Export failed: " + reason(t));
            }
        }

        private void write(Uri uri, String json) throws Exception {
            try (OutputStream out = getActivity().getContentResolver().openOutputStream(uri, "w")) {
                if (out == null) throw new ExportException("Could not open the destination file.");
                out.write(json.getBytes(StandardCharsets.UTF_8));
                out.flush();
            }
        }

        private void complete(String text) {
            Activity activity = getActivity();
            if (activity != null && !activity.isFinishing()) activity.runOnUiThread(() -> message(text));
        }

        private void message(String text) {
            Activity activity = getActivity();
            if (activity != null && !activity.isFinishing())
                Toast.makeText(activity, text, Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Reads the profile's weight records through Pillo's native repository. Returns rows of
     * {@code {epochMs, weight}} sorted by date, where weight is kilograms when {@code kilograms} is true, else
     * Pillo's native pounds.
     */
    static List<double[]> read(String profileId, boolean kilograms) throws Exception {
        Class<?> managerClass = Class.forName("xyz.rtrvr.pillo.data.persistence.database.AppDatabaseManager");
        Object manager = call(managerClass.getField("Companion").get(null), "getInstance");
        Object repository = call(manager, "getTrackerEventRepository");
        Object type = Class.forName("xyz.rtrvr.pillo.models.entities.tracker.TrackerType").getField("WEIGHT").get(null);
        Object flow = call(repository, "findTrackedEventsByUserProfileIdAndTrackerType", profileId, type);
        Class<?> flowClass = Class.forName("xyz.rtrvr.pillo.shared.coroutine.FlowExtensionsKt");
        Object events = suspend(method(flowClass, "firstOnIO", 2), null, flow);

        List<double[]> rows = new ArrayList<>();
        if (events instanceof List) {
            for (Object event : (List<?>) events) {
                Object record = call(event, "getWeightRecord");
                Object seconds = call(event, "getRecordedAtEpochSec");
                if (record == null || !(seconds instanceof Number)) continue;
                Object lbs = call(record, "getWeightLbs");
                if (!(lbs instanceof Number)) continue;
                double pounds = ((Number) lbs).doubleValue();
                double weight = kilograms ? pounds * LB_TO_KG : pounds;
                if (!(weight > 0) || Double.isInfinite(weight) || Double.isNaN(weight)) continue;
                long ms = ((Number) seconds).longValue() * 1000L;
                rows.add(new double[]{ms, Math.round(weight * 1000.0) / 1000.0});
            }
        }
        rows.sort(Comparator.comparingDouble(r -> r[0]));
        return rows;
    }

    static String toJson(List<double[]> rows) throws ExportException {
        if (rows.isEmpty()) throw new ExportException("This profile has no weight records to export.");
        JSONArray weights = new JSONArray();
        try {
            for (double[] row : rows) {
                JSONObject entry = new JSONObject();
                entry.put("date", (long) row[0]);
                entry.put("weight", row[1]);
                weights.put(entry);
            }
            return new JSONObject(Collections.singletonMap("weights", weights)).toString();
        } catch (Throwable t) {
            throw new ExportException("Could not build the JSON.");
        }
    }

    // ---- reflection + coroutine helpers (mirror the weight importer) ----
    private static Method method(Class<?> owner, String name, int count) throws Exception {
        for (Class<?> c = owner; c != null; c = c.getSuperclass())
            for (Method m : c.getDeclaredMethods())
                if (m.getName().equals(name) && m.getParameterTypes().length == count) {
                    m.setAccessible(true);
                    return m;
                }
        throw new NoSuchMethodException(name);
    }

    private static Object call(Object receiver, String name, Object... args) throws Exception {
        return method(receiver.getClass(), name, args.length).invoke(receiver, args);
    }

    private static Object fieldValue(Object receiver, String name) throws Exception {
        for (Class<?> c = receiver.getClass(); c != null; c = c.getSuperclass())
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(receiver);
            } catch (NoSuchFieldException ignored) { /* try superclass */ }
        throw new NoSuchFieldException(name);
    }

    private static Object unit() throws Exception { return Class.forName("kotlin.Unit").getField("a").get(null); }

    private static Object proxyObject(Object proxy, String name, Object[] args) {
        if (name.equals("toString")) return "WeightExport627Action";
        if (name.equals("hashCode")) return System.identityHashCode(proxy);
        if (name.equals("equals")) return proxy == args[0];
        throw new UnsupportedOperationException(name);
    }

    /** Runs a Kotlin suspend function and blocks this worker thread until it resumes. */
    private static Object suspend(Method method, Object receiver, Object... args) throws Exception {
        Class<?> continuation = Class.forName("kotlin.coroutines.Continuation");
        Object context = Class.forName("kotlin.coroutines.EmptyCoroutineContext").getField("a").get(null);
        CountDownLatch done = new CountDownLatch(1);
        Object[] result = new Object[1];
        Object callback = Proxy.newProxyInstance(continuation.getClassLoader(), new Class<?>[]{continuation},
            (proxy, m, values) -> {
                if (m.getName().equals("getContext")) return context;
                if (m.getName().equals("resumeWith")) { result[0] = values[0]; done.countDown(); return null; }
                if (m.getName().equals("toString")) return "WeightExport627Continuation";
                if (m.getName().equals("hashCode")) return System.identityHashCode(proxy);
                if (m.getName().equals("equals")) return proxy == values[0];
                throw new UnsupportedOperationException(m.getName());
            });
        Object[] parameters = new Object[args.length + 1];
        System.arraycopy(args, 0, parameters, 0, args.length);
        parameters[args.length] = callback;
        Object immediate = method.invoke(receiver, parameters);
        Object suspended = Class.forName("kotlin.coroutines.intrinsics.CoroutineSingletons").getField("a").get(null);
        if (immediate != suspended) return immediate;
        done.await();
        Class.forName("kotlin.ResultKt").getMethod("b", Object.class).invoke(null, result[0]);
        return result[0];
    }

    private static String reason(Throwable error) {
        while (error.getCause() != null) error = error.getCause();
        return error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage();
    }

    static final class ExportException extends Exception {
        ExportException(String message) { super(message); }
    }
}
