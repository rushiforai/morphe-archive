package app.larptok.extension.hub;

import app.larptok.extension.i18n.Tr;
import android.annotation.TargetApi;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import app.larptok.extension.LarptokInfo;
import app.larptok.extension.LarptokLog;
import app.larptok.extension.logs.LogReader;

/**
 * Shows the latest Larptok log lines. They are read from logcat each time the page opens (or
 * on "Aktualisieren"), never recorded in the background, so the log costs nothing while TikTok
 * runs. The text only lives in memory while this page is open.
 */
final class LogsPage extends HubPage {
    static final String TITLE = "Logs";
    private static final int REQUEST_SAVE = 0x4c4f;
    private static final String LOADING = "Lade Logs …";
    private static final String EMPTY =
            "Noch keine Larptok-Logs.\nHier erscheinen Meldungen von Larptok und Abstürze der App.";

    private ScrollView scroll;
    private TextView log;
    private TextView status;
    private String text = "";
    private boolean loading;
    private volatile boolean destroyed;

    LogsPage(LarptokHubActivity activity, Ui ui) {
        super(activity, ui);
    }

    @Override
    String title() {
        return TITLE;
    }

    @Override
    View content() {
        FrameLayout frame = new FrameLayout(activity);

        log = ui.text("", 11, ui.primary);
        log.setTypeface(Typeface.MONOSPACE);
        log.setPadding(ui.dp(12), ui.dp(8), ui.dp(12), ui.dp(8));
        scroll = new ScrollView(activity);
        scroll.addView(log);
        frame.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        status = ui.text(LOADING, 15, ui.secondary);
        status.setGravity(Gravity.CENTER);
        status.setPadding(ui.dp(24), 0, ui.dp(24), 0);
        frame.addView(status, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));

        load();
        return frame;
    }

    @Override
    View actions() {
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setPadding(ui.dp(12), ui.dp(8), ui.dp(12), ui.dp(12));
        bar.addView(ui.button("Aktualisieren", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                load();
            }
        }), weight());
        bar.addView(ui.button("Kopieren", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                copy();
            }
        }), weight());
        bar.addView(ui.button("Herunterladen", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                download();
            }
        }), weight());
        return bar;
    }

    private LinearLayout.LayoutParams weight() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        params.setMargins(ui.dp(4), 0, ui.dp(4), 0);
        return params;
    }

    @Override
    void onDestroy() {
        destroyed = true;
    }

    private void load() {
        if (loading) return;
        loading = true;
        if (text.isEmpty()) {
            status.setText(Tr.t(LOADING));
            status.setVisibility(View.VISIBLE);
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                String result;
                String error = null;
                try {
                    result = LogReader.read().text;
                } catch (Throwable t) {
                    result = "";
                    error = Tr.t("Logs konnten nicht gelesen werden:\n") + t;
                }
                final String loaded = result;
                final String failure = error;
                if (destroyed) return;
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        loading = false;
                        if (destroyed) return;
                        show(loaded, failure);
                    }
                });
            }
        }, "Larptok-Logs").start();
    }

    private void show(String loaded, String failure) {
        text = loaded;
        log.setText(loaded);
        if (failure != null || loaded.isEmpty()) {
            status.setText(failure != null ? failure : Tr.t(EMPTY));
            status.setVisibility(View.VISIBLE);
        } else {
            status.setVisibility(View.GONE);
            scroll.post(new Runnable() {
                @Override
                public void run() {
                    scroll.fullScroll(View.FOCUS_DOWN);
                }
            });
        }
    }

    /** What Copy and Download hand out: versions first, then the log lines. */
    private String export() {
        return LarptokInfo.summary(activity) + "\n" + (text.isEmpty() ? "(keine Logs)\n" : text);
    }

    private void copy() {
        try {
            ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(ClipData.newPlainText("Larptok Logs", export()));
            // Android 13+ confirms copies itself.
            if (Build.VERSION.SDK_INT < 33) toast("Logs kopiert");
        } catch (Throwable t) {
            LarptokLog.e("Could not copy logs", t);
            toast("Kopieren fehlgeschlagen");
        }
    }

    private void download() {
        String name = "larptok-logs-"
                + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date()) + ".txt";
        if (Build.VERSION.SDK_INT >= 29) {
            saveToDownloads(name);
        } else {
            // Before Android 10, writing to Downloads needs a storage permission; let the user pick a place.
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT)
                    .addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("text/plain")
                    .putExtra(Intent.EXTRA_TITLE, name);
            try {
                activity.startActivityForResult(intent, REQUEST_SAVE);
            } catch (Throwable t) {
                LarptokLog.e("Could not open the file picker", t);
                toast("Speichern nicht möglich");
            }
        }
    }

    @TargetApi(29)
    private void saveToDownloads(String name) {
        ContentResolver resolver = activity.getContentResolver();
        Uri uri = null;
        try {
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
            values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null) throw new IllegalStateException("MediaStore returned no uri");
            write(uri);
            toast(Tr.t("Gespeichert in Download/") + name);
        } catch (Throwable t) {
            if (uri != null) {
                try {
                    resolver.delete(uri, null, null);
                } catch (Throwable ignored) {
                }
            }
            LarptokLog.e("Could not save logs", t);
            toast("Speichern fehlgeschlagen");
        }
    }

    private void write(Uri uri) throws Exception {
        OutputStream out = activity.getContentResolver().openOutputStream(uri);
        if (out == null) throw new IllegalStateException("No output stream for " + uri);
        try {
            out.write(export().getBytes("UTF-8"));
        } finally {
            out.close();
        }
    }

    @Override
    void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != REQUEST_SAVE || resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        try {
            write(data.getData());
            toast("Logs gespeichert");
        } catch (Throwable t) {
            LarptokLog.e("Could not save logs", t);
            toast("Speichern fehlgeschlagen");
        }
    }

    private void toast(String message) {
        Toast.makeText(activity, Tr.t(message), Toast.LENGTH_SHORT).show();
    }
}
