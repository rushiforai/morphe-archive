package dev.hyzor.extension.chesscom.board;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.WeakHashMap;

import dev.hyzor.extension.chesscom.arrows.Arrows;

/**
 * The older board is a ChessBoardView with a PieceView child, whose own getParent() (a second one
 * next to View's) returns the board. Board views keep their real method names.
 */
public final class BoardViews {
    public static final String CHESS_BOARD_VIEW = "com.chess.chessboard.view.ChessBoardView";
    /** The older board's piece layer. */
    public static final String PIECE_VIEW = "com.chess.chessboard.view.viewlayers.PieceView";
    /** The newer board some screens use. */
    public static final String V2_BOARD = "com.chess.chessboard.v2.ChessBoardView";

    private static Method hostGetter;
    /** The newer board keeps its orientation behind an obfuscated getter: its setter reports it here. */
    private static final Map<View, Boolean> V2_FLIPPED = new WeakHashMap<>();

    private BoardViews() {}

    /** ChessBoardView.setFlipBoard and v2 ChessBoardView.setBoardFlipped. */
    public static void onFlipped(View board, boolean flipped) {
        if (board != null && V2_BOARD.equals(board.getClass().getName())) {
            synchronized (V2_FLIPPED) {
                V2_FLIPPED.put(board, flipped);
            }
        }
        Arrows.invalidateBoard(board);
    }

    /** The v2 piece layer is the v2 package's ViewGroup that takes setPiecesGraphics. */
    public static boolean isV2Pieces(View view) {
        if (view == null || !view.getClass().getName().startsWith("com.chess.chessboard.v2.")) return false;
        for (Method method : view.getClass().getDeclaredMethods()) {
            if ("setPiecesGraphics".equals(method.getName())) return true;
        }
        return false;
    }

    /** The classic board's moving piece is the viewlayer whose method takes an Animator. */
    private static boolean isAnimatedPiece(View view) {
        for (Method method : view.getClass().getDeclaredMethods()) {
            Class<?>[] parameters = method.getParameterTypes();
            if (parameters.length == 2 && parameters[1] == android.animation.Animator.class
                && method.getReturnType() == void.class) return true;
        }
        return false;
    }

    public static Object host(ViewGroup pieceView) {
        if (isV2Pieces(pieceView)) return pieceView.getParent();
        try {
            if (hostGetter == null) {
                for (Method method : pieceView.getClass().getMethods()) {
                    if ("getParent".equals(method.getName()) && method.getParameterTypes().length == 0
                        && method.getReturnType() != ViewParent.class) {
                        hostGetter = method;
                    }
                }
            }
            return hostGetter == null ? null : hostGetter.invoke(pieceView);
        } catch (Throwable throwable) {
            return null;
        }
    }

    public static Object call(Object target, String name) {
        if (target == null) return null;
        try {
            return target.getClass().getMethod(name).invoke(target);
        } catch (Throwable throwable) {
            return null;
        }
    }

    public static boolean flip(Object board) {
        if (board != null && V2_BOARD.equals(board.getClass().getName())) {
            synchronized (V2_FLIPPED) {
                return Boolean.TRUE.equals(V2_FLIPPED.get(board));
            }
        }
        return Boolean.TRUE.equals(call(board, "getFlipBoard"));
    }

    /** The position the board shows (com.chess.chessboard.a), or null. */
    public static Object position(Object board) {
        return call(board, "getBoard");
    }

    public static float squareSize(Object board, View fallback) {
        Object size = call(call(board, "getDrawDelegate"), "getSquareSize");
        if (!(size instanceof Float)) size = call(board, "getSquareSize");
        if (size instanceof Float && (Float) size > 0) return (Float) size;
        return fallback == null ? 0 : fallback.getWidth() / 8f;
    }

    /** Index for a layer that must sit above the resting pieces but under the moving ones. */
    public static int indexUnderMovingPieces(ViewGroup pieceView) {
        for (int i = 0; i < pieceView.getChildCount(); i++) {
            if (isAnimatedPiece(pieceView.getChildAt(i))) return i;
        }
        return pieceView.getChildCount();
    }

    /** Keeps a layer the size of the piece view (which only lays out its own children). */
    public static void fill(ViewGroup pieceView, View layer) {
        pieceView.addOnLayoutChangeListener((view, left, top, right, bottom, ol, ot, or, ob) ->
            layer.layout(0, 0, right - left, bottom - top));
        if (pieceView.getWidth() > 0) layer.layout(0, 0, pieceView.getWidth(), pieceView.getHeight());
    }
}
