package com.openbubbles.wear.patch;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.DocumentsContract;
import android.widget.Toast;

import androidx.compose.runtime.Composer;
import androidx.compose.ui.platform.AndroidCompositionLocals_androidKt;

import com.localob.messaging.app.settings.SettingRowsKt;
import com.localob.messaging.backend.domain.Chat;

import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDate;

import kotlin.Unit;

public final class ChatExportActivity extends Activity {
    private static final String CHAT_GUID = "chatGuid";
    private static final String DESTINATION = "destination";
    private static final int CREATE_ZIP = 1;
    private ExportJob job;
    private AlertDialog progress;

    public static void settingRow(Chat chat, Composer composer) {
        Context context = (Context) composer.consume(AndroidCompositionLocals_androidKt.getLocalContext());
        SettingRowsKt.SettingLink("Export chat", "Save messages, photos, and videos as a ZIP", null, () -> {
            context.startActivity(new Intent(context, ChatExportActivity.class).putExtra(CHAT_GUID, chat.getGuid()));
            return Unit.INSTANCE;
        }, composer, 0, 4);
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setTitle("Export chat");
        String guid = getIntent().getStringExtra(CHAT_GUID);
        if (guid == null || guid.trim().isEmpty()) {
            complete("The selected conversation is unavailable.");
            return;
        }
        if (getLastNonConfigurationInstance() instanceof ExportJob) {
            job = (ExportJob) getLastNonConfigurationInstance();
            job.attach(this);
        } else if (state == null) {
            Intent picker = new Intent(Intent.ACTION_CREATE_DOCUMENT)
                    .setType("application/zip")
                    .addCategory(Intent.CATEGORY_OPENABLE)
                    .putExtra(Intent.EXTRA_TITLE, "OpenBubbles-chat-" + LocalDate.now() + ".zip");
            try {
                startActivityForResult(picker, CREATE_ZIP);
            } catch (ActivityNotFoundException unavailable) {
                complete("The Android file picker is unavailable.");
            }
        } else {
            Uri destination = state.getParcelable(DESTINATION);
            if (destination != null) startExport(guid, destination);
        }
    }

    @Override protected void onActivityResult(int requestCode, int result, Intent data) {
        super.onActivityResult(requestCode, result, data);
        if (requestCode != CREATE_ZIP) return;
        Uri destination = data == null ? null : data.getData();
        if (result != RESULT_OK || destination == null || !ContentResolver.SCHEME_CONTENT.equals(destination.getScheme())) {
            finish();
            return;
        }
        startExport(getIntent().getStringExtra(CHAT_GUID), destination);
    }

    private void startExport(String guid, Uri destination) {
        job = new ExportJob(getApplicationContext(), guid, destination);
        job.attach(this);
        job.worker.start();
    }

    private void showProgress() {
        progress = new AlertDialog.Builder(this)
                .setTitle("Exporting chat…")
                .setMessage("Saving messages and media to your ZIP file.")
                .setNegativeButton("Cancel", (dialog, button) -> finish())
                .setOnCancelListener(dialog -> finish())
                .show();
        progress.setCanceledOnTouchOutside(false);
    }

    private void complete(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        finish();
    }

    @Override public Object onRetainNonConfigurationInstance() { return job; }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        if (job != null) state.putParcelable(DESTINATION, job.destination);
    }

    @Override protected void onDestroy() {
        if (progress != null) progress.dismiss();
        if (job != null) {
            job.activity = null;
            if (!isChangingConfigurations() && job.result == null) job.worker.interrupt();
        }
        super.onDestroy();
    }

    private static final class ExportJob {
        private final Uri destination;
        private final Thread worker;
        private ChatExportActivity activity;
        private String result;

        ExportJob(Context context, String guid, Uri destination) {
            this.destination = destination;
            Handler main = new Handler(Looper.getMainLooper());
            worker = new Thread(() -> {
                String outcome;
                try {
                    ChatArchive.Summary summary;
                    try (OutputStream output = context.getContentResolver().openOutputStream(destination, "wt")) {
                        if (output == null) throw new IOException("The selected file could not be opened");
                        summary = ChatArchive.write(guid, context.getCacheDir(), output);
                    }
                    ChatArchive.checkInterrupted();
                    outcome = "Saved " + summary.messages + " messages and " + summary.media + " media files.";
                    if (summary.unavailable > 0) outcome += " " + summary.unavailable + " media files were unavailable.";
                } catch (Exception failed) {
                    try {
                        DocumentsContract.deleteDocument(context.getContentResolver(), destination);
                    } catch (Exception unsupported) {
                        // Some providers do not permit deletion of an incomplete document.
                    }
                    outcome = "Couldn’t save the chat ZIP.";
                }
                String finished = outcome;
                main.post(() -> {
                    result = finished;
                    if (activity != null && !activity.isFinishing()) activity.complete(result);
                });
            }, "OpenBubbles chat export");
        }

        void attach(ChatExportActivity activity) {
            this.activity = activity;
            if (result == null) activity.showProgress();
            else activity.complete(result);
        }
    }
}
