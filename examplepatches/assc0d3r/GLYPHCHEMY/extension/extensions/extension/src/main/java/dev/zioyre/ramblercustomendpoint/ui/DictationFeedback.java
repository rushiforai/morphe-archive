package dev.zioyre.ramblercustomendpoint.ui;

/**
 * What the user sees while a custom-endpoint dictation runs. {@link NativeFeedback} drives
 * Gboard's own Rambler header; {@link OverlayFeedback} draws the fallback status pill. All calls
 * arrive on the thread {@code SessionController} runs on (Gboard's main thread in production).
 */
public interface DictationFeedback {
    void connecting();

    void listening();

    /** Speech level 0–100. */
    void level(int level);

    /** Latest streaming partial (never written into the editor). */
    void preview(String text);

    void processing();

    void finished();

    void cancelled();

    /** Status-level notice such as "No speech detected"; ends the visible session UI. */
    void notice(String text);

    /** User-visible error; always shown, ends the visible session UI. */
    void error(String text);

    /** True while Gboard's native Rambler UI (not the pill) is the active surface. */
    boolean isNative();
}
