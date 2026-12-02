package app.template.extension.zalo.update;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.LinearLayout;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.ui.ZaloUi;

public final class ZenUpdateNotice {
    private static final String REPOSITORY = "MrZen287/zensetting-patches";
    private static final String METADATA = "https://raw.githubusercontent.com/" + REPOSITORY + "/main/patches-bundle.json";

    private ZenUpdateNotice() {}

    public static void attach(LinearLayout list, Context context, boolean dark, boolean vietnamese) {
        Version installed = Version.parse(NezumiLog.bundleVersion());
        if (installed == null) return;
        View row = ZaloUi.row(context, vietnamese ? "Có bản vá Zen mới" : "A new Zen patch is available",
            ZaloUi.gearIcon(context), true, dark, null);
        row.setVisibility(View.GONE);
        list.addView(row);
        new Thread(() -> {
            String latest = latestVersion();
            Version available = Version.parse(latest);
            if (available == null || installed.compareTo(available) >= 0) return;
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                if (!row.isAttachedToWindow()) return;
                ZaloUi.rowTitle(row).setText((vietnamese ? "Bản vá mới · Zen " : "New patch · Zen ") + latest);
                row.setOnClickListener(view -> {
                    Uri page = Uri.parse("https://github.com/" + REPOSITORY + "/releases/tag/v" + latest);
                    try { context.startActivity(new Intent(Intent.ACTION_VIEW, page)); }
                    catch (android.content.ActivityNotFoundException ignored) {}
                });
                row.setVisibility(View.VISIBLE);
            });
        }, "Zen patch update").start();
    }

    private static String latestVersion() {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(METADATA).openConnection();
            connection.setConnectTimeout(4000);
            connection.setReadTimeout(4000);
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) return null;
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream result = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    if (result.size() + count > 64 * 1024) return null;
                    result.write(buffer, 0, count);
                }
                String version = new JSONObject(new String(result.toByteArray(), StandardCharsets.UTF_8)).optString("version");
                return version.matches("[0-9]+\\.[0-9]+\\.[0-9]+") ? version : null;
            }
        } catch (Exception ignored) {
            return null;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }
}
