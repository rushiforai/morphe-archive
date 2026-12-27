package io.github.slyakotdev.extension.unolingo;

import android.app.Activity;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Map;

/** Session history lives on the board, never in a static activity reference. */
public final class Moves {
    private static boolean autosave;
    private final Object game;
    private final View board;
    private final Button undoButton, redoButton;
    private final ArrayDeque<Position> undo = new ArrayDeque<>(), redo = new ArrayDeque<>();
    private Position current;

    public static void enableAutosave() {
        autosave = true;
    }

    private static Field field(Object owner, String name) throws ReflectiveOperationException {
        Field f = owner.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    private static final class Position {
        final char[] letters, audited;

        Position(Object game) throws ReflectiveOperationException {
            letters = ((char[]) field(game, "mMoves").get(game)).clone();
            audited = ((char[]) field(game, "mAudited").get(game)).clone();
        }

        boolean same(Position other) {
            return Arrays.equals(letters, other.letters) && Arrays.equals(audited, other.audited);
        }
    }

    public static void attach(Activity activity) {
        View board = activity.findViewById(Puzzles.id(activity, "unolingo_game"));
        if (board == null || board.getTag() instanceof Moves) return;
        try {
            Object game = field(board, "mGame").get(board);
            if (game != null) board.setTag(new Moves(activity, board, game));
        } catch (ReflectiveOperationException e) {
            Log.e("UnolingoMoves", "Cannot attach history", e);
        }
    }

    private Moves(Activity a, View board, Object game) throws ReflectiveOperationException {
        this.game = game;
        this.board = board;
        current = new Position(game);
        View logo = a.findViewById(Puzzles.id(a, "title_image"));
        LinearLayout row = Puzzles.toolbar(logo);
        logo.setVisibility(View.GONE);
        undoButton = Puzzles.button(row, "Undo", v -> restore(undo, redo));
        redoButton = Puzzles.button(row, "Redo", v -> restore(redo, undo));
        updateButtons();
    }

    private void updateButtons() {
        undoButton.setEnabled(!undo.isEmpty());
        redoButton.setEnabled(!redo.isEmpty());
        undoButton.setAlpha(undoButton.isEnabled() ? 1f : 0.42f);
        redoButton.setAlpha(redoButton.isEnabled() ? 1f : 0.42f);
    }

    public static void changed(Object game) {
        try {
            int state = field(game, "mGameState").getInt(game);
            Activity a = (Activity) field(game, "mContext").get(game);
            View board = a.findViewById(Puzzles.id(a, "unolingo_game"));
            if (board != null && board.getTag() instanceof Moves) {
                Moves history = (Moves) board.getTag();
                Position next = new Position(game);
                if (state != 1) {
                    history.undo.clear();
                    history.redo.clear();
                } else if (!next.same(history.current)) {
                    if (history.undo.size() == 100) history.undo.removeLast();
                    history.undo.push(history.current);
                    history.redo.clear();
                }
                history.current = next;
                history.updateButtons();
            }
            if (autosave && state == 1) checkpoint(game);
        } catch (ReflectiveOperationException e) {
            Log.e("UnolingoMoves", "Cannot record move", e);
        }
    }

    // The stock pause() resets games during the five-second grace period. Snapshot
    // the active clock directly and let savePuzzleState choose puzzles vs scores.
    private static void checkpoint(Object game) throws ReflectiveOperationException {
        Field start = field(game, "mActiveFromTime");
        long from = start.getLong(game);
        if (from < 0) return;
        long now = SystemClock.uptimeMillis();
        Field elapsed = field(game, "mTime");
        elapsed.setLong(game, elapsed.getLong(game) + now - from);
        start.setLong(game, now);
        field(game, "mLastPlayed").setLong(game, System.currentTimeMillis());
        game.getClass().getMethod("savePuzzleState").invoke(game);
    }

    private void restore(ArrayDeque<Position> source, ArrayDeque<Position> destination) {
        if (source.isEmpty()) return;
        try {
            if (field(game, "mGameState").getInt(game) != 1) return;
            destination.push(current);
            current = source.pop();
            field(game, "mMoves").set(game, current.letters.clone());
            field(game, "mAudited").set(game, current.audited.clone());
            field(board, "mSelectedCell").setInt(board, -1);
            Object keyboard = field(board, "mKeyboard").get(board);
            Map<?, ?> keys = (Map<?, ?>) field(keyboard, "mKeyboardButtons").get(keyboard);
            String used = new String(current.letters);
            for (Map.Entry<?, ?> key : keys.entrySet()) {
                ((Button) key.getValue()).setEnabled(used.indexOf((Character) key.getKey()) < 0);
            }
            board.invalidate();
            updateButtons();
            if (autosave) checkpoint(game);
        } catch (ReflectiveOperationException e) {
            Log.e("UnolingoMoves", "Cannot restore move", e);
        }
    }
}
