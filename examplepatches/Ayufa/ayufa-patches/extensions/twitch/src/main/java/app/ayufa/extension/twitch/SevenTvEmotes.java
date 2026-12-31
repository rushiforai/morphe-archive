package app.ayufa.extension.twitch;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.SpannedString;
import android.text.TextPaint;
import android.text.style.CharacterStyle;
import android.text.style.DrawableMarginSpan;
import android.text.style.ReplacementSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 7TV emote support for Twitch live chat.
 *
 * Fetches the global 7TV emote set and the active channel's emote set (using the Twitch
 * channel id from IRC ROOMSTATE), then replaces matching emote names in formatted chat
 * message bodies with inline images loaded from the 7TV CDN.
 */
@SuppressWarnings("unused")
public final class SevenTvEmotes {
    private static final String GLOBAL_URL = "https://7tv.io/v3/emote-sets/global";
    private static final String CHANNEL_URL = "https://7tv.io/v3/users/twitch/";
    private static final long RETRY_DELAY_MS = 30000L;
    private static final int MAX_BITMAPS = 350;
    private static final char PLACEHOLDER_CHAR = '\uFFFC';

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService NETWORK = Executors.newFixedThreadPool(2);
    private static final ExecutorService IMAGES = Executors.newFixedThreadPool(3);

    private static final Object LOCK = new Object();
    private static final Map<String, Emote> GLOBAL_EMOTES = new HashMap<>();
    private static final Map<String, Map<String, Emote>> CHANNEL_EMOTES = new HashMap<>();
    private static final Set<String> LOADING_CHANNELS = new HashSet<>();
    private static final Map<String, Bitmap> BITMAPS = new HashMap<>();
    private static final Set<String> LOADING_BITMAPS = new HashSet<>();

    private static volatile String currentChannelId = "";
    private static boolean globalLoading = false;
    private static long lastGlobalAttempt = 0L;

    private SevenTvEmotes() {
    }

    /** Called with the Twitch channel id from ROOMSTATE. */
    public static void setChannel(String channelId) {
        if (channelId == null || channelId.isEmpty()) return;
        synchronized (LOCK) {
            if (!channelId.equals(currentChannelId)) {
                currentChannelId = channelId;
            }
            if (CHANNEL_EMOTES.containsKey(channelId) || LOADING_CHANNELS.contains(channelId)) {
                return;
            }
            LOADING_CHANNELS.add(channelId);
        }
        NETWORK.execute(new Runnable() {
            @Override
            public void run() {
                Map<String, Emote> parsed = null;
                try {
                    parsed = fetchChannelEmotes(channelId);
                } catch (Throwable ignored) {
                }
                synchronized (LOCK) {
                    LOADING_CHANNELS.remove(channelId);
                    if (parsed != null && !parsed.isEmpty()) {
                        CHANNEL_EMOTES.put(channelId, parsed);
                    }
                }
            }
        });
    }

    private static void ensureGlobalLoaded() {
        synchronized (LOCK) {
            if (globalLoading || !GLOBAL_EMOTES.isEmpty()) return;
            long now = android.os.SystemClock.elapsedRealtime();
            if (lastGlobalAttempt != 0L && now - lastGlobalAttempt < RETRY_DELAY_MS) return;
            globalLoading = true;
            lastGlobalAttempt = now;
        }
        NETWORK.execute(new Runnable() {
            @Override
            public void run() {
                Map<String, Emote> parsed = null;
                try {
                    parsed = fetchEmoteSet(GLOBAL_URL, false);
                } catch (Throwable ignored) {
                }
                synchronized (LOCK) {
                    globalLoading = false;
                    if (parsed != null && !parsed.isEmpty()) {
                        GLOBAL_EMOTES.putAll(parsed);
                    }
                }
            }
        });
    }

    /**
     * Bytecode hook: called right before returning from the chat message body formatter.
     * Returns the original SpannedString when nothing needs to be replaced.
     */
    public static SpannedString apply(Object input) {
        if (input == null) return null;
        if (!(input instanceof SpannedString)) {
            return new SpannedString(String.valueOf(input));
        }
        SpannedString original = (SpannedString) input;
        if (!TwitchSettings.isSevenTvEmotesEnabled()) return original;
        try {
            ensureGlobalLoaded();
            String text = original.toString();
            if (text.isEmpty()) return original;

            Map<String, Emote> emotes = snapshotEmotes();
            if (emotes.isEmpty()) return original;

            List<int[]> hits = findEmoteRanges(original, text, emotes);
            if (hits.isEmpty()) return original;

            SpannableStringBuilder sb = new SpannableStringBuilder(original);
            // Replace from the end so earlier indices stay valid.
            for (int i = hits.size() - 1; i >= 0; i--) {
                int start = hits.get(i)[0];
                int end = hits.get(i)[1];
                Emote emote = emotes.get(text.substring(start, end));
                if (emote == null) continue;
                sb.replace(start, end, String.valueOf(PLACEHOLDER_CHAR));
                sb.setSpan(new EmoteSpan(emote), start, start + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            return new SpannedString(sb);
        } catch (Throwable ignored) {
            return original;
        }
    }

    private static Map<String, Emote> snapshotEmotes() {
        Map<String, Emote> result = new HashMap<>();
        synchronized (LOCK) {
            result.putAll(GLOBAL_EMOTES);
            Map<String, Emote> channel = CHANNEL_EMOTES.get(currentChannelId);
            if (channel != null) result.putAll(channel);
        }
        return result;
    }

    private static List<int[]> findEmoteRanges(Spanned spanned, String text, Map<String, Emote> emotes) {
        int len = text.length();
        boolean[] blocked = new boolean[len];
        Object[] spans = spanned.getSpans(0, len, Object.class);
        for (Object span : spans) {
            if (span == null || span instanceof EmoteSpan || isAllowedCharacterSpan(span)) continue;
            int start = spanned.getSpanStart(span);
            int end = spanned.getSpanEnd(span);
            if (start < 0) start = 0;
            if (end > len) end = len;
            for (int i = start; i < end && i < len; i++) blocked[i] = true;
        }

        List<int[]> hits = new ArrayList<>();
        int i = 0;
        while (i < len) {
            if (blocked[i] || !isEmoteChar(text.charAt(i))) {
                i++;
                continue;
            }
            int start = i;
            while (i < len && !blocked[i] && isEmoteChar(text.charAt(i))) i++;
            int end = i;
            int length = end - start;
            if (length < 2 || length > 64) continue;
            String token = text.substring(start, end);
            if (emotes.containsKey(token)) {
                hits.add(new int[]{start, end});
            }
        }
        return hits;
    }

    /** Standard text styling spans (color, bold, strikethrough, ...) do not prevent emote replacement. */
    private static boolean isAllowedCharacterSpan(Object span) {
        if (span instanceof ReplacementSpan) return false;
        if (span instanceof DrawableMarginSpan) return false;
        return span instanceof CharacterStyle;
    }

    private static boolean isEmoteChar(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                || (c >= '0' && c <= '9') || c == '_';
    }

    // -------------------------------------------------------------------------
    // Emote set loading
    // -------------------------------------------------------------------------

    private static Map<String, Emote> fetchChannelEmotes(String channelId) throws Exception {
        String body = httpGet(CHANNEL_URL + channelId);
        JSONObject root = new JSONObject(body);
        JSONObject set = root.optJSONObject("emote_set");
        if (set == null) return null;
        return parseEmotes(set.optJSONArray("emotes"));
    }

    private static Map<String, Emote> fetchEmoteSet(String url, boolean channel) throws Exception {
        String body = httpGet(url);
        JSONObject root = new JSONObject(body);
        return parseEmotes(root.optJSONArray("emotes"));
    }

    private static Map<String, Emote> parseEmotes(JSONArray array) {
        if (array == null) return null;
        Map<String, Emote> result = new HashMap<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.optJSONObject(i);
            if (obj == null) continue;
            String name = obj.optString("name", "");
            if (name.isEmpty()) continue;
            JSONObject data = obj.optJSONObject("data");
            if (data == null) continue;
            JSONObject host = data.optJSONObject("host");
            if (host == null) continue;
            String base = host.optString("url", "");
            if (base.isEmpty()) continue;
            if (base.startsWith("//")) base = "https:" + base;
            JSONArray files = host.optJSONArray("files");
            String fileName = pickFile(files);
            if (fileName == null) continue;
            int width = 32;
            int height = 32;
            if (files != null) {
                for (int f = 0; f < files.length(); f++) {
                    JSONObject fo = files.optJSONObject(f);
                    if (fo != null && fileName.equals(fo.optString("name", ""))) {
                        width = Math.max(1, fo.optInt("width", 32));
                        height = Math.max(1, fo.optInt("height", 32));
                        break;
                    }
                }
            }
            result.put(name, new Emote(name, base + "/" + fileName, width, height));
        }
        return result;
    }

    private static String pickFile(JSONArray files) {
        if (files == null) return null;
        String best = null;
        int bestScore = -1;
        for (int i = 0; i < files.length(); i++) {
            JSONObject fo = files.optJSONObject(i);
            if (fo == null) continue;
            String name = fo.optString("name", "");
            String format = fo.optString("format", "").toUpperCase();
            if (name.isEmpty()) continue;
            int score = 0;
            if (name.startsWith("2x")) score += 100;
            else if (name.startsWith("3x") || name.startsWith("4x")) score += 80;
            else if (name.startsWith("1x")) score += 40;
            if ("WEBP".equals(format) || name.endsWith(".webp")) score += 20;
            else if ("PNG".equals(format) || name.endsWith(".png")) score += 10;
            else if ("AVIF".equals(format) || name.endsWith(".avif")) score -= 30;
            else if ("GIF".equals(format) || name.endsWith(".gif")) score -= 40;
            if (score > bestScore) {
                bestScore = score;
                best = name;
            }
        }
        return best;
    }

    private static String httpGet(String urlString) throws Exception {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlString).openConnection();
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("User-Agent", "AyufaPatches-Twitch/1.0");
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) return "";
            InputStream in = conn.getInputStream();
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
            }
            return sb.toString();
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    // -------------------------------------------------------------------------
    // Image loading
    // -------------------------------------------------------------------------

    private static Bitmap getBitmap(String url) {
        synchronized (LOCK) {
            return BITMAPS.get(url);
        }
    }

    private static void requestBitmap(final String url) {
        synchronized (LOCK) {
            if (BITMAPS.containsKey(url) || LOADING_BITMAPS.contains(url)) return;
            LOADING_BITMAPS.add(url);
        }
        IMAGES.execute(new Runnable() {
            @Override
            public void run() {
                Bitmap bitmap = null;
                HttpURLConnection conn = null;
                try {
                    conn = (HttpURLConnection) new URL(url).openConnection();
                    conn.setConnectTimeout(10000);
                    conn.setReadTimeout(10000);
                    conn.setRequestProperty("User-Agent", "AyufaPatches-Twitch/1.0");
                    int code = conn.getResponseCode();
                    if (code >= 200 && code < 300) {
                        try (InputStream in = conn.getInputStream()) {
                            bitmap = BitmapFactory.decodeStream(in);
                        }
                    }
                } catch (Throwable ignored) {
                } finally {
                    if (conn != null) conn.disconnect();
                }
                final boolean loaded = bitmap != null;
                synchronized (LOCK) {
                    LOADING_BITMAPS.remove(url);
                    if (loaded) {
                        if (BITMAPS.size() >= MAX_BITMAPS) BITMAPS.clear();
                        BITMAPS.put(url, bitmap);
                    }
                }
                if (loaded) {
                    MAIN.post(new Runnable() {
                        @Override
                        public void run() {
                            invalidateEmoteTextViews();
                        }
                    });
                }
            }
        });
    }

    private static void invalidateEmoteTextViews() {
        try {
            Activity activity = TwitchSettings.currentActivity();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            View root = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            if (root != null) refreshTree(root);
        } catch (Throwable ignored) {
        }
    }

    private static void refreshTree(View view) {
        if (view == null) return;
        if (view instanceof TextView && !(view instanceof EditText)) {
            CharSequence cs = ((TextView) view).getText();
            if (cs instanceof Spanned && ((Spanned) cs).getSpans(0, cs.length(), EmoteSpan.class).length > 0) {
                view.invalidate();
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                refreshTree(group.getChildAt(i));
            }
        }
    }

    // -------------------------------------------------------------------------
    // Span implementation
    // -------------------------------------------------------------------------

    private static final class Emote {
        final String name;
        final String url;
        final int width;
        final int height;

        Emote(String name, String url, int width, int height) {
            this.name = name;
            this.url = url;
            this.width = width;
            this.height = height;
        }

        float aspect() {
            if (width <= 0 || height <= 0) return 1f;
            float aspect = (float) width / (float) height;
            if (aspect < 0.25f) aspect = 0.25f;
            if (aspect > 4f) aspect = 4f;
            return aspect;
        }
    }

    private static final class EmoteSpan extends ReplacementSpan {
        private final Emote emote;

        EmoteSpan(Emote emote) {
            this.emote = emote;
        }

        @Override
        public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) {
            float height = paint.getTextSize() * 1.5f;
            int width = Math.max(1, Math.round(height * emote.aspect()) + 2);
            if (fm != null) {
                int ih = Math.round(height);
                fm.ascent = -ih;
                fm.top = -ih;
                fm.descent = 0;
                fm.bottom = 0;
            }
            return width;
        }

        @Override
        public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, Paint paint) {
            float lineHeight = Math.max(1f, bottom - top);
            float targetHeight = Math.min(paint.getTextSize() * 1.5f, lineHeight * 0.96f);
            if (targetHeight <= 0f) targetHeight = paint.getTextSize() * 1.3f;
            float targetWidth = targetHeight * emote.aspect();
            float left = x + 1f;
            float topY = top + (lineHeight - targetHeight) / 2f;
            RectF dst = new RectF(left, topY, left + targetWidth, topY + targetHeight);

            Bitmap bitmap = getBitmap(emote.url);
            if (bitmap != null) {
                canvas.drawBitmap(bitmap, null, dst, paint);
                return;
            }
            requestBitmap(emote.url);

            // Placeholder until the image finishes loading.
            Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
            fill.setColor(0x33FFFFFF);
            canvas.drawRoundRect(dst, 4f, 4f, fill);
            if (paint instanceof TextPaint) {
                TextPaint tp = new TextPaint(paint);
                tp.setColor(0xCCF4F4F5);
                tp.setTextSize(targetHeight * 0.55f);
                tp.setTextAlign(Paint.Align.CENTER);
                float baseline = dst.centerY() - (tp.descent() + tp.ascent()) / 2f;
                canvas.drawText(emote.name.substring(0, 1), dst.centerX(), baseline, tp);
            }
        }
    }
}
