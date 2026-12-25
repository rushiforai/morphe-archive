/*
 * Copyright 2026 Duy-D3v
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.smartlife;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.security.SecureRandom;

/**
 * Persists the Rolling Door widget configuration (door name, captured Close/Pause/Open commands,
 * and a per-install secret token that prevents external apps from forging widget broadcasts).
 */
public final class RollingDoorStore {
    public static final String SLOT_CLOSE = "close";
    public static final String SLOT_PAUSE = "pause";
    public static final String SLOT_OPEN = "open";

    public static final String MODE_DPS = "dps";
    public static final String MODE_API = "api";

    private static final String PREFS_NAME = "fakh_rolling_door";
    private static final String KEY_TITLE = "door_title";
    private static final String KEY_TOKEN = "secret_token";
    private static final String KEY_LAST_STATUS = "last_status";
    private static final String KEY_CMD_PREFIX = "cmd_";
    private static final int MAX_TITLE_LEN = 40;
    private static final int MAX_PAYLOAD_LEN = 8192;

    private RollingDoorStore() {
    }

    public static final class CommandSpec {
        public final String mode;
        public final String devId;
        public final String dpsJson;
        public final String deviceClass;
        public final String apiName;
        public final String apiVersion;
        public final String postDataJson;
        public final long gid;
        public final boolean sessionRequire;

        private CommandSpec(
                String mode,
                String devId,
                String dpsJson,
                String deviceClass,
                String apiName,
                String apiVersion,
                String postDataJson,
                long gid,
                boolean sessionRequire
        ) {
            this.mode = mode;
            this.devId = devId == null ? "" : devId.trim();
            this.dpsJson = dpsJson == null ? "" : dpsJson.trim();
            this.deviceClass = deviceClass == null ? "" : deviceClass.trim();
            this.apiName = apiName == null ? "" : apiName.trim();
            this.apiVersion = apiVersion == null ? "1.0" : apiVersion.trim();
            this.postDataJson = postDataJson == null ? "" : postDataJson.trim();
            this.gid = gid;
            this.sessionRequire = sessionRequire;
        }

        public static CommandSpec dps(String devId, String dpsJson, String deviceClass) {
            return new CommandSpec(MODE_DPS, devId, dpsJson, deviceClass, "", "", "", 0L, true);
        }

        public static CommandSpec api(String apiName, String apiVersion, String postDataJson, long gid, boolean sessionRequire) {
            return new CommandSpec(MODE_API, "", "", "", apiName, apiVersion, postDataJson, gid, sessionRequire);
        }

        public boolean isValid() {
            if (MODE_DPS.equals(mode)) {
                return !devId.isEmpty() && !dpsJson.isEmpty() && dpsJson.length() <= MAX_PAYLOAD_LEN;
            }
            if (MODE_API.equals(mode)) {
                return !apiName.isEmpty() && postDataJson.length() <= MAX_PAYLOAD_LEN;
            }
            return false;
        }

        public String summary() {
            if (MODE_DPS.equals(mode)) {
                String shortId = devId.length() > 8 ? devId.substring(0, 8) + "…" : devId;
                String shortDps = dpsJson.length() > 36 ? dpsJson.substring(0, 36) + "…" : dpsJson;
                return "DPS [" + shortId + "] " + shortDps;
            }
            if (MODE_API.equals(mode)) {
                return "API [" + apiName + " v" + apiVersion + "]";
            }
            return "Chưa ghi";
        }

        public String toJson() {
            JSONObject obj = new JSONObject();
            try {
                obj.put("mode", mode);
                obj.put("devId", devId);
                obj.put("dpsJson", dpsJson);
                obj.put("deviceClass", deviceClass);
                obj.put("apiName", apiName);
                obj.put("apiVersion", apiVersion);
                obj.put("postDataJson", postDataJson);
                obj.put("gid", gid);
                obj.put("sessionRequire", sessionRequire);
            } catch (JSONException ignored) {
                return "";
            }
            return obj.toString();
        }

        public static CommandSpec fromJson(String raw) {
            if (raw == null || raw.trim().isEmpty()) return null;
            try {
                JSONObject obj = new JSONObject(raw);
                String mode = obj.optString("mode", "");
                CommandSpec spec = new CommandSpec(
                        mode,
                        obj.optString("devId", ""),
                        obj.optString("dpsJson", ""),
                        obj.optString("deviceClass", ""),
                        obj.optString("apiName", ""),
                        obj.optString("apiVersion", "1.0"),
                        obj.optString("postDataJson", ""),
                        obj.optLong("gid", 0L),
                        obj.optBoolean("sessionRequire", true)
                );
                return spec.isValid() ? spec : null;
            } catch (JSONException ignored) {
                return null;
            }
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isValidSlot(String slot) {
        return SLOT_CLOSE.equals(slot) || SLOT_PAUSE.equals(slot) || SLOT_OPEN.equals(slot);
    }

    public static String slotLabelVi(String slot) {
        if (SLOT_CLOSE.equals(slot)) return "Đóng";
        if (SLOT_PAUSE.equals(slot)) return "Dừng";
        if (SLOT_OPEN.equals(slot)) return "Mở";
        return "";
    }

    public static String getTitle(Context context) {
        String title = prefs(context).getString(KEY_TITLE, "Cửa Trước");
        if (title == null || title.trim().isEmpty()) return "Cửa Trước";
        return title.trim();
    }

    public static void setTitle(Context context, String title) {
        String clean = title == null ? "" : title.trim();
        if (clean.isEmpty()) clean = "Cửa Trước";
        if (clean.length() > MAX_TITLE_LEN) clean = clean.substring(0, MAX_TITLE_LEN);
        prefs(context).edit().putString(KEY_TITLE, clean).apply();
    }

    public static String getLastStatus(Context context) {
        String status = prefs(context).getString(KEY_LAST_STATUS, "");
        return status == null ? "" : status;
    }

    public static void setLastStatus(Context context, String status) {
        String clean = status == null ? "" : status.trim();
        if (clean.length() > 80) clean = clean.substring(0, 80);
        prefs(context).edit().putString(KEY_LAST_STATUS, clean).apply();
    }

    public static CommandSpec getCommand(Context context, String slot) {
        if (!isValidSlot(slot)) return null;
        return CommandSpec.fromJson(prefs(context).getString(KEY_CMD_PREFIX + slot, null));
    }

    public static void saveCommand(Context context, String slot, CommandSpec spec) {
        if (!isValidSlot(slot)) return;
        if (spec == null || !spec.isValid()) {
            prefs(context).edit().remove(KEY_CMD_PREFIX + slot).apply();
            return;
        }
        prefs(context).edit().putString(KEY_CMD_PREFIX + slot, spec.toJson()).apply();
    }

    public static int configuredCount(Context context) {
        int count = 0;
        if (getCommand(context, SLOT_CLOSE) != null) count++;
        if (getCommand(context, SLOT_PAUSE) != null) count++;
        if (getCommand(context, SLOT_OPEN) != null) count++;
        return count;
    }

    /** Returns the per-install random token used to authenticate widget broadcast intents. */
    public static synchronized String secretToken(Context context) {
        SharedPreferences sp = prefs(context);
        String token = sp.getString(KEY_TOKEN, null);
        if (token != null && token.length() >= 32) return token;
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        StringBuilder sb = new StringBuilder(32);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        token = sb.toString();
        sp.edit().putString(KEY_TOKEN, token).apply();
        return token;
    }

    public static boolean verifyToken(Context context, String candidate) {
        if (candidate == null || candidate.isEmpty()) return false;
        String expected = secretToken(context);
        if (expected.length() != candidate.length()) return false;
        int diff = 0;
        for (int i = 0; i < expected.length(); i++) {
            diff |= expected.charAt(i) ^ candidate.charAt(i);
        }
        return diff == 0;
    }
}
