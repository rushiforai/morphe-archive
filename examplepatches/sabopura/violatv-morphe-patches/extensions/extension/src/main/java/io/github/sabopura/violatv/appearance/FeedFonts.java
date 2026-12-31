package io.github.sabopura.violatv.appearance;

import android.view.View;

import io.github.sabopura.violatv.core.ByIdentity;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.OnWindow;

/** React replaces Home rows without a window layout. Check the mounted labels after a burst
 * of frames, without requesting more frames or keeping a detached pager alive. */
final class FeedFonts implements View.OnAttachStateChangeListener, Runnable {
    private static final ByIdentity<Boolean> WATCHED = new ByIdentity<>();

    static void watch(View pager) {
        try {
            if (pager.isAttachedToWindow() && WATCHED.get(pager) == null) new FeedFonts(pager);
        } catch (Throwable error) {
            Guard.failed(Features.INTERFACE_CUSTOM_FONTS, error);
        }
    }

    private final View pager;
    private final OnWindow frames;
    private boolean pending;
    private boolean stopped;

    private FeedFonts(View pager) {
        this.pager = pager;
        frames = OnWindow.preDraw(pager, () -> {
            try {
                if (!stopped && !pending && pager.isShown()) pending = pager.postDelayed(this, 120);
            } catch (Throwable error) {
                fail(error);
            }
            return true;
        }, this::fail);
        if (!stopped) {
            pager.addOnAttachStateChangeListener(this);
            WATCHED.put(pager, true);
        }
    }

    @Override public void run() {
        pending = false;
        try {
            if (stopped || !pager.isAttachedToWindow() || !pager.isShown()) return;
            if (!CustomFonts.feed(pager)) stop();
        } catch (Throwable error) {
            fail(error);
        }
    }

    @Override public void onViewAttachedToWindow(View view) {}
    @Override public void onViewDetachedFromWindow(View view) { stop(); }

    private void stop() {
        if (stopped) return;
        stopped = true;
        try {
            WATCHED.remove(pager);
            if (frames != null) frames.stop();
            pager.removeCallbacks(this);
            pager.removeOnAttachStateChangeListener(this);
        } catch (Throwable error) {
            Guard.failed(Features.INTERFACE_CUSTOM_FONTS, error);
        }
    }

    private void fail(Throwable error) {
        stop();
        Guard.failed(Features.INTERFACE_CUSTOM_FONTS, error);
    }
}
