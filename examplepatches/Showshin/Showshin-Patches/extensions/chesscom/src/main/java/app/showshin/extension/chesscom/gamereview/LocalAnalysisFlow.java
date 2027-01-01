/*
 * Copyright 2026 PrathxmOp
 * https://github.com/PrathxmOp/Prathxm-Patches
 *
 * Ported into Noam's chess.com patches (GPL-3.0).
 */

package app.showshin.extension.chesscom.gamereview;

import android.app.Activity;
import android.content.Context;
import android.util.Log;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;

import app.showshin.extension.chesscom.Utils;
import app.showshin.extension.chesscom.stockfish.Engine;
import app.showshin.extension.chesscom.stockfish.FishnetSearch;

/**
 * Runs a full local Stockfish review of a finished game and feeds the result back into
 * chess.com's own Game Review screen, in place of its quota-limited server analysis.
 */
final class LocalAnalysisFlow {
    private static final String TAG = "LocalAnalysisFlow";

    private LocalAnalysisFlow() {}

    /**
     * Returns a Flow (the app's obfuscated coroutine Flow interface, passed in by the patch) that
     * runs a full local Stockfish review of {@code pgn} when collected.
     */
    static Object createFlow(final Class<?> flowClass, final String pgn, final String link,
                             final Boolean userWhite) {
        try {
            final AppTypes types = AppTypes.get(flowClass);
            Class<?> flowIface = types.flowClass;

            return Proxy.newProxyInstance(
                flowIface.getClassLoader(),
                new Class<?>[]{flowIface},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                        if (method.getName().equals("collect") && args != null && args.length == 2) {
                            // collect(collector, continuation) is a suspend function: run the
                            // review on a worker thread, suspend the caller and resume it when
                            // the review has finished (see FlowBridge).
                            return FlowBridge.collect(types, args[0], args[1], "showshin-stockfish-review",
                                emitter -> runCollect(types, pgn, link, userWhite, emitter));
                        }
                        if (method.getName().equals("toString")) {
                            return "LocalAnalysisFlow(" + (pgn != null ? pgn.length() : 0) + " chars)";
                        }
                        if (method.getName().equals("hashCode")) return System.identityHashCode(proxy);
                        if (method.getName().equals("equals")) return args != null && proxy == args[0];
                        return null;
                    }
                }
            );
        } catch (Throwable t) {
            Log.e(TAG, "Failed to create dynamic proxy flow", t);
            // Never return null: the caller captures this in a final field and NPEs on collect()
            // if it is null. A no-op proxy lets the app show its own error state instead.
            return createNoOpFlow(flowClass);
        }
    }

    /** Bare-bones Flow proxy that does nothing when collected (returns Unit). */
    private static Object createNoOpFlow(Class<?> flowClass) {
        try {
            return Proxy.newProxyInstance(
                flowClass.getClassLoader(),
                new Class<?>[]{flowClass},
                (proxy, method, args) -> {
                    if (method.getName().equals("collect")) return FlowBridge.unit();
                    if (method.getName().equals("toString")) return "NoOpFlow(fallback)";
                    if (method.getName().equals("hashCode")) return System.identityHashCode(proxy);
                    if (method.getName().equals("equals")) return args != null && proxy == args[0];
                    return null;
                }
            );
        } catch (Throwable t2) {
            Log.e(TAG, "Even fallback no-op flow failed", t2);
            return null; // truly unrecoverable - flowClass itself is broken
        }
    }

    private static void runCollect(AppTypes types, String pgn, String link,
                                   Boolean userWhite,
                                   FlowBridge.Emitter emitter) throws Throwable {
        Activity activity = Utils.topActivity();
        // Fair-play gate: never analyse while a game against a person is on screen.
        if (GameReview.isLiveMatch(activity)) {
            Log.w(TAG, "Analysis request blocked: a live match is on screen.");
            return;
        }

        if (Utils.context() == null) return;

        // How hard to look: the depth picked for this reviewer in Showshin's Patches. The phone and the
        // computer have their own, because a budget the phone can just afford is cheap for a computer.
        GameReview.Mode reviewer = GameReview.mode();
        String depth = GameReview.reviewDepth(reviewer);
        long searchNodes = nodesFor(depth);
        long started = System.currentTimeMillis();
        Log.i(TAG, "Review by " + reviewer + (reviewer == GameReview.Mode.LICHESS ? "" : " at " + depth));
        GameReview.clearLichessReview();

        try {
            // Get Reflection Classes
            Class<?> adClass = Class.forName("com.chess.entities.AnalysisDepth");

            // Analysis source = the "Ceac" (engine analysis) singleton
            Object sourceEnum = types.ceacSource;

            // chess.com's own screens show the depth the review runs at.
            Object depthEnum = Enum.valueOf((Class<Enum>) adClass, depth);

            // Emit initial Progress: InProgress(float progress, AnalysisDepth depth, m source)
            Constructor<?> ipConstructor = types.inProgressCtor;
            Object initialProgress = ipConstructor.newInstance(0.0f, depthEnum, sourceEnum);
            emitter.emit(initialProgress);

            // Parse PGN using the app's native parser. 4.10.18 keeps it in q, 4.10.23 renamed
            // the class to o; find whichever one has the static parse method.
            Class<?> fenTypeClass = Class.forName("com.chess.chessboard.fen.FenParser$FenType");
            Object fenTypeC = fenTypeClass.getField("c").get(null);
            Method parsePgnMethod = null;
            for (String className : new String[]{"com.chess.chessboard.pgn.q", "com.chess.chessboard.pgn.o"}) {
                try {
                    Method candidate = Class.forName(className)
                        .getMethod("a", String.class, boolean.class, boolean.class, fenTypeClass);
                    if (java.lang.reflect.Modifier.isStatic(candidate.getModifiers())) {
                        parsePgnMethod = candidate;
                        break;
                    }
                } catch (Throwable ignored) {
                    // Try the next class.
                }
            }
            if (parsePgnMethod == null) throw new IllegalStateException("The PGN parser was not found");
            Object gameObj = parsePgnMethod.invoke(null, pgn, true, true, fenTypeC);

            Method getMovesMethod = null;
            for (String name : new String[]{"getMoves", "b"}) {
                try {
                    getMovesMethod = gameObj.getClass().getMethod(name);
                    break;
                } catch (NoSuchMethodException ignored) {
                    // Try the next accessor.
                }
            }
            List<?> moves = getMovesMethod != null
                ? (List<?>) getMovesMethod.invoke(gameObj)
                : (List<?>) gameObj.getClass().getField("a").get(gameObj);
            int totalMoves = moves.size();

            Method getStartingPositionMethod = null;
            for (String name : new String[]{"getStartingPosition", "c"}) {
                try {
                    getStartingPositionMethod = gameObj.getClass().getMethod(name);
                    break;
                } catch (NoSuchMethodException ignored) {
                    // Try the next accessor.
                }
            }
            Object startingPosition = getStartingPositionMethod != null
                ? getStartingPositionMethod.invoke(gameObj)
                : gameObj.getClass().getField("b").get(gameObj);
            String startingFen = extractFen(startingPosition);
            if (startingFen == null) {
                try {
                    startingFen = extractFen(gameObj.getClass().getField("b").get(gameObj));
                } catch (Throwable ignored) {
                    // Keep null; the moves are then derived without a starting board.
                }
            }

            Method moveConvertMethod = null;
            try {
                moveConvertMethod = Class.forName("com.chess.chessboard.compengine.MoveConverterKt")
                    .getMethod("b", Class.forName("com.chess.chessboard.l"));
            } catch (Throwable ignored) {
                // 4.10.23 renamed the converter; moves are derived from the positions instead.
            }

            // Extract every FEN and played move once.
            String[] fens = new String[totalMoves + 1];
            String[] playedLans = new String[totalMoves];
            fens[0] = startingFen;
            for (int i = 0; i < totalMoves; i++) {
                Object csrmm = moves.get(i);
                fens[i + 1] = extractFen(getPositionAfter(csrmm));
            }
            // 4.10.23 renamed the raw-move-to-string converter to a(history entry). Read the
            // parser's own history and let the app name each move exactly as it does, so a
            // castling move stays e1g1: the raw move accessor the old converter needed is gone.
            boolean namedByApp = false;
            try {
                Object finalPosition = gameObj.getClass().getField("c").get(gameObj);
                Object history = finalPosition == null
                    ? null
                    : finalPosition.getClass().getField("c").get(finalPosition);
                if (history instanceof List && ((List<?>) history).size() == totalMoves) {
                    Method lanMethod = Class.forName("com.chess.chessboard.compengine.MoveConverterKt")
                        .getMethod("a", Class.forName("com.chess.chessboard.history.f"));
                    for (int i = 0; i < totalMoves; i++) {
                        playedLans[i] = (String) lanMethod.invoke(null, ((List<?>) history).get(i));
                    }
                    namedByApp = true;
                }
            } catch (Throwable ignored) {
                // 4.10.18 keeps the old converter below.
            }
            if (moveConvertMethod != null) {
                for (int i = 0; i < totalMoves; i++) {
                    if (playedLans[i] != null) continue;
                    Object csrmm = moves.get(i);
                    try {
                        Method getRawMoveMethod;
                        try {
                            getRawMoveMethod = csrmm.getClass().getMethod("getRawMove");
                        } catch (NoSuchMethodException e) {
                            getRawMoveMethod = csrmm.getClass().getMethod("a");
                        }
                        playedLans[i] = (String) moveConvertMethod.invoke(null, getRawMoveMethod.invoke(csrmm));
                    } catch (Throwable ignored) {
                        // Fall back to the position change below.
                    }
                }
            }
            for (int i = 0; i < totalMoves; i++) {
                if (playedLans[i] == null && fens[i] != null && fens[i + 1] != null) {
                    playedLans[i] = BoardUtil.coordinate(
                        BoardUtil.parseBoard(fens[i]),
                        BoardUtil.parseBoard(fens[i + 1])
                    );
                }
            }
            Log.i(TAG, namedByApp
                ? "Review moves named by the app's parser"
                : "Review moves derived from the board positions");

            // Stockfish-safe move list (standard castling notation) + lightweight boards.
            char[][] boards = new char[totalMoves + 1][];
            boards[0] = BoardUtil.parseBoard(startingFen);
            // What each move took, for telling a recapture from a Great move. '.' when not known.
            char[] captures = new char[totalMoves];
            Arrays.fill(captures, '.');
            List<String> engineMoves = new ArrayList<>(totalMoves);
            boolean historyUsable = startingFen != null;
            for (int i = 0; i < totalMoves; i++) {
                String m = playedLans[i];
                if (m == null || m.length() < 4) {
                    historyUsable = false;
                    boards[i + 1] = BoardUtil.parseBoard(fens[i + 1]);
                    continue;
                }
                engineMoves.add(BoardUtil.normalizeCastling(boards[i], m));
                char[] next = boards[i].clone();
                captures[i] = BoardUtil.apply(next, m);
                boards[i + 1] = next;
                // Cross-check against the app's own position; on any disagreement stop sending
                // history (FEN-only analysis is still correct, just less informed).
                if (fens[i + 1] != null && !BoardUtil.placement(next).equals(BoardUtil.placement(fens[i + 1]))) {
                    historyUsable = false;
                    boards[i + 1] = BoardUtil.parseBoard(fens[i + 1]);
                }
            }
            // chess.com's review replays the played move from its LAN, and 4.10.23's converter
            // only accepts the king's destination (e1g1), never king-takes-rook (e1h1).
            for (int i = 0; i < totalMoves; i++) {
                char[] before = boards[i] != null ? boards[i]
                    : fens[i] != null ? BoardUtil.parseBoard(fens[i]) : null;
                if (playedLans[i] != null && before != null) {
                    playedLans[i] = BoardUtil.normalizeCastling(before, playedLans[i]);
                }
                // A move the app cannot replay makes its review crash with a bare NPE, so stop
                // with our own error screen instead.
                if (playedLans[i] == null) {
                    throw new IOException("This game's moves could not be read");
                }
            }
            // The review screen replays every played move through the app's own converter and
            // builds each move's line from the suggested move; a move either of them refuses
            // stops its state machine with a bare NullPointerException. Run the same replay
            // here first: a played move the app refuses is shown as the review's own error
            // screen, and a suggested move it refuses is left out instead of crashing it.
            AppMoves appMoves = AppMoves.create(startingPosition);
            if (appMoves != null) appMoves.check(playedLans);

            // Opening book: which leading plies are theory, and the name of the opening.
            List<String> bookLine = new ArrayList<>(Math.min(totalMoves, 40));
            for (int i = 0; i < totalMoves && i < 40; i++) {
                if (playedLans[i] == null || playedLans[i].length() < 4) break;
                bookLine.add(BoardUtil.normalizeCastling(boards[i], playedLans[i]));
            }
            OpeningBook.Match opening = null;
            try {
                opening = OpeningBook.lookup(startingFen, bookLine);
            } catch (Throwable t) {
                Log.e(TAG, "Opening book lookup failed", t);
            }
            final int bookPlies = opening != null ? opening.bookPlies : 0;

            // The review the Lichess way: by Lichess's servers, everything from Lichess, or by
            // Stockfish on the phone. A game reviewed before opens from its saved review (for
            // Stockfish, one searched at least as hard).
            final Object progressDepth = depthEnum;
            boolean lichess = reviewer == GameReview.Mode.LICHESS;
            // Stockfish on the computer: the same review, searched there over sf-bridge.
            boolean remote = reviewer == GameReview.Mode.LAPTOP;
            boolean lite = !remote && !lichess && GameReview.liteEngine();
            long savedNodes = lichess ? 0 : searchNodes;
            Context context = Utils.context();
            int rawWhiteElo = parseEloOrZero(pgnHeader(pgn, "WhiteElo"));
            int rawBlackElo = parseEloOrZero(pgnHeader(pgn, "BlackElo"));
            int whiteElo = rawWhiteElo > 0 ? rawWhiteElo : 1200;
            int blackElo = rawBlackElo > 0 ? rawBlackElo : 1200;
            String savedReviewer = lite ? "STOCKFISH_LITE" : reviewer.name();
            String savedKey = SavedReviews.key(savedReviewer, startingFen, playedLans);
            ReviewData data = SavedReviews.load(context, savedKey, savedNodes);
            boolean fromDisk = data != null;
            if (data != null) {
                Log.i(TAG, "Opening the saved review" + (lite ? " [Lite]" : ""));
            } else {
                if (lichess) {
                    try {
                        data = LichessServerReview.review(pgn, fens, totalMoves, fraction -> {
                            emitter.ensureActive();
                            emitter.emit(ipConstructor.newInstance(fraction, progressDepth, sourceEnum));
                        });
                    } catch (IOException e) {
                        Utils.toast(e.getMessage());
                        throw e;
                    }
                } else {
                    try {
                        data = engineReview(startingFen, fens, playedLans, boards, captures, bookPlies,
                            whiteElo, blackElo, historyUsable ? engineMoves : null,
                            searchNodes, remote, lite, lichess, progress -> {
                                emitter.ensureActive();
                                emitter.emit(ipConstructor.newInstance(progress, progressDepth, sourceEnum));
                            });
                    } catch (IOException e) {
                        // The message says what to check: your computer's address, its token, sf-bridge running.
                        Utils.toast(e.getMessage());
                        throw e;
                    }
                }
                Log.i(TAG, "Review ready" + (lite ? " [Lite]" : "") + " in "
                    + (System.currentTimeMillis() - started) + " ms");
            }

            // Every move's mark, worked out once: the review screen uses them, and a saved review
            // keeps them for the list of brilliant moves the fork's settings shows.
            String[] previousMarks = data.marks;
            String previousLink = data.link;
            String[] marks = new String[totalMoves];
            for (int i = 0; i < totalMoves; i++) {
                marks[i] = classify(data.plies[i], i > 0 ? data.plies[i - 1] : null, i, bookPlies, lichess, fens[i],
                    boards[i], i > 0 ? boards[i - 1] : null, captures, playedLans, whiteElo, blackElo);
            }
            data.marks = marks;
            data.sans = new String[totalMoves];
            for (int i = 0; i < totalMoves; i++) data.sans[i] = playedLans[i] != null ? playedLans[i] : "";
            if (data.white == null) data.white = pgnHeader(pgn, "White");
            if (data.black == null) data.black = pgnHeader(pgn, "Black");
            if (data.date == null) data.date = pgnHeader(pgn, "Date");
            if (data.result == null) data.result = pgnHeader(pgn, "Result");
            if (data.link == null) data.link = pgnHeader(pgn, "Link");
            if (data.link == null) data.link = link;
            if (!fromDisk) {
                SavedReviews.save(context, savedKey, savedNodes, data);
            } else if (previousMarks == null || !Arrays.equals(previousMarks, marks)
                || (previousLink == null && data.link != null)) {
                // Saved by an older version: its marks, link and settings entry are out of date.
                SavedReviews.saveMeta(context, savedKey, data);
            }
            // Where Lichess marked a move, chess.com shows Lichess's better move; Stockfish keeps off it.
            if (lichess) GameReview.setLichessReview(fens, data);

            // Offline 10-language Tactical Coach commentary.
            CoachTalk.GameScript coachScript = null;
            try {
                coachScript = CoachTalk.generate(data, marks, fens, boards, captures, playedLans,
                    opening != null ? opening.name : null, userWhite);
            } catch (Throwable t) {
                Log.w(TAG, "Coach commentary generation skipped", t);
            }

            // Map Stockfish analysis outputs to AnalyzedGameData's AnalyzedPositions
            Class<?> apClass = types.agd("$AnalyzedPosition");
            Class<?> colorClass = Class.forName("com.chess.entities.Color");
            Class<?> pmClass = types.agd("$AnalyzedPosition$PlayedMove");
            Class<?> smClass = types.agd("$AnalyzedPosition$SuggestedMove");
            Class<?> bmClass = types.agd("$AnalyzedPosition$BestMove");
            Class<?> scClass = types.agd("$AnalyzedPosition$Scenarios");
            Class<?> evalClass = types.agd("$AnalyzedPosition$Eval");

            Constructor<?> apConstructor = apClass.getConstructor(colorClass, pmClass, smClass, bmClass, String.class, scClass);
            // PlayedMove: (depth, score, mateIn, moveLan, eval, speech, coachEmotion, skills, skillsHash, boardMarkings)
            // Everything after the first 7 parameters is optional and defaults to null/empty.
            Constructor<?> pmConstructor = null;
            for (Constructor<?> candidate : pmClass.getConstructors()) {
                Class<?>[] candidateTypes = candidate.getParameterTypes();
                // 4.10.23 adds a synthetic (int, String, ...) variant; the real one starts with String.
                if (candidateTypes.length >= 12 && candidateTypes[0] == String.class) {
                    pmConstructor = candidate;
                    break;
                }
            }
            if (pmConstructor == null) pmConstructor = AppTypes.primaryCtor(pmClass);
            Constructor<?> smConstructor = smClass.getConstructor(
                float.class, Integer.class, String.class, evalClass, List.class, String.class
            );
            Class<?>[] smTypes = smConstructor.getParameterTypes();
            Constructor<?> bmConstructor = bmClass.getConstructor(String.class);
            Constructor<?> scConstructor = scClass.getConstructor(boolean.class, boolean.class);
            Constructor<?> evalConstructor = null;
            for (Constructor<?> candidate : evalClass.getConstructors()) {
                Class<?>[] parameterTypes = candidate.getParameterTypes();
                if (parameterTypes.length == 2
                    && ((parameterTypes[0] == List.class && parameterTypes[1] == int.class)
                        || (parameterTypes[0] == int.class && parameterTypes[1] == List.class))) {
                    evalConstructor = candidate;
                    break;
                }
            }
            if (evalConstructor == null) throw new IllegalStateException("The review eval constructor was not found");
            boolean evalIntFirst = evalConstructor.getParameterTypes()[0] == int.class;

            Object colorWhite = Enum.valueOf((Class<Enum>) colorClass, "WHITE");
            Object colorBlack = Enum.valueOf((Class<Enum>) colorClass, "BLACK");

            List<Object> positions = new ArrayList<>();
            // Tally order matches 4.10.23+ MovesTally: book, brilliant, greatFind, tricky, best,
            // excellent, good, inaccuracy, mistake, blunder, forced, miss.
            int[] wT = new int[12];
            int[] bT = new int[12];

            // Starting position (index 0)
            Object startSuggestedMove = null;
            Object startBestMove = null;
            if (data.startBest != null) {
                List<String> startPv = data.startLine.isEmpty() ? Collections.singletonList(data.startBest) : data.startLine;
                List<Object> startSpeech = coachScript != null
                    ? CoachTalk.toSpeechList(coachScript.start) : new ArrayList<>();
                String startEmo = coachScript != null && coachScript.start != null ? coachScript.start.emotion : null;
                Object[] startSmArgs = new Object[]{
                    data.startScore,
                    data.startMate != 0 ? data.startMate : null,
                    data.startBest,
                    evalValue(evalConstructor, evalIntFirst, startPv, pvCutoff(startPv)),
                    startSpeech,
                    startEmo,
                };
                for (int k = 0; k < startSmArgs.length && k < smTypes.length; k++) {
                    startSmArgs[k] = coerce(smTypes[k], startSmArgs[k]);
                }
                startSuggestedMove = smConstructor.newInstance(startSmArgs);
                startBestMove = bmConstructor.newInstance(data.startBest);
            }
            positions.add(apConstructor.newInstance(
                colorWhite, null, startSuggestedMove, startBestMove, null,
                scConstructor.newInstance(false, false)
            ));

            for (int i = 0; i < totalMoves; i++) {
                ReviewData.Ply ply = data.plies[i];
                String playedLan = playedLans[i];
                boolean isWhite = fens[i] == null || fens[i].indexOf(" b ") < 0;
                Object color = isWhite ? colorWhite : colorBlack;

                // The mark was worked out above (see classify) and kept with the saved review.
                String classification = marks[i];
                int[] tally = isWhite ? wT : bT;
                tally[tallyIndex(classification)]++;

                // Played move: its line starts with the played move (the app replays it from the
                // position before the move).
                String safePlayed = playedLan != null ? playedLan : (ply.bestMove != null ? ply.bestMove : "");
                List<String> playedPv = new ArrayList<>();
                playedPv.add(safePlayed);
                for (int k = 0; k < ply.lineAfter.size() && k < 7; k++) playedPv.add(ply.lineAfter.get(k));
                Integer playedMateIn = ply.mateAfter != 0 ? ply.mateAfter : null;
                Object[] pmArgs = new Object[pmConstructor.getParameterTypes().length];
                for (int k = 0; k < pmArgs.length; k++) pmArgs[k] = AppTypes.defaultFor(pmConstructor.getParameterTypes()[k]);
                CoachTalk.Comment plyComment = coachScript != null && i < coachScript.plies.length
                    ? coachScript.plies[i] : null;
                pmArgs[0] = String.valueOf(ply.depth);                                // depth
                pmArgs[1] = ply.scoreAfter;                                           // score
                pmArgs[2] = playedMateIn;                                             // mateIn
                pmArgs[3] = safePlayed;                                               // moveLan
                pmArgs[4] = evalValue(evalConstructor, evalIntFirst, playedPv, pvCutoff(playedPv)); // eval
                pmArgs[5] = plyComment != null ? CoachTalk.toSpeechList(plyComment) : new ArrayList<>(); // speech
                pmArgs[6] = plyComment != null ? plyComment.emotion : null;           // coachEmotion
                Class<?>[] pmTypes = pmConstructor.getParameterTypes();
                for (int k = 0; k < pmArgs.length && k < pmTypes.length; k++) {
                    pmArgs[k] = coerce(pmTypes[k], pmArgs[k]);
                }
                Object playedMove = pmConstructor.newInstance(pmArgs);

                // A best move the review screen cannot replay would crash it while it builds
                // this move's line; leave such a move out instead.
                if (ply.bestMove != null && appMoves != null && !appMoves.canPlay(i, ply.bestMove)) {
                    Log.w(TAG, "The review cannot replay the best move " + ply.bestMove
                        + " at ply " + (i + 1) + "; leaving it out");
                    ply.bestMove = null;
                    ply.bestLine = Collections.emptyList();
                }

                // The better move, when it is known (Lichess names it only for the moves it marks).
                Object suggestedMove = null;
                Object bestMove = null;
                if (ply.bestMove != null) {
                    List<String> line = ply.bestLine.isEmpty() ? Collections.singletonList(ply.bestMove) : ply.bestLine;
                    List<Object> smSpeech = coachScript != null
                        ? CoachTalk.bestMoveSpeech(CoachTalk.toSan(boards[i], null, ply.bestMove, '.', isWhite), ply.bestMove)
                        : new ArrayList<>();
                    Object[] smArgs = new Object[]{
                        ply.scoreBefore,
                        ply.mateBefore != 0 ? ply.mateBefore : null,
                        ply.bestMove,
                        evalValue(evalConstructor, evalIntFirst, line, pvCutoff(line)),
                        smSpeech,
                        coachScript != null ? CoachTalk.EMO_THINKING : null,
                    };
                    for (int k = 0; k < smArgs.length && k < smTypes.length; k++) {
                        smArgs[k] = coerce(smTypes[k], smArgs[k]);
                    }
                    suggestedMove = smConstructor.newInstance(smArgs);
                    bestMove = bmConstructor.newInstance(ply.bestMove);
                }

                // A sacrifice, Great or Tricky move is worth stopping on, as Lichess's marks are.
                boolean keyMoment = BRILLIANT.equals(classification) || GREAT.equals(classification)
                    || TRICKY.equals(classification) || ply.judgment != null;
                Object scenarios = scConstructor.newInstance(keyMoment, false);
                positions.add(apConstructor.newInstance(
                    color, playedMove, suggestedMove, bestMove, classification, scenarios
                ));
            }

            // Tallies
            Class<?> mtClass = types.agd("$Tallies$MovesTally");
            Constructor<?> mtConstructor = null;
            for (Constructor<?> candidate : mtClass.getConstructors()) {
                Class<?>[] candidateTypes = candidate.getParameterTypes();
                if (candidateTypes.length < 11) continue;
                boolean allInts = true;
                for (Class<?> type : candidateTypes) if (type != int.class) { allInts = false; break; }
                if (allInts) { mtConstructor = candidate; break; }
            }
            if (mtConstructor == null) throw new IllegalStateException("The review tally constructor was not found");
            int tallyWidth = mtConstructor.getParameterCount();
            Object whiteTally = mtConstructor.newInstance(tallyArgs(wT, tallyWidth));
            Object blackTally = mtConstructor.newInstance(tallyArgs(bT, tallyWidth));

            Class<?> talliesClass = types.agd("$Tallies");
            Constructor<?> talliesConstructor = talliesClass.getConstructor(mtClass, mtClass, String.class, String.class);
            Object tallies = talliesConstructor.newInstance(whiteTally, blackTally, "Game Summary", "Game Summary Play");

            // Accuracy, as Lichess has it: each side's, and its opening, middlegame and endgame.
            Class<?> accClass = types.agd("$AccuracyScores$Accuracy");
            Constructor<?> accConstructor = accClass.getConstructor(float.class, Float.class, Float.class, Float.class);
            Object whiteAcc = accConstructor.newInstance(data.whiteAccuracy,
                data.whitePhases[0], data.whitePhases[1], data.whitePhases[2]);
            Object blackAcc = accConstructor.newInstance(data.blackAccuracy,
                data.blackPhases[0], data.blackPhases[1], data.blackPhases[2]);

            Class<?> accScoresClass = types.agd("$AccuracyScores");
            Constructor<?> accScoresConstructor = accScoresClass.getConstructor(accClass, accClass);
            Object accuracyScores = accScoresConstructor.newInstance(whiteAcc, blackAcc);

            // Report card: Local/PC Stockfish populates Chess.com's native Game Rating row;
            // Lichess keeps 0/null so the row stays hidden (Lichess uses a different accuracy scale).
            Class<?> rcClass = types.agd("$ReportCard");
            Class<?> repClass = types.agd("$ReportCard$Report");
            Class<?> glyphsClass = types.agd("$ReportCard$Report$Glyphs");

            Constructor<?> rcConstructor = rcClass.getConstructor(repClass, repClass, String.class);
            Constructor<?> repConstructor = reportConstructor(repClass, glyphsClass);
            Constructor<?> glyphsConstructor = glyphsClass.getConstructor(String.class, String.class, String.class);

            String timeControl = pgnHeader(pgn, "TimeControl");
            Integer whiteGameRating = lichess ? null : estimateGameRating(data.whiteAccuracy, timeControl, rawWhiteElo);
            Integer blackGameRating = lichess ? null : estimateGameRating(data.blackAccuracy, timeControl, rawBlackElo);
            Object whiteReport = repConstructor.newInstance(reportArgs(repConstructor, glyphsClass,
                glyphsConstructor.newInstance(
                    phaseGlyph(data.whitePhases[0]), phaseGlyph(data.whitePhases[1]), phaseGlyph(data.whitePhases[2])),
                whiteGameRating));
            Object blackReport = repConstructor.newInstance(reportArgs(repConstructor, glyphsClass,
                glyphsConstructor.newInstance(
                    phaseGlyph(data.blackPhases[0]), phaseGlyph(data.blackPhases[1]), phaseGlyph(data.blackPhases[2])),
                blackGameRating));

            String summary = LichessMath.summary(opening != null ? opening.name : null,
                data.whiteAccuracy, data.whiteAcpl, data.whiteMarks[0], data.whiteMarks[1], data.whiteMarks[2],
                data.blackAccuracy, data.blackAcpl, data.blackMarks[0], data.blackMarks[1], data.blackMarks[2]);
            Object reportCard = rcConstructor.newInstance(whiteReport, blackReport, summary);

            // Themes
            Class<?> twClass = types.agd("$Themes$ThemesWeights");
            Constructor<?> twConstructor = twClass.getConstructor(Map.class, Map.class);
            Object themesWeights = twConstructor.newInstance(new HashMap<String, Integer>(), new HashMap<String, Integer>());

            Class<?> themesClass = types.agd("$Themes");
            Constructor<?> themesConstructor = themesClass.getConstructor(twClass);
            Object themes = themesConstructor.newInstance(themesWeights);

            // Opening name shown in the review (AnalyzedGameData.openingInfo). The url is only
            // used for an optional online opening-stats request the app wraps in runCatching, so
            // an empty url is safe offline.
            Class<?> openingClass = types.agd("$OpeningInfo");
            Object openingInfo = null;
            if (opening != null) {
                try {
                    int last = Math.min(bookPlies, totalMoves);
                    float openingScore = last == 0 ? data.startScore : data.plies[last - 1].scoreAfter;
                    // 4.10.18: (String name, String url, float score); 4.10.23: (name, score, url).
                    Constructor<?> openingConstructor = null;
                    for (Constructor<?> candidate : openingClass.getConstructors()) {
                        Class<?>[] openingTypes = candidate.getParameterTypes();
                        if (openingTypes.length != 3 || openingTypes[0] != String.class) continue;
                        boolean scoreMiddle = openingTypes[1] == float.class && openingTypes[2] == String.class;
                        boolean scoreLast = openingTypes[1] == String.class && openingTypes[2] == float.class;
                        if (scoreMiddle || scoreLast) {
                            openingConstructor = candidate;
                            break;
                        }
                    }
                    if (openingConstructor != null) {
                        boolean scoreMiddle = openingConstructor.getParameterTypes()[1] == float.class;
                        openingInfo = scoreMiddle
                            ? openingConstructor.newInstance(opening.name, openingScore, "")
                            : openingConstructor.newInstance(opening.name, "", openingScore);
                    }
                } catch (Throwable t) {
                    Log.e(TAG, "Could not build OpeningInfo", t);
                }
            }

            // Build the final AnalyzedGameData. Primary constructor: (startingFen, tallies,
            // accuracyScores, positions, openingInfo, arc, arcPlayerScenarios, playMayContinue,
            // themes, cee, metaData, reportCard, analysisStrength, gameSummary,
            // gameSummaryAudioUrlHash, gameSummaryCoachEmotion, takeaways, gameResult). Fill by
            // type in declaration order; unknown/optional parameters get null/0/empty.
            Class<?> agdClass = types.agd("");
            Constructor<?> agdConstructor = null;
            for (Constructor<?> candidate : agdClass.getConstructors()) {
                Class<?>[] candidateTypes = candidate.getParameterTypes();
                boolean synthetic = false;
                boolean hasTallies = false;
                boolean hasPositions = false;
                for (Class<?> type : candidateTypes) {
                    String name = type.getName();
                    if (name.contains("SerializationConstructorMarker") || name.contains("DefaultConstructorMarker")) {
                        synthetic = true;
                        break;
                    }
                    if (type == talliesClass) hasTallies = true;
                    if (type == List.class) hasPositions = true;
                }
                if (synthetic || !hasTallies || !hasPositions) continue;
                // The serialization constructor starts with the seen-fields bitmask (int).
                if (candidateTypes.length == 0 || candidateTypes[0] != String.class) continue;
                agdConstructor = candidate;
                break;
            }
            if (agdConstructor == null) agdConstructor = AppTypes.primaryCtor(agdClass);
            Class<?>[] agdTypes = agdConstructor.getParameterTypes();
            Object[] agdArgs = new Object[agdTypes.length];
            int stringSlot = 0;
            String gameSummaryText = coachScript != null && coachScript.summary != null
                ? coachScript.summary : summary;
            String gameSummaryEmotion = coachScript != null ? coachScript.summaryEmotion : null;
            String[] strings = {
                startingFen,                          // startingFen
                "",                                   // arc (non-null)
                data.source,                          // analysisStrength
                gameSummaryText,                      // gameSummary
                null,                                 // gameSummaryAudioUrlHash
                gameSummaryEmotion                    // gameSummaryCoachEmotion
            };
            for (int k = 0; k < agdTypes.length; k++) {
                Class<?> t = agdTypes[k];
                if (t == String.class) agdArgs[k] = stringSlot < strings.length ? strings[stringSlot++] : null;
                else if (t == talliesClass) agdArgs[k] = tallies;
                else if (t == accScoresClass) agdArgs[k] = accuracyScores;
                else if (t == List.class) agdArgs[k] = positions;
                else if (t == themesClass) agdArgs[k] = themes;
                else if (t == rcClass) agdArgs[k] = reportCard;
                else if (t == openingClass) agdArgs[k] = openingInfo;
                else agdArgs[k] = AppTypes.defaultFor(t);             // cee, gameResult, ...
            }
            Object gameData = agdConstructor.newInstance(agdArgs);

            // Permissions: all capabilities on, through the build's own constructor shape (4.10.31
            // added two flags to the class; AppTypes picks the longest flag-only constructor).
            Object fullPermissions = AppTypes.fullPermissions();

            // Emit RemoteAnalysisCompleted to trigger the review UI.
            Constructor<?> compConstructor = types.completedCtor;
            Object completedResult = compConstructor.newInstance(gameData, fullPermissions, depthEnum);
            emitter.emit(completedResult);

        } catch (CancellationException c) {
            Log.i(TAG, "Local review cancelled");
            throw c;
        } catch (Throwable t) {
            Throwable cause = t instanceof java.lang.reflect.InvocationTargetException && t.getCause() != null ? t.getCause() : t;
            if (cause instanceof CancellationException) throw cause;
            Log.e(TAG, "Local stockfish analysis failed", cause);
            // Report through the app's own Failure state so the screen shows its error UI.
            try {
                emitter.emit(types.failureCtor.newInstance(cause));
            } catch (Throwable emitFailure) {
                Log.e(TAG, "Could not emit the review failure state", emitFailure);
            }
        }
    }

    /**
     * Stockfish on the phone looks at every position as Lichess's servers do (FishnetSearch: with
     * the moves that led there, so it sees repetitions and the 50-move rule), and the moves are
     * scored the Lichess way, or the chess.com way when the review is not Lichess's. On the
     * computer the same search runs over sf-bridge, with longer Standard reviews able to search
     * independent chunks in parallel under the same thread budget.
     */
    private static ReviewData engineReview(String startingFen, String[] fens, String[] playedLans, char[][] boards,
                                           char[] captures, int bookPlies, int whiteElo, int blackElo,
                                           List<String> engineMoves, long nodesPerMove, boolean remote, boolean lite,
                                           boolean lichess, LichessServerReview.Waiting step) throws Throwable {
        Context context = Utils.context();
        if (context == null) throw new IOException("Stockfish could not start for the review");
        int total = playedLans.length;
        int engines = remote ? 1 : GameReview.reviewEngines(context);
        // Two lines when Great or Tricky moves are marked: the second-best line tells us whether a
        // move (or the opponent's defense) was the only one that held the position.
        int lines = (GameReview.greatMoves() || GameReview.trickyMoves()) ? 2 : 1;
        // Precompute forced single-move plies and sacrifice candidates once.
        String[] forcedMoves = new String[total];
        boolean[] sacrificePlies = new boolean[total];
        for (int i = 0; i < total; i++) {
            if (boards[i] != null && playedLans[i] != null) {
                if (BoardUtil.isForcedMove(boards[i], fens[i], playedLans[i])) {
                    forcedMoves[i] = BoardUtil.normalizeCastling(boards[i], playedLans[i]);
                }
                boolean isWhite = fens[i] == null || fens[i].indexOf(" b ") < 0;
                if (BoardUtil.isSacrifice(boards[i], i > 0 ? boards[i - 1] : null, isWhite, playedLans[i])) {
                    sacrificePlies[i] = true;
                }
            }
        }
        final int[] irrevBase = engineMoves != null ? Engine.irreversibleBases(fens) : null;
        final boolean[] trickyFlags = new boolean[total];
        final java.util.concurrent.atomic.AtomicInteger nextSecond =
            new java.util.concurrent.atomic.AtomicInteger(0);
        final java.util.concurrent.atomic.AtomicInteger nextBril =
            new java.util.concurrent.atomic.AtomicInteger(Math.max(0, bookPlies));
        final java.util.concurrent.atomic.AtomicInteger nextTricky =
            new java.util.concurrent.atomic.AtomicInteger(Math.max(0, bookPlies));
        boolean confirmBril = !lichess && GameReview.marksMoves() && nodesPerMove < BRILLIANT_CONFIRM_NODES;
        boolean runTricky = !lichess && GameReview.trickyMoves();
        final int[][] secondLineQueueHolder = new int[1][];
        long secondNodes = FishnetSearch.secondLineNodes(nodesPerMove);
        boolean checkGreat = !lichess && GameReview.greatMoves();
        FishnetSearch.InlineSecondLine inlineSecond = (!remote && lines > 1)
            ? (ply, before, after) -> needsGreatOrBrilSecondLine(ply, before, after, fens, playedLans,
                boards, captures, forcedMoves, bookPlies, checkGreat)
            : null;
        FishnetSearch.PostPass secondLinePass = (!remote && lines > 1)
            ? (engine, results, stop) -> resolveSecondLines(engine, results, startingFen, engineMoves, fens,
                irrevBase, playedLans, boards, captures, forcedMoves, bookPlies, whiteElo, blackElo,
                checkGreat, runTricky, secondNodes, secondLineQueueHolder, nextSecond, stop)
            : null;
        FishnetSearch.PostPass brilPass = confirmBril
            ? (engine, results, stop) -> confirmBrilliants(engine, results, startingFen, engineMoves, fens,
                irrevBase, playedLans, boards, captures, forcedMoves, whiteElo, blackElo, lines, nextBril, stop)
            : null;
        FishnetSearch.PostPass trickyPass = runTricky
            ? (engine, results, stop) -> probeTricky(engine, results, fens, playedLans, boards, captures,
                whiteElo, blackElo, nextTricky, trickyFlags, stop)
            : null;
        Engine.Result[] results = FishnetSearch.search(context, startingFen, engineMoves, fens, nodesPerMove,
            lines, engines, remote, lite, bookPlies, forcedMoves, sacrificePlies, step::progress,
            inlineSecond, secondLinePass, brilPass, trickyPass);

        ReviewData data = new ReviewData();
        int[] depths = new int[total + 1];
        for (int i = 0; i <= total; i++) depths[i] = results[i].depth;
        Arrays.sort(depths);
        data.source = "depth_" + depths[total / 2];
        Engine.Result start = results[0];
        if (!start.moves.isEmpty()) {
            data.startBest = start.moves.get(0);
            data.startLine = linePv(start.pv, data.startBest);
            data.startScore = start.score;
            data.startMate = start.mate;
        }

        // Lichess weighs each move by the volatility around it and scores it from the evals
        // before and after (AccuracyPercent.gameAccuracy). A checkmated position has no eval
        // there, so the mating move has no accuracy or centipawn loss.
        boolean whiteStarts = fens[0] == null || fens[0].indexOf(" b ") < 0;
        boolean mated = results[total].over && Math.abs(results[total].score) >= LichessMath.MATE_THRESHOLD;
        int scored = mated ? total - 1 : total;
        double[] winAfter = new double[scored];
        int[] cpAfter = new int[scored];
        for (int i = 0; i < scored; i++) {
            winAfter[i] = LichessMath.winPercent(results[i + 1].score, results[i + 1].mate);
            cpAfter[i] = LichessMath.cp(results[i + 1].score, results[i + 1].mate);
        }
        List<double[]> weighted = LichessMath.weightedMoves(winAfter, whiteStarts);
        List<double[]> white = new ArrayList<>(), black = new ArrayList<>();

        data.plies = new ReviewData.Ply[total];
        for (int i = 0; i < total; i++) {
            Engine.Result before = results[i], after = results[i + 1];
            boolean isWhite = fens[i] == null || fens[i].indexOf(" b ") < 0;
            String bestLan = !before.moves.isEmpty() ? before.moves.get(0) : null;
            String played = playedLans[i];
            String playedNorm = played != null ? BoardUtil.normalizeCastling(boards[i], played) : null;

            ReviewData.Ply ply = new ReviewData.Ply();
            ply.scoreBefore = before.score;
            ply.mateBefore = before.mate;
            ply.scoreAfter = after.score;
            ply.mateAfter = after.mate;
            ply.depth = after.depth;
            // The alternative to the best move, when the engine was asked for two lines.
            if (before.lineScores.length > 1 && before.moves.size() > 1) ply.secondScore = before.lineScores[1];
            int sign = isWhite ? 1 : -1;
            int povMateBefore = LichessMath.mate(before.score, before.mate) * sign;
            int povMateAfter = LichessMath.mate(after.score, after.mate) * sign;
            boolean equalBestMate = povMateBefore > 0 && povMateAfter > 0
                && before.mate != 0 && after.mate != 0
                && Math.abs(after.mate) < Math.abs(before.mate);
            ply.best = (mated && i == total - 1)
                || equalBestMate
                || (bestLan != null && (bestLan.equals(playedNorm) || bestLan.equals(played)));
            // Lichess uses its own winning-chances bands; local/PC Stockfish reviews use chess.com's
            // Expected Points cutoffs (0.05 / 0.10 / 0.20) consistently across all moves.
            ply.judgment = ply.best ? null
                : lichess
                    ? LichessMath.judgment(before.score, before.mate, after.score, after.mate, isWhite)
                    : chesscomJudgment(ply, isWhite);
            // Lichess's Miss is a lost forced mate. chess.com's Miss is failing to capitalize on a
            // winning chance, opponent blunder, or forced mate while staying equal/playable.
            ReviewData.Ply prevPly = i > 0 ? data.plies[i - 1] : null;
            double oppLoss = oppWpLoss(prevPly, isWhite);
            boolean quietEqCap = isQuietOppEqualCapture(boards[i], played, captures[i], oppLoss);
            ply.miss = lichess
                ? ply.judgment != null
                    && LichessMath.lostMate(before.score, before.mate, after.score, after.mate, isWhite)
                : missed(ply, isWhite, oppLoss, quietEqCap);
            if (bestLan != null) {
                ply.bestMove = bestLan;
                ply.bestLine = linePv(before.pv, bestLan);
            }
            if (!after.over) ply.lineAfter = after.pv.subList(0, Math.min(after.pv.size(), 7));
            ply.tricky = trickyFlags[i];
            data.plies[i] = ply;

            if (ply.judgment != null) {
                int[] marks = isWhite ? data.whiteMarks : data.blackMarks;
                marks[ply.judgment.equals(LichessMath.INACCURACY) ? 0 : ply.judgment.equals(LichessMath.MISTAKE) ? 1 : 2]++;
            }
            if (i < weighted.size()) (isWhite ? white : black).add(weighted.get(i));
        }
        if (lichess) {
            data.whiteAccuracy = Math.round(LichessMath.accuracy(white));
            data.blackAccuracy = Math.round(LichessMath.accuracy(black));
        } else {
            data.whiteAccuracy = chesscomAccuracy(data.plies, boards, fens, playedLans, scored, bookPlies, whiteStarts, true, whiteElo);
            data.blackAccuracy = chesscomAccuracy(data.plies, boards, fens, playedLans, scored, bookPlies, whiteStarts, false, blackElo);
        }
        data.scorePhases(fens, winAfter);
        data.whiteAcpl = LichessMath.acpl(cpAfter, whiteStarts, true);
        data.blackAcpl = LichessMath.acpl(cpAfter, whiteStarts, false);
        return data;
    }

    /**
     * Nodes per move for the review depth (an AnalysisDepth name), each a budget Lichess's servers
     * use (lila's Work.Origin): Fast 100,000, Standard 300,000 (its automatic analysis), Deep
     * 1,000,000 (an analysis a player asks for, so Deep gives Analyze with Lichess's numbers) and
     * Maximum 5,000,000 (broadcasts).
     */
    private static long nodesFor(String name) {
        if ("FAST".equals(name)) return 100_000;
        if ("DEEP".equals(name)) return 1_000_000;
        if ("MAXIMUM".equals(name)) return 5_000_000;
        return 300_000; // STANDARD
    }

    /**
     * chess.com's Great, under the name its AnalysisMoveClassification knows it by ("greatFind"):
     * a mark Lichess has no verdict for, so it is ours to work out.
     */
    private static final String GREAT = "greatFind";
    /** chess.com's Brilliant ("!!"), also a name its AnalysisMoveClassification knows. */
    private static final String BRILLIANT = "brilliant";
    /** chess.com's Tricky ("!?"), a Good/Inaccuracy move that creates a concrete tactical trap. */
    private static final String TRICKY = "tricky";
    private static final long TRICKY_PROBE_NODES = 40_000;
    /** Pass-2 confirmation threshold for Brilliant sacrifice candidates on Fast/Standard reviews. */
    private static final long BRILLIANT_CONFIRM_NODES = 600_000;
    /** MultiPV=1 confirmation nodes (hot-TT sequential before/after) + 2nd-line check. */
    private static final long BRILLIANT_CONFIRM_MPV1_NODES = 240_000;
    private static final long BRILLIANT_SECOND_NODES = 50_000;

    /** chess.com's Expected Points cutoffs for Excellent / Good / Inaccuracy / Mistake / Blunder. */
    private static final double CHESSCOM_EXCELLENT = 0.02;
    private static final double CHESSCOM_INACCURACY = 0.05;
    private static final double CHESSCOM_MISTAKE = 0.10;
    private static final double CHESSCOM_BLUNDER = 0.20;
    /** chess.com's Miss: winning chance (>= 0.80) dropped below winning (< 0.68) while staying playable (>= 0.42). */
    private static final double MISS_WINNING = 0.80;
    private static final double MISS_DROPPED = 0.68;
    private static final double MISS_PLAYABLE = 0.42;
    private static final double MISS_MIN_LOSS = 0.15;

    /**
     * The mark a move gets, once. Precedence: Book -> Brilliant -> Great -> Miss -> Tricky
     * (Good/Inaccuracy only) -> Blunder/Mistake/Inaccuracy -> Best -> Excellent -> Good.
     * Lichess server reviews preserve Lichess's own judgments and leave unjudged moves unmarked.
     */
    static String classify(ReviewData.Ply ply, int i, int bookPlies, boolean lichess,
                           String fen, char[] boardBefore, char[] boardBeforeOpp,
                           char[] captures, String[] playedLans, int whiteElo, int blackElo) {
        return classify(ply, null, i, bookPlies, lichess, fen, boardBefore, boardBeforeOpp,
            captures, playedLans, whiteElo, blackElo);
    }

    static String classify(ReviewData.Ply ply, ReviewData.Ply prevPly, int i, int bookPlies, boolean lichess,
                           String fen, char[] boardBefore, char[] boardBeforeOpp,
                           char[] captures, String[] playedLans, int whiteElo, int blackElo) {
        String playedLan = playedLans[i];
        boolean isWhite = fen == null || fen.indexOf(" b ") < 0;
        int elo = Math.max(400, Math.min(2600, isWhite ? whiteElo : blackElo));
        String prevLan = i > 0 ? playedLans[i - 1] : null;
        boolean prevCap = i > 0 && captures[i - 1] != '.';
        boolean forced = boardBefore != null && playedLan != null
            && BoardUtil.isForcedMove(boardBefore, fen, playedLan);
        boolean recapture = BoardUtil.isRecapture(prevLan, prevCap, playedLan);
        boolean freeHangCapture = BoardUtil.isTrivialHangCapture(boardBefore, prevLan, prevCap, isWhite, playedLan)
            || BoardUtil.isFreePieceCapture(boardBefore, isWhite, playedLan);
        boolean simpleRetreat = captures[i] == '.' && boardBefore != null && playedLan != null
            && isSimpleRetreat(boardBefore, isWhite, playedLan);
        boolean marks = GameReview.marksMoves();
        double oppLoss = oppWpLoss(prevPly, isWhite);
        boolean quietEqCap = isQuietOppEqualCapture(boardBefore, playedLan, captures[i], oppLoss);

        if (i < bookPlies) return LichessMath.BOOK;
        String judgment = lichess ? ply.judgment : chesscomJudgment(ply, isWhite);
        boolean isMiss = lichess ? ply.miss : missed(ply, isWhite, oppLoss, quietEqCap);

        // Brilliant & Great: only on non-forced, non-error moves (loss <= 0.02 / 0.025).
        if (!forced && !isMiss && judgment == null && (ply.best || !lichess)) {
            double before = winExpPov(ply.scoreBefore, ply.mateBefore, isWhite);
            double after = winExpPov(ply.scoreAfter, ply.mateAfter, isWhite);
            double loss = Math.max(0, before - after);
            int sign = isWhite ? 1 : -1;
            boolean forcingMate = LichessMath.mate(ply.scoreAfter, ply.mateAfter) * sign > 0;
            double brilMaxLoss = elo < 1200 ? 0.025 : CHESSCOM_EXCELLENT;
            if (marks && !lichess && (ply.best || loss <= brilMaxLoss)
                && brilliant(boardBefore, boardBeforeOpp, isWhite, playedLan, recapture,
                    alternative(ply, isWhite, before), after, forcingMate, ply.lineAfter, elo)) {
                return BRILLIANT;
            }
            if (ply.best && marks && GameReview.greatMoves()) {
                boolean uniqueCheckEscape = false;
                if (captures[i] == '.' && boardBefore != null && BoardUtil.givesCheck(boardBefore, !isWhite)) {
                    int legal = BoardUtil.countLegalMovesCap(boardBefore, fen, isWhite, 5);
                    uniqueCheckEscape = legal >= 2 && legal <= 4;
                }
                if (great(ply, isWhite, recapture, simpleRetreat, freeHangCapture, oppLoss, uniqueCheckEscape, elo)) {
                    return GREAT;
                }
            }
        }

        if (isMiss) return LichessMath.MISS;
        // Chess.com Tricky (!?): strictly Good or Inaccuracy (never Mistake or Blunder).
        if (marks && !lichess && GameReview.trickyMoves() && ply.tricky
            && !LichessMath.MISTAKE.equals(judgment) && !LichessMath.BLUNDER.equals(judgment)) {
            return TRICKY;
        }
        if (judgment != null) return judgment;
        if (ply.best) return LichessMath.BEST;
        if (!lichess) {
            if (LichessMath.mate(ply.scoreBefore, ply.mateBefore) != 0
                || LichessMath.mate(ply.scoreAfter, ply.mateAfter) != 0) {
                return LichessMath.EXCELLENT;
            }
            double before = winExpPov(ply.scoreBefore, ply.mateBefore, isWhite);
            double after = winExpPov(ply.scoreAfter, ply.mateAfter, isWhite);
            return Math.max(0, before - after) <= CHESSCOM_EXCELLENT ? LichessMath.EXCELLENT : LichessMath.GOOD;
        }
        return LichessMath.EXCELLENT;
    }

    /** Elo-aware Expected Points curve calibrated across 368–3401 Elo (2000 cp cap). */
    private static double capsEp(float score, int mate, double k) {
        int m = LichessMath.mate(score, mate);
        double cp = m != 0 ? Math.signum(m) * 2000.0 : Math.max(-2000.0, Math.min(2000.0, score * 100.0));
        return 1.0 / (1.0 + Math.exp(-k * cp));
    }

    /**
     * Chess.com CAPS2-aligned accuracy for Local/PC Stockfish reviews, calibrated across 62 real
     * Chess.com-reviewed games (124 player-sides, 368–3401 Elo): overall MAE 2.4–2.9%, RMSE 3.0–3.6%
     * (vs Lichess harmonic-mean RMSE 9.7%). Skips forced moves (only 1 legal move) just as
     * Chess.com does, and uses Elo-scaled Expected Points with a square-root power mean (p=0.5).
     */
    static float chesscomAccuracy(ReviewData.Ply[] plies, char[][] boards, String[] fens,
                                  String[] playedLans, int scored, int bookPlies,
                                  boolean whiteStarts, boolean white, int elo) {
        int clampedElo = Math.max(400, Math.min(3200, elo > 0 ? elo : 1500));
        double k = 0.0031 * (1.0 - 0.12 * (clampedElo - 1500.0) / 1000.0);
        double sum = 0;
        int count = 0;
        for (int i = 0; i < scored; i++) {
            boolean isWhite = (i % 2 == 0) == whiteStarts;
            if (isWhite != white) continue;
            if (boards != null && fens != null && playedLans != null
                && i < boards.length && i < fens.length && i < playedLans.length
                && BoardUtil.isForcedMove(boards[i], fens[i], playedLans[i])) {
                continue;
            }
            ReviewData.Ply ply = plies[i];
            double moveAcc;
            if (i < bookPlies || ply.best) {
                moveAcc = 100.0;
            } else {
                double b = capsEp(ply.scoreBefore, ply.mateBefore, k);
                double a = capsEp(ply.scoreAfter, ply.mateAfter, k);
                double loss = white ? Math.max(0, b - a) : Math.max(0, a - b);
                moveAcc = 100.0 * Math.exp(-21.0 * Math.pow(loss, 1.20));
            }
            sum += Math.sqrt(Math.max(1.0, moveAcc));
            count++;
        }
        if (count == 0) return 100f;
        double mean = sum / count;
        return Math.round((float) (mean * mean) * 10f) / 10f;
    }

    /**
     * Chess.com-style Game Rating (rounded to nearest 50), fitted on ~18k Chess.com reviewed games
     * per time control (meintsot/chess-review): anchors on player Elo (when known) and shifts
     * ~32.9 points per accuracy point above/below typical for that rating and time control.
     */
    static int estimateGameRating(float accuracy, String timeControl, int playerElo) {
        double a, b;
        int speed = timeControlSpeed(timeControl);
        if (speed == 0) { a = 65.81; b = 0.00451; }
        else if (speed == 1) { a = 63.41; b = 0.00673; }
        else if (speed == 3) { a = 68.01; b = 0.00798; }
        else { a = 58.92; b = 0.01137; }
        double raw;
        if (playerElo <= 0) {
            raw = Math.max(100.0, Math.min(3200.0, (accuracy - a) / b));
        } else {
            double est = 0.914 * playerElo + 0.086 * 2052.0 + 32.9 * (accuracy - (a + b * playerElo));
            raw = Math.max(100.0, Math.min(3300.0, est));
        }
        return Math.max(100, (int) (Math.round(raw / 50.0) * 50));
    }

    /** Classifies PGN TimeControl into 0=bullet, 1=blitz, 2=rapid, 3=daily. */
    private static int timeControlSpeed(String tc) {
        if (tc == null) return 2;
        String s = tc.trim();
        if (s.isEmpty() || "-".equals(s)) return 2;
        if (s.indexOf('/') >= 0) return 3;
        int plus = s.indexOf('+');
        try {
            double base = Double.parseDouble(plus >= 0 ? s.substring(0, plus) : s);
            double inc = plus >= 0 ? Double.parseDouble(s.substring(plus + 1)) : 0.0;
            double total = base + 40.0 * inc;
            return total < 180.0 ? 0 : (total < 600.0 ? 1 : 2);
        } catch (NumberFormatException ignored) {
            return 2;
        }
    }

    /** Chess.com Expected Points judgment (Inaccuracy >= 0.05, Mistake >= 0.10, Blunder >= 0.20). */
    static String chesscomJudgment(ReviewData.Ply ply, boolean isWhite) {
        if (ply.best) return null;
        if (LichessMath.mate(ply.scoreBefore, ply.mateBefore) != 0
            || LichessMath.mate(ply.scoreAfter, ply.mateAfter) != 0) {
            return LichessMath.judgment(ply.scoreBefore, ply.mateBefore, ply.scoreAfter, ply.mateAfter, isWhite);
        }
        double loss = expectedLoss(ply, isWhite);
        if (loss >= CHESSCOM_BLUNDER) return LichessMath.BLUNDER;
        if (loss >= CHESSCOM_MISTAKE) return LichessMath.MISTAKE;
        if (loss >= CHESSCOM_INACCURACY) return LichessMath.INACCURACY;
        return null;
    }

    /**
     * What the mover would have been worth without the played move: chess.com's "you should not be
     * completely winning even if you hadn't found the move". For the engine's own best move that is
     * the second line, because the first line is the move itself. For a "nearly best" move it is the
     * best line already, which the engine spent on another move. With one line only (Great moves
     * turned off) there is no alternative to compare, and the position before the move stands in.
     */
    private static double alternative(ReviewData.Ply ply, boolean isWhite, double before) {
        if (!ply.best || !ply.hasSecond()) return before;
        return winExpPov(ply.secondScore, 0, isWhite);
    }

    /**
     * Whether a move is chess.com's Brilliant: a best or nearly best non-recapture move offering
     * material (>= 2 pawns net SEE, excluding already-trapped pieces, promotions, and immediate
     * 2-ply discovered-capture trades) when the mover was not already completely winning without
     * it, leaving the mover either clearly better (after >= 0.55) or rescuing a lost position via
     * a defensive sacrifice (after >= 0.48 and at least +0.15 better than the alternative).
     * Sacrifices that force checkmate qualify up to alternative < 0.95 (so classics like Morphy's
     * 16.Qb8+!! stay Brilliant even when another move was +5).
     */
    static boolean brilliant(char[] boardBefore, char[] boardBeforeOpp, boolean isWhite,
                             String playedLan, boolean recapture, double alternative, double after,
                             boolean forcingMate, int elo) {
        return brilliant(boardBefore, boardBeforeOpp, isWhite, playedLan, recapture,
            alternative, after, forcingMate, null, elo);
    }

    static boolean brilliant(char[] boardBefore, char[] boardBeforeOpp, boolean isWhite,
                             String playedLan, boolean recapture, double alternative, double after,
                             boolean forcingMate, List<String> lineAfter, int elo) {
        if (recapture || playedLan == null || boardBefore == null) return false;
        double maxAlt = forcingMate ? 0.95 : (elo < 1200 ? 0.92 : 0.90);
        if (alternative >= maxAlt) return false;
        boolean winningSac = after >= 0.55;
        boolean savingSac = after >= 0.48 && (after - alternative) >= 0.15;
        if (!winningSac && !savingSac) return false;
        if (!BoardUtil.isSacrifice(boardBefore, boardBeforeOpp, isWhite, playedLan)) return false;
        return forcingMate || !BoardUtil.isPvShortTrade(boardBefore, isWhite, playedLan, lineAfter);
    }

    /**
     * Whether a move is chess.com's Great: the engine's best move when the second-best line drops
     * sharply (turning the game or keeping it alive), excluding forced moves, recaptures, simple
     * quiet retreats, and trivial captures of undefended hanging pieces. Checks the alternative
     * (second <= 0.75, not already up a full piece without this move), never the move's own score,
     * so only-move checkmates and decisive tactics qualify.
     */
    static boolean great(ReviewData.Ply ply, boolean isWhite, boolean recapture,
                         boolean trivialMove, int elo) {
        return great(ply, isWhite, recapture, trivialMove, false, elo);
    }

    static boolean great(ReviewData.Ply ply, boolean isWhite, boolean recapture,
                         boolean simpleRetreat, boolean freeHangCapture, int elo) {
        return great(ply, isWhite, recapture, simpleRetreat, freeHangCapture, 0, false, elo);
    }

    static boolean great(ReviewData.Ply ply, boolean isWhite, boolean recapture,
                         boolean simpleRetreat, boolean freeHangCapture,
                         double oppWpLoss, boolean uniqueCheckEscape, int elo) {
        if (!ply.hasSecond() || recapture || simpleRetreat) return false;
        // Never reward an obvious Mate-in-1 delivery as a Great Move.
        if (ply.mateBefore != 0 && Math.abs(ply.mateBefore) == 1) return false;
        double best = winExpPov(ply.scoreBefore, ply.mateBefore, isWhite);
        double after = winExpPov(ply.scoreAfter, ply.mateAfter, isWhite);
        double second = winExpPov(ply.secondScore, 0, isWhite);
        double gap = best - second;
        double minGap = elo < 1200 ? 0.14 : 0.15;
        if (uniqueCheckEscape && after >= 0.44) minGap = Math.min(minGap, 0.09);
        boolean outcomeFlip = second < 0.42 && after >= 0.52 && gap >= 0.12;
        boolean isOnlyRefutation = oppWpLoss >= 0.15 && gap >= 0.24 && second < 0.62 && best < 0.90;
        if (freeHangCapture && !outcomeFlip && !isOnlyRefutation) return false;
        return (gap >= minGap || outcomeFlip || isOnlyRefutation) && after >= 0.35 && second <= 0.75;
    }

    /** True when {@code ply} is a best-move candidate whose classification genuinely needs {@code secondScore}. */
    private static boolean needsGreatOrBrilSecondLine(int i, Engine.Result before, Engine.Result after,
                                                      String[] fens, String[] playedLans, char[][] boards,
                                                      char[] captures, String[] forcedMoves, int bookPlies,
                                                      boolean checkGreat) {
        if (i < bookPlies || i >= playedLans.length || forcedMoves[i] != null) return false;
        if (fens[i] == null || boards[i] == null || playedLans[i] == null) return false;
        if (before == null || after == null || before.moves.isEmpty() || before.over || before.lineScores.length > 1) {
            return false;
        }
        String played = playedLans[i];
        String playedNorm = BoardUtil.normalizeCastling(boards[i], played);
        String bestLan = before.moves.get(0);
        if (!bestLan.equals(playedNorm) && !bestLan.equals(played)) return false;
        String prevLan = i > 0 ? playedLans[i - 1] : null;
        boolean prevCap = i > 0 && captures[i - 1] != '.';
        if (BoardUtil.isRecapture(prevLan, prevCap, played)) return false;

        boolean isWhite = fens[i].indexOf(" b ") < 0;
        // Always resolve 2nd line cheaply on hot TT for sacrifices too, so non-unique sacrifices
        // (alt >= 0.90) are filtered out at ~37.5k instead of triggering expensive Pass-2 confirmation.
        if (BoardUtil.isSacrifice(boards[i], i > 0 ? boards[i - 1] : null, isWhite, played)) return true;
        if (!checkGreat) return false;
        if (before.mate != 0 && Math.abs(before.mate) == 1) return false;
        double epA = winExpPov(after.score, after.mate, isWhite);
        if (epA < 0.35) return false;
        if (captures[i] == '.' && isSimpleRetreat(boards[i], isWhite, played)) return false;
        // Free hanging-piece captures can only qualify as Great via outcomeFlip/onlyRefutation (epB < 0.90).
        double epB = winExpPov(before.score, before.mate, isWhite);
        if (epB >= 0.90
            && (BoardUtil.isTrivialHangCapture(boards[i], prevLan, prevCap, isWhite, played)
                || BoardUtil.isFreePieceCapture(boards[i], isWhite, played))) {
            return false;
        }
        return true;
    }

    /**
     * Mop-up Stage-1 PostPass: handles only the few plies whose 2nd line was not already resolved
     * inline on the hot TT during Pass 1 (chunk boundaries where {@code after} wasn't ready yet,
     * plus Tricky {@code i+1} candidates), using fast MultiPV=1 {@code searchmoves} excluding M1.
     */
    private static void resolveSecondLines(Engine engine, Engine.Result[] results, String startingFen,
                                           List<String> engineMoves, String[] fens, int[] irrevBase, String[] playedLans,
                                           char[][] boards, char[] captures, String[] forcedMoves,
                                           int bookPlies, int whiteElo, int blackElo,
                                           boolean checkGreat, boolean runTricky,
                                           long secondNodes, int[][] queueHolder,
                                           java.util.concurrent.atomic.AtomicInteger nextIdx,
                                           java.util.concurrent.atomic.AtomicBoolean stop) {
        int[] queue;
        synchronized (queueHolder) {
            if (queueHolder[0] == null) {
                int total = playedLans.length;
                boolean[] need = new boolean[total + 1];
                for (int i = Math.max(0, bookPlies); i < total; i++) {
                    if (forcedMoves[i] != null || fens[i] == null || boards[i] == null || playedLans[i] == null) continue;
                    Engine.Result before = results[i], after = results[i + 1];
                    if (before == null || after == null || before.moves.isEmpty()) continue;
                    if (needsGreatOrBrilSecondLine(i, before, after, fens, playedLans, boards, captures,
                        forcedMoves, bookPlies, checkGreat)) {
                        need[i] = true;
                        continue;
                    }
                    if (!runTricky || i + 1 >= total || after.over || after.lineScores.length > 1) continue;
                    String played = playedLans[i];
                    String playedNorm = BoardUtil.normalizeCastling(boards[i], played);
                    String bestLan = before.moves.get(0);
                    if (bestLan.equals(playedNorm) || bestLan.equals(played)) continue;
                    String prevLan = i > 0 ? playedLans[i - 1] : null;
                    boolean prevCap = i > 0 && captures[i - 1] != '.';
                    if (BoardUtil.isRecapture(prevLan, prevCap, played)) continue;
                    boolean isWhite = fens[i].indexOf(" b ") < 0;
                    double epB = winExpPov(before.score, before.mate, isWhite);
                    double epA = winExpPov(after.score, after.mate, isWhite);
                    double loss = Math.max(0, epB - epA);
                    if (loss >= 0.020 && loss <= CHESSCOM_MISTAKE && epB <= 0.88 && epA >= 0.28
                        && !LichessMath.lostMate(before.score, before.mate, after.score, after.mate, isWhite)
                        && boards[i + 1] != null
                        && !BoardUtil.isRetreat(boards[i], boards[i + 1], isWhite, playedNorm)) {
                        need[i + 1] = true;
                    }
                }
                int count = 0;
                for (boolean b : need) if (b) count++;
                int[] list = new int[count];
                int p = 0;
                for (int idx = total; idx >= 0; idx--) if (need[idx]) list[p++] = idx;
                queueHolder[0] = list;
            }
            queue = queueHolder[0];
        }
        for (int q; !stop.get() && (q = nextIdx.getAndIncrement()) < queue.length; ) {
            int ply = queue[q];
            if (fens[ply] == null) continue;
            Engine.Result primary;
            synchronized (results) {
                primary = results[ply];
            }
            if (primary == null || primary.lineScores.length > 1 || primary.over || primary.moves.isEmpty()) continue;
            int base = (irrevBase != null && ply < irrevBase.length) ? irrevBase[ply] : 0;
            String baseFen = (engineMoves != null && base > 0 && fens[base] != null) ? fens[base] : startingFen;
            List<String> hist = engineMoves != null && ply <= engineMoves.size()
                ? engineMoves.subList(base, ply) : null;
            String altMoves = app.showshin.extension.chesscom.lichesspuzzle.San.legalMovesExcept(
                fens[ply], primary.moves.get(0));
            if (altMoves.isEmpty()) continue;
            Engine.Result r2 = engine.analyseSearchMoves(baseFen, hist, fens[ply], 0, secondNodes, altMoves);
            if (stop.get()) return;
            if (r2 != null && r2.valid()) {
                Engine.Result merged = Engine.Result.withExcludedSecond(primary, r2);
                synchronized (results) {
                    results[ply] = merged;
                }
            }
        }
    }

    /**
     * Pass-2 deep confirmation (350k MultiPV=1 ≈ 700k MultiPV=2 depth + 50k hot-TT 2nd line) for
     * Brilliant sacrifice candidates on Fast/Standard reviews: runs on already-warm workers, checks
     * {@code rBefore} first so rejected candidates skip {@code rAfter}.
     */
    private static void confirmBrilliants(Engine engine, Engine.Result[] results, String startingFen,
                                          List<String> engineMoves, String[] fens, int[] irrevBase,
                                          String[] playedLans, char[][] boards, char[] captures,
                                          String[] forcedMoves, int whiteElo, int blackElo, int lines,
                                          java.util.concurrent.atomic.AtomicInteger nextPly,
                                          java.util.concurrent.atomic.AtomicBoolean stop) {
        int total = playedLans.length;
        for (int i; !stop.get() && (i = nextPly.getAndIncrement()) < total; ) {
            if (forcedMoves[i] != null || fens[i] == null || fens[i + 1] == null) continue;
            Engine.Result before, after;
            synchronized (results) {
                before = results[i];
                after = results[i + 1];
            }
            if (before == null || after == null || before.moves.isEmpty() || after.over) continue;
            String played = playedLans[i];
            if (played == null || boards[i] == null) continue;
            boolean isWhite = fens[i].indexOf(" b ") < 0;
            String prevLan = i > 0 ? playedLans[i - 1] : null;
            boolean prevCap = i > 0 && captures[i - 1] != '.';
            if (BoardUtil.isRecapture(prevLan, prevCap, played)) continue;

            String playedNorm = BoardUtil.normalizeCastling(boards[i], played);
            String bestLan = before.moves.get(0);
            boolean isBest = bestLan.equals(playedNorm) || bestLan.equals(played);
            double epBefore = winExpPov(before.score, before.mate, isWhite);
            double epAfter = winExpPov(after.score, after.mate, isWhite);
            double loss = Math.max(0, epBefore - epAfter);
            int elo = Math.max(400, Math.min(2600, isWhite ? whiteElo : blackElo));
            double brilMaxLoss = elo < 1200 ? 0.025 : CHESSCOM_EXCELLENT;
            if (!isBest && loss > brilMaxLoss) continue;
            int sign = isWhite ? 1 : -1;
            boolean forcingMate = LichessMath.mate(after.score, after.mate) * sign > 0;
            double alt = (isBest && before.lineScores.length > 1 && before.moves.size() > 1)
                ? winExpPov(before.lineScores[1], 0, isWhite) : epBefore;
            if (!brilliant(boards[i], i > 0 ? boards[i - 1] : null, isWhite, played, false,
                alt, epAfter, forcingMate, after.pv, elo)) {
                continue;
            }

            int baseBefore = (irrevBase != null && i < irrevBase.length) ? irrevBase[i] : 0;
            String startBefore = (engineMoves != null && baseBefore > 0 && fens[baseBefore] != null)
                ? fens[baseBefore] : startingFen;
            List<String> histBefore = engineMoves != null && i <= engineMoves.size()
                ? engineMoves.subList(baseBefore, i) : null;
            Engine.Result rBefore = engine.analyseGame(startBefore, histBefore, fens[i],
                0, BRILLIANT_CONFIRM_MPV1_NODES, 1);
            if (stop.get()) return;
            if (rBefore != null && rBefore.valid()) {
                String best2 = rBefore.moves.isEmpty() ? null : rBefore.moves.get(0);
                boolean isBest2 = best2 != null && (best2.equals(playedNorm) || best2.equals(played));
                double epB2 = winExpPov(rBefore.score, rBefore.mate, isWhite);
                double maxAlt = forcingMate ? 0.95 : (elo < 1200 ? 0.92 : 0.90);
                if (!isBest2 && Math.max(0, epB2 - epAfter) > brilMaxLoss) {
                    synchronized (results) { results[i] = rBefore; }
                    continue;
                }
                if (lines > 1 && isBest2 && !rBefore.over && !rBefore.moves.isEmpty()) {
                    String altMoves = app.showshin.extension.chesscom.lichesspuzzle.San.legalMovesExcept(
                        fens[i], rBefore.moves.get(0));
                    if (!altMoves.isEmpty()) {
                        Engine.Result r2 = engine.analyseSearchMoves(startBefore, histBefore, fens[i],
                            0, BRILLIANT_SECOND_NODES, altMoves);
                        if (stop.get()) return;
                        if (r2 != null && r2.valid()) {
                            rBefore = Engine.Result.withExcludedSecond(rBefore, r2);
                        }
                    }
                }
                synchronized (results) { results[i] = rBefore; }
                double alt2 = (isBest2 && rBefore.lineScores.length > 1 && rBefore.moves.size() > 1)
                    ? winExpPov(rBefore.lineScores[1], 0, isWhite) : epB2;
                if (alt2 >= maxAlt) continue;
            }
            int baseAfter = (irrevBase != null && i + 1 < irrevBase.length) ? irrevBase[i + 1] : 0;
            String startAfter = (engineMoves != null && baseAfter > 0 && fens[baseAfter] != null)
                ? fens[baseAfter] : startingFen;
            List<String> histAfter = engineMoves != null && i + 1 <= engineMoves.size()
                ? engineMoves.subList(baseAfter, i + 1) : null;
            Engine.Result rAfter = engine.analyseGame(startAfter, histAfter, fens[i + 1],
                0, BRILLIANT_CONFIRM_MPV1_NODES, 1);
            synchronized (results) {
                if (rAfter != null && rAfter.valid()) {
                    // Keep existing second line if present on after (e.g. if ply i+1 was also a Great candidate).
                    results[i + 1] = results[i + 1] != null && results[i + 1].lineScores.length > 1
                        ? Engine.Result.mergeSecondLine(rAfter, results[i + 1])
                        : rAfter;
                }
            }
        }
    }

    /** True when a quiet move simply retreats an attacked non-king piece without creating a fork. */
    static boolean isSimpleRetreat(char[] boardBefore, boolean isWhite, String playedLan) {
        char[] after = boardBefore.clone();
        BoardUtil.apply(after, playedLan);
        return BoardUtil.isRetreat(boardBefore, after, isWhite, playedLan)
            && BoardUtil.countNewForkTargets(boardBefore, after, isWhite, playedLan) < 2;
    }

    /**
     * Ultra-low-false-positive chess.com-style Tricky (!?) detector shared across all already-warm
     * review workers via {@code nextPly}. Only probes Good/Inaccuracy candidates (typically 4-10
     * moves/game, 25k nodes each) and verifies one of four concrete motifs: poisoned bait,
     * narrow-defense fork, M1/M2 threat absent from the best move, or a hidden non-kick trap.
     */
    private static void probeTricky(Engine engine, Engine.Result[] results, String[] fens,
                                    String[] playedLans, char[][] boards, char[] captures,
                                    int whiteElo, int blackElo,
                                    java.util.concurrent.atomic.AtomicInteger nextPly, boolean[] trickyOut,
                                    java.util.concurrent.atomic.AtomicBoolean stop) {
        int total = playedLans.length;
        for (int i; !stop.get() && (i = nextPly.getAndIncrement()) + 1 < total; ) {
            Engine.Result before = results[i], after = results[i + 1];
            if (before == null || after == null || before.moves.isEmpty() || after.moves.isEmpty() || after.over) {
                continue;
            }
            char[] bBefore = boards[i], bAfter = boards[i + 1];
            String played = playedLans[i];
            if (bBefore == null || bAfter == null || played == null || played.length() < 4) continue;
            String playedNorm = BoardUtil.normalizeCastling(bBefore, played);
            String bestLan = before.moves.get(0);
            String oppBest = after.moves.get(0);
            if (bestLan.equals(playedNorm) || bestLan.equals(played)) continue;

            boolean isWhite = fens[i] == null || fens[i].indexOf(" b ") < 0;
            double epB = winExpPov(before.score, before.mate, isWhite);
            double epA = winExpPov(after.score, after.mate, isWhite);
            double loss = Math.max(0, epB - epA);

            int elo = Math.max(400, Math.min(2600, isWhite ? whiteElo : blackElo));
            // Chess.com Tricky (!?): strictly Good or Inaccuracy (0.02..0.10 EP loss).
            if (loss < 0.020 || loss > CHESSCOM_MISTAKE) continue;
            if (epB > 0.88 || epA < 0.28) continue;
            if (LichessMath.lostMate(before.score, before.mate, after.score, after.mate, isWhite)) continue;
            if (BoardUtil.isRecapture(i > 0 ? playedLans[i - 1] : null,
                i > 0 && captures[i - 1] != '.', played)) continue;
            if (BoardUtil.isRetreat(bBefore, bAfter, isWhite, playedNorm)) continue;

            boolean oppRec = captures[i] != '.' && oppBest.length() >= 4
                && playedNorm.regionMatches(2, oppBest, 2, 2);
            // Quiet defensive best replies are much harder for humans to spot than obvious captures/checks.
            boolean oppBestQuiet = false;
            if (oppBest.length() >= 4) {
                char[] bOpp = bAfter.clone();
                char oppCap = BoardUtil.apply(bOpp, oppBest);
                oppBestQuiet = oppCap == '.' && !BoardUtil.givesCheck(bOpp, !isWhite);
            }
            double findPenalty = (!oppBestQuiet && elo >= 1400) ? 0.04 : 0.0;
            double epO2 = (after.moves.size() > 1 && after.lineScores.length > 1)
                ? winExpPov(after.lineScores[1], 0, isWhite) : epA;
            double g2 = Math.max(0, epO2 - epA);

            // Motif 1: Poisoned bait / sacrifice trap (opponent taking offered material loses >= minBait).
            double minBait = (elo < 1200 ? 0.13 : (elo < 2000 ? 0.16 : 0.22)) + findPenalty;
            double minEpBait = elo < 1200 ? 0.50 : 0.55;
            if (fens[i + 1] != null) {
                List<String> baits = BoardUtil.candidateBaitCaptures(
                    bBefore, bAfter, isWhite, playedNorm, captures[i], oppBest);
                boolean hitBait = false;
                for (String omv : baits) {
                    if (stop.get()) return;
                    String baitFen = BoardUtil.fenAfterMove(fens[i + 1], omv);
                    if (baitFen == null) continue;
                    Engine.Result r = engine.analyseGame(null, null, baitFen, 0, TRICKY_PROBE_NODES, 1);
                    if (!r.valid()) continue;
                    double epBait = winExpPov(r.score, r.mate, isWhite);
                    if (epBait - epA >= minBait && epBait >= minEpBait) {
                        hitBait = true;
                        break;
                    }
                }
                if (hitBait) { trickyOut[i] = true; continue; }
            }

            // Motif 2: Direct tactical fork / double attack with narrow opponent defense (free from MultiPV=2).
            double minG2 = (elo < 1600 ? 0.14 : 0.20) + findPenalty;
            if (!oppRec && g2 >= minG2 && epO2 >= 0.55) {
                if (BoardUtil.countNewForkTargets(bBefore, bAfter, isWhite, playedNorm) >= 2) {
                    char[] bBest = bBefore.clone();
                    BoardUtil.apply(bBest, bestLan);
                    if (BoardUtil.countNewForkTargets(bBefore, bBest, isWhite, bestLan) < 2) {
                        trickyOut[i] = true;
                        continue;
                    }
                }
            }

            // Motif 3 & 4: Checkmate threat (M1/M2 with narrow defense) or hidden non-kick trap / 1-move fork threat.
            if (captures[i] == '.' && !oppRec && !BoardUtil.givesCheck(bAfter, isWhite)
                && fens[i] != null && fens[i + 1] != null) {
                if (stop.get()) return;
                String nullFen = BoardUtil.flipSideFen(fens[i + 1]);
                Engine.Result rn = nullFen != null
                    ? engine.analyseGame(null, null, nullFen, 0, TRICKY_PROBE_NODES, 1) : null;
                if (rn == null || !rn.valid() || rn.moves.isEmpty()) continue;

                int nullMate = (rn.mate != 0 && (rn.mate > 0) == isWhite) ? Math.abs(rn.mate) : 0;
                double epNull = winExpPov(rn.score, rn.mate, isWhite);
                double nullGain = Math.max(0, epNull - epA);
                double minMateG2 = oppBestQuiet ? 0.06 : 0.10;
                boolean candMate = nullMate >= 1 && nullMate <= 2 && elo < 2200 && g2 >= minMateG2;
                boolean candThreat = nullGain >= 0.35 && epNull >= 0.85;
                if (!candMate && !candThreat) continue;

                // Compare against the engine's best move: best move must not carry the same threat.
                char[] bBest = bBefore.clone();
                char bestCap = BoardUtil.apply(bBest, bestLan);
                int bestMate = 0;
                double nullBestGain = 0;
                if (!BoardUtil.givesCheck(bBest, isWhite)) {
                    String bestFen = BoardUtil.fenAfterMove(fens[i], bestLan);
                    String bestNullFen = BoardUtil.flipSideFen(bestFen);
                    if (bestNullFen != null && !stop.get()) {
                        Engine.Result rnb = engine.analyseGame(null, null, bestNullFen, 0, TRICKY_PROBE_NODES, 1);
                        if (rnb.valid()) {
                            if (rnb.mate != 0 && (rnb.mate > 0) == isWhite) bestMate = Math.abs(rnb.mate);
                            if (bestCap == '.') nullBestGain = Math.max(0, winExpPov(rnb.score, rnb.mate, isWhite) - epB);
                        }
                    }
                }

                if (candMate && (bestMate == 0 || bestMate > 2)) {
                    trickyOut[i] = true;
                    continue;
                }
                if (candThreat && (bestCap != '.' || (nullGain - nullBestGain) >= 0.22)) {
                    String nmv = rn.moves.get(0);
                    char[] bAfterN = bAfter.clone();
                    char capN = BoardUtil.apply(bAfterN, nmv);
                    boolean nmvChk = BoardUtil.givesCheck(bAfterN, isWhite);
                    int nmvForks = BoardUtil.countNewForkTargets(bAfter, bAfterN, isWhite, nmv);
                    // Exclude plain 1-piece kicks (e.g. c3 attacking Nd4); allow forks, check-forks, or non-capture traps.
                    boolean plainPieceCap = BoardUtil.pieceValue(capN) >= 3 && !nmvChk && nmvForks < 2;
                    if (!plainPieceCap) {
                        if ((nmvForks >= 2 || (nmvChk && BoardUtil.pieceValue(capN) <= 1)) && elo < 2000) {
                            trickyOut[i] = true;
                        } else if (capN == '.' && !stop.get()) {
                            Engine.Result r3 = engine.analyseGame(null, null, fens[i + 1], 0, TRICKY_PROBE_NODES, 3);
                            if (r3.valid() && r3.moves.size() >= 3 && r3.lineScores.length >= 3) {
                                double g3 = winExpPov(r3.lineScores[2], 0, isWhite) - epA;
                                if (g3 >= 0.22) trickyOut[i] = true;
                            }
                        }
                    }
                }
            }
        }
    }

    private static double winExpPov(float score, int mate, boolean isWhite) {
        double w = winExpectation(score, mate);
        return isWhite ? w : 1 - w;
    }

    private static int parseEloOrZero(String raw) {
        if (raw == null) return 0;
        try {
            int v = Integer.parseInt(raw.trim());
            return v > 0 ? v : 0;
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    /** Expected points (0..1, white POV) a score is worth: Lichess's model, a mate at either end. */
    private static double winExpectation(float score, int mate) {
        if (mate != 0) return mate > 0 ? 1 : 0;
        // A mate score whose number we were not given (e.g. second line).
        if (Math.abs(score) >= LichessMath.MATE_THRESHOLD) return score > 0 ? 1 : 0;
        return LichessMath.winPercent(score, 0) / 100.0;
    }

    /** Expected points the mover gave up on this move: chess.com's measure of a move's damage. */
    private static double expectedLoss(ReviewData.Ply ply, boolean isWhite) {
        double before = winExpectation(ply.scoreBefore, ply.mateBefore);
        double after = winExpectation(ply.scoreAfter, ply.mateAfter);
        return Math.max(0, isWhite ? before - after : after - before);
    }

    /** Opponent's Expected Points loss on the immediately preceding ply, or 0 if unavailable. */
    private static double oppWpLoss(ReviewData.Ply prevPly, boolean currIsWhite) {
        if (prevPly == null) return 0;
        boolean oppWhite = !currIsWhite;
        double oppBefore = winExpPov(prevPly.scoreBefore, prevPly.mateBefore, oppWhite);
        double oppAfter = winExpPov(prevPly.scoreAfter, prevPly.mateAfter, oppWhite);
        return Math.max(0, oppBefore - oppAfter);
    }

    /** True when the player made an ordinary equal-or-favorable trade after a quiet opponent move. */
    private static boolean isQuietOppEqualCapture(char[] boardBefore, String playedLan, char captured, double oppLoss) {
        if (captured == '.' || oppLoss >= 0.05 || boardBefore == null || playedLan == null || playedLan.length() < 4) {
            return false;
        }
        int from = BoardUtil.square(playedLan, 0);
        if (from < 0) return false;
        return BoardUtil.pieceValue(captured) >= BoardUtil.pieceValue(boardBefore[from]);
    }

    /**
     * chess.com's Miss: failing to capitalize on a forced mate, a clear winning advantage (>= 0.80),
     * an opponent's blunder, or a unique winning tactic while still staying playable (>= 0.42).
     * Throwing a winning position into a lost one (< 0.42) or allowing opponent mate is a Blunder.
     */
    static boolean missed(ReviewData.Ply ply, boolean isWhite) {
        return missed(ply, isWhite, 0, false);
    }

    static boolean missed(ReviewData.Ply ply, boolean isWhite, double oppWpLoss, boolean quietOppEqualCapture) {
        if (ply.best) return false;
        int sign = isWhite ? 1 : -1;
        int povMateBefore = LichessMath.mate(ply.scoreBefore, ply.mateBefore) * sign;
        int povMateAfter = LichessMath.mate(ply.scoreAfter, ply.mateAfter) * sign;
        double best = winExpPov(ply.scoreBefore, ply.mateBefore, isWhite);
        double played = winExpPov(ply.scoreAfter, ply.mateAfter, isWhite);
        double loss = Math.max(0, best - played);
        if (povMateAfter < 0 || played < MISS_PLAYABLE) return false;
        if (povMateBefore > 0 && povMateAfter == 0) {
            double mateCeiling = (ply.mateBefore != 0 && Math.abs(ply.mateBefore) <= 2) ? 0.86 : 0.80;
            return played < mateCeiling;
        }
        if (best >= MISS_WINNING && played < MISS_DROPPED && loss >= MISS_MIN_LOSS) return true;
        // Missed punishment of opponent's blunder.
        if (oppWpLoss >= 0.095 && best >= 0.70 && loss >= 0.095) return true;
        // Missed unique winning move (sharp gap to 2nd-best line, not a routine equal trade).
        if (!quietOppEqualCapture && ply.hasSecond() && best >= 0.65 && played < 0.65 && loss >= 0.08) {
            double second = winExpPov(ply.secondScore, 0, isWhite);
            if ((best - second) >= 0.15) return true;
        }
        return false;
    }

    /**
     * Tally slot for a classification, in 4.10.23+ MovesTally order: book, brilliant, great, tricky,
     * best, excellent, good, inaccuracy, mistake, blunder, forced, miss.
     */
    private static int tallyIndex(String c) {
        switch (c) {
            case LichessMath.BOOK: return 0;
            case BRILLIANT: return 1;
            case GREAT: return 2;
            case TRICKY: return 3;
            case LichessMath.BEST: return 4;
            case LichessMath.GOOD: return 6;
            case LichessMath.INACCURACY: return 7;
            case LichessMath.MISTAKE: return 8;
            case LichessMath.BLUNDER: return 9;
            case LichessMath.MISS: return 11;
            default: return 5;
        }
    }

    /**
     * A phase's mark, the way Lichess colors a phase accuracy (roundTraining.ts accuracyClass):
     * good from 85%, then inaccuracy from 70%, mistake from 55%, blunder below.
     */
    private static String phaseGlyph(Float accuracy) {
        if (accuracy == null) return null;
        if (accuracy >= 85) return "good";
        if (accuracy >= 70) return LichessMath.INACCURACY;
        if (accuracy >= 55) return LichessMath.MISTAKE;
        return LichessMath.BLUNDER;
    }

    /** A PGN header value, or null when the game did not have one (chess.com writes "?"). */
    private static String pgnHeader(String pgn, String tag) {
        if (pgn == null) return null;
        String prefix = "[" + tag + " \"";
        int start = pgn.indexOf(prefix);
        if (start < 0) return null;
        int from = start + prefix.length();
        int end = pgn.indexOf('"', from);
        if (end < 0) return null;
        String value = pgn.substring(from, end).trim();
        if (value.replace("?", "").replace(".", "").trim().isEmpty()) return null;
        return value;
    }

    /** Engine line that starts with {@code first} (never null, never empty). */
    private static List<String> linePv(List<String> pv, String first) {
        List<String> out = new ArrayList<>();
        if (pv != null && !pv.isEmpty() && first.equals(pv.get(0))) {
            for (int k = 0; k < pv.size() && k < 8; k++) out.add(pv.get(k));
        } else {
            out.add(first);
        }
        return out;
    }

    /** Index of the last move of the line the app should show (app shows cutoff + 1 moves). */
    private static int pvCutoff(List<String> pv) {
        return Math.max(0, Math.min(pv.size(), 8) - 1);
    }

    /** 4.10.23+ MovesTally takes 12 ints (with tricky at index 3); earlier builds take 11 (without it). */
    private static Object[] tallyArgs(int[] values, int width) {
        Object[] args = new Object[width];
        if (width < values.length) {
            // Older 11-slot build: drop index 3 (tricky) and fold it into good (index 6 -> 5).
            int out = 0;
            for (int i = 0; i < values.length && out < width; i++) {
                if (i == 3) continue;
                args[out++] = i == 6 ? values[i] + values[3] : values[i];
            }
            while (out < width) args[out++] = 0;
            return args;
        }
        int out = 0;
        for (int i = 0; i < values.length && out < width; i++) args[out++] = values[i];
        while (out < width) args[out++] = 0;
        return args;
    }

    /** Fits a value to a constructor parameter type (4.10.23 changed depth to int). */
    private static Object coerce(Class<?> type, Object value) {
        if (value == null || type.isInstance(value)) return value;
        if (value instanceof Number) {
            Number number = (Number) value;
            if (type == int.class || type == Integer.class) return number.intValue();
            if (type == long.class || type == Long.class) return number.longValue();
            if (type == float.class || type == Float.class) return number.floatValue();
            if (type == double.class || type == Double.class) return number.doubleValue();
        }
        if (value instanceof String) {
            String text = ((String) value).trim();
            try {
                if (type == int.class || type == Integer.class) return Integer.parseInt(text);
                if (type == long.class || type == Long.class) return Long.parseLong(text);
                if (type == float.class || type == Float.class) return Float.parseFloat(text);
                if (type == double.class || type == Double.class) return Double.parseDouble(text);
            } catch (NumberFormatException ignored) {
                // Keep the original value; the constructor call will report it.
            }
        }
        if (type == String.class) return String.valueOf(value);
        return value;
    }

    /** 4.10.23's Eval takes (int, List); earlier versions take (List, int). */
    private static Object evalValue(Constructor<?> constructor, boolean intFirst, List<?> line, int cutoff)
        throws Exception {
        return intFirst ? constructor.newInstance(cutoff, line) : constructor.newInstance(line, cutoff);
    }

    private static Object getPositionAfter(Object csrmm) throws Exception {
        try {
            return csrmm.getClass().getMethod("getPositionAfter").invoke(csrmm);
        } catch (NoSuchMethodException ignored) {
            // 4.10.23's PGN move exposes the position after the move as d().
        }
        try {
            // 4.10.23: b() returns the position after the move, d() the position before it.
            return csrmm.getClass().getMethod("b").invoke(csrmm);
        } catch (NoSuchMethodException ignored) {
            return csrmm.getClass().getMethod("d").invoke(csrmm);
        }
    }

    /**
     * The report's constructor: (effectiveElo, glyphs, categories) up to 4.10.23, and with the new
     * gameRatingV2 between the two reasonable values from 4.10.27 on. The serialisation constructor
     * (it starts with the seen-fields bitmask) is left out.
     */
    private static Constructor<?> reportConstructor(Class<?> reportClass, Class<?> glyphsClass) {
        Constructor<?> found = null;
        for (Constructor<?> candidate : reportClass.getConstructors()) {
            Class<?>[] types = candidate.getParameterTypes();
            if (types.length < 3 || types[0] != Integer.class) continue;
            boolean glyphs = false, categories = false, synthetic = false;
            for (Class<?> type : types) {
                if (type == glyphsClass) glyphs = true;
                else if (type == List.class) categories = true;
                else if (type == int.class) synthetic = true;
            }
            if (!glyphs || !categories || synthetic) continue;
            if (found == null || types.length > found.getParameterTypes().length) found = candidate;
        }
        if (found == null) throw new IllegalStateException("The review report constructor was not found");
        return found;
    }

    /**
     * A report's arguments by type: fills effectiveElo and gameRatingV2 with {@code gameRating}
     * when present, or leaves 0/null so chess.com hides its Game Rating row (Lichess reviews).
     */
    private static Object[] reportArgs(Constructor<?> constructor, Class<?> glyphsClass, Object glyphs,
                                       Integer gameRating) {
        Class<?>[] types = constructor.getParameterTypes();
        Object[] args = new Object[types.length];
        boolean glyphsPlaced = false, ratingPlaced = false;
        for (int i = 0; i < types.length; i++) {
            Class<?> type = types[i];
            if (type == glyphsClass && !glyphsPlaced) {
                args[i] = glyphs;
                glyphsPlaced = true;
            } else if (type == List.class) {
                args[i] = new ArrayList<>();
            } else if (type == Integer.class) {
                args[i] = gameRating != null ? gameRating : (ratingPlaced ? null : Integer.valueOf(0));
                ratingPlaced = true;
            } else {
                args[i] = AppTypes.defaultFor(type);
            }
        }
        return args;
    }

    /**
     * Plays the review's moves on the app's own board, with the app's own move converter, so a
     * move (or a suggested move) its review screen would refuse is found before the screen is
     * built. That screen hands an unconvertible move to {@code Intrinsics.checkNotNull}, which
     * throws a bare NullPointerException from a coroutine the review cannot catch, so the only
     * safe point to catch it is here.
     *
     * <p>Null when this build's converter cannot be found by shape: older releases keep the
     * previous behaviour.
     */
    private static final class AppMoves {
        /** {@code MoveConverterKt.b(position, lan, boolean)}: the LAN as a move, or null. */
        private final Method convert;
        /** {@code position.g(move, sideToMove)}: the position after the move. */
        private final Method apply;
        private final Method sideToMove;
        /** The position type the converter takes ({@code variants.e}). */
        private final Class<?> positionType;
        /** The position the replay starts from. */
        private final Object start;
        /** The position before each move, in move order. */
        private final List<Object> before = new ArrayList<>();

        private AppMoves(Object start, Method convert, Method apply, Method sideToMove, Class<?> positionType) {
            this.start = start;
            this.convert = convert;
            this.apply = apply;
            this.sideToMove = sideToMove;
            this.positionType = positionType;
        }

        static AppMoves create(Object startingPosition) {
            if (startingPosition == null) return null;
            try {
                Method convert = null;
                for (Method method : Class.forName("com.chess.chessboard.compengine.MoveConverterKt").getMethods()) {
                    Class<?>[] parameters = method.getParameterTypes();
                    if (!Modifier.isStatic(method.getModifiers()) || parameters.length != 3) continue;
                    if (parameters[1] != String.class || parameters[2] != boolean.class) continue;
                    if (parameters[0] == Object.class) continue; // a bridge, not the real converter
                    if (!parameters[0].isInstance(startingPosition)) continue;
                    if (method.getReturnType() == void.class || method.getReturnType().isPrimitive()) continue;
                    // Prefer the known name b(position, lan, lenient) when an overload also matches by shape.
                    if (convert == null || "b".equals(method.getName())) {
                        convert = method;
                        if ("b".equals(method.getName())) break;
                    }
                }
                if (convert == null) return null;
                Class<?> moveClass = convert.getReturnType();
                Method sideToMove = findSideToMove(startingPosition.getClass());
                if (sideToMove == null) return null;
                Class<?> colorClass = sideToMove.getReturnType();
                Method apply = null;
                for (Method method : startingPosition.getClass().getMethods()) {
                    if (Modifier.isStatic(method.getModifiers())) continue;
                    Class<?>[] parameters = method.getParameterTypes();
                    if (parameters.length != 2) continue;
                    if (!parameters[0].isAssignableFrom(moveClass)) continue;
                    if (!parameters[1].isAssignableFrom(colorClass)) continue;
                    if (method.getReturnType() == void.class || method.getReturnType().isPrimitive()) continue;
                    if ("g".equals(method.getName())) {
                        apply = method;
                        break;
                    }
                    if (apply == null) apply = method;
                }
                if (apply == null) return null;
                return new AppMoves(startingPosition, convert, apply, sideToMove, convert.getParameterTypes()[0]);
            } catch (Throwable t) {
                Log.w(TAG, "The app's move converter is not available; the moves are not checked", t);
                return null;
            }
        }

        /** The position's side-to-move getter, by name or by its Color/enum return type. */
        private static Method findSideToMove(Class<?> positionClass) {
            try {
                Method named = positionClass.getMethod("getSideToMove");
                if (named.getParameterTypes().length == 0 && named.getReturnType() != void.class) return named;
            } catch (NoSuchMethodException ignored) {
                // Renamed by R8 on a newer build; fall through to the shape scan.
            }
            Method fallback = null;
            for (Method method : positionClass.getMethods()) {
                if (Modifier.isStatic(method.getModifiers()) || method.getParameterTypes().length != 0) continue;
                Class<?> type = method.getReturnType();
                if (type == void.class || type.isPrimitive() || type == String.class) continue;
                if (type.getName().equals("com.chess.entities.Color")) return method;
                if (type.isEnum() && fallback == null) fallback = method;
            }
            return fallback;
        }

        /** Replays every played move, stopping the review when the app cannot replay one. */
        void check(String[] playedLans) throws IOException {
            Object position = start;
            for (int i = 0; i < playedLans.length; i++) {
                String lan = playedLans[i];
                Object move = convert(position, lan);
                if (move == null) {
                    // chess.com writes a castle either as the king's square or as the rook's.
                    String other = otherCastle(lan);
                    if (other != null) {
                        Object alternative = convert(position, other);
                        if (alternative != null) {
                            move = alternative;
                            playedLans[i] = other;
                            lan = other;
                        }
                    }
                }
                if (move == null) {
                    Log.e(TAG, "The app cannot replay move " + (i + 1) + " (" + lan + ")");
                    throw new IOException("This game's moves could not be read");
                }
                before.add(position);
                Object next = next(position, move);
                if (next == null) return; // Cannot follow the game further; keep what was checked.
                position = next;
            }
        }

        /** Whether the app's converter accepts this move at the position before move {@code index}. */
        boolean canPlay(int index, String lan) {
            if (index < 0 || index >= before.size()) return true;
            return convert(before.get(index), lan) != null;
        }

        private Object convert(Object position, String lan) {
            if (position == null || lan == null) return null;
            try {
                return convert.invoke(null, position, lan, Boolean.FALSE);
            } catch (Throwable t) {
                return null;
            }
        }

        private Object next(Object position, Object move) {
            try {
                Object side = sideToMove.invoke(position);
                Object result = apply.invoke(position, move, side);
                for (Field field : result.getClass().getFields()) {
                    Object value = field.get(result);
                    if (value == null || !positionType.isInstance(value)) continue;
                    // A position is the only field that can be played on: confirm its side-to-move getter works.
                    try {
                        sideToMove.invoke(value);
                    } catch (Throwable ignored) {
                        continue;
                    }
                    return value;
                }
            } catch (Throwable t) {
                Log.w(TAG, "Could not replay a move on the app's board", t);
            }
            return null;
        }
    }

    /** chess.com accepts a castling move as the king's destination or as the rook's square. */
    private static String otherCastle(String lan) {
        if ("e1g1".equals(lan)) return "e1h1";
        if ("e1h1".equals(lan)) return "e1g1";
        if ("e1c1".equals(lan)) return "e1a1";
        if ("e1a1".equals(lan)) return "e1c1";
        if ("e8g8".equals(lan)) return "e8h8";
        if ("e8h8".equals(lan)) return "e8g8";
        if ("e8c8".equals(lan)) return "e8a8";
        if ("e8a8".equals(lan)) return "e8c8";
        return null;
    }

    /** The position as a FEN with all six fields, or null (same shape Analysis.fen() expects). */
    private static String extractFen(Object position) {
        try {
            Method fenGetter = findFenGetter(position.getClass());
            if (fenGetter == null) return null;
            Object value = fenGetter.invoke(position);
            return value instanceof String ? (String) value : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static Method findFenGetter(Class<?> type) {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            for (Class<?> implemented : c.getInterfaces()) {
                for (Method m : implemented.getMethods()) {
                    if (m.getParameterTypes().length == 0 && m.getReturnType() == String.class
                        && !m.getName().equals("toString")) return m;
                }
            }
        }
        return null;
    }
}
