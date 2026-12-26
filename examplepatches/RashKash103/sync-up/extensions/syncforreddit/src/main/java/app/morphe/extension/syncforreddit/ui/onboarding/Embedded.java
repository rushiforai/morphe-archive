package app.morphe.extension.syncforreddit.ui.onboarding;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import androidx.fragment.app.Fragment;

import app.morphe.extension.shared.Logger;

/**
 * Puts a settings screen into a page, the way Sync's own Settings page does: a frame in the
 * page's content, replaced with the screen once the page has been laid out.
 */
final class Embedded {
    private Embedded() {}

    static void screen(View page, pa.d screen) {
        ViewGroup content = Pages.content(page);
        if (content == null) {
            return;
        }
        FrameLayout frame = new FrameLayout(page.getContext());
        frame.setId(View.generateViewId());
        content.addView(frame, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        frame.getViewTreeObserver().addOnGlobalLayoutListener(
                new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        frame.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                        try {
                            // The real class is a fragment; the stub of it is not.
                            Fragment fragment = (Fragment) (Object) screen;
                            t7.j.g(frame.getContext()).m().r(frame.getId(), fragment).j();
                        } catch (Throwable ex) {
                            Logger.printInfo(() -> "onboarding: could not show the rows: " + ex);
                        }
                    }
                });
    }
}
