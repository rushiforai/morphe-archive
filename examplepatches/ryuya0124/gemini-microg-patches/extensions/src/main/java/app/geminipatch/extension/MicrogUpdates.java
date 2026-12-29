package app.geminipatch.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.DialogFragment;
import android.app.FragmentManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.net.Uri;
import android.os.Bundle;
import android.util.JsonReader;

import java.io.InputStreamReader;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.atomic.AtomicBoolean;

/** An advisory check only. This never downloads an APK or changes account access. */
public final class MicrogUpdates {
    private static final String PROVIDER = MicrogConfig.PACKAGE;
    // The numeric endpoint survives repository renames without following redirects.
    static final String API = "https://api.github.com/repositories/725874642/releases?per_page=100";
    private static final String RELEASES = "https://github.com/MorpheApp/morphe-microg/releases";
    private static final String PREFS = "morphe_microg_updates" + MicrogConfig.PREF_SUFFIX;
    private static final String TAG = "morphe.microg.update";
    private static final long HOUR = 3600000L;
    private static final AtomicBoolean busy = new AtomicBoolean();

    private MicrogUpdates() {}

    static String version(String tag) {
        if (tag == null || !tag.matches("[vV]?[0-9]{1,8}([.][0-9]{1,8}){2}(-dev[.][0-9]{1,8})?")) return null;
        return Character.isDigit(tag.charAt(0)) ? tag : tag.substring(1);
    }

    static boolean older(String installed, String latest) {
        if (installed == null || latest == null) return false;
        String[] a = installed.split("-dev[.]");
        String[] b = latest.split("-dev[.]");
        String[] aCore = a[0].split("[.]");
        String[] bCore = b[0].split("[.]");
        for (int i = 0; i < 3; i++) {
            int x = Integer.parseInt(aCore[i]), y = Integer.parseInt(bCore[i]);
            if (x != y) return x < y;
        }
        int x = a.length == 1 ? Integer.MAX_VALUE : Integer.parseInt(a[1]);
        int y = b.length == 1 ? Integer.MAX_VALUE : Integer.parseInt(b[1]);
        return x < y;
    }

    static boolean shouldUpdate(String current, String latest) {
        return latest != null && latest.startsWith(MicrogConfig.SERIES)
                && (MicrogConfig.SERIES.equals("8.") || !latest.contains("-dev."))
                && older(current, latest);
    }

    private static String releaseTag(JsonReader json) throws Exception {
        String tag = null;
        boolean draft = true, preview = true;
        json.beginObject();
        while (json.hasNext()) {
            switch (json.nextName()) {
                case "tag_name": tag = version(json.nextString()); break;
                case "draft": draft = json.nextBoolean(); break;
                case "prerelease": preview = json.nextBoolean(); break;
                default: json.skipValue();
            }
        }
        json.endObject();
        return draft || (preview && !MicrogConfig.SERIES.equals("8."))
                || tag == null || !tag.startsWith(MicrogConfig.SERIES) ? null : tag;
    }

    static String releasePage(String tag) {
        return RELEASES + (tag == null ? MicrogConfig.INSTALL_PATH : "/tag/" + tag);
    }

    static boolean due(long now, long next, boolean cached) {
        return next <= now || next - now > (cached ? 24 : 1) * HOUR;
    }

    private static String fetch() throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(API).openConnection();
        try {
            connection.setConnectTimeout(4000);
            connection.setReadTimeout(5000);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestProperty("User-Agent", "Gemini-microG-patches");
            connection.setRequestProperty("Accept", "application/vnd.github+json");
            if (connection.getResponseCode() != 200) return null;
            try (JsonReader json = new JsonReader(new InputStreamReader(connection.getInputStream(), "UTF-8"))) {
                String best = null;
                json.beginArray();
                while (json.hasNext()) {
                    String candidate = releaseTag(json);
                    if (candidate != null && (best == null || older(best, candidate))) best = candidate;
                }
                json.endArray();
                return best;
            }
        } finally {
            connection.disconnect();
        }
    }

    private enum Status { MISSING, DISABLED, UPDATE }

    static void check(Activity activity, String permissionTag) {
        if (activity.isFinishing() || activity.isDestroyed() || !busy.compareAndSet(false, true)) return;
        WeakReference<Activity> ref = new WeakReference<>(activity);
        Context context = activity.getApplicationContext();
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    checkInBackground(context, ref, permissionTag);
                } catch (Exception ignored) {
                    // Offline or unreadable provider or response. Never block Gemini.
                } finally {
                    busy.set(false);
                }
            }
        }, "microG-release-check").start();
    }

    private static void checkInBackground(Context context, WeakReference<Activity> ref,
                                          String permissionTag) throws Exception {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        PackageInfo info;
        try {
            info = context.getPackageManager().getPackageInfo(PROVIDER, 0);
        } catch (PackageManager.NameNotFoundException missing) {
            schedule(ref, permissionTag, Status.MISSING, null, null);
            return;
        }
        if (info.applicationInfo == null) return;
        if (!info.applicationInfo.enabled) {
            schedule(ref, permissionTag, Status.DISABLED, null, null);
            return;
        }
        if (prefs.contains("unavailable")) prefs.edit().remove("unavailable").remove("remind").apply();

        // Other GmsCore distributions use the same package with a 0.x version scheme.
        String current = version(info.versionName);
        if (current == null || current.startsWith("0.")) return;
        long now = System.currentTimeMillis();
        // Retry immediately on upgrade from the old, redirected endpoint.
        long next = prefs.getLong("nextById", 0);
        String latest = version(prefs.getString("latest", null));
        if (due(now, next, latest != null)) {
            prefs.edit().remove("next").remove("latest").putLong("nextById", now + HOUR).apply();
            latest = fetch();
            if (latest == null) return;
            prefs.edit().putLong("nextById", now + 24 * HOUR).putString("latest", latest).apply();
        }
        if (shouldUpdate(current, latest)) schedule(ref, permissionTag, Status.UPDATE, current, latest);
    }

    private static void schedule(WeakReference<Activity> ref, String permissionTag, Status status,
                                 String current, String latest) {
        // Allow the initial account prompt to settle before adding a dialog.
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override public void run() {
                Activity activity = ref.get();
                if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
                SharedPreferences prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                if (status == Status.UPDATE) {
                    if (latest.equals(prefs.getString("seen", null))) return;
                } else {
                    long remaining = prefs.getLong("remind", 0) - System.currentTimeMillis();
                    if (status.name().equals(prefs.getString("unavailable", null))
                            && remaining > 0 && remaining <= 24 * HOUR) return;
                }
                FragmentManager manager = activity.getFragmentManager();
                if (manager.isDestroyed() || manager.isStateSaved() ||
                        manager.findFragmentByTag(permissionTag) != null || manager.findFragmentByTag(TAG) != null) return;
                Bundle args = new Bundle();
                args.putString("status", status.name());
                args.putString("installed", current);
                args.putString("latest", latest);
                UpdateDialog dialog = new UpdateDialog();
                dialog.setArguments(args);
                dialog.show(manager, TAG);
            }
        }, 1500);
    }

    public static final class UpdateDialog extends DialogFragment implements DialogInterface.OnClickListener {
        public UpdateDialog() {}

        private Status status() {
            return Status.valueOf(getArguments().getString("status", "UPDATE"));
        }

        @Override public Dialog onCreateDialog(Bundle state) {
            String current = getArguments().getString("installed");
            String latest = getArguments().getString("latest");
            String language = getActivity().getResources().getConfiguration().getLocales().get(0).getLanguage();
            AccountText labels = new AccountText(getActivity());
            boolean ja = language.equals("ja"), ko = language.equals("ko");
            String title, message, open;
            switch (status()) {
                case MISSING:
                    title = ja ? "microG RE が見つかりません" : ko ? "microG RE를 찾을 수 없습니다" : "microG RE not found";
                    message = ja ? "ログインには、Gemini と同じプロファイルに microG RE をインストールしてください。セキュアフォルダで使う場合は、フォルダ内にも必要です。"
                            : ko ? "로그인하려면 Gemini와 같은 프로필에 microG RE를 설치하세요. 보안 폴더를 사용한다면 폴더 안에도 설치하세요."
                            : "To sign in, install microG RE in the same profile as Gemini. If you use Secure Folder, install it inside the folder too.";
                    open = ja ? "配布ページを開く" : ko ? "다운로드 페이지 열기" : "Get microG RE";
                    break;
                case DISABLED:
                    title = ja ? "microG RE が無効です" : ko ? "microG RE가 비활성화되어 있습니다" : "microG RE is disabled";
                    message = ja ? "ログインには microG RE が必要です。無効にしたときと同じ方法で有効に戻してください。"
                            : ko ? "로그인하려면 microG RE를 비활성화한 곳에서 다시 사용 설정하세요."
                            : "To sign in, turn microG RE back on where you disabled it.";
                    open = ja ? "アプリ情報を開く" : ko ? "앱 정보 열기" : "Open App info";
                    break;
                default:
                    title = ja ? "microG RE の更新があります" : ko ? "microG RE 업데이트" : "microG RE update available";
                    message = ja ? "現在のバージョンは " + current + " です。接続エラーが出る場合は、" + latest + " への更新をお試しください。"
                            : ko ? "현재 버전은 " + current + "입니다. 연결 오류가 발생하면 " + latest + " 버전으로 업데이트해 보세요."
                            : "You have " + current + ". If Gemini has trouble connecting, try updating to " + latest + ".";
                    open = ja ? "更新ページを開く" : ko ? "업데이트 페이지 열기" : "View update";
            }
            if (!ja && !ko && !"en".equals(language)) {
                title = "microG RE";
                message = status() == Status.MISSING ? labels.missing : status() == Status.DISABLED
                        ? labels.disabled : labels.update + "\n" + current + " → " + latest;
                open = status() == Status.DISABLED ? labels.info : labels.install;
            }
            title = title.replace("microG RE", MicrogConfig.LABEL);
            message = message.replace("microG RE", MicrogConfig.LABEL);
            open = open.replace("microG RE", MicrogConfig.LABEL);
            return new AlertDialog.Builder(getActivity()).setTitle(title).setMessage(message)
                    .setNegativeButton(labels.later, this)
                    .setPositiveButton(open, this)
                    .create();
        }

        @Override public void onClick(DialogInterface dialog, int which) {
            if (which == DialogInterface.BUTTON_POSITIVE) {
                try {
                    String tag = status() == Status.UPDATE
                            ? getArguments().getString("latest") : null;
                    startActivity(status() == Status.DISABLED
                            ? new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + PROVIDER))
                            : new Intent(Intent.ACTION_VIEW, Uri.parse(releasePage(tag))));
                } catch (RuntimeException unavailable) {
                    // Let the user retry later if the profile has no browser.
                    return;
                }
            }
            rememberChoice();
        }

        @Override public void onCancel(DialogInterface dialog) {
            rememberChoice();
            super.onCancel(dialog);
        }

        private void rememberChoice() {
            Activity activity = getActivity();
            if (activity == null) return;
            SharedPreferences.Editor editor = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit();
            if (status() == Status.UPDATE) editor.putString("seen", getArguments().getString("latest"));
            else editor.putString("unavailable", status().name())
                    .putLong("remind", System.currentTimeMillis() + 24 * HOUR);
            editor.apply();
        }
    }
}
