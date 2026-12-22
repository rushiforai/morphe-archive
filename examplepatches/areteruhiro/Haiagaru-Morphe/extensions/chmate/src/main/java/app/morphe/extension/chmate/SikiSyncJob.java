package app.morphe.extension.chmate;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.AtomicFile;
import android.text.method.LinkMovementMethod;
import android.text.util.Linkify;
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
    private static final String WIFI_ONLY = "wifiOnly";
    private static final String APPLY_PC_DETAILS = "applyPcThreadDetails";
    private static final String SEND_PHONE_POSTS = "sendPhonePostHistory";
    private static final String SYNC_HISTORY = "syncReadingHistory";
    private static final String SYNC_FAVORITES = "syncThreadFavorites";
    private static final String SYNC_BOARD_FAVORITES = "syncBoardFavorites";
    private static final String SYNC_READ_POSITION = "syncReadPosition";
    private static final String APPLY_PC_POSTS = "applyPcPosts";
    private static final String APPLY_PC_COUNTS = "applyPcResponseCounts";
    private static final String SEND_PHONE_COUNTS = "sendPhoneResponseCounts";
    private static final String SYNC_OWN_MARKS = "syncOwnResponseMarks";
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
    private static final int STARTUP_JOB_ID = 0x53494b4a;
    private static final String NOTIFICATION_CHANNEL = "haiagaru-siki-sync";
    private static final String NOTIFICATION_PERMISSION = "android.permission.POST_NOTIFICATIONS";
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(() -> {
            android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
            r.run();
        }, "Haiagaru-Siki-MEGA");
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
        description.setText("PC版Sikiと閲覧履歴・お気に入り・既読位置を同期します。設定をオンにすると、スマホで書き込んだスレと最終書き込み日時も共有できます。\nPC側でプラグイン導入が必要です。\n同期プラグインと導入手順: https://github.com/areteruhiro/siki-haiagaru-sync");
        description.setAutoLinkMask(Linkify.WEB_URLS);
        description.setMovementMethod(LinkMovementMethod.getInstance());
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

        if (Build.VERSION.SDK_INT >= 33
                && activity.checkSelfPermission(NOTIFICATION_PERMISSION) != PackageManager.PERMISSION_GRANTED) {
            Button notifications = new Button(activity);
            notifications.setText("同期中の通知を許可する");
            notifications.setOnClickListener(v ->
                    activity.requestPermissions(new String[]{NOTIFICATION_PERMISSION}, 641));
            content.addView(notifications);
        }

        CheckBox periodic = new CheckBox(activity);
        periodic.setText("定期同期する");
        periodic.setChecked(prefs.getBoolean(ENABLED, false));
        content.addView(periodic);
        CheckBox startup = new CheckBox(activity);
        startup.setText("アプリ起動時にも同期する");
        startup.setChecked(prefs.getBoolean(STARTUP, false));
        content.addView(startup);
        CheckBox wifiOnly = new CheckBox(activity);
        wifiOnly.setText("自動Siki同期はWi-Fi接続時のみ");
        wifiOnly.setChecked(prefs.getBoolean(WIFI_ONLY, false));
        content.addView(wifiOnly);
        TextView wifiHelp = new TextView(activity);
        wifiHelp.setText("ONの場合、起動時・定期同期はWi-Fi接続まで待ちます。「今すぐ同期」はモバイル回線でも実行できます。");
        content.addView(wifiHelp);
        CheckBox history = syncOption(activity, content, prefs, SYNC_HISTORY, "閲覧履歴を同期する", true);
        CheckBox favorites = syncOption(activity, content, prefs, SYNC_FAVORITES, "スレのお気に入りを同期する", true);
        CheckBox boardFavorites = syncOption(activity, content, prefs, SYNC_BOARD_FAVORITES, "板のお気に入りを同期する", true);
        CheckBox readPosition = syncOption(activity, content, prefs, SYNC_READ_POSITION, "既読レス位置を同期する", true);
        CheckBox pcPosts = syncOption(activity, content, prefs, APPLY_PC_POSTS, "PCで書き込んだスレをHOMEに反映する",
                prefs.getBoolean(APPLY_PC_DETAILS, true));
        CheckBox pcCounts = syncOption(activity, content, prefs, APPLY_PC_COUNTS, "PCのレス総数をHOMEに反映する",
                prefs.getBoolean(APPLY_PC_DETAILS, true));
        CheckBox phonePosts = new CheckBox(activity);
        phonePosts.setText("スマホで書き込んだスレと最終書き込み日時をSikiへ送る");
        phonePosts.setChecked(prefs.getBoolean(SEND_PHONE_POSTS, false));
        content.addView(phonePosts);
        CheckBox phoneCounts = syncOption(activity, content, prefs, SEND_PHONE_COUNTS, "スマホのレス総数をSikiへ送る", true);
        CheckBox ownMarks = syncOption(activity, content, prefs, SYNC_OWN_MARKS, "自分の書き込みレスのマークを同期する", true);
        Runnable saveItems = () -> prefs.edit().putBoolean(SYNC_HISTORY, history.isChecked())
                .putBoolean(SYNC_FAVORITES, favorites.isChecked()).putBoolean(SYNC_READ_POSITION, readPosition.isChecked())
                .putBoolean(SYNC_BOARD_FAVORITES, boardFavorites.isChecked())
                .putBoolean(APPLY_PC_POSTS, pcPosts.isChecked()).putBoolean(APPLY_PC_COUNTS, pcCounts.isChecked())
                .putBoolean(SEND_PHONE_POSTS, phonePosts.isChecked()).putBoolean(SEND_PHONE_COUNTS, phoneCounts.isChecked())
                .putBoolean(SYNC_OWN_MARKS, ownMarks.isChecked()).putBoolean(WIFI_ONLY, wifiOnly.isChecked()).apply();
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
                    } catch (Exception failure) { message = "統合ファイルの削除を完了できませんでした。\n" +
                            HaiagaruMegaClient.failureMessage(failure); }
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
                .setTitle("Siki PC版とのMEGA同期")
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
                    saveItems.run();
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
                    saveItems.run();
                    updateDeferredStartup(activity, startup.isChecked(), periodic.isChecked(), wifiOnly.isChecked());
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
                saveItems.run();
                syncNow(activity);
                dialog.dismiss();
            });
        });
        dialog.show();
    }

    /** Startup checks and both automatic syncs run serially on the background worker. */
    static void startOnForeground(Context context, Runnable automaticBackup) {
        WORKER.execute(() -> {
            if (!HaiagaruMegaSync.enabled(context)) return;
            try {
                SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                boolean startup = prefs.getBoolean(STARTUP, false);
                boolean hasSession = startup && HaiagaruMegaSession.hasSession(context);
                boolean wifiAllowed = SyncNetworkPolicy.allowed(context, prefs.getBoolean(WIFI_ONLY, false));
                if (hasSession && wifiAllowed) synchronizeAndRecord(context);
                else if (hasSession && !wifiAllowed && !prefs.getBoolean(ENABLED, false))
                    scheduleWifiOnlyStartupRetry(context);
            } finally {
                automaticBackup.run();
            }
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
        if (scheduler != null) {
            scheduler.cancel(JOB_ID);
            scheduler.cancel(STARTUP_JOB_ID);
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(ENABLED, false).apply();
    }

    private static void updateDeferredStartup(Context context, boolean startup, boolean periodic, boolean wifiOnly) {
        if (startup && !periodic && wifiOnly && !SyncNetworkPolicy.wifiConnected(context))
            scheduleWifiOnlyStartupRetry(context);
        else cancelWifiOnlyStartupRetry(context);
    }

    private static void scheduleWifiOnlyStartupRetry(Context context) {
        if (Build.VERSION.SDK_INT < 24) return;
        JobScheduler scheduler = (JobScheduler) context.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        if (scheduler == null) return;
        JobInfo job = new JobInfo.Builder(STARTUP_JOB_ID, new ComponentName(context, SikiSyncJob.class))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setBackoffCriteria(15L * 60L * 1000L, JobInfo.BACKOFF_POLICY_EXPONENTIAL)
                .build();
        scheduler.schedule(job);
    }

    private static void cancelWifiOnlyStartupRetry(Context context) {
        JobScheduler scheduler = (JobScheduler) context.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        if (scheduler != null) scheduler.cancel(STARTUP_JOB_ID);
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
        SyncResult result;
        if (!HaiagaruMegaSync.enabled(context) || !HaiagaruMegaSession.hasSession(context)) {
            result = synchronize(context);
        } else {
            NotificationManager progress = showSyncNotification(context);
            try {
                HaiagaruMegaClient.beginSikiSession(context);
                result = synchronize(context);
            } catch (Exception failure) {
                result = new SyncResult("MEGAのログイン・共有一覧取得に失敗しました（" +
                        HaiagaruMegaClient.failureMessage(failure) + "）", true);
            } finally {
                try {
                    HaiagaruMegaClient.endSikiSession();
                } finally {
                    dismissSyncNotification(progress);
                }
            }
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putLong(LAST_ATTEMPT, System.currentTimeMillis()).putString(LAST_RESULT, result.message).apply();
        return result;
    }

    private static NotificationManager showSyncNotification(Context context) {
        if (Build.VERSION.SDK_INT >= 33
                && context.checkSelfPermission(NOTIFICATION_PERMISSION) != PackageManager.PERMISSION_GRANTED) {
            return null;
        }
        try {
            NotificationManager manager =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager == null || (Build.VERSION.SDK_INT >= 24 && !manager.areNotificationsEnabled())) return null;
            Notification.Builder notification;
            if (Build.VERSION.SDK_INT >= 26) {
                manager.createNotificationChannel(new NotificationChannel(
                        NOTIFICATION_CHANNEL, "SikiとのMEGA同期", NotificationManager.IMPORTANCE_LOW));
                notification = new Notification.Builder(context, NOTIFICATION_CHANNEL);
            } else {
                notification = new Notification.Builder(context)
                        .setPriority(Notification.PRIORITY_LOW);
            }
            manager.notify(JOB_ID, notification
                    .setSmallIcon(android.R.drawable.stat_sys_upload)
                    .setContentTitle("SikiとのMEGA同期")
                    .setContentText("同期しています…")
                    .setCategory(Notification.CATEGORY_PROGRESS)
                    .setOnlyAlertOnce(true)
                    .setOngoing(true)
                    .setProgress(0, 0, true)
                    .build());
            return manager;
        } catch (RuntimeException unavailable) {
            android.util.Log.w("HaiagaruSikiSync", "Cannot show sync notification", unavailable);
            return null;
        }
    }

    private static void dismissSyncNotification(NotificationManager manager) {
        if (manager == null) return;
        try {
            manager.cancel(JOB_ID);
        } catch (RuntimeException unavailable) {
            android.util.Log.w("HaiagaruSikiSync", "Cannot dismiss sync notification", unavailable);
        }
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
        List<SikiSyncSnapshot.Entry> previousPhoneUploads = new java.util.ArrayList<>();
        Map<String,String> knownOrigins = new HashMap<>();
        Map<String, SikiSyncSnapshot.Details> details = new HashMap<>();
        boolean originPending = false;
        int unreadable = 0;
        SharedPreferences preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        int fields = syncFields(preferences);
        String stage = "MEGAの共有ファイル一覧";
        try {
            for (HaiagaruMegaClient.MegaFile remote : HaiagaruMegaClient.listSikiSync(context)) {
                byte[] bytes = fetchShared(context, remote);
                if (bytes == null) { unreadable++; continue; }
                List<SikiSyncSnapshot.Entry> rows;
                try {
                    rows = SikiSyncSnapshot.read(new ByteArrayInputStream(bytes));
                } catch (IOException invalid) { unreadable++; continue; }
                SikiSyncSnapshot.collect(remoteRows, rows);
                if (remoteRows.size() > SikiSyncSnapshot.MAX_ROWS) throw new IOException("同期件数が上限を超えています");
                if ("スマホ（ChMate）".equals(syncSource(remote.name)) && remote.name.endsWith(".v1.json"))
                    previousPhoneUploads.addAll(rows);
                if (remote.name.endsWith(".v2.json")) knownDigests.add(SikiSyncSnapshot.digest(bytes));
                mergedHashes.add(remote.hash);
                sources.add(syncSource(remote.name));
            }
            for (HaiagaruMegaClient.MegaFile remote : HaiagaruMegaClient.listSikiOrigins(context)) {
                byte[] bytes = fetchShared(context, remote);
                if (bytes == null) { unreadable++; continue; }
                List<SikiSyncSnapshot.Entry> rows;
                try {
                    rows = SikiSyncSnapshot.read(new ByteArrayInputStream(bytes));
                } catch (IOException invalid) { unreadable++; continue; }
                SikiSyncSnapshot.collect(remoteRows, rows);
                if (remoteRows.size() > SikiSyncSnapshot.MAX_ROWS) throw new IOException("同期件数が上限を超えています");
                knownOrigins.put(remote.name, SikiSyncSnapshot.digest(bytes));
                if (remote.name.startsWith("haiagaru-siki-origin-pc-")) pcOrigins.addAll(rows);
            }
            if (unreadable > 0 && sources.isEmpty() && knownOrigins.isEmpty())
                return new SyncResult("MEGAの有効な共有ファイルを取得できませんでした（" + unreadable + "件）", true);
            stage = "ChMateの履歴と送信元記録";
            long lastLegacySync = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(LAST_SYNC, 0);
            byte[] selectedLocal = SikiSyncSnapshot.encode(SikiSyncSnapshot.selectFields(
                    SikiSyncSnapshot.snapshotRows(context, false, SikiSyncSnapshot.MAX_ROWS), fields));
            SikiSyncOrigins.Local localOrigin = SikiSyncOrigins.beforeImport(context, selectedLocal,
                    remoteRows.values(), previousPhoneUploads, lastLegacySync);
            try {
                SikiSyncOrigins.Local selectedOrigin = new SikiSyncOrigins.Local(localOrigin.device,
                        SikiSyncSnapshot.encode(SikiSyncSnapshot.selectFields(
                                SikiSyncSnapshot.read(new ByteArrayInputStream(localOrigin.data)), fields)));
                int sent = fields == 0 ? 0 : publishOrigin(context, selectedOrigin, knownOrigins);
                if (sent > 0) append(message, "スマホ由来の共有済みスレ（" + sent + "件）");
            } catch (Exception error) {
                originPending = true;
                append(message, "スマホ由来の記録を送信できませんでした（" + error.getClass().getSimpleName() + "）");
            }
            boolean applyPosts = preferences.getBoolean(APPLY_PC_POSTS, preferences.getBoolean(APPLY_PC_DETAILS, true));
            boolean applyCounts = preferences.getBoolean(APPLY_PC_COUNTS, preferences.getBoolean(APPLY_PC_DETAILS, true));
            boolean applyDetails = applyPosts || applyCounts;
            boolean sendPosts = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .getBoolean(SEND_PHONE_POSTS, false);
            boolean sendCounts = preferences.getBoolean(SEND_PHONE_COUNTS, true);
            boolean syncBoards = preferences.getBoolean(SYNC_BOARD_FAVORITES, true);
            boolean syncMarks = preferences.getBoolean(SYNC_OWN_MARKS, true);
            applyDetails |= syncMarks;
            Map<String, Integer> receivedBoards = new HashMap<>();
            Map<String, SikiSyncSnapshot.Details> pcPosted = new HashMap<>();
            boolean detailsComplete = true;
            try {
                if (applyDetails || sendPosts || syncBoards) for (HaiagaruMegaClient.MegaFile remote : HaiagaruMegaClient.listSikiDetails(context)) {
                    byte[] bytes = fetchShared(context, remote);
                    if (bytes == null) throw new IOException("追加情報を取得できません");
                    Map<String, SikiSyncSnapshot.Details> pending = new HashMap<>(details);
                    SikiSyncSnapshot.collectDetails(pending, bytes);
                    if (syncBoards) SikiSyncSnapshot.collectBoardFavorites(receivedBoards, bytes);
                    details = pending;
                }
            } catch (Exception invalid) {
                detailsComplete = false;
                originPending = true;
                append(message, "PCのスレ追加情報の一部を読み込めませんでした");
            }
            File watermarks = new File(cacheFile(context).getParentFile(), "pc-posted-watermarks.v1.json");
            try {
                AtomicFile saved = new AtomicFile(watermarks);
                if (watermarks.isFile() || new File(watermarks.getPath() + ".bak").isFile()) {
                    if (watermarks.length() > SikiSyncSnapshot.MAX_BYTES) throw new IOException("書き込み記録が上限を超えています");
                    SikiSyncSnapshot.collectDetails(pcPosted, saved.readFully());
                }
                SikiSyncSnapshot.collectDetails(pcPosted, SikiSyncSnapshot.encodePostedWatermarks(details.values()));
                if ((applyPosts || syncMarks) && !pcPosted.isEmpty())
                    SikiSyncOrigins.save(context, watermarks.getName(), SikiSyncSnapshot.encodePostedWatermarks(pcPosted.values()));
            } catch (Exception error) {
                originPending = true;
                applyDetails = false;
                detailsComplete = false;
                append(message, "PCの書き込み日時を記録できませんでした（" + error.getClass().getSimpleName() + "）");
            }
            try {
                if ((sendPosts || sendCounts || syncBoards || syncMarks) && detailsComplete) {
                    byte[] posts = SikiSyncSnapshot.phonePosts(context, pcPosted, sendPosts, sendCounts, syncBoards, syncMarks);
                    if (posts != null) {
                        File file = HaiagaruBackupArchive.temporary(context);
                        try {
                            try (FileOutputStream output = new FileOutputStream(file)) { output.write(posts); }
                            HaiagaruMegaClient.uploadSikiPhonePosts(context, file, localOrigin.device);
                        } finally { file.delete(); }
                        append(message, "スマホのスレ追加情報を共有しました");
                    }
                }
            } catch (Exception error) {
                originPending = true;
                append(message, "書き込み履歴を同期できませんでした（" + error.getClass().getSimpleName() + "）");
            }
            if (!applyDetails) details.clear();
            else {
                Map<String, SikiSyncSnapshot.Details> selectedDetails = new HashMap<>();
                for (Map.Entry<String, SikiSyncSnapshot.Details> item : details.entrySet()) {
                    SikiSyncSnapshot.Details detail = item.getValue();
                    if (applyPosts && detail.postedAtMs > 0 || applyCounts && detail.responseCount > 0 || syncMarks && !detail.ownResponses.isEmpty())
                        selectedDetails.put(item.getKey(), new SikiSyncSnapshot.Details(detail.thread,
                                applyCounts ? detail.responseCount : 0, applyPosts ? detail.postedAtMs : 0,
                                syncMarks ? detail.ownResponses : java.util.Collections.emptySet()));
                }
                details = selectedDetails;
            }
            stage = "ChMateの履歴DBへの反映";
            Map<String, SikiSyncSnapshot.Entry> nativeRows = new HashMap<>();
            SikiSyncSnapshot.collect(nativeRows, SikiSyncSnapshot.selectFields(remoteRows.values(), fields));
            for (Map.Entry<String, SikiSyncSnapshot.Details> entry : details.entrySet())
                nativeRows.putIfAbsent(entry.getKey(), entry.getValue().thread);
            Map<String, String[]> markTargets = new HashMap<>();
            int applied = SikiSyncSnapshot.apply(context, nativeRows.values(), false, details, markTargets);
            if (syncBoards && detailsComplete && !receivedBoards.isEmpty()) SikiSyncSnapshot.boardFavorites(context, receivedBoards);
            if (syncMarks && detailsComplete) {
                int failedMarks = 0;
                for (Map.Entry<String, SikiSyncSnapshot.Details> item : details.entrySet()) {
                    SikiSyncSnapshot.Details detail = item.getValue();
                    if (detail.ownResponses.isEmpty()) continue;
                    String[] target = markTargets.get(item.getKey());
                    try {
                        if (target != null) ThreadWatchOwnPosts.mark(context, target[0], target[1], detail.ownResponses);
                        else failedMarks++;
                    } catch (Exception unavailable) {
                        failedMarks++;
                    }
                }
                if (failedMarks > 0) {
                    originPending = true;
                    append(message, "書き込みマークを反映できなかったスレ（" + failedMarks + "件）");
                }
            }
            if (unreadable == 0 || !pcOrigins.isEmpty())
                SikiSyncOrigins.save(context, SikiSyncOrigins.RECEIVED, SikiSyncOrigins.combine(pcOrigins));
            if (unreadable > 0) append(message, "読み込めなかった共有ファイル（" + unreadable + "件）");
            if (applied > 0) append(message, "共有側のスレをChMateへ反映しました（" + applied + "件）");
        } catch (Exception error) {
            append(message, stage + "で失敗しました（" + HaiagaruMegaClient.failureMessage(error) + "）");
            return new SyncResult(message.toString(), true);
        }

        File snapshot = null;
        try {
            byte[] merged = SikiSyncSnapshot.merge(remoteRows.values(), SikiSyncSnapshot.encode(
                    SikiSyncSnapshot.selectFields(SikiSyncSnapshot.snapshotRows(context, false, SikiSyncSnapshot.MAX_ROWS), fields)));
            if (!knownDigests.contains(SikiSyncSnapshot.digest(merged))) {
                snapshot = HaiagaruBackupArchive.temporary(context);
                try (FileOutputStream output = new FileOutputStream(snapshot)) { output.write(merged); }
                HaiagaruMegaClient.uploadSikiSync(context, snapshot, mergedHashes);
                append(message, "ChMateの履歴・お気に入り・既読位置を共有しました");
            } else {
                append(message, "同期する変更はありません");
            }
            saveCache(context, merged);
            String source = sources.isEmpty() ? "共有データなし" : String.join("、", sources);
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                    .putLong(LAST_SYNC, System.currentTimeMillis()).putString(LAST_SOURCE, source).apply();
            append(message, "取得した共有データの同期元 " + source);
            return new SyncResult(message.toString(), originPending || unreadable > 0);
        } catch (Exception error) {
            append(message, "ChMateデータを共有できませんでした");
            return new SyncResult(message.toString(), true);
        } finally {
            if (snapshot != null) snapshot.delete();
        }
    }

    private static CheckBox syncOption(Activity activity, LinearLayout content, SharedPreferences prefs,
                                       String key, String label, boolean defaultValue) {
        CheckBox option = new CheckBox(activity);
        option.setText(label);
        option.setChecked(prefs.getBoolean(key, defaultValue));
        content.addView(option);
        return option;
    }

    private static int syncFields(SharedPreferences prefs) {
        int fields = 0;
        if (prefs.getBoolean(SYNC_HISTORY, true)) fields |= SikiSyncSnapshot.HISTORY;
        if (prefs.getBoolean(SYNC_FAVORITES, true)) fields |= SikiSyncSnapshot.FAVORITES;
        if (prefs.getBoolean(SYNC_READ_POSITION, true)) fields |= SikiSyncSnapshot.READ_POSITION;
        return fields;
    }

    private static byte[] fetchShared(Context context, HaiagaruMegaClient.MegaFile remote) {
        File downloaded = null;
        try {
            downloaded = HaiagaruMegaClient.downloadSikiSync(context, remote);
            return readBounded(downloaded);
        } catch (Exception error) {
            return null;
        } finally {
            if (downloaded != null) downloaded.delete();
        }
    }

    private static int publishOrigin(Context context, SikiSyncOrigins.Local origin,
                                     Map<String, String> knownOrigins) throws Exception {
        int count = SikiSyncSnapshot.read(new ByteArrayInputStream(origin.data)).size();
        String ownPrefix = "haiagaru-siki-origin-phone-" + origin.device + "-";
        String ownDigest = SikiSyncSnapshot.digest(origin.data);
        boolean published = knownOrigins.entrySet().stream().anyMatch(
                entry -> entry.getKey().startsWith(ownPrefix) && ownDigest.equals(entry.getValue()));
        if (!published && count > 0) {
            File file = HaiagaruBackupArchive.temporary(context);
            try {
                try (FileOutputStream output = new FileOutputStream(file)) { output.write(origin.data); }
                HaiagaruMegaClient.uploadSikiOrigin(context, file, origin.device);
            } finally { file.delete(); }
        }
        SikiSyncOrigins.save(context, SikiSyncOrigins.SENT, origin.data);
        return count;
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
        AtomicBoolean cancelled = new AtomicBoolean(false);
        stopped = cancelled;
        Context context = getApplicationContext();
        current = WORKER.submit(() -> {
            boolean retry = false;
            try {
                SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                boolean startupJob = params != null && params.getJobId() == STARTUP_JOB_ID;
                boolean enabled = prefs.getBoolean(startupJob ? STARTUP : ENABLED, false);
                if (enabled && !SyncNetworkPolicy.allowed(context, prefs.getBoolean(WIFI_ONLY, false))) {
                    retry = true;
                } else if (enabled && HaiagaruMegaSync.enabled(context)
                        && HaiagaruMegaSession.hasSession(context)) {
                    retry = synchronizeAndRecord(context).retry;
                }
            } catch (RuntimeException failure) {
                android.util.Log.w("HaiagaruSiki", "Unable to start scheduled sync", failure);
                retry = true;
            } finally {
                boolean shouldRetry = retry;
                new android.os.Handler(getMainLooper()).post(() -> {
                    if (cancelled.get() || stopped != cancelled) return;
                    current = null;
                    stopped = null;
                    jobFinished(params, shouldRetry);
                });
            }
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
