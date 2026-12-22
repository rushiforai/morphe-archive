/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.extension.pinedrama.featuregatelab;

import android.content.Context;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import app.morphe.extension.pinedrama.settings.L10n;
import app.morphe.extension.shared.settings.SettingsJson;

/**
 * Serialization, bounded gzip/JSON decoding, and import summary view helpers for Feature Gate
 * Lab loaded-values exports and imports.
 */
final class FeatureGateLabExport {
    static final int MAX_JSON_IMPORT_BYTES = 16 * 1024 * 1024;
    static final SettingsJson.Limits IMPORT_JSON_LIMITS = new SettingsJson.Limits(
            24, 1 << 20, 64 * 1024, 1 << 16, MAX_JSON_IMPORT_BYTES);

    static final class ExportPayload {
        final byte[] gzipBytes;
        final int count;

        ExportPayload(byte[] gzipBytes, int count) {
            this.gzipBytes = gzipBytes;
            this.count = count;
        }
    }

    private FeatureGateLabExport() {}

    /** The import's counts as lines a reader can take in, with the first rejection selectable. */
    static LinearLayout importResultView(
            Context context,
            int accepted,
            int matched,
            int unavailable,
            int rejected,
            String firstRejection
    ) {
        LinearLayout lines = new LinearLayout(context);
        lines.setOrientation(LinearLayout.VERTICAL);
        int side = FeatureGateLabUi.dp(context, 20);
        lines.setPadding(side, FeatureGateLabUi.dp(context, 8), side, 0);
        if (accepted > 0) {
            lines.addView(FeatureGateLabUi.body(context, L10n.f(context, "Imported %1$d values", accepted)),
                    FeatureGateLabUi.matchWrap());
        }
        lines.addView(FeatureGateLabUi.label(context, L10n.f(context, "%1$d already matched", matched)),
                FeatureGateLabUi.matchWrap());
        lines.addView(FeatureGateLabUi.label(context, L10n.f(context, "%1$d unavailable", unavailable)),
                FeatureGateLabUi.matchWrap());
        lines.addView(FeatureGateLabUi.label(context, L10n.f(context, "%1$d rejected", rejected)),
                FeatureGateLabUi.matchWrap());
        if (firstRejection != null) {
            lines.addView(FeatureGateLabUi.label(context, L10n.t(context, "First rejection:")),
                    FeatureGateLabUi.matchWrap());
            TextView rejection = FeatureGateLabUi.body(context, firstRejection);
            rejection.setTextIsSelectable(true);
            lines.addView(rejection, FeatureGateLabUi.matchWrap());
        }
        return lines;
    }

    static ExportPayload buildExportPayload(FeatureGateCatalog.Snapshot currentSnapshot)
            throws Exception {
        if (currentSnapshot == null) throw new IllegalStateException("No loaded Feature Gate Lab snapshot");

        JSONArray rules = new JSONArray();
        for (FeatureGateCatalog.Entry entry : currentSnapshot.entries) {
            if (!entry.loaded || !entry.actionable) continue;
            String type = entry.type.toUpperCase(Locale.ROOT);
            if (!isPrimitiveType(type)) continue;
            String value = entry.currentValue == null ? "" : entry.currentValue;
            if (value.isEmpty() && !"STRING".equals(type)) continue;

            JSONObject item = new JSONObject();
            item.put("manager", entry.manager);
            item.put("key", entry.key);
            item.put("type", type);
            item.put("value", value);
            item.put("force", false);
            rules.put(item);
        }

        JSONObject root = new JSONObject();
        root.put("schema", 1);
        root.put("payload_kind", "loaded_values");
        root.put("target", "TikTok global");
        root.put("tiktok_version", FeatureGateLabStore.targetVersion());
        root.put("exported_at_ms", System.currentTimeMillis());
        root.put("entry_count", rules.length());
        root.put("rules", rules);
        JSONArray settingsManagerObservations =
                FeatureGateLabRuntime.settingsManagerObservationsJson();
        root.put("settings_manager_observation_count", settingsManagerObservations.length());
        root.put("settings_manager_observations", settingsManagerObservations);

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(bytes)) {
            gzip.write(root.toString().getBytes(StandardCharsets.UTF_8));
        }
        return new ExportPayload(bytes.toByteArray(), rules.length());
    }

    static JSONObject readLoadedJson(byte[] encoded) throws Exception {
        byte[] json = isGzip(encoded) ? readGzipJson(encoded) : encoded;
        return SettingsJson.parseObject(json, IMPORT_JSON_LIMITS);
    }

    static boolean isGzip(byte[] encoded) {
        return encoded.length >= 2 && (encoded[0] & 0xff) == 0x1f
                && (encoded[1] & 0xff) == 0x8b;
    }

    static byte[] readGzipJson(byte[] compressed) throws Exception {
        try (GZIPInputStream gzip = new GZIPInputStream(new ByteArrayInputStream(compressed))) {
            return readLimited(gzip, MAX_JSON_IMPORT_BYTES);
        }
    }

    static byte[] readLimited(InputStream input, int maxBytes) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        long total = 0;
        int read;
        while ((read = input.read(buffer)) != -1) {
            total += read;
            if (total > maxBytes) throw new IllegalArgumentException("File exceeds the import size limit");
            output.write(buffer, 0, read);
        }
        return output.toByteArray();
    }

    static boolean isPrimitiveType(String type) {
        return "BOOLEAN".equals(type) || "INT".equals(type) || "LONG".equals(type)
                || "FLOAT".equals(type) || "DOUBLE".equals(type) || "STRING".equals(type);
    }

    static boolean isStringField(JSONObject object, String key) {
        return object.has(key) && object.opt(key) instanceof String;
    }
}
