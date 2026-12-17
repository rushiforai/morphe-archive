/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudLyricsOverlay.java
// Java / Android API 26+ / Clean-Room Draggable Synced Karaoke Lyrics Overlay (Open LRC via lrclib.net)

package app.zaxor.extension.soundcloud;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.zaxor.aurora.AuroraMotion;

public final class SoundCloudLyricsOverlay {

    private static final String TAG_LYRICS = "zaxor_sc_synced_lyrics_overlay";
    private static final Pattern LRC_LINE_PATTERN = Pattern.compile("\\[(\\d{1,2}):(\\d{2})(?:\\.(\\d{1,3}))?](.*)");

    private static final ExecutorService NET_EXEC = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Map<String, List<LyricLine>> LYRICS_CACHE =
            Collections.synchronizedMap(new LinkedHashMap<String, List<LyricLine>>(16, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, List<LyricLine>> eldest) {
                    return size() > 16;
                }
            });

    private static volatile String activeQueryKey = "";
    private static volatile List<LyricLine> activeLines = Collections.emptyList();
    private static volatile boolean loading = false;

    private SoundCloudLyricsOverlay() {}

    public static void sync(Activity activity, ViewGroup root) {
        if (activity == null || root == null) return;
        View existing = root.findViewWithTag(TAG_LYRICS);
        boolean active = SoundCloudSettings.isActive(SoundCloudPatchFeature.SYNCED_LYRICS_OVERLAY)
                && activity.getClass().getName().contains("MainActivity");
        if (!active) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing == null) {
            LyricsPillView pill = new LyricsPillView(activity);
            pill.setTag(TAG_LYRICS);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            lp.topMargin = AuroraMotion.dp(activity, 88);
            lp.leftMargin = AuroraMotion.dp(activity, 18);
            lp.rightMargin = AuroraMotion.dp(activity, 18);
            root.addView(pill, lp);
        }
    }

    private static void fetchLyricsIfNeeded(String artist, String title) {
        if (TextUtils.isEmpty(title)) return;
        final String cleanArtist = artist == null ? "" : artist.trim();
        final String cleanTitle = title.trim();
        final String key = (cleanArtist + " - " + cleanTitle).toLowerCase(java.util.Locale.ROOT);
        if (key.equals(activeQueryKey)) return;
        activeQueryKey = key;

        List<LyricLine> cached = LYRICS_CACHE.get(key);
        if (cached != null) {
            activeLines = cached;
            return;
        }
        activeLines = Collections.emptyList();
        loading = true;
        NET_EXEC.execute(() -> {
            List<LyricLine> parsed = queryLrcLib(cleanArtist, cleanTitle);
            LYRICS_CACHE.put(key, parsed);
            if (key.equals(activeQueryKey)) {
                activeLines = parsed;
            }
            loading = false;
        });
    }

    private static List<LyricLine> queryLrcLib(String artist, String title) {
        HttpURLConnection conn = null;
        try {
            String urlStr = "https://lrclib.net/api/get?track_name="
                    + URLEncoder.encode(title, "UTF-8")
                    + (artist.isEmpty() ? "" : "&artist_name=" + URLEncoder.encode(artist, "UTF-8"));
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setConnectTimeout(4000);
            conn.setReadTimeout(4000);
            conn.setRequestProperty("User-Agent", "KazeXor-SoundCloud-Aurora/1.0");
            if (conn.getResponseCode() != 200) return Collections.emptyList();
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line).append('\n');
            }
            JSONObject obj = new JSONObject(sb.toString());
            String synced = obj.optString("syncedLyrics", "");
            if (synced.isEmpty()) return Collections.emptyList();
            return parseLrc(synced);
        } catch (Throwable ignored) {
            return Collections.emptyList();
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    static List<LyricLine> parseLrc(String lrc) {
        if (lrc == null || lrc.isEmpty()) return Collections.emptyList();
        List<LyricLine> out = new ArrayList<>();
        for (String raw : lrc.split("\n")) {
            Matcher m = LRC_LINE_PATTERN.matcher(raw.trim());
            if (!m.matches()) continue;
            long min = Long.parseLong(m.group(1));
            long sec = Long.parseLong(m.group(2));
            String msStr = m.group(3);
            long ms = 0L;
            if (msStr != null && !msStr.isEmpty()) {
                ms = Long.parseLong(msStr);
                if (msStr.length() == 2) ms *= 10L;
                else if (msStr.length() == 1) ms *= 100L;
            }
            String text = m.group(4).trim();
            if (!text.isEmpty()) {
                out.add(new LyricLine(min * 60_000L + sec * 1000L + ms, text));
            }
        }
        return out;
    }

    private static final class LyricLine {
        final long timeMs;
        final String text;

        LyricLine(long timeMs, String text) {
            this.timeMs = timeMs;
            this.text = text;
        }
    }

    private static final class LyricsPillView extends LinearLayout {
        private final TextView currentTv;
        private final TextView nextTv;
        private float dragStartY;
        private float startTransY;
        private final Runnable tick = new Runnable() {
            @Override
            public void run() {
                if (!isAttachedToWindow() || !SoundCloudSettings.isActive(SoundCloudPatchFeature.SYNCED_LYRICS_OVERLAY)) {
                    return;
                }
                refreshText();
                MAIN_HANDLER.postDelayed(this, 250L);
            }
        };

        LyricsPillView(Context ctx) {
            super(ctx);
            setOrientation(VERTICAL);
            setGravity(Gravity.CENTER_HORIZONTAL);
            int pH = AuroraMotion.dp(ctx, 14);
            int pV = AuroraMotion.dp(ctx, 10);
            setPadding(pH, pV, pH, pV);

            boolean isDark = (ctx.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            int accent = SoundCloudVisualStudio.resolveAccentColor(ctx);
            GradientDrawable bg = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{isDark ? 0xCC11131A : 0xDEFFFFFF, isDark ? 0xDD0A0B10 : 0xEBF1F5F9});
            bg.setCornerRadius(AuroraMotion.dp(ctx, 18));
            bg.setStroke(AuroraMotion.dp(ctx, 1), (accent & 0x00FFFFFF) | 0x55000000);
            setBackground(bg);
            setElevation(AuroraMotion.dp(ctx, 8));

            currentTv = new TextView(ctx);
            currentTv.setGravity(Gravity.CENTER);
            currentTv.setTextSize(14f);
            currentTv.setTypeface(Typeface.DEFAULT_BOLD);
            currentTv.setTextColor(accent);
            currentTv.setMaxLines(2);
            currentTv.setEllipsize(TextUtils.TruncateAt.END);
            addView(currentTv);

            nextTv = new TextView(ctx);
            nextTv.setGravity(Gravity.CENTER);
            nextTv.setTextSize(11.5f);
            nextTv.setTextColor(isDark ? 0xAAFFFFFF : 0xAA0F172A);
            nextTv.setMaxLines(1);
            nextTv.setEllipsize(TextUtils.TruncateAt.END);
            addView(nextTv);

            setOnTouchListener((v, event) -> {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        dragStartY = event.getRawY();
                        startTransY = getTranslationY();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        setTranslationY(startTransY + (event.getRawY() - dragStartY));
                        return true;
                    default:
                        return false;
                }
            });
        }

        private void refreshText() {
            String[] meta = SoundCloudAudioStudio.getCurrentTrackTitleAndArtist();
            String title = meta[0];
            String artist = meta[1];
            boolean vi = SoundCloudSettings.isVietnamese();
            if (title.isEmpty()) {
                currentTv.setText(vi ? "♪ Phát nhạc để hiện lời đồng bộ" : "♪ Play a track for synced lyrics");
                nextTv.setText("");
                return;
            }
            fetchLyricsIfNeeded(artist, title);
            List<LyricLine> lines = activeLines;
            if (loading) {
                currentTv.setText("♪ " + title);
                nextTv.setText(vi ? "Đang tải lời LRC..." : "Fetching synced LRC...");
                return;
            }
            if (lines.isEmpty()) {
                currentTv.setText("♪ " + title + (artist.isEmpty() ? "" : " — " + artist));
                nextTv.setText(vi ? "Chưa có lời đồng bộ cho bản phối này" : "No synced LRC found for this mix");
                return;
            }
            long pos = SoundCloudAudioStudio.getCurrentPositionMs();
            int curIdx = 0;
            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i).timeMs <= pos) curIdx = i;
                else break;
            }
            currentTv.setText(lines.get(curIdx).text);
            nextTv.setText(curIdx + 1 < lines.size() ? lines.get(curIdx + 1).text : "");
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            MAIN_HANDLER.removeCallbacks(tick);
            MAIN_HANDLER.post(tick);
        }

        @Override
        protected void onDetachedFromWindow() {
            MAIN_HANDLER.removeCallbacks(tick);
            super.onDetachedFromWindow();
        }
    }
}
