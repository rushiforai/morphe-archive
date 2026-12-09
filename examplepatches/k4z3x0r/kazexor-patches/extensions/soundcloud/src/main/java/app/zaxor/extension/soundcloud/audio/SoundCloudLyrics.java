// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudLyrics.java
// Java / Android API 26+ / Synced & plain lyrics viewer powered by open LRCLIB API + live MediaMetadata capture
// Inspired by Allvoid/arsound LyricsPatch (GPL-3.0).

package app.zaxor.extension.soundcloud.audio;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import android.graphics.Bitmap;

import app.zaxor.extension.soundcloud.BuildConfig;
import app.zaxor.extension.soundcloud.SoundCloudI18n;
import app.zaxor.extension.soundcloud.SoundCloudRuntime;
import app.zaxor.extension.soundcloud.SoundCloudSettings;
import app.zaxor.extension.soundcloud.SoundCloudWaveVController;
import app.zaxor.extension.soundcloud.ui.SoundCloudCoverArtStudio;
import app.zaxor.extension.soundcloud.ui.SoundCloudSquareWidget;

@SuppressWarnings("unused")
public final class SoundCloudLyrics {

    public static final class Line {
        public final long timeMs;
        public final String text;

        public Line(long timeMs, String text) {
            this.timeMs = timeMs;
            this.text = text;
        }
    }

    public static final class LyricsResult {
        public final List<Line> syncedLines;
        public final String plainLyrics;
        public final String matchedTitle;
        public final String matchedArtist;

        public LyricsResult(List<Line> syncedLines, String plainLyrics, String matchedTitle, String matchedArtist) {
            this.syncedLines = syncedLines;
            this.plainLyrics = plainLyrics;
            this.matchedTitle = matchedTitle;
            this.matchedArtist = matchedArtist;
        }
    }

    private static final Pattern LRC_LINE = Pattern.compile("\\[(\\d{1,3}):(\\d{2})(?:\\.(\\d{1,3}))?](.*)");
    private static final Pattern TITLE_NOISE = Pattern.compile(
            "(?i)\\s*[\\[(](?:official|remix|hot\\s*tiktok|tiktok|slowed|reverb|sped\\s*up|lyric|audio|mv|hd|hq|full|bass|nonstop)[^\\])]*[\\])]");

    private static volatile Handler mainHandler;
    private static final ExecutorService NET = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-sc-lyrics");
        t.setDaemon(true);
        return t;
    });

    private static Handler mainHandler() {
        Handler h = mainHandler;
        if (h == null) {
            h = new Handler(Looper.getMainLooper());
            mainHandler = h;
        }
        return h;
    }

    private static final Map<String, LyricsResult> CACHE = Collections.synchronizedMap(
            new LinkedHashMap<String, LyricsResult>(32, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, LyricsResult> eldest) {
                    return size() > 40;
                }
            });

    private static final String LYRICS_INDEX_FILE = "zaxor_sc_lyrics_index.json";
    private static final Pattern SAFE_TRACK_URN = Pattern.compile("^soundcloud:tracks:\\d+$");
    private static final Map<String, String> LYRICS_INDEX = Collections.synchronizedMap(new HashMap<>());
    private static volatile boolean indexLoaded;

    private static volatile String currentUrn = "";
    private static volatile String currentTitle = "";
    private static volatile String currentArtist = "";
    private static volatile long currentDurationMs;
    private static volatile long currentPositionMs;

    private SoundCloudLyrics() {
    }

    public static void setCurrentTrackUrn(String urn) {
        if (urn != null && !urn.isEmpty()) {
            currentUrn = urn;
        }
    }

    /** Hooked at start of {@code TrackPagePresenter.i(View, PlayerItem)} to show & wire the in-player Lyrics icon. */
    public static void onBindPlayerPage(Object rootViewObj, Object playerItem) {
        if (!(rootViewObj instanceof View)) return;
        try {
            View root = (View) rootViewObj;
            Context ctx = root.getContext();
            if (ctx == null) return;
            int btnId = ctx.getResources().getIdentifier("zaxor_lyrics_btn", "id", ctx.getPackageName());
            if (btnId == 0) return;
            View btn = root.findViewById(btnId);
            if (btn == null) return;
            if (!SoundCloudSettings.isActive("synced_lyrics")) {
                btn.setVisibility(View.GONE);
                return;
            }
            btn.setVisibility(View.VISIBLE);
            btn.setOnClickListener(v -> {
                Activity host = SoundCloudRuntime.getCurrentActivity();
                if (host == null && v.getContext() instanceof Activity) {
                    host = (Activity) v.getContext();
                }
                if (host != null) {
                    showLyricsDialog(host);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    /**
     * Hooked in {@code RoomLikesReadStorage.getLikedTracks}: appends {@code OR Tracks.urn IN (...)}
     * for any locally cached track lyrics matching the user's likes search query.
     */
    public static String widenLikesSql(String sql, String query) {
        if (sql == null || query == null || !SoundCloudSettings.isActive("search_likes_by_lyrics")) {
            return sql;
        }
        String needle = query.trim().toLowerCase(Locale.ROOT);
        if (needle.length() < 2) return sql;
        ensureIndexLoaded();
        List<String> matchedUrns = findMatchingUrns(needle);
        if (matchedUrns.isEmpty()) return sql;
        String marker = ") AND likes.removedAt IS NULL";
        int idx = sql.indexOf(marker);
        if (idx < 0) return sql;
        StringBuilder inList = new StringBuilder();
        for (int i = 0; i < matchedUrns.size(); i++) {
            if (i > 0) inList.append(',');
            inList.append('\'').append(matchedUrns.get(i)).append('\'');
        }
        return sql.substring(0, idx) + " OR Tracks.urn IN (" + inList + ") " + sql.substring(idx);
    }

    public static void indexLyricsForTesting(String urn, String lyricsText) {
        if (urn != null && SAFE_TRACK_URN.matcher(urn).matches() && lyricsText != null) {
            indexLoaded = true;
            LYRICS_INDEX.put(urn, lyricsText.toLowerCase(Locale.ROOT));
        }
    }

    public static void clearIndexForTesting() {
        LYRICS_INDEX.clear();
        indexLoaded = false;
    }

    private static List<String> findMatchingUrns(String lowerQuery) {
        List<String> matches = new ArrayList<>();
        synchronized (LYRICS_INDEX) {
            for (Map.Entry<String, String> e : LYRICS_INDEX.entrySet()) {
                if (e.getValue() != null && e.getValue().contains(lowerQuery)
                        && SAFE_TRACK_URN.matcher(e.getKey()).matches()) {
                    matches.add(e.getKey());
                    if (matches.size() >= 60) break;
                }
            }
        }
        return matches;
    }

    private static void ensureIndexLoaded() {
        if (indexLoaded) return;
        indexLoaded = true;
        Context ctx = SoundCloudSettings.getAppContext();
        if (ctx == null) return;
        File file = new File(ctx.getFilesDir(), LYRICS_INDEX_FILE);
        if (!file.isFile()) return;
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buf = new byte[(int) Math.min(file.length(), 1024 * 1024)];
            int n = fis.read(buf);
            if (n <= 0) return;
            JSONObject obj = new JSONObject(new String(buf, 0, n, StandardCharsets.UTF_8));
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                String v = obj.optString(k, "");
                if (SAFE_TRACK_URN.matcher(k).matches() && !v.isEmpty()) {
                    LYRICS_INDEX.put(k, v);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void rememberLyricsInIndex(String urn, LyricsResult res) {
        if (urn == null || !SAFE_TRACK_URN.matcher(urn).matches() || res == null) return;
        StringBuilder sb = new StringBuilder();
        if (res.plainLyrics != null && !res.plainLyrics.isEmpty()) {
            sb.append(res.plainLyrics);
        } else if (res.syncedLines != null) {
            for (Line ln : res.syncedLines) sb.append(ln.text).append('\n');
        }
        String text = sb.toString().trim().toLowerCase(Locale.ROOT);
        if (text.isEmpty()) return;
        ensureIndexLoaded();
        LYRICS_INDEX.put(urn, text);
        Context ctx = SoundCloudSettings.getAppContext();
        if (ctx == null) return;
        try {
            JSONObject obj = new JSONObject();
            synchronized (LYRICS_INDEX) {
                int count = 0;
                for (Map.Entry<String, String> e : LYRICS_INDEX.entrySet()) {
                    obj.put(e.getKey(), e.getValue());
                    if (++count >= 250) break;
                }
            }
            File file = new File(ctx.getFilesDir(), LYRICS_INDEX_FILE);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(obj.toString().getBytes(StandardCharsets.UTF_8));
            }
        } catch (Throwable ignored) {
        }
    }

    /** Hooked in {@code MediaService.o(MediaMetadataCompat)} to capture real track title, artist & duration. */
    public static void onMediaMetadata(Object metadataCompat) {
        if (metadataCompat == null) return;
        try {
            Bundle bundle = extractBundle(metadataCompat);
            if (bundle == null) return;
            String title = firstNonEmpty(
                    bundle.getString("android.media.metadata.TITLE"),
                    bundle.getString("android.media.metadata.DISPLAY_TITLE"));
            String artist = firstNonEmpty(
                    bundle.getString("android.media.metadata.ARTIST"),
                    bundle.getString("android.media.metadata.DISPLAY_SUBTITLE"));
            long duration = bundle.getLong("android.media.metadata.DURATION", 0L);
            Bitmap art = null;
            Object rawArt = bundle.get("android.media.metadata.ALBUM_ART");
            if (!(rawArt instanceof Bitmap)) rawArt = bundle.get("android.media.metadata.ART");
            if (rawArt instanceof Bitmap) art = (Bitmap) rawArt;
            String artUri = firstNonEmpty(
                    bundle.getString("android.media.metadata.ALBUM_ART_URI"),
                    firstNonEmpty(
                            bundle.getString("android.media.metadata.ART_URI"),
                            bundle.getString("android.media.metadata.DISPLAY_ICON_URI")));
            if (title != null && !title.isEmpty()) {
                currentTitle = title;
                currentArtist = artist != null ? artist : "";
                if (duration > 0L) currentDurationMs = duration;
                SoundCloudListeningStats.updateActiveTrackMetadata(currentTitle, currentArtist);
                SoundCloudSquareWidget.onMetadataUpdate(currentTitle, currentArtist, art);
                SoundCloudCoverArtStudio.onMetadataUpdate(currentTitle, currentArtist, artUri, art);
                SoundCloudTrackBlocklist.onTrackMetadata(currentUrn, currentTitle, currentArtist);
                SoundCloudWaveVController.recordTrackInLiveQueue(currentUrn, currentTitle, currentArtist, currentDurationMs);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onProgress(long positionMs, long durationMs) {
        currentPositionMs = positionMs;
        if (durationMs > 0L) currentDurationMs = durationMs;
    }

    public static String getCurrentTrackSummary() {
        if (!SoundCloudSettings.isActive("synced_lyrics")) {
            return SoundCloudI18n.t("Off", "Tắt");
        }
        if (currentTitle == null || currentTitle.isEmpty()) {
            return SoundCloudI18n.t("LRCLIB ready", "Sẵn sàng LRCLIB");
        }
        return currentTitle.length() > 22 ? currentTitle.substring(0, 21) + "…" : currentTitle;
    }

    public static String cleanQueryTitle(String raw) {
        if (raw == null) return "";
        String s = TITLE_NOISE.matcher(raw).replaceAll(" ");
        s = s.replace('|', ' ').replaceAll("\\s+", " ").trim();
        return s.isEmpty() ? raw.trim() : s;
    }

    /** Parses standard LRC timestamps {@code [mm:ss.xx]} into sorted timeline entries. */
    public static List<Line> parseLrc(String lrc) {
        List<Line> out = new ArrayList<>();
        if (lrc == null || lrc.trim().isEmpty()) return out;
        String[] rows = lrc.split("\\r?\\n");
        for (String row : rows) {
            Matcher m = LRC_LINE.matcher(row.trim());
            if (!m.matches()) continue;
            try {
                long mins = Long.parseLong(m.group(1));
                long secs = Long.parseLong(m.group(2));
                String frac = m.group(3);
                long ms = 0L;
                if (frac != null) {
                    if (frac.length() == 1) ms = Long.parseLong(frac) * 100L;
                    else if (frac.length() == 2) ms = Long.parseLong(frac) * 10L;
                    else ms = Long.parseLong(frac.substring(0, 3));
                }
                String text = m.group(4).trim();
                if (!text.isEmpty()) {
                    out.add(new Line(mins * 60_000L + secs * 1000L + ms, text));
                }
            } catch (Throwable ignored) {
            }
        }
        return out;
    }

    public static int findActiveLineIndex(List<Line> lines, long positionMs) {
        if (lines == null || lines.isEmpty()) return -1;
        int active = -1;
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).timeMs <= positionMs + 250L) {
                active = i;
            } else {
                break;
            }
        }
        return active;
    }

    public static void showLyricsDialog(Activity host) {
        if (host == null || host.isFinishing()) return;
        float d = host.getResources().getDisplayMetrics().density;
        int pad = Math.round(16 * d);

        LinearLayout root = new LinearLayout(host);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, Math.round(10 * d), pad, Math.round(8 * d));

        EditText queryInput = new EditText(host);
        String initialQuery = buildInitialQuery();
        queryInput.setText(initialQuery);
        queryInput.setSingleLine(true);
        queryInput.setHint(SoundCloudI18n.t("Track title & artist…", "Tên bài hát & ca sĩ…"));
        queryInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        root.addView(queryInput);

        TextView statusView = new TextView(host);
        statusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        statusView.setTextColor(0xFF999999);
        statusView.setPadding(0, Math.round(4 * d), 0, Math.round(8 * d));
        root.addView(statusView);

        final boolean dark = (host.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        final int linePrimaryColor = dark ? 0xFFEAEAEA : 0xFF18181B;
        final int linePastColor = dark ? 0xFF888888 : 0xFF71717A;

        // Live +/-250ms lyrics timing offset calibration strip
        LinearLayout offsetRow = new LinearLayout(host);
        offsetRow.setOrientation(LinearLayout.HORIZONTAL);
        offsetRow.setGravity(Gravity.CENTER_VERTICAL);
        offsetRow.setPadding(0, Math.round(2 * d), 0, Math.round(6 * d));
        TextView offsetLbl = new TextView(host);
        offsetLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        offsetLbl.setTextColor(linePastColor);
        Runnable refreshOffset = () -> {
            int off = SoundCloudSettings.getLyricsOffsetMs();
            offsetLbl.setText(SoundCloudI18n.t("Sync offset: ", "Độ lệch nhịp: ")
                    + (off >= 0 ? ("+" + off) : String.valueOf(off)) + " ms");
        };
        refreshOffset.run();
        offsetRow.addView(offsetLbl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        for (int delta : new int[]{-250, 0, 250}) {
            TextView b = new TextView(host);
            b.setText(delta == 0 ? "0" : (delta > 0 ? "+250ms" : "-250ms"));
            b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            b.setTextColor(0xFFFF5500);
            b.setTypeface(Typeface.DEFAULT_BOLD);
            b.setPadding(Math.round(8 * d), Math.round(4 * d), Math.round(8 * d), Math.round(4 * d));
            b.setClickable(true);
            b.setOnClickListener(v -> {
                SoundCloudSettings.setLyricsOffsetMs(delta == 0 ? 0 : SoundCloudSettings.getLyricsOffsetMs() + delta);
                refreshOffset.run();
            });
            offsetRow.addView(b);
        }
        root.addView(offsetRow);

        ScrollView scroll = new ScrollView(host);
        LinearLayout linesBox = new LinearLayout(host);
        linesBox.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(linesBox);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.round(320 * d)));

        final List<Line>[] syncedHolder = new List[1];
        final List<TextView> lineViews = new ArrayList<>();
        final String[] rawCopyHolder = new String[]{""};
        final boolean[] alive = new boolean[]{true};

        final Runnable ticker = new Runnable() {
            int lastHighlight = -2;

            @Override
            public void run() {
                if (!alive[0]) return;
                List<Line> lines = syncedHolder[0];
                if (lines != null && !lines.isEmpty() && lineViews.size() == lines.size()) {
                    long effectivePos = Math.max(0L, currentPositionMs + SoundCloudSettings.getLyricsOffsetMs());
                    int idx = findActiveLineIndex(lines, effectivePos);
                    if (idx != lastHighlight) {
                        lastHighlight = idx;
                        for (int i = 0; i < lineViews.size(); i++) {
                            TextView tv = lineViews.get(i);
                            if (i == idx) {
                                tv.setTextColor(0xFFFF5500);
                                tv.setTypeface(Typeface.DEFAULT_BOLD);
                                int y = Math.max(0, tv.getTop() - Math.round(110 * d));
                                scroll.smoothScrollTo(0, y);
                            } else {
                                tv.setTextColor(i < idx ? linePastColor : linePrimaryColor);
                                tv.setTypeface(Typeface.DEFAULT);
                            }
                        }
                    }
                }
                mainHandler().postDelayed(this, 400L);
            }
        };

        Runnable fetchAction = () -> {
            String q = queryInput.getText().toString().trim();
            if (q.isEmpty()) {
                statusView.setText(SoundCloudI18n.t("Play a track or enter a song name.", "Hãy phát nhạc hoặc nhập tên bài hát."));
                return;
            }
            statusView.setText(SoundCloudI18n.t("Searching LRCLIB…", "Đang tìm lời trên LRCLIB…"));
            linesBox.removeAllViews();
            lineViews.clear();
            syncedHolder[0] = null;
            rawCopyHolder[0] = "";

            NET.execute(() -> {
                LyricsResult res = fetchFromLrclib(q);
                mainHandler().post(() -> {
                    if (!alive[0]) return;
                    if (res == null || (res.syncedLines.isEmpty() && (res.plainLyrics == null || res.plainLyrics.isEmpty()))) {
                        statusView.setText(SoundCloudI18n.t(
                                "No lyrics found on LRCLIB. Try editing the title above.",
                                "Không tìm thấy lời trên LRCLIB. Thử rút gọn tên bài ở ô trên."));
                        return;
                    }
                    String header = (res.matchedTitle != null ? res.matchedTitle : q)
                            + (res.matchedArtist != null && !res.matchedArtist.isEmpty() ? " — " + res.matchedArtist : "");
                    if (!res.syncedLines.isEmpty()) {
                        statusView.setText(header + " · " + SoundCloudI18n.t("Synced (tap line to seek)", "Đồng bộ (chạm dòng để tua)"));
                        syncedHolder[0] = res.syncedLines;
                        StringBuilder all = new StringBuilder();
                        for (Line ln : res.syncedLines) {
                            all.append(ln.text).append('\n');
                            TextView tv = new TextView(host);
                            tv.setText(ln.text);
                            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
                            tv.setTextColor(linePrimaryColor);
                            tv.setPadding(0, Math.round(6 * d), 0, Math.round(6 * d));
                            tv.setClickable(true);
                            tv.setOnClickListener(v -> SoundCloudPlaybackSpeed.seekTo(ln.timeMs));
                            linesBox.addView(tv);
                            lineViews.add(tv);
                        }
                        rawCopyHolder[0] = all.toString().trim();
                    } else {
                        statusView.setText(header + " · " + SoundCloudI18n.t("Plain lyrics", "Lời thường"));
                        TextView tv = new TextView(host);
                        tv.setText(res.plainLyrics);
                        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
                        tv.setTextColor(linePrimaryColor);
                        tv.setTextIsSelectable(true);
                        linesBox.addView(tv);
                        rawCopyHolder[0] = res.plainLyrics;
                    }
                });
            });
        };

        AlertDialog dialog = new AlertDialog.Builder(host)
                .setTitle(SoundCloudI18n.t("Synced Lyrics (LRCLIB)", "Lời bài hát đồng bộ (LRCLIB)"))
                .setView(root)
                .setPositiveButton(SoundCloudI18n.t("Search", "Tìm lại"), null)
                .setNeutralButton(SoundCloudI18n.t("Copy", "Sao chép"), (dlg, w) -> {
                    if (!rawCopyHolder[0].isEmpty()) {
                        ClipboardManager cm = (ClipboardManager) host.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("Lyrics", rawCopyHolder[0]));
                            Toast.makeText(host, SoundCloudI18n.t("Lyrics copied", "Đã sao chép lời bài hát"), Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton(SoundCloudI18n.t("Close", "Đóng"), null)
                .create();

        dialog.setOnShowListener(dlg -> {
            View searchBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            if (searchBtn != null) {
                searchBtn.setOnClickListener(v -> fetchAction.run());
            }
            fetchAction.run();
            mainHandler().post(ticker);
        });
        dialog.setOnDismissListener(dlg -> {
            alive[0] = false;
            mainHandler().removeCallbacks(ticker);
        });
        dialog.show();
    }

    private static String buildInitialQuery() {
        String t = cleanQueryTitle(currentTitle);
        String a = currentArtist == null ? "" : currentArtist.trim();
        if (t.isEmpty()) return a;
        if (a.isEmpty() || t.toLowerCase(java.util.Locale.ROOT).contains(a.toLowerCase(java.util.Locale.ROOT))) return t;
        return t + " " + a;
    }

    private static LyricsResult fetchFromLrclib(String query) {
        String key = query.toLowerCase(java.util.Locale.ROOT);
        LyricsResult cached = CACHE.get(key);
        if (cached != null) return cached;
        HttpURLConnection conn = null;
        try {
            String encoded = URLEncoder.encode(query, "UTF-8");
            URL url = new URL("https://lrclib.net/api/search?q=" + encoded);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(7000);
            conn.setReadTimeout(7000);
            conn.setRequestProperty("User-Agent", "ZaxorSoundCloud/" + BuildConfig.BUNDLE_VERSION + " (https://github.com/k4z3x0r/kazexor-patches)");
            if (conn.getResponseCode() != 200) return null;
            StringBuilder body = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) body.append(line);
            }
            JSONArray arr = new JSONArray(body.toString());
            if (arr.length() == 0) return null;
            JSONObject best = arr.getJSONObject(0);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject cand = arr.getJSONObject(i);
                String synced = cand.optString("syncedLyrics", "");
                if (!synced.isEmpty()) {
                    best = cand;
                    break;
                }
            }
            List<Line> synced = parseLrc(best.optString("syncedLyrics", ""));
            String plain = best.optString("plainLyrics", "");
            LyricsResult result = new LyricsResult(
                    synced,
                    plain,
                    best.optString("trackName", query),
                    best.optString("artistName", ""));
            CACHE.put(key, result);
            rememberLyricsInIndex(currentUrn, result);
            return result;
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static Bundle extractBundle(Object metadataCompat) {
        try {
            Field f = metadataCompat.getClass().getDeclaredField("a");
            f.setAccessible(true);
            Object v = f.get(metadataCompat);
            if (v instanceof Bundle) return (Bundle) v;
        } catch (Throwable ignored) {
        }
        for (Field f : metadataCompat.getClass().getDeclaredFields()) {
            if (f.getType() == Bundle.class) {
                try {
                    f.setAccessible(true);
                    return (Bundle) f.get(metadataCompat);
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static String firstNonEmpty(String a, String b) {
        if (a != null && !a.trim().isEmpty()) return a.trim();
        if (b != null && !b.trim().isEmpty()) return b.trim();
        return null;
    }
}
