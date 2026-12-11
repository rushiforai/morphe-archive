package app.template.extension.zalo.export;

import android.app.Activity;
import android.app.Dialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.DocumentsContract;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedOutputStream;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.Deflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * Writes one chat to the document the user picked, as a ZIP: a background thread reads the chat page by page
 * ({@link ExportMessages}), streams each photo found on the device into {@code media/} and the message HTML to a
 * temporary file, then writes {@code index.html} (header with the final photo counts, messages, footer). A dialog
 * shows the count and a Cancel button. A cancelled or failed export deletes the partial document.
 */
final class ExportJob {
    private static final String TAG = "ExportJob";
    private static final int PAGE_SIZE = 500;

    private final Context appContext;
    private final WeakReference<Activity> activity;
    private final Uri uri;
    private final String threadId;
    private final String chatName;
    private final boolean group;
    private final boolean vi;
    private final AtomicBoolean cancelled = new AtomicBoolean();
    private final Handler main = new Handler(Looper.getMainLooper());
    private Dialog dialog;
    private TextView progress;
    private int photos;
    private int missing;

    private ExportJob(Activity activity, Uri uri, String threadId, String chatName, boolean group, boolean vi) {
        this.appContext = activity.getApplicationContext();
        this.activity = new WeakReference<>(activity);
        this.uri = uri;
        this.threadId = threadId;
        this.chatName = chatName;
        this.group = group;
        this.vi = vi;
    }

    /** Main thread. */
    static void start(Activity activity, Uri uri, String threadId, String chatName, boolean group, boolean vi) {
        ExportJob job = new ExportJob(activity, uri, threadId, chatName, group, vi);
        job.showDialog(activity);
        Thread thread = new Thread(job::run, "nezumi-export-chat");
        thread.setDaemon(true);
        thread.start();
    }

    private void showDialog(Activity host) {
        boolean dark = ZaloUi.isDarkMode(host);
        Dialog created = new Dialog(host);
        created.requestWindowFeature(Window.FEATURE_NO_TITLE);
        created.setCancelable(false);
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(host, 20), dp(host, 22), dp(host, 20), dp(host, 16));
        GradientDrawable background = new GradientDrawable();
        background.setColor(ZaloUi.dialogColor(host, dark));
        background.setCornerRadius(dp(host, 12));
        box.setBackground(background);

        TextView heading = ZaloUi.text(host, vi ? "Đang xuất lịch sử chat" : "Exporting chat", dark);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        heading.setTypeface(android.graphics.Typeface.create(heading.getTypeface(), android.graphics.Typeface.BOLD));
        box.addView(heading, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ProgressBar bar = new ProgressBar(host);
        bar.setIndeterminate(true);
        bar.setIndeterminateTintList(ColorStateList.valueOf(ZaloUi.accentColor(dark)));
        LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(dp(host, 36), dp(host, 36));
        barParams.gravity = Gravity.CENTER_HORIZONTAL;
        barParams.topMargin = dp(host, 14);
        box.addView(bar, barParams);

        progress = ZaloUi.text(host, countText(0), dark);
        progress.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        progress.setTextColor(ZaloUi.secondaryText(dark));
        progress.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        textParams.topMargin = dp(host, 12);
        textParams.bottomMargin = dp(host, 16);
        box.addView(progress, textParams);

        TextView cancel = ZaloUi.button(host, vi ? "Hủy" : "Cancel", false, dark);
        cancel.setOnClickListener(view -> {
            cancelled.set(true);
            cancel.setEnabled(false);
            progress.setText(vi ? "Đang hủy…" : "Cancelling…");
        });
        LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cancelParams.gravity = Gravity.END;
        box.addView(cancel, cancelParams);

        created.setContentView(box);
        Window window = created.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(0x00000000));
        created.show();
        window.setLayout(Math.min(host.getResources().getDisplayMetrics().widthPixels - dp(host, 48), dp(host, 320)),
            ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog = created;
    }

    private String countText(long done) {
        return vi ? "Đã xuất " + done + " tin nhắn" : "Exported " + done + " messages";
    }

    private void run() {
        ContentResolver resolver = appContext.getContentResolver();
        long exported = 0;
        boolean done = false;
        String failure = null;
        File body = null;
        try {
            ExportMessages source = new ExportMessages(threadId, vi);
            TimeZone zone = TimeZone.getDefault();
            SimpleDateFormat time = ExportFormat.format("HH:mm", zone);
            SimpleDateFormat days = ExportFormat.format("yyyy-MM-dd", zone);
            body = File.createTempFile("nezumi-export", ".html", appContext.getCacheDir());
            OutputStream stream = resolver.openOutputStream(uri, "wt");
            if (stream == null) throw new IOException("document cannot be opened");
            try (ZipOutputStream zip = new ZipOutputStream(new BufferedOutputStream(stream, 1 << 16))) {
                zip.setLevel(Deflater.BEST_SPEED);
                try (Writer writer = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(body), StandardCharsets.UTF_8), 1 << 16)) {
                    String lastDay = null;
                    int from = 0;
                    while (!cancelled.get()) {
                        ExportMessages.Page page = source.page(from, PAGE_SIZE);
                        for (ExportFormat.Entry entry : page.entries) {
                            if (ExportFormat.isPhoto(entry.type)) addPhoto(zip, entry);
                            String day = days.format(new Date(entry.timeMillis));
                            if (!day.equals(lastDay)) writer.write(ExportFormat.day(day));
                            lastDay = day;
                            writer.write(ExportFormat.message(entry, group, vi, time));
                            exported++;
                        }
                        from += page.rows;
                        postProgress(exported);
                        if (page.rows < PAGE_SIZE) {
                            done = !cancelled.get();
                            break;
                        }
                    }
                }
                if (done) {
                    zip.putNextEntry(new ZipEntry("index.html"));
                    zip.write(ExportFormat.header(chatName, group, System.currentTimeMillis(), source.count(), photos,
                        missing, vi, zone).getBytes(StandardCharsets.UTF_8));
                    try (InputStream in = new FileInputStream(body)) {
                        copy(in, zip);
                    }
                    zip.write(ExportFormat.footer(exported, vi).getBytes(StandardCharsets.UTF_8));
                    zip.closeEntry();
                }
            }
        } catch (IOException | ReflectiveOperationException | RuntimeException | LinkageError error) {
            NezumiLog.e(Patch.EXPORT_CHAT_HISTORY, TAG, "export failed", error);
            failure = error.getClass().getSimpleName();
            done = false;
        } finally {
            if (body != null && !body.delete()) body.deleteOnExit();
        }
        if (!done) deletePartial(resolver);
        finish(done, failure != null, exported);
    }

    /**
     * Copies the photo of {@code entry} into the ZIP as {@code media/<n>.<ext>} when its local file exists and
     * starts like an image; otherwise counts it as missing. A read failure after the ZIP entry is opened fails
     * the export (the entry cannot be taken back).
     */
    private void addPhoto(ZipOutputStream zip, ExportFormat.Entry entry) throws IOException {
        File file = entry.localPath == null ? null : new File(entry.localPath);
        InputStream in = null;
        byte[] head = new byte[16];
        int length = 0;
        String extension = null;
        try {
            if (file != null && file.isFile()) {
                in = new FileInputStream(file);
                int read;
                while (length < head.length && (read = in.read(head, length, head.length - length)) > 0) length += read;
                extension = ExportFormat.imageExtension(head, length);
            }
        } catch (IOException | SecurityException unreadable) {
            NezumiLog.swallowedOnce(Patch.EXPORT_CHAT_HISTORY, TAG, "photo file unreadable", unreadable);
        }
        if (extension == null) {
            closeQuietly(in);
            missing++;
            return;
        }
        try {
            String name = "media/" + (photos + 1) + "." + extension;
            zip.putNextEntry(new ZipEntry(name));
            zip.write(head, 0, length);
            copy(in, zip);
            zip.closeEntry();
            photos++;
            entry.photo = name;
        } finally {
            closeQuietly(in);
        }
    }

    private static void copy(InputStream in, OutputStream out) throws IOException {
        byte[] buffer = new byte[1 << 16];
        int read;
        while ((read = in.read(buffer)) > 0) out.write(buffer, 0, read);
    }

    private static void closeQuietly(InputStream in) {
        if (in == null) return;
        try {
            in.close();
        } catch (IOException ignored) {
            // Read-only stream.
        }
    }

    private void deletePartial(ContentResolver resolver) {
        try {
            DocumentsContract.deleteDocument(resolver, uri);
        } catch (Exception failure) {
            NezumiLog.swallowed(Patch.EXPORT_CHAT_HISTORY, TAG, "deleting the partial export failed", failure);
        }
    }

    private void postProgress(long exported) {
        main.post(() -> {
            if (progress != null && !cancelled.get()) progress.setText(countText(exported));
        });
    }

    private void finish(boolean done, boolean failed, long exported) {
        main.post(() -> {
            try {
                Activity host = activity.get();
                if (dialog != null && dialog.isShowing() && host != null && !host.isDestroyed()) dialog.dismiss();
            } catch (RuntimeException ignored) {
                // The window is already gone with its activity.
            }
            String message;
            if (done) message = vi ? "Đã xuất " + exported + " tin nhắn" : "Exported " + exported + " messages";
            else if (failed) message = vi ? "Không thể xuất lịch sử chat" : "Could not export the chat";
            else message = vi ? "Đã hủy xuất lịch sử chat" : "Export cancelled";
            Toast.makeText(appContext, message, Toast.LENGTH_LONG).show();
        });
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
