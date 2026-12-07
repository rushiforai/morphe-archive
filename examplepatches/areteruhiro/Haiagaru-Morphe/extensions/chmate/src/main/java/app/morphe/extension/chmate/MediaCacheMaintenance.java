package app.morphe.extension.chmate;

import android.content.Context;
import android.widget.*;
import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Age-based removal of opted-in media caches only; never visits DAT or user downloads. */
final class MediaCacheMaintenance {
    static final String NATIVE_ONLY="mediaNativeStorageOnly", DAYS="mediaCacheRetentionDays";
    static final String LIMIT_MB = "mediaCacheTotalLimitMb";
    static final String INCLUDE_NATIVE = "mediaCacheIncludeChmate";
    static final String MANUAL_FETCH = "mediaExtraFetchManualOnly";
    private static final long HOUR = 3_600_000L;
    private static final long DAY = 24 * HOUR;
    private static long lastRun = -HOUR;
    private static boolean watching;
    private static final java.util.concurrent.atomic.AtomicBoolean cleaning = new java.util.concurrent.atomic.AtomicBoolean();

    static boolean nativeOnly(){return FeatureSwitches.enabled(NATIVE_ONLY,false);}

    static synchronized void install(android.app.Application app) {
        if (watching) return;
        watching = true;
        app.registerActivityLifecycleCallbacks(new android.app.Application.ActivityLifecycleCallbacks() {
            private final Runnable check = () -> schedule(app);
            public void onActivityResumed(android.app.Activity a) {
                android.view.View decor = a.getWindow().getDecorView();
                decor.postOnAnimation(() -> decor.post(check));
            }
            public void onActivityCreated(android.app.Activity a, android.os.Bundle b) {}
            public void onActivityStarted(android.app.Activity a) {}
            public void onActivityPaused(android.app.Activity a) {}
            public void onActivityStopped(android.app.Activity a) {}
            public void onActivitySaveInstanceState(android.app.Activity a, android.os.Bundle b) {}
            public void onActivityDestroyed(android.app.Activity a) {}
        });
    }

    private static synchronized void schedule(Context context) {
        long elapsed = android.os.SystemClock.elapsedRealtime();
        if (elapsed - lastRun < HOUR) return;
        android.content.SharedPreferences prefs = SettingsProfiles.prefs(context);
        int days = prefs.getInt(DAYS, 0);
        int maxMb = prefs.getInt(LIMIT_MB, 0);
        if (days <= 0 && maxMb <= 0 || !cleaning.compareAndSet(false, true)) return;
        lastRun = elapsed;
        boolean includeNative = prefs.getBoolean(INCLUDE_NATIVE, true);
        Context owner = context;
        new Thread(() -> {
            try {
                prune(roots(owner, includeNative), System.currentTimeMillis(), days, maxMb * 1024L * 1024L);
            } catch (RuntimeException error) {
                android.util.Log.w("Haiagaru", "Unable to prune media cache", error);
            } finally {
                cleaning.set(false);
            }
        }, "Haiagaru-media-expiry").start();
    }

    private static List<File> roots(Context context, boolean includeNative) {
        List<File> roots = new ArrayList<>();
        File cache = canonicalBase(context.getCacheDir());
        for (String name : new String[]{"haiagaru-gif-files", "haiagaru-gif-posters",
                "haiagaru-video-frames", "haiagaru-video-errors", "haiagaru-site-cards",
                "haiagaru-external-video"}) {
            if (cache != null) roots.add(new File(cache, name));
        }
        if (includeNative) {
            File[] external = context.getExternalFilesDirs(null);
            if (external != null) for (File directory : external) {
                File root = canonicalBase(directory);
                if (root == null) continue;
                roots.add(new File(root, "2chMate/media/full"));
                roots.add(new File(root, "2chMate/media/thumb"));
            }
        }
        return roots;
    }

    private static File canonicalBase(File directory) {
        if (directory == null) return null;
        try {
            return directory.getCanonicalFile();
        } catch (java.io.IOException ignored) {
            return null;
        }
    }

    static int prune(List<File> roots, long now, int days, long limit) {
        List<CachedFile> files = new ArrayList<>();
        Set<File> visited = new HashSet<>();
        int[] remaining = {100_000};
        for (File root : roots) collect(root, files, visited, remaining, 0);
        long total = 0;
        int removed = 0;
        for (CachedFile file : files) {
            if (Thread.currentThread().isInterrupted()) return removed;
            if (days > 0 && file.modified < now - days * DAY && file.delete()) {
                removed++;
            } else {
                total += file.bytes;
            }
        }
        if (limit <= 0 || total <= limit) return removed;
        files.sort(Comparator.comparingLong(file -> file.modified));
        // Recent or actively written files are left to a later pass.
        for (CachedFile file : files) {
            if (Thread.currentThread().isInterrupted() || total <= limit || file.modified >= now - HOUR) break;
            if (file.delete()) {
                total -= file.bytes;
                removed++;
            }
        }
        return removed;
    }

    private static void collect(File entry, List<CachedFile> files, Set<File> visited, int[] remaining, int depth) {
        if (depth > 16 || remaining[0] <= 0 || Thread.currentThread().isInterrupted()) return;
        remaining[0]--;
        try {
            File canonical = entry.getCanonicalFile();
            if (!entry.getAbsoluteFile().equals(canonical) || !visited.add(canonical)) return;
            android.system.StructStat stat = android.system.Os.lstat(entry.getAbsolutePath());
            if (android.system.OsConstants.S_ISDIR(stat.st_mode)) {
                File[] children = entry.listFiles();
                if (children != null) for (File child : children) {
                    if (remaining[0] <= 0) break;
                    collect(child, files, visited, remaining, depth + 1);
                }
            } else if (android.system.OsConstants.S_ISREG(stat.st_mode)) {
                long modified = entry.lastModified();
                if (modified > 0) files.add(new CachedFile(entry, modified, stat.st_size));
            }
        } catch (java.io.IOException | android.system.ErrnoException ignored) { }
    }

    private static final class CachedFile {
        final File file;
        final long modified, bytes;

        CachedFile(File file, long modified, long bytes) {
            this.file = file;
            this.modified = modified;
            this.bytes = bytes;
        }

        boolean delete() {
            try {
                return file.getAbsoluteFile().equals(file.getCanonicalFile())
                        && file.isFile() && file.lastModified() == modified && file.length() == bytes && file.delete();
            } catch (java.io.IOException ignored) {
                return false;
            }
        }
    }

    static void addSettings(LinearLayout root,android.app.Activity activity){
        LiveSettings live=new LiveSettings(SettingsProfiles.prefs(activity),()->{GifAutoFetch.changed();ThreadListThumbnail.refresh();});
        LiveSettings.Toggle only=new LiveSettings.Toggle(activity);only.setText("Haiagaruのメディア先行取得・プレビュー生成を停止");only.setChecked(nativeOnly());root.addView(only);live.toggle(only,NATIVE_ONLY);
        TextView help=new TextView(activity);help.setText("ONではHaiagaru独自のGIF静止画・動画サムネイル生成、巡回画像保存とスレ一覧画像の先行取得を停止します。通常の画像はChMateで取得できます。既存キャッシュは下の自動削除を設定するまで保持します。カード画像等、各機能のキャッシュは別です。");root.addView(help);
        Spinner age=Haiagaru.addSpinner(root,activity,"画像・動画キャッシュの自動削除",new String[]{"削除しない","1日より古い","3日より古い","7日より古い","30日より古い"},0);
        int[] days={0,1,3,7,30};int saved=SettingsProfiles.prefs(activity).getInt(DAYS,0);for(int i=0;i<days.length;i++)if(saved==days[i])age.setSelection(i);
        new LiveSettings(SettingsProfiles.prefs(activity), () -> scheduleAfterChange(activity)).choice(age,DAYS,i->days[i]);
        addBudgetSettings(root, activity);
    }
    private static synchronized void scheduleAfterChange(Context context) {
        lastRun = -HOUR;
        schedule(context);
    }

    static void addBudgetSettings(LinearLayout root, android.app.Activity activity) {
        android.content.SharedPreferences prefs = SettingsProfiles.prefs(activity);
        LiveSettings storage = new LiveSettings(prefs, () -> scheduleAfterChange(activity));
        int[] sizes = {0, 128, 256, 512, 1024, 2048, 4096};
        int selected = 0;
        for (int i = 1; i < sizes.length; i++) if (prefs.getInt(LIMIT_MB, 0) == sizes[i]) selected = i;
        Spinner limit = Haiagaru.addSpinner(root, activity, "画像・動画キャッシュの合計上限",
                new String[]{"制限しない", "128 MB", "256 MB", "512 MB", "1 GB", "2 GB", "4 GB"}, selected);
        storage.choice(limit, LIMIT_MB, i -> sizes[i]);

        LiveSettings.Toggle include = new LiveSettings.Toggle(activity);
        include.setText("自動削除の対象にChMate標準の画像・動画キャッシュを含める");
        include.setChecked(prefs.getBoolean(INCLUDE_NATIVE, true));
        root.addView(include);
        storage.toggle(include, INCLUDE_NATIVE);

        TextView notice = new TextView(activity);
        notice.setText("アプリの起動・復帰時に最大1時間に1回、期限切れと上限超過を確認し、古いキャッシュから削除します。"
                + "作成・更新から1時間以内のファイルは容量整理を見送るため、一時的に上限を超える場合があります。"
                + "スレ本文・設定・メモ・共有ダウンロードは対象外です。再表示時は再通信が必要で、削除済みの画像は再取得できない場合があります。");
        root.addView(notice);

        LiveSettings.Toggle manual = new LiveSettings.Toggle(activity);
        manual.setText("Haiagaruの追加取得を手動操作のみにする");
        manual.setChecked(prefs.getBoolean(MANUAL_FETCH, false));
        root.addView(manual);
        new LiveSettings(prefs, () -> {
            GifAutoFetch.changed();
            ThreadListThumbnail.refresh();
            SiteCards.changed();
        }).toggle(manual, MANUAL_FETCH);
        TextView fetchHelp = new TextView(activity);
        fetchHelp.setText("スレ一覧画像、追加画像URL、GIF・動画プレビュー、Web・Xカードの自動取得を止めます。"
                + "リンクはタップして開けます。ChMate標準の画像自動ダウンロードは「サムネイル・画像」で調整してください。初期OFFです。");
        root.addView(fetchHelp);
    }

    private MediaCacheMaintenance(){}
}
