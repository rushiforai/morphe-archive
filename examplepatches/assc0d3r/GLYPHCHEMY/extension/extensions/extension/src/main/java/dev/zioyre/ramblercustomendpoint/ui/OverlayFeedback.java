package dev.zioyre.ramblercustomendpoint.ui;

/** Fallback surface: our own floating status pill ({@link StatusOverlay}), as in v1.0.2. */
public final class OverlayFeedback implements DictationFeedback {
    private final StatusOverlay overlay;
    private final boolean showStatus;

    /**
     * @param showStatus the "status pill" setting; when off only errors are shown.
     */
    public OverlayFeedback(StatusOverlay overlay, boolean showStatus) {
        this.overlay = overlay;
        this.showStatus = showStatus;
    }

    @Override
    public void connecting() {
        if (overlay != null && showStatus) {
            overlay.show(StatusOverlay.Mode.CONNECTING, "Connecting…");
        }
    }

    @Override
    public void listening() {
        if (overlay != null && showStatus) {
            overlay.show(StatusOverlay.Mode.LISTENING, "Listening…");
        }
    }

    @Override
    public void level(int level) {
        if (overlay != null && showStatus) {
            overlay.setLevel(level);
        }
    }

    @Override
    public void preview(String text) {
        if (overlay != null && showStatus) {
            overlay.setPreview(text);
        }
    }

    @Override
    public void processing() {
        if (overlay != null && showStatus) {
            overlay.show(StatusOverlay.Mode.PROCESSING, "Processing…");
        }
    }

    @Override
    public void finished() {
        if (overlay != null && showStatus) {
            overlay.hide();
        }
    }

    @Override
    public void cancelled() {
        if (overlay != null && showStatus) {
            overlay.flash("Dictation cancelled", 1500);
        }
    }

    @Override
    public void notice(String text) {
        if (overlay != null && showStatus) {
            overlay.flash(text, 1500);
        }
    }

    @Override
    public void error(String text) {
        if (overlay != null) {
            if (!overlay.flashError(text, 5000)) {
                overlay.flash(text, 5000);
            }
        }
    }

    @Override
    public boolean isNative() {
        return false;
    }
}
