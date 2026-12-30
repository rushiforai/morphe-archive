// From bearinmindcat/morphe-patches (GPL-3.0), https://github.com/bearinmindcat/morphe-patches, same path. See NOTICE.

package com.samsung.android.view;

/** Generated stand-in (generator: .github/scripts/samsung-standins in bearinmindcat/morphe-patches, not copied here): names and signatures Samsung Keyboard uses, answering "absent" off One UI (no Samsung code). */
public class SemWindowManager {
    public SemWindowManager() {
    }
    public int getInitialDensity() {
        return 0;
    }
    public void getInitialDisplaySize(android.graphics.Point p0) {
    }
    public static com.samsung.android.view.SemWindowManager getInstance() {
        return new com.samsung.android.view.SemWindowManager();
    }
    public boolean isFolded() {
        return false;
    }
    public void registerFoldStateListener(com.samsung.android.view.SemWindowManager.FoldStateListener p0, android.os.Handler p1) {
    }
    public void unregisterFoldStateListener(com.samsung.android.view.SemWindowManager.FoldStateListener p0) {
    }
    public interface FoldStateListener {
    }
}
