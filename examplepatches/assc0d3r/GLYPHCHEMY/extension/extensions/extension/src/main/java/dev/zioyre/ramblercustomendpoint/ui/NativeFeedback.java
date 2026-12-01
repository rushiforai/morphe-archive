package dev.zioyre.ramblercustomendpoint.ui;

/**
 * Drives Gboard's native Rambler UI through {@link NativeRamblerUi} and switches to the status
 * pill for the rest of the session the first time a native call fails. The two surfaces are never
 * visible together: before the pill is created the native UI is put back to {@code IDLING}, and
 * once the pill is active no further native calls are made.
 *
 * <p>Session mapping: CONNECTING → {@code WAITING} (header appears), LISTENING →
 * {@code LISTENING}, level → {@code speechLevel(0..100)}, PROCESSING → {@code PROCESSING},
 * FINISHED / CANCELLED / error → {@code IDLING} (header hidden). Messages are shown as Toasts
 * because the native error state would offer Google's "Retry" action.</p>
 */
public final class NativeFeedback implements DictationFeedback {
    public interface FallbackFactory {
        DictationFeedback create();
    }

    public interface Toaster {
        void show(String text);
    }

    /**
     * In-keyboard banner for errors and notices so they remain visible even when Android
     * suppresses {@link android.widget.Toast}s from an {@code InputMethodService}.
     */
    public interface ErrorBanner {
        boolean showError(String text);

        boolean showNotice(String text);

        void hide();
    }

    private final NativeRamblerUi ui;
    private final FallbackFactory fallbackFactory;
    private final Toaster toaster;
    private final ErrorBanner banner;
    private DictationFeedback fallback;
    private boolean driven;

    public NativeFeedback(NativeRamblerUi ui, FallbackFactory fallbackFactory, Toaster toaster) {
        this(ui, fallbackFactory, toaster, null);
    }

    public NativeFeedback(NativeRamblerUi ui, FallbackFactory fallbackFactory, Toaster toaster,
            ErrorBanner banner) {
        this.ui = ui;
        this.fallbackFactory = fallbackFactory;
        this.toaster = toaster;
        this.banner = banner;
    }

    /** The pill feedback once the native UI failed, else {@code null} (for tests). */
    public DictationFeedback fallbackForTesting() {
        return fallback;
    }

    @Override
    public void connecting() {
        hideBanner();
        if (fallback == null) {
            NativeRamblerUi.claim(this);
        }
        if (!drive(NativeRamblerUi.WAITING)) {
            fallback().connecting();
        }
    }

    @Override
    public void listening() {
        if (!drive(NativeRamblerUi.LISTENING)) {
            fallback().listening();
        }
    }

    @Override
    public void level(int level) {
        if (fallback != null) {
            fallback.level(level);
            return;
        }
        if (driven && NativeRamblerUi.isOwner(this)) {
            ui.setLevel(level); // Optional visual: a failure here never hides the header.
        }
    }

    @Override
    public void preview(String text) {
        if (fallback != null) {
            fallback.preview(text);
        }
        // The native header has no transcript preview; partials stay out of the editor.
    }

    @Override
    public void processing() {
        if (!drive(NativeRamblerUi.PROCESSING)) {
            fallback().processing();
        }
    }

    @Override
    public void finished() {
        if (fallback != null) {
            fallback.finished();
            return;
        }
        dismiss();
    }

    @Override
    public void cancelled() {
        if (fallback != null) {
            fallback.cancelled();
            return;
        }
        dismiss(); // Like stock Rambler: closing just hides the header.
    }

    @Override
    public void notice(String text) {
        if (fallback != null) {
            fallback.notice(text);
            return;
        }
        dismiss();
        if (!showNoticeBanner(text)) {
            toast(text);
        }
    }

    @Override
    public void error(String text) {
        if (fallback != null) {
            fallback.error(text);
            return;
        }
        dismiss();
        if (!showErrorBanner(text)) {
            toast(text);
        }
    }

    @Override
    public boolean isNative() {
        return fallback == null;
    }

    /** @return true if the native UI accepted {@code state}; false → caller uses the fallback. */
    private boolean drive(String state) {
        if (fallback != null) {
            return false;
        }
        if (!NativeRamblerUi.isOwner(this)) {
            return true; // A newer session owns the header: stay silent, never steal it back.
        }
        if (ui.setState(state)) {
            driven = true;
            return true;
        }
        switchToFallback();
        return false;
    }

    private void dismiss() {
        if (driven && NativeRamblerUi.isOwner(this)) {
            ui.setState(NativeRamblerUi.IDLING);
        }
        driven = false;
    }

    private DictationFeedback fallback() {
        if (fallback == null) {
            switchToFallback();
        }
        return fallback;
    }

    private void switchToFallback() {
        if (fallback != null) {
            return;
        }
        if (driven) {
            ui.setState(NativeRamblerUi.IDLING); // best effort: never show both surfaces
            driven = false;
        }
        DictationFeedback f = null;
        try {
            f = fallbackFactory == null ? null : fallbackFactory.create();
        } catch (Throwable ignored) {
            // fall through to a no-op surface
        }
        fallback = f != null ? f : new OverlayFeedback(null, false);
    }

    private boolean showErrorBanner(String text) {
        if (banner == null || text == null || text.isEmpty()) {
            return false;
        }
        try {
            return banner.showError(text);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private boolean showNoticeBanner(String text) {
        if (banner == null || text == null || text.isEmpty()) {
            return false;
        }
        try {
            return banner.showNotice(text);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void hideBanner() {
        if (banner == null) {
            return;
        }
        try {
            banner.hide();
        } catch (Throwable ignored) {
            // Best effort.
        }
    }

    private void toast(String text) {
        if (toaster == null || text == null || text.isEmpty()) {
            return;
        }
        try {
            toaster.show(text);
        } catch (Throwable ignored) {
            // Best effort.
        }
    }
}
