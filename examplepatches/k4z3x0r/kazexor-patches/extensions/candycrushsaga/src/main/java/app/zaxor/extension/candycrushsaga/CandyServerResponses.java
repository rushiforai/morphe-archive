/*
 * Copyright (C) 2026 hxreborn & KazeXor Contributors
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Additional term under GPLv3 Section 7(b): Preserve credit to hxreborn
 * (https://github.com/hxreborn/morphe-patches) in Appropriate Legal Notices.
 */
package app.zaxor.extension.candycrushsaga;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.io.SequenceInputStream;
import java.net.HttpURLConnection;
import java.net.URLConnection;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

@SuppressWarnings("unused")
public final class CandyServerResponses {

    private static final int MAX_BYTES = 8 * 1024 * 1024;
    private static final int BUFFER_BYTES = 8192;
    private static final int GZIP_FIRST = 0x1f;
    private static final int GZIP_SECOND = 0x8b;

    private static final String SETTINGS = "ApplicationSettingsApi.getSettings";
    private static final String SAGA_RATING_LEVELS = "ccsm.rating.levels";
    private static final String PLUGINS = "UopFeatureStatusApi.getAllPlugins";
    private static final String POPUPS = "CandyPopupConfigApi.getPopupUpdatedConfig";

    private static final Set<String> AD_PLUGINS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "ads_ool", "ads_egp", "ads_pre_level", "ads_map_balloon", "ads_treat_machine",
            "ads_hard_level_offer", "ads_arcade", "ads_quest", "ads_episode_race",
            "ads_skip_an_ad", "mini_ads_game", "ads_interstitials"
    )));

    private static final Set<String> EVENT_PLUGINS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "episode_race", "chocolate_box", "club_clash", "club_quest",
            "crushomaster", "cannon_frenzy", "leaderboard_event"
    )));

    private static final String[] OFFER_CATEGORIES = {
            "dynamic_offer", "build_a_bundle", "endless_offer", "booster_offer_popup",
            "sale", "milestone_offer", "hard_level_offer", "onfire_offer",
            "piggy_bank", "season_pass", "economy_loyalty", "marketing_message"
    };

    private CandyServerResponses() {}

    /** Replaced at patch time with a bytecode reader for the King RPC task's [B requestBody field. */
    public static byte[] requestBody(Object task) {
        return null;
    }

    public static InputStream open(URLConnection connection, Object task) throws IOException {
        InputStream source = connection.getInputStream();
        if (!(connection instanceof HttpURLConnection)) {
            return source;
        }
        HttpURLConnection http = (HttpURLConnection) connection;
        byte[] request = requestBody(task);
        if (!"POST".equals(http.getRequestMethod())
                || !"/rpc/ClientApi".equals(http.getURL().getPath())
                || request == null || request.length > MAX_BYTES) {
            return source;
        }
        Set<String> targets = selectedMethods();
        if (targets.isEmpty()) return source;
        return response(source, request, targets, selectedPlugins(), CandyCrushCore.isActive(CandyCrushCore.Feature.REMOVE_OFFER_POPUPS));
    }

    static InputStream response(InputStream source, byte[] request, Set<String> targets, Set<String> plugins, boolean removeOffers)
            throws IOException {
        if (request == null || request.length > MAX_BYTES || targets.isEmpty()) return source;
        Map<String, String> methods;
        try {
            methods = methods(decode(request), targets);
        } catch (IOException | JSONException ex) {
            return source;
        }
        if (methods.isEmpty()) return source;
        try {
            return bufferResponse(source, methods, plugins, removeOffers);
        } catch (IOException | RuntimeException ex) {
            try { source.close(); } catch (IOException closeErr) { ex.addSuppressed(closeErr); }
            throw ex;
        }
    }

    private static InputStream bufferResponse(InputStream source, Map<String, String> methods, Set<String> plugins, boolean removeOffers)
            throws IOException {
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        byte[] buf = new byte[BUFFER_BYTES];
        while (true) {
            if (Thread.currentThread().isInterrupted()) throw new InterruptedIOException("RPC interrupted");
            int count = source.read(buf);
            if (count < 0) break;
            original.write(buf, 0, count);
            if (original.size() > MAX_BYTES) {
                return new SequenceInputStream(new ByteArrayInputStream(original.toByteArray()), source);
            }
        }
        byte[] bytes = original.toByteArray();
        try {
            String decoded = decode(bytes);
            String edited = edit(decoded, methods, plugins, removeOffers);
            if (!decoded.equals(edited)) {
                byte[] replacement = edited.getBytes(StandardCharsets.UTF_8);
                if (replacement.length > MAX_BYTES) throw new IOException("Edited payload exceeds limit");
                if (isGzip(bytes)) {
                    ByteArrayOutputStream compressed = new ByteArrayOutputStream();
                    try (GZIPOutputStream gz = new GZIPOutputStream(compressed)) { gz.write(replacement); }
                    replacement = compressed.toByteArray();
                }
                bytes = replacement;
            }
        } catch (IOException | JSONException ignored) {}
        return new SequenceInputStream(new ByteArrayInputStream(bytes), source);
    }

    private static Set<String> selectedMethods() {
        Set<String> targets = new HashSet<>();
        if (CandyCrushCore.isActive(CandyCrushCore.Feature.REMOVE_OFFER_POPUPS)) targets.add(POPUPS);
        if (CandyCrushCore.isActive(CandyCrushCore.Feature.REMOVE_AD_OFFERS)
                || CandyCrushCore.isActive(CandyCrushCore.Feature.REMOVE_RATING_PROMPTS)
                || CandyCrushCore.isActive(CandyCrushCore.Feature.DISABLE_EVENTS)) {
            targets.add(PLUGINS);
        }
        if (CandyCrushCore.isActive(CandyCrushCore.Feature.REMOVE_RATING_PROMPTS)) targets.add(SETTINGS);
        return targets;
    }

    private static Set<String> selectedPlugins() {
        Set<String> plugins = new HashSet<>();
        if (CandyCrushCore.isActive(CandyCrushCore.Feature.REMOVE_AD_OFFERS)) plugins.addAll(AD_PLUGINS);
        if (CandyCrushCore.isActive(CandyCrushCore.Feature.REMOVE_RATING_PROMPTS)) plugins.add("rate_app");
        if (CandyCrushCore.isActive(CandyCrushCore.Feature.DISABLE_EVENTS)) plugins.addAll(EVENT_PLUGINS);
        return plugins;
    }

    static Map<String, String> methods(String request, Set<String> targets) throws JSONException {
        Map<String, String> methods = new HashMap<>();
        for (CandyJsonText call : CandyJsonText.parseShallow(request).values) {
            CandyJsonText method = call.fields.get("method");
            CandyJsonText id = call.fields.get("id");
            if (method != null && id != null && targets.contains(method.string())) {
                methods.put(id.raw(), method.string());
            }
        }
        return methods;
    }

    static String edit(String response, Map<String, String> methods, Set<String> plugins, boolean removeOffers) throws JSONException {
        TreeMap<Integer, Replacement> edits = new TreeMap<>();
        for (CandyJsonText reply : CandyJsonText.parseShallow(response).values) {
            CandyJsonText id = reply.fields.get("id");
            CandyJsonText result = reply.fields.get("result");
            if (id == null || result == null) continue;
            String method = methods.get(id.raw());
            if (method == null) continue;
            result = CandyJsonText.expand(result);
            if (POPUPS.equals(method) && removeOffers) {
                CandyJsonText config = result.fields.get("configJsonString");
                if (config != null) {
                    edits.put(config.start, new Replacement(config.end, JSONObject.quote(blockOffers(config.string()))));
                    CandyCrushCore.recordServerHit(CandyCrushCore.Feature.REMOVE_OFFER_POPUPS.featureId);
                }
            } else if (PLUGINS.equals(method)) {
                for (CandyJsonText plugin : result.values) {
                    CandyJsonText name = plugin.fields.get("name");
                    CandyJsonText enabled = plugin.fields.get("enabled");
                    if (name != null && enabled != null && plugins.contains(name.string())) {
                        edits.put(enabled.start, new Replacement(enabled.end, "false"));
                        if (AD_PLUGINS.contains(name.string())) CandyCrushCore.recordServerHit(CandyCrushCore.Feature.REMOVE_AD_OFFERS.featureId);
                        if (EVENT_PLUGINS.contains(name.string())) CandyCrushCore.recordServerHit(CandyCrushCore.Feature.DISABLE_EVENTS.featureId);
                        if ("rate_app".equals(name.string())) CandyCrushCore.recordServerHit(CandyCrushCore.Feature.REMOVE_RATING_PROMPTS.featureId);
                    }
                }
            } else if (SETTINGS.equals(method)) {
                for (CandyJsonText setting : result.values) {
                    CandyJsonText name = setting.fields.get("name");
                    CandyJsonText value = setting.fields.get("value");
                    if (name != null && value != null && SAGA_RATING_LEVELS.equals(name.string())) {
                        edits.put(value.start, new Replacement(value.end, "\"\""));
                        CandyCrushCore.recordServerHit(CandyCrushCore.Feature.REMOVE_RATING_PROMPTS.featureId);
                    }
                }
            }
        }
        return splice(response, edits);
    }

    static String blockOffers(String config) throws JSONException {
        CandyJsonText states = CandyJsonText.parse(config).fields.get("configuration_states");
        if (states == null) return config;
        TreeMap<Integer, Replacement> edits = new TreeMap<>();
        for (CandyJsonText state : states.values) {
            CandyJsonText block = state.fields.get("block_list");
            CandyJsonText cats = block != null ? block.fields.get("categories") : null;
            if (cats != null && cats.text.charAt(cats.start) != '[') throw new JSONException("Popup category list rejected");
            StringBuilder add = new StringBuilder();
            for (String cat : OFFER_CATEGORIES) {
                boolean present = false;
                for (CandyJsonText existing : (cats != null ? cats.values : Collections.<CandyJsonText>emptyList())) {
                    present |= cat.equals(existing.string());
                }
                if (!present) {
                    if ((cats != null && !cats.values.isEmpty()) || add.length() > 0) add.append(',');
                    add.append(JSONObject.quote(cat));
                }
            }
            if (cats != null) {
                String orig = cats.raw();
                edits.put(cats.start, new Replacement(cats.end, orig.substring(0, orig.length() - 1) + add + "]"));
            } else if (block != null) {
                edits.put(block.start, new Replacement(block.end, appendField(block, "categories", "[" + add + "]")));
            } else {
                edits.put(state.start, new Replacement(state.end, appendField(state, "block_list", "{\"categories\":[" + add + "]}")));
            }
        }
        return splice(config, edits);
    }

    private static String appendField(CandyJsonText obj, String key, String val) throws JSONException {
        if (obj.text.charAt(obj.start) != '{') throw new JSONException("Popup object rejected");
        String orig = obj.raw();
        return orig.substring(0, orig.length() - 1) + (obj.fields.isEmpty() ? "" : ",") + JSONObject.quote(key) + ":" + val + "}";
    }

    private static String splice(String text, TreeMap<Integer, Replacement> edits) throws JSONException {
        if (edits.isEmpty()) return text;
        StringBuilder out = new StringBuilder(text);
        for (Map.Entry<Integer, Replacement> e : edits.descendingMap().entrySet()) {
            out.replace(e.getKey(), e.getValue().end, e.getValue().text);
        }
        return out.toString();
    }

    private static boolean isGzip(byte[] bytes) {
        return bytes.length > 1 && (bytes[0] & 0xff) == GZIP_FIRST && (bytes[1] & 0xff) == GZIP_SECOND;
    }

    private static String decode(byte[] bytes) throws IOException {
        InputStream in = new ByteArrayInputStream(bytes);
        if (isGzip(bytes)) in = new GZIPInputStream(in);
        try (InputStream src = in; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[BUFFER_BYTES];
            int count;
            while ((count = src.read(buf)) != -1) {
                if (count > MAX_BYTES - out.size()) throw new IOException("Payload exceeds byte limit");
                out.write(buf, 0, count);
            }
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(out.toByteArray()))
                    .toString();
        }
    }

    private static final class Replacement {
        final int end;
        final String text;
        Replacement(int end, String text) { this.end = end; this.text = text; }
    }
}
