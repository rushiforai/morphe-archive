// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.fbbg;

import android.view.View;
import android.view.ViewGroup;

final class ReelGesture {
  private ReelGesture() {}

  static boolean visibilityReason(String reason) {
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

  static boolean centered(ViewGroup list, View child) {
    android.graphics.Rect viewport = new android.graphics.Rect();
    android.graphics.Rect bounds = new android.graphics.Rect();
    return child != null && child.isShown() && list.getGlobalVisibleRect(viewport)
        && child.getGlobalVisibleRect(bounds)
        && bounds.contains(viewport.centerX(), viewport.centerY());
  }
}
