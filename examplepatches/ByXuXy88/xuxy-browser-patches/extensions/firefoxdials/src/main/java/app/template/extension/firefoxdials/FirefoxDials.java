package app.template.extension.firefoxdials;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.EditText;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Keeps the enhancements separate from Firefox's original shortcut records and Sync. */
public final class FirefoxDials {
    private static final String TOP = "mozilla.components.feature.top.sites.TopSite";
    private static final String FOLDER = "morphe-firefox-folder://";
    private static final String PREFS = "morphe_firefox_dials";
    private static final String VALUE = "layout_v1";
    private static SharedPreferences prefs;
    private static int folderDrawable;
    private static Class<?> topSite, pinned;
    private static Constructor<?> newPinned;
    private static Method getUrl, getTitle, getState, setState;
    private static Object state;
    private static boolean nativeEdit;
    private static List<?> lastSites = new ArrayList<>();

    private FirefoxDials() {}

    public static void initialize(Context context) {
        if (prefs != null) return;
        try {
            ClassLoader loader = FirefoxDials.class.getClassLoader();
            topSite = loader.loadClass(TOP);
            pinned = loader.loadClass(TOP + "$Pinned");
            getUrl = topSite.getMethod("getUrl");
            getTitle = topSite.getMethod("getTitle");
            newPinned = pinned.getConstructor(Long.class, String.class, String.class, Long.class);
            Class<?> stateKt = loader.loadClass("androidx.compose.runtime.SnapshotStateKt__SnapshotStateKt");
            Method factory = stateKt.getDeclaredMethod("mutableStateOf$default", Object.class);
            factory.setAccessible(true);
            getState = loader.loadClass("androidx.compose.runtime.State").getMethod("getValue");
            setState = loader.loadClass("androidx.compose.runtime.MutableState").getMethod("setValue", Object.class);
            SharedPreferences p = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            state = factory.invoke(null, p.getString(VALUE, "{}"));
            if (state != null) {
                prefs = p;
                folderDrawable = context.getResources().getIdentifier("mozac_ic_folder_24", "drawable",
                    context.getPackageName());
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            // Different APK: leave Firefox untouched.
        }
    }

    /** Returns Firefox’s local folder drawable only for a synthetic tile; zero means use the native website icon. */
    public static int folderIconResource(Object site) {
        if (folderDrawable == 0 || !pinned.isInstance(site)) return 0;
        try {
            return isFolder(invokeString(getUrl, site)) ? folderDrawable : 0;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return 0;
        }
    }

    private static String invokeString(Method m, Object value) throws ReflectiveOperationException {
        return (String) m.invoke(value);
    }

    private static JSONObject layout() throws JSONException, ReflectiveOperationException {
        return new JSONObject((String) getState.invoke(state));
    }

    private static JSONObject object(JSONObject parent, String key) {
        JSONObject child = parent.optJSONObject(key);
        return child == null ? new JSONObject() : child;
    }

    private static List<String> order(JSONObject layout, String key) {
        JSONArray array = layout.optJSONArray(key);
        ArrayList<String> result = new ArrayList<>();
        if (array != null) for (int i = 0; i < array.length(); ++i) result.add(array.optString(i));
        return result;
    }

    private static void save(JSONObject layout) throws ReflectiveOperationException {
        String encoded = layout.toString();
        setState.invoke(state, encoded);
        prefs.edit().putString(VALUE, encoded).apply();
    }

    private static List<String> orderedKeys(List<String> stored, LinkedHashMap<String,Object> visible) {
        LinkedHashSet<String> order = new LinkedHashSet<>();
        for (String id : stored) if (visible.containsKey(id)) order.add(id);
        order.addAll(visible.keySet());
        return new ArrayList<>(order);
    }

    /** Called from the native Compose grid. Reading snapshot state makes edits trigger recomposition. */
    public static List<?> project(List<?> original) {
        if (prefs == null) return original;
        try {
            JSONObject data = layout();
            JSONObject folders = object(data, "folders"), memberships = object(data, "memberships");
            LinkedHashMap<String,Object> roots = new LinkedHashMap<>();
            for (Object site : original) {
                if (!pinned.isInstance(site)) continue;
                String key = invokeString(getUrl, site);
                String parent = memberships.optString(key);
                if (!folders.has(parent)) roots.put(key, site);
            }
            Iterator<String> keys = folders.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                if (!isFolder(key)) continue;
                // This tile is only rendered; it is never written to Firefox's database.
                roots.put(key, newPinned.newInstance(null, folders.optString(key), key, null));
            }
            List<Object> output = new ArrayList<>();
            for (String key : orderedKeys(order(data, "root"), roots)) output.add(roots.get(key));
            for (Object site : original) if (!pinned.isInstance(site)) output.add(site);
            lastSites = new ArrayList<>(original);
            return data.length() == 0 ? original : output;
        } catch (ReflectiveOperationException | RuntimeException | JSONException | LinkageError ignored) {
            return original;
        }
    }

    private static boolean isFolder(String url) {
        return url != null && url.startsWith(FOLDER);
    }

    private static Activity activity(Object controller) throws ReflectiveOperationException {
        Field source = controller.getClass().getDeclaredField("source");
        source.setAccessible(true);
        if (!"HOMEPAGE".equals(((Enum<?>) source.get(controller)).name())) return null;
        Field activity = controller.getClass().getDeclaredField("activityRef");
        activity.setAccessible(true);
        Object value = ((WeakReference<?>) activity.get(controller)).get();
        if (!(value instanceof Activity)) return null;
        Activity host = (Activity) value;
        return host.isFinishing() || host.isDestroyed() ? null : host;
    }

    public static boolean onSelect(Object controller, Object site) {
        if (prefs == null) return false;
        boolean folder = false;
        try {
            String id = invokeString(getUrl, site);
            folder = isFolder(id);
            if (!folder) return false;
            Activity host = activity(controller);
            if (host != null) showFolder(host, controller, id);
        } catch (ReflectiveOperationException | RuntimeException | JSONException | LinkageError ignored) {
            // Never navigate to a virtual folder URL.
        }
        return folder;
    }

    public static boolean onRemove(Object controller, Object site) {
        if (prefs == null) return false;
        boolean folder = false;
        try {
            String id = invokeString(getUrl, site);
            folder = isFolder(id);
            if (!folder) return false;
            Activity host = activity(controller);
            if (host != null) confirmRemove(host, id);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
        }
        return folder;
    }

    public static boolean onEdit(Object controller, Object site) {
        if (prefs == null || nativeEdit || !pinned.isInstance(site)) return false;
        boolean folder = false;
        try {
            String key = invokeString(getUrl, site);
            folder = isFolder(key);
            Activity host = activity(controller);
            if (host == null) return folder;
            if (folder) folderActions(host, key);
            else editSite(host, controller, site, key);
            return true;
        } catch (ReflectiveOperationException | RuntimeException | JSONException | LinkageError ignored) {
            return folder;
        }
    }

    private static void showFolder(Activity host, Object controller, String folder)
        throws ReflectiveOperationException, JSONException {
        JSONObject data = layout();
        JSONObject members = object(data, "memberships");
        LinkedHashMap<String,Object> sites = new LinkedHashMap<>();
        for (Object candidate : lastSites) {
            if (!pinned.isInstance(candidate)) continue;
            String key = invokeString(getUrl, candidate);
            if (folder.equals(members.optString(key))) sites.put(key, candidate);
        }
        List<String> keys = orderedKeys(order(object(data, "childrenOrder"), folder), sites);
        String[] names = new String[keys.size()];
        for (int i = 0; i < keys.size(); ++i) names[i] = invokeString(getTitle, sites.get(keys.get(i)));
        AlertDialog.Builder builder = new AlertDialog.Builder(host)
            .setTitle(object(data, "folders").optString(folder))
            .setNegativeButton("Cerrar", null)
            .setNeutralButton("Organizar", (d, w) -> selectFolderChild(host, controller, keys, sites, names));
        if (names.length == 0) {
            AlertDialog empty = builder.setMessage("Carpeta vacía. Usa Editar en un acceso para moverlo aquí.").create();
            FolderDialsGrid.configureWindowMotion(host, empty);
            empty.show();
            return;
        }
        AlertDialog dialog = builder.create();
        FolderDialsGrid.configureWindowMotion(host, dialog);
        FolderDialsGrid grid = new FolderDialsGrid(host, keys, names, key -> {
            dialog.dismiss();
            safe(host, () -> {
                // Use Firefox's native URL handling and tab/session behavior.
                Method select = controller.getClass().getMethod("handleSelectTopSite", topSite, int.class);
                Object selected = sites.get(key);
                select.invoke(controller, selected, lastSites.indexOf(selected));
            });
        }, candidate -> saveFolderOrder(host, folder, keys, candidate));
        dialog.setView(grid.body());
        dialog.setOnDismissListener(ignored -> grid.close());
        dialog.show();
        grid.style(dialog);
        grid.loadIcons();
    }

    private static boolean saveFolderOrder(Activity host, String folder, List<String> displayed,
        List<String> candidate) {
        try {
            JSONObject data = layout();
            JSONObject members = object(data, "memberships");
            if (!object(data, "folders").has(folder) || displayed.size() != candidate.size() ||
                !new LinkedHashSet<>(displayed).equals(new LinkedHashSet<>(candidate))) return false;
            for (String key : candidate) if (!folder.equals(members.optString(key))) return false;
            JSONObject reorder = object(data, "childrenOrder");
            reorder.put(folder, new JSONArray(candidate));
            data.put("childrenOrder", reorder);
            save(data);
            return true;
        } catch (ReflectiveOperationException | RuntimeException | JSONException | LinkageError ignored) {
            Toast.makeText(host, "No se pudo guardar el orden.", Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    private static void selectFolderChild(Activity host, Object controller, List<String> keys,
        Map<String,Object> sites, String[] names) {
        if (keys.isEmpty()) return;
        new AlertDialog.Builder(host).setTitle("Organizar accesos")
            .setItems(names, (d, i) -> safe(host, () -> editSite(host, controller, sites.get(keys.get(i)), keys.get(i))))
            .setNegativeButton("Cancelar", null).show();
    }

    private static void editSite(Activity host, Object controller, Object site, String key)
        throws ReflectiveOperationException, JSONException {
        String title = invokeString(getTitle, site);
        new AlertDialog.Builder(host).setTitle(title).setItems(new String[] {
            "Editar nombre o dirección", "Mover antes", "Mover después", "Mover a carpeta",
            "Crear carpeta con este acceso", "Sacar de la carpeta"
        }, (dialog, pos) -> safe(host, () -> {
            if (pos == 0) {
                nativeEdit = true;
                try {
                    controller.getClass().getMethod("handleEditTopSiteClicked", topSite).invoke(controller, site);
                } finally {
                    nativeEdit = false;
                }
            } else if (pos < 3) move(key, pos == 1 ? -1 : 1);
            else if (pos == 3) chooseFolder(host, key);
            else if (pos == 4) nameFolder(host, key, null);
            else assign(key, "");
        })).setNegativeButton("Cancelar", null).show();
    }

    private static void folderActions(Activity host, String key) throws ReflectiveOperationException, JSONException {
        String title = object(layout(), "folders").optString(key);
        new AlertDialog.Builder(host).setTitle(title).setItems(new String[] {
            "Cambiar nombre de carpeta", "Mover antes", "Mover después", "Eliminar carpeta"
        }, (dialog, pos) -> safe(host, () -> {
            if (pos == 0) nameFolder(host, null, key);
            else if (pos < 3) move(key, pos == 1 ? -1 : 1);
            else confirmRemove(host, key);
        })).setNegativeButton("Cancelar", null).show();
    }

    private static void chooseFolder(Activity host, String key) throws ReflectiveOperationException, JSONException {
        JSONObject folders = object(layout(), "folders");
        ArrayList<String> ids = new ArrayList<>();
        Iterator<String> it = folders.keys();
        while (it.hasNext()) ids.add(it.next());
        if (ids.isEmpty()) { nameFolder(host, key, null); return; }
        String[] names = new String[ids.size()];
        for (int i = 0; i < ids.size(); ++i) names[i] = folders.optString(ids.get(i));
        new AlertDialog.Builder(host).setTitle("Mover a carpeta")
            .setItems(names, (d, w) -> safe(host, () -> assign(key, ids.get(w))))
            .setNegativeButton("Cancelar", null).show();
    }

    private static void nameFolder(Activity host, String child, String existing)
        throws ReflectiveOperationException, JSONException {
        EditText text = new EditText(host);
        text.setSingleLine(true);
        text.setHint("Nombre de la carpeta");
        if (existing != null) text.setText(object(layout(), "folders").optString(existing));
        AlertDialog dialog = new AlertDialog.Builder(host).setTitle(existing == null ? "Nueva carpeta" : "Cambiar nombre")
            .setView(text).setNegativeButton("Cancelar", null).setPositiveButton("Guardar", null).create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> safe(host, () -> {
            String name = text.getText().toString().trim();
            if (name.length() == 0 || name.length() > 80) {
                text.setError("Usa entre 1 y 80 caracteres");
                return;
            }
            JSONObject data = layout(), folders = object(data, "folders");
            if (existing == null && folders.length() >= 16) {
                text.setError("Máximo de 16 carpetas");
                return;
            }
            String key = existing == null ? FOLDER + UUID.randomUUID() : existing;
            folders.put(key, name);
            data.put("folders", folders);
            if (child != null) putMember(data, child, key);
            save(data);
            dialog.dismiss();
        }));
    }

    private static void move(String key, int delta) throws ReflectiveOperationException, JSONException {
        JSONObject data = layout(), folders = object(data, "folders"), childOrders = object(data, "childrenOrder");
        JSONObject members = object(data, "memberships");
        String parent = members.optString(key);
        LinkedHashMap<String,Object> siblings = new LinkedHashMap<>();
        for (Object item : lastSites) {
            if (!pinned.isInstance(item)) continue;
            String id = invokeString(getUrl, item);
            if (parent.equals(members.optString(id))) siblings.put(id, item);
        }
        if (parent.isEmpty()) {
            Iterator<String> it = folders.keys();
            while (it.hasNext()) siblings.put(it.next(), null);
        }
        List<String> positions = orderedKeys(parent.isEmpty() ? order(data, "root") : order(childOrders, parent), siblings);
        int from = positions.indexOf(key), to = from + delta;
        if (from < 0 || to < 0 || to >= positions.size()) return;
        positions.remove(from);
        positions.add(to, key);
        if (parent.isEmpty()) data.put("root", new JSONArray(positions));
        else {
            childOrders.put(parent, new JSONArray(positions));
            data.put("childrenOrder", childOrders);
        }
        save(data);
    }

    private static void putMember(JSONObject data, String key, String folder) throws JSONException {
        JSONObject members = object(data, "memberships");
        if (folder.isEmpty()) members.remove(key);
        else members.put(key, folder);
        data.put("memberships", members);
    }

    private static void assign(String key, String folder) throws ReflectiveOperationException, JSONException {
        JSONObject data = layout();
        putMember(data, key, folder);
        save(data);
    }

    private static void confirmRemove(Activity host, String key) {
        new AlertDialog.Builder(host).setTitle("Eliminar carpeta")
            .setMessage("Los accesos de la carpeta volverán al nivel principal.")
            .setNegativeButton("Cancelar", null).setPositiveButton("Eliminar", (d, w) -> safe(host, () -> {
                JSONObject data = layout(), folders = object(data, "folders");
                JSONObject members = object(data, "memberships"), orders = object(data, "childrenOrder");
                folders.remove(key);
                orders.remove(key);
                Iterator<String> it = members.keys();
                while (it.hasNext()) if (key.equals(members.optString(it.next()))) it.remove();
                data.put("folders", folders);
                data.put("memberships", members);
                data.put("childrenOrder", orders);
                save(data);
            })).show();
    }

    private interface CheckedAction { void run() throws ReflectiveOperationException, JSONException; }

    private static void safe(Activity host, CheckedAction action) {
        try {
            action.run();
        } catch (ReflectiveOperationException | RuntimeException | JSONException | LinkageError ignored) {
            Toast.makeText(host, "No se pudo organizar el acceso.", Toast.LENGTH_SHORT).show();
        }
    }
}

