package app.dabrogost.extension.twitch.emotes;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pure message and GraphQL payload rewriter for third-party emotes (7TV, BTTV, FFZ):
 * <ul>
 *   <li>Live IRC WebSocket frames ({@code PRIVMSG}, {@code USERNOTICE}, and {@code ROOMSTATE} prefetch).</li>
 *   <li>{@code ChatHistory} ({@code recentChatMessages}) GraphQL fragments.</li>
 *   <li>{@code ChatEmoteSets} and {@code UserEmotes} GraphQL responses (Emote Picker + Autocomplete + local echo).</li>
 *   <li>{@code EmoteCard} / {@code EmoteCardQuery} GraphQL tap-to-preview synthesis.</li>
 * </ul>
 */
public final class EmoteMessageRewriter {
    private static final int MAX_ZERO_WIDTH_OVERLAYS = 3;
    private static final Set<String> LOGGED_IRC_ROOMS = ConcurrentHashMap.newKeySet();
    private static final Set<String> LOGGED_HISTORY_ROOMS = ConcurrentHashMap.newKeySet();

    private EmoteMessageRewriter() {
    }

    // -------------------------------------------------------------------------
    // 1. Live IRC WebSocket rewriting (PRIVMSG, USERNOTICE, ROOMSTATE)
    // -------------------------------------------------------------------------

    /**
     * Transforms an incoming WebSocket text frame (which may contain multiple {@code \r\n}-delimited
     * IRC lines). Non-IRC payloads (such as Hermes PubSub JSON) are returned untouched in O(1).
     */
    public static String transformIrcWebSocketFrame(String frame, ThirdPartyEmoteConfig.Snapshot cfg) {
        if (frame == null || frame.isEmpty() || cfg == null || !cfg.enabled) {
            return frame;
        }
        // Fast reject: JSON PubSub frames start with '{' and IRC messages with tags start with '@'
        if (frame.charAt(0) == '{') {
            return frame;
        }
        if (!frame.contains("PRIVMSG ") && !frame.contains("USERNOTICE ") && !frame.contains("ROOMSTATE ")) {
            return frame;
        }

        // Preserve trailing CRLF exactly
        String[] lines = frame.split("\r\n", -1);
        boolean modified = false;
        StringBuilder out = null;

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            String rewritten = line;
            if (!line.isEmpty() && line.charAt(0) == '@') {
                if (line.contains(" ROOMSTATE ")) {
                    String roomId = extractIrcTag(line, "room-id");
                    if (roomId != null && !roomId.isEmpty()) {
                        ThirdPartyEmoteStore.prefetchChannelAsync(roomId);
                    }
                } else if (line.contains(" PRIVMSG ") || line.contains(" USERNOTICE ")) {
                    String roomId = extractIrcTag(line, "room-id");
                    String sourceRoomId = extractIrcTag(line, "source-room-id");
                    if (roomId != null && !roomId.isEmpty()) {
                        ThirdPartyEmoteStore.prefetchChannelAsync(roomId);
                    }
                    if (sourceRoomId != null && !sourceRoomId.isEmpty() && !sourceRoomId.equals(roomId)) {
                        ThirdPartyEmoteStore.prefetchChannelAsync(sourceRoomId);
                    }
                    Map<String, ThirdPartyEmote> emoteMap =
                            ThirdPartyEmoteStore.getChannelEmoteMap(roomId, cfg);
                    if (sourceRoomId != null && !sourceRoomId.isEmpty() && !sourceRoomId.equals(roomId)) {
                        Map<String, ThirdPartyEmote> sourceMap =
                                ThirdPartyEmoteStore.getChannelEmoteMap(sourceRoomId, cfg);
                        if (!sourceMap.isEmpty()) {
                            LinkedHashMap<String, ThirdPartyEmote> combined = new LinkedHashMap<>(sourceMap);
                            combined.putAll(emoteMap);
                            emoteMap = combined;
                        }
                    }
                    if (!emoteMap.isEmpty()) {
                        rewritten = rewriteSingleIrcLine(line, emoteMap, cfg.zeroWidth);
                        if (!rewritten.equals(line) && roomId != null && LOGGED_IRC_ROOMS.add(roomId)) {
                            Log.i(ThirdPartyEmoteConfig.TAG,
                                    "Rewrote live IRC chat emotes in room " + roomId
                                            + " (available=" + emoteMap.size() + ")");
                        }
                    }
                }
            }
            if (!modified && !rewritten.equals(line)) {
                modified = true;
                out = new StringBuilder(frame.length() + 128);
                for (int prev = 0; prev < i; prev++) {
                    if (prev > 0) out.append("\r\n");
                    out.append(lines[prev]);
                }
            }
            if (modified) {
                if (i > 0) out.append("\r\n");
                out.append(rewritten);
            }
        }
        return modified ? out.toString() : frame;
    }

    /** Pure single-line IRC rewriter (directly unit-testable with any custom emote map). */
    public static String rewriteSingleIrcLine(
            String line,
            Map<String, ThirdPartyEmote> emoteMap,
            boolean enableZeroWidth
    ) {
        if (line == null || line.isEmpty() || line.charAt(0) != '@'
                || emoteMap == null || emoteMap.isEmpty()) {
            return line;
        }
        int tagsEnd = line.indexOf(' ');
        if (tagsEnd <= 1) {
            return line;
        }
        String tagsPart = line.substring(1, tagsEnd);
        String rest = line.substring(tagsEnd + 1);

        // Locate trailing message body after "PRIVMSG #chan :" or "USERNOTICE #chan :"
        int cmdIdx = rest.indexOf(" PRIVMSG ");
        if (cmdIdx < 0) {
            cmdIdx = rest.indexOf(" USERNOTICE ");
        }
        if (cmdIdx < 0) {
            return line;
        }
        int bodyColon = rest.indexOf(" :", cmdIdx);
        if (bodyColon < 0) {
            return line;
        }
        String rawBody = rest.substring(bodyColon + 2);
        if (rawBody.isEmpty()) {
            return line;
        }

        // Twitch strips \u0001ACTION ...\u0001 before applying emote ranges (see parsePrivmsgLine)
        String body = rawBody;
        if (rawBody.startsWith("\u0001ACTION ") && rawBody.endsWith("\u0001") && rawBody.length() > 9) {
            body = rawBody.substring(8, rawBody.length() - 1);
        }

        // Parse existing native Twitch emotes tag
        String existingEmotesTag = extractTagFromSection(tagsPart, "emotes");
        List<EmoteSpan> spans = parseExistingEmotesTag(existingEmotesTag);

        // Tokenize body by whitespace using Unicode codepoint indices (matching JS Array.from)
        List<WordToken> words = tokenizeByCodePoints(body);
        if (words.isEmpty()) {
            return line;
        }

        boolean changed = false;
        // Build ordered list of emote tokens (native + matched third-party)
        List<EmoteSpan> merged = new ArrayList<>(spans.size() + 4);
        // Track native ranges sorted by start
        Collections.sort(spans, Comparator.comparingInt(a -> a.start));

        int nativeIdx = 0;
        for (int w = 0; w < words.size(); w++) {
            WordToken tok = words.get(w);
            // Advance native pointer past earlier spans
            while (nativeIdx < spans.size() && spans.get(nativeIdx).end < tok.start) {
                merged.add(spans.get(nativeIdx++));
            }
            // Check if this word overlaps a native Twitch emote span
            if (nativeIdx < spans.size() && overlaps(tok.start, tok.end,
                    spans.get(nativeIdx).start, spans.get(nativeIdx).end)) {
                EmoteSpan nativeSpan = spans.get(nativeIdx++);
                // Check if zero-width 3rd-party emotes immediately follow this native emote!
                if (enableZeroWidth) {
                    List<ThirdPartyEmote> overlays = collectFollowingZeroWidth(words, w + 1, emoteMap, spans, nativeIdx);
                    if (!overlays.isEmpty()) {
                        int endPos = words.get(w + overlays.size()).end;
                        String compositeId = buildCompositeId("tw_" + nativeSpan.id, overlays);
                        merged.add(new EmoteSpan(compositeId, nativeSpan.start, endPos));
                        w += overlays.size();
                        changed = true;
                        continue;
                    }
                }
                merged.add(nativeSpan);
                continue;
            }

            ThirdPartyEmote match = emoteMap.get(tok.text);
            if (match == null) {
                continue;
            }
            if (enableZeroWidth) {
                List<ThirdPartyEmote> overlays = collectFollowingZeroWidth(words, w + 1, emoteMap, spans, nativeIdx);
                if (!overlays.isEmpty()) {
                    int endPos = words.get(w + overlays.size()).end;
                    String compositeId = buildCompositeId(match.syntheticId, overlays);
                    merged.add(new EmoteSpan(compositeId, tok.start, endPos));
                    w += overlays.size();
                    changed = true;
                    continue;
                }
            }
            merged.add(new EmoteSpan(match.syntheticId, tok.start, tok.end));
            changed = true;
        }
        while (nativeIdx < spans.size()) {
            merged.add(spans.get(nativeIdx++));
        }

        if (!changed) {
            return line;
        }
        String newEmotesTag = serializeEmotesTag(merged);
        String newTagsPart = replaceOrAppendTag(tagsPart, "emotes", newEmotesTag);
        return "@" + newTagsPart + " " + rest;
    }

    private static List<ThirdPartyEmote> collectFollowingZeroWidth(
            List<WordToken> words,
            int startWordIdx,
            Map<String, ThirdPartyEmote> emoteMap,
            List<EmoteSpan> nativeSpans,
            int nativeIdx
    ) {
        List<ThirdPartyEmote> overlays = null;
        for (int j = startWordIdx; j < words.size(); j++) {
            if (overlays != null && overlays.size() >= MAX_ZERO_WIDTH_OVERLAYS) {
                break;
            }
            WordToken next = words.get(j);
            // Must not collide with a native emote
            if (nativeIdx < nativeSpans.size() && overlaps(next.start, next.end,
                    nativeSpans.get(nativeIdx).start, nativeSpans.get(nativeIdx).end)) {
                break;
            }
            ThirdPartyEmote candidate = emoteMap.get(next.text);
            if (candidate == null || !candidate.zeroWidth) {
                break;
            }
            if (overlays == null) {
                overlays = new ArrayList<>(2);
            }
            overlays.add(candidate);
        }
        return overlays != null ? overlays : Collections.emptyList();
    }

    public static String buildCompositeId(String baseLayerId, List<ThirdPartyEmote> overlays) {
        StringBuilder sb = new StringBuilder(64);
        sb.append(ThirdPartyEmote.ZERO_WIDTH_PREFIX).append(baseLayerId);
        for (ThirdPartyEmote ov : overlays) {
            sb.append('~').append(ov.syntheticId);
        }
        return sb.toString();
    }

    private static boolean overlaps(int aStart, int aEnd, int bStart, int bEnd) {
        return aStart <= bEnd && bStart <= aEnd;
    }

    private static final class WordToken {
        final String text;
        final int start; // inclusive codepoint index
        final int end;   // inclusive codepoint index

        WordToken(String text, int start, int end) {
            this.text = text;
            this.start = start;
            this.end = end;
        }
    }

    private static final class EmoteSpan {
        final String id;
        final int start;
        final int end;

        EmoteSpan(String id, int start, int end) {
            this.id = id;
            this.start = start;
            this.end = end;
        }
    }

    private static List<WordToken> tokenizeByCodePoints(String body) {
        List<WordToken> tokens = new ArrayList<>();
        int cpIdx = 0;
        int charIdx = 0;
        int len = body.length();
        while (charIdx < len) {
            int cp = body.codePointAt(charIdx);
            int cc = Character.charCount(cp);
            if (isWhitespaceCp(cp)) {
                charIdx += cc;
                cpIdx++;
                continue;
            }
            int wordStartChar = charIdx;
            int wordStartCp = cpIdx;
            while (charIdx < len) {
                cp = body.codePointAt(charIdx);
                if (isWhitespaceCp(cp)) {
                    break;
                }
                charIdx += Character.charCount(cp);
                cpIdx++;
            }
            tokens.add(new WordToken(body.substring(wordStartChar, charIdx), wordStartCp, cpIdx - 1));
        }
        return tokens;
    }

    private static boolean isWhitespaceCp(int cp) {
        return cp == ' '
                || cp == '\t'
                || cp == '\r'
                || cp == '\n'
                || cp == 0x034F   // Combining Grapheme Joiner (Chatterino/7TV duplicate-message bypass)
                || cp == 0x200B   // Zero-Width Space
                || cp == 0x200C   // Zero-Width Non-Joiner
                || cp == 0x200D   // Zero-Width Joiner
                || cp == 0xFEFF   // BOM / Zero-Width No-Break Space
                || cp == 0xE0000; // Tag Space (7TV/Chatterino duplicate-message bypass)
    }

    private static List<EmoteSpan> parseExistingEmotesTag(String emotesTag) {
        List<EmoteSpan> spans = new ArrayList<>();
        if (emotesTag == null || emotesTag.isEmpty()) {
            return spans;
        }
        String[] entries = emotesTag.split("/");
        for (String entry : entries) {
            int colon = entry.indexOf(':');
            if (colon <= 0 || colon + 1 >= entry.length()) continue;
            String id = entry.substring(0, colon);
            String[] ranges = entry.substring(colon + 1).split(",");
            for (String r : ranges) {
                int dash = r.indexOf('-');
                if (dash <= 0 || dash + 1 >= r.length()) continue;
                try {
                    int s = Integer.parseInt(r.substring(0, dash));
                    int e = Integer.parseInt(r.substring(dash + 1));
                    if (s >= 0 && e >= s) {
                        spans.add(new EmoteSpan(id, s, e));
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return spans;
    }

    private static String serializeEmotesTag(List<EmoteSpan> spans) {
        LinkedHashMap<String, List<String>> grouped = new LinkedHashMap<>();
        for (EmoteSpan s : spans) {
            List<String> ranges = grouped.get(s.id);
            if (ranges == null) {
                ranges = new ArrayList<>(2);
                grouped.put(s.id, ranges);
            }
            ranges.add(s.start + "-" + s.end);
        }
        StringBuilder sb = new StringBuilder(spans.size() * 24);
        boolean first = true;
        for (Map.Entry<String, List<String>> e : grouped.entrySet()) {
            if (!first) sb.append('/');
            first = false;
            sb.append(e.getKey()).append(':');
            List<String> r = e.getValue();
            for (int i = 0; i < r.size(); i++) {
                if (i > 0) sb.append(',');
                sb.append(r.get(i));
            }
        }
        return sb.toString();
    }

    static String extractIrcTag(String line, String key) {
        if (line == null || line.isEmpty() || line.charAt(0) != '@') {
            return null;
        }
        int space = line.indexOf(' ');
        if (space <= 1) {
            return null;
        }
        return extractTagFromSection(line.substring(1, space), key);
    }

    private static String extractTagFromSection(String tagsPart, String key) {
        String prefix = key + "=";
        int start = 0;
        int len = tagsPart.length();
        while (start < len) {
            int semi = tagsPart.indexOf(';', start);
            int end = semi < 0 ? len : semi;
            if (end - start >= prefix.length() && tagsPart.startsWith(prefix, start)) {
                return tagsPart.substring(start + prefix.length(), end);
            }
            if (semi < 0) break;
            start = semi + 1;
        }
        return null;
    }

    private static String replaceOrAppendTag(String tagsPart, String key, String value) {
        String prefix = key + "=";
        int start = 0;
        int len = tagsPart.length();
        while (start < len) {
            int semi = tagsPart.indexOf(';', start);
            int end = semi < 0 ? len : semi;
            if (end - start >= prefix.length() && tagsPart.startsWith(prefix, start)) {
                return tagsPart.substring(0, start) + prefix + value + tagsPart.substring(end);
            }
            if (semi < 0) break;
            start = semi + 1;
        }
        return tagsPart + ";" + prefix + value;
    }

    // -------------------------------------------------------------------------
    // 2. GraphQL inspection & rewriting (ChatEmoteSets, UserEmotes, ChatHistory, EmoteCard)
    // -------------------------------------------------------------------------

    public static boolean shouldInspectGqlRequest(String requestJson, ThirdPartyEmoteConfig.Snapshot cfg) {
        if (requestJson == null || requestJson.isEmpty() || cfg == null || !cfg.enabled) {
            return false;
        }
        if ((cfg.picker || cfg.autocomplete)
                && (requestJson.contains("ChatEmoteSets") || requestJson.contains("UserEmotes"))) {
            return true;
        }
        if (requestJson.contains("ChatHistory")
                || requestJson.contains("recentChatMessages")
                || requestJson.contains("TheatrePortalPreload")) {
            return true;
        }
        if (cfg.preview && (requestJson.contains("EmoteCard")
                && (requestJson.contains(ThirdPartyEmote.SYNTHETIC_PREFIX)
                || requestJson.contains(ThirdPartyEmote.ZERO_WIDTH_PREFIX)))) {
            return true;
        }
        return false;
    }

    /**
     * Checks if a GraphQL request is a standalone {@code EmoteCard} / {@code EmoteCardQuery} for a
     * synthetic third-party emote ID and returns the synthesized GraphQL JSON response (so tapping
     * a 3rd-party emote opens Twitch's native Emote Card immediately without a failed server call).
     */
    public static String trySynthesizeEmoteCardResponse(
            String requestJson,
            ThirdPartyEmoteConfig.Snapshot cfg
    ) {
        if (requestJson == null || requestJson.isEmpty() || cfg == null || !cfg.enabled || !cfg.preview) {
            return null;
        }
        if (!requestJson.contains("EmoteCard")
                || (!requestJson.contains(ThirdPartyEmote.SYNTHETIC_PREFIX)
                && !requestJson.contains(ThirdPartyEmote.ZERO_WIDTH_PREFIX))) {
            return null;
        }
        try {
            Object parsed = new JSONTokener(requestJson.trim()).nextValue();
            if (parsed instanceof JSONObject) {
                JSONObject op = (JSONObject) parsed;
                String emoteId = extractSyntheticEmoteCardId(op);
                if (emoteId != null) {
                    return buildSyntheticEmoteCardEnvelope(emoteId).toString();
                }
            } else if (parsed instanceof JSONArray) {
                JSONArray batch = (JSONArray) parsed;
                if (batch.length() == 1) {
                    JSONObject op = batch.optJSONObject(0);
                    String emoteId = extractSyntheticEmoteCardId(op);
                    if (emoteId != null) {
                        JSONArray respArr = new JSONArray();
                        respArr.put(buildSyntheticEmoteCardEnvelope(emoteId));
                        return respArr.toString();
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static String extractSyntheticEmoteCardId(JSONObject op) {
        if (op == null) return null;
        String opName = op.optString("operationName", "");
        if (!"EmoteCard".equals(opName) && !"EmoteCardQuery".equals(opName)) {
            return null;
        }
        JSONObject vars = op.optJSONObject("variables");
        if (vars == null) return null;
        String id = vars.optString("emoteID", vars.optString("emoteId", ""));
        return ThirdPartyEmote.isSyntheticId(id) ? id : null;
    }

    public static JSONObject buildSyntheticEmoteCardEnvelope(String emoteId) throws JSONException {
        String token = emoteId;
        String ownerDisplayName = "Third-Party Emote";
        String ownerLogin = "thirdparty";
        String setId = "m3p_set";

        if (emoteId.startsWith(ThirdPartyEmote.ZERO_WIDTH_PREFIX)) {
            String spec = emoteId.substring(ThirdPartyEmote.ZERO_WIDTH_PREFIX.length());
            String[] parts = spec.split("~");
            StringBuilder tokSb = new StringBuilder();
            List<String> providerOrder = new ArrayList<>();
            for (int i = 0; i < parts.length; i++) {
                String part = parts[i];
                if (part.startsWith("tw_")) {
                    if (tokSb.length() > 0) tokSb.append(" + ");
                    tokSb.append("Twitch");
                    if (!providerOrder.contains("Twitch")) {
                        providerOrder.add("Twitch");
                    }
                } else {
                    ThirdPartyEmote e = ThirdPartyEmoteStore.getBySyntheticId(part);
                    if (tokSb.length() > 0) tokSb.append(" + ");
                    tokSb.append(e != null ? e.code : part);
                    if (e != null) {
                        if (!providerOrder.contains(e.provider.displayName)) {
                            providerOrder.add(e.provider.displayName);
                        }
                        setId = "m3p_" + e.provider.prefix + "_" + e.scope.name().toLowerCase();
                    }
                }
            }
            if (tokSb.length() > 0) token = tokSb.toString();
            if (!providerOrder.isEmpty()) {
                StringBuilder provSb = new StringBuilder();
                for (int i = 0; i < providerOrder.size(); i++) {
                    if (i > 0) provSb.append(" + ");
                    provSb.append(providerOrder.get(i));
                }
                ownerDisplayName = EmoteCardLabelOverlay.formatCompositeEmoteSubtitle(provSb.toString());
            } else {
                ownerDisplayName = EmoteCardLabelOverlay.formatCompositeEmoteSubtitle(null);
            }
        } else {
            ThirdPartyEmote emote = ThirdPartyEmoteStore.getBySyntheticId(emoteId);
            if (emote != null) {
                token = emote.code;
                ownerDisplayName = EmoteCardLabelOverlay.formatSingleEmoteSubtitle(emote);
                ownerLogin = emote.provider.prefix;
                setId = "m3p_" + emote.provider.prefix + "_" + emote.scope.name().toLowerCase();
            }
        }

        EmoteCardLabelOverlay.registerSyntheticCard(token, ownerDisplayName);
        String markedToken = token + EmoteCardLabelOverlay.SYNTHETIC_TOKEN_MARKER;

        JSONObject ownerSelf = new JSONObject();
        ownerSelf.put("follower", JSONObject.NULL);
        ownerSelf.put("subscriptionBenefit", JSONObject.NULL);

        JSONObject ownerChannel = new JSONObject();
        ownerChannel.put("__typename", "Channel");
        ownerChannel.put("id", "morphe_" + ownerLogin);
        ownerChannel.put("localEmoteSets", new JSONArray());

        JSONObject owner = new JSONObject();
        owner.put("__typename", "User");
        owner.put("id", "morphe_" + ownerLogin);
        owner.put("login", ownerLogin);
        owner.put("displayName", ownerDisplayName);
        owner.put("stream", JSONObject.NULL);
        owner.put("self", ownerSelf);
        owner.put("channel", ownerChannel);
        owner.put("subscriptionProducts", new JSONArray());

        JSONObject emoteObj = new JSONObject();
        emoteObj.put("__typename", "Emote");
        emoteObj.put("id", emoteId);
        emoteObj.put("token", markedToken);
        emoteObj.put("type", "GLOBALS");
        emoteObj.put("subscriptionTier", JSONObject.NULL);
        emoteObj.put("setID", setId);
        emoteObj.put("owner", owner);
        emoteObj.put("subscriptionProduct", JSONObject.NULL);
        emoteObj.put("subscriptionSummaries", new JSONArray());
        emoteObj.put("bitsBadgeTierSummary", JSONObject.NULL);

        JSONObject data = new JSONObject();
        data.put("emote", emoteObj);

        JSONObject envelope = new JSONObject();
        envelope.put("data", data);
        return envelope;
    }

    /**
     * Rewrites a GraphQL response (single object or batch array) to inject third-party emotes into
     * {@code ChatEmoteSets}, {@code UserEmotes}, {@code ChatHistory}, and batched {@code EmoteCard}
     * responses.
     */
    public static String rewriteGqlResponse(
            String requestJson,
            String responseJson,
            ThirdPartyEmoteConfig.Snapshot cfg
    ) {
        if (requestJson == null || responseJson == null || responseJson.isEmpty()
                || cfg == null || !cfg.enabled) {
            return null;
        }
        try {
            Object reqParsed = new JSONTokener(requestJson.trim()).nextValue();
            Object respParsed = new JSONTokener(responseJson.trim()).nextValue();
            if (reqParsed instanceof JSONObject && respParsed instanceof JSONObject) {
                boolean mod = rewriteSingleGqlOperation(
                        (JSONObject) reqParsed, (JSONObject) respParsed, cfg);
                return mod ? respParsed.toString() : null;
            }
            if (reqParsed instanceof JSONArray && respParsed instanceof JSONArray) {
                JSONArray reqArr = (JSONArray) reqParsed;
                JSONArray respArr = (JSONArray) respParsed;
                int count = Math.min(reqArr.length(), respArr.length());
                boolean any = false;
                for (int i = 0; i < count; i++) {
                    JSONObject reqOp = reqArr.optJSONObject(i);
                    JSONObject respEnv = respArr.optJSONObject(i);
                    if (reqOp != null && respEnv != null) {
                        any |= rewriteSingleGqlOperation(reqOp, respEnv, cfg);
                    }
                }
                return any ? respArr.toString() : null;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static boolean rewriteSingleGqlOperation(
            JSONObject reqOp,
            JSONObject respEnvelope,
            ThirdPartyEmoteConfig.Snapshot cfg
    ) throws JSONException {
        String opName = reqOp.optString("operationName", "");
        JSONObject vars = reqOp.optJSONObject("variables");

        if (cfg.preview && ("EmoteCard".equals(opName) || "EmoteCardQuery".equals(opName))) {
            String emoteId = extractSyntheticEmoteCardId(reqOp);
            if (emoteId != null) {
                JSONObject synth = buildSyntheticEmoteCardEnvelope(emoteId);
                respEnvelope.put("data", synth.getJSONObject("data"));
                respEnvelope.remove("errors");
                return true;
            }
        }

        JSONObject data = respEnvelope.optJSONObject("data");
        if (data == null) {
            return false;
        }

        if ("ChatEmoteSets".equals(opName) && (cfg.picker || cfg.autocomplete)) {
            String channelId = vars != null ? vars.optString("channelID", "") : "";
            if (channelId.isEmpty()) {
                JSONObject ch = data.optJSONObject("channel");
                if (ch != null) channelId = ch.optString("id", "");
            }
            ThirdPartyEmoteStore.awaitChannelReady(channelId, 2_500L);
            return injectChatEmoteSets(data, channelId, cfg);
        }

        if ("UserEmotes".equals(opName) && (cfg.picker || cfg.autocomplete)) {
            ThirdPartyEmoteStore.awaitChannelReady(null, 1_500L);
            return injectUserGlobalEmoteSets(data, cfg);
        }

        if ("ChatHistory".equals(opName) || hasRecentChatMessages(data)) {
            JSONObject channel = data.optJSONObject("channel");
            String channelId = channel != null ? channel.optString("id", "") : "";
            if (channelId.isEmpty() && vars != null) {
                channelId = vars.optString("channelID", "");
            }
            if (!channelId.isEmpty()) {
                ThirdPartyEmoteStore.awaitChannelReady(channelId, 2_500L);
            }
            Map<String, ThirdPartyEmote> emoteMap =
                    ThirdPartyEmoteStore.getChannelEmoteMap(channelId, cfg);
            boolean modified = rewriteChatHistory(data, emoteMap, cfg.zeroWidth);
            if (modified && !channelId.isEmpty() && LOGGED_HISTORY_ROOMS.add(channelId)) {
                Log.i(ThirdPartyEmoteConfig.TAG,
                        "Rewrote ChatHistory emotes in room " + channelId
                                + " (available=" + emoteMap.size() + ")");
            }
            return modified;
        }

        return false;
    }

    private static boolean hasRecentChatMessages(JSONObject data) {
        JSONObject ch = data.optJSONObject("channel");
        return ch != null && ch.optJSONArray("recentChatMessages") != null;
    }

    public static boolean injectChatEmoteSets(
            JSONObject data,
            String channelId,
            ThirdPartyEmoteConfig.Snapshot cfg
    ) throws JSONException {
        JSONObject channel = data.optJSONObject("channel");
        JSONObject self = channel != null ? channel.optJSONObject("self") : null;
        JSONArray sets = self != null ? self.optJSONArray("availableEmoteSets") : null;
        if (sets == null) {
            return false;
        }
        return appendThirdPartySets(sets, channelId, cfg, true);
    }

    private static boolean injectUserGlobalEmoteSets(
            JSONObject data,
            ThirdPartyEmoteConfig.Snapshot cfg
    ) throws JSONException {
        JSONObject currentUser = data.optJSONObject("currentUser");
        JSONArray sets = currentUser != null ? currentUser.optJSONArray("emoteSets") : null;
        if (sets == null) {
            return false;
        }
        return appendThirdPartySets(sets, null, cfg, false);
    }

    private static boolean appendThirdPartySets(
            JSONArray targetSets,
            String channelId,
            ThirdPartyEmoteConfig.Snapshot cfg,
            boolean includeChannelSets
    ) throws JSONException {
        boolean modified = false;
        if (includeChannelSets && channelId != null && !channelId.isEmpty()) {
            if (cfg.sevenTv) {
                modified |= appendProviderSet(targetSets, ThirdPartyEmote.Provider.SEVENTV,
                        ThirdPartyEmote.Scope.CHANNEL,
                        ThirdPartyEmoteStore.getChannelEmotes(channelId, ThirdPartyEmote.Provider.SEVENTV));
            }
            if (cfg.bttv) {
                modified |= appendProviderSet(targetSets, ThirdPartyEmote.Provider.BTTV,
                        ThirdPartyEmote.Scope.CHANNEL,
                        ThirdPartyEmoteStore.getChannelEmotes(channelId, ThirdPartyEmote.Provider.BTTV));
            }
            if (cfg.ffz) {
                modified |= appendProviderSet(targetSets, ThirdPartyEmote.Provider.FFZ,
                        ThirdPartyEmote.Scope.CHANNEL,
                        ThirdPartyEmoteStore.getChannelEmotes(channelId, ThirdPartyEmote.Provider.FFZ));
            }
        }
        if (cfg.sevenTv) {
            modified |= appendProviderSet(targetSets, ThirdPartyEmote.Provider.SEVENTV,
                    ThirdPartyEmote.Scope.GLOBAL,
                    ThirdPartyEmoteStore.getGlobalEmotes(ThirdPartyEmote.Provider.SEVENTV));
        }
        if (cfg.bttv) {
            modified |= appendProviderSet(targetSets, ThirdPartyEmote.Provider.BTTV,
                    ThirdPartyEmote.Scope.GLOBAL,
                    ThirdPartyEmoteStore.getGlobalEmotes(ThirdPartyEmote.Provider.BTTV));
        }
        if (cfg.ffz) {
            modified |= appendProviderSet(targetSets, ThirdPartyEmote.Provider.FFZ,
                    ThirdPartyEmote.Scope.GLOBAL,
                    ThirdPartyEmoteStore.getGlobalEmotes(ThirdPartyEmote.Provider.FFZ));
        }
        return modified;
    }

    private static boolean appendProviderSet(
            JSONArray targetSets,
            ThirdPartyEmote.Provider provider,
            ThirdPartyEmote.Scope scope,
            List<ThirdPartyEmote> emotes
    ) throws JSONException {
        if (emotes == null || emotes.isEmpty()) {
            return false;
        }
        String scopeKey = scope == ThirdPartyEmote.Scope.CHANNEL ? "channel" : "global";
        String setId = "m3p_" + provider.prefix + "_" + scopeKey;
        String ownerId = "morphe_" + provider.prefix + "_" + scopeKey;
        String displayName = provider.displayName + " " + scope.label;

        JSONArray emoteArray = new JSONArray();
        for (ThirdPartyEmote e : emotes) {
            JSONObject obj = new JSONObject();
            obj.put("__typename", "Emote");
            obj.put("id", e.syntheticId);
            obj.put("setID", setId);
            obj.put("token", e.code);
            obj.put("type", "SUBSCRIPTIONS");
            obj.put("assetType", e.animated ? "ANIMATED" : "STATIC");
            obj.put("modifiers", new JSONArray());
            emoteArray.put(obj);
        }

        JSONObject owner = new JSONObject();
        owner.put("__typename", "User");
        owner.put("id", ownerId);
        owner.put("login", provider.prefix + "_" + scopeKey);
        owner.put("displayName", displayName);
        owner.put("profileImageURL", ThirdPartyEmote.providerIconUrl(provider));

        JSONObject setObj = new JSONObject();
        setObj.put("__typename", "EmoteSet");
        setObj.put("id", setId);
        setObj.put("emotes", emoteArray);
        setObj.put("owner", owner);

        targetSets.put(setObj);
        return true;
    }

    /**
     * Rewrites {@code ChatHistory} ({@code recentChatMessages[].content.fragments[]}) so chat
     * history messages loaded on channel join also render 7TV, BTTV, FFZ, and zero-width emotes.
     */
    public static boolean rewriteChatHistory(
            JSONObject data,
            Map<String, ThirdPartyEmote> emoteMap,
            boolean enableZeroWidth
    ) throws JSONException {
        if (emoteMap == null || emoteMap.isEmpty()) {
            return false;
        }
        JSONObject channel = data.optJSONObject("channel");
        JSONArray messages = channel != null ? channel.optJSONArray("recentChatMessages") : null;
        if (messages == null || messages.length() == 0) {
            return false;
        }
        boolean anyModified = false;
        for (int i = 0; i < messages.length(); i++) {
            JSONObject msg = messages.optJSONObject(i);
            JSONObject content = msg != null ? msg.optJSONObject("content") : null;
            JSONArray fragments = content != null ? content.optJSONArray("fragments") : null;
            if (fragments == null || fragments.length() == 0) continue;

            JSONArray expanded = new JSONArray();
            boolean msgModified = false;

            for (int f = 0; f < fragments.length(); f++) {
                JSONObject frag = fragments.optJSONObject(f);
                if (frag == null) continue;
                Object fragContent = frag.opt("content");
                boolean isPlainText = fragContent == null || fragContent == JSONObject.NULL;
                if (!isPlainText) {
                    expanded.put(frag);
                    continue;
                }
                String text = frag.optString("text", "");
                if (text.isEmpty()) {
                    expanded.put(frag);
                    continue;
                }
                if (splitTextFragmentWithEmotes(text, emoteMap, expanded)) {
                    msgModified = true;
                } else {
                    expanded.put(frag);
                }
            }

            if (enableZeroWidth) {
                JSONArray mergedZw = mergeZeroWidthHistoryFragments(expanded, emoteMap);
                if (mergedZw != null) {
                    expanded = mergedZw;
                    msgModified = true;
                }
            }

            if (msgModified) {
                content.put("fragments", expanded);
                anyModified = true;
            }
        }
        return anyModified;
    }

    private static boolean splitTextFragmentWithEmotes(
            String text,
            Map<String, ThirdPartyEmote> emoteMap,
            JSONArray out
    ) throws JSONException {
        int len = text.length();
        int i = 0;
        int plainStart = 0;
        boolean matchedAny = false;
        List<JSONObject> local = new ArrayList<>();

        while (i < len) {
            int cp = text.codePointAt(i);
            if (isWhitespaceCp(cp)) {
                i += Character.charCount(cp);
                continue;
            }
            int wordStart = i;
            while (i < len) {
                int wcp = text.codePointAt(i);
                if (isWhitespaceCp(wcp)) {
                    break;
                }
                i += Character.charCount(wcp);
            }
            String word = text.substring(wordStart, i);
            ThirdPartyEmote emote = emoteMap.get(word);
            if (emote != null) {
                if (wordStart > plainStart) {
                    local.add(makeTextFragment(text.substring(plainStart, wordStart)));
                }
                local.add(makeEmoteFragment(emote.syntheticId, emote.code,
                        "m3p_" + emote.provider.prefix));
                plainStart = i;
                matchedAny = true;
            }
        }
        if (!matchedAny) {
            return false;
        }
        if (plainStart < len) {
            local.add(makeTextFragment(text.substring(plainStart)));
        }
        for (JSONObject f : local) {
            out.put(f);
        }
        return true;
    }

    private static JSONArray mergeZeroWidthHistoryFragments(
            JSONArray fragments,
            Map<String, ThirdPartyEmote> emoteMap
    ) throws JSONException {
        int n = fragments.length();
        if (n < 2) {
            return null;
        }
        boolean anyMerged = false;
        List<JSONObject> result = new ArrayList<>(n);

        for (int i = 0; i < n; i++) {
            JSONObject cur = fragments.getJSONObject(i);
            JSONObject curContent = cur.optJSONObject("content");
            if (curContent == null || !"Emote".equals(curContent.optString("__typename", ""))) {
                result.add(cur);
                continue;
            }
            String baseEmoteId = curContent.optString("emoteID", "");
            if (baseEmoteId.isEmpty()) {
                result.add(cur);
                continue;
            }
            String baseLayerId = ThirdPartyEmote.isSyntheticId(baseEmoteId)
                    ? baseEmoteId : ("tw_" + baseEmoteId);

            List<ThirdPartyEmote> overlays = new ArrayList<>(2);
            StringBuilder combinedText = new StringBuilder(cur.optString("text", ""));
            int j = i + 1;
            while (j < n && overlays.size() < MAX_ZERO_WIDTH_OVERLAYS) {
                int candidateIdx = j;
                String sepText = "";
                JSONObject maybeSpace = fragments.getJSONObject(candidateIdx);
                if ((maybeSpace.opt("content") == null || maybeSpace.opt("content") == JSONObject.NULL)
                        && maybeSpace.optString("text", "").trim().isEmpty()) {
                    sepText = maybeSpace.optString("text", "");
                    candidateIdx++;
                    if (candidateIdx >= n) break;
                }
                JSONObject nextFrag = fragments.getJSONObject(candidateIdx);
                JSONObject nextContent = nextFrag.optJSONObject("content");
                if (nextContent == null || !"Emote".equals(nextContent.optString("__typename", ""))) {
                    break;
                }
                String nextId = nextContent.optString("emoteID", "");
                ThirdPartyEmote ov = emoteMap.get(nextContent.optString("token", ""));
                if (ov == null) {
                    ov = ThirdPartyEmoteStore.getBySyntheticId(nextId);
                }
                if (ov == null || !ov.zeroWidth) {
                    break;
                }
                overlays.add(ov);
                combinedText.append(sepText).append(nextFrag.optString("text", ov.code));
                j = candidateIdx + 1;
            }

            if (!overlays.isEmpty()) {
                String compositeId = buildCompositeId(baseLayerId, overlays);
                result.add(makeEmoteFragment(compositeId, combinedText.toString(),
                        curContent.optString("setID", "m3p_zw")));
                i = j - 1;
                anyMerged = true;
            } else {
                result.add(cur);
            }
        }

        if (!anyMerged) {
            return null;
        }
        JSONArray out = new JSONArray();
        for (JSONObject f : result) {
            out.put(f);
        }
        return out;
    }

    private static JSONObject makeTextFragment(String text) throws JSONException {
        JSONObject frag = new JSONObject();
        frag.put("text", text);
        frag.put("content", JSONObject.NULL);
        return frag;
    }

    private static JSONObject makeEmoteFragment(String emoteId, String token, String setId)
            throws JSONException {
        JSONObject content = new JSONObject();
        content.put("__typename", "Emote");
        content.put("emoteID", emoteId);
        content.put("setID", setId);
        content.put("token", token);

        JSONObject frag = new JSONObject();
        frag.put("text", token);
        frag.put("content", content);
        return frag;
    }
}
