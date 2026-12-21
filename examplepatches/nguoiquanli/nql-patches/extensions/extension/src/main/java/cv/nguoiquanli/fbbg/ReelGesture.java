// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.fbbg;

import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import java.lang.ref.WeakReference;

/** Resume once when a vertical drag returns to the same Reel and Facebook left it paused. */
final class ReelGesture {
  private final Playback playback;
  private volatile Object target;
  private String id;
  private WeakReference<ViewGroup> pager;
  private WeakReference<View> page;
  private float startX, startY;
  private float startTop;
  private volatile boolean vertical;
  private boolean feedViewer, feedTap;
  private final Runnable checkPage = this::releaseIfMoved;
  private boolean deferredAutoplay;
  private volatile boolean touching;
  private volatile Object deferredReason;
  private volatile long settleDeadline;
  private volatile boolean visibilityPause;
  private volatile boolean otherPause;
  private final Runnable settled = () -> settle();

  ReelGesture(Playback playback) {
    this.playback = playback;
  }

  boolean isCurrent(Object player) {
    return player != null && target == player;
  }

  private static boolean visibilityReason(String reason) {
    switch (reason) {
      case "BY_SHORT_FORM_VIDEO_INVISIBLE":
      case "BY_FB_SHORTS_TOFU_NOT_VISIBLE":
      case "BY_COLLECTIONS_REELS_NOT_VISIBLE":
      case "BY_AUTOPLAY":
      case "BY_USER_SWIPE":
      case "BY_FB_SHORTS_IN_FEED_UNIT_NOT_VISIBLE":
        return true;
      default:
        return false;
    }
  }

  private boolean sheetPause(String reason) {
    return feedTap && !vertical && ("BY_DIALOG".equals(reason)
        || "BY_DIALOG_WITH_SNAPSHOT".equals(reason) || "BY_NT_OVERLAY".equals(reason));
  }

  void recordPause(String reason, Object player) {
    if (!isCurrent(player)) return;
    if (visibilityReason(reason) || sheetPause(reason)) visibilityPause = true;
    else otherPause = true;
    playback.mod.trace("Reels gesture pause reason=" + reason);
  }

  boolean keepPlaying(String reason, Object nativeReason) {
    if ((!feedTap && !feedViewer && !reason.equals("BY_AUTOPLAY")
            && !reason.equals("BY_SHORT_FORM_VIDEO_INVISIBLE"))
        || (!visibilityReason(reason) && !sheetPause(reason))
        || otherPause
        || (!touching && android.os.SystemClock.elapsedRealtime() >= settleDeadline)) return false;
    if (Looper.myLooper() != Looper.getMainLooper()) {
      if ((!vertical || !touching) && !sheetPause(reason)) return false;
      Object old = target;
      playback.main.post(
          () -> {
            if (old != target || playback.background || !id.equals(playback.identity(old))) return;
            if (!keepPlaying(reason, nativeReason))
              playback.invoke(playback.pause, old, nativeReason);
          });
      return true;
    }
    ViewGroup list = pager == null ? null : pager.get();
    View child = page == null ? null : page.get();
    if (list == null || child == null || !child.isShown() || child.getParent() != list)
      return false;
    // A feed action sheet can transiently move the page without a swipe.
    if (feedTap && !vertical && (!touching || sheetPause(reason)) && !"BY_USER_SWIPE".equals(reason)
        && target == playback.player && id.equals(playback.identity(target))
        && centered(list, child)) {
      deferredAutoplay = true;
      deferredReason = nativeReason;
      list.removeCallbacks(checkPage);
      list.postOnAnimation(checkPage);
      return true;
    }
    if ((!vertical && Math.abs(child.getY() - startTop) < 2)
        || !centered(list, child) || !id.equals(playback.identity(target))) return false;
    deferredAutoplay = true;
    deferredReason = nativeReason;
    list.removeCallbacks(checkPage);
    list.postOnAnimation(checkPage);
    playback.mod.trace("Deferred visibility pause while the same Reel is centered");
    return true;
  }

  static boolean centered(ViewGroup list, View child) {
    android.graphics.Rect viewport = new android.graphics.Rect();
    android.graphics.Rect bounds = new android.graphics.Rect();
    return child != null && child.isShown() && list.getGlobalVisibleRect(viewport)
        && child.getGlobalVisibleRect(bounds)
        && bounds.contains(viewport.centerX(), viewport.centerY());
  }

  // A slow drag can cross the midpoint without a second native pause request.
  private void releaseIfMoved() {
    if (!deferredAutoplay || playback.background || target == null) return;
    ViewGroup list = pager.get();
    View child = page.get();
    if (list == null || !list.isShown()) return;
    if (child == null || child.getParent() != list || !centered(list, child)) {
      releaseOutgoing();
    } else if (touching || android.os.SystemClock.elapsedRealtime() < settleDeadline) {
      list.postOnAnimation(checkPage);
    }
  }

  private void releaseOutgoing() {
    Object outgoing = target;
    Object reason = deferredReason;
    ViewGroup list = pager.get();
    View bound = list == null ? null : ReelNext.pageIn(playback.candidates.get(outgoing), list);
    if (outgoing == null || (bound != null && bound != page.get())
        || !id.equals(playback.identity(outgoing))) {
      clear();
      return;
    }
    clear();
    if (Boolean.TRUE.equals(playback.invoke(playback.playing, outgoing)))
      playback.invoke(playback.pause, outgoing, reason);
  }

  void beforePlay(Object incoming) {
    if (!deferredAutoplay
        || incoming == target
        || playback.background
        || Looper.myLooper() != Looper.getMainLooper()) return;
    ViewGroup list = pager == null ? null : pager.get();
    View next = list == null ? null : ReelNext.pageIn(playback.candidates.get(incoming), list);
    if (next == null || next == page.get()) return;
    // A partially visible neighbor can start audio before it reaches the midpoint.
    if (!centered(list, next)
        && !(vertical && next.isShown() && next.getGlobalVisibleRect(new android.graphics.Rect())))
      return;
    releaseOutgoing();
  }

  void onTouch(MotionEvent e) {
    if (Looper.myLooper() != Looper.getMainLooper() || playback.background) return;
    switch (e.getActionMasked()) {
      case MotionEvent.ACTION_DOWN:
        clear();
        if (playback.userPaused || !playback.isPlaying() || !playback.syncIdentity()) return;
        ViewGroup list = playback.next.gesturePager(playback.player);
        View child =
            list == null ? null : ReelNext.pageIn(playback.candidates.get(playback.player), list);
        if (child == null || !child.isShown()) return;
        feedViewer = !playback.next.nativeReelGesture();
        feedTap = playback.next.fullFeedViewer(playback.player)
            || (feedViewer && playback.next.pager() == list);
        startX = e.getX();
        startY = e.getY();
        startTop = child.getY();
        pager = new WeakReference<>(list);
        page = new WeakReference<>(child);
        id = playback.id;
        target = playback.player;
        touching = true;
        break;
      case MotionEvent.ACTION_MOVE:
        if (target == null) return;
        float dy = Math.abs(e.getY() - startY);
        vertical |=
            dy > ViewConfiguration.get(playback.context).getScaledTouchSlop()
                && dy > Math.abs(e.getX() - startX);
        break;
      case MotionEvent.ACTION_UP:
      case MotionEvent.ACTION_CANCEL:
        touching = false;
        if ((vertical || deferredAutoplay) && target != null) {
          settleDeadline = android.os.SystemClock.elapsedRealtime() + 1500;
          playback.main.postDelayed(settled, 160);
        } else if (target != null && feedTap && e.getActionMasked() == MotionEvent.ACTION_UP
            && Math.hypot(e.getX() - startX, e.getY() - startY)
                <= ViewConfiguration.get(playback.context).getScaledTouchSlop()) {
          settleDeadline = android.os.SystemClock.elapsedRealtime() + 850;
          playback.main.postDelayed(settled, 860);
        } else clear();
        break;
      case MotionEvent.ACTION_POINTER_DOWN:
        clear();
        break;
    }
  }

  void clear() {
    playback.main.removeCallbacks(settled);
    ViewGroup list = pager == null ? null : pager.get();
    if (list != null) list.removeCallbacks(checkPage);
    target = null;
    settleDeadline = 0;
    visibilityPause = false;
    otherPause = false;
    feedTap = false;
    vertical = false;
    touching = false;
    deferredAutoplay = false;
    deferredReason = null;
  }

  private void settle() {
    Object old = target;
    if (old == null
        || playback.background
        || playback.userPaused
        || otherPause
        || !visibilityPause) {
      clear();
      return;
    }
    ViewGroup list = pager == null ? null : pager.get();
    Object candidate = null;
    if (list != null && list.isShown()) {
      for (Object player : playback.candidates.keySet()) {
        View child = ReelNext.pageIn(playback.candidates.get(player), list);
        if (!centered(list, child)) continue;
        boolean playing = Boolean.TRUE.equals(playback.invoke(playback.playing, player));
        if (playing) {
          beforePlay(player);
          clear();
          return;
        }
        if (player == old && player == playback.player && child == page.get()
            && Math.abs(startTop - child.getY()) <= 16
            && id.equals(playback.identity(player))) candidate = player;
      }
    }
    if (candidate == null && android.os.SystemClock.elapsedRealtime() < settleDeadline) {
      playback.main.postDelayed(settled, 100);
      return;
    }
    if (candidate == null && deferredAutoplay && list != null) {
      View originalPage = ReelNext.pageIn(playback.candidates.get(old), list);
      if (!centered(list, originalPage)
          && id.equals(playback.identity(old)))
        playback.invoke(playback.pause, old, deferredReason);
    }
    boolean canResume =
        candidate != null
            && (playback.duration() <= 0
                || playback.position() < playback.duration() - 350);
    playback.mod.trace("Reels drag settled, matching paused player=" + (candidate != null));
    old = candidate;
    clear();
    if (canResume) {
      playback.invoke(playback.play, old, playback.reason);
      playback.mod.trace("Resumed same Reel after canceled drag");
      playback.queueScan();
    }
  }
}
