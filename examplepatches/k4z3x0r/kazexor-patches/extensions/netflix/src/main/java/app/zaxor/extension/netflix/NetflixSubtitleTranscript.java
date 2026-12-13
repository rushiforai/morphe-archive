/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixSubtitleTranscript.java
// Java / Android API 26+ / Clean-room Widevine-L1 Safe Live Native Subtitle Session Transcript & SRT/VTT/TXT/Anki Exporter

package app.zaxor.extension.netflix;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraTokens;

/**
 * Clean-room, 100% Widevine-L1 &amp; DRM-safe Live Native Subtitle Session Transcript &amp; Exporter.
 *
 * <ul>
 *     <li>Captures visible subtitle cues already delivered to Netflix's ExoPlayer
 *         {@code SubtitleView.setCues(List)} when opt-in capture is enabled — zero
 *         {@code MediaDrm}, MSL, or network interception.</li>
 *     <li>Deduplicates repeated redraws, finalizes cue end timestamps when captions clear,
 *         resolves overlaps on export, and bounds memory at {@link #MAX_CAPTURED_CUES}.</li>
 *     <li>Exports standard SubRip ({@code .srt}), WebVTT ({@code .vtt}), plain timestamped
 *         transcript ({@code .txt}), or RFC-4180 Anki flashcards ({@code .csv}) 100% offline.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class NetflixSubtitleTranscript {

    public static final int MAX_CAPTURED_CUES = 4_000;
    public static final long DEFAULT_CUE_DURATION_MS = 3_000L;
    public static final long MIN_CUE_DURATION_MS = 500L;
    public static final long MAX_CUE_DURATION_MS = 10_000L;
    private static final long DEDUP_WINDOW_MS = 1_500L;

    public static final class CapturedCue {
        public final long startMs;
        public final long endMs;
        public final String text;

        public CapturedCue(long startMs, long endMs, String text) {
            this.startMs = Math.max(0L, startMs);
            this.endMs = Math.max(this.startMs + MIN_CUE_DURATION_MS, endMs);
            this.text = text != null ? text : "";
        }
    }

    private static final class MutableCue {
        final long startMs;
        long endMs;
        boolean endFinalized;
        final String text;

        MutableCue(long startMs, long endMs, String text) {
            this.startMs = Math.max(0L, startMs);
            this.endMs = Math.max(this.startMs + MIN_CUE_DURATION_MS, endMs);
            this.endFinalized = false;
            this.text = text;
        }
    }

    private static final Object LOCK = new Object();
    private static final ArrayList<MutableCue> SESSION_CUES = new ArrayList<>();
    private static long fallbackSessionStartUptimeMs = -1L;

    private NetflixSubtitleTranscript() {
    }

    /**
     * Records a visible native subtitle cue at {@code playbackPosMs}.
     * When {@code playbackPosMs < 0}, falls back to elapsed uptime relative to the first cue.
     */
    public static void recordNativeCue(long playbackPosMs, String rawText) {
        if (rawText == null) return;
        String text = normalizeCueText(rawText);
        if (text.isEmpty()) return;

        synchronized (LOCK) {
            long posMs = resolveTimestampMs(playbackPosMs);
            if (!SESSION_CUES.isEmpty()) {
                MutableCue last = SESSION_CUES.get(SESSION_CUES.size() - 1);
                if (last.text.equals(text)
                        && Math.abs(posMs - last.startMs) <= DEDUP_WINDOW_MS) {
                    return;
                }
                finalizeCueEnd(last, posMs);
            }
            if (SESSION_CUES.size() >= MAX_CAPTURED_CUES) {
                SESSION_CUES.remove(0);
            }
            SESSION_CUES.add(new MutableCue(posMs, posMs + DEFAULT_CUE_DURATION_MS, text));
        }
    }

    /**
     * Called when {@code SubtitleView.setCues} receives an empty list so the previous cue gets
     * an accurate end timecode.
     */
    public static void onNativeCuesCleared(long playbackPosMs) {
        synchronized (LOCK) {
            if (SESSION_CUES.isEmpty()) return;
            long posMs = resolveTimestampMs(playbackPosMs);
            MutableCue last = SESSION_CUES.get(SESSION_CUES.size() - 1);
            finalizeCueEnd(last, posMs);
        }
    }

    public static int getCapturedCount() {
        synchronized (LOCK) {
            return SESSION_CUES.size();
        }
    }

    public static void clearSession() {
        synchronized (LOCK) {
            SESSION_CUES.clear();
            fallbackSessionStartUptimeMs = -1L;
        }
    }

    /**
     * Returns a sorted, overlap-free snapshot of all captured session cues.
     */
    public static List<CapturedCue> getSnapshot() {
        List<MutableCue> copy;
        synchronized (LOCK) {
            if (SESSION_CUES.isEmpty()) {
                return Collections.emptyList();
            }
            copy = new ArrayList<>(SESSION_CUES.size());
            copy.addAll(SESSION_CUES);
        }
        Collections.sort(copy, new Comparator<MutableCue>() {
            @Override
            public int compare(MutableCue a, MutableCue b) {
                return Long.compare(a.startMs, b.startMs);
            }
        });
        List<CapturedCue> out = new ArrayList<>(copy.size());
        for (int i = 0; i < copy.size(); i++) {
            MutableCue cur = copy.get(i);
            long end = cur.endMs;
            if (i + 1 < copy.size()) {
                long nextStart = copy.get(i + 1).startMs;
                if (nextStart > cur.startMs + MIN_CUE_DURATION_MS && end > nextStart) {
                    end = nextStart;
                }
            }
            out.add(new CapturedCue(cur.startMs, end, cur.text));
        }
        return out;
    }

    /** Exports cues as standard UTF-8 SubRip ({@code .srt}). */
    public static String exportSrt(List<CapturedCue> cues) {
        if (cues == null || cues.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(cues.size() * 64);
        int idx = 1;
        for (CapturedCue cue : cues) {
            if (cue == null || cue.text.isEmpty()) continue;
            if (idx > 1) sb.append('\n');
            sb.append(idx++).append('\n');
            sb.append(formatSrtTime(cue.startMs))
                    .append(" --> ")
                    .append(formatSrtTime(cue.endMs))
                    .append('\n');
            sb.append(cue.text).append('\n');
        }
        return sb.toString();
    }

    /** Exports cues as standard UTF-8 WebVTT ({@code .vtt}). */
    public static String exportVtt(List<CapturedCue> cues) {
        if (cues == null || cues.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(cues.size() * 64 + 16);
        sb.append("WEBVTT\n\n");
        int idx = 0;
        for (CapturedCue cue : cues) {
            if (cue == null || cue.text.isEmpty()) continue;
            if (idx++ > 0) sb.append('\n');
            sb.append(formatVttTime(cue.startMs))
                    .append(" --> ")
                    .append(formatVttTime(cue.endMs))
                    .append('\n');
            sb.append(cue.text).append('\n');
        }
        return sb.toString();
    }

    /** Exports cues as clean timestamped plain text ({@code .txt}) for reading/study. */
    public static String exportPlainText(List<CapturedCue> cues) {
        if (cues == null || cues.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(cues.size() * 48);
        for (CapturedCue cue : cues) {
            if (cue == null || cue.text.isEmpty()) continue;
            sb.append('[').append(NetflixPlayerToolbox.formatMs(cue.startMs)).append("] ")
                    .append(cue.text.replace('\n', ' '))
                    .append('\n');
        }
        return sb.toString();
    }

    /** Exports cues as RFC-4180 UTF-8 Anki / Quizlet flashcards ({@code .csv}). */
    public static String exportAnkiCsv(List<CapturedCue> cues, String showLabel) {
        String show = showLabel != null && !showLabel.trim().isEmpty() ? showLabel.trim() : "Netflix";
        StringBuilder sb = new StringBuilder(cues != null ? cues.size() * 64 + 32 : 32);
        sb.append("Front,Back,Show,Timestamp\n");
        if (cues != null) {
            for (CapturedCue cue : cues) {
                if (cue == null || cue.text.isEmpty()) continue;
                sb.append(csvCell(cue.text.replace('\n', ' '))).append(',')
                        .append(csvCell("")).append(',')
                        .append(csvCell(show)).append(',')
                        .append(csvCell(NetflixPlayerToolbox.formatMs(cue.startMs)))
                        .append('\n');
            }
        }
        return sb.toString();
    }

    /** Formats milliseconds as SubRip {@code HH:MM:SS,mmm}. */
    public static String formatSrtTime(long ms) {
        return formatTimecode(ms, ',');
    }

    /** Formats milliseconds as WebVTT {@code HH:MM:SS.mmm}. */
    public static String formatVttTime(long ms) {
        return formatTimecode(ms, '.');
    }

    /**
     * Opens the Aurora Glass Live Subtitle Session Transcript &amp; Exporter sheet.
     */
    public static void openExporterDialog(final Activity activity, final Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || NetflixAppLock.isLocked()) {
            return;
        }
        final boolean vi = NetflixSettingsDialog.isViUi();
        final AuroraTokens.BrandSpec brand = NetflixSettingsDialog.brandSpec(activity);
        final boolean captureOn = NetflixSettings.isCaptureSubtitleTranscript();
        final List<CapturedCue> snap = getSnapshot();
        final int count = snap.size();

        List<AuroraComponents.SheetAction> actions = new ArrayList<>();
        actions.add(AuroraComponents.SheetAction.of(
                (captureOn ? "● " : "○ ")
                        + (vi ? (captureOn ? "Tắt ghi phụ đề trực tiếp" : "Bật ghi phụ đề trực tiếp (DRM-Safe)")
                        : (captureOn ? "Pause Live Subtitle Capture" : "Enable Live Subtitle Capture (DRM-Safe)")),
                vi ? "Tự ghi lại các câu phụ đề đang hiện trên màn hình để xuất .srt / .vtt / Anki 100% offline"
                        : "Captures displayed captions during playback for offline .srt / .vtt / Anki export",
                () -> {
                    NetflixSettings.setFeatureEnabled(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE, true);
                    NetflixSettings.setCaptureSubtitleTranscript(!captureOn);
                    if (onChanged != null) onChanged.run();
                    Toast.makeText(activity,
                            !captureOn
                                    ? (vi ? "Đã BẬT ghi phụ đề phiên xem!" : "Live subtitle capture ENABLED!")
                                    : (vi ? "Đã TẮT ghi phụ đề phiên xem." : "Live subtitle capture PAUSED."),
                            Toast.LENGTH_SHORT).show();
                }));

        if (count > 0) {
            actions.add(AuroraComponents.SheetAction.of(
                    vi ? ("Xuất phụ đề SubRip (.srt) — " + count + " câu")
                            : ("Export SubRip (.srt) — " + count + " cues"),
                    vi ? "Chép vào Clipboard & mở menu chia sẻ/lưu file .srt chuẩn VLC/mpv"
                            : "Copy to clipboard & share standard .srt subtitle file",
                    () -> shareOrCopyExport(activity, exportSrt(snap), "text/plain",
                            "Netflix X0R Subtitles (.srt)",
                            vi ? "Đã xuất " + count + " câu (.srt) vào Clipboard!" : "Exported " + count + " cues (.srt) to clipboard!")));

            actions.add(AuroraComponents.SheetAction.of(
                    vi ? ("Xuất phụ đề WebVTT (.vtt) — " + count + " câu")
                            : ("Export WebVTT (.vtt) — " + count + " cues"),
                    vi ? "Chép & chia sẻ file .vtt chuẩn trình duyệt / trình phát"
                            : "Copy & share standard WebVTT (.vtt) subtitle file",
                    () -> shareOrCopyExport(activity, exportVtt(snap), "text/vtt",
                            "Netflix X0R Subtitles (.vtt)",
                            vi ? "Đã xuất " + count + " câu (.vtt) vào Clipboard!" : "Exported " + count + " cues (.vtt) to clipboard!")));

            actions.add(AuroraComponents.SheetAction.of(
                    vi ? ("Xuất lời thoại (.txt) — " + count + " câu")
                            : ("Export Transcript (.txt) — " + count + " cues"),
                    vi ? "Dạng văn bản [MM:SS] dễ đọc & dịch nhanh"
                            : "Clean [MM:SS] timestamped text transcript",
                    () -> shareOrCopyExport(activity, exportPlainText(snap), "text/plain",
                            "Netflix X0R Transcript (.txt)",
                            vi ? "Đã xuất lời thoại (.txt) vào Clipboard!" : "Exported transcript (.txt) to clipboard!")));

            actions.add(AuroraComponents.SheetAction.of(
                    vi ? ("Xuất bộ thẻ Anki (.csv) — " + count + " câu")
                            : ("Export Anki Flashcards (.csv) — " + count + " cues"),
                    vi ? "Chuẩn RFC-4180 nhập thẳng vào AnkiDroid / Quizlet 100% offline"
                            : "RFC-4180 CSV ready for AnkiDroid / Quizlet offline import",
                    () -> shareOrCopyExport(activity, exportAnkiCsv(snap, "Netflix"), "text/csv",
                            "Netflix X0R Subtitles Anki (.csv)",
                            vi ? "Đã xuất " + count + " thẻ Anki (.csv) vào Clipboard!" : "Exported " + count + " Anki cards (.csv)!")));

            actions.add(AuroraComponents.SheetAction.of(
                    vi ? "Mở trình duyệt Lời thoại & Từ điển" : "Open in Transcript & Dictionary Browser",
                    vi ? "Nạp ngay vào bộ phụ đề tương tác để tìm kiếm, lặp câu & tra từ điển"
                            : "Load captured session into interactive search, A-B loop & dictionary viewer",
                    () -> {
                        String srt = exportSrt(snap);
                        int loaded = NetflixExternalSubtitles.loadFromContent(
                                vi ? "Phiên phụ đề Netflix" : "Netflix Session Transcript", srt);
                        if (loaded > 0) {
                            NetflixExternalSubtitles.openTranscriptDialog(activity);
                        }
                    }));

            actions.add(AuroraComponents.SheetAction.of(
                    vi ? "Xóa bộ đệm phụ đề phiên này" : "Clear Captured Session Transcript",
                    vi ? "Giải phóng " + count + " câu thoại đã ghi trong phiên hiện tại"
                            : "Clear " + count + " captured cues from memory",
                    () -> {
                        clearSession();
                        if (onChanged != null) onChanged.run();
                        Toast.makeText(activity,
                                vi ? "Đã xóa bộ đệm phụ đề phiên này." : "Cleared session subtitle transcript.",
                                Toast.LENGTH_SHORT).show();
                    }));
        }

        AuroraComponents.showGlassActionSheet(
                activity,
                brand,
                vi ? "Ghi & Xuất Phụ Đề Phiên Xem" : "Live Subtitle Transcript & Exporter",
                vi ? ("Trạng thái: " + (captureOn ? "ĐANG GHI" : "ĐANG TẮT")
                        + " • Đã ghi " + count + " câu • 100% Widevine-L1 & DRM-Safe")
                        : ("Status: " + (captureOn ? "RECORDING" : "PAUSED")
                        + " • " + count + " cues captured • 100% Widevine-L1 & DRM-Safe"),
                actions,
                vi ? "Đóng" : "Close",
                null);
    }

    private static void shareOrCopyExport(Activity activity, String content, String mimeType,
            String subject, String fallbackToast) {
        if (content == null || content.isEmpty()) return;
        try {
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(subject, content));
            }
        } catch (Throwable ignored) {
        }
        try {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType(mimeType);
            send.putExtra(Intent.EXTRA_SUBJECT, subject);
            send.putExtra(Intent.EXTRA_TEXT, content);
            activity.startActivity(Intent.createChooser(send, subject));
        } catch (Throwable ignored) {
            Toast.makeText(activity, fallbackToast, Toast.LENGTH_LONG).show();
        }
    }

    private static long resolveTimestampMs(long playbackPosMs) {
        if (playbackPosMs >= 0L) {
            return playbackPosMs;
        }
        long now;
        try {
            now = SystemClock.elapsedRealtime();
        } catch (Throwable ignored) {
            now = System.currentTimeMillis();
        }
        if (fallbackSessionStartUptimeMs < 0L) {
            fallbackSessionStartUptimeMs = now;
        }
        return Math.max(0L, now - fallbackSessionStartUptimeMs);
    }

    private static void finalizeCueEnd(MutableCue cue, long posMs) {
        if (cue == null || cue.endFinalized) return;
        if (posMs > cue.startMs) {
            long dur = posMs - cue.startMs;
            if (dur >= MIN_CUE_DURATION_MS && dur <= MAX_CUE_DURATION_MS) {
                cue.endMs = posMs;
            } else if (dur > MAX_CUE_DURATION_MS) {
                cue.endMs = cue.startMs + Math.min(DEFAULT_CUE_DURATION_MS, MAX_CUE_DURATION_MS);
            }
            cue.endFinalized = true;
        }
    }

    private static String normalizeCueText(String raw) {
        String normalized = raw.replace("\r\n", "\n").replace('\r', '\n').trim();
        if (normalized.isEmpty()) return "";
        String[] lines = normalized.split("\n", -1);
        StringBuilder sb = new StringBuilder(normalized.length());
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;
            if (sb.length() > 0) sb.append('\n');
            sb.append(trimmed);
        }
        return sb.toString();
    }

    private static String formatTimecode(long ms, char millisSep) {
        long clamped = Math.max(0L, ms);
        long hours = clamped / 3_600_000L;
        long minutes = (clamped % 3_600_000L) / 60_000L;
        long seconds = (clamped % 60_000L) / 1_000L;
        long millis = clamped % 1_000L;
        return String.format(Locale.US, "%02d:%02d:%02d%c%03d", hours, minutes, seconds, millisSep, millis);
    }

    private static String csvCell(String val) {
        String s = val != null ? val : "";
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
