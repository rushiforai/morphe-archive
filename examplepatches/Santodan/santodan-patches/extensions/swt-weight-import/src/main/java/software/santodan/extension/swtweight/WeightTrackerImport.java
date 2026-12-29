package software.santodan.extension.swtweight;

import android.app.Activity;
import android.app.Fragment;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Injected into Simple Weight Tracker's Records screen. Adds an overlay "Import weights" button that reads a
 * {@code {"weights":[{"date":<epoch_ms>,"weight":<kg>}]}} JSON file and inserts the rows as native
 * {@code Weight} records through the app's own Realm, skipping timestamps that already exist.
 *
 * <p>The extension compiles standalone, so every app/Realm symbol is reached by reflection. The obfuscated
 * descriptors are those the app itself uses in its "save weight" handler; the patch validates them for the
 * exact release (4.3.1 or 4.0.0) before injecting.
 */
public final class WeightTrackerImport {
    static final String TAG = "santodan.swt.import";

    // Reviewed descriptors, proven from the native save-weight handler (4.3.1 Le1/F;->b, 4.0.0 Le1/D;->e).
    static final String REALM = "io.realm.f";                 // Realm facade
    /**
     * Per-release names: Realm class, getDefaultInstance, beginTransaction, commitTransaction, cancelTransaction,
     * createObject(Class), where(Class), RealmQuery.equalTo(String, Long), RealmQuery.count().
     */
    static final String[] NAMES_431 = {REALM, "o0", "j", "e", "a", "g0", "N0", "e", "b"};
    static final String[] NAMES_400 = {REALM, "q0", "i", "e", "a", "j0", "K0", "e", "b"};
    static final String WEIGHT = "com.gmail.makasewicz.maciej.model.realm.Weight";
    static final String FIELD_DATE = "date";

    static final long MIN_MS = 946684800000L;   // 2000-01-01
    static final long MAX_MS = 4102444800000L;  // 2100-01-01
    static final int MAX_ENTRIES = 50000;
    static final int MAX_BYTES = 4 * 1024 * 1024;

    static final int REQUEST = 0xA17E;
    static WeakReference<Activity> host = new WeakReference<>(null);

    private WeightTrackerImport() {}

    /** Called at the start of RecordsActivity.onCreate. Schedules the overlay button and a headless picker. */
    public static void attach(Activity activity) {
        if (activity == null) return;
        host = new WeakReference<>(activity);
        try {
            activity.getWindow().getDecorView().post(() -> {
                try {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    if (activity.getFragmentManager().findFragmentByTag(TAG) == null)
                        activity.getFragmentManager().beginTransaction()
                            .add(new ImportFragment(), TAG).commitAllowingStateLoss();
                    addButton(activity);
                } catch (Throwable t) { Log.e(TAG, "attach/post", t); }
            });
        } catch (Throwable t) { Log.e(TAG, "attach", t); }
    }

    private static void addButton(Activity activity) {
        if (activity.findViewById(REQUEST) != null) return; // already added
        Button button = new Button(activity);
        button.setId(REQUEST);
        button.setText("Import weights");
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        button.setBackgroundColor(0xFF3F51B5);
        int pad = dp(activity, 10);
        button.setPadding(pad * 2, pad, pad * 2, pad);
        button.setElevation(dp(activity, 6));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.BOTTOM | Gravity.START;
        int m = dp(activity, 16);
        lp.setMargins(m, m, m, m);
        button.setOnClickListener(v -> {
            Fragment f = activity.getFragmentManager().findFragmentByTag(TAG);
            if (f instanceof ImportFragment) ((ImportFragment) f).choose();
        });
        activity.addContentView(button, lp);
    }

    private static int dp(Activity a, int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
            a.getResources().getDisplayMetrics());
    }

    /** Headless fragment that owns the Storage Access Framework picker and result callback. */
    public static final class ImportFragment extends Fragment {
        @Override public void onCreate(Bundle state) { super.onCreate(state); setRetainInstance(true); }

        void choose() {
            try {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                startActivityForResult(Intent.createChooser(intent, "Select weights JSON"), REQUEST);
            } catch (Throwable t) {
                Log.e(TAG, "choose", t);
                toast("Could not open the file picker.");
            }
        }

        @Override public void onActivityResult(int request, int result, Intent data) {
            if (request != REQUEST) { super.onActivityResult(request, result, data); return; }
            if (result != Activity.RESULT_OK || data == null || data.getData() == null) return;
            handle(data.getData());
        }

        private void handle(Uri uri) {
            try {
                String json = read(uri);
                List<long[]> rows = parse(json); // each row: {epochMs, floatBitsOfKg}
                int[] counts = insert(rows);
                toast("Imported " + counts[0] + " weight" + (counts[0] == 1 ? "" : "s")
                    + (counts[1] > 0 ? ", skipped " + counts[1] + " existing/duplicate" : "") + ".");
            } catch (ImportException e) {
                toast(e.getMessage());
            } catch (Throwable t) {
                Log.e(TAG, "import", t);
                toast("Import failed: " + t.getClass().getSimpleName());
            }
        }

        private String read(Uri uri) throws Exception {
            try (InputStream in = getActivity().getContentResolver().openInputStream(uri)) {
                if (in == null) throw new ImportException("Could not open the selected file.");
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int read, total = 0;
                while ((read = in.read(buffer)) != -1) {
                    total += read;
                    if (total > MAX_BYTES) throw new ImportException("The file is larger than 4 MB.");
                    out.write(buffer, 0, read);
                }
                return new String(out.toByteArray(), StandardCharsets.UTF_8);
            }
        }

        private void toast(String message) {
            Activity activity = getActivity();
            if (activity != null && !activity.isFinishing())
                Toast.makeText(activity, message, Toast.LENGTH_LONG).show();
        }
    }

    /** Parses and validates the SWT weights JSON. Rows are {@code [epochMs, Float.floatToIntBits(kg)]}, deduped. */
    static List<long[]> parse(String json) throws ImportException {
        JSONArray weights;
        try {
            weights = new JSONObject(json).getJSONArray("weights");
        } catch (Throwable t) {
            throw new ImportException("Not a valid weights JSON file.");
        }
        if (weights.length() == 0) throw new ImportException("The file contains no weights.");
        if (weights.length() > MAX_ENTRIES) throw new ImportException("The file has more than " + MAX_ENTRIES + " weights.");
        List<long[]> rows = new ArrayList<>();
        Set<Long> seen = new HashSet<>();
        for (int i = 0; i < weights.length(); i++) {
            JSONObject row = weights.optJSONObject(i);
            if (row == null) throw new ImportException("Invalid entry at position " + (i + 1) + ".");
            Object date = row.opt("date"), value = row.opt("weight");
            if (!(date instanceof Number) || !(value instanceof Number))
                throw new ImportException("Invalid date or weight at entry " + (i + 1) + ".");
            double millis = ((Number) date).doubleValue();
            double kg = ((Number) value).doubleValue();
            if (!finite(millis) || millis != Math.rint(millis) || millis < MIN_MS || millis >= MAX_MS)
                throw new ImportException("Invalid date at entry " + (i + 1) + ".");
            float weight = (float) kg;
            if (!Float.isFinite(weight) || weight <= 0f)
                throw new ImportException("Invalid weight at entry " + (i + 1) + ".");
            long ms = (long) millis;
            if (seen.add(ms)) rows.add(new long[]{ms, Float.floatToIntBits(weight)});
        }
        return rows;
    }

    private static boolean finite(double d) { return !Double.isNaN(d) && !Double.isInfinite(d); }

    /** The any-version patch replaces this constant with the names it found, in the order of the tables above. */
    static String resolved() { return ""; }

    /** On 4.0.0 q0() returns the Realm itself; on 4.3.1 that name returns the default module (Object). */
    static String[] names() throws ReflectiveOperationException {
        String resolved = resolved();
        if (!resolved.isEmpty()) return resolved.split(",");
        Class<?> realmClass = Class.forName(REALM);
        return realmClass.getMethod("q0").getReturnType() == realmClass ? NAMES_400 : NAMES_431;
    }

    /** Inserts the rows through the app's Realm, skipping timestamps that already exist. Returns {inserted, skipped}. */
    static int[] insert(List<long[]> rows) throws Exception {
        String[] names = names();
        Class<?> realmClass = Class.forName(names[0]);
        Class<?> weightClass = Class.forName(WEIGHT);
        Method setDate = weightClass.getMethod("setDate", Long.class);
        Method setWeight = weightClass.getMethod("setWeight", Float.class);
        Method setNote = weightClass.getMethod("setNote", String.class);
        Method where = realmClass.getMethod(names[6], Class.class);
        Method createObject = realmClass.getMethod(names[5], Class.class);

        Object realm = realmClass.getMethod(names[1]).invoke(null);
        int inserted = 0, skipped = 0;
        boolean committed = false;
        try {
            realmClass.getMethod(names[2]).invoke(realm);
            try {
                for (long[] row : rows) {
                    Long ms = row[0];
                    if (exists(names, where, realm, weightClass, ms)) { skipped++; continue; }
                    Object record = createObject.invoke(realm, weightClass);
                    setDate.invoke(record, ms);
                    setWeight.invoke(record, Float.intBitsToFloat((int) row[1]));
                    setNote.invoke(record, (String) null);
                    inserted++;
                }
                realmClass.getMethod(names[3]).invoke(realm);
                committed = true;
            } finally {
                if (!committed) realmClass.getMethod(names[4]).invoke(realm);
            }
        } finally {
            try { realmClass.getMethod("close").invoke(realm); } catch (Throwable ignored) {}
        }
        return new int[]{inserted, skipped};
    }

    private static boolean exists(String[] names, Method where, Object realm, Class<?> weightClass, Long ms) throws Exception {
        Object query = where.invoke(realm, weightClass);                 // io.realm.n
        Object narrowed = query.getClass().getMethod(names[7], String.class, Long.class)
            .invoke(query, FIELD_DATE, ms);
        long count = (Long) narrowed.getClass().getMethod(names[8]).invoke(narrowed);
        return count > 0;
    }

    static final class ImportException extends Exception {
        ImportException(String message) { super(message); }
    }
}
