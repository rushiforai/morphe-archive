package app.morphe.extension.mapsautomotive.patches;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Utils;

/**
 * The 3D models for {@link VehicleIcon}, kept on the head unit: Google's car, SUV and truck, and the cars that the
 * project's own server offers ({@link Model}; the server of the problem reports, so a build without one has Google's
 * three only). Only the chosen one is downloaded, once.
 * <p>
 * Maps' own download takes the list its server names at that moment and the model anew for every map, and says nothing
 * when that fails. Here Maps gets both from the head unit whenever it wants to download them ({@link #give}), so it needs
 * no internet for the icon later. Its list is always ours ({@link #mapsList}): Google's list has a size, a direction and
 * lights that do not fit this Maps. Maps reads the list once in a process, so the cars of the server share two places in it
 * ({@link #OWN}) and a car added to the server later needs neither a restart nor a new patch.
 */
final class VehicleModels {
    private static final String TAG = "MorpheVehicleIcon";
    private static final String GOOGLE = "https://ssl.gstatic.com/maps/chevrons/";
    /** Public static files; the app key is not sent. */
    private static final String SERVER = ReportPatch.URL + "/vehicles/", SERVER_LIST = "models.json";
    /**
     * The names in Maps' list, and in its store, of whichever car of the server is chosen, and their file. Two, used in
     * turn: a map keeps the model it has when the next one has the same name.
     */
    static final String[] OWN = {"morphe_vehicle", "morphe_vehicle_2"};
    private static final String OWN_FILE = "fbx/morphe_vehicle.fbx";
    private static final String DIRECTORY = "morphe_vehicle_icon", LIST = "server_models.json";
    /** Maps' folder for the model in use and its name of list 1, the version the patch writes in Maps' store. */
    private static final String MAPS_DIRECTORY = "customchevron", MAPS_LIST = "manifest_1.json";
    /** Maps' names of the files it downloads: the list, and the model with or without "temp_". */
    private static final String MAPS_NEW_LIST = "temp_manifest_", MAPS_MODEL = "model.fbx";
    /**
     * The model's longest side in dp, before Maps' own factor of 0.4 to 1 for the zoom and the tilt; 60 is the size of
     * Maps' own marker. A real car is longer for its width than Google's three, so it gets a little more.
     */
    static final int SIZE_DP = 60, OWN_SIZE_DP = 66;
    /**
     * Stands the models on their wheels with the front in the driving direction. Maps takes the points as the files hold
     * them, front +X and top +Z (seen on the Dolphin); "Z_UP" makes the top Maps' own Y first.
     */
    static final String BASIS = "Z_UP", DIRECTION = "rotX 90 rotY -90 rotZ 0";
    private static final byte[] MODEL_START = "Kaydara FBX Binary".getBytes(StandardCharsets.US_ASCII);
    private static final int CONNECT_TIMEOUT_MS = 15_000, READ_TIMEOUT_MS = 20_000, MAX_BYTES = 4 * 1024 * 1024;
    /** After a failure without an answer, as before the car's internet is up. The last one repeats. */
    private static final long[] RETRY_SECONDS = {15, 60, 300, 900};
    private static final int MAX_OFFERED = 60;

    /** The models that are whole and on the head unit, by {@link #key}; what is in here stays usable while Maps runs. */
    private static final Map<String, File> kept = new ConcurrentHashMap<>();
    /** The cars in the server's list, as last read from the server or from the copy on the head unit; null before that. */
    private static volatile List<Model> offered;
    // Guarded by the class.
    private static ScheduledExecutorService worker;
    private static Future<?> next;
    /** Failures in a row since the last {@link #prepare}. */
    private static volatile int failures;
    // For the report.
    private static volatile int tries, listsGiven, modelsGiven;
    private static volatile String error, lastGiven, serverList = "not asked";
    private static volatile boolean unusable;

    private VehicleModels() {
    }

    /** The answer is not a file that can be used: asking again does not help. */
    private static final class Unusable extends Exception {
        Unusable(String message) {
            super(message);
        }
    }

    /** A car in the server's list. */
    static final class Model {
        private static final Pattern ID = Pattern.compile("[a-z0-9_]{3,40}"), FILE = Pattern.compile("[A-Za-z0-9_-]{1,60}\\.fbx"),
                SHA_256 = Pattern.compile("[0-9a-f]{64}");
        final String id, english, thai, spanish, file, sha256;
        final int bytes;

        private Model(String id, String english, String thai, String spanish, String file, int bytes, String sha256) {
            this.id = id;
            this.english = english;
            this.thai = thai;
            this.spanish = spanish;
            this.file = file;
            this.bytes = bytes;
            this.sha256 = sha256;
        }

        /** Null when a value is missing or not as the server writes it. */
        static Model from(JSONObject entry) {
            if (entry == null) return null;
            Model model = new Model(entry.optString("id"), entry.optString("en").trim(), entry.optString("th").trim(),
                    entry.optString("es").trim(), entry.optString("file"), entry.optInt("bytes"), entry.optString("sha256"));
            boolean right = ID.matcher(model.id).matches() && !Arrays.asList(VehicleIcon.GOOGLE_ICONS).contains(model.id) && isLabel(model.english) && isLabel(model.thai)
                    && (model.spanish.isEmpty() || isLabel(model.spanish))
                    && FILE.matcher(model.file).matches() && model.bytes > 0 && model.bytes <= MAX_BYTES && SHA_256.matcher(model.sha256).matches();
            return right ? model : null;
        }

        private static boolean isLabel(String text) {
            return !text.isEmpty() && text.length() <= 40;
        }

        JSONObject toJson() throws JSONException {
            return new JSONObject().put("id", id).put("en", english).put("th", thai).put("es", spanish)
                    .put("file", file).put("bytes", bytes).put("sha256", sha256);
        }

        String label(AppLanguage.Language language) {
            return language.choose(english, thai, spanish.isEmpty() ? english : spanish);
        }

        /** Whether this is the same car with the same file and names as [other]. */
        boolean same(Model other) {
            return other != null && id.equals(other.id) && file.equals(other.file) && sha256.equals(other.sha256)
                    && english.equals(other.english) && thai.equals(other.thai) && spanish.equals(other.spanish);
        }
    }

    /** Google's file of its model [icon]. */
    private static String googleFile(String icon) {
        return "fbx/" + icon.toLowerCase(Locale.ROOT) + ".fbx";
    }

    /** The file name on the head unit: a changed model of the server gets another. */
    static String key(String icon, Model own) {
        return own == null ? icon + ".fbx" : own.id + "-" + own.sha256.substring(0, 8) + ".fbx";
    }

    /** Whether the chosen model is on the head unit. */
    static boolean ready(Context context) {
        VehicleIcon.Choice choice = VehicleIcon.choice(context);
        return kept.containsKey(key(choice.icon, choice.own));
    }

    /** Whether the answer was a file that can't be used. The next map start or choice asks again. */
    static boolean unusable() {
        return unusable;
    }

    static int modelsGiven() {
        return modelsGiven;
    }

    /** Checks the chosen model's file and downloads it when needed, in the background; {@link VehicleIcon#modelsReady} follows. */
    static void prepare(Context context) {
        // Before the lock, which a copy for Maps may hold: this runs on the main thread.
        if (ready(context)) return;
        synchronized (VehicleModels.class) {
            failures = 0;
            later(context, 0);
        }
    }

    private static synchronized ScheduledExecutorService worker() {
        if (worker == null) {
            worker = Executors.newSingleThreadScheduledExecutor(runnable -> {
                Thread thread = new Thread(runnable, TAG);
                thread.setDaemon(true);
                return thread;
            });
        }
        return worker;
    }

    private static synchronized void later(Context context, long seconds) {
        if (next != null) next.cancel(false);
        next = worker().schedule(() -> attempt(context), seconds, TimeUnit.SECONDS);
    }

    private static void attempt(Context context) {
        VehicleIcon.Choice choice = VehicleIcon.choice(context);
        if (!VehicleIcon.wanted(context) || ready(context)) return;
        int now = ++tries;
        unusable = false;
        String key = key(choice.icon, choice.own);
        try {
            File file = keep(new File(context.getFilesDir(), DIRECTORY), choice.icon, choice.own);
            // An older list in Maps' folder must not be read before ours is there.
            File maps = mapsListFile(context);
            byte[] ours = mapsList();
            if (!maps.isFile() || !Arrays.equals(read(maps), ours)) write(maps, ours, true);
            error = null;
            kept.put(key, file);
            ReportLog.i(TAG, "model on the head unit: " + key + " (try " + now + ")");
            Utils.runOnMainThread(VehicleIcon::modelsReady);
        } catch (Unusable problem) {
            error = problem.getMessage();
            unusable = true;
            ReportLog.w(TAG, "the model can't be used: " + error);
        } catch (IOException | JSONException | RuntimeException problem) {
            error = problem.toString();
            // Another choice in the meantime has its own attempt waiting.
            if (!key.equals(currentKey(context))) return;
            long wait = RETRY_SECONDS[Math.min(++failures, RETRY_SECONDS.length) - 1];
            ReportLog.w(TAG, "model not there (try " + now + ", again in " + wait + " s): " + error);
            later(context, wait);
        }
    }

    private static String currentKey(Context context) {
        VehicleIcon.Choice choice = VehicleIcon.choice(context);
        return key(choice.icon, choice.own);
    }

    // ---- The server's list ----

    /** Whether this build has a server that offers more cars. */
    static boolean hasServer() {
        return ReportPatch.configured();
    }

    /** The cars of the server that are known now: from the last answer, else the copy on the head unit. */
    static List<Model> offered(Context context) {
        List<Model> known = offered;
        if (known == null) {
            known = Collections.emptyList();
            File copy = new File(new File(context.getFilesDir(), DIRECTORY), LIST);
            if (hasServer() && copy.isFile()) {
                try {
                    known = modelsIn(read(copy));
                } catch (IOException | Unusable damaged) {
                    ReportLog.w(TAG, "the kept list is damaged: " + damaged.getMessage());
                }
            }
            offered = known;
        }
        return known;
    }

    /** Asks the server for its list in the background; [done] follows on the main thread, true with an answer. */
    static void askServer(Context context, Consumer<Boolean> done) {
        worker().execute(() -> {
            boolean answered = false;
            try {
                byte[] body = download(SERVER, SERVER_LIST);
                List<Model> models = modelsIn(body);
                offered = models;
                serverList = models.size() + " cars";
                answered = true;
                File directory = new File(context.getFilesDir(), DIRECTORY);
                if (directory.isDirectory() || directory.mkdirs()) write(new File(directory, LIST), body, false);
            } catch (IOException | Unusable | RuntimeException problem) {
                // A list that was read but not kept still counts.
                if (!answered) serverList = problem.toString();
                ReportLog.w(TAG, "the server's list: " + problem);
            }
            boolean result = answered;
            Utils.runOnMainThread(() -> done.accept(result));
        });
    }

    /** The cars in the server's list; an entry that is not right is left out. */
    static List<Model> modelsIn(byte[] body) throws Unusable {
        List<Model> models = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        try {
            JSONArray entries = new JSONObject(new String(body, StandardCharsets.UTF_8)).getJSONArray("models");
            for (int i = 0; i < entries.length() && models.size() < MAX_OFFERED; i++) {
                Model model = Model.from(entries.optJSONObject(i));
                if (model != null && ids.add(model.id)) models.add(model);
            }
        } catch (JSONException problem) {
            throw new Unusable("the list can't be read: " + problem.getMessage());
        }
        return Collections.unmodifiableList(models);
    }

    // ---- Files ----

    private static File mapsListFile(Context context) {
        return new File(context.getDir(MAPS_DIRECTORY, Context.MODE_PRIVATE), MAPS_LIST);
    }

    /** The model's file in [directory], downloaded first when it is missing or damaged. */
    private static File keep(File directory, String icon, Model own) throws IOException, Unusable {
        if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException("no folder " + directory.getName());
        File file = new File(directory, key(icon, own));
        if (file.isFile() && problem(read(file), own) == null) return file;
        byte[] body = own == null ? download(GOOGLE, googleFile(icon)) : download(SERVER, own.file);
        String problem = problem(body, own);
        if (problem != null) throw new Unusable((own == null ? icon : own.file) + " " + problem + " (" + body.length + " bytes)");
        write(file, body, true);
        // The server's earlier file of the same car.
        File[] all = own == null ? null : directory.listFiles((folder, name) -> name.startsWith(own.id + "-") && !name.equals(file.getName()));
        if (all != null) for (File old : all) {
            kept.remove(old.getName());
            if (!old.delete()) ReportLog.w(TAG, old.getName() + " not deleted");
        }
        return file;
    }

    /** Why [body] is not the model, or null. A file of the server must be the one in its list. */
    private static String problem(byte[] body, Model own) {
        if (!isModel(body)) return "is no FBX model";
        return own != null && (body.length != own.bytes || !own.sha256.equals(sha256(body))) ? "is not the file in the list" : null;
    }

    private static String sha256(byte[] body) {
        try {
            StringBuilder text = new StringBuilder();
            for (byte value : MessageDigest.getInstance("SHA-256").digest(body)) text.append(String.format("%02x", value));
            return text.toString();
        } catch (NoSuchAlgorithmException never) {
            throw new IllegalStateException(never);
        }
    }

    /**
     * The list as Maps gets it: Google's three and the places of the server's cars. Without lights in the list Maps uses its
     * own, which both shine from above, so that the roof is the brightest part.
     */
    static byte[] mapsList() throws JSONException {
        JSONArray entries = new JSONArray();
        for (String icon : VehicleIcon.GOOGLE_ICONS) entries.put(entry(icon, googleFile(icon), SIZE_DP));
        for (String own : OWN) entries.put(entry(own, OWN_FILE, OWN_SIZE_DP));
        return new JSONObject().put("models", entries).toString().getBytes(StandardCharsets.UTF_8);
    }

    private static JSONObject entry(String name, String file, int size) throws JSONException {
        return new JSONObject().put("name", name).put("filename", file).put("scale", String.valueOf(size)).put("modelBasis", BASIS)
                .put("transform", DIRECTION).put("animations", new JSONArray(Arrays.asList("idle", "drive", "left", "right")));
    }

    static boolean isModel(byte[] body) {
        return body.length > 1024 && Arrays.equals(Arrays.copyOf(body, MODEL_START.length), MODEL_START);
    }

    /** [name] from {@link #GOOGLE} or {@link #SERVER}. */
    private static byte[] download(String from, String name) throws IOException, Unusable {
        HttpURLConnection connection = (HttpURLConnection) new URL(from + name).openConnection();
        try {
            // A Wi-Fi sign-in page or another host must not answer for it.
            connection.setInstanceFollowRedirects(false);
            connection.setUseCaches(false);
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            // Without compression the length tells whether the file is whole.
            connection.setRequestProperty("Accept-Encoding", "identity");
            if (from.equals(SERVER)) connection.setRequestProperty("User-Agent", "MapsCar/" + Utils.getPatchesReleaseVersion());
            int status = connection.getResponseCode();
            if (status >= 400 && status < 500 && status != 408 && status != 429) throw new Unusable("HTTP " + status + " for " + name);
            if (status != 200) throw new IOException("HTTP " + status + " for " + name);
            byte[] body;
            try (InputStream in = connection.getInputStream()) {
                body = UpdateCheck.readAll(in, MAX_BYTES);
            }
            if (body == null) throw new Unusable(name + " is over " + MAX_BYTES + " bytes");
            long length = connection.getContentLengthLong();
            if (length >= 0 && body.length != length) throw new IOException("got " + body.length + " of " + length + " bytes of " + name);
            return body;
        } finally {
            connection.disconnect();
        }
    }

    private static byte[] read(File file) throws IOException {
        try (InputStream in = new FileInputStream(file)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream((int) file.length());
            byte[] buffer = new byte[16 * 1024];
            for (int count; (count = in.read(buffer)) > 0; ) out.write(buffer, 0, count);
            return out.toByteArray();
        }
    }

    /** Whole or not at all; with [sync] also when the head unit loses power. */
    private static void write(File file, byte[] body, boolean sync) throws IOException {
        File part = new File(file.getPath() + ".part");
        try (FileOutputStream out = new FileOutputStream(part)) {
            out.write(body);
            if (sync) out.getFD().sync();
        }
        Files.move(part.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE);
    }

    /**
     * Maps wants to download [url] to [name] in [directory]. True when the file is there now, from the head unit; false when
     * it is none of ours. A failed copy is thrown: Maps then keeps the arrow, as after a failed download.
     */
    static synchronized boolean give(String url, String name, File directory) {
        boolean newList = name.startsWith(MAPS_NEW_LIST);
        File file = null;
        if (!newList) {
            if (!name.endsWith(MAPS_MODEL)) return false;
            if (url.endsWith(OWN_FILE)) {
                VehicleIcon.Choice choice = VehicleIcon.choice(Utils.getContext());
                file = choice.own != null ? kept.get(key(choice.icon, choice.own)) : null;
                // Google has no such file to ask for.
                if (file == null) throw new IllegalStateException("the chosen car is not on the head unit yet");
            } else {
                for (String icon : VehicleIcon.GOOGLE_ICONS) if (url.endsWith(googleFile(icon))) file = kept.get(key(icon, null));
                if (file == null) return false;
            }
        }
        String given = newList ? "the list" : file.getName();
        try {
            // Maps asks for these again at every start of a map.
            write(new File(directory, name), newList ? mapsList() : read(file), false);
        } catch (IOException | JSONException problem) {
            error = given + " not given to Maps: " + problem;
            ReportLog.w(TAG, error);
            throw new IllegalStateException(error, problem);
        }
        error = null;
        if (newList) listsGiven++;
        else modelsGiven++;
        lastGiven = given;
        ReportLog.i(TAG, "Maps got " + given);
        return true;
    }

    /** The size and direction of [icon] in the list that Maps has now, or why there is none. */
    private static Object inMapsList(Context context, String icon) {
        try {
            JSONArray entries = new JSONObject(new String(read(mapsListFile(context)), StandardCharsets.UTF_8)).getJSONArray("models");
            for (int i = 0; i < entries.length(); i++) {
                JSONObject entry = entries.getJSONObject(i);
                if (!icon.equals(entry.optString("name"))) continue;
                return new JSONObject().put("scale", entry.opt("scale")).put("transform", entry.opt("transform"))
                        .put("lights", entry.has("lights")).put("basis", entry.opt("modelBasis"));
            }
            return "not in the list";
        } catch (IOException | JSONException problem) {
            return "no list: " + problem.getClass().getSimpleName();
        }
    }

    static JSONObject report(Context context) throws JSONException {
        VehicleIcon.Choice choice = VehicleIcon.choice(context);
        String icon = choice.mapsName;
        JSONObject files = new JSONObject();
        File[] all = new File(context.getFilesDir(), DIRECTORY).listFiles();
        if (all != null) for (File file : all) files.put(file.getName(), file.length());
        return new JSONObject()
                .put("ready", ready(context))
                .put("wanted_file", icon.isEmpty() ? JSONObject.NULL : key(choice.icon, choice.own))
                .put("server_list", hasServer() ? serverList : JSONObject.NULL)
                .put("tries", tries)
                .put("error", error != null ? error : JSONObject.NULL)
                .put("file_bytes", files)
                .put("in_maps_list", icon.isEmpty() ? JSONObject.NULL : inMapsList(context, icon))
                .put("lists_given", listsGiven)
                .put("models_given", modelsGiven)
                .put("last_given", lastGiven != null ? lastGiven : JSONObject.NULL);
    }
}
