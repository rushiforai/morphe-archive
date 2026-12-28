package xyz.urro.motioncues;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.view.accessibility.AccessibilityEvent;

/** Exists only for the kind of window it may open. It asks for no events and can't read the screen. */
public final class OverlayService extends AccessibilityService {
    @Override protected void onServiceConnected() { Cues.connected(this); }
    @Override public boolean onUnbind(Intent intent) { Cues.connected(null); return false; }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {}
    @Override public void onInterrupt() {}
}
