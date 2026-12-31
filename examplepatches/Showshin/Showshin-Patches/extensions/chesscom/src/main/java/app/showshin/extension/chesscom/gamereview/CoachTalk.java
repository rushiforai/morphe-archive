package app.showshin.extension.chesscom.gamereview;

import android.util.Log;

import java.lang.reflect.Constructor;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import app.showshin.extension.chesscom.settings.Strings;

/**
 * 100% offline tactical commentary generator for Game Review (< 1 ms for an 80-ply game):
 * concrete explanations across 24 motifs in 10 languages with all 13 native coach expressions.
 */
final class CoachTalk {
    private static final String TAG = "CoachTalk";

    // All 13 verified lowercase triggerName values from com.chess.coach.AnimatedCoachExpression.
    static final String EMO_IDLE = "idle", EMO_GREETING = "greeting", EMO_HAPPY = "happy",
        EMO_IMPRESSED = "impressed", EMO_SURPRISED = "surprised", EMO_THINKING = "thinking",
        EMO_UNSURE = "unsure", EMO_BORED = "bored", EMO_CONCERNED = "concerned",
        EMO_DISAPPOINTED = "disappointed", EMO_ANGRY = "angry", EMO_SHOCKED = "shocked", EMO_SAD = "sad";

    /** Detected concrete tactical / meme motif for a move. */
    enum Motif {
        NONE,
        MISS_MATE,
        ALLOW_MATE,
        BOTEZ_GAMBIT,
        HANG_PIECE,
        ALLOW_FORK,
        MISSED_FREE_PIECE,
        MISSED_CCA,
        DANGER_LEVELS,
        BRILLIANT_SAC,
        GREAT_ONLY,
        TRICKY_TRAP,
        HOPE_CHESS,
        DOUBLE_BLUNDER,
        EN_PASSANT,
        UNDERPROMOTION,
        PROMOTE_QUEEN,
        BONGCLOUD,
        NELSON_QUEEN,
        NEVER_F_PAWN,
        LATE_CASTLE,
        CHECKMATE,
        STALEMATE_THROW,
        BOOK,
        RECAPTURE,
        CHECK
    }

    /** Output for a single ply: text, lowercase emotion trigger, and optional board arrow/square. */
    static final class Comment {
        final String text;
        final String emotion;
        final List<String> arrows;
        final List<String> squares;
        final Motif motif;

        Comment(String text, String emotion, List<String> arrows, List<String> squares, Motif motif) {
            this.text = text;
            this.emotion = emotion;
            this.arrows = arrows;
            this.squares = squares;
            this.motif = motif;
        }
    }

    /** Whole-game generated commentary ready to attach to AnalyzedGameData. */
    static final class GameScript {
        final Comment start;
        final Comment[] plies;
        final String summary;
        final String summaryEmotion;

        GameScript(Comment start, Comment[] plies, String summary, String summaryEmotion) {
            this.start = start;
            this.plies = plies;
            this.summary = summary;
            this.summaryEmotion = summaryEmotion;
        }
    }

    /** Cached SpeechSentence(String, int, List, List, List) constructor (resolved once). */
    private static volatile Constructor<?> speechCtor;
    private static volatile boolean speechCtorLookedUp;

    private CoachTalk() {}

    /** Extracts true=White, false=Black, null=unknown from UserSide enum or config. */
    static Boolean resolveUserWhite(Object side, Object config) {
        Boolean parsed = parseSide(side);
        if (parsed != null) return parsed;
        if (config != null) {
            try {
                Object v = config.getClass().getMethod("getUserSide").invoke(config);
                parsed = parseSide(v);
                if (parsed != null) return parsed;
            } catch (Throwable ignored) {}
            try {
                java.lang.reflect.Field f = config.getClass().getDeclaredField("userSide");
                f.setAccessible(true);
                parsed = parseSide(f.get(config));
                if (parsed != null) return parsed;
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private static Boolean parseSide(Object side) {
        if (side == null) return null;
        String s = side.toString().toUpperCase(Locale.ROOT);
        if (s.contains("WHITE")) return Boolean.TRUE;
        if (s.contains("BLACK")) return Boolean.FALSE;
        return null;
    }

    /** Generates full 10-language tactical commentary in a single O(N) pass. */
    static GameScript generate(ReviewData data, String[] marks, String[] fens, char[][] boards,
                               char[] captures, String[] playedLans, String openingName,
                               Boolean userWhite) {
        if (data == null || data.plies == null || marks == null) return null;

        int n = Math.min(data.plies.length, marks.length);
        Comment[] out = new Comment[n];
        int gameSeed = gameHash(playedLans, n);
        char[] scratch = new char[64];

        boolean prevBlunder = false;
        int userBlunders = 0;
        int userBrilliants = 0;
        int queenBlunderMove = 0;
        int collapseMove = 0;
        boolean userHadBigLead = false;
        boolean userWasLosingBadly = false;
        boolean openingCommented = false;

        boolean drawResult = "1/2-1/2".equals(data.result);
        boolean whiteWon = "1-0".equals(data.result);
        boolean blackWon = "0-1".equals(data.result);

        for (int i = 0; i < n; i++) {
            ReviewData.Ply ply = data.plies[i];
            String mark = marks[i] != null ? marks[i] : LichessMath.GOOD;
            boolean moverWhite = fens != null && i < fens.length && fens[i] != null
                ? fens[i].indexOf(" b ") < 0 : (i % 2 == 0);
            boolean isUserMove = userWhite == null || userWhite.booleanValue() == moverWhite;

            char[] bBefore = boards != null && i < boards.length ? boards[i] : null;
            char[] bAfter = boards != null && i + 1 < boards.length ? boards[i + 1] : null;
            String played = playedLans != null && i < playedLans.length ? playedLans[i] : null;
            char cap = captures != null && i < captures.length ? captures[i] : '.';
            String prevPlayed = i > 0 && playedLans != null ? playedLans[i - 1] : null;
            boolean prevCap = i > 0 && captures != null && captures[i - 1] != '.';

            float userEvalBefore = moverWhite ? ply.scoreBefore : -ply.scoreBefore;
            float userEvalAfter = moverWhite ? ply.scoreAfter : -ply.scoreAfter;
            if (isUserMove) {
                if (userEvalBefore >= 5.0f) userHadBigLead = true;
                if (userEvalBefore <= -4.0f) userWasLosingBadly = true;
                if (userEvalBefore >= 5.0f && userEvalAfter <= 0.5f && collapseMove == 0) {
                    collapseMove = (i / 2) + 1;
                }
            }

            MotifHit hit = detectMotif(ply, mark, i, n, moverWhite, bBefore, bAfter, played, cap,
                prevPlayed, prevCap, prevBlunder, drawResult, userHadBigLead, scratch);

            if (isUserMove) {
                if (LichessMath.BLUNDER.equals(mark)) userBlunders++;
                if ("brilliant".equals(mark)) userBrilliants++;
                if (hit.motif == Motif.BOTEZ_GAMBIT && queenBlunderMove == 0) queenBlunderMove = (i / 2) + 1;
            }

            int moveNum = (i / 2) + 1;
            String moveSan = toSan(bBefore, bAfter, played, cap, moverWhite);
            String bestSan = toSan(bBefore, null, ply.bestMove, '.', moverWhite);
            String replyUci = !ply.lineAfter.isEmpty() ? ply.lineAfter.get(0) : null;
            String replySan = toSan(bAfter, null, replyUci, '.', !moverWhite);

            boolean showOpeningLore = !openingCommented && hit.motif == Motif.BOOK && openingName != null && i >= 1;
            if (showOpeningLore) openingCommented = true;

            out[i] = buildTacticalComment(hit, mark, moveSan, bestSan, replySan,
                moveNum, openingName, showOpeningLore, ply.bestMove);
            prevBlunder = LichessMath.BLUNDER.equals(mark);
        }

        Comment start = new Comment(
            Strings.t(pick(TACTICAL_OPENING_GREETING, gameSeed)),
            EMO_GREETING,
            Collections.emptyList(),
            Collections.emptyList(),
            Motif.NONE
        );

        float userAcc = userWhite == null
            ? Math.max(data.whiteAccuracy, data.blackAccuracy)
            : (userWhite ? data.whiteAccuracy : data.blackAccuracy);
        boolean userWon = userWhite != null && ((userWhite && whiteWon) || (!userWhite && blackWon));
        boolean userLost = userWhite != null && ((userWhite && blackWon) || (!userWhite && whiteWon));

        SummaryResult sum = buildSummary(userAcc, userWon, userLost, drawResult,
            userBlunders, userBrilliants, queenBlunderMove, collapseMove, userHadBigLead, userWasLosingBadly);

        return new GameScript(start, out, sum.text, sum.emotion);
    }

    static final class MotifHit {
        final Motif motif;
        final char piece;
        final String square;
        final int number;
        final String arrow;

        MotifHit(Motif motif, char piece, String square, int number, String arrow) {
            this.motif = motif;
            this.piece = piece;
            this.square = square;
            this.number = number;
            this.arrow = arrow;
        }
    }

    private static final MotifHit NONE_HIT = new MotifHit(Motif.NONE, '.', null, 0, null);

    /** Fast, short-circuited motif detector reusing {@code scratch} (char[64]). */
    static MotifHit detectMotif(ReviewData.Ply ply, String mark, int plyIndex, int totalPlies,
                                boolean moverWhite, char[] bBefore, char[] bAfter, String played,
                                char cap, String prevPlayed, boolean prevCap, boolean prevBlunder,
                                boolean drawResult, boolean hadBigLead, char[] scratch) {
        int moveNum = (plyIndex / 2) + 1;
        boolean lastPly = plyIndex == totalPlies - 1;

        // M23 / M24: Terminal move (checkmate or stalemate throw).
        if (lastPly) {
            if (bAfter != null && BoardUtil.givesCheck(bAfter, moverWhite)
                && Math.abs(ply.scoreAfter) >= LichessMath.MATE_THRESHOLD) {
                return new MotifHit(Motif.CHECKMATE, '.', null, 0, null);
            }
            if (drawResult && hadBigLead) {
                return new MotifHit(Motif.STALEMATE_THROW, '.', null, 0, null);
            }
        }

        // M1: Missed forced mate.
        if (LichessMath.MISS.equals(mark)) {
            int mateN = Math.abs(ply.mateBefore);
            if (mateN > 0) return new MotifHit(Motif.MISS_MATE, '.', null, mateN, ply.bestMove);
        }

        // M10 / M11: Brilliant sacrifice (short-circuit: only on brilliant).
        if ("brilliant".equals(mark)) {
            char sacPiece = offeredPiece(bBefore, bAfter, moverWhite, played);
            String sq = played != null && played.length() >= 4 ? played.substring(2, 4) : null;
            return new MotifHit(Motif.BRILLIANT_SAC, sacPiece == '.' ? 'n' : sacPiece, sq, 0, played);
        }

        // M13: Tricky (!?) trap vs Hope Chess.
        if ("tricky".equals(mark)) {
            boolean hope = LichessMath.INACCURACY.equals(ply.judgment);
            return new MotifHit(hope ? Motif.HOPE_CHESS : Motif.TRICKY_TRAP, '.', null, 0,
                hope ? ply.bestMove : played);
        }

        // Blunder / Miss / Mistake / Inaccuracy detectors (short-circuit: only for errors).
        boolean isBlunder = LichessMath.BLUNDER.equals(mark);
        boolean isMiss = LichessMath.MISS.equals(mark);
        boolean isMistake = LichessMath.MISTAKE.equals(mark);
        boolean isInacc = LichessMath.INACCURACY.equals(mark);
        if (isBlunder || isMiss || isMistake || isInacc) {
            // M2: Walked into opponent forced mate.
            if (isBlunder && ply.mateAfter != 0 && ((moverWhite && ply.mateAfter < 0) || (!moverWhite && ply.mateAfter > 0))) {
                return new MotifHit(Motif.ALLOW_MATE, '.', null, Math.abs(ply.mateAfter), ply.bestMove);
            }

            // M14: Back-to-back double blunder.
            if (isBlunder && prevBlunder) {
                return new MotifHit(Motif.DOUBLE_BLUNDER, '.', null, moveNum, ply.bestMove);
            }

            // M3 / M4 / M5 / M6: Inspect opponent's immediate reply in lineAfter.
            String reply = !ply.lineAfter.isEmpty() ? ply.lineAfter.get(0) : null;
            if (bAfter != null && reply != null && reply.length() >= 4) {
                int rTo = BoardUtil.square(reply, 2);
                char target = rTo >= 0 ? bAfter[rTo] : '.';
                if (target != '.' && Character.isUpperCase(target) == moverWhite
                    && BoardUtil.pieceValue(target) >= 3 && BoardUtil.see(bAfter, rTo, !moverWhite) >= 2) {
                    String sq = BoardUtil.squareName(rTo);
                    if (Character.toLowerCase(target) == 'q') {
                        return new MotifHit(Motif.BOTEZ_GAMBIT, target, sq, moveNum, reply);
                    }
                    return new MotifHit(Motif.HANG_PIECE, target, sq, moveNum, reply);
                }
                // M6: Opponent reply forks >= 2 non-pawn targets.
                System.arraycopy(bAfter, 0, scratch, 0, 64);
                BoardUtil.apply(scratch, reply);
                if (BoardUtil.countNewForkTargets(bAfter, scratch, !moverWhite, reply) >= 2) {
                    String sq = reply.substring(2, 4);
                    return new MotifHit(Motif.ALLOW_FORK, '.', sq, 0, reply);
                }
            }

            // M7 / M8: Missed free capture or check/fork with bestMove.
            if (bBefore != null && ply.bestMove != null && ply.bestMove.length() >= 4) {
                int bTo = BoardUtil.square(ply.bestMove, 2);
                char victim = bTo >= 0 ? bBefore[bTo] : '.';
                if (victim != '.' && Character.isUpperCase(victim) != moverWhite
                    && BoardUtil.pieceValue(victim) >= 3 && BoardUtil.see(bBefore, bTo, moverWhite) >= 2) {
                    return new MotifHit(Motif.MISSED_FREE_PIECE, victim, BoardUtil.squareName(bTo), 0, ply.bestMove);
                }
                if (isMistake || isBlunder || isMiss) {
                    System.arraycopy(bBefore, 0, scratch, 0, 64);
                    BoardUtil.apply(scratch, ply.bestMove);
                    if (BoardUtil.givesCheck(scratch, moverWhite)
                        || BoardUtil.countNewForkTargets(bBefore, scratch, moverWhite, ply.bestMove) >= 2) {
                        return new MotifHit(Motif.MISSED_CCA, '.', null, 0, ply.bestMove);
                    }
                }
            }

            // Early opening mistakes (M18 Bongcloud, M19 Nelson, M20 f3/f6) when flagged as errors.
            MotifHit early = detectEarlyOpeningQuirk(plyIndex, moverWhite, bBefore, played, false);
            if (early != null) return early;

            return new MotifHit(Motif.NONE, '.', null, 0, ply.bestMove);
        }

        // M15 / M16 / M17: Special pawn moves (en passant, underpromotion, queen promotion).
        if (bBefore != null && played != null && played.length() >= 4) {
            int from = BoardUtil.square(played, 0);
            int to = BoardUtil.square(played, 2);
            char mover = from >= 0 ? bBefore[from] : '.';
            if (Character.toLowerCase(mover) == 'p') {
                if (played.length() >= 5) {
                    char promo = Character.toLowerCase(played.charAt(4));
                    if (promo == 'n' || promo == 'b' || promo == 'r') {
                        return new MotifHit(Motif.UNDERPROMOTION, promo, BoardUtil.squareName(to), 0, null);
                    }
                    if (promo == 'q') {
                        return new MotifHit(Motif.PROMOTE_QUEEN, 'q', BoardUtil.squareName(to), 0, null);
                    }
                }
                if (from >= 0 && to >= 0 && (from % 8) != (to % 8) && bBefore[to] == '.') {
                    return new MotifHit(Motif.EN_PASSANT, 'p', BoardUtil.squareName(to), 0, null);
                }
            }
        }

        // M18 / M19 / M20: Early quirks (first 6 moves) even if not errors.
        if (plyIndex < 12) {
            MotifHit early = detectEarlyOpeningQuirk(plyIndex, moverWhite, bBefore, played, LichessMath.BOOK.equals(mark));
            if (early != null) return early;
        }

        // M12: Great only-move.
        if ("greatFind".equals(mark)) {
            // M9: Danger Levels — counterattacking a bigger piece while our own piece was en prise.
            if (isDangerLevels(bBefore, bAfter, moverWhite, played)) {
                return new MotifHit(Motif.DANGER_LEVELS, '.', null, 0, played);
            }
            return new MotifHit(Motif.GREAT_ONLY, '.', null, 0, null);
        }

        // M9: Danger Levels on Best move.
        if (LichessMath.BEST.equals(mark) && isDangerLevels(bBefore, bAfter, moverWhite, played)) {
            return new MotifHit(Motif.DANGER_LEVELS, '.', null, 0, played);
        }

        // M22: Very late castling (after move 12).
        if (plyIndex >= 24 && isCastling(bBefore, played)) {
            return new MotifHit(Motif.LATE_CASTLE, 'k', null, moveNum, null);
        }

        if (LichessMath.BOOK.equals(mark)) return new MotifHit(Motif.BOOK, '.', null, 0, null);
        if (BoardUtil.isRecapture(prevPlayed, prevCap, played)) return new MotifHit(Motif.RECAPTURE, '.', null, 0, null);
        if (bAfter != null && BoardUtil.givesCheck(bAfter, moverWhite)) return new MotifHit(Motif.CHECK, '.', null, 0, null);
        return NONE_HIT;
    }

    private static MotifHit detectEarlyOpeningQuirk(int plyIndex, boolean moverWhite,
                                                    char[] bBefore, String played, boolean isBook) {
        if (bBefore == null || played == null || played.length() < 4) return null;
        int from = BoardUtil.square(played, 0);
        if (from < 0) return null;
        char piece = Character.toLowerCase(bBefore[from]);
        int moveNum = (plyIndex / 2) + 1;
        // M18: Bongcloud (king moves in first 3 moves without castling).
        if (plyIndex < 6 && piece == 'k' && !isCastling(bBefore, played)) {
            return new MotifHit(Motif.BONGCLOUD, 'k', null, moveNum, null);
        }
        // M19: Early Wayward Queen (Nelson) on h5/f3/h4/f6 in first 3 moves.
        if (plyIndex < 6 && piece == 'q') {
            String dst = played.substring(2, 4);
            if ("h5".equals(dst) || "f3".equals(dst) || "h4".equals(dst) || "f6".equals(dst)) {
                return new MotifHit(Motif.NELSON_QUEEN, 'q', dst, moveNum, null);
            }
        }
        // M20: Never play f3 / f6 in first 5 moves (non-book).
        if (!isBook && plyIndex < 10 && piece == 'p'
            && ((moverWhite && "f2f3".equals(played)) || (!moverWhite && "f7f6".equals(played)))) {
            return new MotifHit(Motif.NEVER_F_PAWN, 'p', played.substring(2, 4), moveNum, null);
        }
        return null;
    }

    /** True when one of our pieces was attacked (SEE >= 2) and instead of retreating we attack a bigger enemy piece. */
    private static boolean isDangerLevels(char[] bBefore, char[] bAfter, boolean moverWhite, String played) {
        if (bBefore == null || bAfter == null || played == null || played.length() < 4) return false;
        int from = BoardUtil.square(played, 0);
        int to = BoardUtil.square(played, 2);
        if (from < 0 || to < 0) return false;
        // Find a friendly piece (other than the moved one) that was en prise before and stays en prise.
        int threatenedVal = 0;
        for (int s = 0; s < 64; s++) {
            if (s == from) continue;
            char p = bBefore[s];
            if (p == '.' || Character.isUpperCase(p) != moverWhite) continue;
            int val = BoardUtil.pieceValue(p);
            if (val >= 3 && bAfter[s] == p && BoardUtil.see(bBefore, s, !moverWhite) >= 2) {
                if (val > threatenedVal) threatenedVal = val;
            }
        }
        if (threatenedVal == 0) return false;
        // Check if the moved piece now newly attacks an enemy piece strictly more valuable than threatenedVal.
        for (int s = 0; s < 64; s++) {
            char p = bAfter[s];
            if (p == '.' || Character.isUpperCase(p) == moverWhite) continue;
            int val = BoardUtil.pieceValue(p);
            if (val > threatenedVal && BoardUtil.attacks(bAfter, to, s) && !BoardUtil.attacked(bBefore, s, moverWhite)) {
                return true;
            }
        }
        return false;
    }

    private static char offeredPiece(char[] bBefore, char[] bAfter, boolean moverWhite, String played) {
        if (bBefore == null || bAfter == null || played == null || played.length() < 4) return '.';
        int to = BoardUtil.square(played, 2);
        if (to >= 0 && bAfter[to] != '.' && BoardUtil.see(bAfter, to, !moverWhite) >= 2) {
            return bAfter[to];
        }
        for (int s = 0; s < 64; s++) {
            char p = bAfter[s];
            if (p == '.' || Character.isUpperCase(p) != moverWhite) continue;
            if (BoardUtil.pieceValue(p) >= 3 && BoardUtil.see(bAfter, s, !moverWhite) >= 2) return p;
        }
        return to >= 0 ? bAfter[to] : '.';
    }

    private static boolean isCastling(char[] bBefore, String uci) {
        if (bBefore == null || uci == null || uci.length() < 4) return false;
        int from = BoardUtil.square(uci, 0);
        int to = BoardUtil.square(uci, 2);
        return from >= 0 && to >= 0 && Character.toLowerCase(bBefore[from]) == 'k'
            && Math.abs((from % 8) - (to % 8)) >= 2;
    }

    // --- 10-Language Tactical Coach Builder ---

    private static Comment buildTacticalComment(MotifHit hit, String mark, String moveSan, String bestSan,
                                                String replySan, int moveNum, String openingName,
                                                boolean showOpeningLore, String bestUci) {
        String piece = pieceName(hit.piece);
        String tpl;
        String emo;
        String arrow = hit.arrow;
        String sq = hit.square;
        int num = moveNum;

        switch (hit.motif) {
            case CHECKMATE: tpl = "{move} delivers checkmate."; emo = EMO_IMPRESSED; break;
            case STALEMATE_THROW: tpl = "A winning advantage slipped into a draw."; emo = EMO_SAD; break;
            case MISS_MATE: tpl = "There was a forced mate in {n} starting with {best}."; emo = EMO_SURPRISED; num = hit.number; break;
            case ALLOW_MATE: tpl = "{move} allows forced mate in {n}. {best} defended."; emo = EMO_SHOCKED; num = hit.number; break;
            case BOTEZ_GAMBIT: tpl = "{move} leaves the queen undefended on {sq}. {best} kept her safe."; emo = EMO_SHOCKED; break;
            case HANG_PIECE: tpl = "{move} leaves the {piece} on {sq} undefended. {best} was safer."; emo = LichessMath.BLUNDER.equals(mark) ? EMO_ANGRY : EMO_CONCERNED; break;
            case ALLOW_FORK: tpl = "After {move}, {reply} creates a fork on {sq}."; emo = LichessMath.BLUNDER.equals(mark) ? EMO_SHOCKED : EMO_CONCERNED; break;
            case MISSED_FREE_PIECE: tpl = "{best} won a free {piece} on {sq}."; emo = EMO_DISAPPOINTED; break;
            case MISSED_CCA: tpl = "{best} created a stronger forcing threat."; emo = EMO_THINKING; break;
            case BRILLIANT_SAC:
                tpl = "Brilliant {piece} sacrifice with {move}! Taking it backfires."; emo = EMO_IMPRESSED; break;
            case DANGER_LEVELS: tpl = "Sharp counterattack! {move} creates a bigger threat than retreating."; emo = EMO_IMPRESSED; break;
            case GREAT_ONLY: tpl = "{move} is the only move that keeps the position together."; emo = EMO_IMPRESSED; break;
            case TRICKY_TRAP: tpl = "A tricky trap with {move} — greedy replies run into tactics."; emo = EMO_HAPPY; break;
            case HOPE_CHESS: tpl = "{move} sets a trap, though {best} was more solid."; emo = EMO_UNSURE; break;
            case DOUBLE_BLUNDER: tpl = "Both sides missed tactics here — {best} was decisive."; emo = EMO_SHOCKED; break;
            case EN_PASSANT: tpl = "{move} — clean en passant capture."; emo = EMO_SURPRISED; break;
            case UNDERPROMOTION: tpl = "Smart underpromotion to a {piece} with {move}."; emo = EMO_IMPRESSED; break;
            case PROMOTE_QUEEN: tpl = "{move} promotes a new queen."; emo = EMO_HAPPY; break;
            case BONGCLOUD: tpl = "Moving the king early with {move} forfeits castling rights."; emo = EMO_SURPRISED; break;
            case NELSON_QUEEN: tpl = "Developing the queen early with {move} risks losing tempo."; emo = EMO_CONCERNED; break;
            case NEVER_F_PAWN: tpl = "Pushing {move} early weakens the king's diagonal."; emo = EMO_CONCERNED; break;
            case LATE_CASTLE: tpl = "{move} finally gets the king out of the center."; emo = EMO_HAPPY; break;
            case BOOK:
                tpl = (showOpeningLore && openingName != null) ? "Book move in the {opening}." : "{move} is a standard opening move.";
                emo = EMO_IDLE; break;
            case RECAPTURE: tpl = "Natural recapture with {move}."; emo = EMO_HAPPY; break;
            case CHECK: tpl = "{move} keeps the initiative with check."; emo = EMO_HAPPY; break;
            default:
                if (LichessMath.BLUNDER.equals(mark)) { tpl = "{move} gives away a big advantage. {best} was much stronger."; emo = EMO_SHOCKED; arrow = bestUci; }
                else if (LichessMath.MISS.equals(mark)) { tpl = "{move} gives away a big advantage. {best} was much stronger."; emo = EMO_DISAPPOINTED; arrow = bestUci; }
                else if (LichessMath.MISTAKE.equals(mark)) { tpl = "{move} loses ground. {best} kept control."; emo = EMO_CONCERNED; arrow = bestUci; }
                else if (LichessMath.INACCURACY.equals(mark)) { tpl = "Playable, but {best} kept more pressure."; emo = EMO_THINKING; arrow = bestUci; }
                else if (LichessMath.BEST.equals(mark)) { tpl = "{move} matches the engine's top choice."; emo = EMO_HAPPY; }
                else if (LichessMath.EXCELLENT.equals(mark)) { tpl = "Strong move with {move}."; emo = EMO_HAPPY; }
                else { tpl = "Solid move with {move}."; emo = EMO_IDLE; }
                break;
        }
        return comment(fmt(Strings.t(tpl), moveSan, bestSan, replySan, piece, sq, num, openingName), emo, arrow, sq, hit.motif);
    }

    private static final class SummaryResult {
        final String text, emotion;
        SummaryResult(String text, String emotion) { this.text = text; this.emotion = emotion; }
    }

    private static SummaryResult buildSummary(float userAcc, boolean userWon, boolean userLost,
                                              boolean draw, int blunders, int brilliants, int queenBlunderMove,
                                              int collapseMove, boolean hadBigLead, boolean wasLosingBadly) {
        if (userAcc >= 92f && blunders == 0)
            return new SummaryResult(Strings.t("Very accurate game with minimal mistakes."), EMO_IMPRESSED);
        if (userWon && brilliants > 0)
            return new SummaryResult(Strings.t("Great win featuring a brilliant sacrifice."), EMO_IMPRESSED);
        if (userWon && wasLosingBadly)
            return new SummaryResult(Strings.t("Impressive comeback from a difficult position."), EMO_SURPRISED);
        if (userWon && blunders >= 2)
            return new SummaryResult(Strings.t("You won, though a few tactical slips gave chances away."), EMO_CONCERNED);
        if (userLost && queenBlunderMove > 0)
            return new SummaryResult(fmt(Strings.t("The game turned on move {n} when the queen was left undefended."), null, null, null, null, null, queenBlunderMove, null), EMO_SAD);
        if ((draw || userLost) && hadBigLead && collapseMove > 0)
            return new SummaryResult(fmt(Strings.t("You had a winning position before things turned on move {n}."), null, null, null, null, null, collapseMove, null), EMO_SAD);
        if (blunders >= 3)
            return new SummaryResult(Strings.t("Sharp game with several tactical turning points to review."), EMO_SHOCKED);
        if (draw)
            return new SummaryResult(Strings.t("A balanced game that ended in a draw."), EMO_BORED);
        return new SummaryResult(Strings.t("Competitive game — step through the key moments below."), EMO_HAPPY);
    }

    private static Comment comment(String text, String emo, String arrow, String square, Motif motif) {
        List<String> arrows = arrow != null && arrow.length() >= 4
            ? Collections.singletonList(arrow.substring(0, 4)) : Collections.emptyList();
        List<String> squares = square != null && square.length() == 2
            ? Collections.singletonList(square) : Collections.emptyList();
        return new Comment(text, emo, arrows, squares, motif);
    }

    /** Builds a single-element List<SpeechSentence> for PlayedMove/SuggestedMove via cached reflection. */
    static List<Object> toSpeechList(Comment c) {
        if (c == null || c.text == null || c.text.isEmpty()) return Collections.emptyList();
        Constructor<?> ctor = speechSentenceCtor();
        if (ctor == null) return Collections.emptyList();
        try {
            Object sentence = ctor.newInstance(
                null,
                0,
                Collections.singletonList(c.text),
                c.arrows,
                c.squares
            );
            return Collections.singletonList(sentence);
        } catch (Throwable t) {
            Log.w(TAG, "Could not build SpeechSentence", t);
            return Collections.emptyList();
        }
    }

    /** Builds the short "best move" suggestion bubble for SuggestedMove. */
    static List<Object> bestMoveSpeech(String bestSan, String bestUci) {
        if (bestSan == null || bestSan.isEmpty()) return Collections.emptyList();
        String text = fmt(Strings.t("{best} was the best move here."), null, bestSan, null, null, null, 0, null);
        List<String> arrows = bestUci != null && bestUci.length() >= 4
            ? Collections.singletonList(bestUci.substring(0, 4)) : Collections.emptyList();
        return toSpeechList(new Comment(text, EMO_THINKING, arrows, Collections.emptyList(), Motif.NONE));
    }

    private static Constructor<?> speechSentenceCtor() {
        if (speechCtorLookedUp) return speechCtor;
        speechCtorLookedUp = true;
        for (String name : new String[]{
            "com.chess.compengine.entities.SpeechSentence",
            "com.chess.gamereview.repository.SpeechSentence",
        }) {
            Class<?> cls = AppTypes.load(name);
            if (cls == null) continue;
            for (Constructor<?> k : cls.getConstructors()) {
                Class<?>[] p = k.getParameterTypes();
                if (p.length == 5 && p[0] == String.class && p[1] == int.class
                    && p[2] == List.class && p[3] == List.class && p[4] == List.class) {
                    speechCtor = k;
                    return k;
                }
            }
        }
        Log.w(TAG, "SpeechSentence constructor not found; falling back to Classic");
        return null;
    }

    /** Fast UCI -> readable SAN (e.g. g1f3 -> Nf3, e1g1 -> O-O, d4e5 -> dxe5, e7e8q -> e8=Q). */
    static String toSan(char[] bBefore, char[] bAfter, String uci, char cap, boolean moverWhite) {
        if (uci == null || uci.length() < 4) return "";
        if (bBefore == null) return uci;
        int from = BoardUtil.square(uci, 0);
        int to = BoardUtil.square(uci, 2);
        if (from < 0 || to < 0) return uci;
        char p = bBefore[from];
        if (p == '.') return uci;
        char lo = Character.toLowerCase(p);
        String dst = uci.substring(2, 4);
        StringBuilder sb = new StringBuilder(8);
        if (lo == 'k' && Math.abs((from % 8) - (to % 8)) >= 2) {
            sb.append((to % 8) > (from % 8) ? "O-O" : "O-O-O");
        } else {
            boolean isCapture = cap != '.' || bBefore[to] != '.' || (lo == 'p' && (from % 8) != (to % 8));
            if (lo == 'p') {
                if (isCapture) sb.append(uci.charAt(0)).append('x');
                sb.append(dst);
                if (uci.length() >= 5) sb.append('=').append(Character.toUpperCase(uci.charAt(4)));
            } else {
                sb.append(Character.toUpperCase(lo));
                if (isCapture) sb.append('x');
                sb.append(dst);
            }
        }
        if (bAfter != null && BoardUtil.givesCheck(bAfter, moverWhite)) sb.append('+');
        return sb.toString();
    }

    private static int gameHash(String[] playedLans, int n) {
        int h = 0x811C9DC5;
        int limit = Math.min(n, 20);
        for (int i = 0; i < limit; i++) {
            String m = playedLans != null ? playedLans[i] : null;
            if (m != null) h = (h ^ m.hashCode()) * 0x01000193;
        }
        return h;
    }

    private static final String[] TACTICAL_OPENING_GREETING = {
        "Let's walk through the key moments of this game.",
        "Ready to review? Let's spot what turned the game.",
    };

    private static String pieceName(char piece) {
        String en;
        switch (Character.toLowerCase(piece)) {
            case 'q': en = "queen"; break;
            case 'r': en = "rook"; break;
            case 'b': en = "bishop"; break;
            case 'n': en = "knight"; break;
            case 'k': en = "king"; break;
            default: en = "pawn"; break;
        }
        return Strings.t(en);
    }

    private static String pick(String[] pool, int seed) {
        return (pool == null || pool.length == 0) ? "" : pool[(seed & 0x7FFFFFFF) % pool.length];
    }

    private static String fmt(String tpl, String move, String best, String reply,
                              String piece, String sq, int n, String opening) {
        if (tpl == null || tpl.indexOf('{') < 0) return tpl == null ? "" : tpl;
        String s = tpl;
        if (move != null) s = s.replace("{move}", move);
        if (best != null) s = s.replace("{best}", best);
        if (reply != null) s = s.replace("{reply}", reply);
        if (piece != null) s = s.replace("{piece}", piece);
        if (sq != null) s = s.replace("{sq}", sq);
        s = s.replace("{n}", String.valueOf(n));
        if (opening != null) s = s.replace("{opening}", opening);
        return s;
    }
}
