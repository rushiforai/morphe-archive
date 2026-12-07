/*
 * Derived from hyzor/hyzor-morphe-patches, quwi26/Quwis-Patches, and PrathxmOp/Prathxm-Patches (GPL-3.0),
 * adapted for KazeXor Chess X0R.
 */
package app.zaxor.extension.chess.arrows;

import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.zaxor.extension.chess.ChessI18n;
import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.Utils;
import app.zaxor.extension.chess.board.Board;
import app.zaxor.extension.chess.board.BoardViews;
import app.zaxor.extension.chess.board.Coordinates;
import app.zaxor.extension.chess.board.Speech;
import app.zaxor.extension.chess.stockfish.Analysis;

/**
 * Manual user-drawn planning arrows & marked squares (like Chess.com web right-click),
 * plus board overlay host for All-Square Coordinates and Post-Game Stockfish arrows/eval bar.
 */
public final class Arrows {
    static final int ARROW_COLOR = 0xCCFFAA00;
    static final int SQUARE_COLOR = 0xCCEB6150;

    static final class Marks {
        final List<int[]> arrows = new ArrayList<>();
        final Set<Integer> squares = new LinkedHashSet<>();
        final List<WeakReference<View>> layers = new ArrayList<>();
        boolean drawing;
        int start = Board.NONE;
        int current = Board.NONE;
        int[][] engineMoves = new int[0][];
        float engineScore = Float.NaN;
        int engineMate;
        boolean engineOver;
        boolean engineWhiteTurn = true;

        boolean isEmpty() {
            return arrows.isEmpty() && squares.isEmpty();
        }

        void toggleArrow(int from, int to) {
            for (Iterator<int[]> iterator = arrows.iterator(); iterator.hasNext(); ) {
                int[] arrow = iterator.next();
                if (arrow[0] == from && arrow[1] == to) {
                    iterator.remove();
                    return;
                }
            }
            arrows.add(new int[]{from, to});
        }

        void toggleSquare(int square) {
            if (!squares.remove(square)) squares.add(square);
        }

        void invalidate() {
            for (Iterator<WeakReference<View>> iterator = layers.iterator(); iterator.hasNext(); ) {
                View layer = iterator.next().get();
                if (layer == null) iterator.remove();
                else layer.invalidate();
            }
        }
    }

    private static final Map<View, Marks> MARKS = new WeakHashMap<>();
    private static final List<WeakReference<ArrowsButton>> BUTTONS = new ArrayList<>();

    private Arrows() {}

    public static boolean enabled() {
        return Features.arrowsPatched() && Features.isEnabled(Features.ARROWS);
    }

    public static boolean gamesEnabled() {
        return enabled();
    }

    public static boolean reviewsEnabled() {
        return Features.arrowsReviewsPatched() && Features.isEnabled(Features.ARROWS_REVIEWS);
    }

    private static boolean layersWanted() {
        if (Features.isMasterPaused()) return false;
        return enabled() || reviewsEnabled() || Analysis.enabled() || Analysis.cloudEvalEnabled()
            || Coordinates.enabled() || Features.coordinatesPatched()
            || Features.stockfishPatched() || Features.cloudEvalPatched();
    }

    public static void invalidateAll() {
        for (Marks marks : MARKS.values()) {
            if (marks != null) marks.invalidate();
        }
    }

    public static void attachBoard(ViewGroup board) {
        if (board == null || !layersWanted()) return;
        for (int i = 0; i < board.getChildCount(); i++) {
            View child = board.getChildAt(i);
            if (child instanceof ViewGroup && BoardViews.isV2Pieces(child)) {
                attach((ViewGroup) child);
                return;
            }
        }
    }

    public static void attach(ViewGroup pieceView) {
        if (pieceView == null || !layersWanted()) return;
        try {
            Object host = BoardViews.host(pieceView);
            if (!(host instanceof View) || MARKS.containsKey(host)) return;
            View board = (View) host;
            Marks marks = new Marks();
            MarksLayer squares = new MarksLayer(pieceView, board, marks, false);
            MarksLayer arrows = new MarksLayer(pieceView, board, marks, true);
            pieceView.addView(squares, 0);
            pieceView.addView(arrows, BoardViews.indexUnderMovingPieces(pieceView));
            if (BoardViews.isV2Pieces(pieceView)) arrows.setZ(1f);
            BoardViews.fill(pieceView, squares);
            BoardViews.fill(pieceView, arrows);
            marks.layers.add(new WeakReference<>(squares));
            marks.layers.add(new WeakReference<>(arrows));
            MARKS.put(board, marks);
        } catch (Throwable throwable) {
            Utils.logError("Arrow layers failed", throwable);
        }
    }

    public static boolean onTouch(View board, MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN && Speech.speakCoordinates()) {
            Speech.speakSquare(squareAt(board, event.getX(), event.getY()));
        }
        Marks marks = MARKS.get(board);
        if (marks == null || !marks.drawing) return false;
        int square = squareAt(board, event.getX(), event.getY());
        ViewParent parent = board.getParent();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
                marks.start = square;
                marks.current = square;
                break;
            case MotionEvent.ACTION_MOVE:
                if (square != Board.NONE) marks.current = square;
                break;
            case MotionEvent.ACTION_UP:
                if (marks.start != Board.NONE && square != Board.NONE) {
                    if (square == marks.start) marks.toggleSquare(square);
                    else marks.toggleArrow(marks.start, square);
                }
            case MotionEvent.ACTION_CANCEL:
                if (parent != null) parent.requestDisallowInterceptTouchEvent(false);
                marks.start = Board.NONE;
                marks.current = Board.NONE;
                refreshButtons();
                break;
            default:
                break;
        }
        marks.invalidate();
        return true;
    }

    private static int squareAt(View board, float x, float y) {
        float size = BoardViews.squareSize(board, board);
        if (size <= 0 || x < 0 || y < 0) return Board.NONE;
        int column = (int) (x / size), row = (int) (y / size);
        if (column > 7 || row > 7) return Board.NONE;
        boolean flip = BoardViews.flip(board);
        int file = flip ? 7 - column : column;
        int rank = flip ? row : 7 - row;
        return file + 8 * rank;
    }

    public static void showEngine(View screen, int[][] moves, float score, int mate, boolean over) {
        showEngine(screen, moves, score, mate, over, true);
    }

    public static void showEngine(View screen, int[][] moves, float score, int mate, boolean over, boolean whiteTurn) {
        Marks marks = marksNear(screen);
        if (marks == null) return;
        marks.engineMoves = moves;
        marks.engineScore = score;
        marks.engineMate = mate;
        marks.engineOver = over;
        marks.engineWhiteTurn = whiteTurn;
        marks.invalidate();
    }

    public static void clearEngine(View screen) {
        Marks marks = marksNear(screen);
        if (marks == null || (marks.engineMoves.length == 0 && Float.isNaN(marks.engineScore) && marks.engineMate == 0)) return;
        marks.engineMoves = new int[0][];
        marks.engineScore = Float.NaN;
        marks.engineMate = 0;
        marks.invalidate();
    }

    static void register(ArrowsButton button) {
        BUTTONS.add(new WeakReference<>(button));
    }

    private static Marks marksNear(View view) {
        if (view == null) return null;
        View root = view.getRootView();
        Marks fallback = null;
        for (Map.Entry<View, Marks> entry : MARKS.entrySet()) {
            View board = entry.getKey();
            if (board == null || board.getRootView() != root) continue;
            if (board.isShown()) return entry.getValue();
            fallback = entry.getValue();
        }
        return fallback;
    }

    static boolean toggleDrawing(View button) {
        Marks marks = marksNear(button);
        if (marks == null) {
            Utils.toast(ChessI18n.t("Hãy mở bàn cờ trước", "Open a board first"));
            return false;
        }
        marks.drawing = !marks.drawing;
        marks.start = Board.NONE;
        marks.current = Board.NONE;
        marks.invalidate();
        refreshButtons();
        return true;
    }

    static void clear(View button) {
        Marks marks = marksNear(button);
        if (marks == null) return;
        marks.arrows.clear();
        marks.squares.clear();
        marks.invalidate();
        refreshButtons();
    }

    static boolean drawing(View button) {
        Marks marks = marksNear(button);
        return marks != null && marks.drawing;
    }

    static boolean hasMarks(View button) {
        Marks marks = marksNear(button);
        return marks != null && !marks.isEmpty();
    }

    private static void refreshButtons() {
        for (Iterator<WeakReference<ArrowsButton>> iterator = BUTTONS.iterator(); iterator.hasNext(); ) {
            ArrowsButton button = iterator.next().get();
            if (button == null) iterator.remove();
            else button.refresh();
        }
        ArrowsBar.changed();
    }
}
