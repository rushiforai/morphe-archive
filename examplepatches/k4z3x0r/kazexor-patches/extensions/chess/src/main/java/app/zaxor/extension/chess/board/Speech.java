/*
 * Derived from PrathxmOp/Prathxm-Patches (GPL-3.0) and adapted for KazeXor Chess X0R.
 */
package app.zaxor.extension.chess.board;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;

import java.util.Locale;

import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.Utils;

/**
 * Speaks tapped square coordinates and played move notation using Android's built-in TextToSpeech.
 */
public final class Speech {
    private static final String SPEAK_COORDS = "speak_coordinates";
    private static final String SPEAK_NOTATION = "speak_notation";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Object TTS_LOCK = new Object();
    private static volatile TextToSpeech tts;
    private static volatile boolean ttsReady;
    private static volatile boolean ttsInitializing;
    private static volatile String lastPlacement;
    private static volatile String lastTurn;
    private static volatile Runnable pendingSquare;

    private static volatile boolean lastLocaleVi = false;

    private Speech() {}

    public static boolean enabled() {
        return Features.speakMovesPatched() && Features.isEnabled(Features.SPEAK_MOVES);
    }

    public static boolean rawSpeakCoordinates() {
        SharedPreferences p = Features.preferences();
        return p != null && p.getBoolean(SPEAK_COORDS, false);
    }

    public static boolean speakCoordinates() {
        return enabled() && rawSpeakCoordinates();
    }

    public static void setSpeakCoordinates(boolean on) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putBoolean(SPEAK_COORDS, on).apply();
        if (on) {
            Features.setEnabled(Features.SPEAK_MOVES, true);
            if (enabled()) ensureTts();
        }
    }

    public static boolean rawSpeakNotation() {
        SharedPreferences p = Features.preferences();
        return p != null && p.getBoolean(SPEAK_NOTATION, false);
    }

    public static boolean speakNotation() {
        return enabled() && rawSpeakNotation();
    }

    public static void setSpeakNotation(boolean on) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putBoolean(SPEAK_NOTATION, on).apply();
        if (!on) {
            lastPlacement = null;
            lastTurn = null;
        } else {
            Features.setEnabled(Features.SPEAK_MOVES, true);
            if (enabled()) ensureTts();
        }
    }

    /** Speaks the tapped square (a1 = 0 .. h8 = 63) when Speak Coordinates is enabled. */
    public static void speakSquare(int square) {
        if (!speakCoordinates() || square < 0 || square > 63) return;
        if (!speakNotation()) {
            speak(squareSpeech(square));
            return;
        }
        // When Speak Notation is also enabled, avoid speaking piece-selection/move taps.
        String placement = lastPlacement;
        if (placement != null) {
            char[] grid = parseGrid(placement);
            if (grid != null && grid[square] != 0) return;
        }
        cancelPendingSquare();
        Runnable task = () -> {
            pendingSquare = null;
            speak(squareSpeech(square));
        };
        pendingSquare = task;
        MAIN.postDelayed(task, 180L);
    }

    private static void cancelPendingSquare() {
        Runnable r = pendingSquare;
        if (r != null) {
            MAIN.removeCallbacks(r);
            pendingSquare = null;
        }
    }

    /** Detects the move between consecutive FENs and speaks its notation when Speak Notation is enabled. */
    public static void onFen(String fen) {
        if ((!speakNotation() && !speakCoordinates()) || fen == null) return;
        String[] fields = fen.split(" ");
        if (fields.length < 2) return;
        String placement = fields[0];
        String turn = fields[1];

        String prevPlacement = lastPlacement;
        String prevTurn = lastTurn;
        lastPlacement = placement;
        lastTurn = turn;

        if (!speakNotation() || prevPlacement == null || prevPlacement.equals(placement) || turn.equals(prevTurn)) {
            return;
        }
        cancelPendingSquare();
        String spoken = describeMove(prevPlacement, placement, "w".equals(prevTurn));
        if (spoken != null) speak(spoken);
    }

    private static void ensureTts() {
        synchronized (TTS_LOCK) {
            if (ttsReady || ttsInitializing) return;
            Context ctx = Utils.context();
            if (ctx == null) return;
            ttsInitializing = true;
            final TextToSpeech[] holder = new TextToSpeech[1];
            final boolean[] callbackRan = new boolean[1];
            final int[] syncStatus = new int[] { TextToSpeech.ERROR };
            try {
                TextToSpeech created = new TextToSpeech(ctx.getApplicationContext(), status -> {
                    synchronized (TTS_LOCK) {
                        callbackRan[0] = true;
                        syncStatus[0] = status;
                        if (holder[0] != null) {
                            finishTtsInitLocked(holder[0], status);
                        }
                    }
                });
                holder[0] = created;
                tts = created;
                if (callbackRan[0]) {
                    finishTtsInitLocked(created, syncStatus[0]);
                }
            } catch (Throwable ignored) {
                ttsInitializing = false;
                ttsReady = false;
            }
        }
    }

    private static void finishTtsInitLocked(TextToSpeech engine, int status) {
        ttsInitializing = false;
        if (status == TextToSpeech.SUCCESS && engine != null) {
            tts = engine;
            applyLocale(engine, app.zaxor.extension.chess.ChessI18n.isVietnamese());
            engine.setSpeechRate(1.08f);
            ttsReady = true;
        } else {
            ttsReady = false;
            if (engine != null) {
                try { engine.shutdown(); } catch (Throwable ignored) {}
            }
            if (tts == engine) tts = null;
        }
    }

    private static void applyLocale(TextToSpeech engine, boolean vi) {
        Locale target = vi ? new Locale("vi", "VN") : Locale.US;
        int res = engine.setLanguage(target);
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(vi ? Locale.US : Locale.getDefault());
        }
        lastLocaleVi = vi;
    }

    private static void speak(String text) {
        if (text == null || text.isEmpty() || !enabled()) return;
        ensureTts();
        synchronized (TTS_LOCK) {
            TextToSpeech engine = tts;
            if (!ttsReady || engine == null) return;
            try {
                boolean vi = app.zaxor.extension.chess.ChessI18n.isVietnamese();
                if (vi != lastLocaleVi) applyLocale(engine, vi);
                engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "morphe_tts");
            } catch (Throwable ignored) {}
        }
    }

    private static String squareSpeech(int sq) {
        char file = (char) ('a' + (sq % 8));
        char rank = (char) ('1' + (sq / 8));
        return file + " " + rank;
    }

    public static String describeMove(String prevFen, String currFen, boolean whiteMoved) {
        char[] prev = parseGrid(prevFen);
        char[] curr = parseGrid(currFen);
        if (prev == null || curr == null) return null;

        int changed = 0;
        int fromSq = -1;
        int toSq = -1;
        for (int sq = 0; sq < 64; sq++) {
            if (prev[sq] == curr[sq]) continue;
            changed++;
            if (changed > 4) return null; // Board reset or jump, not a single move.
            boolean wasMine = prev[sq] != 0 && (Character.isUpperCase(prev[sq]) == whiteMoved);
            boolean nowMine = curr[sq] != 0 && (Character.isUpperCase(curr[sq]) == whiteMoved);
            if (wasMine && curr[sq] == 0) {
                if (fromSq < 0 || Character.toUpperCase(prev[sq]) == 'K') fromSq = sq;
            } else if (nowMine && !wasMine) {
                if (toSq < 0 || Character.toUpperCase(curr[sq]) == 'K') toSq = sq;
            }
        }
        if (fromSq < 0 || toSq < 0) return null;

        char movedPiece = Character.toUpperCase(prev[fromSq]);
        if (changed == 4 && movedPiece == 'K') {
            int fileDiff = (toSq % 8) - (fromSq % 8);
            if (fileDiff == 2) return app.zaxor.extension.chess.ChessI18n.t("Nhập thành cánh vua", "Castles kingside");
            if (fileDiff == -2) return app.zaxor.extension.chess.ChessI18n.t("Nhập thành cánh hậu", "Castles queenside");
            return null;
        }
        if (changed != 2 && changed != 3) return null;

        boolean captured = prev[toSq] != 0 || changed == 3;
        String dest = squareSpeech(toSq);
        String takesWord = app.zaxor.extension.chess.ChessI18n.t(" ăn ", " takes ");
        if (movedPiece == 'P') {
            String base = captured ? ((char) ('a' + (fromSq % 8)) + takesWord + dest) : dest;
            char promo = Character.toUpperCase(curr[toSq]);
            if (promo != 'P') {
                return base + app.zaxor.extension.chess.ChessI18n.t(" phong ", " equals ") + pieceWord(promo);
            }
            return base;
        }
        return pieceWord(movedPiece) + (captured ? takesWord : " ") + dest;
    }

    private static String pieceWord(char upper) {
        boolean vi = app.zaxor.extension.chess.ChessI18n.isVietnamese();
        switch (upper) {
            case 'N': return vi ? "Mã" : "Knight";
            case 'B': return vi ? "Tượng" : "Bishop";
            case 'R': return vi ? "Xe" : "Rook";
            case 'Q': return vi ? "Hậu" : "Queen";
            case 'K': return vi ? "Vua" : "King";
            default: return "";
        }
    }

    /** Parses FEN placement into 64 squares (a1 = 0 .. h8 = 63). */
    private static char[] parseGrid(String placement) {
        if (placement == null) return null;
        String[] ranks = placement.split("/");
        if (ranks.length != 8) return null;
        char[] grid = new char[64];
        for (int r = 0; r < 8; r++) {
            int rankIdx = 7 - r;
            int fileIdx = 0;
            String row = ranks[r];
            for (int i = 0; i < row.length(); i++) {
                char c = row.charAt(i);
                if (c >= '1' && c <= '8') {
                    fileIdx += (c - '0');
                } else if (fileIdx < 8) {
                    grid[rankIdx * 8 + fileIdx] = c;
                    fileIdx++;
                }
            }
            if (fileIdx != 8) return null;
        }
        return grid;
    }
}
