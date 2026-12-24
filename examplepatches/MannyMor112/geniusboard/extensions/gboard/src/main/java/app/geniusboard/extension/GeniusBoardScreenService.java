package app.geniusboard.extension;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;

/** Lets GeniusBoard read on-screen text. Does nothing unless screen context is also switched on in its settings. */
public final class GeniusBoardScreenService extends AccessibilityService {
    private static volatile GeniusBoardScreenService instance;

    static GeniusBoardScreenService get() {
        return instance;
    }

    @Override
    protected void onServiceConnected() {
        instance = this;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;
        CharSequence pkg = event.getPackageName();
        if (pkg != null) ScreenContext.onAppShown(this, pkg.toString());
    }

    @Override
    public void onInterrupt() {}

    @Override
    public void onDestroy() {
        instance = null;
        ScreenContext.clear();
        super.onDestroy();
    }
}
