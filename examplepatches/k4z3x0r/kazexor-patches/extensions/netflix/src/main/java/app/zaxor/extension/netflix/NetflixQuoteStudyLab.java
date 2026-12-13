/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.netflix;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.text.InputType;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraTokens;

/**
 * Exclusive KazeXor Widevine-L1 Safe Language Learning Quote Study Lab for Netflix.
 *
 * <p>Solves the #1 language-learner pain point on Netflix mobile: provides 1-tap Slow Replay
 * ({@code -3s @ 0.75x}) with instant speed restore, saves dialogue phrases with exact timecodes
 * (up to 500 quotes), arms a 6-second A-B loop when tapping any saved quote, and exports
 * RFC-4180 UTF-8 Anki/Quizlet {@code .csv} flashcards 100% offline.</p>
 */
public final class NetflixQuoteStudyLab {
    private NetflixQuoteStudyLab() { }

    public static final int MAX_QUOTES = 500;
    private static final String KEY_QUOTES_STORE = "nf_study_quotes_v1";

    private static volatile int savedNormalSpeedX100 = 0;
    private static volatile boolean slowReplayActive = false;

    public static final class StudyQuote {
        public final long id;
        public final String showTitle;
        public final long positionMs;
        public final String phrase;
        public final String translationNote;

        public StudyQuote(long id, String showTitle, long positionMs, String phrase, String translationNote) {
            this.id = id;
            this.showTitle = showTitle != null ? showTitle.trim() : "";
            this.positionMs = Math.max(0L, positionMs);
            this.phrase = phrase != null ? phrase.trim() : "";
            this.translationNote = translationNote != null ? translationNote.trim() : "";
        }
    }

    /** Jumps back 3 seconds and toggles 0.75x slow listening mode (or restores normal speed). */
    public static boolean toggleSlowReplay(Activity activity) {
        if (activity == null) return false;
        if (!slowReplayActive) {
            int cur = NetflixSettings.getPersistentSpeedX100();
            savedNormalSpeedX100 = (cur >= 90 && cur <= 200) ? cur : 100;
            slowReplayActive = true;
            NetflixPlayerToolbox.seekRelativeSeconds(activity, -3);
            NetflixRuntime.applyLivePlaybackSpeed(0.75f);
            return true;
        } else {
            float restore = (savedNormalSpeedX100 >= 50 && savedNormalSpeedX100 <= 200)
                ? (savedNormalSpeedX100 / 100f) : 1.0f;
            slowReplayActive = false;
            NetflixRuntime.applyLivePlaybackSpeed(restore);
            return false;
        }
    }

    public static boolean isSlowReplayActive() {
        return slowReplayActive;
    }

    /** Computes a clean 6-second study A-B loop window centered around a saved dialogue timecode. */
    public static long[] computeStudyLoopWindow(long quotePositionMs) {
        long safePos = Math.max(0L, quotePositionMs);
        long start = Math.max(0L, safePos - 1_500L);
        long end = start + 6_000L;
        return new long[] { start, end };
    }

    /** Serializes a quote list into compact escaped line-delimited storage format. */
    public static String serializeQuotes(List<StudyQuote> quotes) {
        if (quotes == null || quotes.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        int limit = Math.min(quotes.size(), MAX_QUOTES);
        for (int i = 0; i < limit; i++) {
            StudyQuote q = quotes.get(i);
            if (q == null || q.phrase.isEmpty()) continue;
            if (sb.length() > 0) sb.append('\n');
            sb.append(q.id).append('|')
                .append(q.positionMs).append('|')
                .append(escapeField(q.showTitle)).append('|')
                .append(escapeField(q.phrase)).append('|')
                .append(escapeField(q.translationNote));
        }
        return sb.toString();
    }

    /** Parses stored quotes resiliently, ignoring any corrupt line without crashing. */
    public static List<StudyQuote> parseQuotes(String raw) {
        List<StudyQuote> out = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) return out;
        for (String line : raw.split("\n")) {
            if (line.trim().isEmpty()) continue;
            String[] parts = splitEscapedPipes(line);
            if (parts.length < 4) continue;
            try {
                long id = Long.parseLong(parts[0]);
                long pos = Long.parseLong(parts[1]);
                String show = unescapeField(parts[2]);
                String phrase = unescapeField(parts[3]);
                String note = parts.length >= 5 ? unescapeField(parts[4]) : "";
                if (!phrase.isEmpty()) {
                    out.add(new StudyQuote(id, show, pos, phrase, note));
                }
            } catch (NumberFormatException ignored) { }
        }
        return out;
    }

    /** Builds RFC-4180 compliant Anki / Quizlet UTF-8 CSV flashcard export. */
    public static String buildAnkiCsv(List<StudyQuote> quotes) {
        StringBuilder sb = new StringBuilder();
        sb.append("Front,Back,Show,Timestamp\n");
        if (quotes != null) {
            for (StudyQuote q : quotes) {
                if (q == null || q.phrase.isEmpty()) continue;
                sb.append(csvCell(q.phrase)).append(',')
                    .append(csvCell(q.translationNote)).append(',')
                    .append(csvCell(q.showTitle)).append(',')
                    .append(csvCell(NetflixPlayerToolbox.formatMs(q.positionMs))).append('\n');
            }
        }
        return sb.toString();
    }

    public static List<StudyQuote> loadAll(Context ctx) {
        SharedPreferences sp = prefs(ctx);
        if (sp == null) return new ArrayList<>();
        return parseQuotes(sp.getString(KEY_QUOTES_STORE, ""));
    }

    public static void saveQuote(Context ctx, String showTitle, long positionMs,
            String phrase, String translationNote) {
        if (phrase == null || phrase.trim().isEmpty()) return;
        List<StudyQuote> list = loadAll(ctx);
        list.add(0, new StudyQuote(System.currentTimeMillis(), showTitle, positionMs, phrase, translationNote));
        while (list.size() > MAX_QUOTES) {
            list.remove(list.size() - 1);
        }
        SharedPreferences sp = prefs(ctx);
        if (sp != null) {
            sp.edit().putString(KEY_QUOTES_STORE, serializeQuotes(list)).apply();
        }
    }

    /** Opens the Language Learning Quote Study Deck modal (from Player Toolbox or Hub). */
    public static void openStudyDeck(Activity activity, long activePosMs, boolean inPlayer) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = NetflixSettingsDialog.isViUi();
        AuroraTokens.BrandSpec brand = NetflixSettingsDialog.brandSpec(activity);
        List<StudyQuote> quotes = loadAll(activity);

        List<AuroraComponents.SheetAction> actions = new ArrayList<>();
        actions.add(AuroraComponents.SheetAction.of(
            vi ? "+ Lưu Câu Thoại Học Ngoại Ngữ" : "+ Save New Dialogue Quote",
            vi ? ("Mốc thời gian: " + NetflixPlayerToolbox.formatMs(activePosMs)
                    + " • Hỗ trợ nhập kèm nghĩa/ghi chú")
                : ("Timestamp: " + NetflixPlayerToolbox.formatMs(activePosMs)
                    + " • Format: Phrase | Meaning"),
            () -> promptAddQuote(activity, brand, activePosMs, vi)));

        if (!quotes.isEmpty()) {
            actions.add(AuroraComponents.SheetAction.of(
                vi ? ("Xuất Flashcard Anki (.csv) — " + quotes.size() + " câu")
                    : ("Export Anki Flashcards (.csv) — " + quotes.size() + " quotes"),
                vi ? "Chép hoặc chia sẻ chuẩn CSV vào AnkiDroid / Quizlet 100% offline"
                    : "Copy or share RFC-4180 CSV directly into AnkiDroid / Quizlet offline",
                () -> {
                    String csv = buildAnkiCsv(quotes);
                    try {
                        ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Netflix Anki CSV", csv));
                        Intent send = new Intent(Intent.ACTION_SEND);
                        send.setType("text/csv");
                        send.putExtra(Intent.EXTRA_SUBJECT, "Netflix Aurora Study Quotes (.csv)");
                        send.putExtra(Intent.EXTRA_TEXT, csv);
                        activity.startActivity(Intent.createChooser(send,
                            vi ? "Xuất Flashcard Anki" : "Export Anki CSV"));
                    } catch (Throwable ignored) {
                        Toast.makeText(activity,
                            vi ? "Đã chép bộ thẻ Anki CSV vào khay nhớ tạm!"
                                : "Copied Anki CSV deck to clipboard!",
                            Toast.LENGTH_LONG).show();
                    }
                }));
        }

        int shown = Math.min(quotes.size(), 15);
        for (int i = 0; i < shown; i++) {
            final StudyQuote q = quotes.get(i);
            String title = q.phrase;
            String sub = NetflixPlayerToolbox.formatMs(q.positionMs)
                + (q.showTitle.isEmpty() ? "" : (" \u2022 " + q.showTitle))
                + (q.translationNote.isEmpty() ? "" : (" \u2022 " + q.translationNote));
            actions.add(AuroraComponents.SheetAction.of(title, sub, () -> {
                if (inPlayer && q.positionMs > 0L) {
                    long[] win = computeStudyLoopWindow(q.positionMs);
                    NetflixPlayerToolbox.seekActivePlayerTo(win[0]);
                    Toast.makeText(activity,
                        vi ? ("Đã nhảy tới " + NetflixPlayerToolbox.formatMs(q.positionMs))
                            : ("Jumped to " + NetflixPlayerToolbox.formatMs(q.positionMs)),
                        Toast.LENGTH_SHORT).show();
                } else {
                    try {
                        ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("Quote",
                                q.phrase + (q.translationNote.isEmpty() ? "" : (" — " + q.translationNote))));
                            Toast.makeText(activity, vi ? "Đã chép câu thoại!" : "Copied quote!",
                                Toast.LENGTH_SHORT).show();
                        }
                    } catch (Throwable ignored) { }
                }
            }));
        }

        AuroraComponents.showGlassActionSheet(activity, brand,
            vi ? "Kho Câu Thoại Học Ngoại Ngữ" : "Language Learning Quote Lab",
            vi ? ("Đã lưu " + quotes.size() + " câu • Chạm để nhảy mốc/chép • Xuất Anki .csv 100% offline")
                : (quotes.size() + " saved quotes • Tap to jump/copy • Offline Anki .csv export"),
            actions, vi ? "Đóng" : "Close", null);
    }

    private static void promptAddQuote(Activity activity, AuroraTokens.BrandSpec brand,
            long activePosMs, boolean vi) {
        AuroraComponents.showGlassInputModal(activity, brand,
            vi ? "Lưu Câu Thoại Mới" : "Save Dialogue Quote",
            vi ? "Nhập theo mẫu: Câu thoại | Nghĩa tiếng Việt (dấu | để tách mặt trước/sau thẻ Anki)"
                : "Enter: Dialogue Phrase | Translation or Note (use | to split Anki Front/Back)",
            vi ? "Break a leg! | Chúc may mắn!" : "Break a leg! | Good luck!",
            "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE, 400,
            vi ? "Lưu Vào Kho" : "Save Quote",
            raw -> {
                if (raw == null || raw.trim().isEmpty()) return;
                String phrase = raw.trim();
                String note = "";
                int bar = phrase.indexOf('|');
                if (bar > 0) {
                    note = phrase.substring(bar + 1).trim();
                    phrase = phrase.substring(0, bar).trim();
                }
                saveQuote(activity, "", activePosMs, phrase, note);
                Toast.makeText(activity,
                    vi ? "Đã lưu câu thoại vào Kho Học Ngoại Ngữ!" : "Saved quote to Study Lab!",
                    Toast.LENGTH_SHORT).show();
            });
    }

    public static void resetForTests() {
        savedNormalSpeedX100 = 0;
        slowReplayActive = false;
    }

    private static SharedPreferences prefs(Context ctx) {
        Context c = ctx != null ? ctx : NetflixSettings.getAppContext();
        if (c == null) return null;
        Context app = c.getApplicationContext() != null ? c.getApplicationContext() : c;
        return app.getSharedPreferences(NetflixSettings.PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static String csvCell(String val) {
        String s = val != null ? val : "";
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    private static String escapeField(String s) {
        return (s != null ? s : "").replace("\\", "\\\\").replace("|", "\\p").replace("\n", "\\n").replace("\r", "");
    }

    private static String unescapeField(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char n = s.charAt(++i);
                if (n == 'p') sb.append('|');
                else if (n == 'n') sb.append('\n');
                else sb.append(n);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String[] splitEscapedPipes(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\\' && i + 1 < line.length()) {
                cur.append(c).append(line.charAt(++i));
            } else if (c == '|') {
                out.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
    }
}
