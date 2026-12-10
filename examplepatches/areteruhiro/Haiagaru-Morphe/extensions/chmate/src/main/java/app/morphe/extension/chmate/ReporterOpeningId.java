package app.morphe.extension.chmate;

import android.app.Activity;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.Charset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Resolves the opening post separately from the reporter token in a thread subject. */
final class ReporterOpeningId {
    private static final int MAX_RECORD_BYTES = 64 * 1024;
    private static final Pattern ID = Pattern.compile("(?:^|\\s)ID:([A-Za-z0-9+/.]{4,32})(?=\\s|$)");
    private static final ExecutorService FETCH = Executors.newSingleThreadExecutor();
    // Title-only native NG screens need a known thread ID. Duplicate titles are ambiguous.
    private static final LinkedHashMap<String, Long> THREADS = new LinkedHashMap<String, Long>(64, .75f, true) {
        @Override protected boolean removeEldestEntry(java.util.Map.Entry<String, Long> entry) {
            return size() > 1024;
        }
    };

    static synchronized void remember(String scope, long thread, String title) {
        if (scope == null || thread <= 0 || EdgeReporterId.suffix(title) == null) return;
        String key = key(scope, title);
        Long saved = THREADS.get(key);
        THREADS.put(key, saved == null || saved == thread ? thread : -1L);
    }

    static synchronized ThreadWatchRules.Target target(Object board, String title) {
        String scope = EdgeReporterId.scope(board);
        if (scope == null || title == null) return null;
        Long number = THREADS.get(key(scope, title));
        if (number == null || number <= 0) return null;
        if (scope.equals("edge:liveedge")) return ThreadWatchRules.fromParts("bbs.eddibb.cc", "liveedge", number);
        if (scope.startsWith("kenmo:")) return ThreadWatchRules.fromParts("kenmo.org", scope.substring(6), number);
        return null;
    }

    private static String key(String scope, String title) {
        return scope + "\n" + title.trim();
    }

    static void confirm(Activity activity, String board, ThreadWatchRules.Target target, Runnable saveReporter,
                        java.util.function.BooleanSupplier saveReporterWithId) {
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (20 * activity.getResources().getDisplayMetrics().density);
        content.setPadding(padding, 0, padding, 0);
        Switch both = new Switch(activity);
        both.setText("レス1の投稿者IDもNGにする");
        both.setEnabled(target != null);
        content.addView(both);
        TextView status = new TextView(activity);
        status.setText(target == null ? "対象スレを特定できません。スレを開いてから操作してください。"
                : "レス1の投稿者IDを取得し、この板のNGIDに追加します。");
        content.addView(status);
        HaiagaruDialog dialog = new HaiagaruDialog.Builder(activity).setTitle("記者IDをNGにする")
                .setView(content).setNegativeButton("キャンセル", null).setPositiveButton("登録", null).create();
        dialog.setOnShowListener(shown -> dialog.getButton(-1).setOnClickListener(view -> {
            if (!view.isEnabled()) return;
            if (!both.isChecked()) {
                dialog.dismiss();
                saveReporter.run();
                return;
            }
            both.setEnabled(false);
            view.setEnabled(false);
            status.setText("レス1の投稿者IDを取得中…");
            FETCH.execute(() -> {
                String id = null;
                try { id = lookup(activity.getApplicationContext(), board, target); }
                catch (IOException | RuntimeException unavailable) {
                    Log.w("HaiagaruReporter", "Opening DAT unavailable", unavailable);
                }
                String result = id;
                activity.runOnUiThread(() -> {
                    if (!dialog.isShowing() || activity.isFinishing() || activity.isDestroyed()) return;
                    if (result == null) {
                        status.setText("レス1の投稿者IDを取得できませんでした。オフにすると記者IDのみ登録できます。");
                        both.setEnabled(true);
                        view.setEnabled(true);
                        return;
                    }
                    try {
                        NativeNgStore ids = new NativeNgStore(activity, "ID");
                        List<NativeNgStore.Entry> entries = ids.entries();
                        short flags = WacchoiSuffixNg.registrationFlags((short) 0, false, true, false, false);
                        NativeNgStore.Entry existing = ExistingNgActions.find(entries, result, board, flags);
                        if (existing == null && entries.size() >= Haiagaru.getNgRegistrationLimit())
                            throw new IllegalStateException("NGIDの登録上限を超えます");
                        if (!saveReporterWithId.getAsBoolean()) {
                            dialog.dismiss();
                            return;
                        }
                        if (existing == null) ids.updateAndVerify(null, ids.item(result, flags, System.currentTimeMillis(), board));
                        else if ((existing.flags & 4) != 0) ExistingNgActions.change(ids, existing, 1);
                        PersonalNgSubmissions.changed();
                        dialog.dismiss();
                        Toast.makeText(activity, "記者IDとレス1の投稿者IDをNGに登録しました", Toast.LENGTH_SHORT).show();
                    } catch (Exception failure) {
                        Log.w("HaiagaruReporter", "Opening post NG registration failed", failure);
                        status.setText("レス1のNGIDを登録できませんでした。NG一覧と登録上限を確認してください。");
                        both.setEnabled(true);
                        view.setEnabled(true);
                    }
                });
            });
        }));
        dialog.show();
    }

    static String parse(String record) {
        String[] fields = record.split("<>", 5);
        if (fields.length < 5) return null;
        String header = org.jsoup.Jsoup.parseBodyFragment(fields[2]).text();
        Matcher match = ID.matcher(header);
        return match.find() ? match.group(1) : null;
    }

    private static String lookup(android.content.Context app, String board, ThreadWatchRules.Target target) throws IOException {
        if (!board.isEmpty() && !board.contains("/") && !board.contains("\\") && !board.contains("..")) {
            java.io.File cached = new java.io.File(new java.io.File(HaiagaruSyncSnapshot.externalRoot(app), "dat"),
                    board + "_" + target.id + ".dat");
            if (cached.isFile()) {
                try (InputStream input = new java.io.FileInputStream(cached)) {
                    byte[] data = EdgeOpeningDat.read(input, MAX_RECORD_BYTES);
                    if (data.length > 0 && (data.length < MAX_RECORD_BYTES || data[data.length - 1] == '\n')) {
                        String id = parse(new String(data, Charset.forName("windows-31j")));
                        if (id != null) return id;
                    }
                } catch (IOException ignored) {
                    // A cache entry can disappear during a ChMate refresh.
                }
            }
        }
        return fetch(target);
    }

    private static String fetch(ThreadWatchRules.Target target) throws IOException {
        URI address = URI.create(target.dat);
        for (int remaining = 0; remaining < 3; remaining++) {
            HttpURLConnection connection = (HttpURLConnection) address.toURL().openConnection();
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setRequestProperty("User-Agent", "Monazilla/1.00");
            try {
                int status = connection.getResponseCode();
                if (status >= 300 && status < 400) {
                    String location = connection.getHeaderField("Location");
                    if (location == null) return null;
                    URI redirected = address.resolve(location);
                    if (!"https".equals(redirected.getScheme()) || !address.getHost().equalsIgnoreCase(redirected.getHost())
                            || redirected.getPort() != -1 || redirected.getUserInfo() != null) return null;
                    address = redirected;
                    continue;
                }
                if (status != HttpURLConnection.HTTP_OK) return null;
                try (InputStream input = connection.getInputStream()) {
                    byte[] data = EdgeOpeningDat.read(input, MAX_RECORD_BYTES);
                    if (data.length == MAX_RECORD_BYTES && data[data.length - 1] != '\n') return null;
                    String type = connection.getContentType();
                    String charset = type != null && type.toLowerCase(Locale.ROOT).contains("utf-8") ? "UTF-8" : "windows-31j";
                    return parse(new String(data, Charset.forName(charset)));
                }
            } finally { connection.disconnect(); }
        }
        return null;
    }

    private ReporterOpeningId() {}
}
