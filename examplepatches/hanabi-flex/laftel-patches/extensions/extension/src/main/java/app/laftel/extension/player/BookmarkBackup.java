package app.laftel.extension.player;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import org.json.JSONException;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import app.laftel.extension.shared.Utils;

/**
 * Backup and restore of the playback bookmarks for the patch settings screen's import/export
 * popup: the JSON document of {@link Bookmarks#toJson} goes to the clipboard or a file the user
 * picks, and a file's text comes back to the popup's text box ({@link TextSink}). The popup's
 * 저장 replaces the bookmarks with the box's text ({@link Bookmarks#replace}).
 *
 * <p>Files go through the system document picker. Its result comes back to a headless platform
 * fragment ({@link ResultFragment}) of the current activity, so no activity of the app is changed
 * and no manifest entry is needed. The fragment is not restored when the activity is recreated
 * while the picker is open (MainActivity calls {@code super.onCreate(null)}), and the result is
 * then lost: the user repeats the action. File reads and writes run on a background thread
 * (cloud providers may block on the network).
 */
@SuppressWarnings("deprecation") // Platform fragments: still present, and need no AndroidX.
public final class BookmarkBackup {

    private static final String FRAGMENT_TAG = "app.laftel.extension.bookmark_backup";
    private static final int REQUEST_EXPORT = 0x4C42;
    private static final int REQUEST_IMPORT = 0x4C43;
    /** Backups are small; a larger file is not a bookmark backup. */
    private static final int MAX_FILE_BYTES = 4 * 1024 * 1024;

    /** Receives the text of an imported file (the popup's text box). Main thread. */
    public interface TextSink {
        void onText(String text);
    }

    /** Weak: the popup keeps its sink while it is open. */
    private static java.lang.ref.WeakReference<TextSink> sink = new java.lang.ref.WeakReference<>(null);
    /** The text the export picker writes once a file is chosen. */
    private static String pendingExport;

    private BookmarkBackup() {
    }

    // ---- clipboard ----

    public static void copyToClipboard(Context context, String json) {
        try {
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(ClipData.newPlainText("라프텔 북마크", json));
            Utils.logInfo("Bookmarks: copied the backup text to the clipboard");
            toast(context, "JSON을 복사했습니다.");
        } catch (Throwable ex) {
            Utils.logException("Bookmarks: copy failure", ex);
            toast(context, "복사하지 못했습니다.");
        }
    }

    /** Toast for a text that is not a bookmark backup. */
    public static void notABackup(Context context, JSONException ex) {
        Utils.logDebug("Bookmarks: not a backup (" + ex.getMessage() + ")");
        toast(context, "북마크 백업 JSON이 아닙니다.");
    }

    // ---- files ----

    /** Forgets the sink when its popup closes (a file read still running then is dropped). */
    public static void clearSink(TextSink target) {
        if (sink.get() == target) sink = new java.lang.ref.WeakReference<>(null);
    }

    /** Writes the given backup text to a file the user picks. */
    public static void exportFile(Activity activity, String json) {
        pendingExport = json;
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        String date = new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(new Date());
        intent.putExtra(Intent.EXTRA_TITLE, "laftel-bookmarks-" + date + ".json");
        start(activity, intent, REQUEST_EXPORT);
    }

    /** Reads a file the user picks; its text goes to the sink (not applied until 저장). */
    public static void importFile(Activity activity, TextSink target) {
        sink = new java.lang.ref.WeakReference<>(target);
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        // Providers label .json files differently (application/json, text/plain, octet-stream).
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                "application/json", "text/plain", "text/json", "application/octet-stream"});
        start(activity, intent, REQUEST_IMPORT);
    }

    private static void start(Activity activity, Intent intent, int request) {
        try {
            FragmentManager manager = activity.getFragmentManager();
            Fragment fragment = manager.findFragmentByTag(FRAGMENT_TAG);
            if (!(fragment instanceof ResultFragment)) {
                fragment = new ResultFragment();
                manager.beginTransaction().add(fragment, FRAGMENT_TAG).commitNow();
            }
            fragment.startActivityForResult(intent, request);
        } catch (android.content.ActivityNotFoundException ex) {
            Utils.logException("Bookmarks: no document picker", ex);
            toast(activity, "파일 선택 화면을 열 수 없습니다. JSON 복사·붙여넣기를 써 주세요.");
        } catch (Throwable ex) {
            Utils.logException("Bookmarks: document picker failure", ex);
            toast(activity, "파일 선택 화면을 열 수 없습니다. JSON 복사·붙여넣기를 써 주세요.");
        }
    }

    static void onResult(Context context, int request, int result, Intent data) {
        Uri uri = data == null ? null : data.getData();
        if (result != Activity.RESULT_OK || uri == null) return; // Cancelled.
        Context app = context.getApplicationContext();
        if (request == REQUEST_EXPORT) {
            String json = pendingExport != null ? pendingExport : Bookmarks.toJson();
            pendingExport = null;
            background(() -> writeFile(app, uri, json));
        } else if (request == REQUEST_IMPORT) {
            background(() -> readFile(app, uri));
        }
    }

    private static void background(Runnable work) {
        Thread thread = new Thread(() -> {
            try {
                work.run();
            } catch (Throwable ex) {
                Utils.logException("Bookmarks: backup file failure", ex);
            }
        }, "LaftelPatches-bookmarks");
        thread.start();
    }

    /** Background thread. */
    private static void writeFile(Context context, Uri uri, String json) {
        try (OutputStream out = context.getContentResolver().openOutputStream(uri, "wt")) {
            if (out == null) throw new IllegalStateException("no output stream");
            out.write(json.getBytes(StandardCharsets.UTF_8));
            Utils.logInfo("Bookmarks: exported the backup text to a file");
            toast(context, "파일로 내보냈습니다.");
        } catch (Throwable ex) {
            Utils.logException("Bookmarks: export failure", ex);
            toast(context, "파일에 쓰지 못했습니다.");
        }
    }

    /** Background thread; the text goes to the popup on the main thread. */
    private static void readFile(Context context, Uri uri) {
        String json;
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) throw new IllegalStateException("no input stream");
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            int read;
            while ((read = in.read(chunk)) != -1) {
                buffer.write(chunk, 0, read);
                if (buffer.size() > MAX_FILE_BYTES) {
                    toast(context, "북마크 백업 파일이 아닙니다 (너무 큼).");
                    return;
                }
            }
            json = new String(buffer.toByteArray(), StandardCharsets.UTF_8);
        } catch (Throwable ex) {
            Utils.logException("Bookmarks: import read failure", ex);
            toast(context, "파일을 읽지 못했습니다.");
            return;
        }
        String text = json;
        Utils.runOnMainThread(() -> {
            TextSink target = sink.get();
            if (target == null) {
                toast(context, "가져오기 창이 닫혀 있어 불러온 내용을 버렸습니다.");
                return;
            }
            try {
                Bookmarks.validate(text);
            } catch (JSONException ex) {
                notABackup(context, ex);
                return;
            }
            Utils.logInfo("Bookmarks: read a backup file into the popup");
            target.onText(text);
            toast(context, "파일을 불러왔습니다. 저장을 눌러야 적용됩니다.");
        });
    }

    /** From any thread. */
    private static void toast(Context context, String text) {
        Context app = context.getApplicationContext();
        Utils.runOnMainThread(() -> Toast.makeText(app, text, Toast.LENGTH_LONG).show());
    }

    /** Receives the document picker's result. Public with a no-argument constructor: the platform recreates it. */
    public static final class ResultFragment extends Fragment {
        public ResultFragment() {
        }

        @Override
        public void onActivityResult(int requestCode, int resultCode, Intent data) {
            try {
                Context context = getActivity() != null ? getActivity() : Utils.getContext();
                if (context != null) onResult(context, requestCode, resultCode, data);
            } catch (Throwable ex) {
                Utils.logException("Bookmarks: picker result failure", ex);
            }
        }
    }
}
