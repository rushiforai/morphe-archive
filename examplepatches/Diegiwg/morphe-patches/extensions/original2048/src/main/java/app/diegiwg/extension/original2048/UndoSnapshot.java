package app.diegiwg.extension.original2048;

/**
 * Immutable snapshot of the game state before a move.
 *
 * Fields are public so the injected smali code can read them directly.
 */
public final class UndoSnapshot {
    public final int rows;
    public final int cols;
    public final int[] grid;
    public final long score;
    public final int gameState;

    public UndoSnapshot(int rows, int cols, int[] grid, long score, int gameState) {
        this.rows = rows;
        this.cols = cols;
        this.grid = grid;
        this.score = score;
        this.gameState = gameState;
    }
}
