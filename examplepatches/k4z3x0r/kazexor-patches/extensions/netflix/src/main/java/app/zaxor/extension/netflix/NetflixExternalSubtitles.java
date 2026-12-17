/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixExternalSubtitles.java
// Java / Android API 26+ / Clean-room External SRT/WebVTT Subtitle Loader, Dual-Subtitle Overlay & Cue Jump

package app.zaxor.extension.netflix;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Clean-room External Subtitle ({@code .srt} / {@code .vtt}) &amp; Dual/Bilingual Overlay engine
 * for Netflix X0R.
 *
 * <ul>
 *     <li>100% Widevine-L1 &amp; DRM safe: renders a lightweight non-touchable {@link TextView}
 *         in the Activity decor window without touching {@code MediaDrm} or secure video surfaces.</li>
 *     <li>Dual-subtitle positioning: {@link #POS_TOP} places external captions cleanly at the top
 *         so they never collide with Netflix's native bottom subtitle track; {@link #POS_BOTTOM}
 *         replaces missing local subtitles at the bottom.</li>
 *     <li>Includes {@code O(log N)} binary-search cue lookup, live sync offset ({@code ±30s}),
 *         and Prev/Next subtitle cue seek jump for language learning.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class NetflixExternalSubtitles {

    public static final String POS_TOP = "top";
    public static final String POS_BOTTOM = "bottom";

    public static final int MAX_INPUT_BYTES = 2 * 1024 * 1024;
    public static final int MAX_CUES = 25_000;
    public static final int MIN_OFFSET_MS = -30_000;
    public static final int MAX_OFFSET_MS = 30_000;
    public static final int MIN_FONT_SP = 12;
    public static final int MAX_FONT_SP = 30;

    private static final String TAG_EXT_SUB_OVERLAY = "zaxor_ext_subtitle_overlay";

    public static final class Cue {
        public final long startMs;
        public final long endMs;
        public final String text;

        public Cue(long startMs, long endMs, String text) {
            this.startMs = Math.max(0L, startMs);
            this.endMs = Math.max(this.startMs + 100L, endMs);
            this.text = text != null ? text : "";
        }
    }

    private static final Object LOCK = new Object();
    private static volatile List<Cue> loadedCues = Collections.emptyList();
    private static volatile String loadedLabel = "";
    private static volatile int syncOffsetMs;
    private static volatile String lastRenderedText = "";
    private static volatile WeakReference<Activity> hostActivityRef;
    private static volatile Handler mainHandler;

    private NetflixExternalSubtitles() {
    }

    private static Handler getMainHandler() {
        Handler h = mainHandler;
        if (h == null) {
            h = new Handler(Looper.getMainLooper());
            mainHandler = h;
        }
        return h;
    }

    // ---- Pure-JVM Clean-Room SRT / WebVTT Parser ----

    /**
     * Parses SubRip ({@code .srt}) or WebVTT ({@code .vtt}) subtitle text into sorted {@link Cue}s.
     */
    public static List<Cue> parse(String rawContent) {
        if (rawContent == null || rawContent.isEmpty()) {
            return Collections.emptyList();
        }
        String src = rawContent;
        if (src.charAt(0) == '\uFEFF') {
            src = src.substring(1);
        }
        src = src.replace("\r\n", "\n").replace('\r', '\n');

        String[] lines = src.split("\n", -1);
        List<Cue> cues = new ArrayList<>();
        int i = 0;
        final int n = lines.length;
        boolean needsSort = false;
        long prevStart = -1L;

        while (i < n && cues.size() < MAX_CUES) {
            String line = lines[i].trim();
            if (line.isEmpty()) {
                i++;
                continue;
            }
            // Skip WebVTT header / NOTE / STYLE / REGION blocks
            if (line.startsWith("WEBVTT") || line.startsWith("NOTE")
                    || line.startsWith("STYLE") || line.startsWith("REGION")) {
                i++;
                while (i < n && !lines[i].trim().isEmpty()) {
                    i++;
                }
                continue;
            }
            // Check if current line is a timing line; if not, peek next line (SRT cue index or VTT cue id)
            String timingLine = null;
            if (line.contains("-->")) {
                timingLine = line;
                i++;
            } else if (i + 1 < n && lines[i + 1].contains("-->")) {
                timingLine = lines[i + 1].trim();
                i += 2;
            } else {
                i++;
                continue;
            }

            long[] bounds = parseTimingLine(timingLine);
            StringBuilder textBuf = new StringBuilder();
            while (i < n) {
                String rawTextLine = lines[i];
                if (rawTextLine.trim().isEmpty()) {
                    i++;
                    break;
                }
                // Guard malformed SRT lacking blank line before next timing header
                if (rawTextLine.contains("-->")) {
                    break;
                }
                String cleaned = sanitizeCueLine(rawTextLine);
                if (!cleaned.isEmpty()) {
                    if (textBuf.length() > 0) {
                        textBuf.append('\n');
                    }
                    textBuf.append(cleaned);
                }
                i++;
            }

            if (bounds != null && textBuf.length() > 0) {
                long start = bounds[0];
                long end = bounds[1];
                if (end <= start) {
                    end = start + 1500L;
                }
                if (start < prevStart) {
                    needsSort = true;
                }
                prevStart = start;
                cues.add(new Cue(start, end, textBuf.toString()));
            }
        }

        if (needsSort && cues.size() > 1) {
            Collections.sort(cues, new Comparator<Cue>() {
                @Override
                public int compare(Cue a, Cue b) {
                    return Long.compare(a.startMs, b.startMs);
                }
            });
        }
        return Collections.unmodifiableList(cues);
    }

    static long[] parseTimingLine(String timingLine) {
        if (timingLine == null) return null;
        int arrow = timingLine.indexOf("-->");
        if (arrow <= 0) return null;
        String left = timingLine.substring(0, arrow).trim();
        String rightRaw = timingLine.substring(arrow + 3).trim();
        // WebVTT cues may carry trailing layout settings after whitespace (e.g. "align:center")
        int spaceIdx = -1;
        for (int i = 0; i < rightRaw.length(); i++) {
            char c = rightRaw.charAt(i);
            if (c == ' ' || c == '\t') {
                spaceIdx = i;
                break;
            }
        }
        String right = spaceIdx > 0 ? rightRaw.substring(0, spaceIdx).trim() : rightRaw;
        long start = parseTimestampMs(left);
        long end = parseTimestampMs(right);
        if (start < 0L || end < 0L) {
            return null;
        }
        return new long[]{start, end};
    }

    public static long parseTimestampMs(String ts) {
        if (ts == null) return -1L;
        String s = ts.trim();
        if (s.isEmpty()) return -1L;
        String[] colonParts = s.split(":");
        if (colonParts.length != 2 && colonParts.length != 3) {
            return -1L;
        }
        try {
            long hours = 0L;
            long minutes;
            String secPart;
            if (colonParts.length == 3) {
                hours = Long.parseLong(colonParts[0].trim());
                minutes = Long.parseLong(colonParts[1].trim());
                secPart = colonParts[2].trim();
            } else {
                minutes = Long.parseLong(colonParts[0].trim());
                secPart = colonParts[1].trim();
            }
            if (hours < 0L || minutes < 0L || minutes > 59L) {
                return -1L;
            }
            int sep = secPart.indexOf(',');
            if (sep < 0) sep = secPart.indexOf('.');
            long seconds;
            long millis = 0L;
            if (sep >= 0) {
                seconds = Long.parseLong(secPart.substring(0, sep).trim());
                String msStr = secPart.substring(sep + 1).trim();
                if (msStr.length() == 1) {
                    millis = Long.parseLong(msStr) * 100L;
                } else if (msStr.length() == 2) {
                    millis = Long.parseLong(msStr) * 10L;
                } else if (msStr.length() >= 3) {
                    millis = Long.parseLong(msStr.substring(0, 3));
                }
            } else {
                seconds = Long.parseLong(secPart);
            }
            if (seconds < 0L || seconds > 59L || millis < 0L || millis > 999L) {
                return -1L;
            }
            return (((hours * 60L) + minutes) * 60L + seconds) * 1000L + millis;
        } catch (Throwable ignored) {
            return -1L;
        }
    }

    public static String sanitizeCueLine(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(raw.length());
        boolean inAngleTag = false;
        boolean inBraceTag = false;
        for (int i = 0; i < raw.length() && sb.length() < 320; i++) {
            char c = raw.charAt(i);
            if (c == '<') {
                inAngleTag = true;
                continue;
            }
            if (c == '>' && inAngleTag) {
                inAngleTag = false;
                continue;
            }
            if (inAngleTag) continue;

            if (c == '{' && i + 1 < raw.length() && raw.charAt(i + 1) == '\\') {
                inBraceTag = true;
                continue;
            }
            if (c == '}' && inBraceTag) {
                inBraceTag = false;
                continue;
            }
            if (inBraceTag) continue;

            // Strip control & BiDi override characters
            if (c < 0x20 && c != '\t') continue;
            if (c == 0x7F || (c >= 0x202A && c <= 0x202E) || (c >= 0x2066 && c <= 0x2069)) continue;
            sb.append(c);
        }
        return decodeBasicEntities(sb.toString()).trim();
    }

    private static String decodeBasicEntities(String s) {
        if (s.indexOf('&') < 0) return s;
        return s.replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&apos;", "'")
                .replace("&nbsp;", " ");
    }

    // ---- Runtime State & O(log N) Cue Lookup ----

    public static int loadFromContent(String sourceLabel, String rawContent) {
        return installParsed(sourceLabel, parse(rawContent));
    }

    static int installParsed(String sourceLabel, List<Cue> parsed) {
        synchronized (LOCK) {
            loadedCues = parsed;
            loadedLabel = sanitizeLabel(sourceLabel);
            syncOffsetMs = 0;
            lastRenderedText = "";
        }
        NetflixLogger.info("External subtitles loaded: " + parsed.size() + " cues");
        refreshOverlayNow();
        return parsed.size();
    }

    public static void clear() {
        synchronized (LOCK) {
            loadedCues = Collections.emptyList();
            loadedLabel = "";
            syncOffsetMs = 0;
            lastRenderedText = "";
        }
        refreshOverlayNow();
    }

    public static boolean hasLoadedSubtitles() {
        return !loadedCues.isEmpty();
    }

    public static int getLoadedCueCount() {
        return loadedCues.size();
    }

    public static String getLoadedLabel() {
        return loadedLabel;
    }

    public static int getSyncOffsetMs() {
        return syncOffsetMs;
    }

    public static int setSyncOffsetMs(int offsetMs) {
        int clamped = Math.max(MIN_OFFSET_MS, Math.min(MAX_OFFSET_MS, offsetMs));
        syncOffsetMs = clamped;
        updateForPlaybackPosition(NetflixPlayerToolbox.getCurrentPosMs());
        return clamped;
    }

    public static int adjustSyncOffsetMs(int deltaMs) {
        return setSyncOffsetMs(syncOffsetMs + deltaMs);
    }

    public static String formatOffsetLabel(int offsetMs) {
        if (offsetMs == 0) return "0.0s";
        return String.format(Locale.US, "%+.1fs", offsetMs / 1000.0);
    }

    /**
     * Binary-searches {@code cues} for the active cue at {@code posMs + offsetMs}.
     * Returns {@code -1} if no cue spans the adjusted timestamp.
     */
    public static int findCueIndexAt(List<Cue> cues, long posMs, long offsetMs) {
        if (cues == null || cues.isEmpty() || posMs < 0L) {
            return -1;
        }
        long target = posMs + offsetMs;
        if (target < 0L) {
            return -1;
        }
        int lo = 0;
        int hi = cues.size() - 1;
        int candidate = -1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            Cue c = cues.get(mid);
            if (c.startMs <= target) {
                candidate = mid;
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }
        if (candidate < 0) {
            return -1;
        }
        Cue hit = cues.get(candidate);
        if (target <= hit.endMs) {
            return candidate;
        }
        // Check a small window backward for overlapping long cues
        for (int j = candidate - 1; j >= Math.max(0, candidate - 6); j--) {
            Cue prev = cues.get(j);
            if (prev.startMs <= target && target <= prev.endMs) {
                return j;
            }
        }
        return -1;
    }

    public static String findTextAt(long posMs) {
        List<Cue> cues = loadedCues;
        int idx = findCueIndexAt(cues, posMs, syncOffsetMs);
        return idx >= 0 ? cues.get(idx).text : "";
    }

    public static Cue findCueAt(long posMs) {
        List<Cue> cues = loadedCues;
        int idx = findCueIndexAt(cues, posMs, syncOffsetMs);
        return idx >= 0 ? cues.get(idx) : null;
    }

    public static List<Cue> getLoadedCues() {
        return loadedCues;
    }

    /**
     * Arms the in-player A-B Loop to the exact start/end timestamps of the active subtitle cue
     * for instant language shadowing practice.
     */
    public static boolean loopCurrentCue(Activity activity) {
        Cue cue = findCueAt(NetflixPlayerToolbox.getCurrentPosMs());
        if (cue == null) {
            return false;
        }
        long start = Math.max(0L, cue.startMs - syncOffsetMs);
        long end = Math.max(start + 1200L, cue.endMs - syncOffsetMs);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.PLAYER_AB_LOOP, true);
        NetflixPlayerToolbox.setLoopRangeMs(start, end);
        if (activity != null && !NetflixAppLock.isLocked()) {
            try {
                Toast.makeText(activity,
                        NetflixI18n.t("🔁 Đang lặp câu: ", "🔁 Looping cue: ") + cue.text.replace('\n', ' '),
                        Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) {
            }
        }
        return true;
    }

    /** Captures the active external subtitle sentence directly into the Anki Quote Study Lab. */
    public static boolean captureCurrentCueToStudyLab(Context context) {
        if (context == null) return false;
        long pos = NetflixPlayerToolbox.getCurrentPosMs();
        Cue cue = findCueAt(pos);
        if (cue == null || cue.text.isEmpty()) {
            return false;
        }
        String show = loadedLabel.isEmpty() ? "Netflix" : loadedLabel;
        NetflixQuoteStudyLab.saveQuote(context, show, Math.max(0L, pos), cue.text.replace('\n', ' '), "");
        return true;
    }

    public static final String DICT_GOOGLE = "gtranslate";
    public static final String DICT_CAMBRIDGE = "cambridge";
    public static final String DICT_JISHO = "jisho";
    public static final String DICT_NAVER = "naver";

    public static String buildDictionaryUrl(String provider, String rawPhrase) {
        if (rawPhrase == null) return "";
        String clean = sanitizeCueLine(rawPhrase.replace('\n', ' '));
        if (clean.isEmpty()) return "";
        String enc;
        try {
            enc = URLEncoder.encode(clean, "UTF-8");
        } catch (Throwable ignored) {
            return "";
        }
        if (DICT_GOOGLE.equals(provider)) {
            return "https://translate.google.com/?sl=auto&tl=vi&text=" + enc + "&op=translate";
        }
        if (DICT_CAMBRIDGE.equals(provider)) {
            return "https://dictionary.cambridge.org/search/direct/?datasetsearch=english&q=" + enc;
        }
        if (DICT_JISHO.equals(provider)) {
            return "https://jisho.org/search/" + enc;
        }
        if (DICT_NAVER.equals(provider)) {
            return "https://en.dict.naver.com/#/search?query=" + enc;
        }
        return "";
    }

    public static boolean launchDictionary(Context context, String provider, String phrase) {
        if (context == null) return false;
        String url = buildDictionaryUrl(provider, phrase);
        if (url.isEmpty()) return false;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            Intent chooser = Intent.createChooser(intent, NetflixI18n.t("Chọn ứng dụng tra từ", "Choose dictionary app"));
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(chooser);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Opens a searchable interactive Transcript &amp; Dictionary browser for all loaded external cues:
     * tap to seek immediately, or choose Loop / Save to Anki / Translate / Dictionary.
     */
    public static void openTranscriptDialog(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || NetflixAppLock.isLocked()) {
            return;
        }
        final List<Cue> all = loadedCues;
        if (all.isEmpty()) {
            openSubtitleStudioDialog(activity, null);
            return;
        }
        final ScrollView scroll = new ScrollView(activity);
        final LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 12);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);

        final EditText search = new EditText(activity);
        search.setHint(NetflixI18n.t("Tìm câu thoại trong tập phim...", "Search episode dialogue..."));
        search.setSingleLine(true);
        root.addView(search);

        final LinearLayout listBox = new LinearLayout(activity);
        listBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(listBox);

        final AlertDialog[] holder = new AlertDialog[1];
        final Runnable render = new Runnable() {
            @Override
            public void run() {
                listBox.removeAllViews();
                String q = search.getText() == null ? "" : NetflixI18n.fold(search.getText().toString().trim());
                int shown = 0;
                for (int i = 0; i < all.size() && shown < 120; i++) {
                    final Cue cue = all.get(i);
                    String flat = cue.text.replace('\n', ' ');
                    if (!q.isEmpty() && !NetflixI18n.fold(flat).contains(q)) {
                        continue;
                    }
                    shown++;
                    LinearLayout card = new LinearLayout(activity);
                    card.setOrientation(LinearLayout.VERTICAL);
                    card.setPadding(dp(activity, 8), dp(activity, 6), dp(activity, 8), dp(activity, 6));
                    GradientDrawable cbg = new GradientDrawable();
                    cbg.setColor(0xFF1E1E28);
                    cbg.setCornerRadius(dp(activity, 8));
                    card.setBackground(cbg);
                    LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    clp.topMargin = dp(activity, 5);
                    card.setLayoutParams(clp);

                    long seekMs = Math.max(0L, cue.startMs - syncOffsetMs);
                    TextView tv = new TextView(activity);
                    tv.setText("[" + NetflixPlayerToolbox.formatMs(seekMs) + "]  " + flat);
                    tv.setTextColor(Color.WHITE);
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                    card.addView(tv);

                    addStudioChips(activity, card, new String[]{
                            NetflixI18n.t("▶ Nhảy", "▶ Jump"),
                            NetflixI18n.t("🔁 Lặp", "🔁 Loop"),
                            "💾 Anki",
                            NetflixI18n.t("📖 Dịch", "📖 Translate"),
                            "Cambridge",
                            "Jisho",
                    }, new Runnable[]{
                            new Runnable() {
                                @Override public void run() {
                                    NetflixPlayerToolbox.seekActivePlayerTo(Math.max(0L, cue.startMs - syncOffsetMs));
                                    if (holder[0] != null) holder[0].dismiss();
                                }
                            },
                            new Runnable() {
                                @Override public void run() {
                                    long s = Math.max(0L, cue.startMs - syncOffsetMs);
                                    long e = Math.max(s + 1200L, cue.endMs - syncOffsetMs);
                                    NetflixSettings.setFeatureEnabled(NetflixPatchFeature.PLAYER_AB_LOOP, true);
                                    NetflixPlayerToolbox.setLoopRangeMs(s, e);
                                    if (holder[0] != null) holder[0].dismiss();
                                }
                            },
                            new Runnable() {
                                @Override public void run() {
                                    NetflixQuoteStudyLab.saveQuote(activity,
                                            loadedLabel.isEmpty() ? "Netflix" : loadedLabel,
                                            Math.max(0L, cue.startMs - syncOffsetMs), flat, "");
                                    Toast.makeText(activity,
                                            NetflixI18n.t("Đã lưu vào Kho Anki!", "Saved to Anki Study Deck!"),
                                            Toast.LENGTH_SHORT).show();
                                }
                            },
                            new Runnable() { @Override public void run() { launchDictionary(activity, DICT_GOOGLE, flat); } },
                            new Runnable() { @Override public void run() { launchDictionary(activity, DICT_CAMBRIDGE, flat); } },
                            new Runnable() { @Override public void run() { launchDictionary(activity, DICT_JISHO, flat); } },
                    });
                    listBox.addView(card);
                }
                if (shown == 0) {
                    TextView empty = new TextView(activity);
                    empty.setText(NetflixI18n.t("Không tìm thấy câu thoại khớp.", "No matching dialogue cues."));
                    empty.setTextColor(0xFFAAAAAA);
                    empty.setPadding(0, dp(activity, 10), 0, dp(activity, 10));
                    listBox.addView(empty);
                }
            }
        };

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { render.run(); }
        });
        render.run();

        AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(NetflixI18n.t("Lời thoại & Từ điển (" + all.size() + " câu)", "Transcript & Dictionary (" + all.size() + " cues)"))
                .setView(scroll)
                .setPositiveButton(NetflixI18n.t("Đóng", "Close"), null)
                .create();
        holder[0] = dlg;
        NetflixAppLock.secureAndTrackDialog(dlg);
        dlg.show();
    }

    /**
     * Returns the player seek timestamp (ms) of the previous subtitle cue relative to {@code currentPosMs},
     * or {@code -1L} if none exists.
     */
    public static long findPreviousCueSeekMs(long currentPosMs) {
        List<Cue> cues = loadedCues;
        if (cues.isEmpty() || currentPosMs < 0L) return -1L;
        long target = currentPosMs + syncOffsetMs - 650L;
        int lo = 0;
        int hi = cues.size() - 1;
        int found = -1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            if (cues.get(mid).startMs < target) {
                found = mid;
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }
        if (found < 0) return -1L;
        return Math.max(0L, cues.get(found).startMs - syncOffsetMs);
    }

    /**
     * Returns the player seek timestamp (ms) of the next subtitle cue relative to {@code currentPosMs},
     * or {@code -1L} if none exists.
     */
    public static long findNextCueSeekMs(long currentPosMs) {
        List<Cue> cues = loadedCues;
        if (cues.isEmpty() || currentPosMs < 0L) return -1L;
        long target = currentPosMs + syncOffsetMs + 150L;
        int lo = 0;
        int hi = cues.size() - 1;
        int found = -1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            if (cues.get(mid).startMs > target) {
                found = mid;
                hi = mid - 1;
            } else {
                lo = mid + 1;
            }
        }
        if (found < 0) return -1L;
        return Math.max(0L, cues.get(found).startMs - syncOffsetMs);
    }

    public static boolean jumpToPreviousCue() {
        long target = findPreviousCueSeekMs(NetflixPlayerToolbox.getCurrentPosMs());
        return target >= 0L && NetflixPlayerToolbox.seekActivePlayerTo(target);
    }

    public static boolean jumpToNextCue() {
        long target = findNextCueSeekMs(NetflixPlayerToolbox.getCurrentPosMs());
        return target >= 0L && NetflixPlayerToolbox.seekActivePlayerTo(target);
    }

    // ---- Player Overlay Rendering (Widevine-L1 Safe Decor View) ----

    public static void onPlayerResumed(Activity activity) {
        if (activity == null) return;
        hostActivityRef = new WeakReference<>(activity);
        refreshOverlay(activity);
    }

    public static void onPlayerDestroyed(Activity activity) {
        Activity cur = hostActivityRef != null ? hostActivityRef.get() : null;
        if (cur == activity) {
            hostActivityRef = null;
        }
        lastRenderedText = "";
    }

    public static void updateForPlaybackPosition(long posMs) {
        if (loadedCues.isEmpty()) {
            return;
        }
        boolean allow = NetflixSettings.isActive(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE)
                && !NetflixPlayerToolbox.isBlackoutActive()
                && !NetflixAppLock.isLocked();
        final String nextText = allow ? findTextAt(posMs) : "";
        if (nextText.equals(lastRenderedText)) {
            return;
        }
        lastRenderedText = nextText;
        final Activity act = hostActivityRef != null ? hostActivityRef.get() : null;
        if (act == null || act.isFinishing() || act.isDestroyed()) {
            return;
        }
        try {
            getMainHandler().post(new Runnable() {
                @Override
                public void run() {
                    applyTextToOverlay(act, nextText);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    public static void refreshOverlayNow() {
        final Activity act = hostActivityRef != null ? hostActivityRef.get() : null;
        if (act == null || act.isFinishing() || act.isDestroyed()) {
            return;
        }
        try {
            getMainHandler().post(new Runnable() {
                @Override
                public void run() {
                    refreshOverlay(act);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    public static void refreshOverlay(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_EXT_SUB_OVERLAY);

        boolean active = !loadedCues.isEmpty()
                && NetflixSettings.isActive(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE);
        if (!active) {
            if (existing != null) {
                root.removeView(existing);
            }
            lastRenderedText = "";
            return;
        }

        TextView tv;
        if (existing instanceof TextView) {
            tv = (TextView) existing;
        } else {
            tv = new TextView(activity);
            tv.setTag(TAG_EXT_SUB_OVERLAY);
            tv.setClickable(false);
            tv.setFocusable(false);
            tv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            tv.setGravity(Gravity.CENTER_HORIZONTAL);
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            tv.setShadowLayer(4f, 0f, 1.5f, 0xEE000000);
            tv.setElevation(12f);
            root.addView(tv);
        }

        float d = activity.getResources().getDisplayMetrics().density;
        int fontSp = NetflixSettings.getExternalSubFontSp();
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, fontSp);
        tv.setTextColor(resolveOverlayTextColor(NetflixSettings.getSubtitleColor()));
        tv.setPadding(Math.round(14 * d), Math.round(6 * d), Math.round(14 * d), Math.round(6 * d));

        GradientDrawable pill = new GradientDrawable();
        pill.setColor(0xCC080A0F);
        pill.setCornerRadius(8 * d);
        tv.setBackground(pill);

        boolean atTop = POS_TOP.equals(NetflixSettings.getExternalSubPosition());
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                (atTop ? Gravity.TOP : Gravity.BOTTOM) | Gravity.CENTER_HORIZONTAL);
        lp.leftMargin = Math.round(28 * d);
        lp.rightMargin = Math.round(28 * d);
        if (atTop) {
            lp.topMargin = Math.round(26 * d);
        } else {
            lp.bottomMargin = Math.round(42 * d);
        }
        tv.setLayoutParams(lp);

        String txt = (!NetflixPlayerToolbox.isBlackoutActive() && !NetflixAppLock.isLocked())
                ? findTextAt(NetflixPlayerToolbox.getCurrentPosMs()) : "";
        lastRenderedText = txt;
        tv.setText(txt);
        tv.setVisibility(txt.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private static void applyTextToOverlay(Activity activity, String text) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        View existing = decor.findViewWithTag(TAG_EXT_SUB_OVERLAY);
        if (!(existing instanceof TextView)) {
            if (text != null && !text.isEmpty()) {
                refreshOverlay(activity);
            }
            return;
        }
        TextView tv = (TextView) existing;
        tv.setText(text);
        tv.setVisibility(text == null || text.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private static int resolveOverlayTextColor(String colorName) {
        if ("yellow".equals(colorName)) return 0xFFFFEB3B;
        if ("cyan".equals(colorName)) return 0xFF80DEEA;
        if ("lime".equals(colorName)) return 0xFFCCFF90;
        return 0xFFFFFFFF;
    }

    // ---- Interactive Studio Dialog ----

    public static void launchFilePicker(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || NetflixAppLock.isLocked()) {
            return;
        }
        try {
            Intent intent = new Intent(activity, NetflixSubtitlePickerActivity.class);
            activity.startActivity(intent);
        } catch (Throwable t) {
            NetflixLogger.error("launchFilePicker failed", t);
            Toast.makeText(activity,
                    NetflixI18n.t("Không thể mở trình chọn tệp phụ đề.", "Unable to open subtitle file picker."),
                    Toast.LENGTH_SHORT).show();
        }
    }

    public static int loadFromClipboard(Context context) {
        if (context == null) return 0;
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip()) return 0;
            ClipData clip = cm.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) return 0;
            CharSequence cs = clip.getItemAt(0).coerceToText(context);
            if (cs == null || cs.length() == 0) return 0;
            String text = cs.length() > MAX_INPUT_BYTES ? cs.subSequence(0, MAX_INPUT_BYTES).toString() : cs.toString();
            return loadFromContent("Clipboard SRT/VTT", text);
        } catch (Throwable t) {
            NetflixLogger.error("loadFromClipboard failed", t);
            return 0;
        }
    }

    public static void openSubtitleStudioDialog(final Activity activity, final Runnable onUpdated) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || NetflixAppLock.isLocked()) {
            return;
        }
        if (!NetflixSettings.isApplied(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE)) {
            return;
        }

        final ScrollView scroll = new ScrollView(activity);
        final LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 14);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);

        final AlertDialog[] holder = new AlertDialog[1];
        final Runnable[] rebuildRef = new Runnable[1];
        rebuildRef[0] = new Runnable() {
            @Override
            public void run() {
                root.removeAllViews();

                TextView status = new TextView(activity);
                status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                status.setTextColor(0xFFE0E0E8);
                if (hasLoadedSubtitles()) {
                    status.setText(NetflixI18n.t(
                            "Đang nạp: " + loadedLabel + " (" + loadedCues.size() + " dòng) • Lệch: " + formatOffsetLabel(syncOffsetMs),
                            "Loaded: " + loadedLabel + " (" + loadedCues.size() + " cues) • Sync: " + formatOffsetLabel(syncOffsetMs)));
                } else {
                    status.setText(NetflixI18n.t(
                            "Chưa nạp phụ đề ngoài (.srt / .vtt). Chọn file từ máy để xem song ngữ (Dual Subtitles) hoặc thêm tiếng Việt!",
                            "No external .srt / .vtt loaded. Pick a local subtitle file for Dual/Bilingual captions or custom languages!"));
                }
                root.addView(status);

                addRowTitle(activity, root, NetflixI18n.t("Nguồn phụ đề (.srt / .vtt)", "Subtitle Source (.srt / .vtt)"));
                addStudioChips(activity, root, new String[]{
                        NetflixI18n.t("📂 Chọn file .srt/.vtt", "📂 Pick .srt/.vtt"),
                        NetflixI18n.t("📋 Dán từ Clipboard", "📋 Paste SRT/VTT"),
                        NetflixI18n.t("🔎 Tìm SubDL", "🔎 Find SubDL"),
                        NetflixI18n.t("✖ Xóa", "✖ Clear"),
                }, new Runnable[]{
                        new Runnable() {
                            @Override public void run() {
                                NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE, true);
                                if (holder[0] != null) holder[0].dismiss();
                                launchFilePicker(activity);
                            }
                        },
                        new Runnable() {
                            @Override public void run() {
                                NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE, true);
                                int count = loadFromClipboard(activity);
                                Toast.makeText(activity,
                                        count > 0
                                                ? NetflixI18n.t("Đã nạp " + count + " dòng phụ đề!", "Loaded " + count + " subtitle cues!")
                                                : NetflixI18n.t("Clipboard không có dữ liệu SRT/VTT hợp lệ.", "Clipboard has no valid SRT/VTT cues."),
                                        Toast.LENGTH_SHORT).show();
                                rebuildRef[0].run();
                                if (onUpdated != null) onUpdated.run();
                            }
                        },
                        new Runnable() {
                            @Override public void run() {
                                NetflixMediaLookup.openLookupDialog(activity, "");
                            }
                        },
                        new Runnable() {
                            @Override public void run() {
                                clear();
                                rebuildRef[0].run();
                                if (onUpdated != null) onUpdated.run();
                            }
                        },
                });

                // Position (Top for Dual Subtitles vs Bottom) & Font Size
                final String curPos = NetflixSettings.getExternalSubPosition();
                final int curSp = NetflixSettings.getExternalSubFontSp();
                addRowTitle(activity, root, NetflixI18n.t("Vị trí hiển thị (Song ngữ) & Cỡ chữ", "Dual Position & Font Size"));
                addStudioChips(activity, root, new String[]{
                        (POS_TOP.equals(curPos) ? "● " : "") + NetflixI18n.t("Trên (Song ngữ)", "Top (Dual)"),
                        (POS_BOTTOM.equals(curPos) ? "● " : "") + NetflixI18n.t("Dưới", "Bottom"),
                        (curSp == 15 ? "● " : "") + "15sp",
                        (curSp == 18 ? "● " : "") + "18sp",
                        (curSp == 22 ? "● " : "") + "22sp",
                        (curSp == 26 ? "● " : "") + "26sp",
                }, new Runnable[]{
                        new Runnable() { @Override public void run() { NetflixSettings.setExternalSubPosition(POS_TOP); refreshOverlayNow(); rebuildRef[0].run(); } },
                        new Runnable() { @Override public void run() { NetflixSettings.setExternalSubPosition(POS_BOTTOM); refreshOverlayNow(); rebuildRef[0].run(); } },
                        new Runnable() { @Override public void run() { NetflixSettings.setExternalSubFontSp(15); refreshOverlayNow(); rebuildRef[0].run(); } },
                        new Runnable() { @Override public void run() { NetflixSettings.setExternalSubFontSp(18); refreshOverlayNow(); rebuildRef[0].run(); } },
                        new Runnable() { @Override public void run() { NetflixSettings.setExternalSubFontSp(22); refreshOverlayNow(); rebuildRef[0].run(); } },
                        new Runnable() { @Override public void run() { NetflixSettings.setExternalSubFontSp(26); refreshOverlayNow(); rebuildRef[0].run(); } },
                });

                if (hasLoadedSubtitles()) {
                    addRowTitle(activity, root, NetflixI18n.t("Chỉnh lệch, Lặp câu, Lời thoại & Anki", "Sync, Shadow Loop, Transcript & Anki"));
                    addStudioChips(activity, root, new String[]{
                            "-1.0s", "-0.5s", "0.0s", "+0.5s", "+1.0s",
                            NetflixI18n.t("◀ Câu trước", "◀ Prev Cue"),
                            NetflixI18n.t("Câu sau ▶", "Next Cue ▶"),
                    }, new Runnable[]{
                            new Runnable() { @Override public void run() { adjustSyncOffsetMs(-1000); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { adjustSyncOffsetMs(-500); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { setSyncOffsetMs(0); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { adjustSyncOffsetMs(500); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { adjustSyncOffsetMs(1000); rebuildRef[0].run(); } },
                            new Runnable() { @Override public void run() { jumpToPreviousCue(); } },
                            new Runnable() { @Override public void run() { jumpToNextCue(); } },
                    });
                    addStudioChips(activity, root, new String[]{
                            NetflixI18n.t("🔁 Lặp câu hiện tại", "🔁 Loop Active Cue"),
                            NetflixI18n.t("📜 Mở lời thoại & Từ điển", "📜 Transcript & Dict"),
                            NetflixI18n.t("💾 Lưu câu vào Anki", "💾 Save Line to Anki"),
                    }, new Runnable[]{
                            new Runnable() { @Override public void run() { loopCurrentCue(activity); } },
                            new Runnable() {
                                @Override public void run() {
                                    if (holder[0] != null) holder[0].dismiss();
                                    openTranscriptDialog(activity);
                                }
                            },
                            new Runnable() {
                                @Override public void run() {
                                    boolean ok = captureCurrentCueToStudyLab(activity);
                                    Toast.makeText(activity,
                                            ok ? NetflixI18n.t("Đã lưu câu thoại hiện tại vào Anki!", "Captured active cue into Anki Lab!")
                                                    : NetflixI18n.t("Hiện chưa có câu phụ đề tại mốc này.", "No active cue at current playback time."),
                                            Toast.LENGTH_SHORT).show();
                                }
                            },
                    });
                }
            }
        };

        rebuildRef[0].run();
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(NetflixI18n.t("Phụ đề ngoài (.srt/.vtt) & Song ngữ", "External SRT/VTT & Dual Subtitles"))
                .setView(scroll)
                .setPositiveButton(NetflixI18n.t("Đóng", "Close"), null)
                .create();
        holder[0] = dialog;
        NetflixAppLock.secureAndTrackDialog(dialog);
        dialog.show();
    }

    private static void addRowTitle(Context ctx, LinearLayout parent, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(0xFFAAAAAA);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(0, dp(ctx, 10), 0, dp(ctx, 4));
        parent.addView(tv);
    }

    private static void addStudioChips(Context ctx, LinearLayout parent, String[] labels, final Runnable[] actions) {
        HorizontalScrollView hsv = new HorizontalScrollView(ctx);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            Button b = new Button(ctx);
            b.setText(labels[i]);
            b.setAllCaps(false);
            b.setTextColor(Color.WHITE);
            b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFF282834);
            bg.setCornerRadius(dp(ctx, 8));
            b.setBackground(bg);
            b.setMinHeight(0);
            b.setMinimumHeight(0);
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setPadding(dp(ctx, 10), dp(ctx, 6), dp(ctx, 10), dp(ctx, 6));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) lp.leftMargin = dp(ctx, 6);
            b.setLayoutParams(lp);
            b.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { actions[idx].run(); }
            });
            row.addView(b);
        }
        hsv.addView(row);
        parent.addView(hsv);
    }

    private static String sanitizeLabel(String raw) {
        if (raw == null) return "external.srt";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < raw.length() && sb.length() < 64; i++) {
            char c = raw.charAt(i);
            if (c < 0x20 || c == 0x7F || (c >= 0x202A && c <= 0x202E)) continue;
            sb.append(c);
        }
        String clean = sb.toString().trim();
        return clean.isEmpty() ? "external.srt" : clean;
    }

    private static int dp(Context ctx, int v) {
        return Math.round(v * ctx.getResources().getDisplayMetrics().density);
    }

    static void resetForTest() {
        synchronized (LOCK) {
            loadedCues = Collections.emptyList();
            loadedLabel = "";
            syncOffsetMs = 0;
            lastRenderedText = "";
        }
        hostActivityRef = null;
    }
}
