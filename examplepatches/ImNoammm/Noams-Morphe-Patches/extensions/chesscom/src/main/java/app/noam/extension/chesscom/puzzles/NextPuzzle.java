package app.noam.extension.chesscom.puzzles;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;

import app.noam.extension.chesscom.Features;
import app.noam.extension.chesscom.Utils;
import app.noam.extension.chesscom.lichesspuzzle.LichessPuzzles;

/** Presses the puzzle screen's Next shortly after a puzzle is solved, as Lichess can. */
public final class NextPuzzle {
    /** Long enough to see that the puzzle is solved and what it did to the rating. */
    private static final long DELAY = 1500;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Runnable NEXT = NextPuzzle::next;

    private NextPuzzle() {}

    /** The Next button's action on the puzzle screen, whose name the patch fills in. */
    private static String nextAction() { return ""; }

    public static void onFinished(boolean solved) {
        stay();
        if (solved && Features.isEnabled(Features.NEXT_PUZZLE)) MAIN.postDelayed(NEXT, DELAY);
    }

    /** The screen was touched: the puzzle on it stays. */
    public static void stay() {
        MAIN.removeCallbacks(NEXT);
    }

    private static void next() {
        Activity screen = Utils.resumedActivity();
        if (screen == null || !LichessPuzzles.isPuzzle(screen)) return;
        try {
            screen.getClass().getMethod(nextAction()).invoke(screen);
        } catch (Throwable throwable) {
            Utils.logError("Next puzzle failed", throwable);
        }
    }
}
