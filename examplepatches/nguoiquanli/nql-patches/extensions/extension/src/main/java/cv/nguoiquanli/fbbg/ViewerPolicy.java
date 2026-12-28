// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.fbbg;

import java.lang.ref.WeakReference;

/** Main-thread arbitration. A recycled page must qualify again, even for the same video. */
final class ViewerPolicy {
  private WeakReference<Object> pager, page, player, claimed;
  private String media, claimedMedia;
  private int top;
  private long since, claimedAt;

  static boolean canStart(boolean centered, boolean siblingPlaying, long visibleArea) {
    return centered && !siblingPlaying && visibleArea > 0;
  }

  static boolean panelShift(int dx, int dy, int limit) {
    return Math.abs(dx) <= 2 && Math.abs(dy) <= limit;
  }

  static boolean followsVisibility(String cause, boolean sameVideo, long gap) {
    return "BY_PLAYER".equals(cause) && sameVideo && gap >= 0 && gap <= 300;
  }

  static boolean vertical(float dx, float dy, int slop) {
    return Math.abs(dy) > Math.abs(dx) && Math.abs(dy) > 2 * slop;
  }

  static boolean settled(int viewportHeight, int pageHeight, int visibleHeight) {
    int height = Math.min(viewportHeight, pageHeight);
    return viewportHeight > 0 && height >= viewportHeight * 0.8 && visibleHeight >= height * 0.93;
  }

  static boolean eligible(boolean swipe, boolean menu, boolean interrupted,
      boolean stopped, boolean previousPaused) {
    return !stopped && (swipe || (!previousPaused && (menu || interrupted)));
  }

  void reset() {
    pager = page = player = null;
    media = null;
  }

  boolean stable(Object list, Object child, Object target, String id, int y, long now) {
    if (pager == null || pager.get() != list || page.get() != child || player.get() != target
        || !id.equals(media) || Math.abs(y - top) > 2 || now - since > 400) {
      pager = new WeakReference<>(list);
      page = new WeakReference<>(child);
      player = new WeakReference<>(target);
      media = id;
      top = y;
      since = now;
      return false;
    }
    return now - since >= 60;
  }

  boolean claim(Object target, String id, long now) {
    if (claimed != null && claimed.get() == target && id.equals(claimedMedia)
        && now - claimedAt < 1800) return false;
    claimed = new WeakReference<>(target);
    claimedMedia = id;
    claimedAt = now;
    return true;
  }
}
