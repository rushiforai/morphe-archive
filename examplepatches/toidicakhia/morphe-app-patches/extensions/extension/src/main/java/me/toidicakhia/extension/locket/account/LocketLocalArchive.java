package me.toidicakhia.extension.locket.account;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Toast;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.camera.LocketStreakKeeper;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.friends.LocketFriendInfo;
import me.toidicakhia.extension.locket.history.LocketHistoryBridge;
import me.toidicakhia.extension.locket.history.LocketHistoryMoment;
import me.toidicakhia.extension.locket.ui.LocketUiKit;
import org.json.JSONArray;
import org.json.JSONObject;

/** Explicit, local-only archive of non-secret account data and available own captured photos. */
public final class LocketLocalArchive {
    private static final String TAG = "LocketLocalArchive";
    private static final long MAX_MEDIA_BYTES = 64L * 1024 * 1024;
    private static final Object EXPORT_LOCK = new Object();
    private static boolean exporting;

    private LocketLocalArchive() {}

    public static void initialize(Context context) {
        if (context != null) LocketSettings.markApplied("localAccountArchive");
    }

    /** Hook after native completed-file move; never delays or otherwise alters the upload. */
    public static void archiveCapture(Path path) {
        try {
            if (!LocketSettings.LOCAL_ACCOUNT_ARCHIVE.isActive() || path == null) return;
            File source = path.toFile();
            if (!isOwnCompletedPhoto(source)) return;
            File target = new File(mediaDir(LocketSettings.getAppContext()), safeMediaName(source.getName()));
            if (!target.exists()) {
                try (FileInputStream input = new FileInputStream(source);
                        FileOutputStream output = new FileOutputStream(target)) {
                    copy(input, output, MAX_MEDIA_BYTES);
                } catch (Throwable error) {
                    target.delete();
                    throw error;
                }
            }
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Could not retain an own capture; original file was not changed", error);
        }
    }

    private static File mediaDir(Context context) throws IOException {
        File directory = new File(context.getFilesDir(), "own-photo-archive");
        if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException("Archive directory unavailable");
        return directory;
    }

    static boolean isOwnCompletedPhoto(File source) {
        if (source == null || !source.isFile() || source.length() <= 0) return false;
        File parent = source.getParentFile();
        String name = source.getName().toLowerCase(Locale.US);
        return !name.contains("thumbnail") && !name.endsWith(".pending")
                && (name.contains("-main.") || (parent != null && "media".equals(parent.getName())))
                && !LocketStreakKeeper.isBlankFile(source);
    }

    public static void openSettings(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity)) return;
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("Local account archive")
                .setMessage("Export account/profile labels and observed friend information without session data. " +
                        "ZIP your retained captures plus own History photos that can be downloaded. Missing or unavailable photos are listed, never counted as downloaded.\n\n" +
                        "Optional retention saves own photos captured while enabled into the app's private archive, independently of Auto-save sent moments. It does not download the whole server history.")
                .setPositiveButton("Export ZIP now", null)
                .setNeutralButton("Close", null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> export(activity)));
        dialog.show();
    }

    private static void export(Activity activity) {
        Context application = activity.getApplicationContext();
        synchronized (EXPORT_LOCK) {
            if (exporting) {
                Toast.makeText(activity, "An export is already running", Toast.LENGTH_SHORT).show();
                return;
            }
            exporting = true;
        }
        Toast.makeText(activity, "Preparing local account archive; available own photos may take a while…",
                Toast.LENGTH_LONG).show();
        Thread worker = new Thread(() -> {
            File staged = null;
            try {
                staged = buildArchive(application);
                Uri uri = publish(application, staged);
                if (uri == null) uri = Uri.fromFile(staged);
                Uri result = uri;
                activity.runOnUiThread(() -> {
                    if (LocketUiKit.isActivityAlive(activity)) {
                        Toast.makeText(activity, "Local account archive saved: " + result,
                                Toast.LENGTH_LONG).show();
                    }
                });
            } catch (Throwable error) {
                LocketLogger.w(TAG, "Local account export could not finish", error);
                if (staged != null && !staged.delete()) staged.deleteOnExit();
                activity.runOnUiThread(() -> {
                    if (LocketUiKit.isActivityAlive(activity)) {
                        Toast.makeText(activity, "Local account export failed; no completed archive was published",
                                Toast.LENGTH_LONG).show();
                    }
                });
            } finally {
                synchronized (EXPORT_LOCK) { exporting = false; }
            }
        }, "locket-local-account-export");
        worker.start();
    }

    private static Uri publish(Context context, File staged) throws IOException {
        if (android.os.Build.VERSION.SDK_INT < 29) return null;
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, staged.getName());
        values.put(MediaStore.MediaColumns.MIME_TYPE, "application/zip");
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Locket");
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri uri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        if (uri == null) throw new IOException("Could not create Downloads/Locket archive");
        try {
            try (InputStream input = new FileInputStream(staged);
                    OutputStream output = context.getContentResolver().openOutputStream(uri)) {
                if (output == null) throw new IOException("Could not open the archive destination");
                copy(input, output, MAX_MEDIA_BYTES * 32L);
            }
            ContentValues published = new ContentValues();
            published.put(MediaStore.MediaColumns.IS_PENDING, 0);
            context.getContentResolver().update(uri, published, null, null);
        } catch (Throwable error) {
            context.getContentResolver().delete(uri, null, null);
            throw error;
        } finally {
            staged.delete();
        }
        return uri;
    }

    private static File buildArchive(Context context) throws Exception {
        List<Entry> entries = new ArrayList<>();
        JSONArray failures = new JSONArray();
        JSONArray ownHistory = new JSONArray();
        int downloads = 0;
        File scratch = new File(context.getCacheDir(), "account-export");
        if (!scratch.isDirectory() && !scratch.mkdirs()) throw new IOException("Export scratch directory unavailable");

        List<LocketHistoryMoment> moments = LocketHistoryBridge.getLastIndexedMomentsSnapshot();
        Map<String, LocketHistoryMoment> uniqueOwn = new LinkedHashMap<>();
        for (LocketHistoryMoment moment : moments) {
            if (moment != null && moment.isOwn && !moment.uid.isEmpty() && !uniqueOwn.containsKey(moment.uid)) {
                uniqueOwn.put(moment.uid, moment);
            }
        }
        JSONArray friends = friends();
        for (LocketHistoryMoment moment : uniqueOwn.values()) {
            JSONObject metadata = momentJson(moment);
            ownHistory.put(metadata);
            if (moment.isVideo || moment.thumbnailUrl.isEmpty()) {
                if (moment.isVideo) continue; // This request covers photos, not videos.
                failures.put(new JSONObject().put("uid", moment.uid).put("error", "No available photo URL"));
                metadata.put("download_status", "unavailable");
                continue;
            }
            File remote = new File(scratch, safeMediaName(moment.uid + ".photo"));
            try {
                download(moment.thumbnailUrl, remote);
                entries.add(Entry.file("photos/history/" + safeMediaName(moment.uid + ".jpg"), remote));
                metadata.put("download_status", "downloaded");
                downloads++;
            } catch (Throwable error) {
                metadata.put("download_status", "unavailable");
                failures.put(new JSONObject().put("uid", moment.uid)
                        .put("error", error.getClass().getSimpleName()));
                remote.delete();
            }
        }
        File[] saved = mediaDir(context).listFiles();
        Arrays.sort(saved == null ? new File[0] : saved, Comparator.comparing(File::getName));
        int retained = 0;
        for (File photo : saved == null ? new File[0] : saved) {
            if (!photo.isFile() || photo.length() == 0 || photo.length() > MAX_MEDIA_BYTES) continue;
            entries.add(Entry.file("photos/captured/" + safeMediaName(photo.getName()), photo));
            retained++;
        }

        JSONObject summary = new JSONObject();
        summary.put("format", "locket-local-account-archive-v1");
        summary.put("collected_scope", "Cached account labels and observed friends; retained captures and available History own-photo URLs. Not a complete server export.");
        summary.put("retained_own_capture_count", retained);
        summary.put("downloaded_own_history_photo_count", downloads);
        summary.put("unavailable_download_count", failures.length());
        summary.put("excluded", "Authentication/session files, tokens, passwords and credentials are not exported.");
        entries.add(Entry.bytes("manifest.json", bytes(summary)));
        entries.add(Entry.bytes("account.json", bytes(LocketAccounts.exportMetadata(context))));
        entries.add(Entry.bytes("friends.json", bytes(friends)));
        entries.add(Entry.bytes("own-history.json", bytes(ownHistory)));
        entries.add(Entry.bytes("unavailable-photos.json", bytes(failures)));
        entries.add(Entry.bytes("README.txt", summary.toString(2).getBytes(StandardCharsets.UTF_8)));
        String timestamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
        File target = File.createTempFile("Locket-account-" + timestamp + "-", ".zip", context.getCacheDir());
        boolean success = false;
        try {
            writeZip(target, entries);
            success = true;
            return target;
        } finally {
            for (File file : scratch.listFiles() == null ? new File[0] : scratch.listFiles()) file.delete();
            if (!success) target.delete();
        }
    }

    private static JSONObject momentJson(LocketHistoryMoment moment) throws org.json.JSONException {
        return new JSONObject().put("uid", moment.uid)
                .put("author_uid", moment.authorUid).put("display_name", moment.senderName)
                .put("capture_epoch_seconds", moment.dateSeconds).put("caption", moment.caption)
                .put("is_own", moment.isOwn).put("is_video", moment.isVideo);
    }

    private static JSONArray friends() throws org.json.JSONException {
        JSONArray result = new JSONArray();
        for (LocketFriendInfo.UserRecord user : LocketFriendInfo.exportSnapshot()) {
            result.put(new JSONObject().put("uid", user.uid).put("first_name", user.firstName)
                    .put("last_name", user.lastName).put("username", user.username)
                    .put("display_name", user.originalDisplayName).put("badge", user.badge)
                    .put("celebrity", user.celebrity).put("profile_picture_base_url", stripUrlSecrets(user.profilePictureUrl)));
        }
        return result;
    }

    static String stripUrlSecrets(String value) {
        if (value == null) return "";
        int query = value.indexOf('?');
        if (query >= 0) value = value.substring(0, query);
        int fragment = value.indexOf('#');
        return fragment < 0 ? value : value.substring(0, fragment);
    }

    static String safeMediaName(String raw) {
        String normalized = raw == null ? "unknown" : raw.replaceAll("[^A-Za-z0-9._-]", "_");
        normalized = normalized.replace("..", "_");
        while (normalized.startsWith(".")) normalized = normalized.substring(1);
        if (normalized.isEmpty()) normalized = "unknown";
        return normalized.length() > 160 ? normalized.substring(0, 160) : normalized;
    }

    private static void download(String source, File output) throws IOException {
        Uri uri = Uri.parse(source);
        if (!"https".equalsIgnoreCase(uri.getScheme())) throw new IOException("Only HTTPS own-photo URLs are downloaded");
        HttpURLConnection connection = (HttpURLConnection) new URL(source).openConnection();
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(30000);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("Accept", "image/*");
        try {
            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) throw new IOException("Photo HTTP " + status);
            String type = connection.getContentType();
            if (type != null && !type.startsWith("image/") && !type.startsWith("application/octet-stream")) {
                throw new IOException("URL did not return an image");
            }
            if (connection.getContentLengthLong() > MAX_MEDIA_BYTES) throw new IOException("Photo exceeds 64 MiB");
            try (InputStream input = new BufferedInputStream(connection.getInputStream());
                    FileOutputStream stream = new FileOutputStream(output)) {
                copy(input, stream, MAX_MEDIA_BYTES);
            }
        } finally {
            connection.disconnect();
        }
    }

    private static byte[] bytes(Object json) throws org.json.JSONException {
        if (json instanceof JSONObject) return ((JSONObject) json).toString(2).getBytes(StandardCharsets.UTF_8);
        if (json instanceof JSONArray) return ((JSONArray) json).toString(2).getBytes(StandardCharsets.UTF_8);
        return String.valueOf(json).getBytes(StandardCharsets.UTF_8);
    }

    static void writeZip(File target, List<Entry> entries) throws IOException {
        java.util.Set<String> names = new java.util.HashSet<>();
        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(target))) {
            for (Entry entry : entries) {
                String name = safeMediaName(entry.name.replace('/', '_'));
                if (entry.folder.contains("..") || entry.folder.startsWith("/")
                        || entry.folder.contains("\\")) {
                    throw new IOException("Unsafe archive path");
                }
                if (!names.add(name)) throw new IOException("Duplicate normalized export entry: " + name);
                zip.putNextEntry(new ZipEntry(entry.folder + name));
                if (entry.input != null) {
                    try (InputStream input = new FileInputStream(entry.input)) {
                        copy(input, zip, MAX_MEDIA_BYTES);
                    }
                } else {
                    zip.write(entry.data);
                }
                zip.closeEntry();
            }
        }
    }

    private static long copy(InputStream input, OutputStream output, long limit) throws IOException {
        byte[] buffer = new byte[8192];
        long total = 0;
        int read;
        while ((read = input.read(buffer)) >= 0) {
            total += read;
            if (total > limit) throw new IOException("Media exceeds the allowed export size");
            output.write(buffer, 0, read);
        }
        return total;
    }

    static final class Entry {
        final String name;
        final String folder;
        final byte[] data;
        final File input;
        Entry(String fullName, byte[] data, File input) {
            int separator = fullName.lastIndexOf('/');
            name = separator < 0 ? fullName : fullName.substring(separator + 1);
            folder = separator < 0 ? "" : fullName.substring(0, separator + 1);
            this.data = data;
            this.input = input;
        }
        static Entry bytes(String name, byte[] bytes) { return new Entry(name, bytes, null); }
        static Entry file(String name, File file) { return new Entry(name, null, file); }
    }
}
