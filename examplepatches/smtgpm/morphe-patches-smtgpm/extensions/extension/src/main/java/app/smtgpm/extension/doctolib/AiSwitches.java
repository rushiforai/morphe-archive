/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.extension.doctolib;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Iterator;
import java.util.Locale;

import okhttp3.MediaType;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Turns off the AI features in the app configuration ("Disable AI features"). The server sends
 * {@code feature_switches}, a tree of booleans: the AI assistant chat ({@code ai_chat_*}, also
 * grouped under objects such as {@code ai_chat_entrypoints}), its consent screen
 * ({@code ai_assistant_consent_enabled}) and its tab in the care chat
 * ({@code on_demand_care_chat_assistant_tab_enabled}).
 */
final class AiSwitches {
    private static final String TAG = "DoctolibNetwork";

    private AiSwitches() {
    }

    static Response rewrite(Response response) {
        try {
            ResponseBody body = response.body();
            if (body == null) return response;
            MediaType type = body.contentType();
            String text = body.string();
            String patched = text;
            try {
                JSONObject json = new JSONObject(text);
                JSONObject switches = json.optJSONObject("feature_switches");
                if (switches != null) {
                    int count = turnOff(switches, false);
                    patched = json.toString();
                    Log.i(TAG, "Turned off " + count + " AI feature switches");
                }
            } catch (Throwable e) {
                Log.w(TAG, "Cannot rewrite configuration", e);
            }
            return response.newBuilder().body(ResponseBody.create(patched, type)).build();
        } catch (Throwable e) {
            Log.w(TAG, "Cannot read configuration", e);
            return response;
        }
    }

    /** A switch, or a group of switches, of an AI feature. */
    static boolean isAiKey(String key) {
        key = key.toLowerCase(Locale.ROOT);
        return key.startsWith("ai_") || key.contains("_ai_") || key.endsWith("_ai")
                || key.contains("assistant");
    }

    /** Sets the AI switches to false; inside an AI group every "…enabled" switch is AI. */
    private static int turnOff(JSONObject object, boolean insideAiGroup) throws Exception {
        int count = 0;
        Iterator<String> keys = object.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            Object value = object.get(key);
            boolean ai = insideAiGroup || isAiKey(key);
            if (value instanceof JSONObject) {
                count += turnOff((JSONObject) value, ai);
            } else if (value instanceof JSONArray) {
                JSONArray array = (JSONArray) value;
                for (int i = 0; i < array.length(); i++) {
                    if (array.get(i) instanceof JSONObject) count += turnOff(array.getJSONObject(i), ai);
                }
            } else if (value instanceof Boolean && ai
                    && !key.toLowerCase(Locale.ROOT).endsWith("_disabled")) {
                if ((Boolean) value) count++;
                object.put(key, false);
            }
        }
        return count;
    }
}
