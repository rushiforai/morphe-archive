package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.Context;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Playback destination is independent from installation of the media viewer. */
public final class VideoPlaybackDestination {
    static final String MODE = "videoPlaybackDestination", APP = "videoPlaybackApp";
    static final int STANDARD = 0, DEDICATED = 1, DEFAULT_APP = 2, SELECTED_APP = 3, ASK = 4;
    private static final String OLD_ENABLED = "videoViewerEnabled";
    private static final String[] LABELS = {"ChMate標準（初期値）", "Haiagaru専用ビューア", "既定の動画アプリ", "指定した動画アプリ", "毎回選択"};
    private VideoPlaybackDestination() {}

    static boolean supported(Context context) {
        String version = RuntimeVersion.get(context);
        return "0.8.10.191 dev".equals(version) || "0.8.10.242 dev".equals(version);
    }

    static int mode(Context context) {
        SharedPreferences prefs = VideoViewerSettings.prefs(context);
        if (!supported(context)) return legacy(prefs, true);
        if (prefs.contains(MODE)) {
            int mode = prefs.getInt(MODE, STANDARD);
            return mode >= STANDARD && mode <= ASK ? mode : STANDARD;
        }
        return legacy(prefs, false);
    }

    static int legacy(SharedPreferences prefs, boolean oldDefault) {
        if (!prefs.getBoolean(OLD_ENABLED, true) || prefs.getBoolean(VideoViewerSettings.VIDEO_NATIVE, false)) return STANDARD;
        return oldDefault || prefs.contains(OLD_ENABLED) || prefs.contains(VideoViewerSettings.VIDEO_NATIVE) ? DEDICATED : STANDARD;
    }

    static boolean external(Context context) { return mode(context) >= DEFAULT_APP; }

    /** Snapshot the old explicit setting once, lazily when settings are opened. */
    static void migrate(Context context) {
        if (!supported(context)) return;
        SharedPreferences prefs = VideoViewerSettings.prefs(context);
        if (!prefs.contains(MODE) && (prefs.contains(OLD_ENABLED) || prefs.contains(VideoViewerSettings.VIDEO_NATIVE)))
            prefs.edit().putInt(MODE, legacy(prefs, false)).apply();
    }

    static void addSettings(LinearLayout root, Activity activity) {
        migrate(activity);
        SharedPreferences prefs = VideoViewerSettings.prefs(activity);
        Spinner choice = Haiagaru.addSpinner(root, activity, "動画の再生先", LABELS, mode(activity));
        Button choose = new Button(activity);
        choose.setTag(SettingLinkEntry.KEY_TAG, APP);
        SettingsProfiles.observeRowSetting(APP, prefs.getString(APP, ""), "");
        Runnable refresh = () -> {
            String selected = prefs.getString(APP, "");
            choose.setText("指定する動画アプリ：" + appLabel(activity, selected));
            choose.setEnabled(mode(activity) == SELECTED_APP);
        };
        refresh.run();
        root.addView(choose);
        new LiveSettings(prefs, refresh).choice(choice, MODE);
        choose.setOnClickListener(v -> {
            Map<String, ResolveInfo> apps = players(activity, typed(Uri.parse("https://example.invalid/video.mp4")));
            if (apps.isEmpty()) { Toast.makeText(activity, "対応する動画アプリがありません", Toast.LENGTH_LONG).show(); return; }
            pick(activity, apps, name -> {
                prefs.edit().putString(APP, name).apply();
                SettingsProfiles.observeRowValue(APP, name);
                refresh.run();
            }, null);
        });
        TextView help = new TextView(activity);
        help.setText("端末の設定と従来の再生先を保持します。動画URLを開けないアプリには動画を一時取得して渡します（最大128MB・60秒）。選択済みのアプリが使えない場合は選択画面を表示します。画像・GIFの切替は独立して利用できます。YouTubeは専用ビューアを選んだときのみアプリ内再生に対応します。");
        root.addView(help);
    }

    private static String appLabel(Context context, String name) {
        if (name.isEmpty()) return "未選択";
        try { return context.getPackageManager().getApplicationLabel(context.getPackageManager().getApplicationInfo(name, 0)).toString(); }
        catch (PackageManager.NameNotFoundException unavailable) { return name; }
    }

    static String mime(Uri uri) {
        String path = uri.getPath();
        String lower = path == null ? "" : path.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".webm")) return "video/webm";
        if (lower.endsWith(".mov")) return "video/quicktime";
        if (lower.endsWith(".3gp") || lower.endsWith(".3gpp")) return "video/3gpp";
        return "video/mp4";
    }

    static Intent typed(Uri uri) { return new Intent(Intent.ACTION_VIEW).setDataAndType(uri, mime(uri)); }

    static void route(Intent intent, Context context) {
        intent.setClass(context, ExternalVideoPlaybackActivity.class);
    }

    private static Intent localProbe(Context context, Intent request) {
        String path = request.getData().getPath();
        String extension = path == null || !path.contains(".") ? ".mp4" : path.substring(path.lastIndexOf('.'));
        Uri uri = Uri.parse("content://" + context.getPackageName() + ".haiagaru.video-cache/sample" + extension);
        return new Intent(Intent.ACTION_VIEW).setDataAndType(uri, request.getType());
    }

    /** Include content-only viewers, while preserving the direct streaming path when available. */
    static Map<String, ResolveInfo> players(Context context, Intent request) {
        PackageManager manager = context.getPackageManager();
        Map<String, ResolveInfo> result = new LinkedHashMap<>();
        Intent web = new Intent(Intent.ACTION_VIEW, Uri.parse("https://example.invalid/"));
        Intent local = localProbe(context, request);
        java.util.Set<String> browsers = new java.util.HashSet<>(), localPlayers = new java.util.HashSet<>();
        for (ResolveInfo info : manager.queryIntentActivities(web, PackageManager.MATCH_DEFAULT_ONLY))
            if (info.activityInfo != null) browsers.add(info.activityInfo.packageName);
        for (ResolveInfo info : manager.queryIntentActivities(local, PackageManager.MATCH_DEFAULT_ONLY))
            if (info.activityInfo != null) localPlayers.add(info.activityInfo.packageName);
        for (ResolveInfo info : manager.queryIntentActivities(request, PackageManager.MATCH_DEFAULT_ONLY)) {
            if (info.activityInfo == null || !info.activityInfo.exported) continue;
            String name = info.activityInfo.packageName;
            if (name.equals(context.getPackageName()) || name.equals("com.android.providers.downloads.ui")
                    || (browsers.contains(name) && !localPlayers.contains(name))) continue;
            result.putIfAbsent(name, info);
        }
        for (ResolveInfo info : manager.queryIntentActivities(local, PackageManager.MATCH_DEFAULT_ONLY)) {
            if (info.activityInfo == null || !info.activityInfo.exported) continue;
            String name = info.activityInfo.packageName;
            if (name.equals(context.getPackageName()) || name.equals("com.android.providers.downloads.ui")) continue;
            result.putIfAbsent(name, info);
        }
        return result;
    }

    static ResolveInfo handler(Context context, Intent request, String name) {
        Intent target = new Intent(request).setPackage(name);
        for (ResolveInfo info : context.getPackageManager().queryIntentActivities(target, PackageManager.MATCH_DEFAULT_ONLY))
            if (info.activityInfo != null && info.activityInfo.exported) return info;
        return null;
    }

    static boolean open(Activity activity, Intent request, String name) {
        ResolveInfo info = handler(activity, request, name);
        if (info == null) return false;
        activity.startActivity(new Intent(request).setComponent(new ComponentName(name, info.activityInfo.name)));
        return true;
    }

    private interface Selected { void select(String name); }
    private static void pick(Activity activity, Map<String, ResolveInfo> apps, Selected selected, Runnable cancelled) {
        String[] names = apps.keySet().toArray(new String[0]);
        String[] labels = new String[names.length];
        for (int i = 0; i < names.length; i++) labels[i] = appLabel(activity, names[i]);
        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(activity).setTitle("動画を開くアプリ")
                .setItems(labels, (d, which) -> selected.select(names[which]))
                .setNegativeButton("キャンセル", (d, which) -> { if (cancelled != null) cancelled.run(); }).create();
        dialog.setOnCancelListener(d -> { if (cancelled != null) cancelled.run(); });
        dialog.show();
    }

    static void launch(Activity activity, Intent request, int mode) {
        Map<String, ResolveInfo> apps = players(activity, request);
        if (apps.isEmpty()) {
            Toast.makeText(activity, "再生できる動画アプリが見つかりません", Toast.LENGTH_LONG).show();
            activity.finish(); return;
        }
        String name = null;
        if (mode == SELECTED_APP) name = VideoViewerSettings.prefs(activity).getString(APP, "");
        else if (mode == DEFAULT_APP) {
            ResolveInfo resolved = activity.getPackageManager().resolveActivity(request, PackageManager.MATCH_DEFAULT_ONLY);
            if (resolved != null && resolved.activityInfo != null) {
                name = resolved.activityInfo.packageName;
                if (apps.containsKey(name)) apps.put(name, resolved);
            }
            if (!apps.containsKey(name) && apps.size() == 1) name = apps.keySet().iterator().next();
        }
        Selected open = chosen -> {
            try {
                if (!open(activity, request, chosen)) {
                    if (activity instanceof ExternalVideoPlaybackActivity && DirectVideoUrls.supported(request.getDataString())) {
                        ((ExternalVideoPlaybackActivity)activity).downloadFor(chosen);
                        return;
                    }
                    Toast.makeText(activity, "選択した動画アプリで開けませんでした", Toast.LENGTH_LONG).show();
                }
            }
            catch (RuntimeException unavailable) { Toast.makeText(activity, "選択した動画アプリで開けませんでした", Toast.LENGTH_LONG).show(); }
            activity.finish();
        };
        if (apps.containsKey(name)) open.select(name);
        else pick(activity, apps, chosen -> {
            if (mode == SELECTED_APP) VideoViewerSettings.prefs(activity).edit().putString(APP, chosen).apply();
            open.select(chosen);
        }, activity::finish);
    }
}
