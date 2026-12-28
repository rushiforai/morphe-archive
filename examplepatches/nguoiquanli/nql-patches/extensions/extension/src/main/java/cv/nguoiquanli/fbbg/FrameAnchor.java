// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.fbbg;

import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

/** Compensate only a small, vertical inset change on a short video during a panel transition. */
final class FrameAnchor implements ViewTreeObserver.OnPreDrawListener {
  private final Playback playback;
  private final int[] location = new int[2];
  private View surface, page;
  private ViewGroup pager;
  private ViewTreeObserver tree;
  private String media;
  private Object owner;
  private int baseY, baseX, width, height, maxShift;
  private float original, applied;
  private long until;
  private final Runnable expire = this::reset;

  FrameAnchor(Playback playback) {
    this.playback = playback;
  }

  void capture(Object target, String id, View view, ViewGroup list, View child) {
    if (view == null || list == null || child == null || view == child || id == null
        || !view.isAttachedToWindow() || !view.isShown()
        || view.getHeight() <= 0 || view.getHeight() >= list.getHeight() * 0.88f
        || !ReelGesture.centered(list, child) || view.getAnimation() != null) return;
    if (surface != view || owner != target || !id.equals(media) || page != child) {
      reset();
      owner = target;
      surface = view;
      page = child;
      pager = list;
      media = id;
      surface.getLocationOnScreen(location);
      baseX = location[0];
      baseY = location[1];
      width = surface.getWidth();
      height = surface.getHeight();
      maxShift = Math.min(Math.round(36 * view.getResources().getDisplayMetrics().density),
          list.getHeight() / 15);
      original = surface.getTranslationY();
      tree = view.getViewTreeObserver();
      tree.addOnPreDrawListener(this);
    }
    until = SystemClock.elapsedRealtime() + 900;
    playback.main.removeCallbacks(expire);
    playback.main.postDelayed(expire, 1200);
  }

  void reset() {
    playback.main.removeCallbacks(expire);
    if (tree != null && tree.isAlive()) tree.removeOnPreDrawListener(this);
    if (surface != null && applied != 0 && surface.getTranslationY() == original + applied)
      surface.setTranslationY(original);
    surface = page = null;
    tree = null;
    pager = null;
    owner = media = null;
    applied = 0;
  }

  @Override public boolean onPreDraw() {
    if (surface == null) return true;
    if (owner != playback.player || !media.equals(playback.id) || playback.background
        || !surface.isAttachedToWindow() || page.getParent() != pager
        || !ReelGesture.centered(pager, page) || surface.getWidth() != width
        || surface.getHeight() != height || surface.getTranslationY() != original + applied) {
      reset();
      return true;
    }
    surface.getLocationOnScreen(location);
    int dy = location[1] - Math.round(applied) - baseY;
    if (!ViewerPolicy.panelShift(location[0] - baseX, dy, maxShift)) {
      reset();
      return true;
    }
    if (applied == 0 && SystemClock.elapsedRealtime() > until) {
      reset();
      return true;
    }
    if (applied != -dy) {
      if (applied == 0) {
        playback.mod.trace("Panel offset dy=" + dy + " player=" + System.identityHashCode(owner));
        playback.main.removeCallbacks(expire);
      }
      applied = -dy;
      surface.setTranslationY(original + applied);
      if (applied == 0) playback.main.postDelayed(expire, 1000);
    }
    return true;
  }
}
