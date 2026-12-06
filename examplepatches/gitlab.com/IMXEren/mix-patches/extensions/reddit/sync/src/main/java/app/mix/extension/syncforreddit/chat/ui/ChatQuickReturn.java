/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.ui;

import android.util.SparseIntArray;
import android.view.View;
import android.widget.AbsListView;
import android.widget.ListView;

/**
 * Slides a header away as a list scrolls down and back as soon as it scrolls up, as Sync's toolbar does
 * with its autohide setting. The header sits over the list, which is padded by its height. A floating
 * button, when given, hides and returns the same way.
 */
final class ChatQuickReturn implements AbsListView.OnScrollListener {
    private final View header;
    private final View fab;
    private final ListView[] lists;
    // Each visible row's top by position, from the last scroll, to measure how far the list moved.
    private final SparseIntArray tops = new SparseIntArray();
    private boolean enabled = true;
    private static final int SETTLE_MS = 150;

    ChatQuickReturn(View header, View fab, ListView... lists) {
        this.header = header;
        this.fab = fab;
        this.lists = lists;
        for (ListView list : lists) list.setOnScrollListener(this);
        // The lists start below the header, even before the first cached or live row arrives.
        boolean[] aligned = new boolean[lists.length];
        int[] skipped = new int[1];
        header.getViewTreeObserver().addOnPreDrawListener(() -> {
            int height = header.getHeight();
            boolean changed = false;
            for (int i = 0; i < this.lists.length; i++) {
                ListView list = this.lists[i];
                if (list.getPaddingTop() != height) {
                    list.setPadding(list.getPaddingLeft(), height, list.getPaddingRight(), list.getPaddingBottom());
                    aligned[i] = false;
                    changed = true;
                }
                // A hidden list is not laid out, so aligning it would never take effect.
                if (!aligned[i] && list.getVisibility() == View.VISIBLE && list.getChildCount() > 0) {
                    if (list.getFirstVisiblePosition() == 0 && list.getChildAt(0).getTop() < height) {
                        list.setSelectionFromTop(0, height);
                        changed = true;
                    } else aligned[i] = true;
                }
            }
            if (header.getTranslationY() < -height) header.setTranslationY(-height);
            // Skipping a frame lets the new padding lay out first. Never more than one in a row, so a
            // change that doesn't settle cannot stop the screen from drawing.
            if (!changed || skipped[0] > 0) {
                skipped[0] = 0;
                return true;
            }
            skipped[0]++;
            return false;
        });
    }

    /** Keeps the header shown, such as while searching. */
    void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) show();
    }

    void show() {
        header.animate().translationY(0).setDuration(150).start();
        if (fab != null) fab.animate().translationY(0).setDuration(150).start();
    }

    @Override
    public void onScrollStateChanged(AbsListView view, int state) {
        if (state != SCROLL_STATE_IDLE || !enabled) return;
        // Left part way while scrolling down, it settles to whichever side is nearer.
        float shown = header.getTranslationY();
        int offset = scrolled(view);
        if (offset < header.getHeight()) {
            // Brought back near the top, the rows follow it in, so none are left under it.
            // Posted, as a scroll started while the list reports going idle is dropped.
            if (offset > 0 && shown > -offset)
                view.post(() -> view.smoothScrollToPositionFromTop(0, view.getPaddingTop(), SETTLE_MS));
            return;
        }
        if (shown != 0 && shown > -header.getHeight()) {
            if (shown > -header.getHeight() / 2f) show();
            else header.animate().translationY(-header.getHeight()).setDuration(150).start();
        }
    }

    @Override
    public void onScroll(AbsListView view, int first, int visible, int total) {
        if (view.getVisibility() != View.VISIBLE) return;
        int moved = 0;
        boolean measured = false;
        SparseIntArray now = new SparseIntArray();
        for (int i = 0; i < view.getChildCount(); i++) {
            int position = first + i;
            int top = view.getChildAt(i).getTop();
            now.put(position, top);
            int before = tops.get(position, Integer.MIN_VALUE);
            if (!measured && before != Integer.MIN_VALUE) {
                moved = before - top;
                measured = true;
            }
        }
        tops.clear();
        for (int i = 0; i < now.size(); i++) tops.put(now.keyAt(i), now.valueAt(i));
        if (!enabled || moved == 0) return;
        int offset = scrolled(view);
        if (offset < header.getHeight() && moved > 0) {
            // Within a header's height of the top it leaves no faster than the rows, so a short list
            // never strands it half way over them.
            header.animate().cancel();
            header.setTranslationY(Math.max(-offset, header.getTranslationY() - moved));
            return;
        }
        if (moved < 0) {
            // Any scroll back up brings it straight back.
            if (header.getTranslationY() != 0) show();
            return;
        }
        // Scrolling down, it follows the list away.
        header.animate().cancel();
        header.setTranslationY(Math.max(-header.getHeight(), header.getTranslationY() - moved));
        if (fab != null && moved > 2) {
            float away = fab.getHeight() + ((View) fab.getParent()).getHeight() - fab.getBottom();
            fab.animate().translationY(away).setDuration(150).start();
        }
    }

    /** How far the list is scrolled from its top, or more than any header once its first row is gone. */
    private static int scrolled(AbsListView view) {
        if (view.getChildCount() == 0) return 0;
        if (view.getFirstVisiblePosition() > 0) return Integer.MAX_VALUE;
        return Math.max(0, view.getPaddingTop() - view.getChildAt(0).getTop());
    }
}
