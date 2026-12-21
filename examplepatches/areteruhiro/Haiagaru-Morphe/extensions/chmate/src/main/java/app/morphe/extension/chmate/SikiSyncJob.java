package app.morphe.extension.chmate;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.AtomicFile;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.CheckBox;
import android.widget.EditText;
import android.text.InputType;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

/** Periodically exchanges thread history, favorites and read positions through Haiagaru's MEGA account. */
public final class SikiSyncJob extends JobService {
    private static final String PREFS = "haiagaru.siki-mega-sync";
    private static final String ENABLED = "enabled";
    private static final String STARTUP = "startup";
    private static final String HOURS = "hours";
    private static final String MINUTES = "minutes";
    private static final String LAST_SYNC = "lastSync";
    private static final String LAST_SOURCE = "lastSource";
    private static final String LAST_RESULT = "lastResult";
    private static final String LAST_ATTEMPT = "lastAttempt";
    // The current PC uploader uses a timestamp; Android adds a four-digit random suffix.
    private static final java.util.regex.Pattern PC_FILE =
            java.util.regex.Pattern.compile("haiagaru-siki-sync-[0-9]{13}[.]v2[.]json");
    private static final java.util.regex.Pattern PHONE_FILE =
            java.util.regex.Pattern.compile("haiagaru-siki-sync-[0-9]{13}-[a-f0-9]{4}[.]v2[.]json");
    private static final int JOB_ID = 0x53494b49;
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "Haiagaru-Siki-MEGA");
        thread.setDaemon(true);
        return thread;
    });

    private volatile Future<?> current;
    private volatile AtomicBoolean stopped;

    static void settings(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        SharedPreferences prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (20 * activity.getResources().getDisplayMetrics().density);
        content.setPadding(padding, padding / 2, padding, 0);

        TextView description = new TextView(activity);
        description.setText("PC版Sikiプラグインと同じMEGAアカウントを使い、スレの閲覧履歴・お気に入り・既読レス位置を自動同期します。お気に入りは追加し、既存の★段階は大きい方を反映します。削除は他端末へ伝えません。レス本文、Cookie、投稿履歴は同期しません。");
        content.addView(description);

        TextView state = new TextView(activity);
        state.setPadding(0, padding / 2, 0, padding / 2);
        if (!HaiagaruMegaSync.enabled(activity)) {
            state.setText("MEGAバックアップ・同期の追加パッチが必要です。");
        } else if (!HaiagaruMegaSession.hasSession(activity)) {
            state.setText("既存のMEGAアカウントへログインしてください。");
        } else {
            state.setText("既存のMEGAログインを使用します。パスワードは再保存しません。");
        }
        content.addView(state);

        TextView lastSync = new TextView(activity);
        long completedAt = prefs.getLong(LAST_SYNC, 0);
        if (completedAt > 0) {
            String date = java.text.DateFormat.getDateTimeInstance().format(new java.util.Date(completedAt));
            lastSync.setText("前回の同期（このスマホ） " + date + "\n取得した共有データの同期元 " +
                    prefs.getString(LAST_SOURCE, "不明"));
        } else {
            lastSync.setText("前回の同期（このスマホ） 記録なし");
        }
        content.addView(lastSync);
        long lastAttempt = prefs.getLong(LAST_ATTEMPT, 0);
        if (lastAttempt > 0) {
            TextView result = new TextView(activity);
            result.setText("最終同期結果 " + java.text.DateFormat.getDateTimeInstance()
                    .format(new java.util.Date(lastAttempt)) + "\n" + prefs.getString(LAST_RESULT, ""));
            content.addView(result);
        }

        Button megaSettings = new Button(activity);
        megaSettings.setText("既存のMEGA設定・ログインを開く");
        megaSettings.setOnClickListener(v -> {
            BackupSettingsActivity.open(activity, true);
        });
        content.addView(megaSettings);

        CheckBox periodic = new CheckBox(activity);
        periodic.setText("定期同期する");
        periodic.setChecked(prefs.getBoolean(ENABLED, false));
        content.addView(periodic);
        CheckBox startup = new CheckBox(activity);
        startup.setText("アプリ起動時にも同期する");
        startup.setChecked(prefs.getBoolean(STARTUP, false));
        content.addView(startup);
        EditText interval = new EditText(activity);
        interval.setInputType(InputType.TYPE_CLASS_NUMBER);
        interval.setHint("同期間隔（分、15〜1440）");
        interval.setText(Integer.toString(prefs.getInt(MINUTES, prefs.getInt(HOURS, 6) * 60)));
        interval.setEnabled(periodic.isChecked());
        periodic.setOnCheckedChangeListener((button, checked) -> interval.setEnabled(checked));
        content.addView(interval);

        Button openCached = new Button(activity);
        openCached.setText("同期したスレ／板（全体）");
        openCached.setEnabled(cacheFile(activity).isFile());
        openCached.setOnClickListener(v -> SikiSyncOrigins.show(activity, "siki-sync-data.v2.json", "同期したスレ／板（全体）"));
        content.addView(openCached);
        Button sent = new Button(activity);
        sent.setText("送信したスレ／板");
        sent.setOnClickListener(v -> SikiSyncOrigins.show(activity, SikiSyncOrigins.SENT, "送信したスレ／板"));
        content.addView(sent);
        Button received = new Button(activity);
        received.setText("PC側から受信したスレ／板");
        received.setOnClickListener(v -> SikiSyncOrigins.show(activity, SikiSyncOrigins.RECEIVED, "PC側から受信したスレ／板"));
        content.addView(received);
        Button remove = new Button(activity);
        remove.setText("従来の統合ファイルを削除");
        remove.setEnabled(HaiagaruMegaSync.enabled(activity) && HaiagaruMegaSession.hasSession(activity));
        remove.setOnClickListener(v -> new AlertDialog.Builder(activity)
                .setTitle("従来の統合ファイルを削除")
                .setMessage("MEGA上の従来の統合同期ファイルを削除しますか？\n送受信元の記録と端末の履歴・お気に入りは保持し、次回同期で統合ファイルが再作成されます。")
                .setNegativeButton("キャンセル", null)
                .setPositiveButton("削除", (d, w) -> WORKER.execute(() -> {
                    String message;
                    try {
                        int count = HaiagaruMegaClient.deleteSikiMerged(activity.getApplicationContext());
                        cacheAtomicFile(activity.getApplicationContext()).delete();
                        message = count + "件の統合ファイルを削除しました";
                    } catch (Exception failure) { message = "統合ファイルの削除を完了できませんでした"; }
                    String result = message;
                    activity.runOnUiThread(() -> {
                        if (!activity.isFinishing() && !activity.isDestroyed())
                            Toast.makeText(activity, result, Toast.LENGTH_LONG).show();
                    });
                })).show());
        content.addView(remove);
        android.widget.ScrollView scroll = new android.widget.ScrollView(activity);
        scroll.addView(content);

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("Siki PC版とのMEGA同期（試験中）")
                .setView(scroll)
                .setPositiveButton("設定を保存", null)
                .setNeutralButton("今すぐ同期", null)
                .setNegativeButton("閉じる", null)
                .create();
        dialog.setOnShowListener(ignored -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                if (!periodic.isChecked() && !startup.isChecked()) {
                    stop(activity);
                    prefs.edit().putBoolean(STARTUP, false).apply();
                    Toast.makeText(activity, "Sikiとの自動同期を停止しました", Toast.LENGTH_LONG).show();
                    dialog.dismiss();
                    return;
                }
                if (!HaiagaruMegaSync.enabled(activity)) {
                    Toast.makeText(activity, "MEGAバックアップ・同期の追加パッチを適用してください", Toast.LENGTH_LONG).show();
                    return;
                }
                if (!HaiagaruMegaSession.hasSession(activity)) {
                    Toast.makeText(activity, "先に既存のMEGA設定からログインしてください", Toast.LENGTH_LONG).show();
                    return;
                }
                try {
                    if (periodic.isChecked()) schedule(activity, Integer.parseInt(interval.getText().toString()));
                    else stop(activity);
                    prefs.edit().putBoolean(STARTUP, startup.isChecked()).apply();
                    Toast.makeText(activity, "SikiとのMEGA同期設定を保存しました", Toast.LENGTH_LONG).show();
                    dialog.dismiss();
                } catch (RuntimeException error) {
                    Toast.makeText(activity, "定期同期を設定できませんでした", Toast.LENGTH_LONG).show();
                }
            });
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> {
                if (!HaiagaruMegaSync.enabled(activity)) {
                    Toast.makeText(activity, "MEGAバックアップ・同期の追加パッチを適用してください", Toast.LENGTH_LONG).show();
                    return;
                }
                if (!HaiagaruMegaSession.hasSession(activity)) {
                    Toast.makeText(activity, "先に既存のMEGA設定からログインしてください", Toast.LENGTH_LONG).show();
                    return;
                }
                syncNow(activity);
                dialog.dismiss();
            });
        });
        dialog.show();
    }

    /** Called after the first Activity draw, sharing the sync worker with periodic/manual work. */
    static void startOnForeground(Context context) {
        WORKER.execute(() -> {
            if (!context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(STARTUP, false)
                    || !HaiagaruMegaSync.enabled(context) || !HaiagaruMegaSession.hasSession(context)) return;
            synchronizeAndRecord(context);
        });
    }

    private static void schedule(Context context, int minutes) {
        if (Build.VERSION.SDK_INT < 24 || minutes < 15 || minutes > 1440)
            throw new IllegalArgumentException("同期間隔は15〜1440分です");
        JobScheduler scheduler = (JobScheduler) context.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        if (scheduler == null) throw new IllegalStateException("定期同期を設定できません");
        JobInfo job = new JobInfo.Builder(JOB_ID, new ComponentName(context, SikiSyncJob.class))
                .setPersisted(true)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setPeriodic(minutes * 60L * 1000L)
                .setBackoffCriteria(15L * 60L * 1000L, JobInfo.BACKOFF_POLICY_EXPONENTIAL)
                .build();
        if (scheduler.schedule(job) != JobScheduler.RESULT_SUCCESS) {
            throw new IllegalStateException("定期同期を設定できません");
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putBoolean(ENABLED, true).putInt(MINUTES, minutes).apply();
    }

    private static void stop(Context context) {
        JobScheduler scheduler = (JobScheduler) context.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        if (scheduler != null) scheduler.cancel(JOB_ID);
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(ENABLED, false).apply();
    }

    private static File cacheFile(Context context) {
        File folder = new File(context.getNoBackupFilesDir(), "siki-mega-sync");
        return new File(folder, "siki-sync-data.v2.json");
    }

    private static AtomicFile cacheAtomicFile(Context context) {
        return new AtomicFile(cacheFile(context));
    }

    private static void syncNow(Activity activity) {
        Toast.makeText(activity, "お気に入り・閲覧履歴・既読位置を同期しています", Toast.LENGTH_SHORT).show();
        WORKER.execute(() -> {
            SyncResult result = synchronizeAndRecord(activity.getApplicationContext());
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                Toast.makeText(activity, result.message, Toast.LENGTH_LONG).show();
            });
        });
    }

    private static SyncResult synchronizeAndRecord(Context context) {
        SyncResult result = synchronize(context);
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putLong(LAST_ATTEMPT, System.currentTimeMillis()).putString(LAST_RESULT, result.message).apply();
        return result;
    }

    private static SyncResult synchronize(Context context) {
        if (!HaiagaruMegaSync.enabled(context)) return new SyncResult("MEGAバックアップ・同期の追加パッチが必要です", false);
        if (!HaiagaruMegaSession.hasSession(context)) return new SyncResult("既存のMEGA設定からログインしてください", false);
        StringBuilder message = new StringBuilder();
        Map<String, SikiSyncSnapshot.Entry> remoteRows = new HashMap<>();
        Set<String> knownDigests = new HashSet<>();
        Set<String> mergedHashes = new HashSet<>();
        Set<String> sources = new java.util.LinkedHashSet<>();
        List<SikiSyncSnapshot.Entry> pcOrigins = new java.util.ArrayList<>();
        Map<String,String> knownOrigins = new HashMap<>();
        SikiSyncOrigins.Local origin;
        try {
            for (HaiagaruMegaClient.MegaFile remote : HaiagaruMegaClient.listSikiSync(context)) {
                File downloaded = HaiagaruMegaClient.downloadSikiSync(context, remote);
                try {
                    byte[] bytes = readBounded(downloaded);
                    SikiSyncSnapshot.collect(remoteRows, SikiSyncSnapshot.read(new ByteArrayInputStream(bytes)));
                    if (remoteRows.size() > SikiSyncSnapshot.MAX_ROWS) throw new IOException("同期件数が上限を超えています");
                    if (remote.name.endsWith(".v2.json")) knownDigests.add(SikiSyncSnapshot.digest(bytes));
                    mergedHashes.add(remote.hash);
                    sources.add(syncSource(remote.name));
                } finally {
                    downloaded.delete();
                }
            }
            for (HaiagaruMegaClient.MegaFile remote : HaiagaruMegaClient.listSikiOrigins(context)) {
                File downloaded = HaiagaruMegaClient.downloadSikiSync(context, remote);
                try {
                    byte[] bytes = readBounded(downloaded);
                    List<SikiSyncSnapshot.Entry> rows = SikiSyncSnapshot.read(new ByteArrayInputStream(bytes));
                    SikiSyncSnapshot.collect(remoteRows, rows);
                    if (remoteRows.size() > SikiSyncSnapshot.MAX_ROWS) throw new IOException("同期件数が上限を超えています");
                    knownOrigins.put(remote.name, SikiSyncSnapshot.digest(bytes));
                    if (remote.name.startsWith("haiagaru-siki-origin-pc-")) pcOrigins.addAll(rows);
                } finally { downloaded.delete(); }
            }
            origin = SikiSyncOrigins.beforeImport(context, SikiSyncSnapshot.snapshot(context), remoteRows.values());
            int applied = SikiSyncSnapshot.apply(context, remoteRows.values());
            SikiSyncOrigins.save(context, SikiSyncOrigins.RECEIVED, SikiSyncOrigins.combine(pcOrigins));
            if (applied > 0) append(message, "共有側のスレをChMateへ反映しました（" + applied + "件）");
        } catch (Exception error) {
            return new SyncResult("共有データの取得または反映に失敗しました", true);
        }

        File snapshot = null;
        try {
            byte[] merged = SikiSyncSnapshot.merge(remoteRows.values(), SikiSyncSnapshot.snapshot(context));
            if (!knownDigests.contains(SikiSyncSnapshot.digest(merged))) {
                snapshot = HaiagaruBackupArchive.temporary(context);
                try (FileOutputStream output = new FileOutputStream(snapshot)) { output.write(merged); }
                HaiagaruMegaClient.uploadSikiSync(context, snapshot, mergedHashes);
                append(message, "ChMateの履歴・お気に入り・既読位置を共有しました");
            } else {
                append(message, "同期する変更はありません");
            }
            String ownPrefix = "haiagaru-siki-origin-phone-" + origin.device + "-";
            String ownDigest = SikiSyncSnapshot.digest(origin.data);
            boolean publishedOrigin = false;
            for (Map.Entry<String, String> known : knownOrigins.entrySet()) {
                if (known.getKey().startsWith(ownPrefix) && ownDigest.equals(known.getValue())) {
                    publishedOrigin = true;
                    break;
                }
            }
            if (!publishedOrigin && !SikiSyncSnapshot.read(new ByteArrayInputStream(origin.data)).isEmpty()) {
                File originFile = HaiagaruBackupArchive.temporary(context);
                try {
                    try (FileOutputStream output = new FileOutputStream(originFile)) { output.write(origin.data); }
                    HaiagaruMegaClient.uploadSikiOrigin(context, originFile, origin.device);
                } finally { originFile.delete(); }
            }
            SikiSyncOrigins.save(context, SikiSyncOrigins.SENT, origin.data);
            saveCache(context, merged);
            String source = sources.isEmpty() ? "共有データなし" : String.join("、", sources);
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                    .putLong(LAST_SYNC, System.currentTimeMillis()).putString(LAST_SOURCE, source).apply();
            append(message, "取得した共有データの同期元 " + source);
            return new SyncResult(message.toString(), false);
        } catch (Exception error) {
            append(message, "ChMateデータを共有できませんでした");
            return new SyncResult(message.toString(), true);
        } finally {
            if (snapshot != null) snapshot.delete();
        }
    }

    private static String syncSource(String name) {
        if ("siki-reading-history.v1.json".equals(name) || PC_FILE.matcher(name).matches()) {
            return "PC（Siki）";
        }
        if ("chmate-reading-history.v1.json".equals(name) || PHONE_FILE.matcher(name).matches()) {
            return "スマホ（ChMate）";
        }
        return "不明";
    }

    private static byte[] readBounded(File file) throws IOException {
        if (!file.isFile() || file.length() < 1 || file.length() > SikiSyncSnapshot.MAX_BYTES)
            throw new IOException("同期データのサイズが不正です");
        byte[] data = new byte[(int) file.length()];
        try (InputStream input = new FileInputStream(file)) {
            int at = 0;
            while (at < data.length) {
                int count = input.read(data, at, data.length - at);
                if (count < 0) throw new IOException("同期データが途中で終わりました");
                at += count;
            }
            if (input.read() != -1) throw new IOException("同期データが大きすぎます");
        }
        return data;
    }

    private static void saveCache(Context context, byte[] data) throws IOException {
        File cache = cacheFile(context);
        File parent = cache.getParentFile();
        if (parent == null || (!parent.isDirectory() && !parent.mkdirs())) throw new IOException("同期キャッシュを作成できません");
        AtomicFile atomic = cacheAtomicFile(context);
        FileOutputStream output = atomic.startWrite();
        try { output.write(data); atomic.finishWrite(output); }
        catch (IOException | RuntimeException error) { atomic.failWrite(output); throw error; }
    }

    private static void append(StringBuilder builder, String text) {
        if (builder.length() > 0) builder.append("。\n");
        builder.append(text);
    }

    private static final class SyncResult {
        final String message;
        final boolean retry;
        SyncResult(String message, boolean retry) { this.message = message; this.retry = retry; }
    }

    @Override public boolean onStartJob(JobParameters params) {
        if (!getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(ENABLED, false)
                || !HaiagaruMegaSync.enabled(this) || !HaiagaruMegaSession.hasSession(this)) return false;
        AtomicBoolean cancelled = new AtomicBoolean(false);
        stopped = cancelled;
        current = WORKER.submit(() -> {
            SyncResult result = synchronizeAndRecord(getApplicationContext());
            if (!cancelled.get()) jobFinished(params, result.retry);
        });
        return true;
    }

    @Override public boolean onStopJob(JobParameters params) {
        AtomicBoolean cancelled = stopped;
        if (cancelled != null) cancelled.set(true);
        Future<?> task = current;
        if (task != null) task.cancel(true);
        return true;
    }
}
