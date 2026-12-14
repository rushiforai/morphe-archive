package app.template.extension.zalo.settings;

import android.animation.ValueAnimator;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.ui.ZaloUi;

/** After a Settings-search tap: scrolls a Nezumi page to the searched row and flashes it for about a second. */
final class SearchReveal {
    private SearchReveal() { }

    private static final String TAG = "SearchReveal";
    private static final long FLASH_MS = 1000;
    private static final int ATTEMPTS = 12;
    private static final long RETRY_MS = 50;

    /**
     * Scrolls {@code page} (a {@link ZaloUi#page}) to the row tagged with {@code key} and highlights it.
     * Waits for the page's first layout; a row that is hidden (a collapsed child) falls back to its
     * nearest visible ancestor. Does nothing when the row is not on the page.
     */
    static void reveal(Dialog page, String key) {
        try {
            View content = page.findViewById(android.R.id.content);
            View list = content == null ? null : content.findViewWithTag("nezumi-list");
            if (!(list instanceof ViewGroup) || !(list.getParent() instanceof ScrollView)) return;
            attempt((ViewGroup) list, (ScrollView) list.getParent(), key, ATTEMPTS);
        } catch (RuntimeException failure) {
            NezumiLog.swallowed(Patch.CORE, TAG, "reveal " + key + " failed", failure);
        }
    }

    private static void attempt(ViewGroup list, ScrollView scroll, String key, int left) {
        list.postDelayed(() -> {
            try {
                if (list.getHeight() == 0 || scroll.getHeight() == 0) {
                    if (left > 1) attempt(list, scroll, key, left - 1);
                    return;
                }
                View row = SearchIndex.find(list, key);
                if (row == null) return;
                View target = row;
                while (target != list && (target.getVisibility() != View.VISIBLE || target.getHeight() == 0)) {
                    if (!(target.getParent() instanceof View)) return;
                    target = (View) target.getParent();
                }
                if (target == list) return;
                int top = 0;
                for (View view = target; view != list; view = (View) view.getParent()) top += view.getTop();
                int y = Math.max(0, top - (scroll.getHeight() - target.getHeight()) / 3);
                scroll.smoothScrollTo(0, y);
                flash(target);
            } catch (RuntimeException failure) {
                NezumiLog.swallowed(Patch.CORE, TAG, "reveal " + key + " failed", failure);
            }
        }, RETRY_MS);
    }

    /** Fades an accent wash over {@code view} in and out within {@link #FLASH_MS}. */
    private static void flash(View view) {
        ColorDrawable wash = new ColorDrawable(ZaloUi.accentColor(ZaloUi.isDarkMode(view.getContext())));
        wash.setAlpha(0);
        wash.setBounds(0, 0, view.getWidth(), view.getHeight());
        view.getOverlay().add(wash);
        ValueAnimator animator = ValueAnimator.ofInt(0, 70, 0);
        animator.setDuration(FLASH_MS);
        animator.addUpdateListener(animation -> wash.setAlpha((Integer) animation.getAnimatedValue()));
        Runnable cleanup = () -> view.getOverlay().remove(wash);
        animator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator animation) {
                cleanup.run();
            }
            @Override public void onAnimationCancel(android.animation.Animator animation) {
                cleanup.run();
            }
        });
        animator.start();
    }
}
