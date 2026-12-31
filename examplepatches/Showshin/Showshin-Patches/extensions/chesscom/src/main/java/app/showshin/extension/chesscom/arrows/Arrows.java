package app.showshin.extension.chesscom.arrows;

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

import app.showshin.extension.chesscom.Features;
import app.showshin.extension.chesscom.Utils;
import app.showshin.extension.chesscom.board.Board;
import app.showshin.extension.chesscom.board.BoardViews;
import app.showshin.extension.chesscom.stockfish.Analysis;

/**
 * Arrows and marked squares like the website's right-click ones. While drawing is on, a drag draws
 * an arrow and a tap marks a square; doing it again removes it.
 */
public final class Arrows {
    /** The website's defaults: orange arrows and red marked squares, both at 80 %. */
    static final int ARROW_COLOR = 0xCCFFAA00;
    static final int SQUARE_COLOR = 0xCCEB6150;

    static final class Marks {
        final List<int[]> arrows = new ArrayList<>();
        final Set<Integer> squares = new LinkedHashSet<>();
        final List<WeakReference<View>> layers = new ArrayList<>();
        boolean drawing;
        int start = Board.NONE;
        int current = Board.NONE;
        /** Stockfish's lines (from and to squares, best first) and score; NaN when there is none. */
        int[][] engineMoves = new int[0][];
        float engineScore = Float.NaN;
        int engineMate;
        boolean engineOver;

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

    public static boolean gamesEnabled() {
        return Features.arrowsPatched() && Features.isEnabled(Features.ARROWS);
    }

    public static boolean reviewsEnabled() {
        return Features.arrowsReviewsPatched() && Features.isEnabled(Features.ARROWS_REVIEWS);
    }

    /** The switch a bar's button follows: reviews for the review bars, games for the game bars. */
    static boolean featureEnabled(boolean reviews) {
        return reviews ? reviewsEnabled() : gamesEnabled();
    }

    /** Either feature: the board needs its marks layers even when only one of them is on. */
    public static boolean enabled() {
        return gamesEnabled() || reviewsEnabled();
    }

    /** The marks layers carry Stockfish's arrows, eval bar, and all-square coordinates too. */
    private static boolean layersWanted() {
        return enabled() || Analysis.enabled() || Features.coordinatesPatched();
    }

    public static void invalidateAll() {
        for (Marks marks : MARKS.values()) {
            if (marks != null) marks.invalidate();
        }
    }

    public static void invalidateBoard(View board) {
        if (board == null) return;
        Marks marks = MARKS.get(board);
        if (marks != null) marks.invalidate();
    }

    /** The newer (v2) board, once built: its piece view gets the marks layers. */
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

    /**
     * Gives the boards already in a window their marks layers. Screens whose board was built
     * before the patch's hook ran (or by a path the hook does not cover) reach the buttons without
     * marks otherwise, and Arrows answers "open a board first".
     */
    public static void attachShown(View view) {
        if (!layersWanted() || !(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (!(child instanceof ViewGroup)) continue;
            String name = child.getClass().getName();
            if (BoardViews.CHESS_BOARD_VIEW.equals(name) || BoardViews.V2_BOARD.equals(name)) {
                attachBoard((ViewGroup) child);
            }
            if (BoardViews.PIECE_VIEW.equals(name) || BoardViews.isV2Pieces(child)) {
                attach((ViewGroup) child);
            }
            attachShown(child);
        }
    }

    /** Called once a board's piece view has its layers: adds the marks layers. */
    public static void attach(ViewGroup pieceView) {
        if (pieceView == null || !layersWanted()) return;
        try {
            Object host = BoardViews.host(pieceView);
            if (!(host instanceof View) || MARKS.containsKey(host)) return;
            View board = (View) host;
            Marks marks = new Marks();
            MarksLayer squares = new MarksLayer(pieceView, board, marks, false);
            MarksLayer arrows = new MarksLayer(pieceView, board, marks, true);
            // Marked squares under the pieces; arrows over the resting pieces, as on the website.
            pieceView.addView(squares, 0);
            pieceView.addView(arrows, BoardViews.indexUnderMovingPieces(pieceView));
            // The v2 board adds its pieces later, on top; a higher Z keeps the arrows over them.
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

    /** ChessBoardView.onTouchEvent: true when the touch drew instead of reaching the board. */
    public static boolean onTouch(View board, MotionEvent event) {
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
                // Fall through: the gesture is over.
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

    /** Stockfish's result for the position on the board of {@code screen}. */
    public static void showEngine(View screen, int[][] moves, float score, int mate, boolean over) {
        Marks marks = marksNear(screen);
        if (marks == null) return;
        marks.engineMoves = moves;
        marks.engineScore = score;
        marks.engineMate = mate;
        marks.engineOver = over;
        marks.invalidate();
    }

    public static void clearEngine(View screen) {
        Marks marks = marksNear(screen);
        if (marks == null || (marks.engineMoves.length == 0 && Float.isNaN(marks.engineScore))) return;
        marks.engineMoves = new int[0][];
        marks.engineScore = Float.NaN;
        marks.invalidate();
    }

    /** Orientation of the board on {@code screen}, or null when no board is attached yet. */
    public static Boolean boardFlipped(View screen) {
        if (screen == null) return null;
        View root = screen.getRootView();
        View fallback = null;
        for (View board : MARKS.keySet()) {
            if (board == null || board.getRootView() != root) continue;
            if (board.isShown()) return BoardViews.flip(board);
            fallback = board;
        }
        return fallback == null ? null : BoardViews.flip(fallback);
    }

    static void register(ArrowsButton button) {
        BUTTONS.add(new WeakReference<>(button));
    }

    /** The board on the same screen as {@code view}. */
    private static Marks marksNear(View view) {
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

    /** Switches the board between moving pieces and drawing; false when there is no board. */
    static boolean toggleDrawing(View button) {
        Marks marks = marksNear(button);
        if (marks == null) {
            attachShown(button.getRootView());
            marks = marksNear(button);
        }
        if (marks == null) {
            Utils.toast("Open a board first");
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
