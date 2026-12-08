package app.noam.extension.chesscom.gamereview;

import android.net.LocalSocket;
import android.net.LocalSocketAddress;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Feeds the review's Stockfish evaluations to chess.com's explanation engine and turns its speech
 * into coach lines and Explain steps. The review's own marks are ours; the engine only supplies the
 * text. Every step is wrapped in try/catch, so a missing engine leaves the review untouched.
 */
public final class CeeExplanations {
    private static final String TAG = "CeeExplain";
    /** Moves of a variation sent to the engine: the played move plus its continuation. */
    private static final int PV_LIMIT = 8;

    private CeeExplanations() {}

    private static void run(Object repository, String pgn, String[] fens, String[] playedLans,
                            ReviewData data) throws Throwable {
        long started = System.currentTimeMillis();
        Object engine = lazy(repository, "e");
        if (engine == null) {
            Log.e(TAG, "no CEE engine on the repository");
            return;
        }
        Object wrapper = wrapperOf(engine);
        if (wrapper == null) {
            Log.e(TAG, "no CEE wrapper on the engine");
            return;
        }
        Object empty = emptyByteString();
        Object metadata = gameMetadata(pgn);
        String startFen = fens != null && fens.length > 0 && fens[0] != null ? fens[0] : null;
        boolean whiteStarts = startFen == null || !startFen.contains(" b ");
        Object initialPosition = newInstance("chesscom.explanation_engine.v1.GameInitialPosition",
            new Class<?>[]{classFor("chesscom.chess.v1.GameMetadata"), classFor("chesscom.chess.v1.Position"),
                classFor("okio.ByteString"), String.class, classFor("okio.ByteString")},
            new Object[]{metadata, null, null, startFen, empty});
        Object settings = gameSettings();
        Object newGame = newInstance("chesscom.explanation_engine.v1.NewGame",
            new Class<?>[]{classFor("chesscom.chess.v1.Game"),
                classFor("chesscom.explanation_engine.v1.GameInitialPosition"),
                classFor("chesscom.explanation_engine.v1.TcnGame"),
                classFor("chesscom.explanation_engine.v1.PositionWithMoves"),
                classFor("chesscom.explanation_engine.v1.PgnGame"),
                classFor("chesscom.explanation_engine.v1.GameSettings"),
                classFor("okio.ByteString")},
            new Object[]{null, initialPosition, null, null, null, settings, empty});
        Object newGameRequest = newInstance("chesscom.explanation_engine.v1.NewGameRequest",
            new Class<?>[]{classFor("chesscom.explanation_engine.v1.NewGame"), boolean.class, classFor("okio.ByteString")},
            new Object[]{newGame, false, empty});

        byte[] newGameBytes = (byte[]) invoke(newGameRequest, "encode");
        int gamePoint = 0;
        int rootPoint = 0;        long newGameStarted = System.currentTimeMillis();
        byte[] newGameResponse = runFeature(wrapper, 0, featureId("FEATURE_ID_NEW_GAME"), newGameBytes);
        Log.i(TAG, "NewGame in " + (System.currentTimeMillis() - newGameStarted)
            + " ms, response " + (newGameResponse == null ? "null" : newGameResponse.length + " bytes"));
        if (newGameResponse != null) {
            Object adapter = staticField("chesscom.explanation_engine.v1.NewGameResponse", "ADAPTER");
            Object decoded = decode(adapter, newGameResponse);
            Object line = field(decoded, "played_line");
            Log.i(TAG, "new game played line: " + (line instanceof List ? ((List<?>) line).size() : "?")
                + ", invalid: " + field(decoded, "invalid_game"));
            if (line instanceof List && !((List<?>) line).isEmpty()) {
                Object first = ((List<?>) line).get(0);
                Object point = field(first, "game_point");
                if (point instanceof Number) {
                    gamePoint = ((Number) point).intValue();
                    rootPoint = gamePoint;
                }
            }
            Log.i(TAG, "game point: " + gamePoint);
        }

        List<Object> moves = new ArrayList<>();
        for (String played : playedLans) {
            Object move = chessMove(played);
            if (move != null) moves.add(move);
        }
        Log.i(TAG, "moves: " + moves.size() + ", first " + playedLans[0]
            + ", last " + playedLans[playedLans.length - 1]);
        Object movesAdapter = staticField("chesscom.explanation_engine.v1.MakeMovesResponse", "ADAPTER");
        long movesStarted = System.currentTimeMillis();
        int applied = 0;
        List<Integer> gamePoints = new ArrayList<>();
        gamePoints.add(gamePoint);
        for (int i = 0; i < moves.size(); i++) {
            Object single = newInstance("chesscom.explanation_engine.v1.MakeMovesRequest",
                new Class<?>[]{List.class, boolean.class, classFor("okio.ByteString")},
                new Object[]{new ArrayList<>(java.util.Collections.singletonList(moves.get(i))), true, empty});
            byte[] response = runFeature(wrapper, gamePoint, featureId("FEATURE_ID_MAKE_MOVES"),
                (byte[]) invoke(single, "encode"));
            if (response == null) {
                Log.e(TAG, "move " + (i + 1) + " (" + playedLans[i] + ") was refused");
                break;
            }
            applied++;
            Object decoded = decode(movesAdapter, response);
            Object line = field(decoded, "line");
            if (line instanceof List && !((List<?>) line).isEmpty()) {
                Object last = ((List<?>) line).get(((List<?>) line).size() - 1);
                Object point = field(last, "game_point");
                if (point instanceof Number) gamePoint = ((Number) point).intValue();
            }
            gamePoints.add(gamePoint);
        }
        Log.i(TAG, "MakeMoves in " + (System.currentTimeMillis() - movesStarted)
            + " ms, applied " + applied + " of " + moves.size());
        // The engine's mock mode: replay our own lines for every game point instead of letting its
        // engine search. The request mode is 2 (LOOKUP_ONLY); the native hook loads the text.
        enableGameMocks(wrapper, rootPoint, 2, buildCompactMock(data, fens));


        // One evaluation per node, the played line: the move played here plus our line after it.
        // The score is the node's own evaluation, before the move, in the POV of the side to move
        // (the local build reads it that way, not as white POV). CEE then compares this node with
        // the next one, whose score is our evaluation after this move. A best-line-only variation
        // leaves GameReview without a played move; a white-POV score shifts Black's nodes and
        // hides the loss (5.Qf3 stayed UNSPECIFIED with 8 coach lines instead of 103).
        int added = 0;
        long addStarted = System.currentTimeMillis();
        for (int i = 0; i < moves.size() && i < gamePoints.size(); i++) {
            ReviewData.Ply ply = data.plies[i];
            boolean moverIsWhite = whiteStarts == (i % 2 == 0);
            java.util.List<String> line = new java.util.ArrayList<>();
            String played = playedLans[i];
            if (played != null && !played.isEmpty()) line.add(played);
            for (int k = 0; k < ply.lineAfter.size() && line.size() < PV_LIMIT; k++) {
                line.add(ply.lineAfter.get(k));
            }
            if (line.isEmpty() && ply.bestMove != null) line = Collections.singletonList(ply.bestMove);
            if (line.isEmpty()) {
                Log.w(TAG, "no line for node " + (i + 1) + "; skipping its evaluation");
                continue;
            }
            byte[] bytes = messageField(1,
                evaluation(ply.scoreBefore, ply.mateBefore, ply.depth, line, moverIsWhite));
            byte[] response = runFeature(wrapper, gamePoints.get(i),
                featureId("FEATURE_ID_ADD_EVALUATIONS"), bytes, 20000);
            if (response == null) {
                Log.w(TAG, "evaluation for node " + (i + 1) + " was refused");
            } else {
                added++;
            }
        }
        Log.i(TAG, "AddEvaluations: " + added + " of " + moves.size()
            + " in " + (System.currentTimeMillis() - addStarted) + " ms");

        String textId = coachTextId();
        String coachLocale = coachLocale();
        {
            byte[] coachBlob = coachAssetBlob(textId, coachLocale);
            if (coachBlob == null) {
                Log.w(TAG, "coach text is not available; the review runs without speech");
            } else {
                // The app stores the downloaded asset in the encrypted/compressed field, not in
                // "json", and the engine decrypts it itself.
                byte[] textAsset = concat(
                    messageField(1, coachBlob),
                    utf8Field(4, textId),
                    utf8Field(5, coachLocale)
                );
                long loadStarted = System.currentTimeMillis();
                byte[] loadCoachResponse = runFeature(wrapper, rootPoint, featureId("FEATURE_ID_LOAD_COACH"),
                    messageField(2, textAsset), 30000);
                Log.i(TAG, "LoadCoach " + textId + " " + coachLocale + " " + coachBlob.length + " bytes: "
                    + (loadCoachResponse == null ? "null" : loadCoachResponse.length + " bytes")
                    + " in " + (System.currentTimeMillis() - loadStarted) + " ms");
                byte[] setCoachResponse = runFeature(wrapper, rootPoint, featureId("FEATURE_ID_SET_COACH"),
                    concat(utf8Field(1, textId), utf8Field(2, coachLocale)), 20000);
                Log.i(TAG, "SetCoach " + textId + " " + coachLocale + ": "
                    + (setCoachResponse == null ? "null" : setCoachResponse.length + " bytes"));
            }
        }

        byte[] analysis = runReview(wrapper, rootPoint, reviewOptions(), "with continuations", 90000);
        if (analysis == null) {
            analysis = runReview(wrapper, rootPoint, plainReviewOptions(), "without continuations", 60000);
        }
        Log.i(TAG, "CEE done in " + (System.currentTimeMillis() - started) + " ms");
        if (analysis != null) writeCache(pgn, analysis);
    }

    /** One GameReview call: the options go into the request map. */
    private static byte[] runReview(Object wrapper, int rootPoint, Map<String, String> options,
                                    String label, long timeoutMs) throws Throwable {
        Object empty = emptyByteString();
        Object reviewRequest = newInstance("chesscom.explanation_engine.v1.GameReviewRequest",
            new Class<?>[]{classFor("chesscom.explanation_engine.v1.AdvancedStatsForGame"), Integer.class,
                Map.class, boolean.class, boolean.class, classFor("okio.ByteString")},
            new Object[]{null, rootPoint, options, false, false, empty});
        byte[] reviewBytes = (byte[]) invoke(reviewRequest, "encode");
        long started = System.currentTimeMillis();
        byte[] analysis = runFeature(wrapper, rootPoint, featureId("FEATURE_ID_GAME_REVIEW"), reviewBytes, timeoutMs);
        Log.i(TAG, "GameReview " + label + " in " + (System.currentTimeMillis() - started)
            + " ms, response " + (analysis == null ? "null" : analysis.length + " bytes"));
        if (analysis != null) printReview(analysis);
        return analysis;
    }

    /**
     * The game metadata with both players' ratings. The engine's "forgiving" classification
     * thresholds depend on the players' Elo, so without them it judges moves by a default.
     */
    private static Object gameMetadata(String pgn) {
        try {
            List<Object> players = new ArrayList<>();
            int white = eloFromPgn(pgn, "WhiteElo");
            int black = eloFromPgn(pgn, "BlackElo");
            Log.i(TAG, "ratings: white " + white + ", black " + black);
            if (white > 0) players.add(playerMetadata("COLOR_WHITE", white, "White"));
            if (black > 0) players.add(playerMetadata("COLOR_BLACK", black, "Black"));
            return newInstance("chesscom.chess.v1.GameMetadata",
                new Class<?>[]{List.class,
                    classFor("chesscom.chess.v1.TimeControl"), classFor("chesscom.chess.v1.Timestamps"),
                    classFor("chesscom.chess.v1.GameResult"), classFor("chesscom.chess.v1.Rules"),
                    classFor("chesscom.chess.v1.ChesscomGameMetadata"), Map.class, String.class,
                    classFor("chesscom.chess.v1.TimeClass"), Boolean.class, classFor("okio.ByteString")},
                new Object[]{players, null, null, null, null, null, new java.util.HashMap<>(),
                    null, null, null, emptyByteString()});
        } catch (Throwable t) {
            Log.w(TAG, "could not build the game metadata: " + t);
            try {
                return newInstance("chesscom.chess.v1.GameMetadata", new Class<?>[0], new Object[0]);
            } catch (Throwable ignored) {
                return null;
            }
        }
    }

    private static Object playerMetadata(String color, int rating, String name) throws Exception {
        Object value = newInstance("chesscom.chess.v1.Rating",
            new Class<?>[]{Integer.class, classFor("okio.ByteString")},
            new Object[]{rating, emptyByteString()});
        return newInstance("chesscom.chess.v1.PlayerMetadata",
            new Class<?>[]{classFor("chesscom.chess.v1.Color"), List.class, String.class,
                classFor("chesscom.chess.v1.ChesscomPlayerMetadata"), classFor("okio.ByteString")},
            new Object[]{enumConstant("chesscom.chess.v1.Color", color),
                new ArrayList<>(java.util.Collections.singletonList(value)), name, null, emptyByteString()});
    }

    private static int eloFromPgn(String pgn, String header) {
        if (pgn == null) return 0;
        java.util.regex.Matcher matcher = java.util.regex.Pattern
            .compile("\\[" + header + " \"(\\d+)\"\\]").matcher(pgn);
        if (!matcher.find()) return 0;
        try {
            return Integer.parseInt(matcher.group(1));
        } catch (Throwable t) {
            return 0;
        }
    }

    /**
     * A compact mock keyed by FNV-64 of the position's FEN. The engine's mock loader parses
     * {@code zob/multi/depth/pv/score} and {@link #mockMove} emits the engine's own move encoding.
     * Both positions of every move are covered: before the move (our best line) and after it
     * (our line after the played move), so CEE never has to run its own search.
     */
    private static String buildCompactMock(ReviewData data, String[] fens) {
        StringBuilder out = new StringBuilder();
        if (data == null || data.plies == null || fens == null) return out.toString();
        Set<String> seen = new HashSet<>();
        int entries = 0;
        for (int i = 0; i < data.plies.length && i + 1 < fens.length; i++) {
            ReviewData.Ply ply = data.plies[i];
            if (ply == null || fens[i] == null) continue;
            boolean whiteToMove = !fens[i].contains(" b ");
            List<String> best = ply.bestLine;
            if (best.isEmpty() && ply.bestMove != null) best = Collections.singletonList(ply.bestMove);
            entries += appendCompact(out, seen, fens[i], best, ply.scoreBefore, ply.depth, whiteToMove);
            if (fens[i + 1] != null && !ply.lineAfter.isEmpty()) {
                entries += appendCompact(out, seen, fens[i + 1], ply.lineAfter,
                    ply.scoreAfter, ply.depth, !whiteToMove);
            }
        }
        Log.i(TAG, "compact mock: " + entries + " entries, " + out.length() + " chars");
        return out.toString();
    }

    /** One compact entry, plus the same position with the en passant square dropped. */
    private static int appendCompact(StringBuilder out, Set<String> seen, String fen,
                                     List<String> pv, float score, int depth, boolean whiteToMove) {
        int written = appendOne(out, seen, fen, pv, score, depth, whiteToMove);
        String[] parts = fen.split(" ");
        if (parts.length >= 4 && !parts[3].equals("-")) {
            parts[3] = "-";
            written += appendOne(out, seen, String.join(" ", parts), pv, score, depth, whiteToMove);
        }
        return written;
    }

    private static int appendOne(StringBuilder out, Set<String> seen, String fen,
                                 List<String> pv, float score, int depth, boolean whiteToMove) {
        if (fen == null || !seen.add(fen) || pv == null || pv.isEmpty()) return 0;
        List<Integer> moves = new ArrayList<>();
        for (String uci : pv) {
            Integer move = mockMove(uci);
            if (move == null) break;
            moves.add(move);
        }
        if (moves.isEmpty()) return 0;
        int cp = Math.round(score * 100f);
        if (!whiteToMove) cp = -cp;
        // CEE reads a variation's score from the point of view of the side that made the move
        // before the position, so invert the side-to-move score.
        cp = -cp;
        int d = Math.max(depth, 1);
        out.append("zob ").append(Long.toHexString(fnv64(fen))).append('\n');
        out.append("multi 1\n");
        // The key triple is what Mock::get looks up: keep it fixed, the real depth goes
        // into the variation below.
        out.append("depth 1\n");
        out.append("pv");
        for (int move : moves) out.append(' ').append(move);
        out.append('\n');
        out.append("score ").append(cp).append('\n');
        out.append("depth ").append(d).append('\n');
        return 1;
    }

    /** FNV-1a 64, matching the native key in libcee.so. */
    private static long fnv64(String text) {
        long hash = 0xcbf29ce484222325L;
        for (int i = 0; i < text.length(); i++) {
            hash ^= text.charAt(i) & 0xffL;
            hash *= 0x100000001b3L;
        }
        return hash;
    }

    /**
     * UCI move to the engine's encoding: from | to << 6 (a1 = 0), 0x3000 for castling,
     * and 0x4000 | piece << 12 for a promotion where queen, knight, rook, bishop are 0..3.
     */
    private static Integer mockMove(String uci) {
        if (uci == null || uci.length() < 4) return null;
        int from = square(uci.charAt(0), uci.charAt(1));
        int to = square(uci.charAt(2), uci.charAt(3));
        if (from < 0 || to < 0) return null;
        int move = from | (to << 6);
        if ((from >> 3) == (to >> 3) && Math.abs((from & 7) - (to & 7)) == 2) move |= 0x3000;
        if (uci.length() >= 5) {
            int piece;
            switch (uci.charAt(4)) {
                case 'q': piece = 0; break;
                case 'n': piece = 1; break;
                case 'r': piece = 2; break;
                case 'b': piece = 3; break;
                default: return null;
            }
            move |= 0x4000 | (piece << 12);
        }
        return move;
    }

    private static int square(char file, char rank) {
        if (file < 'a' || file > 'h' || rank < '1' || rank > '8') return -1;
        return (rank - '1') * 8 + (file - 'a');
    }

    /** Turns the engine's mock searches on: mode 1 records to a file, mode 2 replays a mock text. */
    private static void enableGameMocks(Object wrapper, int gamePoint, int mode, String mocks) {
        try {
            String text = mocks;
            if (text == null) {
                android.content.Context context = app.noam.extension.chesscom.Utils.context();
                if (context == null) return;
                java.io.File file = new java.io.File(context.getExternalFilesDir(null), "cee-mock.txt");
                text = file.getAbsolutePath();
            }
            byte[] request = concat(varintField(1, mode), utf8Field(2, text));
            byte[] response = runFeature(wrapper, gamePoint,
                featureId("FEATURE_ID_INTERNAL_FEATURE_ENABLE_GAME_MOCKS"), request, 20000);
            Log.i(TAG, "game mocks mode " + mode + " (" + text.length() + " chars): "
                + (response == null ? "null" : response.length + " bytes"));
        } catch (Throwable t) {
            Log.w(TAG, "could not enable the game mocks: " + t);
        }
    }

    /** The engine's own game-review configuration: depth 20 with ten lines and the deep preset,
     * which is what chess.com's server review runs. The default settings search much shallower,
     * and shallow scores make ordinary moves look like missed wins.
     */
    private static Object gameSettings() {
        try {
            Object empty = emptyByteString();
            Object parameters = newInstance("chesscom.explanation_engine.v1.SearchParameters",
                new Class<?>[]{Integer.class, Integer.class, Integer.class, Integer.class,
                    classFor("chesscom.explanation_engine.v1.MultiLineStrategy"), Integer.class,
                    classFor("okio.ByteString")},
                new Object[]{14, null, null, 2,
                    enumConstant("chesscom.explanation_engine.v1.MultiLineStrategy", "MULTI_LINE_STRATEGY_UCI"),
                    null, empty});
            Object searchSettings = newInstance("chesscom.explanation_engine.v1.SearchSettings",
                new Class<?>[]{classFor("chesscom.explanation_engine.v1.SearchParameters"),
                    classFor("chesscom.explanation_engine.v1.SearchParameters"), classFor("okio.ByteString")},
                new Object[]{parameters, null, empty});
            Object reviewSettings = newInstance("chesscom.explanation_engine.v1.GameReviewSearchSettings",
                new Class<?>[]{classFor("chesscom.engine.v1.Strength"), classFor("okio.ByteString")},
                new Object[]{enumConstant("chesscom.engine.v1.Strength", "STRENGTH_DEEP"), empty});
            return newInstance("chesscom.explanation_engine.v1.GameSettings",
                new Class<?>[]{
                    classFor("chesscom.explanation_engine.v1.SearchSettings"),
                    classFor("chesscom.explanation_engine.v1.GameReviewSearchSettings"),
                    classFor("chesscom.explanation_engine.v1.SearchPreset"),
                    classFor("chesscom.chess.v1.Color"),
                    classFor("chesscom.explanation_engine.v1.Locale"),
                    classFor("chesscom.explanation_engine.v1.GamePhaseVersion"),
                    classFor("chesscom.explanation_engine.v1.GameAnalysisSpeechVersion"),
                    classFor("chesscom.explanation_engine.v1.MoveClassificationVersion"),
                    Boolean.class, Boolean.class, List.class, Map.class, classFor("okio.ByteString")},
                new Object[]{searchSettings, null, null,
                    enumConstant("chesscom.chess.v1.Color", userColorName()),
                    localeEnum(coachLocale()),
                    null, null,
                    enumConstant("chesscom.explanation_engine.v1.MoveClassificationVersion",
                        "MOVE_CLASSIFICATION_VERSION_V3"),
                    Boolean.TRUE, null, new ArrayList<>(), new java.util.HashMap<>(), empty});
        } catch (Throwable t) {
            Throwable cause = t instanceof java.lang.reflect.InvocationTargetException && t.getCause() != null
                ? t.getCause() : t;
            Log.w(TAG, "could not build the game settings: " + cause);
            try {
                return newInstance("chesscom.explanation_engine.v1.GameSettings", new Class<?>[0], new Object[0]);
            } catch (Throwable ignored) {
                return null;
            }
        }
    }

    /** The side the user played, so the coach says "you" and not "your opponent". */
    private static String userColorName() {
        try {
            Object repository = CeeProbe.repository();
            Object navigation = field(repository, "a");
            Object configuration = field(navigation, "a");
            Object side = field(configuration, "userSide");
            return String.valueOf(side).contains("BLACK") ? "COLOR_BLACK" : "COLOR_WHITE";
        } catch (Throwable t) {
            return "COLOR_WHITE";
        }
    }

    /** The coach the app has selected (its text asset), else the one the server review used. */
    private static String coachTextId() {
        Object asset = CeeProbe.coachAsset();
        if (asset != null) {
            Object id = field(asset, "text_id");
            if (id instanceof String && !((String) id).isEmpty()) return (String) id;
        }
        return "Drwolf_coach";
    }

    /** The coach language the app is set to; the engine has a fixed set of locales. */
    private static String coachLocale() {
        String language = java.util.Locale.getDefault().getLanguage();
        language = language == null ? "" : language.toLowerCase(java.util.Locale.ROOT);
        switch (language) {
            case "ru": return "ru-RU";
            case "de": return "de-DE";
            case "es": return "es-ES";
            case "fr": return "fr-FR";
            case "it": return "it-IT";
            case "pl": return "pl-PL";
            case "pt": return "pt-PT";
            case "tr": return "tr-TR";
            default: return "en-US";
        }
    }

    private static Object localeEnum(String tag) throws Exception {
        return enumConstant("chesscom.explanation_engine.v1.Locale",
            "LOCALE_" + tag.replace('-', '_').toUpperCase(java.util.Locale.ROOT));
    }

    /** The downloaded coach asset (its own base64 container), cached on disk after the first run. */
    private static volatile byte[] coachBlob;

    private static byte[] coachAssetBlob(String textId, String locale) {
        if (coachBlob != null) return coachBlob;
        java.io.File cache = null;
        try {
            android.content.Context context = app.noam.extension.chesscom.Utils.context();
            java.io.File dir = context == null ? null : context.getExternalFilesDir(null);
            if (dir == null && context != null) dir = context.getFilesDir();
            cache = dir == null ? null : new java.io.File(dir, "coach-asset-" + textId + "-" + locale + ".bzp");
            if (cache != null && cache.isFile() && cache.length() > 0) {
                byte[] cached = new byte[(int) cache.length()];
                try (java.io.FileInputStream in = new java.io.FileInputStream(cache)) {
                    int offset = 0;
                    while (offset < cached.length) {
                        int read = in.read(cached, offset, cached.length - offset);
                        if (read < 0) break;
                        offset += read;
                    }
                }
                coachBlob = cached;
                Log.i(TAG, "coach asset from cache: " + cached.length + " bytes");
                return coachBlob;
            }
            String url = "https://text-and-audio.chess.com/text_prod/released/" + textId + "/"
                + locale + "/cee_asset_v2.json.bzp";
            java.net.HttpURLConnection connection =
                (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(60000);
            connection.setRequestProperty("Accept-Encoding", "identity");
            int code = connection.getResponseCode();
            if (code != 200) {
                Log.w(TAG, "coach asset download failed: HTTP " + code);
                connection.disconnect();
                return null;
            }
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            try (java.io.InputStream in = connection.getInputStream()) {
                byte[] buffer = new byte[16384];
                int read;
                while ((read = in.read(buffer)) > 0) out.write(buffer, 0, read);
            }
            connection.disconnect();
            coachBlob = out.toByteArray();
            Log.i(TAG, "coach asset downloaded: " + coachBlob.length + " bytes");
            if (cache != null) {
                try (java.io.FileOutputStream file = new java.io.FileOutputStream(cache)) {
                    file.write(coachBlob);
                } catch (Throwable ignored) {
                    // The cache is an optimisation only.
                }
            }
            return coachBlob;
        } catch (Throwable t) {
            Log.e(TAG, "could not download the coach asset", t);
            return null;
        }
    }

    /** The native CEE wrapper behind the engine's session manager. */
    private static Object wrapperOf(Object engine) {
        Object overmind = field(engine, "b");
        Object sessionManager = field(engine, "n");
        if (sessionManager == null) sessionManager = field(overmind, "f");
        Object runner = field(sessionManager, "a");
        Object wrapper = field(runner, "a");
        if (wrapper == null) wrapper = field(overmind, "a");
        return wrapper;
    }

    /** One Evaluation message: score, depth, engine and the line. */
    private static byte[] evaluation(float score, int mate, int depth, List<String> pv, boolean moverIsWhite) throws Exception {
        int engine = ((Number) invoke(enumConstant("chesscom.engine.v1.Engine", "ENGINE_SF19_NNUE"), "getValue")).intValue();
        byte[] engineScore = concat(
            messageField(1, chessScore(score, mate, moverIsWhite)),
            varintField(2, 33),
            varintField(6, 0L),
            varintField(3, engine)
        );
        return concat(messageField(1, engineScore), variation(pv, PV_LIMIT));
    }

    private static byte[] chessScore(float score, int mate, boolean moverIsWhite) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // A mate score is sent as a very large evaluation: the engine treats a mate field as a
        // game-over position and refuses evaluations after it. The local build reads this score as
        // the POV of the side to move at the node, not white POV, so flip it for Black's nodes.
        int cp = mate != 0 ? (mate > 0 ? 1 : -1) * (10000 - Math.min(Math.abs(mate), 100)) : Math.round(score * 100f);
        if (!moverIsWhite) cp = -cp;
        out.write(varintField(1, cp));
        return out.toByteArray();
    }

    /** The evaluation's principal variation, up to {@code limit} moves. */
    private static byte[] variation(List<String> pv, int limit) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        if (pv == null) return out.toByteArray();
        for (int i = 0; i < pv.size() && i < limit; i++) {
            Object move = chessMove(pv.get(i));
            if (move == null) continue;
            out.write(messageField(2, (byte[]) invoke(move, "encode")));
        }
        return out.toByteArray();
    }

    /**
    /** Runs one CEE feature and returns its response bytes. */
    private static byte[] runFeature(Object wrapper, int gamePoint, int featureId, byte[] request) throws Throwable {
        return runFeature(wrapper, gamePoint, featureId, request, 5000);
    }

    private static byte[] runFeature(Object wrapper, int gamePoint, int featureId, byte[] request, long timeoutMs) throws Throwable {
        long started = System.currentTimeMillis();
        byte[] result;
        if (findMethod(wrapper.getClass(), "jniNewFeature", int.class, int.class, byte[].class) != null) {
            result = runNativeFeature(wrapper, gamePoint, featureId, request);
        } else {
            result = runSocketFeature(wrapper, gamePoint, featureId, request, timeoutMs);
        }
        Log.i(TAG, "feature " + featureId + " at " + gamePoint + ": "
            + (System.currentTimeMillis() - started) + " ms, "
            + (result == null ? "null" : result.length + " bytes"));
        return result;
    }

    /**
     * The JNI wrapper (the app's own coroutine wrapper cannot be used here: R8 renamed
     * kotlin.coroutines.Continuation, so a Java ContinuationImpl subclass cannot be built).
     */
    private static byte[] runNativeFeature(Object wrapper, int gamePoint, int featureId, byte[] request) throws Throwable {
        long started = System.currentTimeMillis();
        Method newFeature = findMethod(wrapper.getClass(), "jniNewFeature", int.class, int.class, byte[].class);
        Method runFeature = findMethod(wrapper.getClass(), "jniRunFeature", int.class, boolean.class);
        Method getUpdate = findMethod(wrapper.getClass(), "jniGetFeatureUpdate", int.class, byte[].class, boolean.class);
        Method disposeFeature = findMethod(wrapper.getClass(), "jniDisposeFeature", int.class);
        if (newFeature == null || runFeature == null || getUpdate == null) {
            Log.e(TAG, "native CEE calls not found on " + wrapper.getClass().getName());
            return null;
        }
        newFeature.setAccessible(true);
        runFeature.setAccessible(true);
        getUpdate.setAccessible(true);

        int feature = ((Number) newFeature.invoke(wrapper, gamePoint, featureId, request)).intValue();
        Log.i(TAG, "new feature " + featureId + ": " + feature + " in " + (System.currentTimeMillis() - started) + " ms");
        if (feature < 0) {
            Log.e(TAG, "feature was refused: " + feature);
            return null;
        }
        int run = ((Number) runFeature.invoke(wrapper, feature, true)).intValue();
        Log.i(TAG, "run: " + run);
        byte[] buffer = new byte[64];
        for (int attempt = 0; attempt < 4000; attempt++) {
            int value = ((Number) getUpdate.invoke(wrapper, feature, buffer, true)).intValue();
            if (value >= 0) {
                byte[] response = new byte[value];
                System.arraycopy(buffer, 0, response, 0, value);
                dispose(wrapper, disposeFeature, feature);
                return response;
            }
            if (value >= -64) {
                buffer = new byte[-value];
                continue;
            }
            if (value == -2) { // TRY_LATER
                Thread.sleep(50);
                continue;
            }
            Log.e(TAG, "feature update error: " + value);
            dispose(wrapper, disposeFeature, feature);
            return null;
        }
        Log.e(TAG, "feature update timed out");
        dispose(wrapper, disposeFeature, feature);
        return null;
    }

    /**
     * The socket wrapper: the app talks to the CEE sidecar with ApiCall/ApiResult lines over an
     * Android LocalSocket. The framing helpers (wrapper.g) are plain functions, so they are used
     * as they are; only the calls are built here.
     */
    private static byte[] runSocketFeature(Object wrapper, int gamePoint, int featureId, byte[] request, long timeoutMs) throws Throwable {
        Object socket = field(wrapper, "c");
        if (socket == null) {
            socket = connect(wrapper);
            if (socket == null) {
                Log.e(TAG, "the CEE socket is not connected and could not be opened");
                return null;
            }
        }
        Class<?> framing = classFor("com.chess.compengine.wrapper.g");
        Method send = framing.getMethod("b", classFor("android.net.LocalSocket"), classFor("chesscom.explanation_engine.v1alpha.ApiCall"));
        Method receive = framing.getMethod("a", classFor("android.net.LocalSocket"), classFor("com.squareup.wire.ProtoAdapter"));
        Object adapter = staticField("chesscom.explanation_engine.v1alpha.ApiResult", "ADAPTER");
        long started = System.currentTimeMillis();

        if (!sidecarInitialized) {
            Object initWithOpts = newInstance("chesscom.explanation_engine.v1alpha.InitWithOptsCall",
                new Class<?>[]{int.class, int.class, classFor("okio.ByteString")},
                new Object[]{3, 0, emptyByteString()});
            Object initResult = exchange(send, receive, adapter, socket, apiCall(11, initWithOpts));
            Log.i(TAG, "init result: " + initResult);
            sidecarInitialized = true;
        }
        synchronized (wrapper) {
            Object newFeature = newInstance("chesscom.explanation_engine.v1alpha.NewFeatureCall",
                new Class<?>[]{int.class, int.class, classFor("okio.ByteString"), classFor("okio.ByteString")},
                new Object[]{featureId, gamePoint, byteString(request), emptyByteString()});
            Object newFeatureResult = exchange(send, receive, adapter, socket, apiCall(3, newFeature));
            Log.i(TAG, "new feature result: " + newFeatureResult);
            if (newFeatureResult == null) return null;
            Object handleValue = field(newFeatureResult, "feature_handle");
            if (!(handleValue instanceof Number) || ((Number) handleValue).intValue() < 0) {
                Log.e(TAG, "feature was refused: " + newFeatureResult);
                return null;
            }
            int handle = ((Number) handleValue).intValue();

            Object run = newInstance("chesscom.explanation_engine.v1alpha.RunCall",
                new Class<?>[]{int.class, int.class, classFor("okio.ByteString")},
                new Object[]{handle, 1, emptyByteString()});
            Object runResult = exchange(send, receive, adapter, socket, apiCall(6, run));
            Log.i(TAG, "run result: " + runResult);

            int size = 64;
            long deadline = System.currentTimeMillis() + timeoutMs;
            long lastLog = System.currentTimeMillis();
            while (System.currentTimeMillis() < deadline) {
                Object update = newInstance("chesscom.explanation_engine.v1alpha.GetUpdateCall",
                    new Class<?>[]{int.class, long.class, int.class, int.class, classFor("okio.ByteString")},
                    new Object[]{handle, 0xE4ED14L, size, 1, emptyByteString()});
                Object result = exchange(send, receive, adapter, socket, apiCall(1, update));
                if (result == null) return null;
                Object codeValue = field(result, "error_code");
                int code = codeValue instanceof Number ? ((Number) codeValue).intValue() : -99;
                if (code >= 0) {
                    Object bytes = field(result, "result_proto");
                    disposeSocket(send, receive, adapter, socket, handle);
                    Log.i(TAG, "feature " + featureId + " done in " + (System.currentTimeMillis() - started) + " ms");
                    return bytes == null ? new byte[0] : toBytes(bytes);
                }
                if (code == -2) { // TRY_LATER
                    Thread.sleep(20);
                    if (System.currentTimeMillis() - lastLog > 2000) {
                        Log.i(TAG, "still waiting for feature " + featureId);
                        lastLog = System.currentTimeMillis();
                    }
                    continue;
                }
                if (code == -3) { // NO_UPDATE_EXPECTED: the feature finished with nothing to return
                    Log.i(TAG, "feature " + featureId + " finished with no update");
                    disposeSocket(send, receive, adapter, socket, handle);
                    return new byte[0];
                }
                if (code <= -5) {
                    // The engine reports "buffer too small" as the negated required size, which
                    // is not limited to the 64-byte page: a review answer needs much more.
                    size = -code;
                    continue;
                }
                Object failedProto = field(result, "result_proto");
                if (failedProto != null) {
                    try {
                        byte[] raw = toBytes(failedProto);
                        if (raw.length > 0) {
                            String text = new String(raw, "UTF-8");
                            boolean printable = text.chars().allMatch(c -> c >= 32 || c == '\n' || c == '\t');
                            Log.e(TAG, "update error " + code + " proto (" + raw.length + "): "
                                + (printable ? text : hex(raw)));
                        } else {
                            Log.e(TAG, "update error " + code + ": <empty proto>");
                        }
                    } catch (Throwable ignored) {
                        Log.e(TAG, "update error " + code + ": <unreadable proto>");
                    }
                } else {
                    Log.e(TAG, "update error " + code + ": " + lastError(send, receive, adapter, socket));
                }
                disposeSocket(send, receive, adapter, socket, handle);
                return null;
            }
            disposeSocket(send, receive, adapter, socket, handle);
            Log.e(TAG, "feature update timed out");
            return null;
        }
    }

    /** One played move as chess.com's Move message (from and to squares are enough). */
    private static Object chessMove(String uci) {
        if (uci == null || uci.length() < 4) return null;
        try {
            Object from = square(uci.substring(0, 2));
            Object to = square(uci.substring(2, 4));
            if (from == null || to == null) return null;
            Object promotion = null;
            if (uci.length() > 4) {
                switch (Character.toLowerCase(uci.charAt(4))) {
                    case 'q': promotion = enumConstant("chesscom.chess.v1.PromotionPieceType", "PROMOTION_PIECE_TYPE_QUEEN"); break;
                    case 'r': promotion = enumConstant("chesscom.chess.v1.PromotionPieceType", "PROMOTION_PIECE_TYPE_ROOK"); break;
                    case 'b': promotion = enumConstant("chesscom.chess.v1.PromotionPieceType", "PROMOTION_PIECE_TYPE_BISHOP"); break;
                    case 'n': promotion = enumConstant("chesscom.chess.v1.PromotionPieceType", "PROMOTION_PIECE_TYPE_KNIGHT"); break;
                    default: break;
                }
            }
            Object castling = null;
            String key = uci.substring(0, 4);
            if (key.equals("e1g1")) castling = castling("e1", "g1", "h1", "f1");
            else if (key.equals("e1c1")) castling = castling("e1", "c1", "a1", "d1");
            else if (key.equals("e8g8")) castling = castling("e8", "g8", "h8", "f8");
            else if (key.equals("e8c8")) castling = castling("e8", "c8", "a8", "d8");
            return newInstance("chesscom.chess.v1.Move",
                new Class<?>[]{classFor("chesscom.chess.v1.Square"), classFor("chesscom.chess.v1.Square"),
                    classFor("chesscom.chess.v1.PromotionPieceType"), Integer.class,
                    classFor("chesscom.chess.v1.CastlingDetails"), Integer.class,
                    classFor("chesscom.chess.v1.PieceType"), java.time.Duration.class,
                    classFor("okio.ByteString")},
                new Object[]{from, to, promotion, null, castling, null, null, null, emptyByteString()});
        } catch (Throwable t) {
            Log.w(TAG, "could not build move " + uci + ": " + t);
            return null;
        }
    }

    private static Object square(String name) throws Exception {
        String constant = "SQUARE_" + Character.toUpperCase(name.charAt(0)) + name.charAt(1);
        return enumConstant("chesscom.chess.v1.Square", constant);
    }

    private static Object castling(String kingFrom, String kingTo, String rookFrom, String rookTo) throws Exception {
        Class<?> square = classFor("chesscom.chess.v1.Square");
        return newInstance("chesscom.chess.v1.CastlingDetails",
            new Class<?>[]{square, square, square, square, classFor("okio.ByteString")},
            new Object[]{square(kingFrom), square(kingTo), square(rookFrom), square(rookTo), emptyByteString()});
    }

    private static String lastError(Method send, Method receive, Object adapter, Object socket) {
        try {
            Object call = newInstance("chesscom.explanation_engine.v1alpha.GetLastErrorCall", new Class<?>[0], new Object[0]);
            Object payload = exchange(send, receive, adapter, socket, apiCall(8, call));
            Object error = field(payload, "error");
            return error == null ? null : String.valueOf(error);
        } catch (Throwable t) {
            return null;
        }
    }

    /** Opens the CEE sidecar socket the same way the app's wrapper does, and keeps it there. */
    private static Object connect(Object wrapper) {
        try {
            String path = (String) field(wrapper, "a");
            if (path == null || path.isEmpty()) return null;
            Log.i(TAG, "connecting CEE socket " + path);
            LocalSocketAddress address = path.contains("@")
                ? new LocalSocketAddress(path.substring(path.indexOf('@') + 1), LocalSocketAddress.Namespace.ABSTRACT)
                : new LocalSocketAddress(path, LocalSocketAddress.Namespace.FILESYSTEM);
            LocalSocket socket = new LocalSocket();
            try {
                socket.connect(address);
            } catch (java.io.IOException refused) {
                Log.w(TAG, "CEE socket refused (" + refused.getMessage() + "); starting the sidecar");
                if (!startSidecar(path)) return null;
                boolean connected = false;
                for (int attempt = 0; attempt < 40 && !connected; attempt++) {
                    try {
                        Thread.sleep(100);
                        socket = new LocalSocket();
                        socket.connect(address);
                        connected = true;
                    } catch (java.io.IOException ignored) {
                        // Not listening yet.
                    }
                }
                if (!connected) {
                    Log.e(TAG, "the CEE sidecar did not start listening");
                    return null;
                }
            }
            setField(wrapper, "c", socket);
            Log.i(TAG, "CEE socket connected");
            return socket;
        } catch (Throwable t) {
            Log.e(TAG, "CEE socket connect failed", t);
            return null;
        }
    }

    /** Starts the app's own cee-driver binary for this socket, like CeeSidecarProcess does. */
    private static boolean startSidecar(String socketName) {
        try {
            android.content.Context context = app.noam.extension.chesscom.Utils.context();
            if (context == null) return false;
            java.io.File directory = new java.io.File(context.getApplicationInfo().nativeLibraryDir);
            java.io.File driver = new java.io.File(directory, "libcee_driver.so");
            if (!driver.isFile()) {
                Log.e(TAG, "cee-driver binary not found at " + driver);
                return false;
            }
            ProcessBuilder builder = new ProcessBuilder(
                driver.getAbsolutePath(), "--socket", socketName, "--liveness-timeout-seconds", "0");
            builder.environment().put("LD_LIBRARY_PATH", directory.getAbsolutePath());
            builder.redirectErrorStream(true);
            final Process process = builder.start();
            sidecar = process;
            sidecarInitialized = false;
            Thread drain = new Thread(() -> {
                try (java.io.BufferedReader reader = new java.io.BufferedReader(
                    new java.io.InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        Log.i("CeeDriver", line);
                    }
                } catch (Throwable ignored) {
                    // The driver exited.
                }
            }, "cee-driver-log");
            drain.setDaemon(true);
            drain.start();
            Log.i(TAG, "cee-driver started: " + driver);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "could not start the cee-driver", t);
            return false;
        }
    }

    private static volatile Process sidecar;
    private static volatile boolean sidecarInitialized;

    private static void setField(Object target, String name, Object value) {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                field.set(target, value);
                return;
            } catch (NoSuchFieldException ignored) {
                // Try the superclass.
            } catch (Throwable t) {
                Log.w(TAG, "set " + name + " failed: " + t);
                return;
            }
        }
    }

    private static void disposeSocket(Method send, Method receive, Object adapter, Object socket, int handle) {        try {
            Object dispose = newInstance("chesscom.explanation_engine.v1alpha.DisposeFeatureCall",
                new Class<?>[]{int.class, classFor("okio.ByteString")},
                new Object[]{handle, emptyByteString()});
            exchange(send, receive, adapter, socket, apiCall(4, dispose));
        } catch (Throwable t) {
            Log.w(TAG, "dispose failed: " + t);
        }
    }

    /** Sends one call and returns the result's oneof payload (new_feature, run, get_update). */
    private static Object exchange(Method send, Method receive, Object adapter, Object socket, Object call) throws Throwable {
        send.invoke(null, socket, call);
        Object result = receive.invoke(null, socket, adapter);
        String error = (String) field(result, "err_msg");
        if (error != null && !error.isEmpty()) Log.w(TAG, "CEE said: " + error);
        for (String slot : new String[]{"new_feature", "run", "get_update", "init_with_opts", "init_", "dispose_feature", "stop", "get_last_error"}) {
            Object value = field(result, slot);
            if (value != null) return value;
        }
        return null;
    }

    private static Object apiCall(int slot, Object payload) throws Exception {
        Class<?> type = classFor("chesscom.explanation_engine.v1alpha.ApiCall");
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : type.getConstructors()) {
            if (candidate.getParameterCount() == 23) { constructor = candidate; break; }
        }
        if (constructor == null) throw new NoSuchMethodException("ApiCall constructor");
        Object[] arguments = new Object[23];
        arguments[0] = nextUid();
        arguments[slot] = payload;
        arguments[22] = emptyByteString();
        return constructor.newInstance(arguments);
    }

    private static synchronized int nextUid() {
        return ++uidCounter;
    }

    private static int uidCounter;

    /** ProtoAdapter.decode(byte[]) or decode(ByteString), whichever this build has. */
    private static Object decode(Object adapter, byte[] bytes) throws Exception {
        for (Method method : adapter.getClass().getMethods()) {
            if (!method.getName().equals("decode") || method.getParameterCount() != 1) continue;
            Class<?> parameter = method.getParameterTypes()[0];
            if (parameter == byte[].class) return method.invoke(adapter, (Object) bytes);
            if (parameter.getName().equals("okio.ByteString")) return method.invoke(adapter, byteString(bytes));
        }
        throw new NoSuchMethodException("ProtoAdapter.decode");
    }

    private static Object byteString(byte[] bytes) throws Exception {        Class<?> companion = classFor("okio.ByteString$a");
        for (Method method : companion.getMethods()) {
            if (method.getName().equals("e") && method.getParameterCount() == 1
                && method.getParameterTypes()[0] == byte[].class) {
                return method.invoke(null, (Object) bytes);
            }
        }
        throw new NoSuchMethodException("okio.ByteString.of");
    }

    private static byte[] toBytes(Object byteString) throws Exception {
        for (Method method : classFor("okio.ByteString").getMethods()) {
            if (method.getParameterCount() == 0 && method.getReturnType() == byte[].class) {
                return (byte[]) method.invoke(byteString);
            }
        }
        throw new NoSuchMethodException("okio.ByteString -> byte[]");
    }

    private static void dispose(Object wrapper, Method disposeFeature, int feature) {
        if (disposeFeature == null) return;
        try {
            disposeFeature.setAccessible(true);
            disposeFeature.invoke(wrapper, feature);
        } catch (Throwable t) {
            Log.w(TAG, "dispose failed: " + t);
        }
    }

    private static Method findMethod(Class<?> type, String name, Class<?>... parameters) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredMethod(name, parameters);
            } catch (NoSuchMethodException ignored) {
                // Try the superclass.
            }
        }
        return null;
    }

    private static java.util.Map<String, String> reviewOptions() {
        java.util.Map<String, String> options = new java.util.HashMap<>();
        options.put("HandleContinuations", "false");
        options.put("HandleContinuationsTimeMs", "60000");
        options.put("HandleContinuationsNodes", "5000000");
        options.put("HandleNullMoveContinuationsTimeMs", "200");
        options.put("HandleCharmInferences", "true");
        // The setting also travels in the free-form options map, which is where the review logic
        // reads flags like HandleContinuations from.
        options.put("ForceDisableInternalEngineSearches", "true");
        options.put("DisableInternalEngineSearches", "true");
        return options;
    }

    private static java.util.Map<String, String> plainReviewOptions() {
        java.util.Map<String, String> options = new java.util.HashMap<>();
        options.put("HandleContinuations", "false");
        return options;
    }

    /** Per-move coach lines the engine produced, filled by {@link #printReview}. */
    private static java.util.Map<Integer, java.util.List<Object>> lastSpeech = new java.util.HashMap<>();
    /** Per-move explain line, in the app's ExplainStep model, filled by {@link #printReview}. */
    private static java.util.Map<Integer, java.util.List<Object>> lastExplain = new java.util.HashMap<>();
    /** The engine's speech per 1-based ply and moveLan, kept when our line replaces its line. */
    private static java.util.Map<Integer, java.util.Map<String, Object>> lastExplainSpeech = new java.util.HashMap<>();

    /** The engine's explain line per 1-based ply, ready for the review screen's Explain panel. */
    static java.util.Map<Integer, java.util.List<Object>> lastExplainSteps() {
        return lastExplain;
    }

    /**
     * Runs the engine review for the finished Stockfish review and returns the coach lines it
     * produced, keyed by the 1-based ply. Empty when the engine is not reachable.
     */
    static java.util.Map<Integer, java.util.List<Object>> explain(
        Object repository, String pgn, String[] fens, String[] playedLans, ReviewData data) {
        lastSpeech = new java.util.HashMap<>();
        lastExplain = new java.util.HashMap<>();
        lastExplainSpeech = new java.util.HashMap<>();
        if (repository == null || pgn == null || data == null || data.plies == null) return lastSpeech;
        byte[] cached = readCache(pgn);
        if (cached != null) {
            printReview(cached);
            buildExplainLines(data, playedLans, fens);
            Log.i(TAG, "coach lines from cache: " + lastSpeech.size());
            return lastSpeech;
        }
        try {
            run(repository, pgn, fens, playedLans, data);
            buildExplainLines(data, playedLans, fens);
        } catch (Throwable t) {
            Log.e(TAG, "could not explain the review", t);
        }
        return lastSpeech;
    }

    private static java.io.File cacheFile(String pgn) {
        try {
            android.content.Context context = app.noam.extension.chesscom.Utils.context();
            java.io.File dir = context == null ? null : context.getExternalFilesDir(null);
            if (dir == null) return null;
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("MD5");
            byte[] hash = digest.digest((pgn + "|" + coachTextId() + "|" + coachLocale()
                + "|" + userColorName()).getBytes("UTF-8"));
            StringBuilder name = new StringBuilder("cee-review-");
            for (byte b : hash) name.append(String.format("%02x", b));
            return new java.io.File(dir, name.append(".bin").toString());
        } catch (Throwable t) {
            return null;
        }
    }

    private static byte[] readCache(String pgn) {
        java.io.File file = cacheFile(pgn);
        if (file == null || !file.isFile()) return null;
        try (java.io.FileInputStream in = new java.io.FileInputStream(file)) {
            byte[] bytes = new byte[(int) file.length()];
            int offset = 0;
            while (offset < bytes.length) {
                int read = in.read(bytes, offset, bytes.length - offset);
                if (read < 0) break;
                offset += read;
            }
            return bytes;
        } catch (Throwable t) {
            return null;
        }
    }

    private static void writeCache(String pgn, byte[] response) {
        java.io.File file = cacheFile(pgn);
        if (file == null) return;
        try (java.io.FileOutputStream out = new java.io.FileOutputStream(file)) {
            out.write(response);
        } catch (Throwable t) {
            Log.w(TAG, "could not cache the coach lines", t);
        }
    }

    /** The app's own sentence model, built from one engine sentence. */
    private static java.util.List<Object> speechSentences(Object speech) {
        java.util.List<Object> result = new java.util.ArrayList<>();
        if (speech == null) return result;
        Object sentences = field(speech, "sentences");
        if (!(sentences instanceof List)) return result;
        for (Object sentence : (List<?>) sentences) {
            java.util.List<String> words = new java.util.ArrayList<>();
            Object fragments = field(sentence, "sentence_fragments");
            if (fragments instanceof List) {
                for (Object fragment : (List<?>) fragments) {
                    Object value = field(fragment, "fragment");
                    if (value instanceof String) words.add((String) value);
                }
            }
            Object hash = field(sentence, "audio_url_hash");
            try {
                result.add(newInstance("com.chess.compengine.entities.SpeechSentence",
                    new Class<?>[]{String.class, int.class, List.class, List.class, List.class},
                    new Object[]{hash instanceof String ? hash : null, -1, words,
                        new java.util.ArrayList<>(), new java.util.ArrayList<>()}));
            } catch (Throwable t) {
                Log.w(TAG, "could not build a speech sentence: " + t);
            }
        }
        return result;
    }

    private static void printReview(byte[] response) {
        lastSpeech = new java.util.HashMap<>();
        lastExplain = new java.util.HashMap<>();
        lastExplainSpeech = new java.util.HashMap<>();
        try {
            Object adapter = staticField("chesscom.explanation_engine.v1.GameReviewResponse", "ADAPTER");
            Object decoded = decode(adapter, response);
            Object gameReview = field(decoded, "game_review");
            Object review = gameReview == null ? null : field(gameReview, "review");
            if (review == null) {
                Log.w(TAG, "the review has no body");
                return;
            }
            Object moves = field(review, "played_moves");
            if (moves instanceof List) {
                Log.i(TAG, "reviewed moves: " + ((List<?>) moves).size());
                int index = 0;
                for (Object played : (List<?>) moves) {
                    index++;
                    Object move = field(played, "played_move");
                    Object speech = move == null ? null : field(move, "speech");
                    java.util.List<Object> sentences = speechSentences(speech);
                    if (!sentences.isEmpty()) lastSpeech.put(index, sentences);
                    java.util.List<Object> explanation = explainSteps(played);
                    if (!explanation.isEmpty()) lastExplain.put(index, explanation);
                    // Keep the engine's speech per move: our own line replaces its line, but the
                    // sentences for the moves it did explain are still useful.
                    java.util.Map<String, Object> speechByMove = new java.util.HashMap<>();
                    Object explainLine = field(played, "explain_line");
                    if (explainLine instanceof List) {
                        for (Object item : (List<?>) explainLine) {
                            Object itemMove = field(item, "played_move");
                            Object itemChessMove = itemMove == null ? null : field(itemMove, "move");
                            String itemLan = itemChessMove == null ? null : lanOf(itemChessMove);
                            Object itemSpeech = itemMove == null ? null : field(itemMove, "speech");
                            if (itemLan != null && itemSpeech != null) speechByMove.put(itemLan, itemSpeech);
                        }
                    }
                    lastExplainSpeech.put(index, speechByMove);
                }
            }
            Object summary = field(review, "game_summary");
            if (summary != null) Log.i(TAG, "game summary: " + summary);
        } catch (Throwable t) {
            Log.e(TAG, "could not read the review", t);
        }
    }

    private static String lanOf(Object chessMove) {
        try {
            Method method = findMethod(classFor("com.chess.compengine.mappers.b"), "j",
                classFor("chesscom.chess.v1.Move"));
            Object lan = method == null ? null : method.invoke(null, chessMove);
            return lan instanceof String ? (String) lan : null;
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * The engine's explain line for one played move, mapped into the app's ExplainStep model with
     * the app's own mapper. The review screen builds the Explain panel only from those steps, so
     * without them the button has nothing to open. Empty when the engine supplied no line.
     */
    private static java.util.List<Object> explainSteps(Object played) {
        try {
            Object move = field(played, "played_move");
            Object raw = move == null ? null : field(move, "move");
            if (raw == null) return java.util.Collections.emptyList();
            String lan = lanOf(raw);
            if (lan == null || lan.isEmpty()) return java.util.Collections.emptyList();
            Method toSteps = findMethod(classFor("com.chess.compengine.mappers.a"), "g",
                classFor("chesscom.explanation_engine.v1.PlayedMove"), String.class);
            Object steps = toSteps == null ? null : toSteps.invoke(null, played, lan);
            if (!(steps instanceof List)) return java.util.Collections.emptyList();
            @SuppressWarnings("unchecked")
            java.util.List<Object> typed = (java.util.List<Object>) steps;
            return typed;
        } catch (Throwable t) {
            Log.w(TAG, "could not build the explain line: " + t);
            return java.util.Collections.emptyList();
        }
    }

    /**
     * Our own explain line for every played move: the move plus the engine's continuation
     * ({@code ply.lineAfter}, the refutation). The native engine builds its own line from its own
     * search and ignores the lines we feed it, so its explain_line is replaced here. Speech for a
     * move is kept when the engine explained that move; the rest is left without a sentence.
     */
    private static void buildExplainLines(ReviewData data, String[] playedLans, String[] fens) {
        lastExplain = new java.util.HashMap<>();
        if (data == null || data.plies == null || playedLans == null) return;
        for (int i = 0; i < data.plies.length && i < playedLans.length; i++) {
            ReviewData.Ply ply = data.plies[i];
            String played = playedLans[i];
            if (ply == null || played == null || played.isEmpty()) continue;
            java.util.List<String> line = new java.util.ArrayList<>();
            line.add(played);
            for (int k = 0; k < ply.lineAfter.size() && line.size() < PV_LIMIT; k++) {
                line.add(ply.lineAfter.get(k));
            }
            java.util.Map<String, Object> speechByMove =
                lastExplainSpeech.getOrDefault(i + 1, java.util.Collections.emptyMap());
            java.util.List<Object> steps = new java.util.ArrayList<>();
            for (int k = 0; k < line.size(); k++) {
                String lan = line.get(k);
                Object speech = speechByMove.get(lan);
                java.util.List<Object> sentences = speechSentences(speech);
                Float score = k == 0 ? ply.scoreAfter : null;
                Integer mate = k == 0 && ply.mateAfter != 0 ? ply.mateAfter : null;
                try {
                    steps.add(newInstance(
                        "com.chess.compengine.entities.AnalyzedGameData$AnalyzedPosition$ExplainStep",
                        new Class<?>[]{String.class, List.class, Float.class, Integer.class, String.class},
                        new Object[]{lan, sentences, score, mate, null}));
                } catch (Throwable t) {
                    Log.w(TAG, "could not build an explain step: " + t);
                }
            }
            if (!steps.isEmpty()) lastExplain.put(i + 1, steps);
        }
        Log.i(TAG, "our explain lines: " + lastExplain.size());
    }

    // Tiny protobuf writer

    private static byte[] messageField(int field, byte[] value) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writeVarint(out, (field << 3) | 2);
        writeVarint(out, value.length);
        out.write(value);
        return out.toByteArray();
    }

    private static byte[] utf8Field(int field, String value) throws Exception {
        if (value == null || value.isEmpty()) return new byte[0];
        return messageField(field, value.getBytes("UTF-8"));
    }

    private static byte[] varintField(int field, long value) throws Exception {        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writeVarint(out, field << 3);
        writeVarint(out, value);
        return out.toByteArray();
    }

    private static void writeVarint(ByteArrayOutputStream out, long value) {        while ((value & ~0x7FL) != 0) {
            out.write((int) ((value & 0x7F) | 0x80));
            value >>>= 7;
        }
        out.write((int) value);
    }

    private static byte[] concat(byte[]... parts) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (byte[] part : parts) out.write(part);
        return out.toByteArray();
    }

    private static String hex(byte[] bytes) {
        StringBuilder text = new StringBuilder(bytes.length * 2);
        for (int i = 0; i < bytes.length && i < 512; i++) {
            text.append(String.format("%02x", bytes[i]));
        }
        return text.toString();
    }

    // Reflection helpers

    private static Object field(Object target, String name) {
        if (target == null) return null;
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field f = type.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException ignored) {
                // Try the superclass.
            } catch (Throwable t) {
                Log.w(TAG, "field " + name + " failed: " + t);
                return null;
            }
        }
        return null;
    }

    private static Object lazy(Object target, String name) {
        Object value = field(target, name);
        if (value instanceof kotlin.Lazy) {
            try {
                return ((kotlin.Lazy<?>) value).getValue();
            } catch (Throwable t) {
                Log.e(TAG, "Lazy " + name + " failed", t);
            }
        }
        return null;
    }

    private static Object invoke(Object target, String name, Object... args) throws Exception {
        for (Method method : target.getClass().getMethods()) {
            if (!method.getName().equals(name) || method.getParameterCount() != args.length) continue;
            try {
                return method.invoke(target, args);
            } catch (java.lang.reflect.InvocationTargetException e) {
                Throwable cause = e.getCause() != null ? e.getCause() : e;
                if (cause instanceof Exception) throw (Exception) cause;
                throw new RuntimeException(cause);
            }
        }
        throw new NoSuchMethodException(name + " on " + target.getClass());
    }

    private static Object newInstance(String className, Class<?>[] types, Object[] args) throws Exception {
        Class<?> type = classFor(className);
        Constructor<?> constructor = type.getConstructor(types);
        return constructor.newInstance(args);
    }

    private static Object staticField(String className, String name) throws Exception {
        Field field = classFor(className).getField(name);
        field.setAccessible(true);
        return field.get(null);
    }

    /** An empty okio ByteString, under whatever name this build's (obfuscated) okio uses. */
    private static Object emptyByteString() throws Exception {
        Class<?> type = classFor("okio.ByteString");
        for (Field field : type.getFields()) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers()) && field.getType() == type) {
                field.setAccessible(true);
                Object value = field.get(null);
                if (value != null) return value; // the first one is EMPTY
            }
        }
        for (Field field : type.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers()) && field.getType() == type) {
                field.setAccessible(true);
                Object value = field.get(null);
                if (value != null) return value;
            }
        }
        Class<?> companion = classFor("okio.ByteString$a");
        for (Method method : companion.getMethods()) {
            if (method.getName().equals("e") && method.getParameterCount() == 1
                && method.getParameterTypes()[0] == byte[].class) {
                return method.invoke(null, (Object) new byte[0]);
            }
        }
        throw new NoSuchFieldException("okio.ByteString.EMPTY");
    }

    private static Object enumConstant(String className, String name) throws Exception {
        for (Object constant : classFor(className).getEnumConstants()) {
            if (((Enum<?>) constant).name().equals(name)) return constant;
        }
        throw new NoSuchFieldException(className + "." + name);
    }

    private static int featureId(String name) throws Exception {
        Object constant = enumConstant("chesscom.explanation_engine.v1.FeatureId", name);
        return ((Number) invoke(constant, "getValue")).intValue();
    }

    private static Class<?> classFor(String name) throws ClassNotFoundException {
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException first) {
            android.content.Context context = app.noam.extension.chesscom.Utils.context();
            if (context != null) return context.getClassLoader().loadClass(name);
            throw first;
        }
    }

}
